package com.sidr.launcher.di

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** A migration that `DatabaseModule` does not name wipes the database of a debug build and crashes a release one. */
class MigrationsWiredTest {
    private val root = File("..").canonicalFile

    @Test
    fun `every migration is given to the database`() {
        val written = File(root, "data/repository/src/main/java/com/sidr/launcher/data/repository/db/migrations")
            .listFiles { file -> file.extension == "kt" }!!.map { it.nameWithoutExtension }.sorted()
        val module = File(root, "app/src/main/java/com/sidr/launcher/di/DatabaseModule.kt").readText()
        val given = module.substringAfter(".addMigrations(").substringBefore(")").split(",").map { it.trim() }.sorted()
        assertEquals(written, given)
    }
}
