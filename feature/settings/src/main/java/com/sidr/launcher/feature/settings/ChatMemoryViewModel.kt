package com.sidr.launcher.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.memory.chat.ChatMemoryStore
import com.sidr.launcher.domain.memory.chat.FactId
import com.sidr.launcher.domain.memory.chat.onOneLine
import com.sidr.launcher.domain.result.OperationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** [memory] is `null` until it is read; [failed] says that the last read or write did not succeed. */
data class ChatMemoryUiState(val memory: ChatMemory? = null, val failed: Boolean = false)

/** The user's instructions and the facts they asked the assistant to remember: shown, corrected, deleted, switched off. */
@HiltViewModel
class ChatMemoryViewModel @Inject constructor(private val store: ChatMemoryStore) : ViewModel() {
    private val failed = MutableStateFlow(false)

    val uiState: StateFlow<ChatMemoryUiState> = combine(store.observe(), failed, ::ChatMemoryUiState)
        .catch { emit(ChatMemoryUiState(failed = true)) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ChatMemoryUiState())

    fun turn(on: Boolean) = write { store.turn(on) }

    fun instruct(instructions: String) = write { store.instruct(instructions.trim()) }

    fun correct(id: FactId, fact: String) = write { store.correct(id, fact.onOneLine()) }

    fun forget(id: FactId) = write { store.forget(id) }

    private fun write(change: suspend () -> OperationResult<Unit>) {
        viewModelScope.launch { failed.value = change() is OperationResult.Failure }
    }
}
