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

    @Test fun parsesScreenActionsWithoutGuessing() {
        val click = JarvisCommandEngine.parse("click text Settings") as JarvisCommandEngine.Command.ClickText
        assertEquals("Settings", click.text)
        val type = JarvisCommandEngine.parse("type Hello world") as JarvisCommandEngine.Command.TypeText
        assertEquals("Hello world", type.text)
        assertNull(JarvisCommandEngine.parse("whatsapp"))
        assertNull(JarvisCommandEngine.parse("do something magical"))
    }
}
