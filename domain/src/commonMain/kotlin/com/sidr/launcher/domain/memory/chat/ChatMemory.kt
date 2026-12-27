package com.sidr.launcher.domain.memory.chat

import kotlin.jvm.JvmInline

@JvmInline
value class FactId(val value: Long)

/** What the user asked the assistant to remember, in their own words. */
data class Fact(val id: FactId, val text: String)

/** What came of a «запомни, что…». */
enum class RememberOutcome { KEPT, OFF, TOO_LONG, FULL }

/**
 * What every chat knows (owner, 2026-12-27): the [facts] the user asked to remember and their own [instructions]. All of it goes
 * with every question, so the ceilings stand where it is written and nothing is left out in silence. With [on] false the facts
 * are kept and shown, but none goes and none is added; the instructions do not depend on it.
 */
data class ChatMemory(
    val on: Boolean = true,
    val facts: List<Fact> = emptyList(),
    val instructions: String = "",
) {
    /** What stands for [message] now; `null` when it asks for nothing, or its fact is not in the list and could be. */
    fun outcome(message: String): RememberOutcome? {
        val fact = RememberRequest.factIn(message) ?: return null
        return when {
            !on -> RememberOutcome.OFF
            facts.any { it.text.equals(fact, ignoreCase = true) } -> RememberOutcome.KEPT
            fact.length > MAX_FACT_CHARS -> RememberOutcome.TOO_LONG
            facts.size >= MAX_FACTS -> RememberOutcome.FULL
            else -> null
        }
    }

    companion object {
        const val MAX_FACTS: Int = 50
        const val MAX_FACT_CHARS: Int = 300
        const val MAX_INSTRUCTIONS_CHARS: Int = 1_500
    }
}
