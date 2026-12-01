package com.sidr.launcher.di

import javax.inject.Qualifier

/**
 * Qualifies the OpenAI-compatible cloud [com.sidr.launcher.domain.ai.GenerativeAiEngine].
 *
 * The cloud engine is tagged rather than bound as the unqualified [GenerativeAiEngine] so the
 * ordered `GenerativeRouter` can take the **unqualified** slot while composing the qualified cloud
 * engine + static fallback (`GenerationProvidesModule`).
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CloudEngine
