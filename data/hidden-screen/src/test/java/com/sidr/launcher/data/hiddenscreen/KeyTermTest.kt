package com.sidr.launcher.data.hiddenscreen

import android.provider.Settings
import com.sidr.launcher.core.testing.FakeSecureSecretStore
import com.sidr.launcher.data.hiddenscreen.KeyTerm.Companion.NO_TERM
import com.sidr.launcher.data.hiddenscreen.KeyTerm.Companion.TERM
import com.sidr.launcher.domain.result.OperationError
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class KeyTermTest {
    private val settings = RuntimeEnvironment.getApplication().contentResolver
    private val secrets = FakeSecureSecretStore()
    private val term = KeyTerm(settings, secrets)
    private var phone: String?
        get() = Settings.Global.getString(settings, TERM)
        set(value) { Settings.Global.putString(settings, TERM, value) }

    /** The helper is started again after every restart, so the term is lifted many times and given back once. */
    @Test fun `the person's own term comes back, set or never set`() = runTest {
        for (theirs in listOf("604800000", null)) {
            phone = theirs
            term.lift(); term.lift()
            assertEquals(NO_TERM, phone)
            term.giveBack()
            assertEquals(theirs, phone)
        }
    }

    @Test fun `a term the person had switched off themselves stays off`() = runTest {
        phone = NO_TERM
        term.lift(); term.giveBack()
        assertEquals(NO_TERM, phone)
    }

    @Test fun `a term that could not be saved is not lifted`() = runTest {
        phone = "604800000"
        secrets.errorToReturn = OperationError.UnknownError("full")
        term.lift()
        assertEquals("604800000", phone)
    }

    @Test fun `a term the person set after Sidr is not overwritten`() = runTest {
        phone = "604800000"
        term.lift()
        phone = "86400000"
        term.giveBack()
        assertEquals("86400000", phone)
    }
}
