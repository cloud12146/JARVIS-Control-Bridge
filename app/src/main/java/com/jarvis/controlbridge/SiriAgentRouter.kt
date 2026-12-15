package com.jarvis.controlbridge

/**
 * Free, on-device task router for Siri's specialist agent modes.
 *
 * Routing is deterministic and costs no API calls. The selected specialist
 * contributes focused instructions to the single configured AI request;
 * this class does not pretend to execute tools that Android has not granted.
 */
object SiriAgentRouter {
    enum class Agent(val displayName: String, val instruction: String) {
        PHONE(
            "Phone",
            "PHONE SPECIALIST: Help with Android phone use, app navigation, settings and device workflows. " +
                "Only describe actions the app actually supports. If an action needs Accessibility, microphone, contacts, " +
                "or another Android permission, say so. Never claim a phone action happened unless the app reports success."
        ),
        COMMUNICATION(
            "Communication",
            "COMMUNICATION SPECIALIST: Help draft messages, organize contact and communication tasks, and prepare call/SMS workflows. " +
                "Do not claim a message was sent or a call was placed. Require the user's explicit confirmation for communication actions."
        ),
        WORK(
            "Work",
            "WORK SPECIALIST: Help with business workflows, documents, PDFs, spreadsheets, GST/tax explanations, planning and writing. " +
                "Be accurate, distinguish general information from professional advice, and never claim to have edited or submitted a file unless a tool confirms it."
        ),
        RESEARCH(
            "Research",
            "RESEARCH SPECIALIST: Help investigate questions and structure research. You do not have live web access through this prompt alone. " +
                "Do not invent current facts, sources, links, prices or search results; clearly say when live research is needed."
        ),
        PERSONAL(
            "Personal",
            "PERSONAL SPECIALIST: Help with reminders, routines, planning and user-approved memory. " +
                "Do not claim a reminder or calendar event was saved unless the app confirms it."
        ),
        GENERAL(
            "General",
            "GENERAL ASSISTANT: Handle the user's request directly, in concise natural Hindi/Hinglish or the language they use. " +
                "If another specialist is more appropriate, answer from that specialist's perspective without claiming unavailable tools."
        )
    }

    data class Route(val agent: Agent) {
        val label: String get() = agent.displayName
        val instruction: String get() = agent.instruction
    }

    fun route(raw: String): Route {
        val text = raw.trim().lowercase()
        val communication = listOf(
            "call ", "phone ", "sms", "message", "whatsapp", "contact", "number bhej",
            "कॉल", "मैसेज", "संदेश", "फोन लगाओ", "बात कराओ"
        )
        val phone = listOf(
            "open ", "kholo", "khol do", "app ", "setting", "screen", "screenshot",
            "brightness", "wifi", "bluetooth", "volume", "flashlight", "torch",
            "पीछे जाओ", "होम स्क्रीन", "सेटिंग"
        )
        val work = listOf(
            "pdf", "document", "excel", "spreadsheet", "invoice", "gst", "gstr",
            "income tax", "itr", "audit", "business", "office", "report", "resume",
            "proposal", "फाइल", "दस्तावेज", "बिजनेस", "टैक्स"
        )
        val research = listOf(
            "search", "latest", "today", "current", "news", "research", "compare",
            "find online", "website", "internet", "source", "खोजो", "ताजा खबर", "आज का"
        )
        val personal = listOf(
            "remind", "reminder", "remember", "yaad rakh", "schedule", "routine",
            "plan my day", "tomorrow", "कल याद", "याद रखना", "रिमाइंडर"
        )

        val selected = when {
            communication.any(text::contains) -> Agent.COMMUNICATION
            phone.any(text::contains) -> Agent.PHONE
            work.any(text::contains) -> Agent.WORK
            research.any(text::contains) -> Agent.RESEARCH
            personal.any(text::contains) -> Agent.PERSONAL
            else -> Agent.GENERAL
        }
        return Route(selected)
    }
}
