package com.sidr.launcher.data.repository.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v6 -> v7: adds what the assistant knows in every chat (`chat_fact`, `chat_setup`). The tables are new, so no data moves. The
 * statements are those of the generated `schemas/7.json`; `Migration6To7Test` validates against it in the JVM gate.
 */
val Migration6To7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `chat_fact` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `text` TEXT NOT NULL)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `chat_setup` (`id` INTEGER NOT NULL, `memory_on` INTEGER NOT NULL, " +
                "`instructions` TEXT NOT NULL, PRIMARY KEY(`id`))",
        )
    }
}
