package com.sidr.launcher.feature.settings

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.sidr.launcher.domain.hiddenscreen.HiddenScreen
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity.Working
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenRights
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenState
import com.sidr.launcher.domain.hiddenscreen.WorkStage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HiddenScreenServiceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var stops = 0
    private val hidden = object : HiddenScreen {
        override val state = MutableStateFlow(HiddenScreenState(HiddenScreenRights.ON))
        override fun enable() = Unit
        override fun submitCode(code: String) = Unit
        override fun check() = Unit
        override fun show() = Unit
        override fun stop() { stops++ }
        override suspend fun restore() = true
        override fun revoke() = Unit
    }

    private fun TestScope.workBegins(context: Context) {
        backgroundScope.launch { HiddenScreenService.follow(context, hidden) }
        runCurrent()
        assertNull("nothing goes on yet", shadowOf(app).nextStartedService)
        hidden.state.value = HiddenScreenState(HiddenScreenRights.ON, Working("app", WorkStage.STARTING))
        runCurrent()
    }

    @Test fun `work that begins gets its notification`() = runTest {
        workBegins(app)
        assertEquals(ComponentName(app, HiddenScreenService::class.java), shadowOf(app).nextStartedService?.component)
        assertEquals(0, stops)
    }

    @Test fun `work that cannot have a notification is stopped`() = runTest {
        workBegins(object : ContextWrapper(app) {
            override fun startForegroundService(service: Intent): ComponentName = throw IllegalStateException("not from the background")
        })
        assertEquals(1, stops)
    }
}
