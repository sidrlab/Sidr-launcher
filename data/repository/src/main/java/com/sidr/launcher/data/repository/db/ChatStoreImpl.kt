package com.sidr.launcher.data.repository.db

import com.sidr.launcher.core.common.di.IoDispatcher
import com.sidr.launcher.data.repository.db.dao.ChatDao
import com.sidr.launcher.data.repository.db.entity.ChatEntity
import com.sidr.launcher.data.repository.db.entity.ChatTurnEntity
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.Chat
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatStore
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.result.OperationError
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Room-backed [ChatStore]. Suspend operations never throw; no cap — a chat stays until the user deletes it. */
class ChatStoreImpl @Inject constructor(
    private val dao: ChatDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ChatStore {

    // Compared here and not by SQLite, whose LIKE ignores the case of ASCII letters only. One chat's text at a time.
    override fun observeChats(query: String): Flow<List<Chat>> = dao.observeChats().map { rows ->
        val sought = query.trim()
        rows.filter { row ->
            sought.isEmpty() || row.title.contains(sought, ignoreCase = true) ||
                dao.texts(row.id).any { it.contains(sought, ignoreCase = true) }
        }.map { Chat(ChatId(it.id), it.title) }
    }.flowOn(ioDispatcher)

    override suspend fun latest(): OperationResult<ChatId?> = io { dao.latest()?.let(::ChatId) }

    override suspend fun turns(chat: ChatId): OperationResult<List<ChatTurn>> = io {
        dao.turns(chat.value).map { row ->
            ChatTurn(
                role = if (row.role == USER) AiRole.USER else AiRole.ASSISTANT,
                text = row.text,
                state = ReplyState.entries.first { it.name.lowercase() == row.state },
            )
        }
    }

    override suspend fun start(question: String): OperationResult<ChatId> = io {
        val chat = ChatEntity(title = question.title(), updatedAtEpochMs = System.currentTimeMillis())
        ChatId(dao.start(chat) { id -> row(id, USER, question, ReplyState.COMPLETE) })
    }

    override suspend fun ask(chat: ChatId, question: String): OperationResult<Unit> = io {
        dao.ask(row(chat.value, USER, question, ReplyState.COMPLETE), now = System.currentTimeMillis())
    }

    override suspend fun reask(chat: ChatId, index: Int, question: String): OperationResult<Unit> = io {
        val row = row(chat.value, USER, question, ReplyState.COMPLETE)
        dao.reask(row, index, now = System.currentTimeMillis()) { it.title() }
    }

    override suspend fun putReply(chat: ChatId, text: String, state: ReplyState): OperationResult<Unit> = io {
        dao.putReply(row(chat.value, ASSISTANT, text, state))
    }

    override suspend fun rename(chat: ChatId, title: String): OperationResult<Unit> = io { dao.rename(chat.value, title.title()) }

    override suspend fun delete(chat: ChatId): OperationResult<Unit> = io { dao.delete(chat.value) }

    private fun row(chat: Long, role: String, text: String, state: ReplyState) =
        ChatTurnEntity(chatId = chat, role = role, text = text, state = state.name.lowercase())

    /** The first line, short enough for a list row; never half of a surrogate pair. */
    private fun String.title(): String =
        trim().lineSequence().first().take(TITLE_CHARS).let { if (it.last().isHighSurrogate()) it.dropLast(1) else it }

    private suspend fun <T> io(block: suspend () -> T): OperationResult<T> = withContext(ioDispatcher) {
        try {
            OperationResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            OperationResult.Failure(OperationError.UnknownError(reason = "db_chat_failed"))
        }
    }

    private companion object {
        const val USER = "user"
        const val ASSISTANT = "assistant"
        const val TITLE_CHARS = 80
    }
}
