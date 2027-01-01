package com.sidr.launcher.data.hiddenscreen

/** The phone's own wireless debugging, step by step. The order of the steps and every refusal belong to [AdbHiddenScreen]. */
internal interface AdbDoor {
    /** Android 12 and newer: before it the hidden screen cannot be kept from taking the person's keyboard. */
    val supported: Boolean

    /** Wireless debugging. Changing it needs the permission that [startHelper] takes. */
    val debuggingOn: Boolean
    fun turnDebugging(on: Boolean): Boolean
    fun maySwitch(): Boolean
    fun onWifi(): Boolean

    /** While it is on, the phone's `adb` lives on after wireless debugging, and with it the helper: they are one process group. */
    val usbDebuggingOn: Boolean

    suspend fun hasKey(): Boolean

    /** Also gives the phone its own term for keys back ([KeyTerm]), which needs the permission: before it is revoked. */
    suspend fun forgetKey()

    /** The port behind the window with the code; `null` when nobody opened it in time. */
    suspend fun pairingPort(): Int?
    suspend fun pair(port: Int, code: String): Boolean

    /** The port that accepts the key; `null` when the phone did not announce it in time. */
    suspend fun entryPort(): Int?

    /** Takes the permission to switch debugging, lifts the term of the key and starts the helper, in place of an old one. */
    suspend fun startHelper(port: Int): Entry

    enum class Entry { STARTED, KEY_REFUSED, NO_PERMISSION, FAILED }
}
