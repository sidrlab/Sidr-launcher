package com.sidr.launcher.di

import com.sidr.launcher.data.repository.ai.DefaultGenerativeRouter
import com.sidr.launcher.domain.ai.AiProviderConfigRepository
import com.sidr.launcher.domain.ai.GenerateReplyUseCase
import com.sidr.launcher.domain.ai.GenerativeAiEngine
import com.sidr.launcher.domain.ai.GenerativeRouter
import com.sidr.launcher.domain.ai.PromptContextBuilder
import com.sidr.launcher.domain.chat.ChatStore
import com.sidr.launcher.domain.memory.chat.ChatMemoryStore
import com.sidr.launcher.domain.memory.chat.LearnFromChatUseCase
import com.sidr.launcher.domain.connectivity.ConnectivityChecker
import com.sidr.launcher.domain.preferences.FeatureFlagRepository
import com.sidr.launcher.domain.security.SecureSecretStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Wires the generation seam.
 *
 * Binding summary:
 *  - [@CloudEngine] [GenerativeAiEngine] → provided by [AiCloudProvidesModule]
 *  - [GenerativeRouter] → [DefaultGenerativeRouter] in front of the cloud engine, via ports only
 *  - unqualified [GenerativeAiEngine] → the [GenerativeRouter] (the only unqualified binding, so
 *    [GenerateReplyUseCase] receives it without ambiguity)
 *  - [PromptContextBuilder] → plain default instance (no Android context needed)
 *  - [GenerateReplyUseCase] → depends on unqualified engine + chat store + chat memory + builder above
 *
 * Nothing here is on the launcher cold path — all bindings are lazy singletons injected only
 * when the assistant surface is first used.
 */
@Module
@InstallIn(SingletonComponent::class)
object GenerationProvidesModule {

    @Provides
    @Singleton
    fun provideGenerativeRouter(
        @CloudEngine cloud: GenerativeAiEngine,
        connectivity: ConnectivityChecker,
        secretStore: SecureSecretStore,
        configRepo: AiProviderConfigRepository,
        featureFlags: FeatureFlagRepository,
    ): GenerativeRouter = DefaultGenerativeRouter(
        cloud = cloud,
        connectivity = connectivity,
        secretStore = secretStore,
        configRepo = configRepo,
        featureFlags = featureFlags,
    )

    @Provides
    @Singleton
    fun provideGenerativeAiEngine(router: GenerativeRouter): GenerativeAiEngine = router

    @Provides
    @Singleton
    fun providePromptContextBuilder(): PromptContextBuilder = PromptContextBuilder()

    @Provides
    @Singleton
    fun provideGenerateReplyUseCase(
        engine: GenerativeAiEngine,
        chats: ChatStore,
        memory: ChatMemoryStore,
        promptContextBuilder: PromptContextBuilder,
    ): GenerateReplyUseCase = GenerateReplyUseCase(engine, chats, memory, promptContextBuilder)

    @Provides
    @Singleton
    fun provideLearnFromChatUseCase(
        engine: GenerativeAiEngine,
        chats: ChatStore,
        memory: ChatMemoryStore,
    ): LearnFromChatUseCase = LearnFromChatUseCase(engine, chats, memory)
}
