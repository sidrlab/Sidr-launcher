package com.sidr.launcher.doctrine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * `DOC-AML-1`: a chat's text leaves the device only as that chat's own request. Turns are read through `ChatStore`, and
 * these are its only holders in production code — the use case that sends one chat, the assistant's screen model, the store
 * itself and its wiring. The bridge, the agent and suggestions have no way to a chat; a new holder is a decision, made here.
 */
class ChatTurnsReadGuardTest {
    private val root = File("..").canonicalFile

    @Test
    fun `chats are read only by the assistant and the use case that asks for its reply`() {
        val holders = root.walkTopDown()
            .onEnter { it.name != "build" && !it.name.startsWith(".") }
            .filter { it.extension == "kt" && Regex("/src/(main|[a-z]+Main)/").containsMatchIn(it.path) }
            .filterNot { "/core/testing/" in it.path }
            .filter { file ->
                file.readLines().any { line ->
                    val code = line.trim()
                    !code.startsWith("*") && !code.startsWith("//") && !code.startsWith("/*") &&
                        Regex("""\b(ChatStore|ChatStoreImpl|ChatDao)\b""").containsMatchIn(code)
                }
            }
            .map { it.name }.toSortedSet()
        assertEquals(
            sortedSetOf(
                "AssistantViewModel.kt", "ChatDao.kt", "ChatStore.kt", "ChatStoreImpl.kt", "DatabaseModule.kt",
                "GenerateReplyUseCase.kt", "GenerationProvidesModule.kt", "MemoryBindsModule.kt", "SidrDatabase.kt",
            ),
            holders,
        )
    }
}
