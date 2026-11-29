package com.sidr.launcher.domain.memory.alias

import com.sidr.launcher.domain.intent.CommandNormalizer
import com.sidr.launcher.domain.intent.CommandOutcome
import com.sidr.launcher.domain.memory.resolution.ResolvedCommand
import com.sidr.launcher.domain.memory.resolution.ResolvedTarget
import com.sidr.launcher.domain.repository.InstalledAppsRepository
import com.sidr.launcher.domain.result.OperationResult

/** The wrapped resolver, usually ResolveCommandWithPreferenceUseCase. */
fun interface ResolvedCommandStep {
    suspend fun resolve(rawInput: String): ResolvedCommand
}

/**
 * Explicit-alias decorator. It fills only the gap left by the rule/preference pipeline:
 * every non-Unknown or already-auto-resolved result passes through unchanged.
 *
 * **A fallback path.** An alias is read where the command is routed: the whole command at
 * `RouteCommandUseCase` step 1a, an alias and its word forms in FastPath's launch (`IntentActionResolver`,
 * «открой tg»). This class answers only a [CommandOutcome.Unknown] the route hands back, and the route hands
 * back no `Unknown` in any state, for any input (local-only, no provider, offline and a model that declines
 * each answer with a `Message`; a decline is `UnderstoodNoAction`) — so its `Unknown` branch is dead in
 * production, as is `CommandFeedback.UnknownCommand` (`:feature:launcher`). Kept: an alias whose step-1a start
 * failed (a store write, registry drift) goes on down the chain — online to the model, whose decline is
 * «понял, но Sidr так пока не умеет» — and that answer passes through here unchanged, so such an alias is not
 * launched by this class.
 */
class ResolveCommandWithAliasUseCase(
    private val inner: ResolvedCommandStep,
    private val store: AliasStore,
    private val installedApps: InstalledAppsRepository,
) {
    suspend fun resolve(rawInput: String): ResolvedCommand {
        val resolved = inner.resolve(rawInput)
        if (resolved !is ResolvedCommand.Outcome) return resolved
        val unknown = resolved.outcome as? CommandOutcome.Unknown ?: return resolved

        val phrase = CommandNormalizer.normalize(rawInput)
        val alias = (store.find(phrase) as? OperationResult.Success)?.value ?: return resolved
        val packageName = alias.target.appPackageOrNull() ?: return resolved

        val installed = (installedApps.getInstalledApps() as? OperationResult.Success)?.value.orEmpty()
        if (installed.none { it.packageName == packageName }) return resolved

        return ResolvedCommand.AutoLaunch(
            target = ResolvedTarget.App(packageName),
            fallback = unknown,
        )
    }
}
