package com.jarvis.controlbridge

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Private on-device memory: recent conversation plus explicit user-approved notes.
 * Notes are sent to the configured AI provider as context only when the user chats.
 */
object JarvisMemory {
    private const val PREFS = "jarvis_private_memory"
    private const val KEY_HISTORY = "conversation_history"
    private const val KEY_FACTS = "user_approved_notes"
    private const val MAX_MESSAGES = 20
    private const val MAX_FACTS = 30
    private const val MAX_FACT_CHARS = 300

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
        for (i in start until current.length()) current.optJSONObject(i)?.let { next.put(it) }
        next.put(JSONObject().put("role", role).put("content", content.take(1800)))
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_HISTORY, next.toString()).apply()
    }

    @Synchronized
    fun rememberFact(context: Context, note: String): Boolean {
        val clean = note.trim().replace(Regex("\\s+"), " ").take(MAX_FACT_CHARS)
        if (clean.isBlank()) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = runCatching { JSONArray(prefs.getString(KEY_FACTS, "[]")) }.getOrElse { JSONArray() }
        val notes = (0 until current.length()).mapNotNull { current.optString(it).takeIf(String::isNotBlank) }.toMutableList()
        if (notes.any { it.equals(clean, ignoreCase = true) }) return true
        notes.add(clean)
        val next = JSONArray()
        notes.takeLast(MAX_FACTS).forEach { next.put(it) }
        prefs.edit().putString(KEY_FACTS, next.toString()).apply()
        return true
    }

    @Synchronized
    fun facts(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_FACTS, "[]")
        val array = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        return (0 until array.length()).mapNotNull { array.optString(it).takeIf(String::isNotBlank) }
    }


    @Synchronized
    fun updateFact(context: Context, index: Int, note: String): Boolean {
        val clean = note.trim().replace(Regex("\\s+"), " ").take(MAX_FACT_CHARS)
        if (clean.isBlank()) return false
        val notes = facts(context).toMutableList()
        if (index !in notes.indices) return false
        if (notes.indices.any { it != index && notes[it].equals(clean, ignoreCase = true) }) return false
        notes[index] = clean
        val next = JSONArray()
        notes.forEach { next.put(it) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_FACTS, next.toString()).apply()
        return true
    }

    @Synchronized
    fun deleteFact(context: Context, index: Int): Boolean {
        val notes = facts(context).toMutableList()
        if (index !in notes.indices) return false
        notes.removeAt(index)
        val next = JSONArray()
        notes.forEach { next.put(it) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_FACTS, next.toString()).apply()
        return true
    }

    fun memoryContext(context: Context): String = facts(context).joinToString("\\n") { "- $it" }

    @Synchronized
    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY_HISTORY).remove(KEY_FACTS).apply()
    }
}
