package com.jarvis.controlbridge

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.concurrent.atomic.AtomicInteger

object JarvisReminders {
    private const val CHANNEL_ID = "jarvis_reminders"
    private const val EXTRA_TEXT = "reminder_text"
    private val ids = AtomicInteger(7000)

    fun schedule(context: Context, minutes: Int, message: String): Boolean {
        if (minutes !in 1..10080 || message.isBlank()) return false
        createChannel(context)
        val id = ids.incrementAndGet()
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TEXT, message.trim())
            putExtra("notification_id", id)
        }
        val pending = PendingIntent.getBroadcast(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        return true
    }

    internal fun notificationText(intent: Intent): String =
        intent.getStringExtra(EXTRA_TEXT).orEmpty()

    internal fun notificationId(intent: Intent): Int =
        intent.getIntExtra("notification_id", 7001)

    internal fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "JARVIS reminders", NotificationManager.IMPORTANCE_HIGH)
            )
        }
    }

    internal fun channelId() = CHANNEL_ID
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        JarvisReminders.createChannel(context)
        val message = JarvisReminders.notificationText(intent)
        if (message.isBlank()) return
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.app.Notification.Builder(context, JarvisReminders.channelId())
        } else {
            @Suppress("DEPRECATION")
            android.app.Notification.Builder(context)
        }
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("JARVIS Reminder")
            .setContentText(message)
            .setStyle(android.app.Notification.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(JarvisReminders.notificationId(intent), notification)
    }
}
