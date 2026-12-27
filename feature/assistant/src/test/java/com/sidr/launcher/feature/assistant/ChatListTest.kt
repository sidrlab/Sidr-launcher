package com.sidr.launcher.feature.assistant

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.domain.chat.Chat
import com.sidr.launcher.domain.chat.ChatId
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChatListTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `a chat is deleted only after the question, and it is the one named`() {
        val deleted = mutableListOf<ChatId>()
        compose.setContent {
            SidrTheme(darkTheme = true) {
                ChatList(
                    chats = listOf(Chat(ChatId(2), "Recipes"), Chat(ChatId(1), "Travel")),
                    onOpen = {},
                    onDelete = { deleted += it },
                )
            }
        }
        compose.onNodeWithContentDescription("Delete chat: Travel").performClick()
        assertEquals(emptyList<ChatId>(), deleted)

        compose.onNodeWithText(AssistantStrings.en("assistant_delete"), ignoreCase = true).performClick()
        assertEquals(listOf(ChatId(1)), deleted)
    }
}
