package com.sidr.launcher.data.repository.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** One fact the user asked the assistant to remember (schema v7), in the order of [id]. */
@Entity(tableName = "chat_fact")
data class ChatFactEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "text") val text: String,
)

/** The one row of what holds for every chat (schema v7); no row yet means these defaults. */
@Entity(tableName = "chat_setup")
data class ChatSetupEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Long = ONLY,
    @ColumnInfo(name = "memory_on") val memoryOn: Boolean = true,
    @ColumnInfo(name = "instructions") val instructions: String = "",
) {
    companion object {
        const val ONLY = 1L
    }
}
