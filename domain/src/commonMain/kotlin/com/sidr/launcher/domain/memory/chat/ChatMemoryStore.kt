package com.sidr.launcher.domain.memory.chat

import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.Flow

/**
 * [ChatMemory], kept on the device and sent to the AI provider with the assistant's questions — unlike the launcher's own
 * memory (aliases, learned choices), which never leaves. The bridge and the agent have no way to it (`ChatTurnsReadGuardTest`).
 */
interface ChatMemoryStore {
    /** A read failure is the flow's exception. */
    fun observe(): Flow<ChatMemory>

    suspend fun read(): OperationResult<ChatMemory>

    /** Adds a fact. Only the user's own message is a source of one: see [rememberWhenAsked]. */
    suspend fun add(fact: String): OperationResult<Unit>

    suspend fun correct(id: FactId, fact: String): OperationResult<Unit>

    suspend fun forget(id: FactId): OperationResult<Unit>

    suspend fun turn(on: Boolean): OperationResult<Unit>

    suspend fun instruct(instructions: String): OperationResult<Unit>
}

/** Keeps the fact that the user's [message] asks to remember, if it asks for one and the memory can take it. */
suspend fun ChatMemoryStore.rememberWhenAsked(message: String): OperationResult<Unit> {
    val fact = RememberRequest.factIn(message) ?: return OperationResult.Success(Unit)
    return when (val memory = read()) {
        is OperationResult.Failure -> memory
        is OperationResult.Success -> if (memory.value.outcome(message) == null) add(fact) else OperationResult.Success(Unit)
    }
}
