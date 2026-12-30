package com.sidr.launcher.data.repository.ai

import com.sidr.launcher.domain.ai.AiChunk
import com.sidr.launcher.domain.ai.AiError
import com.sidr.launcher.domain.ai.AiProviderConfigRepository
import com.sidr.launcher.domain.ai.AiRequest
import com.sidr.launcher.domain.ai.GenerativeAiEngine
import com.sidr.launcher.domain.ai.GenerativeRouter
import com.sidr.launcher.domain.connectivity.ConnectivityChecker
import com.sidr.launcher.domain.preferences.FeatureFlagRepository
import com.sidr.launcher.domain.result.OperationResult
import com.sidr.launcher.domain.security.SecretKeys
import com.sidr.launcher.domain.security.SecureSecretStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow

/**
 * Decides at each collection whether the cloud engine may be asked: local-only mode off, a network, a provider and its key.
 * If not, the reason is the terminal [AiChunk.Failed] — never a canned sentence, which the chat would keep as the model's
 * reply. A future local engine takes its place here, ahead of the cloud (Ph6 slot).
 *
 * Constructor takes the port ([GenerativeAiEngine]) without a qualifier; `:app`'s `GenerationProvidesModule` supplies it.
 */
class DefaultGenerativeRouter(
    private val cloud: GenerativeAiEngine,
    private val connectivity: ConnectivityChecker,
    private val secretStore: SecureSecretStore,
    private val configRepo: AiProviderConfigRepository,
    private val featureFlags: FeatureFlagRepository,
) : GenerativeRouter {

    override fun generate(request: AiRequest): Flow<AiChunk> = flow {
        when (val refusal = refusal()) {
            null -> emitAll(cloud.generate(request))
            else -> emit(AiChunk.Failed(refusal))
        }
    }

    private suspend fun refusal(): AiError? {
        // The assistant offers no way to send in local-only mode, so this reason is not one the screen words.
        if (featureFlags.getFlags().first().localOnlyMode) return AiError.InvalidRequest(detail = "local_only_mode")
        val config = configRepo.activeConfig().firstOrNull() ?: return AiError.MissingCredentials
        val key = (secretStore.get(SecretKeys.apiKey(config.providerId)) as? OperationResult.Success)?.value
        if (key.isNullOrBlank()) return AiError.MissingCredentials
        return if (connectivity.isOnline()) null else AiError.Offline
    }
}
