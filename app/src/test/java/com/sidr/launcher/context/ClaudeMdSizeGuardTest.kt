package com.sidr.launcher.context

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * `CLAUDE.md` is loaded into every session and every subagent, and twice it grew back to 98 KB because each close added
 * a paragraph. A red guard means «move text out»; raising the ceiling is the owner's decision. Bytes, because that is
 * what `wc -c` says.
 */
class ClaudeMdSizeGuardTest {

    private val claudeMd = File("../CLAUDE.md")

    @Test
    fun `CLAUDE md exists at the repo root`() {
        assertTrue(
            "CLAUDE.md not found at ${claudeMd.absolutePath}; an absent file must not pass as a small one.",
            claudeMd.isFile,
        )
    }

    @Test
    fun `CLAUDE md stays under its size ceiling`() {
        val bytes = claudeMd.length()
        assertTrue(
            "CLAUDE.md is $bytes bytes, over the ceiling of $CEILING_BYTES. Move text to an ADR in docs/adr/, " +
                "ai-context/known-debt.md, docs/agents/, docs/architecture.md or a skill in .claude/skills/.",
            bytes <= CEILING_BYTES,
        )
    }

    private companion object {
        const val CEILING_BYTES = 12_000L
    }
}
