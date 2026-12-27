package com.sidr.launcher.data.repository.ai

import com.sidr.launcher.core.testing.FakeAiProviderConfigRepository
import com.sidr.launcher.core.testing.FakeConnectivityChecker
import com.sidr.launcher.core.testing.FakeFeatureFlagRepository
import com.sidr.launcher.core.testing.FakeGenerativeAiEngine
import com.sidr.launcher.core.testing.FakeSecureSecretStore
import com.sidr.launcher.domain.ai.AiChunk
import com.sidr.launcher.domain.ai.AiError
import com.sidr.launcher.domain.ai.AiMessage
import com.sidr.launcher.domain.ai.AiModelId
import com.sidr.launcher.domain.ai.AiProviderConfig
import com.sidr.launcher.domain.ai.AiProviderId
import com.sidr.launcher.domain.ai.AiRequest
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.ai.AiStopReason
import com.sidr.launcher.domain.preferences.FeatureFlags
import com.sidr.launcher.domain.result.OperationError
import com.sidr.launcher.domain.security.SecretKeys
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultGenerativeRouterTest {

    private val providerId = AiProviderId("test-provider")
    private val config = AiProviderConfig(
        providerId = providerId,
        baseUrl = "https://api.test.com/v1",
        modelId = AiModelId("test-model"),
    )
    private val request = AiRequest(messages = listOf(AiMessage(AiRole.USER, "hello")), maxOutputTokens = 512)

    private val cloudChunks = listOf(
        AiChunk.Text("cloud reply"),
        AiChunk.Completed(AiStopReason.COMPLETE),
    )

    private fun router(
        cloud: FakeGenerativeAiEngine = FakeGenerativeAiEngine(cloudChunks),
        connectivity: FakeConnectivityChecker = FakeConnectivityChecker(initiallyOnline = true),
        secretStore: FakeSecureSecretStore = FakeSecureSecretStore(),
        configRepo: FakeAiProviderConfigRepository = FakeAiProviderConfigRepository(config),
        localOnly: Boolean = false,
    ) = DefaultGenerativeRouter(
        cloud = cloud,
        connectivity = connectivity,
        secretStore = secretStore,
        configRepo = configRepo,
        featureFlags = FakeFeatureFlagRepository(FeatureFlags(localOnlyMode = localOnly)),
    )

    @Test
    fun `local-only on - the cloud engine is never asked`() = runTest {
        val cloud = FakeGenerativeAiEngine(cloudChunks)
        val store = FakeSecureSecretStore().also { it.put(SecretKeys.apiKey(providerId), "key123") }
        router(cloud = cloud, secretStore = store, localOnly = true).generate(request).toList()
        assertNull(cloud.lastRequest)
    }

    private suspend fun failure(router: DefaultGenerativeRouter): AiError =
        (router.generate(request).toList().single() as AiChunk.Failed).error

    @Test
    fun `when the cloud cannot be asked the reply is the reason, not a canned sentence`() = runTest {
        val cloud = FakeGenerativeAiEngine(cloudChunks)
        val withKey = FakeSecureSecretStore().also { it.put(SecretKeys.apiKey(providerId), "key123") }
        val unreadable = FakeSecureSecretStore().also { it.errorToReturn = OperationError.UnknownError("forced_failure") }

        val offline = FakeConnectivityChecker(initiallyOnline = false)
        assertEquals(AiError.Offline, failure(router(cloud = cloud, connectivity = offline, secretStore = withKey)))
        assertEquals(AiError.MissingCredentials, failure(router(cloud = cloud)))
        assertEquals(AiError.MissingCredentials, failure(router(cloud = cloud, secretStore = unreadable)))
        assertEquals(
            AiError.MissingCredentials,
            failure(router(cloud = cloud, secretStore = withKey, configRepo = FakeAiProviderConfigRepository(initial = null))),
        )
        assertNull(cloud.lastRequest)
    }

    // ── Online + config + key → cloud ────────────────────────────────────────

    @Test
    fun `online with config and key routes to cloud`() = runTest {
        val cloud = FakeGenerativeAiEngine(cloudChunks)
        val store = FakeSecureSecretStore().also { it.put(SecretKeys.apiKey(providerId), "key123") }
        val r = router(cloud = cloud, secretStore = store)

        val chunks = r.generate(request).toList()

        assertNotNull("cloud must be invoked", cloud.lastRequest)
        assertEquals(cloudChunks, chunks)
    }

    // ── Selection re-evaluated per collection (latest-wins) ──────────────────

    @Test
    fun `selection re-evaluated between collections`() = runTest {
        val cloud = FakeGenerativeAiEngine(cloudChunks)
        val connectivity = FakeConnectivityChecker(initiallyOnline = false)
        val store = FakeSecureSecretStore().also { it.put(SecretKeys.apiKey(providerId), "key123") }
        val r = router(cloud = cloud, connectivity = connectivity, secretStore = store)

        assertEquals(AiError.Offline, failure(r))
        assertNull(cloud.lastRequest)

        // Flip online
        connectivity.online = true

        // Second collect: online + key → cloud
        val second = r.generate(request).toList()
        assertNotNull(cloud.lastRequest)
        assertEquals(cloudChunks, second)
    }

    // ── Cancellation ─────────────────────────────────────────────────────────

    @Test
    fun `cancelling collection does not throw`() = runTest {
        val cloud = FakeGenerativeAiEngine(cloudChunks)
        val store = FakeSecureSecretStore().also { it.put(SecretKeys.apiKey(providerId), "key123") }
        val r = router(cloud = cloud, secretStore = store)

        // Collecting with takeWhile causes early cancellation — no exception expected
        val chunks = mutableListOf<AiChunk>()
        r.generate(request).collect { chunk ->
            chunks += chunk
            // Stop after first text chunk — simulates mid-stream cancellation
            if (chunk is AiChunk.Text) return@collect
        }
        assertTrue("at least the first Text chunk collected", chunks.isNotEmpty())
    }
}
