package com.sidr.launcher.data.repository.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v5 -> v6: adds the assistant's chats (`chat`, `chat_turn`). The tables are new, so no data moves. The statements are those
 * of the generated `schemas/6.json`; `Migration5To6Test` validates against it in the JVM gate.
 */
val Migration5To6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `chat` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`title` TEXT NOT NULL, `updated_at` INTEGER NOT NULL)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `chat_turn` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`chat_id` INTEGER NOT NULL, `role` TEXT NOT NULL, `text` TEXT NOT NULL, `state` TEXT NOT NULL, " +
                "FOREIGN KEY(`chat_id`) REFERENCES `chat`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_turn_chat_id` ON `chat_turn` (`chat_id`)")
    }
}
