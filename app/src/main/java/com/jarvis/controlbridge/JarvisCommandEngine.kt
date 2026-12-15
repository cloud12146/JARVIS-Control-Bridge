package com.jarvis.controlbridge

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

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
        data class SearchWeb(val query: String) : Command()
        data class SetReminder(val minutes: Int, val message: String) : Command()
        data object OpenDocument : Command()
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

        parseReminder(text)?.let { return it }
        if (text in setOf("choose document", "choose documents", "open document", "open file", "select file", "file kholo", "document kholo", "फाइल खोलो", "दस्तावेज खोलो")) {
            return Command.OpenDocument
        }
        val searchQuery = when {
            text.startsWith("search the web for ") -> text.removePrefix("search the web for ")
            text.startsWith("search web for ") -> text.removePrefix("search web for ")
            text.startsWith("search online for ") -> text.removePrefix("search online for ")
            text.startsWith("google search for ") -> text.removePrefix("google search for ")
            text.startsWith("internet par ") -> text.removePrefix("internet par ").removeSuffix(" khojo").removeSuffix(" dhundo")
            text.startsWith("web par ") -> text.removePrefix("web par ").removeSuffix(" khojo").removeSuffix(" dhundo")
            else -> ""
        }.trim()
        if (searchQuery.length in 2..250) return Command.SearchWeb(searchQuery)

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
        is Command.SearchWeb -> {
            val uri = Uri.Builder().scheme("https").authority("www.google.com")
                .path("/search").appendQueryParameter("q", command.query).build()
            val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching {
                context.startActivity(intent)
                Execution(true, true, "Web search khol diya: ${command.query}. Browser ke results Siri abhi automatically read nahi karti.")
            }.getOrElse { Execution(true, false, "Web search open nahi hua: ${it.message ?: "error"}") }
        }
        is Command.SetReminder -> {
            val scheduled = runCatching { JarvisReminders.schedule(context, command.minutes, command.message) }.getOrDefault(false)
            val notificationPermissionMissing = Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
            Execution(true, scheduled, when {
                !scheduled -> "Reminder schedule nahi ho saka. Time 1 minute se 7 din ke beech hona chahiye."
                notificationPermissionMissing -> "Reminder phone mein schedule ho gaya, lekin notification dikhane ke liye Siri notifications permission enable karo."
                else -> "Reminder set ho gaya: ${command.message} — ${command.minutes} minute baad."
            })
        }
        Command.OpenDocument -> {
            val activity = context as? Activity
            if (activity == null) {
                Execution(true, false, "Document picker sirf app screen se khul sakta hai.")
            } else {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                        "application/pdf", "text/plain",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "image/*"
                    ))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runCatching {
                    activity.startActivityForResult(intent, 4102)
                    Execution(true, true, "Document picker opened. File select karo; Siri pehle local preview dikhayegi.")
                }.getOrElse { Execution(true, false, "Document picker open nahi hua: ${it.message ?: "error"}") }
            }
        }
    }

    private fun parseReminder(text: String): Command.SetReminder? {
        val inPattern = Regex("^(?:remind me|set reminder|reminder)\\s+(?:in|after)\\s+(\\d{1,4})\\s+(minutes?|mins?|m|hours?|hrs?|h)\\s+(?:to|for)?\\s*(.+)$")
        val laterPattern = Regex("^(\\d{1,4})\\s+(minutes?|mins?|m|hours?|hrs?|h)\\s+(?:baad|later)\\s+(.+?)(?:\\s+yaad(?:\\s+dilana|\\s+rakhna))?$")
        val hindiPattern = Regex("^(?:mujhe\\s+)?(\\d{1,4})\\s+(minute|minutes|ghante|घंटे|मिनट)\\s+baad\\s+(.+?)(?:\\s+yaad\\s+dilana)?$")
        val match = inPattern.find(text) ?: laterPattern.find(text) ?: hindiPattern.find(text) ?: return null
        val amount = match.groupValues[1].toIntOrNull() ?: return null
        val unit = match.groupValues[2]
        val message = match.groupValues[3].trim().removeSuffix("yaad dilana").trim()
        if (message.isBlank() || message.length > 250) return null
        val minutes = if (unit.startsWith("h") || unit.startsWith("gh") || unit == "घंटे") amount * 60 else amount
        if (minutes !in 1..10080) return null
        return Command.SetReminder(minutes, message)
    }

    private fun normalize(value: String): String = value.trim().lowercase()
        .replace(Regex("[.!?,]+$"), "")
        .replace(Regex("\\s+"), " ")
}
