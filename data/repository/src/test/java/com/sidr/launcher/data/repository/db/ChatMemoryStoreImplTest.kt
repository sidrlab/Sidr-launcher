package com.sidr.launcher.data.repository.db

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.memory.chat.Fact
import com.sidr.launcher.domain.memory.chat.FactId
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class ChatMemoryStoreImplTest {
    private lateinit var db: SidrDatabase
    private lateinit var store: ChatMemoryStoreImpl

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Application>(), SidrDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        store = ChatMemoryStoreImpl(db.chatMemoryDao(), Dispatchers.Unconfined)
    }

    @After
    fun tearDown() = db.close()

    /** `DOC-AML-5`: a fact is corrected and forgotten alone; the switch and the instructions do not overwrite each other. */
    @Test
    fun `what the user wrote is kept, corrected and forgotten`() = runTest {
        assertEquals(ChatMemory(), store.observe().first())

        store.add("one")
        store.add("two")
        store.instruct("short answers")
        store.turn(on = false)
        store.correct(FactId(2), "three")
        val kept = ChatMemory(on = false, facts = listOf(Fact(FactId(1), "one"), Fact(FactId(2), "three")), instructions = "short answers")
        assertEquals(kept, store.observe().first())
        assertEquals(OperationResult.Success(kept), store.read())

        store.forget(FactId(1))
        store.turn(on = true)
        store.instruct("")
        assertEquals(ChatMemory(facts = listOf(Fact(FactId(2), "three"))), store.observe().first())
    }
}
