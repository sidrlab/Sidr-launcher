package com.sidr.launcher.data.repository.db

import android.app.Application
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.sidr.launcher.data.repository.db.entity.AliasEntity
import com.sidr.launcher.data.repository.db.entity.LearnedPlanEntity
import com.sidr.launcher.data.repository.db.migrations.Migration5To6
import com.sidr.launcher.data.repository.db.migrations.Migration6To7
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Schema 5 → 6 inside the JVM gate, against the committed `5.json` and `6.json`: what the user taught survives, chats work. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Migration5To6Test {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), SidrDatabase::class.java)

    @Test
    fun `a version-5 database keeps what was taught and takes chats`() = runTest {
        helper.createDatabase(TEST_DB, 5).use { v5 ->
            v5.execSQL("INSERT INTO aliases (phrase, target_type, target_package, created_at) VALUES ('телега', 'app', 'net.fixture.zantor', 5)")
            v5.execSQL("INSERT INTO learned_plans (form, template_json, streak, confirmations, confirmed_at) VALUES ('сотри …', '{}', 3, 4, 6)")
        }
        helper.runMigrationsAndValidate(TEST_DB, 6, true, Migration5To6).close()

        val room = Room.databaseBuilder(ApplicationProvider.getApplicationContext<Application>(), SidrDatabase::class.java, TEST_DB)
            .addMigrations(Migration5To6, Migration6To7)
            .allowMainThreadQueries()
            .build()
        helper.closeWhenFinished(room)

        assertEquals(AliasEntity("телега", "app", "net.fixture.zantor", 5), room.aliasDao().findByPhrase("телега"))
        assertEquals(LearnedPlanEntity("сотри …", "{}", 3, 4, 6), room.learnedPlanDao().find("сотри …"))
        val store = ChatStoreImpl(room.chatDao(), Dispatchers.Unconfined)
        val chat = (store.start("привет") as OperationResult.Success).value
        assertEquals(OperationResult.Success(listOf(ChatTurn(AiRole.USER, "привет"))), store.turns(chat))
    }

    private companion object {
        const val TEST_DB = "sidr-migration-5-6-test"
    }
}
