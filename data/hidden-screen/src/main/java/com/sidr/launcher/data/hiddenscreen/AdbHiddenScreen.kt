package com.sidr.launcher.data.hiddenscreen

import com.sidr.launcher.data.hiddenscreen.helper.HelperAnswer
import com.sidr.launcher.data.hiddenscreen.helper.HelperCommand
import com.sidr.launcher.domain.hiddenscreen.HiddenScreen
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity.Connecting
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity.Revoking
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity.WaitingForCode
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity.WaitingForCodeWindow
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity.Working
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenOutcome
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenRights
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenState
import com.sidr.launcher.domain.hiddenscreen.WorkStage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** The rights and the work in order: one thing at a time, and wireless debugging never stays on after Sidr. */
internal class AdbHiddenScreen(
    private val scope: CoroutineScope,
    private val door: AdbDoor,
    private val helper: StateFlow<Helper?>,
) : HiddenScreen {

    private val current = MutableStateFlow(HiddenScreenState())
    override val state: StateFlow<HiddenScreenState> = current.asStateFlow()

    private var job: Job? = null
    private val codes = Channel<String>(Channel.CONFLATED)
    private val showings = Channel<Unit>(Channel.CONFLATED)

    init {
        scope.launch { helper.collect { readRights() } }
    }

    override fun enable() {
        begin(WaitingForCodeWindow) {
            if (!door.onWifi()) return@begin HiddenScreenOutcome.NO_WIFI
            pair() ?: startHelper(keepDebugging = false) ?: HiddenScreenOutcome.ENABLED
        }
    }

    override fun submitCode(code: String) {
        if (code.length == CODE_LENGTH && code.all { it in '0'..'9' }) codes.trySend(code)
    }

    override fun check() {
        begin(Working(SETTINGS, WorkStage.STARTING)) { helperBack() ?: visit(SETTINGS) }
    }

    override fun show() {
        showings.trySend(Unit)
    }

    override fun stop() {
        // Half of a revocation would leave rights behind.
        if (current.value.activity != Revoking) synchronized(this) { job }?.cancel()
    }

    override suspend fun restore(): Boolean {
        if (state.first { it.rights != null }.rights != HiddenScreenRights.AWAY) return true
        begin(Connecting) { helperBack() ?: HiddenScreenOutcome.ENABLED }?.join()
        return state.value.outcome != HiddenScreenOutcome.NOT_CONNECTED && state.value.outcome != HiddenScreenOutcome.NO_WIFI
    }

    override fun revoke() {
        scope.launch {
            synchronized(this@AdbHiddenScreen) { job }?.cancelAndJoin()
            begin(Revoking) {
                // Only the helper can take the permission back, so after a restart it is called for that first.
                if (helper.value == null && door.onWifi()) helperBack()
                door.turnDebugging(false)
                door.forgetKey()
                helper.value?.ask(HelperCommand.REVOKE, null)
                withTimeoutOrNull(HELPER_MS) { helper.first { it == null } }
                if (door.maySwitch()) HiddenScreenOutcome.REVOKED_EXCEPT_PERMISSION else HiddenScreenOutcome.REVOKED
            }
        }
    }

    /** `null` when something is already going on: a second request is not heard. */
    private fun begin(first: HiddenScreenActivity, work: suspend () -> HiddenScreenOutcome): Job? = synchronized(this) {
        if (current.value.activity != null) return null
        current.update { it.copy(activity = first, outcome = null) }
        var outcome = HiddenScreenOutcome.STOPPED
        scope.launch {
            try {
                outcome = work()
            } finally {
                // However it ended: a stop may come after the phone has already taken the key.
                withContext(NonCancellable) { readRights() }
            }
        }.also { started ->
            job = started
            // Not in the coroutine: one cancelled before its first line would leave the activity standing for ever.
            started.invokeOnCompletion { current.update { it.copy(activity = null, outcome = outcome) } }
        }
    }

    private fun step(now: HiddenScreenActivity) = current.update { it.copy(activity = now) }

    private suspend fun readRights() {
        val rights = when {
            !door.supported -> HiddenScreenRights.UNSUPPORTED
            helper.value != null -> HiddenScreenRights.ON
            door.hasKey() -> HiddenScreenRights.AWAY
            else -> HiddenScreenRights.OFF
        }
        current.update { it.copy(rights = rights) }
    }

    /** `null` when the phone has accepted Sidr's key. A refused code is asked for again: the window gives a new one. */
    private suspend fun pair(): HiddenScreenOutcome? {
        while (true) {
            step(WaitingForCodeWindow)
            val port = door.pairingPort() ?: return HiddenScreenOutcome.CODE_WINDOW_NOT_SEEN
            codes.tryReceive()
            step(WaitingForCode)
            val code = withTimeoutOrNull(CODE_MS) { codes.receive() } ?: return HiddenScreenOutcome.CODE_WINDOW_NOT_SEEN
            step(Connecting)
            if (door.pair(port, code)) return null
            current.update { it.copy(outcome = HiddenScreenOutcome.CODE_REFUSED) }
        }
    }

    /** `null` when the helper is here. One that outlived Sidr's process finds it by itself within a second or two. */
    private suspend fun helperBack(): HiddenScreenOutcome? =
        if (helperWithin(MEET_MS)) null else startHelper(keepDebugging = door.debuggingOn)

    /** `null` when the helper is here. Debugging is off again afterwards, whatever came of it. */
    private suspend fun startHelper(keepDebugging: Boolean): HiddenScreenOutcome? {
        if (!door.onWifi()) return HiddenScreenOutcome.NO_WIFI
        try {
            repeat(ATTEMPTS) { attempt ->
                // Samsung does not always announce the entry; switching debugging off and on makes it.
                if (attempt > 0 && door.turnDebugging(false)) delay(SWITCH_MS)
                if (!door.debuggingOn && !door.turnDebugging(true)) return HiddenScreenOutcome.NOT_CONNECTED
                val port = door.entryPort()
                // The phone turns it off itself in a network that the person has not allowed. A second try would ask them again.
                if (port == null && !door.debuggingOn) return HiddenScreenOutcome.NETWORK_NOT_ALLOWED
                when (port?.let { door.startHelper(it) }) {
                    AdbDoor.Entry.STARTED -> if (helperWithin(HELPER_MS)) return null
                    AdbDoor.Entry.KEY_REFUSED -> {
                        door.forgetKey()
                        return HiddenScreenOutcome.KEY_FORGOTTEN
                    }
                    AdbDoor.Entry.FAILED, null -> Unit
                }
            }
            return HiddenScreenOutcome.NOT_CONNECTED
        } finally {
            if (!keepDebugging) door.turnDebugging(false)
        }
    }

    private suspend fun helperWithin(ms: Long): Boolean = withTimeoutOrNull(ms) { helper.first { it != null } } != null

    private suspend fun visit(app: String): HiddenScreenOutcome {
        delay(LEAVE_MS)
        try {
            while (true) {
                when (helper.value?.ask(HelperCommand.OPEN, app)) {
                    null -> return HiddenScreenOutcome.HELPER_GONE
                    HelperAnswer.DONE -> break
                    HelperAnswer.KEYBOARD_OPEN -> {
                        step(Working(app, WorkStage.WAITING_FOR_KEYBOARD))
                        delay(KEYBOARD_MS)
                    }
                    HelperAnswer.NOT_OPENED, HelperAnswer.REFUSED -> return HiddenScreenOutcome.DID_NOT_OPEN
                }
            }
            showings.tryReceive()
            step(Working(app, WorkStage.OPEN))
            val end = withTimeoutOrNull(STAY_MS) {
                merge(showings.receiveAsFlow().map { true }, helper.filter { it == null }.map { false }).first()
            } ?: return HiddenScreenOutcome.TIME_IS_UP
            return when (if (end) helper.value?.ask(HelperCommand.SHOW, null) else null) {
                null -> HiddenScreenOutcome.HELPER_GONE
                HelperAnswer.DONE -> HiddenScreenOutcome.SHOWN
                else -> HiddenScreenOutcome.DID_NOT_OPEN
            }
        } finally {
            withContext(NonCancellable) { helper.value?.ask(HelperCommand.CLOSE, null) }
        }
    }

    internal companion object {
        const val SETTINGS = "com.android.settings"
        const val CODE_LENGTH = 6
        const val ATTEMPTS = 2

        /** Time to leave Sidr for another app before the check begins: that is what it is for. */
        const val LEAVE_MS = 5_000L
        const val STAY_MS = 60_000L
        const val KEYBOARD_MS = 500L
        const val CODE_MS = 180_000L
        const val MEET_MS = 2_500L
        const val HELPER_MS = 8_000L
        const val SWITCH_MS = 1_500L
    }
}
