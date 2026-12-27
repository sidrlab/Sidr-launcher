package com.sidr.launcher.domain.chat

import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlin.jvm.JvmInline

@JvmInline
value class ChatId(val value: Long)

/** A chat in the list; [title] is the beginning of its first question until the user names it. */
data class Chat(val id: ChatId, val title: String)

/** How a reply ended. A question is always [COMPLETE]. */
enum class ReplyState {
    COMPLETE,

    /** Stopped by the user, by a failure or by the length limit: the text is what had arrived. */
    CUT,

    /** The model declined to answer. */
    REFUSED,
}

data class ChatTurn(val role: AiRole, val text: String, val state: ReplyState = ReplyState.COMPLETE)

/**
 * The user's chats with the assistant, kept on the device (owner, 2026-12-27). A question has at most one reply: a new one
 * replaces it. Turns are read for one chat at a time; the only readers that send them out are `GenerateReplyUseCase`
 * and `LearnFromChatUseCase` (`ChatTurnsReadGuardTest`).
 */
interface ChatStore {
    /**
     * Newest activity first; with a [query], only the chats whose title or turns contain it, whatever its case. A read failure
     * is the flow's exception.
     */
    fun observeChats(query: String = ""): Flow<List<Chat>>

    suspend fun latest(): OperationResult<ChatId?>

    /** Oldest first. */
    suspend fun turns(chat: ChatId): OperationResult<List<ChatTurn>>

    /** A new chat with its first question. There are no empty chats. */
    suspend fun start(question: String): OperationResult<ChatId>

    suspend fun ask(chat: ChatId, question: String): OperationResult<Unit>

    /**
     * Puts [question] in place of the question at [index] in [turns]; every turn after it is deleted. A Failure, with nothing
     * changed, when no question stands there.
     */
    suspend fun reask(chat: ChatId, index: Int, question: String): OperationResult<Unit>

    /** The reply to the chat's last question, in place of an earlier one. */
    suspend fun putReply(chat: ChatId, text: String, state: ReplyState): OperationResult<Unit>

    suspend fun rename(chat: ChatId, title: String): OperationResult<Unit>

    suspend fun delete(chat: ChatId): OperationResult<Unit>
}
