package com.jarvis.controlbridge

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom

object JarvisReminders {
    private const val CHANNEL_ID = "jarvis_reminders"
    private const val EXTRA_TEXT = "reminder_text"
    private const val EXTRA_ID = "notification_id"
    private const val PREFS = "jarvis_reminders"
    private const val ITEMS = "scheduled_items"

    data class Reminder(val id: Int, val dueAt: Long, val message: String)

    @Synchronized
    fun schedule(context: Context, minutes: Int, message: String): Boolean {
        if (minutes !in 1..10080 || message.isBlank()) return false
        val dueAt = System.currentTimeMillis() + minutes * 60_000L
        val id = newId()
        val reminder = Reminder(id, dueAt, message.trim())
        save(context, reminder)
        return scheduleAt(context, reminder)
    }

    @Synchronized
    internal fun restorePending(context: Context) {
        val now = System.currentTimeMillis()
        load(context).forEach { reminder ->
            if (reminder.dueAt <= now) {
                postReminder(context, reminder.id, reminder.message)
                remove(context, reminder.id)
            } else {
                scheduleAt(context, reminder)
            }
        }
    }

    private fun scheduleAt(context: Context, reminder: Reminder): Boolean {
        createChannel(context)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TEXT, reminder.message)
            putExtra(EXTRA_ID, reminder.id)
        }
        val pending = PendingIntent.getBroadcast(
            context, reminder.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.dueAt, pending)
        return true
    }

    @Synchronized
    internal fun complete(context: Context, id: Int) {
        remove(context, id)
    }

    private fun newId(): Int {
        var id: Int
        do { id = SecureRandom().nextInt(Int.MAX_VALUE - 1) + 1 } while (id == 0)
        return id
    }

    private fun load(context: Context): List<Reminder> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(ITEMS, "[]") ?: "[]"
        val array = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optInt("id")
                val dueAt = item.optLong("dueAt")
                val message = item.optString("message")
                if (id > 0 && dueAt > 0 && message.isNotBlank()) add(Reminder(id, dueAt, message))
            }
        }
    }

    private fun save(context: Context, reminder: Reminder) {
        val all = load(context).filterNot { it.id == reminder.id } + reminder
        val array = JSONArray()
        all.forEach { item ->
            array.put(JSONObject().put("id", item.id).put("dueAt", item.dueAt).put("message", item.message))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(ITEMS, array.toString()).apply()
    }

    private fun remove(context: Context, id: Int) {
        val array = JSONArray()
        load(context).filterNot { it.id == id }.forEach { item ->
            array.put(JSONObject().put("id", item.id).put("dueAt", item.dueAt).put("message", item.message))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(ITEMS, array.toString()).apply()
    }

    internal fun notificationText(intent: Intent): String =
        intent.getStringExtra(EXTRA_TEXT).orEmpty()

    internal fun notificationId(intent: Intent): Int =
        intent.getIntExtra(EXTRA_ID, 7001)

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
        val id = JarvisReminders.notificationId(intent)
        val message = JarvisReminders.notificationText(intent)
        if (message.isBlank()) return
        JarvisReminders.complete(context, id)
        postReminder(context, id, message)
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            JarvisReminders.restorePending(context)
        }
    }
}

private fun postReminder(context: Context, id: Int, message: String) {
    JarvisReminders.createChannel(context)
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
    manager.notify(id, notification)
}
