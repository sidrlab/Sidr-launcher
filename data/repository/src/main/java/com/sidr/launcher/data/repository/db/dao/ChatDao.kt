package com.sidr.launcher.data.repository.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.sidr.launcher.data.repository.db.entity.ChatEntity
import com.sidr.launcher.data.repository.db.entity.ChatTurnEntity
import kotlinx.coroutines.flow.Flow

/** The `chat` and `chat_turn` tables. A turn for a chat that is gone violates the foreign key and throws. */
@Dao
abstract class ChatDao {

    @Query("SELECT * FROM chat ORDER BY updated_at DESC, id DESC")
    abstract fun observeChats(): Flow<List<ChatEntity>>

    @Query("SELECT id FROM chat ORDER BY updated_at DESC, id DESC LIMIT 1")
    abstract suspend fun latest(): Long?

    @Query("SELECT * FROM chat_turn WHERE chat_id = :chat ORDER BY id")
    abstract suspend fun turns(chat: Long): List<ChatTurnEntity>

    @Query("SELECT text FROM chat_turn WHERE chat_id = :chat")
    abstract suspend fun texts(chat: Long): List<String>

    @Query("UPDATE chat SET title = :title WHERE id = :chat")
    abstract suspend fun rename(chat: Long, title: String)

    @Query("DELETE FROM chat WHERE id = :chat")
    abstract suspend fun delete(chat: Long)

    @Insert
    protected abstract suspend fun insert(chat: ChatEntity): Long

    @Insert
    protected abstract suspend fun insert(turn: ChatTurnEntity)

    @Query("UPDATE chat SET updated_at = :now WHERE id = :chat")
    protected abstract suspend fun touch(chat: Long, now: Long)

    @Query("SELECT * FROM chat_turn WHERE chat_id = :chat ORDER BY id LIMIT 1 OFFSET :index")
    protected abstract suspend fun turnAt(chat: Long, index: Int): ChatTurnEntity?

    @Query("DELETE FROM chat_turn WHERE chat_id = :chat AND id >= :first")
    protected abstract suspend fun deleteFrom(chat: Long, first: Long)

    @Query("UPDATE chat SET title = :to WHERE id = :chat AND title = :from")
    protected abstract suspend fun retitle(chat: Long, from: String, to: String)

    @Query(
        "DELETE FROM chat_turn WHERE chat_id = :chat AND role = 'assistant' " +
            "AND id > (SELECT MAX(id) FROM chat_turn WHERE chat_id = :chat AND role = 'user')",
    )
    protected abstract suspend fun deleteLastReply(chat: Long)

    @Transaction
    open suspend fun start(chat: ChatEntity, question: (Long) -> ChatTurnEntity): Long =
        insert(chat).also { insert(question(it)) }

    @Transaction
    open suspend fun ask(question: ChatTurnEntity, now: Long) {
        insert(question)
        touch(question.chatId, now)
    }

    /** The chat's title follows its first question unless the user has named the chat. */
    @Transaction
    open suspend fun reask(question: ChatTurnEntity, index: Int, now: Long, title: (String) -> String) {
        val earlier = turnAt(question.chatId, index)
        check(earlier?.role == question.role) { "no question at $index" }
        deleteFrom(question.chatId, earlier!!.id)
        if (index == 0) retitle(question.chatId, from = title(earlier.text), to = title(question.text))
        ask(question, now)
    }

    @Transaction
    open suspend fun putReply(reply: ChatTurnEntity) {
        deleteLastReply(reply.chatId)
        insert(reply)
    }
}
