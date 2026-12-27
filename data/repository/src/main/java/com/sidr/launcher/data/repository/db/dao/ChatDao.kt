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

    @Query("DELETE FROM chat WHERE id = :chat")
    abstract suspend fun delete(chat: Long)

    @Insert
    protected abstract suspend fun insert(chat: ChatEntity): Long

    @Insert
    protected abstract suspend fun insert(turn: ChatTurnEntity)

    @Query("UPDATE chat SET updated_at = :now WHERE id = :chat")
    protected abstract suspend fun touch(chat: Long, now: Long)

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

    @Transaction
    open suspend fun putReply(reply: ChatTurnEntity) {
        deleteLastReply(reply.chatId)
        insert(reply)
    }
}
