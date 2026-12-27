package com.sidr.launcher.domain.ai

import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatStore
import com.sidr.launcher.domain.memory.chat.ChatMemoryStore
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * The model's reply to the last question of one chat. The turns are read here, by the chat's id, so no caller can hand over
 * another chat's: of the chats, only that one's text can leave (`GenerateReplyUseCaseTest`, `ChatStoreImplTest`). What the user
 * wrote for every chat goes with it; when that cannot be read nothing is asked, rather than asked without it.
 *
 * Pure `:domain`: the engine is the port — the router at runtime. Matching ≠ generation: nothing here acts.
 */
class GenerateReplyUseCase(
    private val engine: GenerativeAiEngine,
    private val chats: ChatStore,
    private val memory: ChatMemoryStore,
    private val promptContextBuilder: PromptContextBuilder,
) {
    fun generate(chat: ChatId): Flow<AiChunk> = flow {
        val turns = chats.turns(chat)
        val known = memory.read()
        if (turns !is OperationResult.Success) return@flow emit(AiChunk.Failed(AiError.Unknown(detail = "chat_unreadable")))
        if (known !is OperationResult.Success) return@flow emit(AiChunk.Failed(AiError.Unknown(detail = "memory_unreadable")))
        val request = promptContextBuilder.build(turns.value, known.value)
            ?: return@flow emit(AiChunk.Failed(AiError.InvalidRequest(detail = "no_question")))
        emitAll(engine.generate(request))
    }
}
