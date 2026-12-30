package com.sidr.launcher.feature.assistant

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.memory.chat.Learned
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LearnedTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `the chat says in full what the memory took and what it let go`() {
        val state = AssistantUiState(
            turns = listOf(ChatTurn(AiRole.USER, "q1"), ChatTurn(AiRole.ASSISTANT, "a1"), ChatTurn(AiRole.USER, "q2"), ChatTurn(AiRole.ASSISTANT, "a2")),
            learned = mapOf(0 to Learned(saved = listOf("Name is Ali", "Lives in Kazan"), forgotten = listOf("Learns Turkish"))),
        )
        compose.setContent {
            SidrTheme(darkTheme = true) { AssistantContent(state, "", {}, {}, {}, {}, {}, {}, {}, {}, {}) }
        }
        fun line(name: String, words: String) = compose.onNodeWithText(AssistantStrings.en(name).replace("%1\$s", words)).assertExists()

        line("assistant_remembered", "Name is Ali; Lives in Kazan")
        line("assistant_forgotten", "Learns Turkish")
    }
}
