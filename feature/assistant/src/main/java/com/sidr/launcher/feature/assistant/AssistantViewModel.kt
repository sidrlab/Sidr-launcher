package com.sidr.launcher.feature.assistant

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.sidr.launcher.domain.preferences.FeatureFlagRepository
import com.sidr.launcher.domain.result.OperationResult
import com.sidr.launcher.domain.security.SecretKeys
import com.sidr.launcher.domain.security.SecureSecretStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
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
    private val providerConfig: AiProviderConfigRepository,
    private val secretStore: SecureSecretStore,
    private val featureFlags: FeatureFlagRepository,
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
    private var entered = false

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

    /**
     * The screen is shown. With a [question] it is a new chat: sent at once if [send] — the user typed it and asked to — and
     * the assistant can send, otherwise left in the composer. Without one the latest chat goes on. Only the first call counts.
     */
    fun enter(question: String?, send: Boolean) {
        if (entered) return
        entered = true
        viewModelScope.launch {
            store.observeChats().catch { }.collect { chats -> _uiState.update { it.copy(chats = chats) } }
        }
        if (question.isNullOrBlank()) {
            exclusive {
                when (val latest = store.latest()) {
                    is OperationResult.Success -> latest.value?.let { show(it) }
                    is OperationResult.Failure -> storageFailed()
                }
            }
            return
        }
        draft = question
        if (send) {
            viewModelScope.launch {
                if (!featureFlags.getFlags().first().localOnlyMode && providerConfig.activeConfig().first() != null) send()
            }
        }
    }

    /** Sends [draft] as the open chat's next question, or as the first one of a new chat. */
    fun send() {
        val question = draft
        if (question.isBlank()) return
        draft = ""
        exclusive {
            val asked = when (val open = chat) {
                null -> store.start(question)
                else -> when (val result = store.ask(open, question)) {
                    is OperationResult.Success -> OperationResult.Success(open)
                    is OperationResult.Failure -> result
                }
            }
            when (asked) {
                is OperationResult.Success -> {
                    show(asked.value)
                    answer(asked.value)
                }
                is OperationResult.Failure -> {
                    if (draft.isEmpty()) draft = question
                    storageFailed()
                }
            }
        }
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
                chat = id
                _uiState.update { it.copy(turns = turns.value, reply = "", status = AssistantStatus.Idle) }
            }
            is OperationResult.Failure -> storageFailed()
        }
    }

    private fun showNew() {
        chat = null
        _uiState.update { it.copy(turns = emptyList(), reply = "", status = AssistantStatus.Idle) }
    }

    private fun storageFailed() = _uiState.update { it.copy(status = AssistantStatus.Error(AssistantError.Storage, retryable = false)) }

    /** Ends when the reply does. Not begun if another action already waits: the question stands without a reply. */
    private suspend fun answer(id: ChatId) {
        if (action !== currentCoroutineContext()[Job]) return
        coroutineScope { reply = launch { receive(id) } }
    }

    private suspend fun receive(id: ChatId) {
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
            withContext(NonCancellable) { finish(id, text, ending, error) }
        }
    }

    /** Keeps what arrived. A reply with no text is not kept: the question stands without one, or with its earlier one. */
    private suspend fun finish(id: ChatId, text: String, ending: ReplyState, error: AiError?) {
        val arrived = text.isNotBlank() || ending == ReplyState.REFUSED
        if (arrived && store.putReply(id, text, ending) is OperationResult.Failure) {
            // Not in the store, but the user has read it: it stays on the screen.
            _uiState.update { it.copy(turns = it.turns + ChatTurn(AiRole.ASSISTANT, text, ending), reply = "") }
            storageFailed()
            return
        }
        show(id)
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
