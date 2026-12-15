package com.jarvis.controlbridge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JarvisCommandEngineTest {
    @Test fun parsesEnglishAndHinglishAppLaunches() {
        assertTrue(JarvisCommandEngine.parse("open whatsapp") is JarvisCommandEngine.Command.OpenApp)
        assertTrue(JarvisCommandEngine.parse("WhatsApp kholo") is JarvisCommandEngine.Command.OpenApp)
        assertTrue(JarvisCommandEngine.parse("youtube chalao") is JarvisCommandEngine.Command.OpenApp)
    }

    @Test fun parsesNavigationCommands() {
        assertTrue(JarvisCommandEngine.parse("back") is JarvisCommandEngine.Command.Back)
        assertTrue(JarvisCommandEngine.parse("पीछे जाओ") is JarvisCommandEngine.Command.Back)
        assertTrue(JarvisCommandEngine.parse("home") is JarvisCommandEngine.Command.Home)
    }

    @Test fun parsesNaturalLanguageReminders() {
        val reminder = JarvisCommandEngine.parse("remind me in 10 minutes to drink water") as JarvisCommandEngine.Command.SetReminder
        assertEquals(10, reminder.minutes)
        assertEquals("drink water", reminder.message)
        val hinglish = JarvisCommandEngine.parse("15 minute baad pani peena yaad dilana") as JarvisCommandEngine.Command.SetReminder
        assertEquals(15, hinglish.minutes)
        assertEquals("pani peena", hinglish.message)
    }

    @Test fun parsesExplicitWebSearchRequests() {
        val search = JarvisCommandEngine.parse("search web for latest RBI rules") as JarvisCommandEngine.Command.SearchWeb
        assertEquals("latest rbi rules", search.query)
        val hindi = JarvisCommandEngine.parse("internet par GST rules khojo") as JarvisCommandEngine.Command.SearchWeb
        assertEquals("gst rules", hindi.query)
    }

    @Test fun parsesDocumentPickerCommand() {
        assertTrue(JarvisCommandEngine.parse("choose document") is JarvisCommandEngine.Command.OpenDocument)
        assertTrue(JarvisCommandEngine.parse("file kholo") is JarvisCommandEngine.Command.OpenDocument)
    }

    @Test fun parsesScreenActionsWithoutGuessing() {
        val click = JarvisCommandEngine.parse("click text Settings") as JarvisCommandEngine.Command.ClickText
        assertEquals("settings", click.text)
        val type = JarvisCommandEngine.parse("type Hello world") as JarvisCommandEngine.Command.TypeText
        assertEquals("hello world", type.text)
        assertNull(JarvisCommandEngine.parse("whatsapp"))
        assertNull(JarvisCommandEngine.parse("do something magical"))
    }
}
