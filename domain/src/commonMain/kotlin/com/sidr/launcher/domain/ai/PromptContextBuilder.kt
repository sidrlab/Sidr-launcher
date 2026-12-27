package com.sidr.launcher.domain.ai

import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.memory.chat.ChatMemory

/**
 * Assembles the outbound chat request from the only context allowed to leave the device (Fork P5-3, fail-closed): the turns
 * of **one** chat **verbatim**, a short static [systemPrompt], what holds for every chat ([ChatMemory]) and the output
 * limit. No device / usage / calendar / location / contacts / clipboard context is assembled — the positive allow-list lives in [OutboundContextPolicy.ALLOWED], and there is
 * no overload that accepts a context bag: adding context is a deliberate edit here.
 *
 * Pure: stdlib only.
 */
class PromptContextBuilder(
    private val systemPrompt: String = DEFAULT_SYSTEM_PROMPT,
    private val maxOutputTokens: Int = DEFAULT_MAX_OUTPUT_TOKENS,
    private val maxChatChars: Int = DEFAULT_MAX_CHAT_CHARS,
) {
    /**
     * The request that asks for a reply to the last question in [turns]; `null` when there is none. An existing reply to that
     * question is left out — it is the one being replaced. A long chat goes from its end, whole turns only, within
     * [maxChatChars]; the last question always goes. Neighbouring turns of one role (a question that got no reply, then
     * another) go as one message, because some providers refuse two in a row. The model is left `null`: the configured one.
     */
    fun build(turns: List<ChatTurn>, memory: ChatMemory = ChatMemory()): AiRequest? {
        val asked = turns.filter { it.text.isNotBlank() }.dropLastWhile { it.role == AiRole.ASSISTANT }
        if (asked.isEmpty()) return null

        var chars = asked.last().text.length
        val recent = asked.dropLast(1).takeLastWhile { turn ->
            chars += turn.text.length
            chars <= maxChatChars
        } + asked.last()

        val messages = mutableListOf<AiMessage>()
        recent.dropWhile { it.role == AiRole.ASSISTANT }.forEach { turn ->
            val previous = messages.lastOrNull()
            if (previous?.role == turn.role) {
                messages[messages.lastIndex] = previous.copy(content = previous.content + "\n\n" + turn.text)
            } else {
                messages += AiMessage(turn.role, turn.text)
            }
        }
        return AiRequest(messages = messages, system = system(memory), maxOutputTokens = maxOutputTokens)
    }

    private fun system(memory: ChatMemory): String = buildString {
        append(systemPrompt)
        if (memory.instructions.isNotBlank()) append("\n\n").append(INSTRUCTIONS_HEADING).append('\n').append(memory.instructions.trim())
        append("\n\n").append(if (memory.on) MEMORY_ON else MEMORY_OFF)
        if (memory.on && memory.facts.isNotEmpty()) {
            append('\n').append(FACTS_HEADING)
            memory.facts.forEach { append("\n- ").append(it.text) }
        }
    }

    companion object {
        /**
         * Short, static, context-free assistant instruction. It carries **no** denylist term and
         * **no** device/user context, and pins **no** model name (the model is free-text config). [OutboundContextPolicy.FORBIDDEN_CONTEXT_TERMS] is guard-scanned over this text.
         */
        const val DEFAULT_SYSTEM_PROMPT: String =
            "You are the Sidr launcher assistant. Answer the user clearly and concisely."

        /** Without these the model says that it remembers nothing between chats, or that it does when it does not. */
        const val MEMORY_ON: String =
            "You have a memory shared by all of the user's chats: the app saves lasting facts from what they write by itself, and " +
                "you will know them in every other chat. Never say that you remember only this chat."
        const val MEMORY_OFF: String =
            "Your memory shared between chats is switched off in the app's settings: you know only this chat. Say so if the user " +
                "asks you to remember something."

        /** Our words before the user's; under the same scan as [DEFAULT_SYSTEM_PROMPT]. */
        const val INSTRUCTIONS_HEADING: String = "The user's own instructions for every chat:"
        const val FACTS_HEADING: String = "What it holds now; use it when it matters:"

        /** Output budget — guidance, not a hard pin. A reply that hits it is kept and marked as cut. */
        const val DEFAULT_MAX_OUTPUT_TOKENS: Int = 2048

        /** About 10–16 thousand tokens: fits common context windows and bounds what one question costs the user. */
        const val DEFAULT_MAX_CHAT_CHARS: Int = 40_000
    }
}
