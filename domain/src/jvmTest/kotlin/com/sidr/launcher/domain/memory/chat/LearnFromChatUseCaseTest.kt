package com.sidr.launcher.domain.memory.chat

import com.sidr.launcher.core.testing.FakeChatMemoryStore
import com.sidr.launcher.core.testing.FakeChatStore
import com.sidr.launcher.core.testing.FakeGenerativeAiEngine
import com.sidr.launcher.domain.ai.AiChunk
import com.sidr.launcher.domain.ai.AiError
import com.sidr.launcher.domain.ai.AiRequest
import com.sidr.launcher.domain.ai.AiStopReason
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearnFromChatUseCaseTest {
    private var answer: (AiRequest) -> List<AiChunk> = { said("NONE") }
    private val requests = mutableListOf<AiRequest>()
    private val engine = FakeGenerativeAiEngine(script = { requests += it; answer(it) })
    private val chats = FakeChatStore()
    private val memory = FakeChatMemoryStore()
    private val useCase = LearnFromChatUseCase(engine, chats, memory)

    private fun said(text: String, reason: AiStopReason = AiStopReason.COMPLETE) = listOf(AiChunk.Text(text), AiChunk.Completed(reason))
    private val facts get() = memory.state.value.facts.map { it.text }
    private suspend fun chat(question: String): ChatId = (chats.start(question) as OperationResult.Success).value

    @Test
    fun `the model's lines add, correct and drop facts, and anything else changes nothing`() = runTest {
        memory.add("Живёт в Казани")
        memory.add("Учит турецкий")
        val chat = chat("Я Али, переехал в Стамбул, про турецкий забудь")

        answer = { said("Вот что я нашёл:\nADD: Зовут\t Али\n- CHANGE 1: Живёт в Стамбуле\nDROP 2\nCHANGE 9: нет такого\nADD: \nDROP все") }
        assertEquals(Learned(saved = listOf("Зовут Али", "Живёт в Стамбуле"), forgotten = listOf("Учит турецкий", "Живёт в Казани")), useCase.learn(chat))
        assertEquals(listOf("Живёт в Стамбуле", "Зовут Али"), facts)

        answer = { said("ADD: зовут али\nADD: ${"я".repeat(ChatMemory.MAX_FACT_CHARS + 1)}") }
        assertEquals(Learned(), useCase.learn(chat))
        assertEquals(2, facts.size)

        repeat(ChatMemory.MAX_FACTS - 2) { memory.add("факт $it") }
        answer = { said("ADD: лишний") }
        assertEquals(Learned(), useCase.learn(chat))
        assertEquals(ChatMemory.MAX_FACTS, facts.size)

        answer = { said("ADD: вместо него\nDROP 3") }
        assertEquals("what is dropped makes room", Learned(listOf("вместо него"), listOf("факт 0")), useCase.learn(chat))
    }

    @Test
    fun `only the lines asked for are read, not prose that begins like one`() = runTest {
        memory.add("Живёт в Казани")
        val chat = chat("Я Али")
        answer = { said("Adding facts: none\nAdded: имя\nADD 3 кота\nCHANGE: Живёт в Омске\nDropped 1\nDROP 1 and more\nADD: NONE\nCHANGE 1: none.\nNONE") }
        assertEquals(Learned(), useCase.learn(chat))
        answer = { said("**`add: Любит 3 вещи: чай, хлеб, соль`**\r\n") }
        assertEquals(Learned(saved = listOf("Любит 3 вещи: чай, хлеб, соль")), useCase.learn(chat))
        answer = { said("**ADD:** Зовут Али\n- **CHANGE 1**: <Живёт в Омске>") }
        assertEquals(Learned(saved = listOf("Зовут Али", "Живёт в Омске"), forgotten = listOf("Живёт в Казани")), useCase.learn(chat))
        answer = { said((1..9).joinToString("\n") { "ADD: факт $it" }) }
        assertEquals("one answer cannot fill the memory", 5, useCase.learn(chat).saved.size)
    }

    @Test
    fun `a fact the user corrected while the model was answering is neither replaced nor dropped`() = runTest {
        memory.add("Живёт в Казани")
        val chat = chat("Я переехал")
        listOf("CHANGE 1: Живёт в Омске", "DROP 1").forEachIndexed { index, line ->
            val own = "Живёт в Стамбуле $index"
            answer = {
                memory.state.value = memory.state.value.let { it.copy(facts = it.facts.map { fact -> fact.copy(text = own) }) }
                said(line)
            }
            assertEquals(Learned(), useCase.learn(chat))
            assertEquals(listOf(own), facts)
        }
    }

    /** `DOC-AML-1` */
    @Test
    fun `what is sent is the last question of that chat, the reply before it and the facts`() = runTest {
        chat("SENTINEL-OTHER")
        val chat = chat("SENTINEL-FIRST")
        chats.putReply(chat, "Вы вегетарианец?", ReplyState.COMPLETE)
        chats.ask(chat, "да")
        chats.putReply(chat, "SENTINEL-REPLY", ReplyState.COMPLETE)
        memory.add("Зовут Али")
        memory.instruct("SENTINEL-RULE")

        useCase.learn(chat)

        val sent = requests.single()
        assertEquals(LearnFromChatUseCase.INSTRUCTION, sent.system)
        assertEquals(
            "Saved facts:\n1. Зовут Али\n\nThe assistant had said:\nВы вегетарианец?\n\nThe user wrote:\nда",
            sent.messages.single().content,
        )
        assertFalse("SENTINEL" in sent.toString())
    }

    @Test
    fun `nothing is asked while the memory is off or unreadable, and nothing is written once it is switched off`() = runTest {
        val chat = chat("Я Али")
        memory.turn(on = false)
        useCase.learn(chat)
        memory.turn(on = true)
        memory.failing = true
        useCase.learn(chat)
        assertTrue(requests.isEmpty())
        memory.failing = false

        answer = {
            memory.state.value = memory.state.value.copy(on = false)
            said("ADD: Зовут Али")
        }
        assertEquals(Learned(), useCase.learn(chat))
        assertTrue(facts.isEmpty())
    }

    @Test
    fun `what the user says about themselves is asked for, faith and health included, and secrets never are`() {
        val asked = LearnFromChatUseCase.INSTRUCTION
        assertTrue(asked, "faith, health, views" in asked.substringBefore("Answer only"))
        assertFalse(asked, "Save nothing about" in asked)
        assertTrue(asked, "Never save passwords, card numbers or ID numbers" in asked)
    }

    @Test
    fun `a failed or cut answer teaches nothing`() = runTest {
        val chat = chat("Я Али")
        listOf(
            listOf(AiChunk.Text("ADD: Зовут Али"), AiChunk.Failed(AiError.Timeout)),
            said("ADD: Зовут Али, живёт в Ста", AiStopReason.MAX_TOKENS),
        ).forEach { chunks ->
            answer = { chunks }
            assertEquals(Learned(), useCase.learn(chat))
        }
        assertTrue(facts.isEmpty())
    }
}
