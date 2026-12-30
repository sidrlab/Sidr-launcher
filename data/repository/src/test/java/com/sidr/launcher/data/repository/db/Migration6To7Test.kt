package com.sidr.launcher.data.repository.db

import android.app.Application
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.sidr.launcher.data.repository.db.entity.AliasEntity
import com.sidr.launcher.data.repository.db.migrations.Migration6To7
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Schema 6 → 7 inside the JVM gate, against the committed `6.json` and `7.json`: the chats survive, the memory works. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Migration6To7Test {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), SidrDatabase::class.java)

    @Test
    fun `a version-6 database keeps its chats and takes facts and instructions`() = runTest {
        helper.createDatabase(TEST_DB, 6).use { v6 ->
            v6.execSQL("INSERT INTO aliases (phrase, target_type, target_package, created_at) VALUES ('телега', 'app', 'net.fixture.zantor', 5)")
            v6.execSQL("INSERT INTO chat (id, title, updated_at) VALUES (3, 'привет', 7)")
            v6.execSQL("INSERT INTO chat_turn (chat_id, role, text, state) VALUES (3, 'user', 'привет', 'complete')")
        }
        helper.runMigrationsAndValidate(TEST_DB, 7, true, Migration6To7).close()

        val room = Room.databaseBuilder(ApplicationProvider.getApplicationContext<Application>(), SidrDatabase::class.java, TEST_DB)
            .addMigrations(Migration6To7)
            .allowMainThreadQueries()
            .build()
        helper.closeWhenFinished(room)

        assertEquals(AliasEntity("телега", "app", "net.fixture.zantor", 5), room.aliasDao().findByPhrase("телега"))
        assertEquals(
            OperationResult.Success(listOf(ChatTurn(AiRole.USER, "привет"))),
            ChatStoreImpl(room.chatDao(), Dispatchers.Unconfined).turns(ChatId(3)),
        )
        val memory = ChatMemoryStoreImpl(room.chatMemoryDao(), Dispatchers.Unconfined)
        assertEquals(OperationResult.Success(ChatMemory()), memory.read())
        assertEquals(OperationResult.Success(Unit), memory.add("я Али"))
        assertEquals(OperationResult.Success(Unit), memory.instruct("кратко"))
    }

    private companion object {
        const val TEST_DB = "sidr-migration-6-7-test"
    }
}
