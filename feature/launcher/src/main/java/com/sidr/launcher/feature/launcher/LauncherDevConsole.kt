package com.sidr.launcher.feature.launcher

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The Developer Command console — session-only and in-memory, with no
 * persisted key.
 *
 * [ConsoleLine] is a top-level type in `HomeInputResults.kt` (same package), so it is imported
 * implicitly via the shared package.
 *
 * The class takes no `scope: CoroutineScope`: nothing here launches a coroutine.
 */
internal class LauncherDevConsole {

    private val _armed = MutableStateFlow(false)
    val armed: StateFlow<Boolean> = _armed.asStateFlow()

    private val _consoleOn = MutableStateFlow(false)
    val consoleOn: StateFlow<Boolean> = _consoleOn.asStateFlow()

    private val _lines = MutableStateFlow<List<ConsoleLine>>(emptyList())
    val lines: StateFlow<List<ConsoleLine>> = _lines.asStateFlow()

    fun arm() {
        _armed.value = true
    }

    fun toggle(on: Boolean) {
        _consoleOn.value = on
    }

    fun append(command: String, summary: String) {
        _lines.value = _lines.value + ConsoleLine(command, summary)
    }
}
