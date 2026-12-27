package com.sidr.launcher.data.repository.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One chat with the assistant (schema v6). [title] is the beginning of its first question until the user names it. */
@Entity(tableName = "chat")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "updated_at") val updatedAtEpochMs: Long,
)

/**
 * One question or reply, in the order of [id]. [role] is `user` / `assistant`, [state] a `ReplyState` name in lower case.
 * Deleting the chat deletes its turns.
 */
@Entity(
    tableName = "chat_turn",
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["id"],
            childColumns = ["chat_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("chat_id")],
)
data class ChatTurnEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "chat_id") val chatId: Long,
    @ColumnInfo(name = "role") val role: String,
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "state") val state: String,
)
