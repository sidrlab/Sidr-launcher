package com.sidr.launcher.domain.memory.chat

import com.sidr.launcher.core.testing.FakeChatMemoryStore
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatMemoryTest {

    @Test
    fun `a request to remember gives the user's own words`() {
        mapOf(
            "Запомни, что меня зовут Али" to "меня зовут Али",
            "запомни что я не ем мясо." to "я не ем мясо.",
            "Запомните, пожалуйста, что офис на Лесной" to "офис на Лесной",
            "Пожалуйста, запомни: код от домофона 12" to "код от домофона 12",
            "ЗАПОМНИ это: рост 180" to "рост 180",
            "запомни мой рост 180" to "мой рост 180",
            "запомни, что жена —\n  Анна" to "жена — Анна",
            "Remember that I'm vegetarian" to "I'm vegetarian",
            "please remember: the code is 12" to "the code is 12",
            "Remember my wife's name is Anna" to "my wife's name is Anna",
            "Unutma ki toplantı salı günü" to "toplantı salı günü",
            "Şunu hatırla: adım Ali" to "adım Ali",
            "Adımın Ali olduğunu unutma" to "Adımın Ali olduğunu",
            "Adım Ali, bunu aklında tut." to "Adım Ali",
            "Annemin Ankara'da yaşadığını unutma!" to "Annemin Ankara'da yaşadığını",
            "Remember that I'm vegetarian. What can I cook tonight?" to "I'm vegetarian.",
            "Запомни, что я не ем мясо! Что приготовить? Или заказать?" to "я не ем мясо!",
        ).forEach { (message, fact) -> assertEquals(message, fact, RememberRequest.factIn(message)) }
    }

    @Test
    fun `other messages ask for nothing`() {
        listOf(
            "", "Как запомнить, что угодно?", "Запомнилось, что было жарко", "Запомни", "запомни это", "запомни, что…",
            "Ты помнишь, что я не ем мясо?", "Remember when we met", "Remember that film?", "remember", "remember that",
            "I remember that day", "Hatırlıyor musun?", "unutma", "Bunu unutma!", "Unutmak istiyorum",
            "Запомни, что я люблю?", "Beni unutma", "Süt almayı unutma", "Bana bir e-posta yaz, konu satırı eklemeyi unutma",
        ).forEach { assertNull(it, RememberRequest.factIn(it)) }
    }

    @Test
    fun `a fact is kept once, and not past the ceilings or while the memory is off`() = runTest {
        val store = FakeChatMemoryStore()
        suspend fun ask(message: String): RememberOutcome? {
            assertTrue(store.rememberWhenAsked(message) is OperationResult.Success)
            return store.state.value.outcome(message)
        }

        assertEquals(RememberOutcome.KEPT, ask("запомни, что я Али"))
        assertEquals(RememberOutcome.KEPT, ask("Запомни: Я АЛИ"))
        assertNull(ask("как меня зовут?"))
        assertEquals(RememberOutcome.TOO_LONG, ask("запомни, что " + "я".repeat(ChatMemory.MAX_FACT_CHARS + 1)))
        assertEquals(listOf("я Али"), store.state.value.facts.map { it.text })

        store.turn(on = false)
        assertEquals(RememberOutcome.OFF, ask("запомни, что я живу в Казани"))
        assertEquals("still kept", RememberOutcome.KEPT, ask("запомни, что я Али"))
        store.turn(on = true)
        assertNull("not kept, and could be", store.state.value.outcome("запомни, что я живу в Казани"))

        repeat(ChatMemory.MAX_FACTS - 1) { assertEquals(RememberOutcome.KEPT, ask("запомни, что число $it")) }
        assertEquals(RememberOutcome.FULL, ask("запомни, что это лишнее"))
        assertEquals(ChatMemory.MAX_FACTS, store.state.value.facts.size)

        store.failing = true
        assertTrue(store.rememberWhenAsked("запомни, что диск сломан") is OperationResult.Failure)
    }
}
