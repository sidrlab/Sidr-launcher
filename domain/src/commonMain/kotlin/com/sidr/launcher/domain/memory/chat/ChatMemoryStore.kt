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

    suspend fun add(fact: String): OperationResult<Unit>

    suspend fun correct(id: FactId, fact: String): OperationResult<Unit>

    suspend fun forget(id: FactId): OperationResult<Unit>

    suspend fun turn(on: Boolean): OperationResult<Unit>

    suspend fun instruct(instructions: String): OperationResult<Unit>
}
