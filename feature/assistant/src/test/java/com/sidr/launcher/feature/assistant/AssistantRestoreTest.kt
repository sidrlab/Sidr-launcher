package com.sidr.launcher.feature.assistant

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import com.sidr.launcher.core.testing.FakeAiProviderConfigRepository
import com.sidr.launcher.core.testing.FakeChatMemoryStore
import com.sidr.launcher.core.testing.FakeChatStore
import com.sidr.launcher.core.testing.FakeFeatureFlagRepository
import com.sidr.launcher.core.testing.FakeGenerativeAiEngine
import com.sidr.launcher.core.testing.FakeSecureSecretStore
import com.sidr.launcher.core.testing.FakeSpeechInputSource
import com.sidr.launcher.core.testing.FakeUserPreferencesRepository
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.domain.ai.AiChunk
import com.sidr.launcher.domain.ai.AiModelId
import com.sidr.launcher.domain.ai.AiProviderConfig
import com.sidr.launcher.domain.ai.AiProviderId
import com.sidr.launcher.domain.ai.AiStopReason
import com.sidr.launcher.domain.ai.GenerateReplyUseCase
import com.sidr.launcher.domain.ai.PromptContextBuilder
import com.sidr.launcher.domain.memory.chat.LearnFromChatUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The process dies and Android restores the route, question included: the screen state is restored, the ViewModel is new. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AssistantRestoreTest {
    @get:Rule val compose = createComposeRule()

    private val chats = FakeChatStore()
    private val memory = FakeChatMemoryStore()
    private var requests = 0
    private val engine = FakeGenerativeAiEngine(script = {
        requests++
        listOf(AiChunk.Text("a"), AiChunk.Completed(AiStopReason.COMPLETE))
    })
    private lateinit var shown: AssistantViewModel

    /** Shows the screen for a question to be sent, then restores it over a new ViewModel. */
    private fun showAndRestore(config: AiProviderConfig?): AssistantViewModel {
        val configs = FakeAiProviderConfigRepository(config)
        fun viewModel() = AssistantViewModel(
            GenerateReplyUseCase(engine, chats, memory, PromptContextBuilder()), chats, LearnFromChatUseCase(FakeGenerativeAiEngine(chunks = emptyList()), chats, memory),
            CoroutineScope(Dispatchers.Unconfined), configs, FakeSecureSecretStore(), FakeFeatureFlagRepository(),
            FakeUserPreferencesRepository(), FakeSpeechInputSource(), OpenedChat(),
        )
        shown = viewModel()
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            SidrTheme(darkTheme = true) { AssistantScreen(shown, question = "q", sendQuestion = true) }
        }
        compose.waitForIdle()
        shown = viewModel()
        restoration.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        return shown
    }

    @Test fun `a sent question is not sent again, its chat goes on`() {
        val restored = showAndRestore(AiProviderConfig(AiProviderId("example.com"), "https://example.com", AiModelId("m")))

        assertEquals(1, requests)
        assertEquals(1, chats.rows.size)
        assertEquals(listOf("q", "a"), restored.uiState.value.turns.map { it.text })
        assertEquals("", restored.draft)
    }

    @Test fun `a question that could not be sent is still in the composer`() {
        val restored = showAndRestore(config = null)

        assertEquals("q", restored.draft)
        assertTrue(chats.rows.isEmpty())
    }
}
