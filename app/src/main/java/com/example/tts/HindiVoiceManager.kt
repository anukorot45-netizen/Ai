package com.example.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale
import java.util.UUID

data class VoiceOption(
    val name: String,
    val displayLabel: String,
    val localeTag: String,
    val isHindi: Boolean
)

class HindiVoiceManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isHindiAvailable = MutableStateFlow(true)
    val isHindiAvailable: StateFlow<Boolean> = _isHindiAvailable.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<VoiceOption>>(emptyList())
    val availableVoices: StateFlow<List<VoiceOption>> = _availableVoices.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var pendingVoiceName: String = ""
    private var pendingSpeechRate: Float = 0.95f

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            val engine = tts ?: return
            val hiLocale = Locale.forLanguageTag("hi-IN")
            val langResult = engine.setLanguage(hiLocale)
            _isHindiAvailable.value =
                langResult != TextToSpeech.LANG_MISSING_DATA &&
                    langResult != TextToSpeech.LANG_NOT_SUPPORTED

            if (!_isHindiAvailable.value) {
                _statusMessage.value =
                    "Hindi voice pack is not installed on this device. Install Google Speech Hindi voice in Android settings for best pronunciation."
            }

            val allVoices: List<Voice> = try {
                engine.voices?.toList().orEmpty()
            } catch (_: Exception) {
                emptyList()
            }

            val hindiVoices = allVoices.filter {
                it.locale.language.equals("hi", ignoreCase = true)
            }.sortedBy { it.name }

            val fallbackVoices = if (hindiVoices.isEmpty()) {
                allVoices.filter { it.locale.country.equals("IN", ignoreCase = true) }
                    .ifEmpty { allVoices.take(6) }
            } else {
                hindiVoices
            }

            _availableVoices.value = fallbackVoices.mapIndexed { idx, voice ->
                val tag = voice.locale.toLanguageTag()
                val label = if (voice.locale.language.equals("hi", ignoreCase = true)) {
                    "Hindi Voice ${idx + 1} ($tag)"
                } else {
                    "Voice ${idx + 1} ($tag)"
                }
                VoiceOption(
                    name = voice.name,
                    displayLabel = label,
                    localeTag = tag,
                    isHindi = voice.locale.language.equals("hi", ignoreCase = true)
                )
            }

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

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })

            applyVoiceSettings(pendingVoiceName, pendingSpeechRate)
        } else {
            _isHindiAvailable.value = false
            _statusMessage.value = "Text-to-Speech engine could not be initialized."
        }
    }

    fun applyVoiceSettings(voiceName: String, speechRate: Float) {
        pendingVoiceName = voiceName
        pendingSpeechRate = speechRate.coerceIn(0.6f, 1.5f)
        val engine = tts ?: return
        if (!isInitialized) return
        engine.setSpeechRate(pendingSpeechRate)
        if (voiceName.isNotBlank()) {
            try {
                val match = engine.voices?.firstOrNull { it.name == voiceName }
                if (match != null) {
                    engine.voice = match
                }
            } catch (_: Exception) {
                // Keep default voice
            }
        }
    }

    fun speakHindi(text: String, voiceName: String = pendingVoiceName, speechRate: Float = pendingSpeechRate) {
        val engine = tts ?: return
        if (!isInitialized) {
            _statusMessage.value = "Voice engine is warming up. Please try again in a moment."
            return
        }
        applyVoiceSettings(voiceName, speechRate)
        engine.stop()
        engine.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "story_tts_${UUID.randomUUID()}"
        )
        _isSpeaking.value = true
    }

    fun synthesizePreviewToFile(text: String, outFile: File): Boolean {
        val engine = tts ?: return false
        if (!isInitialized) return false
        val result = engine.synthesizeToFile(text, null, outFile, "synth_${UUID.randomUUID()}")
        return result == TextToSpeech.SUCCESS
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        _isSpeaking.value = false
    }
}
