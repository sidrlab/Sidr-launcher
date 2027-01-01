package com.sidr.launcher.data.hiddenscreen.helper

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class HelperGateTest {
    private val sidr = 10_123
    private val settings = "com.android.settings"
    private val done = mutableListOf<String>()
    private var keyboard = false
    private var opens = true
    private var shows = true

    private val gate = HelperGate(sidr, object : Screen {
        override fun keyboardOpen() = keyboard
        override fun open(app: String) = opens.also { done += "open $app" }
        override fun show() = shows.also { done += "show" }
        override fun close() { done += "close" }
        override fun giveUpRights() { done += "give up" }
    })

    private fun ask(command: HelperCommand, app: String? = null, uid: Int = sidr) = gate.handle(uid, command.ordinal, app)

    @Test fun `nobody but Sidr is heard, not even the shell or the system`() {
        for (uid in listOf(0, 1000, 2000, sidr + 1)) for (command in HelperCommand.entries) {
            assertEquals(HelperAnswer.REFUSED, ask(command, settings, uid))
        }
        assertEquals(emptyList<String>(), done)
    }

    @Test fun `an unknown command does nothing`() {
        for (code in listOf(-1, HelperCommand.entries.size, 5_000)) assertEquals(HelperAnswer.REFUSED, gate.handle(sidr, code, settings))
        assertEquals(emptyList<String>(), done)
    }

    @Test fun `only an app with a written path is opened`() {
        for (app in listOf(null, "", "com.bank", "$settings/.Settings", "$settings; id")) {
            assertEquals(HelperAnswer.REFUSED, ask(HelperCommand.OPEN, app))
        }
        assertEquals(emptyList<String>(), done)
        assertEquals(HelperAnswer.DONE, ask(HelperCommand.OPEN, settings))
        assertEquals(listOf("open $settings"), done)
    }

    @Test fun `nothing opens while the person is typing`() {
        keyboard = true
        assertEquals(HelperAnswer.KEYBOARD_OPEN, ask(HelperCommand.OPEN, settings))
        assertEquals(emptyList<String>(), done)
    }

    @Test fun `an app that did not open leaves no screen behind`() {
        opens = false
        assertEquals(HelperAnswer.NOT_OPENED, ask(HelperCommand.OPEN, settings))
        assertEquals(listOf("open $settings", "close"), done)
    }

    @Test fun `nothing to show is said, and revoking closes the screen before the rights go`() {
        shows = false
        assertEquals(HelperAnswer.NOT_OPENED, ask(HelperCommand.SHOW))
        assertEquals(HelperAnswer.DONE, ask(HelperCommand.REVOKE))
        assertEquals(listOf("show", "close", "give up"), done)
    }

    /** An empty reply reads as zero, and zero must not mean success. */
    @Test fun `the first answer is a refusal`() = assertEquals(0, HelperAnswer.REFUSED.ordinal)

    /** The helper has the rights of `adb`: what it runs is this list, each by name, and no shell reads any of it. */
    @Test fun `the helper runs four tools and no command line`() {
        val sources = File("src/main/java/com/sidr/launcher/data/hiddenscreen/helper").listFiles { f -> f.extension == "kt" }!!
        val code = sources.joinToString("\n") { f -> f.readLines().filterNot { it.trim().startsWith("*") || it.trim().startsWith("/*") || it.trim().startsWith("//") }.joinToString("\n") }
        val runs = Regex("""(?<!fun )\brun\(\s*("[^)]*)\)""").findAll(code).map { it.groupValues[1].replace(Regex("\\s+"), " ").trim() }.toList()
        assertEquals(
            listOf("\"cmd\", \"activity\", \"display\", \"move-stack\"", "\"cmd\", \"activity\", \"start-activity\"", "\"dumpsys\", \"input_method\"", "\"pm\", \"revoke\", sidr, \"android.permission.WRITE_SECURE_SETTINGS\""),
            runs.map { run -> if (run.startsWith("\"cmd\"")) run.split(", ").take(if ("display\", \"move" in run) 4 else 3).joinToString(", ") else run }.sorted(),
        )
        assertEquals("one place that starts a process", 1, Regex("ProcessBuilder\\(|\\.exec\\(").findAll(code).count())
        assertEquals("no shell", 0, Regex("\"(/system/bin/)?sh\"|\"-c\", \"(?!android\\.intent\\.category)").findAll(code).count())
        assertEquals(listOf("OPEN", "SHOW", "CLOSE", "REVOKE"), HelperCommand.entries.map { it.name })
        assertEquals(setOf("com.android.settings"), HelperGate.APPS)
    }
}
