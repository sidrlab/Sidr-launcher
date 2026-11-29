package com.sidr.launcher.domain.ai

import kotlinx.coroutines.flow.Flow

/**
 * Generative text engine — the port for AI **generation**, deliberately separate from
 * `IntentMatcher` (which does **matching**). Matching ≠ generation: do not fold one into the other.
 *
 * Provider-neutral by construction. Implementations (the cloud adapter, a static fallback) live in
 * `:data:*`; `:domain` knows no vendor or wire format. The generate-reply use-case depends only on this
 * interface.
 */
interface GenerativeAiEngine {
    /**
     * Cold flow: collecting it starts the generation; cancelling the collection cancels the
     * underlying request. Expected failures are emitted as a terminal [AiChunk.Failed] and the flow
     * then completes normally — implementations must NOT throw expected errors to the collector.
     */
    fun generate(request: AiRequest): Flow<AiChunk>
}

/**
 * The ordered composite engine the use-case talks to at runtime (cloud → … → static fallback). It is
 * a [GenerativeAiEngine] so callers stay unaware of routing.
 */
interface GenerativeRouter : GenerativeAiEngine
