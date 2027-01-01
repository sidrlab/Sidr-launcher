package com.sidr.launcher.data.hiddenscreen

import com.sidr.launcher.data.hiddenscreen.AdbDoor.Entry
import com.sidr.launcher.data.hiddenscreen.AdbHiddenScreen.Companion.LEAVE_MS
import com.sidr.launcher.data.hiddenscreen.AdbHiddenScreen.Companion.SETTINGS
import com.sidr.launcher.data.hiddenscreen.AdbHiddenScreen.Companion.STAY_MS
import com.sidr.launcher.data.hiddenscreen.helper.HelperAnswer
import com.sidr.launcher.data.hiddenscreen.helper.HelperCommand
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity.Working
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenOutcome
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenRights
import com.sidr.launcher.domain.hiddenscreen.WorkStage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdbHiddenScreenTest {
    private val helper = MutableStateFlow<Helper?>(null)
    private val asked = mutableListOf<HelperCommand>()
    private var opening = { HelperAnswer.DONE }
    private var showing = HelperAnswer.DONE

    private val living = Helper { command, _ ->
        asked += command
        if (command == HelperCommand.REVOKE) {
            door.permission = false
            helper.value = null
        }
        when (command) {
            HelperCommand.OPEN -> opening()
            HelperCommand.SHOW -> showing
            else -> HelperAnswer.DONE
        }
    }

    private inner class FakeDoor : AdbDoor {
        override var supported = true
        override var debuggingOn = false
        var permission = false
        var wifi = true
        var key = false
        var windowPort: Int? = 1
        var goodCode = "123456"
        var ports = ArrayDeque<Int?>()
        var entry = Entry.STARTED
        var refusals = 0
        var networkAllowed = true
        var switches = mutableListOf<Boolean>()

        override fun maySwitch() = permission
        override fun turnDebugging(on: Boolean): Boolean {
            if (permission) { debuggingOn = on && networkAllowed; switches += on }
            return permission
        }
        override fun onWifi() = wifi
        override var usbDebuggingOn = true
        override suspend fun hasKey() = key
        var termGivenBack = false
        var whileForgetting: suspend () -> Unit = {}
        override suspend fun forgetKey() { whileForgetting(); key = false; termGivenBack = permission }
        override suspend fun pairingPort() = windowPort
        var afterPairing: suspend () -> Unit = {}
        override suspend fun pair(port: Int, code: String) = (code == goodCode).also { key = it; afterPairing() }
        override suspend fun entryPort(): Int? = if (!debuggingOn) null else if (ports.isEmpty()) 2 else ports.removeFirst()
        override suspend fun startHelper(port: Int): Entry {
            if (refusals-- > 0) return Entry.KEY_REFUSED
            if (entry == Entry.STARTED) { permission = true; helper.value = living }
            return entry
        }
    }

    private val door: FakeDoor = FakeDoor()
    private fun TestScope.screen() = AdbHiddenScreen(backgroundScope, door, helper).also { runCurrent() }

    /** Given before, and the phone has restarted since. */
    private fun restarted() { door.key = true; door.permission = true }
    private fun enabled() { restarted(); helper.value = living }

    @Test fun `a refused code is asked for again, the right one gives the rights, and debugging is off afterwards`() = runTest {
        door.debuggingOn = true
        val screen = screen()
        assertEquals(HiddenScreenRights.OFF, screen.state.value.rights)
        screen.enable(); runCurrent()
        assertEquals(HiddenScreenActivity.WaitingForCode, screen.state.value.activity)
        screen.submitCode("12345"); screen.submitCode("12345x"); runCurrent()
        assertNull("not six digits: nobody is asked", screen.state.value.outcome)
        screen.submitCode("000000"); runCurrent()
        assertEquals(HiddenScreenOutcome.CODE_REFUSED, screen.state.value.outcome)
        assertEquals(HiddenScreenActivity.WaitingForCode, screen.state.value.activity)
        screen.submitCode("123456"); runCurrent()
        assertEquals(HiddenScreenOutcome.ENABLED, screen.state.value.outcome)
        assertEquals(HiddenScreenRights.ON, screen.state.value.rights)
        assertNull(screen.state.value.activity)
        assertFalse(door.debuggingOn)
    }

    @Test fun `stopped just after the phone took the key, nothing is left behind`() = runTest {
        door.afterPairing = { awaitCancellation() }
        val screen = screen()
        screen.enable(); runCurrent()
        screen.submitCode("123456"); runCurrent()
        screen.stop(); runCurrent()
        assertEquals(HiddenScreenOutcome.STOPPED, screen.state.value.outcome)
        assertEquals(HiddenScreenRights.OFF, screen.state.value.rights)
        assertFalse(door.key)
    }

    @Test fun `a code that was accepted without an entry after it gives nothing`() = runTest {
        door.debuggingOn = true; door.entry = Entry.FAILED
        val screen = screen()
        screen.enable(); runCurrent()
        screen.submitCode("123456"); advanceTimeBy(5_000)
        assertEquals(HiddenScreenOutcome.NOT_CONNECTED, screen.state.value.outcome)
        assertEquals(HiddenScreenRights.OFF, screen.state.value.rights)
        assertFalse(door.key)
    }

    @Test fun `without Wi-Fi or without the window with the code nothing is given`() = runTest {
        door.wifi = false
        val screen = screen()
        screen.enable(); runCurrent()
        assertEquals(HiddenScreenOutcome.NO_WIFI, screen.state.value.outcome)
        door.wifi = true; door.windowPort = null
        screen.enable(); runCurrent()
        assertEquals(HiddenScreenOutcome.CODE_WINDOW_NOT_SEEN, screen.state.value.outcome)
        assertEquals(HiddenScreenRights.OFF, screen.state.value.rights)
    }

    /** Turning wireless debugging off would end the helper together with the phone's `adb`. */
    @Test fun `without debugging over USB nothing begins`() = runTest {
        door.usbDebuggingOn = false
        val screen = screen()
        screen.enable(); runCurrent()
        assertEquals(HiddenScreenOutcome.USB_DEBUGGING_OFF, screen.state.value.outcome)
        restarted()
        screen.restore()
        assertEquals(HiddenScreenOutcome.USB_DEBUGGING_OFF, screen.state.value.outcome)
        assertEquals(emptyList<Boolean>(), door.switches)
    }

    @Test fun `a phone that keeps the permission back gives no rights`() = runTest {
        door.debuggingOn = true; door.entry = Entry.NO_PERMISSION
        val screen = screen()
        screen.enable(); runCurrent()
        screen.submitCode("123456"); runCurrent()
        assertEquals(HiddenScreenOutcome.PERMISSION_REFUSED, screen.state.value.outcome)
        assertEquals(HiddenScreenRights.OFF, screen.state.value.rights)
    }

    @Test fun `rights that were never given are not called back`() = runTest {
        door.permission = true
        assertTrue(screen().restore())
        assertEquals(emptyList<Boolean>(), door.switches)
    }

    @Test fun `a second request is not heard while the first goes on`() = runTest {
        enabled()
        val screen = screen()
        screen.check(); advanceTimeBy(LEAVE_MS + 1)
        screen.check(); screen.enable(); runCurrent()
        assertEquals(Working(SETTINGS, WorkStage.OPEN), screen.state.value.activity)
        assertEquals(listOf(HelperCommand.OPEN), asked)
    }

    @Test fun `a code and a «show» that came too early are not used later`() = runTest {
        val screen = screen()
        screen.submitCode("123456")
        screen.enable(); runCurrent()
        assertEquals(HiddenScreenActivity.WaitingForCode, screen.state.value.activity)
        screen.stop(); runCurrent()
        enabled(); runCurrent()
        screen.check(); runCurrent(); screen.show(); advanceTimeBy(LEAVE_MS + 1)
        assertEquals(Working(SETTINGS, WorkStage.OPEN), screen.state.value.activity)
    }

    @Test fun `after a restart the helper comes back over Wi-Fi, by itself`() = runTest {
        restarted(); door.wifi = false
        val screen = screen()
        assertEquals(HiddenScreenRights.AWAY, screen.state.value.rights)
        assertFalse("no Wi-Fi: worth another try", screen.restore())
        assertEquals(HiddenScreenOutcome.NO_WIFI, screen.state.value.outcome)
        door.wifi = true
        assertTrue(screen.restore())
        assertEquals(HiddenScreenRights.ON, screen.state.value.rights)
        assertEquals(listOf(true, false), door.switches)
    }

    @Test fun `an entry that is not announced is called up once more`() = runTest {
        restarted(); door.ports.addAll(listOf(null, 2))
        val screen = screen()
        assertTrue(screen.restore())
        assertEquals(listOf(true, false, true, false), door.switches)
        assertEquals(HiddenScreenRights.ON, screen.state.value.rights)
    }

    @Test fun `a network the person has not allowed is asked about only once`() = runTest {
        restarted(); door.networkAllowed = false
        val screen = screen()
        assertTrue("another try would ask the person again", screen.restore())
        assertEquals(HiddenScreenOutcome.NETWORK_NOT_ALLOWED, screen.state.value.outcome)
        assertEquals(1, door.switches.count { it })
        // «Allow», tapped after Sidr has gone: the phone itself turns debugging on.
        door.networkAllowed = true; door.debuggingOn = true
        screen.check(); advanceTimeBy(5_000)
        assertEquals(HiddenScreenRights.ON, screen.state.value.rights)
        assertFalse(door.debuggingOn)
    }

    @Test fun `the phone's question about the network is waited for`() = runTest {
        restarted(); door.networkAllowed = false
        val screen = screen()
        backgroundScope.launch { delay(10_000); door.networkAllowed = true; door.debuggingOn = true }
        assertTrue(screen.restore())
        assertEquals(HiddenScreenRights.ON, screen.state.value.rights)
        assertFalse(door.debuggingOn)
    }

    @Test fun `a key the phone has forgotten is dropped, and the permission that stays is named`() = runTest {
        restarted(); door.entry = Entry.KEY_REFUSED
        val screen = screen()
        screen.restore()
        assertEquals(HiddenScreenOutcome.KEY_FORGOTTEN, screen.state.value.outcome)
        assertEquals(HiddenScreenRights.PERMISSION_LEFT, screen.state.value.rights)
        assertFalse(door.debuggingOn)
    }

    /** The phone answers «paired» before it has written the key down. */
    @Test fun `one refusal just after the code does not cost the key`() = runTest {
        door.debuggingOn = true; door.refusals = 1
        val screen = screen()
        screen.enable(); runCurrent()
        screen.submitCode("123456"); advanceTimeBy(5_000)
        assertEquals(HiddenScreenOutcome.ENABLED, screen.state.value.outcome)
        assertTrue(door.key)
    }

    @Test fun `the check waits while the person is typing, then opens, and is moved to them`() = runTest {
        enabled(); opening = { HelperAnswer.KEYBOARD_OPEN }
        val screen = screen()
        screen.check(); runCurrent()
        assertEquals(emptyList<HelperCommand>(), asked)
        advanceTimeBy(LEAVE_MS + 2_000)
        assertEquals(Working(SETTINGS, WorkStage.WAITING_FOR_KEYBOARD), screen.state.value.activity)
        opening = { HelperAnswer.DONE }
        advanceTimeBy(1_000)
        assertEquals(Working(SETTINGS, WorkStage.OPEN), screen.state.value.activity)
        screen.show(); runCurrent()
        assertEquals(HiddenScreenOutcome.SHOWN, screen.state.value.outcome)
        assertEquals(HelperCommand.SHOW, asked.dropLast(1).last())
    }

    @Test fun `stopping closes the hidden screen, and so does its minute`() = runTest {
        enabled()
        val screen = screen()
        screen.check(); advanceTimeBy(LEAVE_MS + 1)
        screen.stop(); runCurrent()
        assertEquals(HiddenScreenOutcome.STOPPED, screen.state.value.outcome)
        assertEquals(listOf(HelperCommand.OPEN, HelperCommand.CLOSE), asked)
        screen.check(); advanceTimeBy(LEAVE_MS + STAY_MS + 1)
        assertEquals(HiddenScreenOutcome.TIME_IS_UP, screen.state.value.outcome)
        assertEquals(HelperCommand.CLOSE, asked.last())
    }

    @Test fun `stopped before its first line, the work does not stand for ever`() = runTest {
        enabled()
        val screen = screen()
        screen.check(); screen.stop(); runCurrent()
        assertNull(screen.state.value.activity)
        screen.check()
        assertEquals(Working(SETTINGS, WorkStage.STARTING), screen.state.value.activity)
    }

    @Test fun `an app that did not open and a helper that went away are told apart`() = runTest {
        enabled(); opening = { HelperAnswer.NOT_OPENED }
        val screen = screen()
        screen.check(); advanceTimeBy(LEAVE_MS + 1)
        assertEquals(HiddenScreenOutcome.DID_NOT_OPEN, screen.state.value.outcome)
        opening = { HelperAnswer.DONE }
        screen.check(); advanceTimeBy(LEAVE_MS + 1)
        helper.value = null; runCurrent()
        assertEquals(HiddenScreenOutcome.HELPER_GONE, screen.state.value.outcome)
    }

    @Test fun `an app that could not be moved to the person is not called unopened`() = runTest {
        enabled(); showing = HelperAnswer.NOT_OPENED
        val screen = screen()
        screen.check(); advanceTimeBy(LEAVE_MS + 1)
        screen.show(); runCurrent()
        assertEquals(HiddenScreenOutcome.NOT_SHOWN, screen.state.value.outcome)
    }

    @Test fun `revoking in the middle of the work takes back everything`() = runTest {
        enabled(); door.debuggingOn = true
        val screen = screen()
        screen.check(); advanceTimeBy(LEAVE_MS + 1)
        screen.revoke(); advanceUntilIdle(); runCurrent()
        assertEquals(listOf(HelperCommand.OPEN, HelperCommand.CLOSE, HelperCommand.REVOKE), asked)
        assertEquals(HiddenScreenOutcome.REVOKED, screen.state.value.outcome)
        assertEquals(HiddenScreenRights.OFF, screen.state.value.rights)
        assertFalse(door.debuggingOn || door.key || door.permission)
        assertTrue("the phone's term for keys needs the permission, so it goes back first", door.termGivenBack)
    }

    @Test fun `after a restart the helper is called back to give up the permission too`() = runTest {
        restarted()
        val screen = screen()
        screen.revoke(); advanceTimeBy(10_000)
        assertEquals(HiddenScreenOutcome.REVOKED, screen.state.value.outcome)
        assertFalse(door.debuggingOn || door.key || door.permission)
    }

    @Test fun `a revocation is not stopped halfway`() = runTest {
        enabled(); door.whileForgetting = { delay(1_000) }
        val screen = screen()
        screen.revoke(); runCurrent()
        assertEquals(HiddenScreenActivity.Revoking, screen.state.value.activity)
        screen.stop(); advanceTimeBy(2_000)
        assertEquals(HiddenScreenOutcome.REVOKED, screen.state.value.outcome)
        assertFalse(door.key || door.permission)
    }

    @Test fun `without a helper and Wi-Fi the key goes and the permission that stays is named`() = runTest {
        restarted(); door.wifi = false
        val screen = screen()
        screen.revoke(); runCurrent(); advanceTimeBy(10_000)
        assertNull(screen.state.value.outcome)
        assertEquals(HiddenScreenRights.PERMISSION_LEFT, screen.state.value.rights)
        assertFalse(door.key)
    }

    @Test fun `a phone older than Android 11 is said`() = runTest {
        door.supported = false
        assertEquals(HiddenScreenRights.UNSUPPORTED, screen().state.value.rights)
    }
}
