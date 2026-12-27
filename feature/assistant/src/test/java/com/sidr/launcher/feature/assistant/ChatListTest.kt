package com.sidr.launcher.feature.assistant

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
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
                    search = "",
                    onSearch = {},
                    onOpen = {},
                    onRename = { _, _ -> },
                    onDelete = { deleted += it },
                )
            }
        }
        compose.onNodeWithContentDescription("Delete chat: Travel").performClick()
        assertEquals(emptyList<ChatId>(), deleted)

        compose.onNodeWithText(AssistantStrings.en("assistant_delete"), ignoreCase = true).performClick()
        assertEquals(listOf(ChatId(1)), deleted)
    }

    @Test fun `a chat is renamed in its row, and never to nothing`() {
        val renamed = mutableListOf<Pair<ChatId, String>>()
        compose.setContent {
            SidrTheme(darkTheme = true) {
                ChatList(
                    chats = listOf(Chat(ChatId(2), "Recipes"), Chat(ChatId(1), "Travel")),
                    search = "",
                    onSearch = {},
                    onOpen = {},
                    onRename = { id, title -> renamed += id to title },
                    onDelete = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Rename chat: Travel").performClick()
        val name = compose.onNodeWithContentDescription(AssistantStrings.en("assistant_chat_name"))
        name.performTextReplacement(" ")
        compose.onNodeWithContentDescription(AssistantStrings.en("assistant_save")).performClick()
        assertEquals(emptyList<Pair<ChatId, String>>(), renamed)

        name.performTextReplacement("Istanbul")
        compose.onNodeWithContentDescription(AssistantStrings.en("assistant_save")).performClick()
        assertEquals(listOf(ChatId(1) to "Istanbul"), renamed)
    }
}
