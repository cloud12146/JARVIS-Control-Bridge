package com.jarvis.controlbridge

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GroqClient {
    private const val ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
    private const val MODEL = "openai/gpt-oss-20b"

    fun ask(apiKey: String, prompt: String): String {
        require(apiKey.isNotBlank()) { "Groq API key is not configured." }
        require(prompt.isNotBlank()) { "Message is empty." }
        val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 45000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            val body = JSONObject()
                .put("model", MODEL)
                .put("messages", JSONArray().put(
                    JSONObject()
                        .put("role", "system")
                        .put("content", "Tum JARVIS ho. Hindi/Hinglish mein seedhe, natural aur chhote jawab do. Faltu explanation mat do.")
                ).put(JSONObject().put("role", "user").put("content", prompt)))
                .put("max_tokens", 300)
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (code !in 200..299) {
                val message = runCatching { JSONObject(response).optJSONObject("error")?.optString("message") }.getOrNull()
                throw IllegalStateException(message?.takeIf { it.isNotBlank() } ?: "Groq request failed (HTTP $code).")
            }
            val choices = JSONObject(response).optJSONArray("choices")
            val content = choices?.optJSONObject(0)?.optJSONObject("message")?.optString("content")
            return content?.takeIf { it.isNotBlank() } ?: "Mujhe response nahi mila."
        } finally {
            connection.disconnect()
        }
    }
}
