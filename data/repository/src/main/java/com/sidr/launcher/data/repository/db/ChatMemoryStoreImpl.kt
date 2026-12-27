package com.sidr.launcher.data.repository.db

import com.sidr.launcher.core.common.di.IoDispatcher
import com.sidr.launcher.data.repository.db.dao.ChatMemoryDao
import com.sidr.launcher.data.repository.db.entity.ChatFactEntity
import com.sidr.launcher.data.repository.db.entity.ChatSetupEntity
import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.memory.chat.ChatMemoryStore
import com.sidr.launcher.domain.memory.chat.Fact
import com.sidr.launcher.domain.memory.chat.FactId
import com.sidr.launcher.domain.result.OperationError
import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Room-backed [ChatMemoryStore]. Suspend operations never throw. */
class ChatMemoryStoreImpl @Inject constructor(
    private val dao: ChatMemoryDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ChatMemoryStore {

    override fun observe(): Flow<ChatMemory> = combine(dao.observeFacts(), dao.observeSetup(), ::memory).flowOn(ioDispatcher)

    override suspend fun read(): OperationResult<ChatMemory> = io { memory(dao.facts(), dao.setup()) }

    override suspend fun add(fact: String): OperationResult<Unit> = io { dao.add(ChatFactEntity(text = fact)) }

    override suspend fun correct(id: FactId, fact: String): OperationResult<Unit> = io { dao.correct(id.value, fact) }

    override suspend fun forget(id: FactId): OperationResult<Unit> = io { dao.forget(id.value) }

    override suspend fun turn(on: Boolean): OperationResult<Unit> = io { dao.change { it.copy(memoryOn = on) } }

    override suspend fun instruct(instructions: String): OperationResult<Unit> = io { dao.change { it.copy(instructions = instructions) } }

    private fun memory(facts: List<ChatFactEntity>, setup: ChatSetupEntity?): ChatMemory = (setup ?: ChatSetupEntity()).let { row ->
        ChatMemory(on = row.memoryOn, facts = facts.map { Fact(FactId(it.id), it.text) }, instructions = row.instructions)
    }

    private suspend fun <T> io(block: suspend () -> T): OperationResult<T> = withContext(ioDispatcher) {
        try {
            OperationResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            OperationResult.Failure(OperationError.UnknownError(reason = "db_chat_memory_failed"))
        }
    }
}
