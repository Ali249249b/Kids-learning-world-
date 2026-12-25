package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.model.AppLanguage
import com.example.data.model.UrduLetterItem
import com.example.data.model.VoiceGender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class KidsVoiceManager(
    context: Context,
    private val soundEngine: KidsSoundEngine
) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var player: MediaPlayer? = null

    private var tts: TextToSpeech? = null
    private var initialized = false
    private var availableVoices: List<Voice> = emptyList()
    private var resolvedUrduVoice: Voice? = null

    // Only utterances belonging to the current playback session may update speaking state.
    private val activeUtterances = ConcurrentHashMap.newKeySet<String>()
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _urduVoiceReady = MutableStateFlow(false)
    val urduVoiceReady: StateFlow<Boolean> = _urduVoiceReady.asStateFlow()

    private val _urduVoiceLabel = MutableStateFlow("Checking Urdu (Pakistan) voice...")
    val urduVoiceLabel: StateFlow<String> = _urduVoiceLabel.asStateFlow()

    private val _englishVoiceReady = MutableStateFlow(false)
    val englishVoiceReady: StateFlow<Boolean> = _englishVoiceReady.asStateFlow()

    private val _lastUtteranceText = MutableStateFlow("")
    val lastUtteranceText: StateFlow<String> = _lastUtteranceText.asStateFlow()

    private var lastSpokenIsUrdu = false
    private var lastSpokenSlow = false

    @Volatile var speechSpeed: Float = 0.85f
    @Volatile var voiceGender: VoiceGender = VoiceGender.FEMALE

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            _urduVoiceReady.value = false
            _urduVoiceLabel.value = "Urdu (Pakistan) voice unavailable on this device"
            return
        }
        initialized = true
        val engine = tts ?: return
        availableVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())

        // Strictly accept ONLY genuine Urdu voices (language == "ur"), preferring Pakistan ("PK")
        // and offline-capable voices. NEVER allow Hindi ("hi") fallback!
        val urduVoices = availableVoices.filter { voice ->
            val lang = voice.locale.language.lowercase(Locale.ROOT)
            lang == "ur" && !lang.startsWith("hi") && !voice.name.contains("hin", ignoreCase = true)
        }.sortedWith(
            compareByDescending<Voice> { it.locale.country.equals("PK", ignoreCase = true) }
                .thenByDescending { !it.isNetworkConnectionRequired }
        )

        resolvedUrduVoice = urduVoices.firstOrNull()
        val hasVerifiedUrdu = resolvedUrduVoice != null
        _urduVoiceReady.value = hasVerifiedUrdu
        _urduVoiceLabel.value = when {
            resolvedUrduVoice != null && resolvedUrduVoice!!.locale.country.equals("PK", true) ->
                if (!resolvedUrduVoice!!.isNetworkConnectionRequired) "Urdu (Pakistan) Offline Ready"
                else "Urdu (Pakistan) Voice Ready"
            resolvedUrduVoice != null -> "Urdu Voice Ready (${resolvedUrduVoice!!.locale.displayName})"
            else -> "Urdu (Pakistan) voice pack not installed"
        }

        val hasEnglishVoice = availableVoices.any { it.locale.language.equals("en", ignoreCase = true) }
        val langCheckEn = engine.isLanguageAvailable(Locale.US)
        _englishVoiceReady.value = hasEnglishVoice || langCheckEn >= TextToSpeech.LANG_AVAILABLE

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (utteranceId != null && activeUtterances.contains(utteranceId)) {
                    _isSpeaking.value = true
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId != null) activeUtterances.remove(utteranceId)
                _isSpeaking.value = activeUtterances.isNotEmpty() ||
                    runCatching { tts?.isSpeaking == true }.getOrDefault(false)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (utteranceId != null) activeUtterances.remove(utteranceId)
                _isSpeaking.value = activeUtterances.isNotEmpty() ||
                    runCatching { tts?.isSpeaking == true }.getOrDefault(false)
            }
        })
    }

    /**
     * Plays a full native Pakistani Urdu alphabet lesson:
     * Letter name -> pause -> Example word -> pause -> Phrase ("الف سے انار").
     * Strictly uses ur-PK ONLY; never falls back to Hindi or English phonetics.
     */
    fun speakUrduLesson(item: UrduLetterItem, slow: Boolean = false): Boolean {
        soundEngine.stopEffects()
        invalidateSpeechCallbacks()
        runCatching { tts?.stop() }
        stopRecording()
        val phrase = "${item.spokenLetterUr}۔ ${item.spokenWordUr}۔ ${item.spokenUr}"
        _lastUtteranceText.value = phrase
        lastSpokenIsUrdu = true
        lastSpokenSlow = slow
        // A bundled recording wins, so the lesson works without an Urdu voice pack.
        if (playRecording("audio/ur_letter_%02d.mp3".format(Locale.US, item.index), slow)) {
            lastRecording = item
            return true
        }
        lastRecording = null
        if (!canSpeakVerifiedUrdu()) {
            soundEngine.playLetterChime(item.index)
            return false
        }
        val engine = tts ?: return false
        val urVoice = selectVerifiedUrduVoice() ?: return false
        engine.voice = urVoice
        engine.setSpeechRate(if (slow) 0.56f else speechSpeed.coerceIn(0.60f, 1.15f))
        engine.speak(item.spokenLetterUr, TextToSpeech.QUEUE_FLUSH, null, newUtteranceId())
        engine.playSilentUtterance(if (slow) 520L else 300L, TextToSpeech.QUEUE_ADD, newUtteranceId())
        engine.speak(item.spokenWordUr, TextToSpeech.QUEUE_ADD, null, newUtteranceId())
        engine.playSilentUtterance(if (slow) 560L else 320L, TextToSpeech.QUEUE_ADD, newUtteranceId())
        engine.speak(item.spokenUr, TextToSpeech.QUEUE_ADD, null, newUtteranceId())
        return true
    }

    /** Arabic text of a lesson: bundled recording first, else an Arabic voice on the phone. */
    fun speakArabic(lessonId: String, text: String): Boolean {
        invalidateSpeechCallbacks()
        runCatching { tts?.stop() }
        stopRecording()
        lastRecording = null
        _lastUtteranceText.value = ""
        if (playRecording("audio/ar_$lessonId.mp3", false)) return true
        val engine = tts ?: return false
        val voice = availableVoices.filter { it.locale.language == "ar" }
            .minByOrNull { if (it.isNetworkConnectionRequired) 1 else 0 } ?: return false
        engine.voice = voice
        engine.setSpeechRate(0.7f)
        return engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, newUtteranceId()) == TextToSpeech.SUCCESS
    }

    fun speakForMode(mode: AppLanguage, textEn: String, textUr: String) {
        when (mode) {
            AppLanguage.URDU -> speakUrdu(textUr)
            AppLanguage.ENGLISH -> speakEnglish(textEn)
            AppLanguage.BILINGUAL -> {
                if (_urduVoiceReady.value) {
                    speakUrdu(textUr, queue = false)
                    speakEnglish(textEn, queue = true)
                } else {
                    // Do not silently substitute Hindi for Urdu — play gentle English guidance only.
                    speakEnglish(textEn, queue = false)
                }
            }
        }
    }

    private var lastRecording: UrduLetterItem? = null

    @Synchronized
    private fun playRecording(path: String, slow: Boolean): Boolean {
        soundEngine.stopEffects()
        // Flush any queued speech before starting a bundled recording.
        invalidateSpeechCallbacks()
        runCatching { tts?.stop() }
        stopRecording()
        val next = MediaPlayer()
        return runCatching {
            // Register the player before preparing/starting it so navigation cannot
            // miss a player that is still being prepared.
            player = next
            appContext.assets.openFd(path).use {
                next.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            next.prepare()
            if (slow) next.playbackParams = next.playbackParams.setSpeed(0.75f)
            next.setOnCompletionListener {
                synchronized(this) {
                    if (player === next) player = null
                    _isSpeaking.value = false
                }
                runCatching { next.release() }
            }
            next.start()
            _isSpeaking.value = true
        }.onFailure {
            if (player === next) player = null
            runCatching { next.reset() }
            runCatching { next.release() }
            _isSpeaking.value = false
        }.isSuccess
    }

    @Synchronized
    private fun stopRecording() {
        val current = player
        player = null
        runCatching { current?.setOnCompletionListener(null) }
        runCatching { current?.stop() }
        runCatching { current?.reset() }
        runCatching { current?.release() }
        _isSpeaking.value = false
    }

    fun speakUrdu(text: String, queue: Boolean = false, slow: Boolean = false): Boolean {
        soundEngine.stopEffects()
        if (!queue) {
            invalidateSpeechCallbacks()
            stopRecording()
            lastRecording = null
        }
        _lastUtteranceText.value = text
        lastSpokenIsUrdu = true
        lastSpokenSlow = slow
        if (!canSpeakVerifiedUrdu()) {
            // Never silently fall back to Hindi! Play gentle offline chime instead.
            soundEngine.playLetterChime(text.hashCode())
            return false
        }
        val engine = tts ?: return false
        val urVoice = selectVerifiedUrduVoice() ?: return false
        engine.voice = urVoice
        engine.setSpeechRate(if (slow) 0.56f else speechSpeed.coerceIn(0.60f, 1.25f))
        val mode = if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
        engine.speak(text, mode, null, newUtteranceId())
        return true
    }

    fun speakEnglish(text: String, queue: Boolean = false, slow: Boolean = false) {
        soundEngine.stopEffects()
        if (!queue) {
            stopRecording()
            lastRecording = null
        }
        _lastUtteranceText.value = text
        lastSpokenIsUrdu = false
        lastSpokenSlow = slow
        val engine = tts
        if (!initialized || engine == null || !_englishVoiceReady.value) {
            soundEngine.playLetterChime(text.hashCode())
            return
        }
        val enVoices = availableVoices.filter { it.locale.language.equals("en", ignoreCase = true) }
        val preferred = pickVoiceByGender(
            enVoices.sortedByDescending {
                when {
                    it.locale.country.equals("US", true) -> 2
                    it.locale.country.equals("GB", true) -> 1
                    else -> 0
                }
            },
            voiceGender
        )
        if (preferred != null) {
            engine.voice = preferred
        } else {
            engine.language = Locale.US
        }
        engine.setSpeechRate(if (slow) 0.58f else speechSpeed.coerceIn(0.58f, 1.30f))
        val mode = if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
        engine.speak(text, mode, null, newUtteranceId())
    }

    fun repeatLast() {
        lastRecording?.let {
            speakUrduLesson(it, lastSpokenSlow)
            return
        }
        val text = _lastUtteranceText.value
        if (text.isBlank()) return
        if (lastSpokenIsUrdu) {
            speakUrdu(text, queue = false, slow = lastSpokenSlow)
        } else {
            speakEnglish(text, queue = false, slow = lastSpokenSlow)
        }
    }

    fun stop() {
        // Invalidate IDs before stopping: late platform callbacks from the old
        // queue must never mark a newly opened screen as speaking.
        activeUtterances.clear()
        _isSpeaking.value = false
        runCatching { tts?.stop() }
        stopRecording()
        soundEngine.stopEffects()
        _isSpeaking.value = false
    }

    fun release() {
        activeUtterances.clear()
        stopRecording()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        initialized = false
        _isSpeaking.value = false
    }

    private fun invalidateSpeechCallbacks() {
        activeUtterances.clear()
        _isSpeaking.value = false
    }

    private fun newUtteranceId(): String {
        val id = UUID.randomUUID().toString()
        activeUtterances.add(id)
        return id
    }

    private fun canSpeakVerifiedUrdu(): Boolean =
        initialized && tts != null && _urduVoiceReady.value && resolvedUrduVoice != null

    private fun selectVerifiedUrduVoice(): Voice? {
        val urPkVoices = availableVoices.filter { v ->
            val lang = v.locale.language.lowercase(Locale.ROOT)
            lang == "ur" && !lang.startsWith("hi") && !v.name.contains("hin", ignoreCase = true)
        }.sortedWith(
            compareByDescending<Voice> { it.locale.country.equals("PK", ignoreCase = true) }
                .thenByDescending { !it.isNetworkConnectionRequired }
        )
        return pickVoiceByGender(urPkVoices, voiceGender) ?: resolvedUrduVoice
    }

    private fun pickVoiceByGender(candidates: List<Voice>, gender: VoiceGender): Voice? {
        if (candidates.isEmpty()) return null
        val targetKeywords = if (gender == VoiceGender.FEMALE) {
            listOf("female", "woman", "sfg", "tpf", "urd", "f_")
        } else {
            listOf("male", "man", "iom", "tpd", "m_")
        }
        return candidates.firstOrNull { v ->
            val lower = v.name.lowercase(Locale.ROOT)
            targetKeywords.any { lower.contains(it) }
        } ?: candidates.first()
    }
}
