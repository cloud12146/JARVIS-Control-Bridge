package com.jarvis.controlbridge

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject

class JarvisNotificationService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        if (sbn.packageName == packageName) return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString()?.take(120).orEmpty()
        val text = (extras.getCharSequence("android.bigText")
            ?: extras.getCharSequence("android.text"))?.toString()?.take(500).orEmpty()
        if (title.isBlank() && text.isBlank()) return

        // Keep a small, on-device-only digest. Nothing is uploaded to the AI provider automatically.
        val prefs = getSharedPreferences("jarvis_notification_digest", MODE_PRIVATE)
        val items = runCatching { JSONArray(prefs.getString("items", "[]")) }.getOrElse { JSONArray() }
        items.put(JSONObject().apply {
            put("app", sbn.packageName)
            put("title", title)
            put("text", text)
            put("time", sbn.postTime)
        })
        val trimmed = JSONArray()
        for (i in maxOf(0, items.length() - 30) until items.length()) trimmed.put(items.getJSONObject(i))
        prefs.edit().putString("items", trimmed.toString()).apply()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = Unit
}
