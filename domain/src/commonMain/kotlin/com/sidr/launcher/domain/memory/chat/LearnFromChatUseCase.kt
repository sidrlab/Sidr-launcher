package com.sidr.launcher.domain.memory.chat

import com.sidr.launcher.domain.ai.AiChunk
import com.sidr.launcher.domain.ai.AiMessage
import com.sidr.launcher.domain.ai.AiRequest
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.ai.AiStopReason
import com.sidr.launcher.domain.ai.GenerativeAiEngine
import com.sidr.launcher.domain.ai.PromptContextBuilder
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatStore
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** What one question changed in the memory: the facts [saved], and the ones [forgotten] or replaced by a correction. */
data class Learned(val saved: List<String> = emptyList(), val forgotten: List<String> = emptyList()) {
    operator fun plus(other: Learned): Learned = Learned(saved + other.saved, forgotten + other.forgotten)
}

/**
 * The assistant's memory fills itself, as in ChatGPT and Claude (owner, 2026-12-28): after a question is answered the model is
 * asked, apart from the chat, what in it is worth knowing in the user's other chats. It only proposes lines; what is written is
 * decided here — one line each, within the ceilings of [ChatMemory], no fact twice. While the memory is off nothing is asked.
 */
class LearnFromChatUseCase(
    private val engine: GenerativeAiEngine,
    private val chats: ChatStore,
    private val memory: ChatMemoryStore,
) {
    private val oneAtATime = Mutex()

    /** Learns from the last question of [chat]. A failure learns nothing. */
    suspend fun learn(chat: ChatId): Learned {
        val turns = (chats.turns(chat) as? OperationResult.Success)?.value.orEmpty()
        return oneAtATime.withLock {
            val known = known() ?: return Learned()
            val request = request(turns, known) ?: return Learned()
            val answer = answer(request) ?: return Learned()
            // What goes, goes first: a full memory then has room for what takes its place.
            val lines = answer.lineSequence().mapNotNull(LINE::find).toList().sortedBy { !it.groupValues[1].equals("DROP", ignoreCase = true) }
            lines.fold(Learned()) { learned, line -> apply(line, known, learned) }
        }
    }

    /** The facts, while the memory is on and can be read. */
    private suspend fun known(): List<Fact>? = (memory.read() as? OperationResult.Success)?.value?.takeIf { it.on }?.facts

    private fun request(turns: List<ChatTurn>, known: List<Fact>): AiRequest? {
        val asked = turns.dropLastWhile { it.role == AiRole.ASSISTANT }
        val question = asked.lastOrNull()?.text?.takeIf { it.isNotBlank() } ?: return null
        val before = asked.dropLast(1).lastOrNull()?.takeIf { it.role == AiRole.ASSISTANT }?.text.orEmpty()
        val content = buildString {
            append("Saved facts:")
            if (known.isEmpty()) append(" none")
            known.forEachIndexed { index, fact -> append("\n${index + 1}. ${fact.text}") }
            if (before.isNotBlank()) append("\n\nThe assistant had said:\n").append(before.takeLast(MAX_BEFORE_CHARS))
            append("\n\nThe user wrote:\n").append(question.take(MAX_QUESTION_CHARS))
        }
        return AiRequest(
            messages = listOf(AiMessage(AiRole.USER, content)),
            system = INSTRUCTION,
            maxOutputTokens = PromptContextBuilder.DEFAULT_MAX_OUTPUT_TOKENS,
        )
    }

    /** The whole answer, or `null`: a cut one may end in half a fact. */
    private suspend fun answer(request: AiRequest): String? {
        val chunks = engine.generate(request).toList()
        val end = chunks.lastOrNull() as? AiChunk.Completed ?: return null
        if (end.stopReason == AiStopReason.MAX_TOKENS || end.stopReason == AiStopReason.REFUSAL) return null
        return chunks.filterIsInstance<AiChunk.Text>().joinToString("") { it.delta }
    }

    /** Does what one line of the answer says, if it still can be done, and adds it to [learned]. */
    private suspend fun apply(line: MatchResult, known: List<Fact>, learned: Learned): Learned {
        val (action, number, text) = line.destructured
        // Read again: the user may have switched the memory off or changed it while the model was answering.
        val now = known() ?: return learned
        val target = number.toIntOrNull()?.let { known.getOrNull(it - 1) }?.takeIf { it in now }
        if (action.equals("DROP", ignoreCase = true)) {
            if (target == null || memory.forget(target.id) !is OperationResult.Success) return learned
            return learned.copy(forgotten = learned.forgotten + target.text)
        }
        val adding = action.equals("ADD", ignoreCase = true)
        val fact = text.onOneLine().removeSurrounding("<", ">")
        val writable = learned.saved.size < MAX_SAVED && fact.any { it.isLetterOrDigit() } &&
            !fact.trimEnd('.').equals("NONE", ignoreCase = true) && fact.length <= ChatMemory.MAX_FACT_CHARS &&
            now.none { it.text.equals(fact, ignoreCase = true) }
        val written = when {
            !writable -> null
            adding -> if (now.size < ChatMemory.MAX_FACTS) memory.add(fact) else null
            else -> target?.let { memory.correct(it.id, fact) }
        }
        if (written !is OperationResult.Success) return learned
        // A corrected fact is a lost one too: the model may have named the wrong number.
        val replaced = if (adding) emptyList() else listOfNotNull(target?.text)
        return Learned(saved = learned.saved + fact, forgotten = learned.forgotten + replaced)
    }

    companion object {
        /** Only the forms we asked for, and the marks models put around them: «Adding facts: …» is not one. */
        private val LINE = Regex(
            "^[-*`\\s]*(ADD(?=[*`\\s]*:)|CHANGE(?=\\s*\\d+[*`\\s]*:)|DROP)\\s*(\\d*)[*`\\s]*(?::[*`\\s]*(.*?))?[*`\\s]*$",
            RegexOption.IGNORE_CASE,
        )
        private const val MAX_SAVED = 5
        private const val MAX_BEFORE_CHARS = 2_000
        private const val MAX_QUESTION_CHARS = 8_000

        /** Static and ours; under the same scan as the assistant's own instruction (`AiRequestGuardTest`). */
        const val INSTRUCTION: String =
            "You keep the memory that a personal assistant uses in all of its chats with one user. Decide whether what the user " +
                "wrote holds a lasting fact worth knowing in their other chats: their name, family, work, city, languages, tastes, " +
                "faith, health, views, how they like to be answered, long-running plans, or anything they ask to be remembered or " +
                "forgotten.\n" +
                "Answer only with lines of these forms, or with the word NONE:\n" +
                "ADD: <one short fact about the user, in the user's language>\n" +
                "CHANGE <number>: <that saved fact, corrected>\n" +
                "DROP <number>\n" +
                "Most messages hold nothing lasting: answer NONE. Do not save questions, one-off requests, what is already saved, " +
                "the assistant's words, or text the user only quotes or pastes. Use CHANGE when a saved fact is out of date, and " +
                "DROP only for what the user asks to forget. Save only what the user says about themselves, however short; never guess " +
                "it from what they ask about. Never save passwords, card numbers or ID numbers."
    }
}
