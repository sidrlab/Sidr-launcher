package com.sidr.launcher.di

import com.sidr.launcher.data.repository.db.AliasStoreImpl
import com.sidr.launcher.data.repository.db.ChatMemoryStoreImpl
import com.sidr.launcher.data.repository.db.ChatStoreImpl
import com.sidr.launcher.data.repository.db.LearnedPlanStoreImpl
import com.sidr.launcher.data.repository.db.ResolutionPreferenceStoreImpl
import com.sidr.launcher.domain.chat.ChatStore
import com.sidr.launcher.domain.memory.chat.ChatMemoryStore
import com.sidr.launcher.domain.memory.alias.AliasStore
import com.sidr.launcher.domain.memory.plan.LearnedPlanStore
import com.sidr.launcher.domain.memory.resolution.ResolutionPreferenceStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the learned-resolution [ResolutionPreferenceStore] port to its Room-backed impl.
 * Kept separate from [MemoryProvidesModule] because Hilt forbids mixing `@Provides` and `@Binds` in
 * one module (see the `DatabaseModule`/`HistoryBindsModule` precedent).
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class MemoryBindsModule {

    @Binds
    @Singleton
    abstract fun bindResolutionPreferenceStore(
        impl: ResolutionPreferenceStoreImpl,
    ): ResolutionPreferenceStore

    @Binds
    @Singleton
    abstract fun bindAliasStore(
        impl: AliasStoreImpl,
    ): AliasStore

    /** The learned-plan cache (spec §8) — the on-device Room table, read by step 2c. */
    @Binds
    @Singleton
    abstract fun bindLearnedPlanStore(
        impl: LearnedPlanStoreImpl,
    ): LearnedPlanStore

    @Binds
    @Singleton
    abstract fun bindChatStore(impl: ChatStoreImpl): ChatStore

    @Binds
    @Singleton
    abstract fun bindChatMemoryStore(impl: ChatMemoryStoreImpl): ChatMemoryStore
}
