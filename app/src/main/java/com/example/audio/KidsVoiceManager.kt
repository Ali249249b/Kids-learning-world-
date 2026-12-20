package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.model.AppLanguage
import com.example.data.model.VoiceGender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class KidsVoiceManager(
    context: Context,
    private val soundEngine: KidsSoundEngine
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var initialized = false
    private var availableVoices: List<Voice> = emptyList()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _urduVoiceReady = MutableStateFlow(false)
    val urduVoiceReady: StateFlow<Boolean> = _urduVoiceReady.asStateFlow()

    private val _englishVoiceReady = MutableStateFlow(false)
    val englishVoiceReady: StateFlow<Boolean> = _englishVoiceReady.asStateFlow()

    private val _lastUtteranceText = MutableStateFlow("")
    val lastUtteranceText: StateFlow<String> = _lastUtteranceText.asStateFlow()

    private var lastSpokenIsUrdu = false

    @Volatile var speechSpeed: Float = 0.85f
    @Volatile var voiceGender: VoiceGender = VoiceGender.FEMALE

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        initialized = true
        val engine = tts ?: return
        availableVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())

        // Strict Urdu check (prefer ur-PK, NEVER accept Hindi 'hi')
        val hasUrduVoice = availableVoices.any { it.locale.language.equals("ur", ignoreCase = true) }
        val langCheckUrdu = engine.isLanguageAvailable(Locale("ur", "PK"))
        _urduVoiceReady.value = hasUrduVoice || langCheckUrdu >= TextToSpeech.LANG_AVAILABLE

        val hasEnglishVoice = availableVoices.any { it.locale.language.equals("en", ignoreCase = true) }
        val langCheckEn = engine.isLanguageAvailable(Locale.US)
        _englishVoiceReady.value = hasEnglishVoice || langCheckEn >= TextToSpeech.LANG_AVAILABLE

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }
        })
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
                    speakEnglish(textEn, queue = false)
                }
            }
        }
    }

    fun speakUrdu(text: String, queue: Boolean = false) {
        _lastUtteranceText.value = text
        lastSpokenIsUrdu = true
        val engine = tts
        if (!initialized || engine == null || !_urduVoiceReady.value) {
            // Never speak Urdu through a Hindi voice! Play gentle offline chime instead.
            soundEngine.playLetterChime(text.hashCode())
            return
        }
        val urPkVoices = availableVoices.filter {
            it.locale.language.equals("ur", ignoreCase = true) && !it.locale.language.equals("hi", ignoreCase = true)
        }
        val preferred = pickVoiceByGender(
            urPkVoices.sortedByDescending { if (it.locale.country.equals("PK", true)) 1 else 0 },
            voiceGender
        )
        if (preferred != null) {
            engine.voice = preferred
        } else {
            engine.language = Locale("ur", "PK")
        }
        engine.setSpeechRate(speechSpeed.coerceIn(0.55f, 1.35f))
        val mode = if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
        engine.speak(text, mode, null, UUID.randomUUID().toString())
    }

    fun speakEnglish(text: String, queue: Boolean = false) {
        _lastUtteranceText.value = text
        lastSpokenIsUrdu = false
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
        engine.setSpeechRate(speechSpeed.coerceIn(0.55f, 1.35f))
        val mode = if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
        engine.speak(text, mode, null, UUID.randomUUID().toString())
    }

    fun repeatLast() {
        val text = _lastUtteranceText.value
        if (text.isBlank()) return
        if (lastSpokenIsUrdu) speakUrdu(text) else speakEnglish(text)
    }

    fun stop() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        initialized = false
        _isSpeaking.value = false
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
