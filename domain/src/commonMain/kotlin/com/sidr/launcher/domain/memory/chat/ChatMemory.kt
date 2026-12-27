package com.sidr.launcher.domain.memory.chat

import kotlin.jvm.JvmInline

@JvmInline
value class FactId(val value: Long)

/** One lasting fact about the user, on one line. */
data class Fact(val id: FactId, val text: String)

/**
 * What every chat knows (owner, 2026-12-28): the [facts] the assistant has saved from what the user wrote, and the user's own
 * [instructions]. All of it goes with every question, so the ceilings stand where it is written and nothing is left out in
 * silence. With [on] false the facts are kept and shown, but none goes and none is added; the instructions do not depend on it.
 */
data class ChatMemory(
    val on: Boolean = true,
    val facts: List<Fact> = emptyList(),
    val instructions: String = "",
) {
    companion object {
        const val MAX_FACTS: Int = 50
        const val MAX_FACT_CHARS: Int = 300
        const val MAX_INSTRUCTIONS_CHARS: Int = 1_500
    }
}

/** A fact is one line of the list that is shown and sent. */
fun String.onOneLine(): String = trim().replace(Regex("\\s+"), " ")
