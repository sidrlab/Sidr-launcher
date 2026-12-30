package com.sidr.launcher.core.testing

import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.memory.chat.ChatMemoryStore
import com.sidr.launcher.domain.memory.chat.Fact
import com.sidr.launcher.domain.memory.chat.FactId
import com.sidr.launcher.domain.result.OperationError
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory [ChatMemoryStore]. With [failing] every operation is a Failure and [observe] throws. */
class FakeChatMemoryStore(var failing: Boolean = false) : ChatMemoryStore {
    val state = MutableStateFlow(ChatMemory())
    private var nextId = 1L

    private fun write(change: (ChatMemory) -> ChatMemory): OperationResult<Unit> {
        if (failing) return OperationResult.Failure(OperationError.UnknownError("io"))
        state.value = change(state.value)
        return OperationResult.Success(Unit)
    }

    override fun observe() = state.map { if (failing) error("io") else it }

    override suspend fun read(): OperationResult<ChatMemory> =
        if (failing) OperationResult.Failure(OperationError.UnknownError("io")) else OperationResult.Success(state.value)

    override suspend fun add(fact: String) = write { it.copy(facts = it.facts + Fact(FactId(nextId++), fact)) }

    override suspend fun correct(id: FactId, fact: String) = write { memory ->
        memory.copy(facts = memory.facts.map { if (it.id == id) it.copy(text = fact) else it })
    }

    override suspend fun forget(id: FactId) = write { memory -> memory.copy(facts = memory.facts.filter { it.id != id }) }

    override suspend fun turn(on: Boolean) = write { it.copy(on = on) }

    override suspend fun instruct(instructions: String) = write { it.copy(instructions = instructions) }
}
