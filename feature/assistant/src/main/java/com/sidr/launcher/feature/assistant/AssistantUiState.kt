package com.sidr.launcher.feature.assistant

import com.sidr.launcher.domain.chat.Chat
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.memory.chat.Learned

data class AssistantUiState(
    /** The kept chats that answer the search, newest first; `null` until they are read. */
    val chats: List<Chat>? = null,
    /** The open chat; `null` for a new one, which is kept nowhere until its first question. */
    val chat: ChatId? = null,
    /** What was said in the open chat. */
    val turns: List<ChatTurn> = emptyList(),
    /** The reply that is arriving, not in [turns] yet. */
    val reply: String = "",
    val status: AssistantStatus = AssistantStatus.Idle,
    /** The question of [turns] that is being edited in the composer; sending it replaces it and everything after it. */
    val editing: Int? = null,
    val voice: VoiceState = VoiceState.HIDDEN,
    /** What questions have changed in the memory since this chat was opened, by the question's place in [turns]. */
    val learned: Map<Int, Learned> = emptyMap(),
    val form: ProviderFormState = ProviderFormState(),
    val localOnly: Boolean = false,
)

/** Voice input: it fills the composer and never sends. */
enum class VoiceState {
    /** No recognizer on this device, or voice input is off in Settings. */
    HIDDEN,
    READY,
    LISTENING,

    /** The last attempt heard no speech. */
    NOTHING_HEARD,
    FAILED,
}

sealed interface AssistantStatus {
    data object Idle : AssistantStatus
    data object Streaming : AssistantStatus

    /**
     * Generation failed. [retryable] drives the Retry button. [showProviderCta] is true for
     * MissingCredentials / Unauthorized / InsecureTransport — the fix is updating provider settings,
     * not retrying with the same config.
     */
    data class Error(
        val error: AssistantError,
        val retryable: Boolean,
        val showProviderCta: Boolean = false,
    ) : AssistantStatus
}

/**
 * Why a generation failed, as a value rather than a sentence.
 *
 * Used in this state slot instead of `core.common.UiError`: the wording lives in string resources and is
 * chosen by `AssistantPresentation`, so the ViewModel carries the *reason* and the screen carries the
 * *language*. The mapping from `domain.ai.AiError` (`AiError.toAssistantError()`) is the one before
 * it: `Offline` and `Network` both land on [Network] because they produce identical output
 * (`UiError.Network`).
 *
 * Public because it is a property type of the public [AssistantStatus.Error]; nothing outside this
 * module consumes it (`:app` imports only `AssistantScreen`/`AssistantProviderScreen`/
 * `AssistantViewModel`).
 */
sealed interface AssistantError {
    data object MissingCredentials : AssistantError
    data object Unauthorized : AssistantError
    data object RateLimited : AssistantError
    data object Timeout : AssistantError

    /** [statusCode] is the provider's HTTP status when it reported one. */
    data class ServerError(val statusCode: Int?) : AssistantError

    /** [detail] is the provider's short, safe diagnostic — never user text or credentials. */
    data class InvalidRequest(val detail: String?) : AssistantError

    /** Offline and transport failures alike: the user-visible outcome is the same. */
    data object Network : AssistantError
    data object Unknown : AssistantError

    /** The chats on this device could not be read or written. */
    data object Storage : AssistantError

    /** No post-quantum connection could be agreed; nothing was sent. */
    data object InsecureTransport : AssistantError

    /** The provider's enclave did not prove itself; nothing was sent. */
    data object EnclaveUnverified : AssistantError
}

/**
 * Why saving the provider form failed, as a value rather than a sentence. The
 * wording lives in `strings.xml` and is selected by `ProviderSaveError.messageRes()`.
 */
enum class ProviderSaveError { BASE_URL_NOT_HTTPS, KEY_SAVE_FAILED, CONFIG_SAVE_FAILED }

/** Non-secret provider form state; the API key is never held here. */
data class ProviderFormState(
    val baseUrl: String = "",
    val modelId: String = "",
    /** True iff a key is persisted in the Keystore for the current provider slot. */
    val keySet: Boolean = false,
    /** Inline validation / save error; null when clean. */
    val saveError: ProviderSaveError? = null,
)
