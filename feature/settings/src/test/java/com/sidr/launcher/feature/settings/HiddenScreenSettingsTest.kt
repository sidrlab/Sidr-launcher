package com.sidr.launcher.feature.settings

import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity.Working
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenOutcome
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenRights
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenState
import com.sidr.launcher.domain.hiddenscreen.WorkStage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HiddenScreenSettingsTest {
    @get:Rule val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val done = mutableListOf<String>()

    private fun str(id: Int, vararg args: Any) = context.getString(id, *args)
    private fun said(id: Int, vararg args: Any) = compose.onNodeWithText(str(id, *args)).assertExists()
    private fun button(id: Int) = hasText(str(id), ignoreCase = true) and hasClickAction()
    private fun tap(id: Int) = compose.onNode(button(id)).performScrollTo().performClick()

    private fun show(state: HiddenScreenState) = compose.setContent {
        SidrTheme(darkTheme = true) {
            HiddenScreenContent(
                state, {}, { done += "enable" }, { done += "check" }, { done += "show" }, { done += "stop" }, { done += "revoke" },
            )
        }
    }

    private fun buttonsAre(vararg ids: Int) = listOf(
        R.string.settings_hidden_screen_enable, R.string.settings_hidden_screen_check, R.string.settings_hidden_screen_revoke,
        R.string.settings_hidden_screen_show, R.string.settings_hidden_screen_stop, R.string.settings_hidden_screen_open_settings,
    ).forEach { compose.onAllNodes(button(it)).assertCountEquals(if (it in ids) 1 else 0) }

    @Test fun `switched off, it says what Sidr will be able to do, and only offers to turn it on`() {
        show(HiddenScreenState(HiddenScreenRights.OFF))
        listOf(
            R.string.settings_hidden_screen_about, R.string.settings_hidden_screen_can, R.string.settings_hidden_screen_cannot,
            R.string.settings_hidden_screen_permission, R.string.settings_hidden_screen_keys,
        ).forEach { said(it) }
        buttonsAre(R.string.settings_hidden_screen_enable)
        tap(R.string.settings_hidden_screen_enable)
        assertEquals(listOf("enable"), done)
    }

    @Test fun `without notifications the work does not begin, and the screen says why`() {
        shadowOf(context.getSystemService(NotificationManager::class.java)).setNotificationsEnabled(false)
        show(HiddenScreenState(HiddenScreenRights.ON))
        tap(R.string.settings_hidden_screen_check)
        assertEquals(emptyList<String>(), done)
        said(R.string.settings_hidden_screen_notifications_off)
    }

    @Test fun `without notifications there is nowhere to type the code, and the rights are not asked for`() {
        shadowOf(context.getSystemService(NotificationManager::class.java)).setNotificationsEnabled(false)
        show(HiddenScreenState(HiddenScreenRights.OFF))
        tap(R.string.settings_hidden_screen_enable)
        assertEquals(emptyList<String>(), done)
    }

    @Test fun `while the code is awaited, the steps are here`() {
        show(HiddenScreenState(HiddenScreenRights.OFF, HiddenScreenActivity.WaitingForCode, HiddenScreenOutcome.CODE_REFUSED))
        said(R.string.settings_hidden_screen_code_refused)
        said(R.string.settings_hidden_screen_steps)
        buttonsAre(R.string.settings_hidden_screen_open_settings, R.string.settings_hidden_screen_stop)
    }

    @Test fun `a permission that stayed is named, and turning on is the way to take it back`() {
        show(HiddenScreenState(HiddenScreenRights.PERMISSION_LEFT))
        said(R.string.settings_hidden_screen_permission_left)
        buttonsAre(R.string.settings_hidden_screen_enable)
    }

    @Test fun `debugging over USB that is off is said together with the way to it`() {
        show(HiddenScreenState(HiddenScreenRights.OFF, outcome = HiddenScreenOutcome.USB_DEBUGGING_OFF))
        said(R.string.settings_hidden_screen_usb_off)
        buttonsAre(R.string.settings_hidden_screen_open_settings, R.string.settings_hidden_screen_enable)
    }

    @Test fun `a phone that cannot do it is offered nothing`() {
        show(HiddenScreenState(HiddenScreenRights.UNSUPPORTED))
        buttonsAre()
    }

    @Test fun `a revocation has nothing to press`() {
        show(HiddenScreenState(HiddenScreenRights.ON, HiddenScreenActivity.Revoking))
        buttonsAre()
    }

    @Test fun `after a restart the missing rights are named, and can be called or taken back`() {
        show(HiddenScreenState(HiddenScreenRights.AWAY, outcome = HiddenScreenOutcome.NO_WIFI))
        said(R.string.settings_hidden_screen_away)
        said(R.string.settings_hidden_screen_no_wifi)
        buttonsAre(R.string.settings_hidden_screen_check, R.string.settings_hidden_screen_revoke)
        tap(R.string.settings_hidden_screen_revoke)
        assertEquals(listOf("revoke"), done)
    }

    @Test fun `an app in work is named, moved here and stopped`() {
        show(HiddenScreenState(HiddenScreenRights.ON, Working("com.android.settings", WorkStage.OPEN)))
        said(R.string.settings_hidden_screen_working, "com.android.settings")
        buttonsAre(R.string.settings_hidden_screen_show, R.string.settings_hidden_screen_stop)
        tap(R.string.settings_hidden_screen_show)
        tap(R.string.settings_hidden_screen_stop)
        assertEquals(listOf("show", "stop"), done)
    }
}
