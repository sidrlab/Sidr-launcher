package com.sidr.launcher.feature.settings

import android.app.Notification
import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HiddenScreenNoticeTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private fun str(id: Int) = context.getString(id)
    private fun notice(state: HiddenScreenState) = hiddenScreenNotice(context, state)
    private fun Notification.buttons() = actions.orEmpty().map { it.title.toString() }

    @Test fun `only the code is typed in, and only while it is awaited`() {
        val waiting = notice(HiddenScreenState(HiddenScreenRights.OFF, WaitingForCode))
        assertEquals(listOf(str(R.string.settings_hidden_screen_enter_code), str(R.string.settings_hidden_screen_stop)), waiting.buttons())
        assertEquals(listOf(1, 0), waiting.actions.map { it.remoteInputs.orEmpty().size })
        assertEquals(listOf(false, true), waiting.actions.map { it.actionIntent.isImmutable })
        val before = notice(HiddenScreenState(HiddenScreenRights.OFF, WaitingForCodeWindow))
        assertEquals(listOf(str(R.string.settings_hidden_screen_stop)), before.buttons())
    }

    @Test fun `an app that is open can be shown, every other step only stopped, and the end has nothing to press`() {
        val stages = WorkStage.entries.associateWith { notice(HiddenScreenState(HiddenScreenRights.ON, Working("app", it))).buttons() }
        val stop = str(R.string.settings_hidden_screen_stop)
        assertEquals(
            mapOf(
                WorkStage.STARTING to listOf(stop), WorkStage.WAITING_FOR_KEYBOARD to listOf(stop),
                WorkStage.OPEN to listOf(str(R.string.settings_hidden_screen_show), stop),
            ),
            stages,
        )
        assertNull(notice(HiddenScreenState(HiddenScreenRights.ON, outcome = HiddenScreenOutcome.TIME_IS_UP)).actions)
    }

    private suspend fun beginnings(vararg steps: HiddenScreenState) = steps.toList().asFlow().beginnings().toList().size
    private fun on(activity: HiddenScreenActivity?) = HiddenScreenState(HiddenScreenRights.OFF, activity)

    @Test fun `the service is started once for the whole pairing, a refused code included`() = runTest {
        val refusedOnce = arrayOf(
            on(null), on(WaitingForCodeWindow), on(WaitingForCode), on(Connecting),
            on(WaitingForCodeWindow), on(WaitingForCode), on(Connecting), on(null),
        )
        assertEquals(1, beginnings(*refusedOnce))
        assertEquals(2, beginnings(*refusedOnce, on(Working("app", WorkStage.STARTING)), on(Working("app", WorkStage.OPEN)), on(null)))
    }

    @Test fun `the quiet return of the rights and their revocation start no service`() = runTest {
        assertEquals(0, beginnings(on(null), on(Connecting), on(null), on(Revoking), on(null)))
    }
}
