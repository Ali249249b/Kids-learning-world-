package com.example.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.KidsSoundEngine
import com.example.audio.KidsVoiceManager
import com.example.data.local.AppSettingsEntity
import com.example.data.local.BadgeUnlockEntity
import com.example.data.local.KidsRepository
import com.example.data.local.LessonProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SavedDrawingEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CategoryId
import com.example.data.model.CharacterId
import com.example.data.model.CharacterMood
import com.example.data.model.EducationalContent
import com.example.data.model.ScreenRoute
import com.example.data.model.VoiceGender
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CelebrationState(
    val visible: Boolean = false,
    val messageEn: String = "",
    val messageUr: String = "",
    val starsEarned: Int = 1
)

data class KidsUiState(
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val progress: List<LessonProgressEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val badges: List<BadgeUnlockEntity> = emptyList(),
    val drawings: List<SavedDrawingEntity> = emptyList(),
    val currentRoute: ScreenRoute = ScreenRoute.Splash,
    val teacherMood: CharacterMood = CharacterMood.IDLE,
    val teacherMessageEn: String = "",
    val teacherMessageUr: String = "",
    val isSpeaking: Boolean = false,
    val urduVoiceReady: Boolean = false,
    val urduVoiceLabel: String = "Checking Urdu (Pakistan) voice...",
    val englishVoiceReady: Boolean = false,
    val celebration: CelebrationState = CelebrationState(),
    val parentUnlocked: Boolean = false,
    val showParentGate: Boolean = false
) {
    val language: AppLanguage get() = AppLanguage.fromCode(settings.languageCode)
    val selectedCharacter: CharacterId get() = CharacterId.fromId(settings.selectedCharacterId)
    val voiceGender: VoiceGender get() = VoiceGender.fromCode(settings.voiceGenderCode)
    val todayKey: String get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val dailyClaimedToday: Boolean get() = settings.lastDailyClaimDate == todayKey

    fun completedCount(category: CategoryId): Int =
        progress.count { it.categoryId == category.id }

    fun isCharacterUnlocked(character: CharacterId): Boolean =
        settings.totalStars >= character.starsRequired

    val totalCorrectQuizzes: Int get() = quizAttempts.count { it.isCorrect }
    val quizAccuracyPercent: Int
        get() = if (quizAttempts.isEmpty()) 0 else ((totalCorrectQuizzes * 100f) / quizAttempts.size).toInt()

    val favoriteCategory: CategoryId
        get() = progress.groupingBy { it.categoryId }.eachCount()
            .maxByOrNull { it.value }?.key?.let { CategoryId.fromId(it) }
            ?: CategoryId.fromId(settings.lastCategoryId)
}

class KidsViewModel(
    private val repository: KidsRepository,
    val soundEngine: KidsSoundEngine,
    val voiceManager: KidsVoiceManager
) : ViewModel() {

    private val backStack = mutableListOf<ScreenRoute>(ScreenRoute.Splash)
    private val _currentRoute = MutableStateFlow<ScreenRoute>(ScreenRoute.Splash)
    private val _teacherMood = MutableStateFlow(CharacterMood.IDLE)
    private val _teacherMessage = MutableStateFlow(
        "Assalamu Alaikum! Ready to learn and play?" to "السلام علیکم! آج ہم نئے حروف سیکھیں گے!"
    )
    private val _celebration = MutableStateFlow(CelebrationState())
    private val _parentUnlocked = MutableStateFlow(false)
    private val _showParentGate = MutableStateFlow(false)
    private var pendingParentRoute: ScreenRoute? = null
    private var sessionTimerJob: Job? = null
    @Volatile private var ignoreNextStoppedSpeech = false

    val uiState: StateFlow<KidsUiState> = combine(
        repository.settingsFlow,
        repository.progressFlow,
        repository.quizAttemptsFlow,
        repository.badgesFlow,
        repository.drawingsFlow
    ) { settings, progress, quizzes, badges, drawings ->
        soundEngine.sfxEnabled = settings.sfxEnabled
        soundEngine.musicEnabled = settings.musicEnabled
        voiceManager.speechSpeed = settings.speechSpeed
        voiceManager.voiceGender = VoiceGender.fromCode(settings.voiceGenderCode)
        KidsUiState(
            settings = settings,
            progress = progress,
            quizAttempts = quizzes,
            badges = badges,
            drawings = drawings
        )
    }.combine(
        combine(
            _currentRoute,
            _teacherMood,
            _teacherMessage,
            _celebration,
            combine(_parentUnlocked, _showParentGate) { a, b -> a to b }
        ) { route, mood, msg, celeb, gate ->
            TransientUi(route, mood, msg, celeb, gate.first, gate.second)
        }
    ) { base, trans ->
        base.copy(
            currentRoute = trans.route,
            teacherMood = trans.mood,
            teacherMessageEn = trans.msg.first,
            teacherMessageUr = trans.msg.second,
            celebration = trans.celeb,
            parentUnlocked = trans.parentUnlocked,
            showParentGate = trans.showParentGate,
            isSpeaking = voiceManager.isSpeaking.value,
            urduVoiceReady = voiceManager.urduVoiceReady.value,
            urduVoiceLabel = voiceManager.urduVoiceLabel.value,
            englishVoiceReady = voiceManager.englishVoiceReady.value
        )
    }.combine(
        combine(
            voiceManager.isSpeaking,
            voiceManager.urduVoiceReady,
            voiceManager.englishVoiceReady,
            voiceManager.urduVoiceLabel
        ) { sp, ur, en, label -> listOf(sp, ur, en, label) }
    ) { state, voice ->
        state.copy(
            isSpeaking = voice[0] as Boolean,
            urduVoiceReady = voice[1] as Boolean,
            englishVoiceReady = voice[2] as Boolean,
            urduVoiceLabel = voice[3] as String
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KidsUiState()
    )

    init {
        viewModelScope.launch {
            var wasSpeaking = false
            voiceManager.isSpeaking.collect { speaking ->
                if (speaking) {
                    wasSpeaking = true
                    soundEngine.stopBackgroundMusic()
                } else if (wasSpeaking) {
                    wasSpeaking = false
                    if (ignoreNextStoppedSpeech) {
                        ignoreNextStoppedSpeech = false
                    } else if (uiState.value.settings.musicEnabled &&
                        _currentRoute.value != ScreenRoute.Splash &&
                        _currentRoute.value != ScreenRoute.Welcome
                    ) {
                        soundEngine.startBackgroundMusic()
                    }
                }
            }
        }
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        startSessionTimer()
    }

    private fun startSessionTimer() {
        sessionTimerJob?.cancel()
        sessionTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(60_000L)
                val r = _currentRoute.value
                if (r != ScreenRoute.Splash && r != ScreenRoute.Welcome) {
                    repository.addLearningMinutes(1)
                }
            }
        }
    }

    fun onSplashFinished() {
        val next = if (uiState.value.settings.onboardingCompleted) {
            ScreenRoute.Home
        } else {
            ScreenRoute.Welcome
        }
        backStack.clear()
        backStack.add(next)
        _currentRoute.value = next
        if (uiState.value.settings.musicEnabled) {
            soundEngine.startBackgroundMusic()
        }
    }

    // Stop lesson narration when its popup closes or another lesson is selected.
    // Keep music policy in the existing isSpeaking collector.
    fun stopLessonAudio() {
        voiceManager.stop()
        soundEngine.stopEffects()
    }

    fun stopAudioForScreenChange() {
        stopAudioForNavigation()
    }

    private fun stopAudioForNavigation() {
        if (voiceManager.isSpeaking.value) ignoreNextStoppedSpeech = true
        voiceManager.stop()
        soundEngine.stopEffects()
        soundEngine.stopBackgroundMusic()
    }

    private fun resumeMusicAfterNavigation() {
        viewModelScope.launch {
            delay(180L)
            if (uiState.value.settings.musicEnabled &&
                !voiceManager.isSpeaking.value &&
                _currentRoute.value != ScreenRoute.Splash &&
                _currentRoute.value != ScreenRoute.Welcome
            ) {
                soundEngine.startBackgroundMusic()
            }
        }
    }

    fun navigateTo(route: ScreenRoute, clearStack: Boolean = false) {
        stopAudioForNavigation()
        soundEngine.playTap()
        if (route == ScreenRoute.ParentDashboard && !_parentUnlocked.value) {
            pendingParentRoute = route
            _showParentGate.value = true
            return
        }
        if (clearStack) {
            backStack.clear()
        }
        if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
        _currentRoute.value = route
        resumeMusicAfterNavigation()
    }

    fun switchTab(route: ScreenRoute) {
        stopAudioForNavigation()
        soundEngine.playTap()
        backStack.clear()
        backStack.add(ScreenRoute.Home)
        if (route != ScreenRoute.Home) {
            backStack.add(route)
        }
        _currentRoute.value = route
        resumeMusicAfterNavigation()
    }

    fun navigateBack(): Boolean {
        if (_showParentGate.value) {
            _showParentGate.value = false
            pendingParentRoute = null
            return true
        }
        if (_celebration.value.visible) {
            dismissCelebration()
            return true
        }
        if (backStack.size > 1) {
            stopAudioForNavigation()
            soundEngine.playTap()
            backStack.removeAt(backStack.lastIndex)
            val prev = backStack.last()
            if (_currentRoute.value == ScreenRoute.ParentDashboard) {
                _parentUnlocked.value = false
            }
            _currentRoute.value = prev
            resumeMusicAfterNavigation()
            return true
        }
        return false
    }

    fun onParentGatePassed() {
        soundEngine.playSuccess()
        _showParentGate.value = false
        _parentUnlocked.value = true
        val target = pendingParentRoute ?: ScreenRoute.ParentDashboard
        pendingParentRoute = null
        if (backStack.lastOrNull() != target) backStack.add(target)
        _currentRoute.value = target
    }

    fun dismissParentGate() {
        _showParentGate.value = false
        pendingParentRoute = null
    }

    fun lockParentArea() {
        _parentUnlocked.value = false
        if (_currentRoute.value == ScreenRoute.ParentDashboard) {
            navigateBack()
        }
    }

    fun setAgeGroup(ageGroup: String) {
        if (ageGroup != "3-5" && ageGroup != "5-8") return
        viewModelScope.launch {
            repository.updateSettings { it.copy(ageGroup = ageGroup) }
        }
    }

    fun setLanguage(language: AppLanguage) {
        soundEngine.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(languageCode = language.code) }
        }
        val ch = uiState.value.selectedCharacter
        speakTeacher(ch.greetingEn, ch.greetingUr, CharacterMood.HAPPY, forceLang = language)
    }

    fun selectCharacter(character: CharacterId) {
        soundEngine.playSuccess()
        viewModelScope.launch {
            repository.updateSettings { it.copy(selectedCharacterId = character.id) }
        }
        speakTeacher(character.greetingEn, character.greetingUr, CharacterMood.HAPPY)
    }

    fun completeOnboarding() {
        soundEngine.playUnlockFanfare()
        viewModelScope.launch {
            repository.updateSettings { it.copy(onboardingCompleted = true) }
        }
        backStack.clear()
        backStack.add(ScreenRoute.Home)
        _currentRoute.value = ScreenRoute.Home
        if (uiState.value.settings.musicEnabled) {
            soundEngine.startBackgroundMusic()
        }
    }

    fun setVoiceGender(gender: VoiceGender) {
        soundEngine.playTap()
        voiceManager.voiceGender = gender
        viewModelScope.launch {
            repository.updateSettings { it.copy(voiceGenderCode = gender.code) }
        }
    }

    fun setSpeechSpeed(speed: Float) {
        voiceManager.speechSpeed = speed
        viewModelScope.launch {
            repository.updateSettings { it.copy(speechSpeed = speed) }
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        soundEngine.musicEnabled = enabled
        if (!enabled) soundEngine.stopBackgroundMusic()
        else if (!voiceManager.isSpeaking.value) soundEngine.startBackgroundMusic()
        if (enabled) soundEngine.startBackgroundMusic() else soundEngine.stopBackgroundMusic()
        viewModelScope.launch {
            repository.updateSettings { it.copy(musicEnabled = enabled) }
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        soundEngine.sfxEnabled = enabled
        viewModelScope.launch {
            repository.updateSettings { it.copy(sfxEnabled = enabled) }
        }
        if (enabled) soundEngine.playTap()
    }

    fun setLowGraphicsMode(enabled: Boolean) {
        soundEngine.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(lowGraphicsMode = enabled) }
        }
    }

    fun speakTeacher(
        en: String,
        ur: String,
        mood: CharacterMood = CharacterMood.TALKING,
        forceLang: AppLanguage? = null
    ) {
        _teacherMessage.value = en to ur
        _teacherMood.value = mood
        voiceManager.speakForMode(forceLang ?: uiState.value.language, en, ur)
    }

    fun speakArabic(lessonId: String, text: String): Boolean =
        voiceManager.speakArabic(lessonId, text)

    fun speakWord(en: String, ur: String) {
        voiceManager.speakForMode(uiState.value.language, en, ur)
    }

    fun speakUrduLesson(item: com.example.data.model.UrduLetterItem, slow: Boolean = false): Boolean {
        _teacherMessage.value = "${item.nameEn} for ${item.exampleWordEn}" to item.spokenUr
        _teacherMood.value = CharacterMood.TALKING
        val played = voiceManager.speakUrduLesson(item, slow = slow)
        if (!played) _teacherMood.value = CharacterMood.THINKING
        return played
    }

    fun speakUrduLetterOnly(item: com.example.data.model.UrduLetterItem): Boolean {
        _teacherMessage.value = item.nameEn to item.spokenLetterUr
        _teacherMood.value = CharacterMood.TALKING
        return voiceManager.speakUrdu(item.spokenLetterUr)
    }

    fun speakUrduWordOnly(item: com.example.data.model.UrduLetterItem): Boolean {
        _teacherMessage.value = item.exampleWordEn to item.spokenWordUr
        _teacherMood.value = CharacterMood.TALKING
        return voiceManager.speakUrdu(item.spokenWordUr)
    }

    fun speakEnglishLesson(text: String) {
        _teacherMood.value = CharacterMood.TALKING
        voiceManager.speakEnglish(text, queue = false, slow = false)
    }

    fun repeatAudio() {
        soundEngine.playTap()
        voiceManager.repeatLast()
    }

    fun completeLesson(
        category: CategoryId,
        lessonKey: String,
        stars: Int = 1,
        celebrate: Boolean = false
    ) {
        viewModelScope.launch {
            val prevCount = uiState.value.badges.size
            val unlocked = repository.recordLessonComplete(
                categoryId = category.id,
                lessonKey = lessonKey,
                stars = stars,
                allCurrentProgress = uiState.value.progress
            )
            if (celebrate) {
                val praise = EducationalContent.praiseMessages.random()
                soundEngine.playUnlockFanfare()
                speakTeacher(praise.textEn, praise.textUr, praise.mood)
                _celebration.value = CelebrationState(true, praise.textEn, praise.textUr, stars)
            } else if (unlocked.size > prevCount) {
                soundEngine.playSuccess()
            }
        }
    }

    fun recordQuizAnswer(category: CategoryId, isCorrect: Boolean, lessonKey: String? = null) {
        viewModelScope.launch {
            repository.recordQuizAttempt(category.id, isCorrect)
            if (isCorrect) {
                val praise = EducationalContent.praiseMessages.random()
                soundEngine.playSuccess()
                speakTeacher(praise.textEn, praise.textUr, praise.mood)
                if (lessonKey != null) {
                    repository.recordLessonComplete(category.id, lessonKey, 2, uiState.value.progress)
                } else {
                    repository.addBonusStars(1, uiState.value.progress)
                }
            } else {
                val retry = EducationalContent.retryMessages.random()
                soundEngine.playGentleTryAgain()
                speakTeacher(retry.textEn, retry.textUr, retry.mood)
            }
        }
    }

    fun claimDailyChallenge() {
        val today = uiState.value.todayKey
        if (uiState.value.dailyClaimedToday) return
        viewModelScope.launch {
            repository.claimDailyChallenge(today, 5, uiState.value.progress)
            soundEngine.playUnlockFanfare()
            val msgEn = "Daily Challenge complete! You earned 5 golden stars!"
            val msgUr = "آج کا چیلنج مکمل! آپ کو ۵ سنہرے ستارے ملے!"
            speakTeacher(msgEn, msgUr, CharacterMood.DANCING)
            _celebration.value = CelebrationState(true, msgEn, msgUr, 5)
        }
    }

    fun saveDrawing(bitmap: Bitmap, title: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val saved = repository.saveDrawingBitmap(bitmap, title)
            if (saved != null) {
                repository.recordLessonComplete(
                    CategoryId.DRAWING_COLORING.id,
                    "drawing_${saved.id}",
                    2,
                    uiState.value.progress
                )
                soundEngine.playUnlockFanfare()
                speakTeacher(
                    "Beautiful artwork saved in your gallery!",
                    "واہ! آپ کی خوبصورت ڈرائنگ محفوظ ہو گئی!",
                    CharacterMood.HAPPY
                )
                _celebration.value = CelebrationState(
                    true,
                    "Awesome Art Saved!",
                    "آپ کی ڈرائنگ محفوظ ہو گئی!",
                    2
                )
                onDone(true)
            } else {
                onDone(false)
            }
        }
    }

    fun deleteDrawing(drawing: SavedDrawingEntity) {
        viewModelScope.launch {
            repository.deleteDrawing(drawing)
            soundEngine.playTap()
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            soundEngine.playTap()
            _teacherMood.value = CharacterMood.IDLE
            _teacherMessage.value = "Fresh start! Let's learn together!" to "نیا آغاز! آؤ دوبارہ مل کر سیکھیں!"
        }
    }

    fun dismissCelebration() {
        _celebration.value = CelebrationState()
        _teacherMood.value = CharacterMood.IDLE
    }

    fun onAppPause() {
        soundEngine.stopBackgroundMusic()
        voiceManager.stop()
    }

    fun onAppResume() {
        if (uiState.value.settings.musicEnabled &&
            _currentRoute.value != ScreenRoute.Splash
        ) {
            soundEngine.startBackgroundMusic()
        }
    }

    override fun onCleared() {
        sessionTimerJob?.cancel()
        super.onCleared()
    }

    private data class TransientUi(
        val route: ScreenRoute,
        val mood: CharacterMood,
        val msg: Pair<String, String>,
        val celeb: CelebrationState,
        val parentUnlocked: Boolean,
        val showParentGate: Boolean
    )

    class Factory(
        private val repository: KidsRepository,
        private val soundEngine: KidsSoundEngine,
        private val voiceManager: KidsVoiceManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KidsViewModel(repository, soundEngine, voiceManager) as T
        }
    }
}
