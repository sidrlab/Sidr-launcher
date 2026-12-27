package com.sidr.launcher.feature.assistant

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.ChatTurn
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AssistantLocalOnlyTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `local-only replaces the composer with the way to the switch and keeps the chat readable`() {
        val configured = AssistantUiState(
            form = ProviderFormState(baseUrl = "https://example.com", keySet = true),
            turns = listOf(ChatTurn(AiRole.USER, "why is the sky blue"), ChatTurn(AiRole.ASSISTANT, "Rayleigh scattering")),
        )
        var state by mutableStateOf(configured)
        var settingsOpened = 0
        compose.setContent {
            SidrTheme(darkTheme = true) {
                AssistantContent(
                    uiState = state,
                    draft = "",
                    onDraftChange = {},
                    onSend = {},
                    onStop = {},
                    onAnswerAgain = {},
                    onEdit = {},
                    onCancelEdit = {},
                    onVoice = {},
                    onOpenProvider = {},
                    onOpenSettings = { settingsOpened++ },
                )
            }
        }
        compose.onNode(hasSetTextAction()).assertExists()
        compose.onNodeWithText(AssistantStrings.en("assistant_again"), substring = true).assertExists()

        state = configured.copy(localOnly = true)

        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithText("Rayleigh scattering").assertExists()
        compose.onNodeWithText(AssistantStrings.en("assistant_again"), substring = true).assertDoesNotExist()
        compose.onNodeWithText(AssistantStrings.en("assistant_open_settings"), ignoreCase = true).performClick()
        assertEquals(1, settingsOpened)
    }
}
