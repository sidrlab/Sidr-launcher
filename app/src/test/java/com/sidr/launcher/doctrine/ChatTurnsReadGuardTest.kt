package com.sidr.launcher.doctrine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * `DOC-AML-1`: a chat's text leaves the device only as that chat's own request. Turns are read through `ChatStore`, and
 * these are its only holders in production code — the use cases that send one chat, the assistant's screen model, the store
 * itself and its wiring. What holds for every chat goes the same way, through `ChatMemoryStore`. The bridge, the agent
 * and suggestions have no way to either; a new holder is a decision, made here.
 */
class ChatTurnsReadGuardTest {
    private val root = File("..").canonicalFile

    /** The files of production code that name one of [names] outside a comment. */
    private fun holders(vararg names: String) = root.walkTopDown()
        .onEnter { it.name != "build" && !it.name.startsWith(".") }
        .filter { it.extension == "kt" && Regex("/src/(main|[a-z]+Main)/").containsMatchIn(it.path) }
        .filterNot { "/core/testing/" in it.path }
        .filter { file ->
            file.readLines().any { line ->
                val code = line.trim()
                !code.startsWith("*") && !code.startsWith("//") && !code.startsWith("/*") &&
                    Regex("""\b(${names.joinToString("|")})\b""").containsMatchIn(code)
            }
        }
        .map { it.name }.toSortedSet()

    @Test
    fun `chats are read only by the assistant and the use cases that ask for its reply and learn from it`() {
        assertEquals(
            sortedSetOf(
                "AssistantViewModel.kt", "ChatDao.kt", "ChatStore.kt", "ChatStoreImpl.kt", "DatabaseModule.kt",
                "GenerateReplyUseCase.kt", "GenerationProvidesModule.kt", "LearnFromChatUseCase.kt", "MemoryBindsModule.kt",
                "SidrDatabase.kt",
            ),
            holders("ChatStore", "ChatStoreImpl", "ChatDao"),
        )
    }

    /** The facts about the user and their instructions: the same two use cases, and the screen that shows them. */
    @Test
    fun `the chat memory is read only by the same use cases and its own screen`() {
        assertEquals(
            sortedSetOf(
                "ChatMemoryDao.kt", "ChatMemoryStore.kt", "ChatMemoryStoreImpl.kt", "ChatMemoryViewModel.kt",
                "DatabaseModule.kt", "GenerateReplyUseCase.kt", "GenerationProvidesModule.kt", "LearnFromChatUseCase.kt",
                "MemoryBindsModule.kt", "SidrDatabase.kt",
            ),
            holders("ChatMemoryStore", "ChatMemoryStoreImpl", "ChatMemoryDao"),
        )
    }

    /** Local-only mode is checked in the router: whoever holds the cloud engine itself could send past it. */
    @Test
    fun `the cloud engine is handed to the router alone`() {
        val wiring = File("src/main/java/com/sidr/launcher/di")
        val holders = wiring.walkTopDown().filter { it.extension == "kt" }
            .flatMap { Regex("fun (\\w+)\\(([^)]*)\\)").findAll(it.readText()) }
            .filter { "@CloudEngine" in it.groupValues[2] }.map { it.groupValues[1] }.toList()
        assertEquals(listOf("provideGenerativeRouter"), holders)
    }
}
