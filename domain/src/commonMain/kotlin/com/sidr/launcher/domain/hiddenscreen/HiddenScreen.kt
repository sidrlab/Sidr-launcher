package com.sidr.launcher.domain.hiddenscreen

import kotlinx.coroutines.flow.StateFlow

/**
 * Sidr works in another app on a screen the person does not see, while the phone's own screen stays theirs.
 * The rights for it are given by the person, once, and taken back with one button
 * ([ADR](docs/adr/2027-01-01-hidden-screen.md)).
 *
 * Every call returns at once; what came of it is in [state].
 */
interface HiddenScreen {
    val state: StateFlow<HiddenScreenState>

    /** Waits for the system's window with the pairing code, then for [submitCode]. */
    fun enable()

    fun submitCode(code: String)

    /** Opens the phone's settings on the hidden screen and keeps them there for a minute, to show that it works. */
    fun check()

    /** Moves the app in work to the person's screen and leaves it to them. */
    fun show()

    /** Ends whatever is going on: the wait for a code, or the work. */
    fun stop()

    /** Brings the rights back after the phone restarted. `false`: it did not work this time and is worth another try. */
    suspend fun restore(): Boolean

    /** Takes back everything: the helper, the key and the permission. */
    fun revoke()
}

/** [rights] is `null` until they are read; [outcome] is how the last [activity] ended. */
data class HiddenScreenState(
    val rights: HiddenScreenRights? = null,
    val activity: HiddenScreenActivity? = null,
    val outcome: HiddenScreenOutcome? = null,
)

enum class HiddenScreenRights {
    /** The phone is older than Android 12. */
    UNSUPPORTED,
    OFF,

    /** Off, but the permission to change the phone's settings has stayed: only the helper can take it back. */
    PERMISSION_LEFT,

    /** Given, but the helper is not running: the phone restarted and has not been on Wi-Fi since. */
    AWAY,
    ON,
}

sealed interface HiddenScreenActivity {
    data object WaitingForCodeWindow : HiddenScreenActivity
    data object WaitingForCode : HiddenScreenActivity
    data object Connecting : HiddenScreenActivity
    data object Revoking : HiddenScreenActivity
    data class Working(val packageName: String, val stage: WorkStage) : HiddenScreenActivity
}

enum class WorkStage {
    STARTING,

    /** A new window on the hidden screen would close the person's keyboard. */
    WAITING_FOR_KEYBOARD,
    OPEN,
}

enum class HiddenScreenOutcome {
    ENABLED,
    CODE_WINDOW_NOT_SEEN,
    CODE_REFUSED,
    NO_WIFI,

    /** Without it the phone ends the helper as soon as wireless debugging is off. */
    USB_DEBUGGING_OFF,

    /** The phone did not let debugging on in this Wi-Fi network. */
    NETWORK_NOT_ALLOWED,

    /** The phone no longer accepts Sidr's key: the rights have to be given again. */
    KEY_FORGOTTEN,
    NOT_CONNECTED,

    /** The phone did not give the permission to change its settings, so wireless debugging has stayed on. */
    PERMISSION_REFUSED,
    SHOWN,
    NOT_SHOWN,
    STOPPED,
    TIME_IS_UP,
    DID_NOT_OPEN,
    HELPER_GONE,
    REVOKED,
}
