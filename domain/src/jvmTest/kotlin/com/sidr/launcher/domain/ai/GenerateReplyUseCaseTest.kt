package com.sidr.launcher.domain.ai

import com.sidr.launcher.core.testing.FakeChatMemoryStore
import com.sidr.launcher.core.testing.FakeChatStore
import com.sidr.launcher.core.testing.FakeGenerativeAiEngine
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerateReplyUseCaseTest {
    private val scripted = listOf(AiChunk.Text("Hello!"), AiChunk.Completed(AiStopReason.COMPLETE))
    private val engine = FakeGenerativeAiEngine(chunks = scripted)
    private val chats = FakeChatStore()
    private val memory = FakeChatMemoryStore()
    private val useCase = GenerateReplyUseCase(engine, chats, memory, PromptContextBuilder())

    private suspend fun start(question: String): ChatId = (chats.start(question) as OperationResult.Success).value

    @Test
    fun `the engine gets the chat's own turns and its chunks come back`() = runTest {
        val chat = start("show my calendar")
        chats.putReply(chat, "I cannot see it.", ReplyState.COMPLETE)
        chats.ask(chat, "why?")

        assertEquals(scripted, useCase.generate(chat).toList())
        assertEquals(PromptContextBuilder().build(chats.rows.getValue(chat)), engine.lastRequest)
        assertEquals(listOf("show my calendar", "I cannot see it.", "why?"), engine.lastRequest!!.messages.map { it.content })
        assertNull("the model is the configured one", engine.lastRequest!!.model)
    }

    @Test
    fun `another chat never leaves the device`() = runTest {
        val other = start("SENTINEL-QUESTION")
        chats.putReply(other, "SENTINEL-REPLY", ReplyState.COMPLETE)
        val chat = start("hi")

        useCase.generate(chat).toList()

        assertFalse("SENTINEL" in engine.lastRequest.toString())
    }

    /** `DOC-AML-1`: what holds for every chat goes — not a forgotten fact, and no fact while the memory is off. */
    @Test
    fun `facts and instructions go with the question, a forgotten fact and a switched-off memory do not`() = runTest {
        val chat = start("hi")
        suspend fun sent(): String {
            useCase.generate(chat).toList()
            assertEquals(listOf("hi"), engine.lastRequest!!.messages.map { it.content })
            return engine.lastRequest!!.system!!
        }
        val ours = PromptContextBuilder.DEFAULT_SYSTEM_PROMPT
        assertEquals("$ours\n\n${PromptContextBuilder.MEMORY_ON}", sent())

        memory.add("SENTINEL-CAT")
        memory.add("SENTINEL-DOG")
        memory.instruct("SENTINEL-RULE")
        assertEquals(
            "$ours\n\n${PromptContextBuilder.INSTRUCTIONS_HEADING}\nSENTINEL-RULE" +
                "\n\n${PromptContextBuilder.MEMORY_ON}\n${PromptContextBuilder.FACTS_HEADING}\n- SENTINEL-CAT\n- SENTINEL-DOG",
            sent(),
        )

        memory.forget(memory.state.value.facts.first().id)
        assertFalse("SENTINEL-CAT" in sent())
        assertTrue("SENTINEL-DOG" in sent())

        memory.turn(on = false)
        assertFalse("SENTINEL-DOG" in sent())
        assertTrue("the instructions do not depend on the memory", "SENTINEL-RULE" in sent())

        memory.instruct("")
        assertEquals("$ours\n\n${PromptContextBuilder.MEMORY_OFF}", sent())
    }

    @Test
    fun `an unreadable memory asks nothing`() = runTest {
        val chat = start("hi")
        memory.failing = true
        assertTrue(useCase.generate(chat).toList().single() is AiChunk.Failed)
        assertNull(engine.lastRequest)
    }

    @Test
    fun `a chat that cannot be read or has no question asks nothing`() = runTest {
        assertTrue(useCase.generate(ChatId(77)).toList().single() is AiChunk.Failed)
        chats.failing = true
        assertTrue(useCase.generate(ChatId(1)).toList().single() is AiChunk.Failed)
        assertNull(engine.lastRequest)
    }
}
