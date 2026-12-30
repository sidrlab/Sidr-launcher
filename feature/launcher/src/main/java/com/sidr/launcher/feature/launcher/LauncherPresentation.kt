package com.sidr.launcher.feature.launcher

import androidx.annotation.StringRes
import com.sidr.launcher.domain.intent.CommandFailure
import com.sidr.launcher.domain.intent.CommandMessage
import com.sidr.launcher.domain.intent.ModelUnavailableReason
import com.sidr.launcher.domain.voice.SpeechRecognitionError

/**
 * Feature-local presentation mapping (spec §8), like `AssistantPresentation`:
 * pure Kotlin, no Compose, so the *wording decision* is unit-testable without a Robolectric
 * host, and `LauncherScreen` stays a render.
 */
internal data class FeedbackText(@StringRes val id: Int, val args: List<String> = emptyList())

/**
 * The command grammar is English by construction - `RuleBasedIntentMatcher` parses English verbs - so
 * command examples are arguments from this object, never part of the translatable sentence. A
 * translated `open` would not parse (spec §4). [SHOW_APPS]/[CLEAR] complete the grammar so the whole
 * "Try: open <app>, search <query>, show apps, clear" help line stays out of translatable text too.
 */
internal object CommandExamples {
    const val OPEN_APP = "open <app>"
    const val SEARCH_QUERY = "search <query>"
    const val SHOW_APPS = "show apps"
    const val CLEAR = "clear"
    const val OPEN_TELEGRAM = "open telegram"
}

/**
 * `null` means "this branch is not resource-backed": [CommandFeedback.None] renders nothing, and
 * [CommandFeedback.Message] is dev-console output rendered verbatim (spec §3.2). Returning `null`
 * rather than throwing keeps a mis-routed dev string harmless.
 */
internal fun feedbackText(feedback: CommandFeedback): FeedbackText? = when (feedback) {
    CommandFeedback.None -> null
    is CommandFeedback.Message -> null
    CommandFeedback.EmptyInput ->
        FeedbackText(R.string.launcher_feedback_empty_input, listOf(CommandExamples.OPEN_TELEGRAM))
    CommandFeedback.LowConfidence -> FeedbackText(R.string.launcher_feedback_low_confidence)
    CommandFeedback.UnknownCommand -> FeedbackText(
        R.string.launcher_feedback_unknown_command,
        listOf(CommandExamples.OPEN_APP, CommandExamples.SEARCH_QUERY),
    )
    is CommandFeedback.Domain -> when (val m = feedback.message) {
        CommandMessage.Help -> FeedbackText(
            R.string.launcher_message_help,
            listOf(
                CommandExamples.OPEN_APP,
                CommandExamples.SEARCH_QUERY,
                CommandExamples.SHOW_APPS,
                CommandExamples.CLEAR,
            ),
        )
        CommandMessage.HelpBrief -> FeedbackText(
            R.string.launcher_message_help_brief,
            listOf(CommandExamples.OPEN_APP, CommandExamples.SEARCH_QUERY),
        )
        is CommandMessage.NoAppFound -> FeedbackText(R.string.launcher_feedback_no_app_found, listOf(m.query))
        // A value its sort could not read, said in the words written for it. A named
        // limit: at the bridge those may be the MODEL's words, quoted here with no
        // model mark; a marked variant would be a sixth string key.
        is CommandMessage.ValueNotUnderstood -> FeedbackText(R.string.launcher_message_value_not_understood, listOf(m.words))
        CommandMessage.ShowingAllApps -> FeedbackText(R.string.launcher_message_showing_all_apps)
        CommandMessage.AssistantComingSoon -> FeedbackText(R.string.launcher_message_assistant_soon)
        is CommandMessage.Verbatim -> FeedbackText(R.string.launcher_message_verbatim, listOf(m.text))
        // The mutually exclusive reasons understanding is unavailable (three, and a fourth,
        // [UnderstandingModelUnavailable], with seven causes of its own). Each
        // names a different fix, which is the whole point of not collapsing them back into one line.
        CommandMessage.UnderstandingLocalOnly ->
            FeedbackText(R.string.launcher_understanding_local_only)
        CommandMessage.UnderstandingNeedsProvider ->
            FeedbackText(R.string.launcher_understanding_needs_provider)
        CommandMessage.UnderstandingNeedsNetwork ->
            FeedbackText(R.string.launcher_understanding_needs_network)
        // The model read the command and found no tool for it.
        CommandMessage.UnderstoodNoAction -> FeedbackText(R.string.launcher_model_declined)
        is CommandMessage.UnderstandingModelUnavailable -> FeedbackText(
            when (m.reason) {
                ModelUnavailableReason.CREDENTIALS -> R.string.launcher_model_unavailable_credentials
                ModelUnavailableReason.REQUEST_REJECTED -> R.string.launcher_model_unavailable_request_rejected
                ModelUnavailableReason.ENCLAVE_UNVERIFIED -> R.string.launcher_model_unavailable_enclave_unverified
                ModelUnavailableReason.PROVIDER_FAILING -> R.string.launcher_model_unavailable_provider_failing
                ModelUnavailableReason.TIMED_OUT -> R.string.launcher_model_unavailable_timed_out
                ModelUnavailableReason.NETWORK -> R.string.launcher_model_unavailable_network
                ModelUnavailableReason.UNREADABLE -> R.string.launcher_model_unavailable_unreadable
            },
        )
    }
    is CommandFeedback.Failure -> when (feedback.failure) {
        CommandFailure.Generic -> FeedbackText(R.string.launcher_failure_generic)
        CommandFailure.CantOpenApp -> FeedbackText(R.string.launcher_failure_cant_open_app)
        CommandFailure.NoSearchApp -> FeedbackText(R.string.launcher_failure_no_search_app)
        CommandFailure.CantOpenUrl -> FeedbackText(R.string.launcher_failure_cant_open_url)
        CommandFailure.NoStoreApp -> FeedbackText(R.string.launcher_failure_no_store_app)
    }
    is CommandFeedback.VoiceError -> FeedbackText(
        when (feedback.error) {
            SpeechRecognitionError.PERMISSION_DENIED -> R.string.launcher_voice_permission_denied
            SpeechRecognitionError.UNAVAILABLE -> R.string.launcher_voice_unavailable
            SpeechRecognitionError.NO_MATCH -> R.string.launcher_voice_no_match
            SpeechRecognitionError.BUSY -> R.string.launcher_voice_busy
            SpeechRecognitionError.NETWORK -> R.string.launcher_voice_network
            SpeechRecognitionError.TIMEOUT -> R.string.launcher_voice_timeout
            SpeechRecognitionError.UNKNOWN -> R.string.launcher_voice_unknown
        },
    )
    is CommandFeedback.Suggestion -> when (val i = feedback.intent) {
        is SuggestedIntent.LaunchApp -> FeedbackText(R.string.launcher_suggest_launch_app, listOf(i.query))
        is SuggestedIntent.Search -> FeedbackText(R.string.launcher_suggest_search, listOf(i.query))
        SuggestedIntent.OpenSettings -> FeedbackText(R.string.launcher_suggest_open_settings)
        SuggestedIntent.SimpleCommand -> FeedbackText(R.string.launcher_suggest_simple_command)
        is SuggestedIntent.OpenUrl -> FeedbackText(R.string.launcher_suggest_open_url, listOf(i.url))
        is SuggestedIntent.PlayStoreSearch -> FeedbackText(R.string.launcher_suggest_play_store, listOf(i.query))
        SuggestedIntent.Unknown -> FeedbackText(R.string.launcher_suggest_unknown)
    }
    // B-7: one app offered for a word form is asked
    // by name — «Вы имели в виду «Миравин»?», the interpretation surface's own sentence; several apps, offered
    // or not, keep the list's header. Either way a tap on the list LAUNCHES (the act it confirms is a launch).
    is CommandFeedback.Ambiguous ->
        if (feedback.confirm && feedback.candidates.size == 1) {
            FeedbackText(R.string.launcher_interpretation_did_you_mean, listOf(feedback.candidates.single().label))
        } else {
            FeedbackText(R.string.launcher_feedback_ambiguous)
        }
}

/**
 * Whether the line carries «Настроить провайдера» (F1): only where the provider screen can fix
 * the cause - no provider, a key the provider refused, a request it rejected (usually the model's name).
 */
internal fun CommandMessage.offersProviderSetup(): Boolean = when (this) {
    CommandMessage.UnderstandingNeedsProvider -> true
    is CommandMessage.UnderstandingModelUnavailable ->
        reason == ModelUnavailableReason.CREDENTIALS || reason == ModelUnavailableReason.REQUEST_REJECTED
    else -> false
}

/**
 * Named, not worded (spec §3.5) — mirrors domain's `CommandMessage`/`CommandFailure` split for
 * the two [com.sidr.launcher.domain.result.OperationError] branches that both `LauncherViewModel` and
 * `AppDrawerViewModel` map into `UiState.Error` (both load the same [InstalledAppsRepository], so both
 * can surface the identical `PermissionDenied("QUERY_ALL_PACKAGES")` / `DeviceNotCapable` failure —
 * hence one shared type/mapper instead of two near-identical ones). `core.common.UiError` has no
 * typed-argument slot (a cross-feature type), so this value cannot reach the
 * render side through `UiState.Error` itself.
 *
 * Each ViewModel exposes this typed value **alongside** its own `uiState`
 * (`AppDrawerViewModel.loadErrorDetail` / `LauncherViewModel.appListErrorDetail`), mirroring how
 * `LauncherViewModel` exposes `commandFeedback` alongside
 * `uiState`. [appDrawerErrorText] is exercised directly by `LauncherPresentationTest` AND is the
 * function `AppDrawerScreen.kt`/`LauncherScreen.kt` call via
 * `sidrString(appDrawerErrorText(e).id, *appDrawerErrorText(e).args.toTypedArray())`. Each `uiState`'s
 * own `UiState.Error(UiError.Message(...), retryable)` is deliberately the English
 * fallback — `core/common` stays untouched, and that fallback can be retired
 * once `UiState`/`UiError` gain a typed slot, or this surface migrates off `core.common.UiState`
 * entirely (as `AssistantError` replaces `UiError` for the Assistant screen).
 */
// Public (unlike FeedbackText/CommandExamples above): AppDrawerError is exposed on
// AppDrawerViewModel.loadErrorDetail / LauncherViewModel.appListErrorDetail — both public
// StateFlow<AppDrawerError?> properties — so it can't stay internal without a
// "public property exposes internal type" compile error. Mirrors CommandFeedback/SuggestedIntent above,
// which are public for the identical reason (LauncherViewModel.commandFeedback is public).
sealed interface AppDrawerError {
    data class PermissionDenied(val permission: String) : AppDrawerError
    data class DeviceNotCapable(val feature: String) : AppDrawerError
}

internal fun appDrawerErrorText(error: AppDrawerError): FeedbackText = when (error) {
    is AppDrawerError.PermissionDenied ->
        FeedbackText(R.string.launcher_drawer_permission_denied, listOf(error.permission))
    is AppDrawerError.DeviceNotCapable ->
        FeedbackText(R.string.launcher_drawer_not_supported, listOf(error.feature))
}
