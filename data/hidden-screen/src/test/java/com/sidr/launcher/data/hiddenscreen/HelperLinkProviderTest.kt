package com.sidr.launcher.data.hiddenscreen

import android.os.Binder
import android.os.Bundle
import com.sidr.launcher.data.hiddenscreen.helper.ShellContext
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowBinder

@RunWith(RobolectricTestRunner::class)
class HelperLinkProviderTest {
    private val provider = Robolectric.buildContentProvider(HelperLinkProvider::class.java).create().get()
    private fun meet(uid: Int, method: String = HelperLinkProvider.MEET): Bundle? {
        ShadowBinder.setCallingUid(uid)
        return provider.call(method, null, Bundle().apply { putBinder(HelperLinkProvider.HELPER, Binder()) })
    }

    /** The provider is exported, so any app on the phone can knock. */
    @Test fun `only the adb shell can bring a helper`() {
        for (uid in listOf(0, 1000, 10_200)) assertNull(meet(uid))
        assertNull(meet(ShellContext.UID, "other"))
        assertNull(HelperLink.helper.value)
        assertNotNull(meet(ShellContext.UID)?.getBinder(HelperLinkProvider.SIDR))
        assertNotNull(HelperLink.helper.value)
    }
}
