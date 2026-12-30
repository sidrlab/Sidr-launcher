package com.sidr.launcher.context

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Holds `ai-context/decisions-orientation.md`, the page of decisions in force, beside the files of `docs/adr/`.
 * Such a page rots in two ways: it grows until nobody reads it whole, or a new ADR never gets its line.
 * Whether a line is true stays with the session that closes the slice.
 */
class DecisionsOrientationGuardTest {

    private val repoRoot = File("..")
    private val map = File(repoRoot, "ai-context/decisions-orientation.md")
    private val adrDir = File(repoRoot, "docs/adr")

    @Test
    fun `the decision map stays short enough to be read whole`() {
        assertTrue("${map.path} not found; an absent file must not pass as a small one.", map.isFile)
        assertTrue(
            "decisions-orientation.md is ${map.length()} bytes, over the ceiling of $CEILING_BYTES. Shorten its " +
                "lines or drop a replaced decision; raising the ceiling is an owner decision.",
            map.length() <= CEILING_BYTES,
        )
    }

    @Test
    fun `the decision map lists exactly the ADR files in force`() {
        val adrs = adrDir.listFiles { file -> file.extension == "md" }.orEmpty().toList()
        assertTrue("No ADR files under ${adrDir.path}.", adrs.isNotEmpty())

        val unmarked = adrs.filterNot { it.startsAnyLine(IN_FORCE) || it.startsAnyLine(REPLACED) }.map { it.name }
        assertEquals("An ADR says «$IN_FORCE» or «$REPLACED» at the start of a line.", emptyList<String>(), unmarked)

        val inForce = adrs.filterNot { it.startsAnyLine(REPLACED) }.map { it.name }.toSet()
        val listed = ADR_LINK.findAll(map.readText()).map { it.groupValues[1] }.toSet()
        assertEquals("The map and the ADR files in force differ (docs/agents/adr.md).", inForce, listed)
    }

    private fun File.startsAnyLine(mark: String) = readLines().any { it.startsWith(mark) }

    private companion object {
        const val CEILING_BYTES = 12_000L
        const val IN_FORCE = "**Действует.**"
        const val REPLACED = "**Заменён**"
        val ADR_LINK = Regex("""\(\.\./docs/adr/([^)/]+\.md)\)""")
    }
}
