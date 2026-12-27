package com.sidr.launcher.data.repository.db

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sidr.launcher.core.testing.FakeGenerativeAiEngine
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.ai.GenerateReplyUseCase
import com.sidr.launcher.domain.ai.PromptContextBuilder
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class ChatStoreImplTest {
    private lateinit var db: SidrDatabase
    private lateinit var store: ChatStoreImpl

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Application>(), SidrDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        store = ChatStoreImpl(db.chatDao(), Dispatchers.Unconfined)
    }

    @After
    fun tearDown() = db.close()

    private suspend fun start(question: String): ChatId = (store.start(question) as OperationResult.Success).value
    private suspend fun turns(chat: ChatId) = (store.turns(chat) as OperationResult.Success).value

    @Test
    fun `turns come back in order, and a new reply replaces only the last one`() = runTest {
        val chat = start("q1")
        store.putReply(chat, "a1", ReplyState.CUT)
        store.ask(chat, "q2")
        store.putReply(chat, "a2", ReplyState.COMPLETE)
        store.putReply(chat, "", ReplyState.REFUSED)

        assertEquals(
            listOf(
                ChatTurn(AiRole.USER, "q1"),
                ChatTurn(AiRole.ASSISTANT, "a1", ReplyState.CUT),
                ChatTurn(AiRole.USER, "q2"),
                ChatTurn(AiRole.ASSISTANT, "", ReplyState.REFUSED),
            ),
            turns(chat),
        )
    }

    /** `DOC-AML-1`: the planted text of another chat, through the real table and the real request builder. */
    @Test
    fun `another chat's turns never reach a request`() = runTest {
        val other = start("SENTINEL-QUESTION")
        store.putReply(other, "SENTINEL-REPLY", ReplyState.COMPLETE)
        val chat = start("hi")
        val engine = FakeGenerativeAiEngine()

        GenerateReplyUseCase(engine, store, PromptContextBuilder()).generate(chat).toList()

        assertEquals(listOf("hi"), engine.lastRequest!!.messages.map { it.content })
        assertFalse("SENTINEL" in engine.lastRequest.toString())
    }

    @Test
    fun `the list is named by the first line, and the chat asked last leads it`() = runTest {
        val first = start("\nfirst line\nsecond line")
        Thread.sleep(5)
        start("x".repeat(79) + "😀")
        assertEquals(listOf("x".repeat(79), "first line"), store.observeChats().first().map { it.title })

        Thread.sleep(5)
        store.ask(first, "more")
        assertEquals(OperationResult.Success(first), store.latest())
    }

    @Test
    fun `deleting a chat deletes its turns, and a late reply does not bring it back`() = runTest {
        val kept = start("kept")
        val chat = start("q")
        store.delete(chat)

        assertTrue(store.putReply(chat, "late", ReplyState.CUT) is OperationResult.Failure)
        assertTrue(store.ask(chat, "late") is OperationResult.Failure)
        assertEquals(emptyList<ChatTurn>(), turns(chat))
        db.query("SELECT COUNT(*) FROM chat_turn", null).use { it.moveToFirst(); assertEquals(1, it.getInt(0)) }
        assertEquals(OperationResult.Success(kept), store.latest())
    }
}
