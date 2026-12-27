package com.sidr.launcher.feature.assistant

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.memory.chat.Fact
import com.sidr.launcher.domain.memory.chat.FactId
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RememberedTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `the chat says what came of a request to remember, and never under a reply`() {
        val kept = ChatMemory(facts = listOf(Fact(FactId(1), "I am Ali")))
        var state by mutableStateOf(
            AssistantUiState(
                turns = listOf(ChatTurn(AiRole.USER, "Remember that I am Ali"), ChatTurn(AiRole.ASSISTANT, "Remember that I am Ali")),
                memory = kept,
            ),
        )
        compose.setContent {
            SidrTheme(darkTheme = true) { AssistantContent(state, "", {}, {}, {}, {}, {}, {}, {}, {}, {}) }
        }
        fun shown(name: String, times: Int) = compose.onAllNodesWithText(AssistantStrings.en(name).replace("%1\$s", "I am Ali")).assertCountEquals(times)

        shown("assistant_remembered", 1)

        state = state.copy(memory = ChatMemory())
        shown("assistant_remembered", 0)

        state = state.copy(memory = kept.copy(on = false))
        shown("assistant_remembered", 1)

        state = state.copy(memory = ChatMemory(on = false))
        shown("assistant_not_remembered_off", 1)
    }
}
