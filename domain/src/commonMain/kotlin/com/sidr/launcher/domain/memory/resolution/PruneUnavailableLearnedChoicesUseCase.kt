package com.sidr.launcher.domain.memory.resolution

import com.sidr.launcher.domain.repository.InstalledAppsRepository
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.first

class PruneUnavailableLearnedChoicesUseCase(
    private val store: ResolutionPreferenceStore,
    private val installedApps: InstalledAppsRepository,
) {
    /** Best-effort: delete preferences whose target app is no longer installed. An unread app list deletes nothing. */
    suspend fun prune(): OperationResult<Unit> {
        val installed = when (val apps = installedApps.getInstalledApps()) {
            is OperationResult.Failure -> return apps
            is OperationResult.Success -> apps.value.map { it.packageName }.toSet()
        }
        store.observeAll().first().forEach { pref ->
            val pkg = pref.preferredTarget.appPackageOrNull() ?: return@forEach
            if (pkg !in installed) store.delete(pref.capabilityKey, pref.context)
        }
        return OperationResult.Success(Unit)
    }
}
