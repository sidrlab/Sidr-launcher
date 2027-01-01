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
            unready()?.let { return@begin it }
            try {
                pair() ?: startHelper() ?: HiddenScreenOutcome.ENABLED
            } finally {
                // All or nothing: a key without the helper could not work and would not be seen.
                if (helper.value == null) withContext(NonCancellable) { door.forgetKey() }
            }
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
                if (helper.value == null) helperBack()
                door.turnDebugging(false)
                door.forgetKey()
                helper.value?.ask(HelperCommand.REVOKE, null)
                withTimeoutOrNull(HELPER_MS) { helper.first { it == null } }
                if (door.maySwitch() || door.hasKey()) null else HiddenScreenOutcome.REVOKED
            }
        }
    }

    /** `null` when something is already going on: a second request is not heard. */
    private fun begin(first: HiddenScreenActivity, work: suspend () -> HiddenScreenOutcome?): Job? = synchronized(this) {
        if (current.value.activity != null) return null
        current.update { it.copy(activity = first, outcome = null) }
        var outcome: HiddenScreenOutcome? = HiddenScreenOutcome.STOPPED
        scope.launch {
            try {
                outcome = work()
            } finally {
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
        // The only wait here, so it comes first: the helper may appear during it.
        val key = door.hasKey()
        current.update {
            it.copy(
                rights = when {
                    !door.supported -> HiddenScreenRights.UNSUPPORTED
                    helper.value != null -> HiddenScreenRights.ON
                    !door.maySwitch() -> HiddenScreenRights.OFF
                    key -> HiddenScreenRights.AWAY
                    else -> HiddenScreenRights.PERMISSION_LEFT
                },
            )
        }
    }

    private fun unready(): HiddenScreenOutcome? = when {
        !door.usbDebuggingOn -> HiddenScreenOutcome.USB_DEBUGGING_OFF
        !door.onWifi() -> HiddenScreenOutcome.NO_WIFI
        else -> null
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
        if (helperWithin(MEET_MS)) null else startHelper()

    /**
     * `null` when the helper is here. Debugging is off afterwards, whatever came of it and whoever had turned it on: whether
     * that was the person or a former attempt of Sidr cannot be told.
     */
    private suspend fun startHelper(): HiddenScreenOutcome? {
        unready()?.let { return it }
        try {
            repeat(ATTEMPTS) { attempt ->
                if (attempt > 0) {
                    // Samsung does not always announce the entry; switching debugging off and on makes it.
                    door.turnDebugging(false)
                    delay(SWITCH_MS)
                }
                if (!door.debuggingOn && !door.turnDebugging(true)) return HiddenScreenOutcome.NOT_CONNECTED
                var port = door.entryPort()
                // In a network new to it the phone turns debugging off again and asks the person. A second try would ask once more.
                if (port == null && !door.debuggingOn) {
                    if (!allowedWithin(CONSENT_MS)) return HiddenScreenOutcome.NETWORK_NOT_ALLOWED
                    port = door.entryPort()
                }
                when (port?.let { door.startHelper(it) }) {
                    AdbDoor.Entry.STARTED -> if (helperWithin(HELPER_MS)) return null
                    // The first one may only mean that the phone has not written a new key down yet.
                    AdbDoor.Entry.KEY_REFUSED -> if (attempt == ATTEMPTS - 1) {
                        door.forgetKey()
                        return HiddenScreenOutcome.KEY_FORGOTTEN
                    }
                    AdbDoor.Entry.NO_PERMISSION -> return HiddenScreenOutcome.PERMISSION_REFUSED
                    AdbDoor.Entry.FAILED, null -> Unit
                }
            }
            return HiddenScreenOutcome.NOT_CONNECTED
        } finally {
            door.turnDebugging(false)
        }
    }

    private suspend fun allowedWithin(ms: Long): Boolean = withTimeoutOrNull(ms) {
        while (!door.debuggingOn) delay(LOOK_MS)
        true
    } == true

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
                        delay(LOOK_MS)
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
                else -> HiddenScreenOutcome.NOT_SHOWN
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
        const val LOOK_MS = 500L
        const val CODE_MS = 180_000L
        const val CONSENT_MS = 30_000L
        const val MEET_MS = 2_500L
        const val HELPER_MS = 8_000L
        const val SWITCH_MS = 1_500L
    }
}
