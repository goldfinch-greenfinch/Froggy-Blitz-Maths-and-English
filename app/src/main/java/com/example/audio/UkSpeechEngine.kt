package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * Offline British English (Locale.UK) Text-to-Speech wrapper for KS1 & KS2 phonics,
 * spelling dictation, vocabulary cues, and reading-aloud passages.
 * Gracefully degrades to silent visual mode if sound is muted or TTS is unavailable.
 */
class UkSpeechEngine(context: Context) {

    private var tts: TextToSpeech? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    @Volatile
    var isEnabled: Boolean = true

    private var pendingText: String? = null
    private var pendingRate: Float = NORMAL_RATE

    init {
        runCatching {
            val appCtx = context.applicationContext
            var engine: TextToSpeech? = null
            engine = TextToSpeech(appCtx) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val active = engine ?: tts
                    active?.let { configureEngine(it) }
                } else {
                    _isReady.value = false
                }
            }
            tts = engine
        }
    }

    private fun configureEngine(engine: TextToSpeech) {
        val ukResult = runCatching { engine.setLanguage(Locale.UK) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (ukResult == TextToSpeech.LANG_MISSING_DATA || ukResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            runCatching { engine.setLanguage(Locale.ENGLISH) }
        }
        runCatching {
            engine.setPitch(1.03f)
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
        }
        _isReady.value = true
        val queued = pendingText
        if (queued != null && isEnabled) {
            val rate = pendingRate
            pendingText = null
            speak(queued, rate)
        }
    }

    fun speak(text: String, speechRate: Float = NORMAL_RATE, force: Boolean = false) {
        val clean = text.trim()
        if ((!isEnabled && !force) || clean.isEmpty()) return
        val engine = tts ?: return
        if (!_isReady.value) {
            pendingText = clean
            pendingRate = speechRate
            return
        }
        runCatching {
            engine.setSpeechRate(speechRate.coerceIn(0.55f, 1.25f))
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        }
    }

    fun speakSlow(text: String, force: Boolean = false) {
        speak(text, SLOW_RATE, force)
    }

    fun stop() {
        pendingText = null
        _isSpeaking.value = false
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        pendingText = null
        _isSpeaking.value = false
        _isReady.value = false
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    companion object {
        const val NORMAL_RATE = 0.94f
        const val SLOW_RATE = 0.70f
    }
}
