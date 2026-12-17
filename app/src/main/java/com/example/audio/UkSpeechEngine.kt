package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

/**
 * Offline British English (Locale.UK) Text-to-Speech wrapper for KS1 & KS2 phonics,
 * spelling dictation, vocabulary cues, and reading-aloud passages.
 * Gracefully degrades to silent visual mode if sound is muted or TTS is unavailable.
 */
class UkSpeechEngine(context: Context) {

    private val lock = Any()
    private var tts: TextToSpeech? = null
    private var initSucceeded = false
    private var isShutDown = false

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val activeUtteranceId = AtomicReference<String?>(null)

    @Volatile
    var isEnabled: Boolean = true

    private var pendingText: String? = null
    private var pendingRate: Float = NORMAL_RATE
    private var pendingForce: Boolean = false

    init {
        runCatching {
            val appCtx = context.applicationContext
            val createdEngine = TextToSpeech(appCtx) { status ->
                val engineToConfigure: TextToSpeech? = synchronized(lock) {
                    if (isShutDown) return@synchronized null
                    if (status == TextToSpeech.SUCCESS) {
                        initSucceeded = true
                        tts
                    } else {
                        _isReady.value = false
                        null
                    }
                }
                engineToConfigure?.let { configureEngine(it) }
            }
            val configureImmediately: TextToSpeech? = synchronized(lock) {
                if (isShutDown) {
                    runCatching { createdEngine.shutdown() }
                    return@synchronized null
                }
                tts = createdEngine
                if (initSucceeded && !_isReady.value) createdEngine else null
            }
            configureImmediately?.let { configureEngine(it) }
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
                    if (utteranceId == null || utteranceId == activeUtteranceId.get()) {
                        _isSpeaking.value = true
                    }
                }

                override fun onDone(utteranceId: String?) {
                    if (utteranceId == null || utteranceId == activeUtteranceId.get()) {
                        _isSpeaking.value = false
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId == null || utteranceId == activeUtteranceId.get()) {
                        _isSpeaking.value = false
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (utteranceId == null || utteranceId == activeUtteranceId.get()) {
                        _isSpeaking.value = false
                    }
                }
            })
        }

        val queued: Triple<String, Float, Boolean>? = synchronized(lock) {
            if (isShutDown) return@synchronized null
            _isReady.value = true
            val text = pendingText
            if (text != null) {
                val result = Triple(text, pendingRate, pendingForce)
                pendingText = null
                pendingForce = false
                result
            } else {
                null
            }
        }
        if (queued != null && (isEnabled || queued.third)) {
            speak(queued.first, queued.second, queued.third)
        }
    }

    fun speak(text: String, speechRate: Float = NORMAL_RATE, force: Boolean = false) {
        val clean = text.trim()
        if ((!isEnabled && !force) || clean.isEmpty()) return
        val engine: TextToSpeech = synchronized(lock) {
            if (isShutDown) return
            val current = tts ?: return
            if (!_isReady.value) {
                pendingText = clean
                pendingRate = speechRate
                pendingForce = force
                return
            }
            current
        }
        val utteranceId = UUID.randomUUID().toString()
        activeUtteranceId.set(utteranceId)
        runCatching {
            engine.setSpeechRate(speechRate.coerceIn(0.55f, 1.25f))
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun speakSlow(text: String, force: Boolean = false) {
        speak(text, SLOW_RATE, force)
    }

    fun stop() {
        val engine = synchronized(lock) {
            pendingText = null
            pendingForce = false
            tts
        }
        activeUtteranceId.set(null)
        _isSpeaking.value = false
        runCatching { engine?.stop() }
    }

    fun shutdown() {
        val engine = synchronized(lock) {
            isShutDown = true
            pendingText = null
            pendingForce = false
            val current = tts
            tts = null
            current
        }
        activeUtteranceId.set(null)
        _isSpeaking.value = false
        _isReady.value = false
        runCatching {
            engine?.stop()
            engine?.shutdown()
        }
    }

    companion object {
        const val NORMAL_RATE = 0.94f
        const val SLOW_RATE = 0.70f
    }
}
