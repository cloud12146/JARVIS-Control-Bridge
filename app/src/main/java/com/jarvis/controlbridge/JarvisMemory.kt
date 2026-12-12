package com.jarvis.controlbridge

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Small on-device conversation memory. Only recent chat turns are retained.
 * Data stays in this app's private SharedPreferences.
 */
object JarvisMemory {
    private const val PREFS = "jarvis_private_memory"
    private const val KEY_HISTORY = "conversation_history"
    private const val MAX_MESSAGES = 20

    @Synchronized
    fun history(context: Context): JSONArray {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_HISTORY, null) ?: return JSONArray()
        return runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
    }

    @Synchronized
    fun remember(context: Context, role: String, content: String) {
        if (role != "user" && role != "assistant") return
        if (content.isBlank()) return
        val current = history(context)
        val next = JSONArray()
        val start = (current.length() - (MAX_MESSAGES - 1)).coerceAtLeast(0)
        for (i in start until current.length()) {
            current.optJSONObject(i)?.let { next.put(it) }
        }
        next.put(JSONObject().put("role", role).put("content", content))
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_HISTORY, next.toString()).apply()
    }

    @Synchronized
    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY_HISTORY).apply()
    }
}
