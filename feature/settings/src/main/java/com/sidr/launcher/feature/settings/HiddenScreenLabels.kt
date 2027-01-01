package com.sidr.launcher.feature.settings

import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.StringRes
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenOutcome
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenRights
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenState
import com.sidr.launcher.domain.hiddenscreen.WorkStage

/** What goes on, or else how the last thing ended: one line for the screen and for the notification. */
@StringRes
internal fun HiddenScreenState.line(): Int? = when (val now = activity) {
    null -> outcome?.line()
    // While the code is awaited, the only outcome there can be is that the last one was refused.
    HiddenScreenActivity.WaitingForCodeWindow -> outcome?.line() ?: R.string.settings_hidden_screen_waiting_window
    HiddenScreenActivity.WaitingForCode -> outcome?.line() ?: R.string.settings_hidden_screen_waiting_code
    HiddenScreenActivity.Connecting -> R.string.settings_hidden_screen_connecting
    HiddenScreenActivity.Revoking -> R.string.settings_hidden_screen_revoking
    is HiddenScreenActivity.Working -> when (now.stage) {
        WorkStage.STARTING -> R.string.settings_hidden_screen_stage_starting
        WorkStage.WAITING_FOR_KEYBOARD -> R.string.settings_hidden_screen_stage_keyboard
        WorkStage.OPEN -> R.string.settings_hidden_screen_stage_open
    }
}

@StringRes
private fun HiddenScreenOutcome.line(): Int = when (this) {
    HiddenScreenOutcome.ENABLED -> R.string.settings_hidden_screen_enabled
    HiddenScreenOutcome.CODE_WINDOW_NOT_SEEN -> R.string.settings_hidden_screen_no_code
    HiddenScreenOutcome.CODE_REFUSED -> R.string.settings_hidden_screen_code_refused
    HiddenScreenOutcome.NO_WIFI -> R.string.settings_hidden_screen_no_wifi
    HiddenScreenOutcome.USB_DEBUGGING_OFF -> R.string.settings_hidden_screen_usb_off
    HiddenScreenOutcome.NETWORK_NOT_ALLOWED -> R.string.settings_hidden_screen_network_not_allowed
    HiddenScreenOutcome.KEY_FORGOTTEN -> R.string.settings_hidden_screen_key_forgotten
    HiddenScreenOutcome.NOT_CONNECTED -> R.string.settings_hidden_screen_not_connected
    HiddenScreenOutcome.PERMISSION_REFUSED -> R.string.settings_hidden_screen_permission_refused
    HiddenScreenOutcome.SHOWN -> R.string.settings_hidden_screen_shown
    HiddenScreenOutcome.NOT_SHOWN -> R.string.settings_hidden_screen_not_shown
    HiddenScreenOutcome.STOPPED -> R.string.settings_hidden_screen_stopped
    HiddenScreenOutcome.TIME_IS_UP -> R.string.settings_hidden_screen_time_is_up
    HiddenScreenOutcome.DID_NOT_OPEN -> R.string.settings_hidden_screen_did_not_open
    HiddenScreenOutcome.HELPER_GONE -> R.string.settings_hidden_screen_helper_gone
    HiddenScreenOutcome.REVOKED -> R.string.settings_hidden_screen_revoked
}

@StringRes
internal fun HiddenScreenRights.line(): Int = when (this) {
    HiddenScreenRights.UNSUPPORTED -> R.string.settings_hidden_screen_unsupported
    HiddenScreenRights.OFF -> R.string.settings_hidden_screen_off
    HiddenScreenRights.PERMISSION_LEFT -> R.string.settings_hidden_screen_permission_left
    HiddenScreenRights.AWAY -> R.string.settings_hidden_screen_away
    HiddenScreenRights.ON -> R.string.settings_hidden_screen_on
}

/** The name the person knows the app by. */
internal fun Context.appName(packageName: String): String = try {
    packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
} catch (_: PackageManager.NameNotFoundException) {
    packageName
}
