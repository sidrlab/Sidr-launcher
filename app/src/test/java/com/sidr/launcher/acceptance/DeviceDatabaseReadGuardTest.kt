package com.sidr.launcher.acceptance

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * A command in our documents that reads the phone's database must read the database, not a stale image of it.
 * Room writes to a WAL, so the main file alone is the state as of the last checkpoint. On 2026-09-10 such a read
 * failed a working product; the same read can call a table empty while the user's raw command is on disk.
 *
 * The unit is a fenced block, the thing a person copies. The scanned directories are declared as inputs in
 * `app/build.gradle.kts`: widen both together.
 */
class DeviceDatabaseReadGuardTest {

    private val repoRoot = File("..")
    private val docDirs = DOC_DIRS.map { File(repoRoot, it) }

    private data class Block(val file: String, val startLine: Int, val text: String)

    /** Every fenced code block of those documents, with the file and line that opens it. */
    private val blocks: List<Block> by lazy {
        assertTrue(
            "$DOC_DIRS not found. If they moved, this guard and its `inputs.dir` declarations in " +
                "app/build.gradle.kts move with them.",
            docDirs.all { it.isDirectory },
        )
        docDirs.asSequence()
            .flatMap { it.walkTopDown() }
            .filter { it.isFile && it.extension == "md" }
            .flatMap { file -> fencedBlocks(file.name, file.readLines()) }
            .toList()
    }

    private fun fencedBlocks(name: String, lines: List<String>): List<Block> {
        val out = mutableListOf<Block>()
        var start = -1
        val buffer = StringBuilder()
        lines.forEachIndexed { index, line ->
            if (line.trimStart().startsWith("```")) {
                if (start < 0) {
                    start = index + 1
                    buffer.setLength(0)
                } else {
                    out += Block(name, start, buffer.toString())
                    start = -1
                }
            } else if (start >= 0) {
                buffer.append(line).append('\n')
            }
        }
        return out
    }

    /**
     * The guard proper. A block that reads the Room database must pull the write-ahead log with it,
     * or delegate to the script that does.
     */
    @Test
    fun `a checklist block that reads the agent database also pulls the write-ahead log`() {
        val offenders = blocks
            .filter { DB_PATH in it.text }
            .filterNot { WAL_PATH in it.text || PULL_SCRIPT in it.text }
            .map { "${it.file}:${it.startLine}" }

        assertTrue(
            "These fenced blocks read $DB_PATH without pulling $WAL_PATH: $offenders.\n" +
                "Room runs this database in WAL mode, so the main file alone is the database as of " +
                "the last checkpoint — it can report a deleted session as present, and an existing " +
                "session (with the user's raw goal_text) as absent. Pull the pair, or call " +
                "$PULL_SCRIPT.",
            offenders.isEmpty(),
        )
    }

    /** Scanning documents that no longer read the database would assert nothing. */
    @Test
    fun `the scan is not vacuous - at least one block reads the agent database`() {
        assertTrue(
            "No fenced block under $DOC_DIRS reads the agent database, by $PULL_SCRIPT or by $DB_PATH. Either it " +
                "was renamed (update the constants here) or this guard guards nothing and should be deleted.",
            blocks.any { DB_PATH in it.text || PULL_SCRIPT in it.text },
        )
    }

    /**
     * The other way a checklist command produces no evidence — measured on the SM-A325F 2026-09-05:
     * `run-as: exec failed for sqlite3: No such file or directory`. Android 13 exposes no `sqlite3`
     * binary to this app's `run-as` context, so any block that asks the device to run one stops the
     * owner at the first item that reads the trace. Loud rather than silent, but still a checklist
     * that cannot produce what it asks for.
     */
    @Test
    fun `no checklist block runs sqlite3 on the device`() {
        val offenders = blocks
            .filter { block ->
                block.text.lineSequence().any { "run-as" in it && "sqlite3" in it }
            }
            .map { "${it.file}:${it.startLine}" }

        assertTrue(
            "These fenced blocks invoke sqlite3 through run-as: $offenders. The SM-A325F has no " +
                "sqlite3 reachable that way (measured 2026-09-05). Pull the files and query the copy " +
                "with the SDK's own sqlite3 at \$ANDROID_HOME/platform-tools/sqlite3.",
            offenders.isEmpty(),
        )
    }

    private companion object {
        val DOC_DIRS = listOf("docs/agents", "docs/specs")
        const val DB_PATH = "databases/sidr_history.db"
        const val WAL_PATH = "databases/sidr_history.db-wal"
        const val PULL_SCRIPT = "tools/device/pull-agent-db.sh"
    }
}
