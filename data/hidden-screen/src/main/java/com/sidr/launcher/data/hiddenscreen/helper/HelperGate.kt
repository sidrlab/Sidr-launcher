package com.sidr.launcher.data.hiddenscreen.helper

/** All that Sidr can ask of the helper. None of them carries a command line, a path or an intent. */
internal enum class HelperCommand {
    OPEN,
    SHOW,
    CLOSE,

    /** Takes the permission to change the phone's settings back from Sidr and ends the helper. */
    REVOKE,
}

/** `REFUSED` stays first: an empty reply reads as zero. */
internal enum class HelperAnswer { REFUSED, DONE, KEYBOARD_OPEN, NOT_OPENED }

/** The hidden screen as the `adb` shell user drives it: [ShellScreen]. */
internal interface Screen {
    fun keyboardOpen(): Boolean
    fun open(app: String): Boolean
    fun show(): Boolean
    fun close()
    fun giveUpRights()
}

/**
 * The only door into a process that has the rights of `adb`: it hears one uid, [HelperCommand] and [APPS], and nothing
 * else. It runs on the helper's side, so a mistake in Sidr cannot widen it.
 */
internal class HelperGate(private val sidrUid: Int, private val screen: Screen) {

    @Synchronized
    fun handle(callerUid: Int, command: Int, app: String?): HelperAnswer {
        if (callerUid != sidrUid) return HelperAnswer.REFUSED
        return when (HelperCommand.entries.getOrNull(command)) {
            HelperCommand.OPEN -> open(app)
            HelperCommand.SHOW -> if (screen.show()) HelperAnswer.DONE else HelperAnswer.NOT_OPENED
            HelperCommand.CLOSE -> HelperAnswer.DONE.also { screen.close() }
            HelperCommand.REVOKE -> HelperAnswer.DONE.also {
                screen.close()
                screen.giveUpRights()
            }
            null -> HelperAnswer.REFUSED
        }
    }

    /** Waits for a command in progress: a screen that is just being made would otherwise outlive the one who asked for it. */
    @Synchronized
    fun sidrGone() = screen.close()

    private fun open(app: String?): HelperAnswer = when {
        app == null || app !in APPS -> HelperAnswer.REFUSED
        screen.keyboardOpen() -> HelperAnswer.KEYBOARD_OPEN
        screen.open(app) -> HelperAnswer.DONE
        else -> HelperAnswer.NOT_OPENED.also { screen.close() }
    }

    companion object {
        /** The apps Sidr has a written path for. So far only the phone's settings, for the check. */
        val APPS = setOf("com.android.settings")
    }
}
