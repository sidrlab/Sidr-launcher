package com.sidr.launcher.data.repository.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.sidr.launcher.data.repository.db.entity.ChatFactEntity
import com.sidr.launcher.data.repository.db.entity.ChatSetupEntity
import kotlinx.coroutines.flow.Flow

/** The `chat_fact` and `chat_setup` tables. */
@Dao
abstract class ChatMemoryDao {

    @Query("SELECT * FROM chat_fact ORDER BY id")
    abstract fun observeFacts(): Flow<List<ChatFactEntity>>

    @Query("SELECT * FROM chat_setup")
    abstract fun observeSetup(): Flow<ChatSetupEntity?>

    @Query("SELECT * FROM chat_fact ORDER BY id")
    abstract suspend fun facts(): List<ChatFactEntity>

    @Query("SELECT * FROM chat_setup")
    abstract suspend fun setup(): ChatSetupEntity?

    @Insert
    abstract suspend fun add(fact: ChatFactEntity)

    @Query("UPDATE chat_fact SET text = :text WHERE id = :id")
    abstract suspend fun correct(id: Long, text: String)

    @Query("DELETE FROM chat_fact WHERE id = :id")
    abstract suspend fun forget(id: Long)

    @Upsert
    protected abstract suspend fun put(setup: ChatSetupEntity)

    @Transaction
    open suspend fun change(change: (ChatSetupEntity) -> ChatSetupEntity) = put(change(setup() ?: ChatSetupEntity()))
}
