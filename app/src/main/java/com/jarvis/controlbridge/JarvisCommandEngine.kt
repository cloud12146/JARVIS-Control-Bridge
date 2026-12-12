package com.jarvis.controlbridge

import android.content.Context
import android.content.Intent

/**
 * Deterministic, permission-respecting command parser.
 * It deliberately handles only explicit, low-risk commands; everything else
 * remains a question for the AI rather than being guessed as a phone action.
 */
object JarvisCommandEngine {
    sealed class Command {
        data class OpenApp(val label: String, val packageName: String) : Command()
        data object Back : Command()
        data object Home : Command()
        data class ClickText(val text: String) : Command()
        data class TypeText(val text: String) : Command()
    }

    data class Execution(val handled: Boolean, val success: Boolean, val message: String)

    private data class App(val label: String, val packageName: String, val aliases: List<String>)

    private val apps = listOf(
        App("WhatsApp", "com.whatsapp", listOf("whatsapp", "व्हाट्सएप")),
        App("Instagram", "com.instagram.android", listOf("instagram", "insta", "इंस्टाग्राम")),
        App("YouTube", "com.google.android.youtube", listOf("youtube", "यूट्यूब")),
        App("Chrome", "com.android.chrome", listOf("chrome", "क्रोम")),
        App("Google", "com.google.android.googlequicksearchbox", listOf("google", "गूगल")),
        App("Maps", "com.google.android.apps.maps", listOf("maps", "google maps", "map", "मैप")),
        App("Facebook", "com.facebook.katana", listOf("facebook", "fb", "फेसबुक")),
        App("Telegram", "org.telegram.messenger", listOf("telegram", "टेलीग्राम")),
        App("Play Store", "com.android.vending", listOf("play store", "playstore", "प्ले स्टोर")),
        App("Gmail", "com.google.android.gm", listOf("gmail", "जीमेल")),
        App("Spotify", "com.spotify.music", listOf("spotify", "स्पॉटिफाई")),
        App("Settings", "com.android.settings", listOf("settings", "setting", "सेटिंग", "सेटिंग्स"))
    )

    fun parse(raw: String): Command? {
        val text = normalize(raw)
        if (text.isBlank() || text.length > 500) return null

        if (text in setOf("back", "go back", "press back", "peeche jao", "peechhe jao", "वापस जाओ", "पीछे जाओ")) {
            return Command.Back
        }
        if (text in setOf("home", "go home", "open home", "home screen", "होम", "होम स्क्रीन पर जाओ")) {
            return Command.Home
        }

        val click = Regex("^(?:click text|tap text|screen par|स्क्रीन पर)\\s+(.+?)(?:\\s+(?:click karo|tap karo|dabao|दबाओ|पर क्लिक करो))?$")
            .find(text)?.groupValues?.get(1)?.trim()
        if (!click.isNullOrBlank() && click.length <= 100) return Command.ClickText(click)

        val type = Regex("^(?:type|enter text|likho|लिखो|टाइप करो)\\s+(.+)$")
            .find(text)?.groupValues?.get(1)?.trim()
        if (!type.isNullOrBlank() && type.length <= 1000) return Command.TypeText(type)

        val hasOpenVerb = listOf("open", "launch", "start", "kholo", "khol do", "chalao", "खोलो", "खोल दो", "चलाओ")
            .any { text.contains(it) }
        if (!hasOpenVerb) return null
        val app = apps.firstOrNull { item -> item.aliases.any { text.contains(it) } }
        return app?.let { Command.OpenApp(it.label, it.packageName) }
    }

    fun execute(context: Context, command: Command): Execution = when (command) {
        is Command.OpenApp -> {
            val intent = context.packageManager.getLaunchIntentForPackage(command.packageName)
            if (intent == null) Execution(true, false, "${command.label} is not installed or Android has hidden it.")
            else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(intent) }
                    .fold(
                        { Execution(true, true, "${command.label} opened.") },
                        { Execution(true, false, "Could not open ${command.label}: ${it.message ?: "error"}") }
                    )
            }
        }
        Command.Back -> {
            val service = JarvisAccessibilityService.instance
            Execution(true, service?.performBack() == true,
                if (service == null) "Screen-control Accessibility permission enable karo." else "Back action sent.")
        }
        Command.Home -> {
            val service = JarvisAccessibilityService.instance
            Execution(true, service?.performHome() == true,
                if (service == null) "Screen-control Accessibility permission enable karo." else "Home action sent.")
        }
        is Command.ClickText -> {
            val service = JarvisAccessibilityService.instance
            val performed = service?.clickVisibleText(command.text) == true
            Execution(true, performed, when {
                service == null -> "Screen-control Accessibility permission enable karo."
                performed -> "Clicked visible text: ${command.text}"
                else -> "Visible clickable text nahi mila: ${command.text}"
            })
        }
        is Command.TypeText -> {
            val service = JarvisAccessibilityService.instance
            val performed = service?.typeIntoFocusedField(command.text) == true
            Execution(true, performed, when {
                service == null -> "Screen-control Accessibility permission enable karo."
                performed -> "Text focused field mein type ho gaya. Send nahi kiya."
                else -> "Koi focused text field nahi mila; kuch type nahi hua."
            })
        }
    }

    private fun normalize(value: String): String = value.trim().lowercase()
        .replace(Regex("[.!?,]+$"), "")
        .replace(Regex("\\s+"), " ")
}
