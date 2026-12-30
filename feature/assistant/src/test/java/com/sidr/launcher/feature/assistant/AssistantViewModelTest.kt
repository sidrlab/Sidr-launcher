package com.sidr.launcher.feature.assistant

import androidx.lifecycle.viewModelScope
import com.sidr.launcher.core.testing.FakeAiProviderConfigRepository
import com.sidr.launcher.core.testing.FakeChatMemoryStore
import com.sidr.launcher.core.testing.FakeChatStore
import com.sidr.launcher.core.testing.FakeFeatureFlagRepository
import com.sidr.launcher.core.testing.FakeGenerativeAiEngine
import com.sidr.launcher.core.testing.FakeSecureSecretStore
import com.sidr.launcher.core.testing.FakeSpeechInputSource
import com.sidr.launcher.core.testing.FakeUserPreferencesRepository
import com.sidr.launcher.domain.ai.AiChunk
import com.sidr.launcher.domain.ai.AiError
import com.sidr.launcher.domain.ai.AiModelId
import com.sidr.launcher.domain.ai.AiProviderConfig
import com.sidr.launcher.domain.ai.AiProviderConfigRepository
import com.sidr.launcher.domain.ai.AiProviderId
import com.sidr.launcher.domain.ai.AiRequest
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.ai.AiStopReason
import com.sidr.launcher.domain.ai.GenerateReplyUseCase
import com.sidr.launcher.domain.ai.GenerativeAiEngine
import com.sidr.launcher.domain.ai.PromptContextBuilder
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.memory.chat.LearnFromChatUseCase
import com.sidr.launcher.domain.memory.chat.Learned
import com.sidr.launcher.domain.preferences.FeatureFlags
import com.sidr.launcher.domain.preferences.UserPreferences
import com.sidr.launcher.domain.result.OperationResult
import com.sidr.launcher.domain.security.SecretKey
import com.sidr.launcher.domain.security.SecretKeys
import com.sidr.launcher.domain.security.SecureSecretStore
import com.sidr.launcher.domain.voice.SpeechInputSource
import com.sidr.launcher.domain.voice.SpeechRecognitionError
import com.sidr.launcher.domain.voice.SpeechRecognitionState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AssistantViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var configRepo: FakeAiProviderConfigRepository
    private lateinit var secretStore: FakeSecureSecretStore
    private lateinit var chats: FakeChatStore
    private val memory = FakeChatMemoryStore()
    private val preferences = FakeUserPreferencesRepository()
    private var speech: SpeechInputSource = FakeSpeechInputSource()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        configRepo = FakeAiProviderConfigRepository()
        secretStore = FakeSecureSecretStore()
        chats = FakeChatStore()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildVm(
        chunks: List<AiChunk> = emptyList(),
        script: ((AiRequest) -> List<AiChunk>)? = null,
        flags: FakeFeatureFlagRepository = FakeFeatureFlagRepository(),
        engine: GenerativeAiEngine = FakeGenerativeAiEngine(chunks = chunks, script = script),
        /** What the memory asks; silent, so that [engine] sees the chat's own requests only. */
        memoryEngine: GenerativeAiEngine = FakeGenerativeAiEngine(chunks = emptyList()),
    ) = AssistantViewModel(
        GenerateReplyUseCase(engine, chats, memory, PromptContextBuilder()), chats,
        LearnFromChatUseCase(memoryEngine, chats, memory), CoroutineScope(testDispatcher), configRepo, secretStore, flags, preferences, speech,
    )

    private fun AssistantViewModel.ask(question: String) {
        draft = question
        send()
    }

    private fun question(text: String) = ChatTurn(AiRole.USER, text)
    private fun reply(text: String, state: ReplyState = ReplyState.COMPLETE) = ChatTurn(AiRole.ASSISTANT, text, state)
    private fun full(text: String) = listOf(AiChunk.Text(text), AiChunk.Completed(AiStopReason.COMPLETE))

    /** Sends [text] and then stays silent until cancelled, like a stream that is still going. */
    private class SilentAfter(private val text: String) : GenerativeAiEngine {
        override fun generate(request: AiRequest): Flow<AiChunk> = flow {
            emit(AiChunk.Text(text))
            awaitCancellation()
        }
    }

    private suspend fun configure() = configRepo.setActiveConfig(
        AiProviderConfig(AiProviderId("example.com"), baseUrl = "https://example.com", modelId = AiModelId("m")),
    )

    @Test
    fun `local-only mode reaches the state and follows the switch`() = runTest {
        val flags = FakeFeatureFlagRepository(FeatureFlags(localOnlyMode = true))
        val vm = buildVm(flags = flags)
        assertTrue(vm.uiState.value.localOnly)

        flags.updateFlags(FeatureFlags(localOnlyMode = false))
        assertFalse(vm.uiState.value.localOnly)
    }

    // ── chat ──────────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `a second question goes with the first one and its reply`() = runTest {
        val requests = mutableListOf<AiRequest>()
        val vm = buildVm(script = { requests += it; listOf(AiChunk.Text("a"), AiChunk.Text("${requests.size}"), AiChunk.Completed(AiStopReason.COMPLETE)) })

        vm.ask("q1")
        vm.ask("q2")

        assertEquals(listOf("q1", "a1", "q2"), requests.last().messages.map { it.content })
        assertEquals(listOf(question("q1"), reply("a1"), question("q2"), reply("a2")), vm.uiState.value.turns)
        assertEquals(vm.uiState.value.turns, chats.rows.values.single())
        assertEquals(AssistantStatus.Idle, vm.uiState.value.status)
        assertEquals("", vm.draft)
    }

    /** Answers a question with «ok», and the memory's own request with [learned]. */
    private class Learning(private val learned: String) : GenerativeAiEngine {
        val asked = mutableListOf<String>()
        override fun generate(request: AiRequest): Flow<AiChunk> = flow {
            val learning = request.system == LearnFromChatUseCase.INSTRUCTION
            if (learning) asked += request.messages.single().content
            emit(AiChunk.Text(if (learning) learned else "ok"))
            emit(AiChunk.Completed(AiStopReason.COMPLETE))
        }
    }

    @Test
    fun `each answered question is learned from once, and the chat says what was remembered`() = runTest {
        val engine = Learning("ADD: Зовут Али")
        val vm = buildVm(engine = engine, memoryEngine = engine)

        vm.ask("Я Али")
        assertEquals(mapOf(0 to Learned(saved = listOf("Зовут Али"))), vm.uiState.value.learned)
        assertEquals(listOf("Зовут Али"), memory.state.value.facts.map { it.text })

        vm.answerAgain()
        assertEquals("asking again teaches nothing new", 1, engine.asked.size)
        assertEquals("what was said stays", mapOf(0 to Learned(saved = listOf("Зовут Али"))), vm.uiState.value.learned)

        memory.turn(on = false)
        vm.ask("я живу в Казани")
        assertEquals(1, engine.asked.size)
        assertEquals("nothing of the memory's own request reaches the chat", listOf("Я Али", "ok", "я живу в Казани", "ok"), vm.uiState.value.turns.map { it.text })
    }

    @Test
    fun `what a question changed is said under it however late, and never in another chat`() = runTest {
        val gates = mutableListOf<CompletableDeferred<Unit>>()
        val vm = buildVm(chunks = full("ok"), memoryEngine = object : GenerativeAiEngine {
            override fun generate(request: AiRequest) = flow {
                val number = gates.size
                gates += CompletableDeferred<Unit>()
                gates[number].await()
                emitAll(Learning("ADD: факт $number").generate(request))
            }
        })
        vm.ask("q1")
        vm.ask("q2")
        gates[0].complete(Unit)
        assertEquals(mapOf(0 to Learned(saved = listOf("факт 0"))), vm.uiState.value.learned)

        vm.newChat()
        vm.ask("other")
        gates[1].complete(Unit)
        assertEquals(listOf("факт 0", "факт 1"), memory.state.value.facts.map { it.text })
        assertEquals(emptyMap<Int, Learned>(), vm.uiState.value.learned)

        gates[2].complete(Unit)
        assertEquals(setOf(0), vm.uiState.value.learned.keys)
        vm.edit(0)
        vm.type("edited")
        vm.send()
        assertEquals("said of a question that is gone", emptyMap<Int, Learned>(), vm.uiState.value.learned)
    }

    @Test
    fun `a question left without a reply is learned from when the screen is opened again and it gets one`() = runTest {
        val engine = Learning("ADD: Зовут Али")
        buildVm(chunks = listOf(AiChunk.Failed(AiError.Offline)), memoryEngine = engine).ask("Я Али")
        assertTrue(engine.asked.isEmpty())

        val back = buildVm(chunks = full("ok"), memoryEngine = engine)
        back.enter(question = null, send = false)
        back.openChat(chats.rows.keys.single())
        back.answerAgain()

        assertEquals(mapOf(0 to Learned(saved = listOf("Зовут Али"))), back.uiState.value.learned)
    }

    @Test
    fun `leaving the screen does not end the learning`() = runTest {
        val gate = CompletableDeferred<Unit>()
        val learner = Learning("ADD: Зовут Али")
        val engine = object : GenerativeAiEngine {
            override fun generate(request: AiRequest) = flow {
                if (request.system == LearnFromChatUseCase.INSTRUCTION) gate.await()
                emitAll(learner.generate(request))
            }
        }
        val vm = buildVm(engine = engine, memoryEngine = engine)
        vm.ask("Я Али")

        vm.viewModelScope.cancel()
        gate.complete(Unit)

        assertEquals(listOf("Зовут Али"), memory.state.value.facts.map { it.text })
    }

    @Test
    fun `a question without a reply is learned from when it gets one`() = runTest {
        val learner = Learning("ADD: Зовут Али")
        var answers: (AiRequest) -> Flow<AiChunk> = { flowOf(AiChunk.Failed(AiError.Timeout)) }
        val engine = object : GenerativeAiEngine {
            override fun generate(request: AiRequest) = answers(request)
        }
        val vm = buildVm(engine = engine, memoryEngine = engine)

        vm.ask("Я Али")
        answers = { if (it.system == LearnFromChatUseCase.INSTRUCTION) learner.generate(it) else flow { awaitCancellation() } }
        vm.answerAgain()
        vm.stop()
        assertTrue("stopped before a word came", learner.asked.isEmpty())
        answers = learner::generate
        vm.answerAgain()

        assertEquals(mapOf(0 to Learned(saved = listOf("Зовут Али"))), vm.uiState.value.learned)
    }

    @Test
    fun `entering opens a new chat, with the question or empty, and lists the earlier ones`() = runTest {
        chats.start("old")
        val empty = buildVm()
        empty.enter(question = null, send = false)
        assertTrue(empty.uiState.value.turns.isEmpty())
        assertEquals(listOf("old"), empty.uiState.value.chats?.map { it.title })

        val requests = mutableListOf<AiRequest>()
        configure()
        val asked = buildVm(script = { requests += it; full("a") })
        asked.enter(question = "new", send = true)
        asked.enter(question = "new", send = true) // a rotation shows the screen again
        assertEquals(listOf("new"), requests.single().messages.map { it.content })
        assertEquals(listOf(question("new"), reply("a")), asked.uiState.value.turns)
        assertEquals(listOf("new", "old"), asked.uiState.value.chats?.map { it.title })
    }

    @Test
    fun `coming back opens a new chat, and only a restored screen goes on with its own`() = runTest {
        val old = (chats.start("old") as OperationResult.Success).value
        val first = buildVm(chunks = full("a"))
        first.enter(question = null, send = false)
        first.openChat(old)
        first.ask("more")
        assertEquals(old, first.uiState.value.chat)

        val back = buildVm(chunks = full("a"))
        back.enter(question = null, send = false)
        assertNull(back.uiState.value.chat)
        back.ask("asked")
        assertEquals(listOf(question("asked"), reply("a")), back.uiState.value.turns)
        assertEquals("the one that was left is as it was", listOf(question("old"), question("more"), reply("a")), chats.rows.getValue(old))

        val restored = buildVm()
        restored.enter(question = null, send = false, open = old)
        assertEquals(chats.rows.getValue(old), restored.uiState.value.turns)
    }

    @Test
    fun `a question not to be sent, or that cannot be, waits in the composer`() = runTest {
        val unconfigured = buildVm()
        unconfigured.enter(question = "hi", send = true)
        configure()
        val fromTheModel = buildVm()
        fromTheModel.enter(question = "hi", send = false)
        val localOnly = buildVm(flags = FakeFeatureFlagRepository(FeatureFlags(localOnlyMode = true)))
        localOnly.enter(question = "hi", send = true)

        listOf(unconfigured, fromTheModel, localOnly).forEach { assertEquals("hi", it.draft) }
        assertTrue(chats.rows.isEmpty())
    }

    @Test
    fun `what arrived before stop is kept as cut, and the next question waits for it`() = runTest {
        val vm = buildVm(engine = SilentAfter("part"))
        vm.ask("q1")
        assertEquals("part", vm.uiState.value.reply)
        assertEquals(AssistantStatus.Streaming, vm.uiState.value.status)

        vm.stop()
        assertEquals(listOf(question("q1"), reply("part", ReplyState.CUT)), vm.uiState.value.turns)
        assertEquals(AssistantStatus.Idle, vm.uiState.value.status)

        vm.ask("q2")
        vm.newChat() // instead of stop: the reply in flight is still kept, in its own chat
        assertEquals(
            listOf(question("q1"), reply("part", ReplyState.CUT), question("q2"), reply("part", ReplyState.CUT)),
            chats.rows.values.single(),
        )
        assertTrue(vm.uiState.value.turns.isEmpty())
    }

    @Test
    fun `leaving the screen keeps what arrived`() = runTest {
        val vm = buildVm(engine = SilentAfter("part"))
        vm.ask("q")
        vm.viewModelScope.cancel()
        assertEquals(listOf(question("q"), reply("part", ReplyState.CUT)), chats.rows.values.single())
    }

    @Test
    fun `a third action waits until the first one's reply is kept`() = runTest {
        val written = CompletableDeferred<Unit>()
        chats.beforeReply = { written.await() }
        val vm = buildVm(engine = SilentAfter("part"))
        vm.ask("q1")

        vm.newChat()
        vm.ask("q2")
        assertEquals("q2 is not asked before q1's reply is written", listOf(listOf(question("q1"))), chats.rows.values.toList())

        written.complete(Unit)
        assertEquals(listOf(question("q1"), reply("part", ReplyState.CUT)), chats.rows.values.first())
        assertEquals(listOf(question("q2")), chats.rows.values.last())
    }

    @Test
    fun `looking at the list and deleting another chat do not end the reply`() = runTest {
        chats.start("old")
        val vm = buildVm(engine = SilentAfter("part"))
        vm.enter(question = "q", send = false)
        vm.send()
        val (open, old) = vm.uiState.value.chats!!.map { it.id }

        vm.openChat(open)
        vm.deleteChat(old)

        assertEquals(AssistantStatus.Streaming, vm.uiState.value.status)
        assertEquals(listOf(open), chats.rows.keys.toList())
    }

    @Test
    fun `a refusal and the length limit are marked, a failure keeps the question`() = runTest {
        val refused = buildVm(chunks = listOf(AiChunk.Completed(AiStopReason.REFUSAL)))
        refused.ask("q")
        assertEquals(reply("", ReplyState.REFUSED), refused.uiState.value.turns.last())
        assertEquals(AssistantStatus.Idle, refused.uiState.value.status)

        val limited = buildVm(chunks = listOf(AiChunk.Text("long"), AiChunk.Completed(AiStopReason.MAX_TOKENS)))
        limited.ask("q")
        assertEquals(reply("long", ReplyState.CUT), limited.uiState.value.turns.last())

        val failed = buildVm(chunks = listOf(AiChunk.Failed(AiError.Timeout)))
        failed.ask("q")
        assertEquals(listOf(question("q")), failed.uiState.value.turns)
        assertTrue(failed.uiState.value.status is AssistantStatus.Error)

        val empty = buildVm(chunks = listOf(AiChunk.Completed(AiStopReason.COMPLETE)))
        empty.ask("q")
        assertEquals(listOf(question("q")), empty.uiState.value.turns)
        assertTrue(empty.uiState.value.status is AssistantStatus.Error)
    }

    @Test
    fun `answering again replaces the reply, and a failed attempt leaves the earlier one`() = runTest {
        val answers = ArrayDeque(listOf(full("first"), full("second"), listOf(AiChunk.Failed(AiError.Offline))))
        val requests = mutableListOf<AiRequest>()
        val vm = buildVm(script = { requests += it; answers.removeFirst() })
        vm.ask("q")

        vm.answerAgain()
        assertEquals(listOf(question("q"), reply("second")), vm.uiState.value.turns)
        assertEquals(listOf("q"), requests.last().messages.map { it.content })

        vm.answerAgain()
        assertEquals(listOf(question("q"), reply("second")), vm.uiState.value.turns)
        assertTrue(vm.uiState.value.status is AssistantStatus.Error)
    }

    @Test
    fun `deleting the open chat, even while it is being answered, leaves nothing of it`() = runTest {
        val vm = buildVm(engine = SilentAfter("part"))
        vm.enter(question = null, send = false)
        vm.ask("q")

        vm.deleteChat(vm.uiState.value.chats!!.single().id)

        assertTrue(chats.rows.isEmpty())
        assertTrue(vm.uiState.value.turns.isEmpty())
        assertEquals(AssistantStatus.Idle, vm.uiState.value.status)
    }

    @Test
    fun `a question that could not be kept is not sent and returns to the composer`() = runTest {
        val engine = FakeGenerativeAiEngine(full("a"))
        val vm = buildVm(engine = engine)
        chats.failing = true
        vm.ask("q")
        assertNull(engine.lastRequest)
        assertEquals("q", vm.draft)
        assertEquals(AssistantError.Storage, (vm.uiState.value.status as AssistantStatus.Error).error)
    }

    // ── editing, search, voice ────────────────────────────────────────────────────────────────────

    @Test
    fun `an edited question replaces itself and what followed, only once it is sent`() = runTest {
        val requests = mutableListOf<AiRequest>()
        val vm = buildVm(script = { requests += it; full("a${requests.size}") })
        vm.ask("q1")
        vm.ask("q2")
        val before = vm.uiState.value.turns
        vm.draft = "unsent"

        vm.edit(1) // a reply
        assertNull(vm.uiState.value.editing)
        vm.edit(0)
        assertEquals("q1", vm.draft)
        vm.type("q1 edited")
        vm.cancelEdit()
        assertEquals("unsent", vm.draft)
        assertEquals(before, chats.rows.values.single())

        vm.edit(0)
        vm.type("q1 edited")
        vm.send()
        assertEquals(listOf("q1 edited"), requests.last().messages.map { it.content })
        assertEquals(listOf(question("q1 edited"), reply("a3")), chats.rows.values.single())
        assertEquals(chats.rows.values.single(), vm.uiState.value.turns)
        assertNull(vm.uiState.value.editing)
        assertEquals("unsent", vm.draft)
    }

    @Test
    fun `an edit that could not be kept goes on with its text`() = runTest {
        val vm = buildVm(chunks = full("a"))
        vm.ask("q1")
        vm.draft = "unsent"
        vm.edit(0)
        vm.type("q1 edited")
        chats.failing = true
        vm.send()
        assertEquals("q1 edited", vm.draft)
        assertEquals(0, vm.uiState.value.editing)

        chats.failing = false
        vm.send()
        assertEquals(listOf(question("q1 edited"), reply("a")), chats.rows.values.single())
        assertEquals("unsent", vm.draft)
    }

    @Test
    fun `leaving the chat ends the edit, and the next question replaces nothing`() = runTest {
        val vm = buildVm(chunks = full("a"))
        vm.ask("q1")
        vm.edit(0)
        vm.newChat()
        assertNull(vm.uiState.value.editing)
        assertEquals("", vm.draft)

        vm.ask("q2")
        assertEquals(listOf(listOf(question("q1"), reply("a")), listOf(question("q2"), reply("a"))), chats.rows.values.toList())
    }

    @Test
    fun `the list follows the search`() = runTest {
        chats.start("soup")
        chats.start("trip")
        val vm = buildVm()
        vm.enter(question = null, send = false)
        vm.searchChats("SOUP")
        assertEquals(listOf("soup"), vm.uiState.value.chats?.map { it.title })
        vm.renameChat(vm.uiState.value.chats!!.single().id, "borscht soup")
        assertEquals(listOf("borscht soup"), vm.uiState.value.chats?.map { it.title })
        vm.searchChats("")
        assertEquals(2, vm.uiState.value.chats?.size)
    }

    @Test
    fun `speech goes after what is typed and waits to be sent`() = runTest {
        speech = FakeSpeechInputSource().apply { scriptSuccess(listOf("the"), "the weather") }
        val vm = buildVm(chunks = full("a"))
        vm.draft = "tell me "
        vm.toggleVoice()
        assertEquals("tell me the weather", vm.draft)
        assertEquals(VoiceState.READY, vm.uiState.value.voice)
        assertTrue(chats.rows.isEmpty())

        speech = FakeSpeechInputSource().apply { scriptError(SpeechRecognitionError.NO_MATCH) }
        val silent = buildVm()
        silent.toggleVoice()
        assertEquals(VoiceState.NOTHING_HEARD, silent.uiState.value.voice)
    }

    @Test
    fun `typing, sending, another tap and leaving end the dictation`() = runTest {
        val heard = MutableSharedFlow<SpeechRecognitionState>()
        speech = object : SpeechInputSource {
            override fun isAvailable() = true
            override fun listen(languageTag: String?) = heard
        }
        val ends = listOf<(AssistantViewModel) -> Unit>(
            { it.type("typed") }, { it.send() }, { it.toggleVoice() }, { it.stopListening() }, { it.newChat() },
        )
        ends.forEachIndexed { index, end ->
            val vm = buildVm(chunks = full("a"))
            vm.toggleVoice()
            heard.emit(SpeechRecognitionState.Partial("heard"))
            assertEquals("heard", vm.draft)
            preferences.updatePreferences(UserPreferences(favoritesCount = 3 + index))
            assertEquals(VoiceState.LISTENING, vm.uiState.value.voice)

            end(vm)
            val draft = vm.draft
            assertEquals("end $index", 0, heard.subscriptionCount.value)
            assertEquals(VoiceState.READY, vm.uiState.value.voice)
            heard.emit(SpeechRecognitionState.Final("late"))
            assertEquals(draft, vm.draft)
        }
    }

    @Test
    fun `no microphone when voice input is off or there is no recognizer`() = runTest {
        speech = FakeSpeechInputSource(available = false)
        assertEquals(VoiceState.HIDDEN, buildVm().uiState.value.voice)

        speech = FakeSpeechInputSource().apply { scriptSuccess(emptyList(), "x") }
        val vm = buildVm()
        assertEquals(VoiceState.READY, vm.uiState.value.voice)
        preferences.updatePreferences(UserPreferences(micInputEnabled = false))
        assertEquals(VoiceState.HIDDEN, vm.uiState.value.voice)
        vm.toggleVoice()
        assertEquals("", vm.draft)
    }

    // ── failure mapping ───────────────────────────────────────────────────────────────────────────

    @Test
    fun `failure Unauthorized emits Error retryable=false showProviderCta=true`() = runTest {
        val vm = buildVm(chunks = listOf(AiChunk.Failed(AiError.Unauthorized)))
        vm.ask("hi")
        val status = vm.uiState.value.status as AssistantStatus.Error
        assertFalse("Unauthorized must not be button-retryable", status.retryable)
        assertTrue("Unauthorized must surface provider CTA", status.showProviderCta)
    }

    @Test
    fun `failure MissingCredentials emits Error retryable=false showProviderCta=true`() = runTest {
        val vm = buildVm(chunks = listOf(AiChunk.Failed(AiError.MissingCredentials)))
        vm.ask("hi")
        val status = vm.uiState.value.status as AssistantStatus.Error
        assertFalse(status.retryable)
        assertTrue(status.showProviderCta)
    }

    @Test
    fun `failure Network emits Error retryable=true showProviderCta=false`() = runTest {
        val vm = buildVm(chunks = listOf(AiChunk.Failed(AiError.Network("connection refused"))))
        vm.ask("hi")
        val status = vm.uiState.value.status as AssistantStatus.Error
        assertTrue("Network must be button-retryable", status.retryable)
        assertFalse(status.showProviderCta)
    }

    @Test
    fun `failure InvalidRequest emits Error retryable=false showProviderCta=false`() = runTest {
        val vm = buildVm(chunks = listOf(AiChunk.Failed(AiError.InvalidRequest("bad model"))))
        vm.ask("hi")
        val status = vm.uiState.value.status as AssistantStatus.Error
        assertFalse(status.retryable)
        assertFalse(status.showProviderCta)
    }

    @Test
    fun `AiError retry and provider CTA classification covers every variant`() {
        val cases = listOf(
            AiError.Offline to (true to false),
            AiError.MissingCredentials to (false to true),
            AiError.Unauthorized to (false to true),
            AiError.RateLimited(retryAfterMs = 1_000L) to (true to false),
            AiError.Timeout to (true to false),
            AiError.Network("connection reset") to (true to false),
            AiError.ServerError(statusCode = 500) to (true to false),
            AiError.InvalidRequest("bad model") to (false to false),
            AiError.InsecureTransport to (false to true),
            AiError.EnclaveUnverified to (true to false),
            AiError.Unknown("unmapped") to (true to false),
        )

        cases.forEach { (error, expected) ->
            val (retryable, showProviderCta) = expected
            assertEquals("${error::class.simpleName} retryable", retryable, error.isButtonRetryable())
            assertEquals("${error::class.simpleName} provider CTA", showProviderCta, error.needsProviderSetup())
        }
    }

    @Test
    fun `RateLimited message says retry`() {
        // The ViewModel carries the reason as a value and the sentence lives in
        // resources, so this pins both halves — the mapping, and the English copy that ships.
        assertEquals(AssistantError.RateLimited, AiError.RateLimited(retryAfterMs = 1_000L).toAssistantError())

        val message = AssistantStrings.en("assistant_error_why_rate_limited")

        assertEquals("Rate limited. Please wait and retry.", message)
        assertFalse("RateLimited message must not contain old typo", message.contains("retray"))
    }

    // ── saveProvider ──────────────────────────────────────────────────────────────────────────────

    @Test
    fun `saveProvider persists config and key and key value never appears in uiState`() = runTest {
        val vm = buildVm()
        vm.saveProvider("https://openrouter.ai/api/v1", "mistralai/mistral-7b-instruct", "secret-key")
        advanceUntilIdle()

        assertEquals(1, configRepo.setCalls.size)
        val saved = configRepo.setCalls.first()
        assertEquals("openrouter.ai", saved.providerId.value)
        assertEquals("https://openrouter.ai/api/v1", saved.baseUrl)
        assertEquals("mistralai/mistral-7b-instruct", saved.modelId.value)

        assertEquals(1, secretStore.putCalls.size)
        assertEquals(SecretKeys.apiKey(saved.providerId), secretStore.putCalls.first().first)

        // Key value must never appear in state
        assertFalse(
            "key value must not leak into uiState",
            vm.uiState.value.toString().contains("secret-key"),
        )
    }

    @Test
    fun `saveProvider with new key immediately marks keySet true`() = runTest {
        val vm = buildVm()
        vm.saveProvider("https://openrouter.ai/api/v1", "mistralai/mistral-7b-instruct", "secret-key")
        advanceUntilIdle()

        assertTrue("saved key must be reflected in the form immediately", vm.uiState.value.form.keySet)
    }

    @Test
    fun `saveProvider with blank key skips secretStore put`() = runTest {
        val vm = buildVm()
        vm.saveProvider("https://example.com", "gpt-4o-mini", "")
        advanceUntilIdle()

        assertEquals(1, configRepo.setCalls.size)
        assertEquals(0, secretStore.putCalls.size)
    }

    @Test
    fun `saveProvider rejects non-https URL with inline error, nothing persisted`() = runTest {
        val vm = buildVm()
        vm.saveProvider("http://evil.com", "model", "key")
        advanceUntilIdle()

        assertEquals(0, configRepo.setCalls.size)
        assertEquals(0, secretStore.putCalls.size)
        val saveError = vm.uiState.value.form.saveError
        assertNotNull(saveError)
        assertEquals(ProviderSaveError.BASE_URL_NOT_HTTPS, saveError)
        assertTrue(
            "error must mention https",
            AssistantStrings.en("assistant_save_error_base_url_not_https").contains("https", ignoreCase = true),
        )
    }

    @Test
    fun `saveProvider derives providerId from host only (lowercase, path stripped)`() = runTest {
        val vm = buildVm()
        vm.saveProvider("https://OpenRouter.ai/api/v1", "model", "")
        advanceUntilIdle()

        val saved = configRepo.setCalls.first()
        assertEquals("openrouter.ai", saved.providerId.value)
    }

    /**
     * Regression: the provider form and the chat live on two
     * nav destinations, so they hold two ViewModel instances over the same repositories, and `keySet` is
     * only recomputed when `activeConfig()` emits. Writing the config *before* the key therefore leaves a
     * window in which the other instance reads the secret store, finds nothing, and caches "no key set"
     * until the next config change.
     *
     * The interleaving itself is not reproducible against in-memory fakes (whether the collector resumes
     * inside or after the gap is a scheduling detail), so this pins the invariant that removes the window
     * instead: **the key is persisted before the config that announces it.**
     */
    @Test
    fun `saveProvider writes the key before it announces the config`() = runTest {
        val order = mutableListOf<String>()
        val recordingSecrets = object : SecureSecretStore {
            override suspend fun get(key: SecretKey) = secretStore.get(key)
            override suspend fun put(key: SecretKey, value: String): OperationResult<Unit> {
                order += "key"
                return secretStore.put(key, value)
            }

            override suspend fun remove(key: SecretKey) = secretStore.remove(key)
        }
        val recordingConfig = object : AiProviderConfigRepository {
            override fun activeConfig() = configRepo.activeConfig()
            override suspend fun setActiveConfig(config: AiProviderConfig): OperationResult<Unit> {
                order += "config"
                return configRepo.setActiveConfig(config)
            }

            override suspend fun clearActiveConfig() = configRepo.clearActiveConfig()
        }
        val vm = AssistantViewModel(
            GenerateReplyUseCase(FakeGenerativeAiEngine(chunks = emptyList()), chats, memory, PromptContextBuilder()),
            chats,
            LearnFromChatUseCase(FakeGenerativeAiEngine(chunks = emptyList()), chats, memory),
            CoroutineScope(testDispatcher),
            recordingConfig,
            recordingSecrets,
            FakeFeatureFlagRepository(),
            preferences,
            speech,
        )

        vm.saveProvider("https://openrouter.ai/api/v1", "gpt-4o-mini", "secret-key")
        advanceUntilIdle()

        assertEquals(listOf("key", "config"), order)
        assertTrue("the saving screen still reflects the key", vm.uiState.value.form.keySet)
    }

    // ── config presence / form state ──────────────────────────────────────────────────────────────

    @Test
    fun `null config — form baseUrl is blank (first-run, show form prominently)`() = runTest {
        val vm = buildVm()
        assertTrue("no config → form.baseUrl must be blank", vm.uiState.value.form.baseUrl.isBlank())
    }

    @Test
    fun `config update reflects in form state`() = runTest {
        val vm = buildVm()
        configRepo.setActiveConfig(
            AiProviderConfig(
                providerId = AiProviderId("openrouter.ai"),
                baseUrl = "https://openrouter.ai/api/v1",
                modelId = AiModelId("test-model"),
            ),
        )
        advanceUntilIdle()

        assertEquals("https://openrouter.ai/api/v1", vm.uiState.value.form.baseUrl)
        assertEquals("test-model", vm.uiState.value.form.modelId)
    }

    @Test
    fun `keySet is true when key is stored for active provider`() = runTest {
        val provider = AiProviderConfig(
            providerId = AiProviderId("example.com"),
            baseUrl = "https://example.com",
            modelId = AiModelId("m"),
        )
        secretStore.put(SecretKeys.apiKey(provider.providerId), "stored-key")
        configRepo.setActiveConfig(provider)

        val vm = buildVm()
        advanceUntilIdle()

        assertTrue("keySet must be true when key is stored", vm.uiState.value.form.keySet)
    }

    @Test
    fun `keySet is false when no key stored`() = runTest {
        val provider = AiProviderConfig(
            providerId = AiProviderId("example.com"),
            baseUrl = "https://example.com",
            modelId = AiModelId("m"),
        )
        configRepo.setActiveConfig(provider)

        val vm = buildVm()
        advanceUntilIdle()

        assertFalse("keySet must be false when no key stored", vm.uiState.value.form.keySet)
    }

    // ── form error is cleared on config change ─────────────────────────────────────────────────────

    @Test
    fun `save error is cleared after successful saveProvider`() = runTest {
        val vm = buildVm()
        // First attempt fails validation
        vm.saveProvider("http://bad.com", "model", "key")
        assertNotNull(vm.uiState.value.form.saveError)

        // Correct attempt clears the error
        vm.saveProvider("https://good.com", "model", "key")
        advanceUntilIdle()
        assertNull(vm.uiState.value.form.saveError)
    }
}
