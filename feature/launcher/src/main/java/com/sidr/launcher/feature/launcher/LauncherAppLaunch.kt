package com.sidr.launcher.feature.launcher

import com.sidr.launcher.domain.intent.ActionExecutionResult
import com.sidr.launcher.domain.intent.ActionExecutor
import com.sidr.launcher.domain.intent.CommandFailure
import com.sidr.launcher.domain.intent.ExecutableAction
import com.sidr.launcher.domain.memory.resolution.RecordResolutionChoiceUseCase
import com.sidr.launcher.domain.memory.resolution.ResolutionLearningToken
import com.sidr.launcher.domain.memory.resolution.ResolvedTarget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * `launchApp()`/`recordChoiceIfPending()` — they are called from both the app grid ([LauncherAppList]'s
 * tap path) and the command pipeline (`onCommandSubmitted`'s AutoLaunch branch), so a shared collaborator
 * both sides hold is what keeps [LauncherAppList] and `LauncherCommandSession` from
 * depending on each other.
 *
 * [launch]'s signature is deliberately `packageName`/`activityName`/`onResult`,
 * not `launch(app: InstalledApp)`: the AutoLaunch branch in
 * `onCommandSubmitted` only ever has a package name plus an optionally-resolved activity name (the
 * app may still be loading), and `onSuggestionClicked`'s fallback branch launches a bare
 * `suggestion.actionId` with no [com.sidr.launcher.domain.model.InstalledApp] at all.
 *
 * [CommandFeedback] is ViewModel-owned state this class has no access to, so [onFeedback] is the
 * narrow callback that replaces the inline `_commandFeedback.value = ...` write (same pattern as
 * [LauncherVoiceInput]'s callbacks).
 *
 * The scope split is load-bearing: [launch] itself — and therefore the
 * feedback write it triggers — runs on [scope] (`viewModelScope`), so
 * it is cancelled if the ViewModel is cleared mid-flight. [recordChoiceIfPending]'s
 * actual store write runs on [applicationScope] on purpose: it must survive the user
 * navigating away right after a launch, which cancels `viewModelScope` but not the application scope.
 */
internal class LauncherAppLaunch(
    private val actionExecutor: ActionExecutor,
    private val recordResolutionChoice: RecordResolutionChoiceUseCase,
    private val applicationScope: CoroutineScope,
    private val scope: CoroutineScope,
    // Narrow callback for the one piece of ViewModel-owned state launchApp() writes.
    private val onFeedback: (CommandFeedback) -> Unit,
) {

    // Transient, VM-internal only. Set whenever the last outcome was an app-ambiguity
    // list; consumed by a subsequent successful app launch to record the user's explicit choice.
    private val _pendingLearningToken = MutableStateFlow<ResolutionLearningToken?>(null)

    /** Arm/clear the pending learned-resolution token (see [_pendingLearningToken] above). */
    fun rememberLearningToken(token: ResolutionLearningToken?) {
        _pendingLearningToken.value = token
    }

    fun launch(
        packageName: String,
        activityName: String?,
        // Optional success signal for callers that need to react to a real launch
        // result (e.g. recording a learned choice, or falling back on an AutoLaunch failure).
        // Callers that pass nothing get no signal.
        onResult: ((success: Boolean) -> Unit)? = null,
    ) {
        scope.launch {
            val action = ExecutableAction.LaunchAppAction(
                packageName = packageName,
                activityName = activityName,
            )
            val result = actionExecutor.execute(action)
            onFeedback(
                when (result) {
                    is ActionExecutionResult.Success -> CommandFeedback.None
                    is ActionExecutionResult.Failure -> CommandFeedback.Failure(result.failure)
                    is ActionExecutionResult.Unsupported -> CommandFeedback.Failure(CommandFailure.Generic)
                },
            )
            // Usage is not recorded here: every launch — this one, the drawer's, a command's — is recorded by the
            // one `UsageRecordingActionExecutor` the `ActionExecutor` binding wears.
            onResult?.invoke(result is ActionExecutionResult.Success)
        }
    }

    /**
     * If the last outcome was an app-ambiguity list awaiting a choice, and
     * [packageName] is one of the candidates that list actually offered, records the explicit choice
     * fire-and-forget on [applicationScope] — the returned [com.sidr.launcher.domain.result.OperationResult]
     * is ignored (the launch already completed; a failed/aborted record must never surface as a launch
     * error). Any app launch (grid tap or candidate tap) ends the pending interaction. A grid tap with
     * no pending token, or a tap on an app the ambiguity list never offered, is a plain launch and
     * never records — the caller makes no other decision here; membership/streak/risk logic lives in
     * the use-cases.
     */
    fun recordChoiceIfPending(packageName: String) {
        val token = _pendingLearningToken.value ?: return
        _pendingLearningToken.value = null
        if (!token.isAppAmbiguityFlow) return
        val chosen = ResolvedTarget.App(packageName)
        if (chosen !in token.candidateSet.targets) return
        applicationScope.launch {
            try {
                recordResolutionChoice.record(token.capabilityKey, token.context, chosen, token.candidateSet)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Non-critical — the app already launched successfully.
            }
        }
    }
}
