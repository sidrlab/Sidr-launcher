package com.sidr.launcher.feature.settings

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.sidr.launcher.core.testing.FakeChatMemoryStore
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.memory.chat.Fact
import com.sidr.launcher.domain.memory.chat.FactId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChatMemoryScreenTest {
    @get:Rule val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private fun str(id: Int, vararg args: Any) = context.getString(id, *args)
    private fun tap(id: Int) = compose.onNodeWithText(str(id), ignoreCase = true).performScrollTo().performClick()
    private val save = hasText(str(R.string.settings_chat_memory_save), substring = true, ignoreCase = true) and hasClickAction() and isToggleable().not()
    private fun canSave(times: Int) = compose.onAllNodes(save).assertCountEquals(times)
    private fun save() {
        canSave(1)
        compose.onNode(save).performClick()
        compose.waitForIdle()
    }

    private val store = FakeChatMemoryStore()
    private val memory get() = store.state.value

    private fun show(memory: ChatMemory) {
        store.state.value = memory
        val viewModel = ChatMemoryViewModel(store)
        compose.setContent {
            val state by viewModel.uiState.collectAsState()
            SidrTheme(darkTheme = true) {
                ChatMemoryContent(state, {}, viewModel::turn, viewModel::instruct, viewModel::correct, viewModel::forget)
            }
        }
    }

    /** `DOC-AML-5` */
    @Test fun `a fact is corrected, and deleted only after the question`() {
        show(ChatMemory(facts = listOf(Fact(FactId(1), "I am Ali"), Fact(FactId(2), "I live in Kazan"))))

        val edit = str(R.string.settings_chat_memory_edit, "I am Ali")
        compose.onNodeWithContentDescription(edit).performClick()
        compose.onNodeWithContentDescription(edit).performTextReplacement(" ")
        canSave(0)
        compose.onNodeWithContentDescription(edit).performTextReplacement("x".repeat(ChatMemory.MAX_FACT_CHARS + 1))
        canSave(0)
        compose.onNodeWithContentDescription(edit).performTextReplacement("I am\nVali")
        save()
        assertEquals(listOf("I am Vali", "I live in Kazan"), memory.facts.map { it.text })

        compose.onNodeWithContentDescription(str(R.string.settings_chat_memory_delete, "I am Vali")).performClick()
        assertEquals(2, memory.facts.size)
        tap(R.string.settings_chat_memory_delete_confirm)
        compose.waitForIdle()
        assertEquals(listOf("I live in Kazan"), memory.facts.map { it.text })
    }

    @Test fun `an unreadable memory is said`() {
        store.failing = true
        show(ChatMemory())
        compose.onNodeWithText(str(R.string.settings_chat_memory_failed)).assertExists()
    }

    @Test fun `instructions are saved within their limit, and the memory is switched off`() {
        show(ChatMemory())
        val field = str(R.string.settings_chat_memory_instructions_hint)

        canSave(0)
        compose.onNodeWithContentDescription(field).performTextReplacement("x".repeat(ChatMemory.MAX_INSTRUCTIONS_CHARS + 1))
        canSave(0)
        compose.onNodeWithContentDescription(field).performTextReplacement("short answers")
        save()
        assertEquals("short answers", memory.instructions)

        tap(R.string.settings_chat_memory_on)
        compose.waitForIdle()
        assertFalse(memory.on)

        store.failing = true
        tap(R.string.settings_chat_memory_on)
        compose.onNodeWithText(str(R.string.settings_chat_memory_failed)).assertExists()
    }
}
