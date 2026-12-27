package com.sidr.launcher.feature.assistant

import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.sidr.launcher.core.ui.component.SidrAssistantComposer
import com.sidr.launcher.core.ui.theme.SidrTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What a keyboard reports through its real connection between two frames, before the field is drawn with its new value. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ComposerTest {
    @get:Rule val compose = createComposeRule()
    private var draft by mutableStateOf("")
    private lateinit var view: View

    private fun keyboard(): InputConnection {
        compose.setContent {
            view = LocalView.current
            SidrTheme(darkTheme = true) { SidrAssistantComposer(value = draft, onValueChange = { draft = it }, onSend = { draft = "" }) }
        }
        compose.onNode(hasSetTextAction()).performClick()
        return compose.runOnIdle { view.onCreateInputConnection(EditorInfo())!! }
    }

    /** Owner, 2026-12-27: the sent question stayed in the field. Losing focus ends the word, and its text is reported again. */
    @Test fun `the end of the last word after sending does not bring the question back`() {
        val keyboard = keyboard()
        compose.runOnIdle { keyboard.setComposingText("question", 1) }
        compose.runOnIdle {
            assertEquals("question", draft)
            keyboard.performEditorAction(EditorInfo.IME_ACTION_SEND)
            assertEquals("", draft)
            keyboard.finishComposingText()
        }
        compose.runOnIdle { assertEquals("", draft) }
    }

    @Test fun `a word replaced by itself between two frames stays`() {
        val keyboard = keyboard()
        compose.runOnIdle { keyboard.setComposingText("word", 1) }
        compose.runOnIdle {
            keyboard.setComposingText("", 1)
            keyboard.commitText("word", 1)
        }
        compose.runOnIdle { assertEquals("word", draft) }
    }
}
