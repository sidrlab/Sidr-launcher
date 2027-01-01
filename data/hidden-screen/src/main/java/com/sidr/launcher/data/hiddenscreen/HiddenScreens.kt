package com.sidr.launcher.data.hiddenscreen

import android.content.Context
import com.sidr.launcher.domain.hiddenscreen.HiddenScreen
import com.sidr.launcher.domain.security.SecureSecretStore
import kotlinx.coroutines.CoroutineScope

/** [secrets] keeps the key to the phone's `adb`; [scope] outlives every screen of Sidr. */
fun hiddenScreen(context: Context, secrets: SecureSecretStore, scope: CoroutineScope): HiddenScreen =
    AdbHiddenScreen(scope, PhoneDoor(context, secrets), HelperLink.helper)
