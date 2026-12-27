package com.sidr.launcher.domain.ai

import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatStore
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * The model's reply to the last question of one chat. The turns are read here, by the chat's id, so no caller can hand over
 * another chat's: the only text that can leave is that chat's own (`GenerateReplyUseCaseTest`, `ChatStoreImplTest`).
 *
 * Pure `:domain`: the engine is the port — the router at runtime. Matching ≠ generation: nothing here acts.
 */
class GenerateReplyUseCase(
    private val engine: GenerativeAiEngine,
    private val chats: ChatStore,
    private val promptContextBuilder: PromptContextBuilder,
) {
    fun generate(chat: ChatId): Flow<AiChunk> = flow {
        when (val turns = chats.turns(chat)) {
            is OperationResult.Failure -> emit(AiChunk.Failed(AiError.Unknown(detail = "chat_unreadable")))
            is OperationResult.Success -> {
                val request = promptContextBuilder.build(turns.value)
                if (request == null) {
                    emit(AiChunk.Failed(AiError.InvalidRequest(detail = "no_question")))
                } else {
                    emitAll(engine.generate(request))
                }
            }
        }
    }
}
