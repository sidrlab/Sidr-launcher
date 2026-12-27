package com.sidr.launcher.feature.assistant

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sidr.launcher.core.common.di.ApplicationScope
import com.sidr.launcher.core.common.navigation.NavigationEvent
import com.sidr.launcher.core.common.navigation.Routes
import com.sidr.launcher.domain.ai.AiChunk
import com.sidr.launcher.domain.ai.AiError
import com.sidr.launcher.domain.ai.AiModelId
import com.sidr.launcher.domain.ai.AiProviderConfig
import com.sidr.launcher.domain.ai.AiProviderConfigRepository
import com.sidr.launcher.domain.ai.AiProviderId
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.ai.AiStopReason
import com.sidr.launcher.domain.ai.GenerateReplyUseCase
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatStore
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.memory.chat.LearnFromChatUseCase
import com.sidr.launcher.domain.memory.chat.Learned
import com.sidr.launcher.domain.permission.PermissionFeature
import com.sidr.launcher.domain.preferences.FeatureFlagRepository
import com.sidr.launcher.domain.preferences.UserPreferences
import com.sidr.launcher.domain.preferences.UserPreferencesRepository
import com.sidr.launcher.domain.result.OperationResult
import com.sidr.launcher.domain.security.SecretKeys
import com.sidr.launcher.domain.security.SecureSecretStore
import com.sidr.launcher.domain.voice.SpeechInputSource
import com.sidr.launcher.domain.voice.SpeechRecognitionError
import com.sidr.launcher.domain.voice.SpeechRecognitionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URI
import javax.inject.Inject

/**
 * ViewModel for the assistant: the open chat, the list of chats, and the provider form ([AssistantProviderScreen] holds its
 * own instance and never calls [enter], so it reads no chat).
 *
 * Deps are all domain interfaces — no `:data` / `:core:android` edge from this feature. **No SavedStateHandle (deliberate):**
 * chats live in the store, the API key must never touch saved state, and [draft] is not worth keeping past the process.
 *
 * **One job at a time.** Asking, answering again, opening and starting a chat, and deleting the open one all go through [exclusive], which ends
 * the reply that is arriving, waits until what has arrived is kept, and loses no action: only a reply is ever cancelled. The reply is collected in [viewModelScope]: rotation
 * does not restart it; leaving the screen ends it, and its text stays in the chat marked as cut.
 */
@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val generateReply: GenerateReplyUseCase,
    private val store: ChatStore,
    private val learnFromChat: LearnFromChatUseCase,
    @ApplicationScope private val appScope: CoroutineScope,
    private val providerConfig: AiProviderConfigRepository,
    private val secretStore: SecureSecretStore,
    private val featureFlags: FeatureFlagRepository,
    private val preferences: UserPreferencesRepository,
    private val speech: SpeechInputSource,
    private val opened: OpenedChat,
) : ViewModel() {

    private val _navigationEvents = Channel<NavigationEvent>(Channel.BUFFERED)
    val navigationEvents = _navigationEvents.receiveAsFlow()

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    /** The composer's text. Compose state, not part of [uiState]: a text field must see its own edit at once. */
    var draft by mutableStateOf("")

    /** The last action asked for; it runs after every earlier one. */
    private var action: Job? = null

    /** The reply that is arriving. */
    private var reply: Job? = null
    private var chat: ChatId? = null
        set(value) {
            field = value
            opened.last = OpenedChat.Opened(value)
        }
    private var entered = false

    /** What stood in the composer before a question took its place to be edited. */
    private var draftBeforeEdit = ""
    private var listening: Job? = null

    /** The search in the list of chats; Compose state for the same reason as [draft]. */
    var search by mutableStateOf("")
        private set
    private val searches = MutableStateFlow("")

    init {
        // Observe active provider config → reflect base URL + model + keySet boolean in form state.
        // keySet is recomputed on every emit so switching providers never shows a stale "key set ✓"
        // from a previous provider's Keystore slot. Only the boolean reaches state — never the key.
        viewModelScope.launch {
            providerConfig.activeConfig().collect { config ->
                val keySet = if (config != null) {
                    val result = secretStore.get(SecretKeys.apiKey(config.providerId))
                    result is OperationResult.Success && !result.value.isNullOrBlank()
                } else {
                    false
                }
                _uiState.update { current ->
                    current.copy(
                        form = current.form.copy(
                            baseUrl = config?.baseUrl ?: "",
                            modelId = config?.modelId?.value ?: "",
                            keySet = keySet,
                            saveError = null,
                        ),
                    )
                }
            }
        }
    }

    init {
        viewModelScope.launch {
            featureFlags.getFlags().collect { flags -> _uiState.update { it.copy(localOnly = flags.localOnlyMode) } }
        }
    }

    init {
        viewModelScope.launch {
            // Any write to the preferences file emits again; only a change of this one may touch a dictation that is going on.
            preferences.getPreferences().catch { emit(UserPreferences()) }.map { it.micInputEnabled }.distinctUntilChanged().collect { enabled ->
                val on = enabled && speech.isAvailable()
                if (!on) stopListening()
                _uiState.update { it.copy(voice = if (on) VoiceState.READY else VoiceState.HIDDEN) }
            }
        }
    }

    fun openSettings() {
        _navigationEvents.trySend(NavigationEvent.NavigateTo(Routes.Settings.ROUTE))
    }

    fun navigateBack() {
        _navigationEvents.trySend(NavigationEvent.NavigateBack)
    }

    /** Navigate to the dedicated AI-provider setup surface (the chat itself never hosts the form). */
    fun openProviderSettings() {
        _navigationEvents.trySend(NavigationEvent.NavigateTo(Routes.AssistantProvider.ROUTE))
    }

    /** The microphone is not granted yet: the permission screen explains and asks. */
    fun askForMicrophone() {
        _navigationEvents.trySend(
            NavigationEvent.NavigateTo(Routes.PermissionEducation.routeFor(PermissionFeature.VOICE_INPUT.name)),
        )
    }

    /**
     * The screen is shown. With a [question] it is a new chat: sent at once if [send] — the user typed it and asked to — and
     * the assistant can send, otherwise left in the composer. Without one the chat that was left goes on ([OpenedChat]), or
     * else the latest one. Only the first call counts.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun enter(question: String?, send: Boolean) {
        if (entered) return
        entered = true
        viewModelScope.launch {
            searches.flatMapLatest { store.observeChats(it).catch { } }.collect { chats -> _uiState.update { it.copy(chats = chats) } }
        }
        if (question.isNullOrBlank()) {
            val left = opened.last
            if (left != null) {
                exclusive { if (left.id == null) showNew() else show(left.id) }
                return
            }
            exclusive {
                when (val latest = store.latest()) {
                    is OperationResult.Success -> latest.value?.let { show(it) }
                    is OperationResult.Failure -> storageFailed()
                }
            }
            return
        }
        chat = null
        draft = question
        if (send) {
            viewModelScope.launch {
                if (!featureFlags.getFlags().first().localOnlyMode && providerConfig.activeConfig().first() != null) send()
            }
        }
    }

    /** The user's own edit of [draft]; it ends the dictation, which would overwrite it. */
    fun type(text: String) {
        if (text == draft) return
        stopListening()
        draft = text
    }

    /** Sends [draft] as the open chat's next question, as the first one of a new chat, or in place of the edited one. */
    fun send() {
        val question = draft
        if (question.isBlank()) return
        // The chat is the one on the screen now: an action still waiting may open another.
        val edited = _uiState.value.editing?.let { index -> chat?.let { it to index } }
        draft = ""
        endEdit()
        exclusive {
            val open = edited?.first ?: chat
            val asked = if (open == null) {
                store.start(question)
            } else {
                val kept = if (edited != null) store.reask(open, edited.second, question) else store.ask(open, question)
                when (kept) {
                    is OperationResult.Success -> OperationResult.Success(open)
                    is OperationResult.Failure -> kept
                }
            }
            when (asked) {
                is OperationResult.Success -> {
                    show(asked.value)
                    if (edited != null) _uiState.update { state -> state.copy(learned = state.learned.filterKeys { it < edited.second }) }
                    answer(asked.value)
                }
                is OperationResult.Failure -> {
                    if (edited != null && edited.first == chat) {
                        edit(edited.second)
                        draft = question
                    } else if (draft.isEmpty()) {
                        draft = question
                    }
                    storageFailed()
                }
            }
        }
    }

    /** Puts the question at [index] of the open chat into the composer. Nothing is replaced until it is sent. */
    fun edit(index: Int) {
        val state = _uiState.value
        val question = state.turns.getOrNull(index)?.takeIf { it.role == AiRole.USER } ?: return
        if (state.status is AssistantStatus.Streaming) return
        stopListening()
        if (state.editing == null) draftBeforeEdit = draft
        draft = question.text
        _uiState.update { it.copy(editing = index) }
    }

    fun cancelEdit() {
        stopListening()
        endEdit()
    }

    private fun endEdit() {
        if (_uiState.value.editing == null) return
        draft = draftBeforeEdit
        _uiState.update { it.copy(editing = null) }
    }

    /** Starts dictating after what is in the composer, or ends it; what was heard stays there. */
    fun toggleVoice() {
        if (listening != null) return stopListening()
        if (_uiState.value.voice == VoiceState.HIDDEN) return
        val before = draft.trimEnd()
        fun hear(text: String) {
            draft = if (before.isEmpty()) text else "$before $text"
        }
        _uiState.update { it.copy(voice = VoiceState.LISTENING) }
        // Lazy, so that `listening` is already this job if it ends at once.
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            var ending = VoiceState.READY
            speech.listen().collect { heard ->
                when (heard) {
                    is SpeechRecognitionState.Partial -> hear(heard.text)
                    is SpeechRecognitionState.Final -> hear(heard.text)
                    is SpeechRecognitionState.Error -> ending = when (heard.error) {
                        SpeechRecognitionError.NO_MATCH, SpeechRecognitionError.TIMEOUT -> VoiceState.NOTHING_HEARD
                        else -> VoiceState.FAILED
                    }
                    SpeechRecognitionState.Ready, SpeechRecognitionState.Ended -> Unit
                }
            }
            listening = null
            _uiState.update { it.copy(voice = ending) }
        }
        listening = job
        job.start()
    }

    /** Ends the dictation and clears what its last attempt reported. */
    fun stopListening() {
        listening?.cancel()
        listening = null
        _uiState.update { if (it.voice == VoiceState.HIDDEN) it else it.copy(voice = VoiceState.READY) }
    }

    fun searchChats(query: String) {
        search = query
        searches.value = query
    }

    fun renameChat(id: ChatId, title: String) {
        if (title.isBlank()) return
        viewModelScope.launch { if (store.rename(id, title) is OperationResult.Failure) storageFailed() }
    }

    /** Asks for the reply to the last question again; a reply that arrives takes the place of the earlier one. */
    fun answerAgain() = exclusive { chat?.let { answer(it) } }

    /** Ends the reply that is arriving; its text stays, marked as cut. */
    fun stop() {
        reply?.cancel()
    }

    fun openChat(id: ChatId) {
        if (id != chat) exclusive { show(id) }
    }

    fun newChat() = exclusive { showNew() }

    /** Only the open chat's own deletion ends the reply that is arriving. */
    fun deleteChat(id: ChatId) {
        if (id == chat) exclusive { delete(id) } else viewModelScope.launch { delete(id) }
    }

    private suspend fun delete(id: ChatId) {
        when (store.delete(id)) {
            is OperationResult.Success -> if (id == chat) showNew()
            is OperationResult.Failure -> storageFailed()
        }
    }

    private fun exclusive(block: suspend () -> Unit) {
        val previous = action
        reply?.cancel()
        stopListening()
        // Lazy, so that `action` is already this job when the block runs and asks whether it is the last.
        val next = viewModelScope.launch(start = CoroutineStart.LAZY) {
            previous?.join()
            block()
        }
        action = next
        next.start()
    }

    private suspend fun show(id: ChatId) {
        when (val turns = store.turns(id)) {
            is OperationResult.Success -> {
                val same = id == chat
                chat = id
                endEdit()
                _uiState.update {
                    it.copy(turns = turns.value, reply = "", learned = if (same) it.learned else emptyMap(), status = AssistantStatus.Idle)
                }
            }
            is OperationResult.Failure -> storageFailed()
        }
    }

    private fun showNew() {
        chat = null
        endEdit()
        _uiState.update { it.copy(turns = emptyList(), reply = "", learned = emptyMap(), status = AssistantStatus.Idle) }
    }

    private fun storageFailed() = _uiState.update { it.copy(status = AssistantStatus.Error(AssistantError.Storage, retryable = false)) }

    /** Ends when the reply does. Not begun if another action already waits: the question stands without a reply. */
    private suspend fun answer(id: ChatId) {
        if (action !== currentCoroutineContext()[Job]) return
        coroutineScope { reply = launch { receive(id) } }
    }

    private suspend fun receive(id: ChatId) {
        // A question is learned from when it gets its reply, not when that reply is replaced; one that was cut does not count.
        val unlearned = _uiState.value.turns.lastOrNull().let { it?.role == AiRole.USER || it?.state == ReplyState.CUT }
        _uiState.update { state ->
            state.copy(turns = state.turns.dropLastWhile { it.role == AiRole.ASSISTANT }, reply = "", status = AssistantStatus.Streaming)
        }
        var text = ""
        var ending = ReplyState.CUT
        var error: AiError? = null
        try {
            generateReply.generate(id).collect { chunk ->
                when (chunk) {
                    is AiChunk.Text -> {
                        text += chunk.delta
                        _uiState.update { it.copy(reply = text) }
                    }
                    is AiChunk.Completed -> {
                        ending = chunk.stopReason.toReplyState()
                        if (text.isBlank() && ending != ReplyState.REFUSED) error = AiError.Unknown(detail = "empty_reply")
                    }
                    is AiChunk.Failed -> error = chunk.error
                }
            }
        } finally {
            withContext(NonCancellable) { finish(id, text, ending, error, unlearned) }
        }
    }

    /** Keeps what arrived. A reply with no text is not kept: the question stands without one, or with its earlier one. */
    private suspend fun finish(id: ChatId, text: String, ending: ReplyState, error: AiError?, unlearned: Boolean) {
        val arrived = text.isNotBlank() || ending == ReplyState.REFUSED
        if (arrived && store.putReply(id, text, ending) is OperationResult.Failure) {
            // Not in the store, but the user has read it: it stays on the screen.
            _uiState.update { it.copy(turns = it.turns + ChatTurn(AiRole.ASSISTANT, text, ending), reply = "") }
            storageFailed()
            return
        }
        show(id)
        if (arrived && error == null && unlearned) learn(id)
        if (error != null) {
            _uiState.update {
                it.copy(
                    status = AssistantStatus.Error(
                        error = error.toAssistantError(),
                        retryable = error.isButtonRetryable(),
                        showProviderCta = error.needsProviderSetup(),
                    ),
                )
            }
        }
    }

    /**
     * Not in [viewModelScope]: a user who reads the reply and leaves is remembered too. What it changed is said under that
     * question's reply, however late it comes, while the chat stays open.
     */
    private fun learn(id: ChatId) {
        val index = _uiState.value.turns.indexOfLast { it.role == AiRole.USER }
        appScope.launch {
            val learned = learnFromChat.learn(id)
            if (learned == Learned()) return@launch
            viewModelScope.launch {
                if (chat != id) return@launch
                _uiState.update { state ->
                    // An edit may have cut the chat shorter: then it is said under what is the last question now.
                    val place = minOf(index, state.turns.indexOfLast { it.role == AiRole.USER })
                    state.copy(learned = state.learned + (place to (state.learned[place] ?: Learned()) + learned))
                }
            }
        }
    }

    /**
     * Saves provider config + optionally updates the API key in Keystore.
     *
     * `providerId` is derived from the base-URL host (lowercase, port and path stripped) so
     * switching endpoints gives isolated Keystore slots. Two providers sharing a host collapse to
     * one slot — acceptable for a single active config.
     *
     * A blank [apiKey] skips the Keystore write (existing key is preserved). [apiKey] is never
     * logged, placed in state, or returned after this call.
     *
     * **Write order: key, then config.** The config write is the observable event, so it must come
     * last — see the inline note below.
     */
    fun saveProvider(baseUrl: String, model: String, apiKey: String) {
        val trimmedUrl = baseUrl.trim()
        if (!trimmedUrl.startsWith("https://")) {
            _uiState.update {
                it.copy(form = it.form.copy(saveError = ProviderSaveError.BASE_URL_NOT_HTTPS))
            }
            return
        }
        val host = try {
            URI(trimmedUrl).host?.lowercase() ?: trimmedUrl.lowercase()
        } catch (_: Exception) {
            trimmedUrl.removePrefix("https://").substringBefore("/").lowercase()
        }
        val providerId = AiProviderId(host)
        viewModelScope.launch {
            // Key BEFORE config. The config write is what makes `activeConfig()` emit, and
            // every observer — including the *other* screen's ViewModel instance — recomputes `keySet`
            // from the secret store on that emit. Writing the config first left a window where an
            // observer read the store before the key landed and then cached "no key set" until the next
            // config change (found on-device during DS-10). It also means a provider is never announced
            // as configured while its key is still missing.
            if (apiKey.isNotBlank()) {
                val keyResult = secretStore.put(SecretKeys.apiKey(providerId), apiKey.trim())
                if (keyResult is OperationResult.Failure) {
                    _uiState.update {
                        it.copy(form = it.form.copy(saveError = ProviderSaveError.KEY_SAVE_FAILED))
                    }
                    return@launch
                }
            }
            val config = AiProviderConfig(
                providerId = providerId,
                baseUrl = trimmedUrl,
                modelId = AiModelId(model.trim()),
                displayName = host,
            )
            val configResult = providerConfig.setActiveConfig(config)
            if (configResult is OperationResult.Failure) {
                _uiState.update {
                    it.copy(form = it.form.copy(saveError = ProviderSaveError.CONFIG_SAVE_FAILED))
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    form = it.form.copy(
                        keySet = it.form.keySet || apiKey.isNotBlank(),
                        saveError = null,
                    ),
                )
            }
        }
    }
}

// ── AiError → AssistantError mapping (feature-local) ─────────────────────────────────────────────
// Lives in :feature:assistant, NOT in core:common. The shared UI error type is in
// core:common with no domain dep by design; putting the mapper there would add a forbidden
// core/common → domain edge. AiError is a domain type, so the mapping happens here in the VM layer.
// The result is an `AssistantError` (a reason, not a sentence): every case lands on a copy chosen
// from resources by `AssistantPresentation`. `Offline` and `Network` share a case because both
// produce the same single rendered sentence.
// Retryability table:
//   Retryable:     Offline / Network / Timeout / RateLimited / ServerError / Unknown
//   Not-retryable: MissingCredentials / Unauthorized / InvalidRequest / InsecureTransport

private fun AiStopReason.toReplyState(): ReplyState = when (this) {
    AiStopReason.REFUSAL -> ReplyState.REFUSED
    AiStopReason.MAX_TOKENS -> ReplyState.CUT
    AiStopReason.COMPLETE, AiStopReason.STOP_SEQUENCE, AiStopReason.OTHER -> ReplyState.COMPLETE
}

internal fun AiError.toAssistantError(): AssistantError = when (this) {
    is AiError.Offline -> AssistantError.Network
    is AiError.Network -> AssistantError.Network
    is AiError.MissingCredentials -> AssistantError.MissingCredentials
    is AiError.Unauthorized -> AssistantError.Unauthorized
    is AiError.RateLimited -> AssistantError.RateLimited
    is AiError.Timeout -> AssistantError.Timeout
    is AiError.ServerError -> AssistantError.ServerError(statusCode)
    is AiError.InvalidRequest -> AssistantError.InvalidRequest(detail)
    is AiError.Unknown -> AssistantError.Unknown
    is AiError.InsecureTransport -> AssistantError.InsecureTransport
}

internal fun AiError.isButtonRetryable(): Boolean = when (this) {
    is AiError.Offline,
    is AiError.Network,
    is AiError.Timeout,
    is AiError.RateLimited,
    is AiError.ServerError,
    is AiError.Unknown -> true

    is AiError.MissingCredentials,
    is AiError.Unauthorized,
    is AiError.InsecureTransport,
    is AiError.InvalidRequest -> false
}

/** True for errors where the fix is updating provider settings, not just retrying. */
internal fun AiError.needsProviderSetup(): Boolean =
    this is AiError.MissingCredentials || this is AiError.Unauthorized || this is AiError.InsecureTransport
