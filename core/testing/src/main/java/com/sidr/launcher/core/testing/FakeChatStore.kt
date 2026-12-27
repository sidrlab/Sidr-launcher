package com.sidr.launcher.core.testing

import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.Chat
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatStore
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.result.OperationError
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

/** In-memory [ChatStore]; the last entry of [rows] is the newest chat. With [failing] every operation is a Failure. As
 * with the Room store, a cancelled caller gets nothing done; [beforeReply] can hold a reply's write open. */
class FakeChatStore(var failing: Boolean = false) : ChatStore {
    var beforeReply: suspend () -> Unit = {}
    private val state = MutableStateFlow<Map<ChatId, List<ChatTurn>>>(linkedMapOf())
    private val names = MutableStateFlow<Map<ChatId, String>>(emptyMap())
    private var nextId = 1L

    val rows: Map<ChatId, List<ChatTurn>> get() = state.value

    private suspend fun <T> result(block: () -> T): OperationResult<T> {
        currentCoroutineContext().ensureActive()
        return if (failing) OperationResult.Failure(OperationError.UnknownError("io")) else OperationResult.Success(block())
    }

    private fun write(chat: ChatId, turns: List<ChatTurn>) {
        state.value = state.value - chat + (chat to turns)
    }

    override fun observeChats(query: String): Flow<List<Chat>> = combine(state, names) { rows, names ->
        rows.map { (id, turns) -> Chat(id, names[id] ?: turns.first().text) to turns }
            .filter { (chat, turns) -> (turns.map { it.text } + chat.title).any { it.contains(query, ignoreCase = true) } }
            .map { it.first }.reversed()
    }

    override suspend fun latest() = result { state.value.keys.lastOrNull() }

    override suspend fun turns(chat: ChatId) = result { state.value[chat].orEmpty() }

    override suspend fun start(question: String) = result {
        ChatId(nextId++).also { write(it, listOf(ChatTurn(AiRole.USER, question))) }
    }

    override suspend fun ask(chat: ChatId, question: String) = result {
        write(chat, state.value.getValue(chat) + ChatTurn(AiRole.USER, question))
    }

    override suspend fun reask(chat: ChatId, index: Int, question: String) = result {
        check(rows.getValue(chat)[index].role == AiRole.USER)
        write(chat, rows.getValue(chat).take(index) + ChatTurn(AiRole.USER, question))
    }

    override suspend fun rename(chat: ChatId, title: String) = result { names.value += chat to title }

    override suspend fun putReply(chat: ChatId, text: String, state: ReplyState): OperationResult<Unit> {
        beforeReply()
        val turns = rows[chat] ?: return OperationResult.Failure(OperationError.UnknownError("no such chat"))
        return result { write(chat, turns.dropLastWhile { it.role == AiRole.ASSISTANT } + ChatTurn(AiRole.ASSISTANT, text, state)) }
    }

    override suspend fun delete(chat: ChatId) = result { state.value = state.value - chat }
}
