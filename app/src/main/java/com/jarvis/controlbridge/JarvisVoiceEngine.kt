package com.jarvis.controlbridge

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Hindi speech engine. Continuous conversation is only active after an explicit user tap
 * and remains foreground/user-controlled; it never runs as an always-on hotword service.
 */
class JarvisVoiceEngine(
    context: Context,
    private val onText: (String) -> Unit,
    private val onStatus: (String) -> Unit
) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var recognizer: SpeechRecognizer? = null
    private var ready = false
    @Volatile private var conversationMode = false
    private var recognitionLanguage = appContext.getSharedPreferences("jarvis_voice", Context.MODE_PRIVATE).getString("recognition_language", "hi-IN") ?: "hi-IN"
    private var retryCount = 0
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("hi", "IN")) ?: TextToSpeech.ERROR
            ready = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
            tts?.setSpeechRate(0.88f)
            tts?.setPitch(1.06f)
            val savedVoice = appContext.getSharedPreferences("jarvis_voice", Context.MODE_PRIVATE)
                .getString("hindi_voice_name", null)
            val hindiVoices = tts?.voices.orEmpty()
                .filter { it.locale.language == "hi" }
                .distinctBy { it.name }
            val preferredVoice = hindiVoices.firstOrNull { it.name == savedVoice }
                ?: hindiVoices.sortedWith(
                    compareBy<Voice> { it.isNetworkConnectionRequired }
                        .thenByDescending { it.quality }
                        .thenBy { it.latency }
                        .thenBy { it.name }
                ).firstOrNull()
            preferredVoice?.let { tts?.voice = it }
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onError(utteranceId: String?) {
                    if (conversationMode) onStatus("Voice playback failed. Tap stop and try again.")
                }
                override fun onDone(utteranceId: String?) {
                    if (conversationMode && utteranceId == "jarvis_reply") {
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            if (conversationMode) listenInternal()
                        }, 350)
                    }
                }
            })
            onStatus(if (ready) "Hindi voice ready" else "Hindi voice unavailable; check phone TTS settings")
        } else {
            onStatus("Text-to-speech initialization failed")
        }
    }

    fun startConversation() {
        conversationMode = true
        retryCount = 0
        onStatus("SIRI voice conversation started. Bolo; rokne ke liye Stop dabao.")
        listenInternal()
    }

    fun listen() {
        conversationMode = false
        listenInternal()
    }

    private fun listenInternal() {
        tts?.stop()
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            conversationMode = false
            onStatus("Speech recognition is not available on this phone")
            return
        }
        stopListening()
        recognizer = SpeechRecognizer.createSpeechRecognizer(appContext).also { engine ->
            engine.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = onStatus("Listening…")
                override fun onBeginningOfSpeech() = onStatus("Listening to you…")
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() = onStatus("Processing voice…")
                override fun onError(error: Int) {
                    stopListening()
                    val retryable = error == SpeechRecognizer.ERROR_NO_MATCH ||
                        error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                        error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                    if (conversationMode && retryable && retryCount < 2) {
                        retryCount++
                        onStatus("Awaaz clear nahi mili. Dobara sun raha hoon…")
                        handler.postDelayed({ if (conversationMode) listenInternal() }, 650)
                    } else if (conversationMode) {
                        conversationMode = false
                        onStatus("Voice session paused (code $error). Tap Start voice conversation to resume.")
                    } else {
                        onStatus("Voice input stopped (code $error). Tap Speak to try again.")
                    }
                }
                override fun onResults(results: Bundle?) {
                    val phrase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()?.trim().orEmpty()
                    stopListening()
                    if (phrase.isNotBlank()) {
                        retryCount = 0
                        onText(phrase)
                    } else if (conversationMode && retryCount < 2) {
                        retryCount++
                        handler.postDelayed({ if (conversationMode) listenInternal() }, 500)
                    } else {
                        conversationMode = false
                        onStatus("I didn't catch that. Please try again.")
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, recognitionLanguage)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, recognitionLanguage)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            engine.startListening(intent)
        }
    }


    fun currentRecognitionLanguage(): String = recognitionLanguage

    /** Switch speech recognition language and remember it on this phone. */
    fun setRecognitionLanguage(languageTag: String): Boolean {
        if (languageTag !in setOf("hi-IN", "en-IN")) return false
        recognitionLanguage = languageTag
        appContext.getSharedPreferences("jarvis_voice", Context.MODE_PRIVATE)
            .edit().putString("recognition_language", languageTag).apply()
        onStatus(if (languageTag == "hi-IN") "Voice input language: Hindi" else "Voice input language: English (India)")
        return true
    }

    /** Installed Hindi voices exposed by the Android TTS engine on this phone. */
    fun availableHindiVoices(): List<Voice> =
        runCatching {
            tts?.voices.orEmpty()
                .filter { it.locale.language == "hi" }
                .distinctBy { it.name }
                .sortedWith(
                    compareBy<Voice> { it.isNetworkConnectionRequired }
                        .thenByDescending { it.quality }
                        .thenBy { it.latency }
                        .thenBy { it.name }
                )
        }.getOrDefault(emptyList())

    /** Select and remember a voice by its exact engine-provided name. */
    fun selectHindiVoice(name: String): Boolean {
        val selected = availableHindiVoices().firstOrNull { it.name == name } ?: return false
        val result = runCatching {
            tts?.voice = selected
            appContext.getSharedPreferences("jarvis_voice", Context.MODE_PRIVATE)
                .edit().putString("hindi_voice_name", selected.name).apply()
            true
        }.getOrDefault(false)
        if (result) onStatus("Hindi voice selected. Testing SIRI Hindi voice…")
        return result
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        if (ready) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
        } else {
            conversationMode = false
            onStatus("Voice is not ready. Check Android Text-to-speech settings.")
        }
    }

    fun stopSpeaking() {
        conversationMode = false
        retryCount = 0
        handler.removeCallbacksAndMessages(null)
        tts?.stop()
        stopListening()
        onStatus("SIRI voice conversation stopped")
    }

    fun stopListening() {
        runCatching { recognizer?.cancel() }
        runCatching { recognizer?.destroy() }
        recognizer = null
    }

    fun shutdown() {
        conversationMode = false
        stopListening()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
