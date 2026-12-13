package com.jarvis.controlbridge

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.content.pm.ServiceInfo

/** User-started, visible microphone foreground service. It only detects a wake phrase;
 * the user taps the notification before the full assistant conversation starts. */
class JarvisWakeWordService : Service() {
    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var stopped = false
    private var restarting = false

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val notification = buildNotification("Wake-word listener active — say Hey JARVIS")
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        } else startForeground(NOTIFICATION_ID, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopListener()
            stopSelf()
            return START_NOT_STICKY
        }
        stopped = false
        startListening()
        return START_NOT_STICKY
    }

    private fun startListening() {
        if (stopped || restarting) return
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            updateNotification("Speech recognition unavailable on this phone")
            stopListener()
            stopSelf()
            return
        }
        runCatching {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { engine ->
                engine.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: android.os.Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onError(error: Int) { scheduleRestart(700) }
                    override fun onResults(results: android.os.Bundle?) {
                        val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.joinToString(" ").orEmpty().lowercase()
                        if (words.contains("hey jarvis") || words.contains("hey jervis") ||
                            words.contains("हे जार्विस") || words.trim() == "jarvis" ||
                            words.contains("जार्विस")) {
                            showWakeNotification()
                            updateNotification("JARVIS wake phrase detected — tap notification to talk")
                            scheduleRestart(1800)
                        } else scheduleRestart(350)
                    }
                    override fun onPartialResults(partialResults: android.os.Bundle?) {}
                    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
                })
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                }
                engine.startListening(intent)
            }
        }.onFailure {
            updateNotification("Wake listener paused — reopen JARVIS to restart")
            stopListener()
            stopSelf()
        }
    }

    private fun scheduleRestart(delay: Long) {
        if (stopped || restarting) return
        restarting = true
        handler.postDelayed({
            restarting = false
            if (!stopped) startListening()
        }, delay)
    }

    private fun showWakeNotification() {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(WAKE_NOTIFICATION_ID, Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("JARVIS is listening")
            .setContentText("Wake phrase detected. Tap to start your conversation.")
            .setContentIntent(open).setAutoCancel(true).build())
    }

    private fun buildNotification(message: String): Notification {
        val stop = PendingIntent.getService(this, 1,
            Intent(this, JarvisWakeWordService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("JARVIS Wake Word")
            .setContentText(message)
            .addAction(android.R.drawable.ic_media_pause, "Stop microphone", stop)
            .setOngoing(true).build()
    }

    private fun updateNotification(message: String) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification(message))
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(CHANNEL_ID, "JARVIS wake-word microphone", NotificationManager.IMPORTANCE_LOW))
    }

    private fun stopListener() {
        stopped = true
        handler.removeCallbacksAndMessages(null)
        runCatching { recognizer?.cancel() }
        runCatching { recognizer?.destroy() }
        recognizer = null
    }

    override fun onDestroy() {
        stopListener()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.jarvis.controlbridge.STOP_WAKE_WORD"
        private const val CHANNEL_ID = "jarvis_wake_word"
        private const val NOTIFICATION_ID = 7120
        private const val WAKE_NOTIFICATION_ID = 7121
    }
}
