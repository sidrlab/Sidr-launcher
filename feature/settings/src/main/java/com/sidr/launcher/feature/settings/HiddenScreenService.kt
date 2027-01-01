package com.sidr.launcher.feature.settings

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.RemoteInput
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.sidr.launcher.domain.hiddenscreen.HiddenScreen
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenOutcome
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Keeps what goes on with the hidden screen in sight, and stoppable, whatever app the person is in. */
@AndroidEntryPoint
class HiddenScreenService : Service() {
    @Inject lateinit var hidden: HiddenScreen

    private val scope = MainScope()
    private var watch: Job? = null

    override fun onCreate() {
        super.onCreate()
        val name = ContextCompat.getContextForLanguage(this).getString(R.string.settings_hidden_screen_title)
        notices.createNotificationChannel(NotificationChannel(CHANNEL, name, NotificationManager.IMPORTANCE_HIGH))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // The system wants it at every start; a notification shown anew also frees the field a wrong code was typed in.
        val type = ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        ServiceCompat.startForeground(this, NOTICE, hiddenScreenNotice(this, hidden.state.value), type)
        when (intent?.action) {
            CODE -> {
                val typed = RemoteInput.getResultsFromIntent(intent)?.getCharSequence(CODE)?.toString().orEmpty()
                hidden.submitCode(typed.filter { it in '0'..'9' })
            }
            SHOW -> hidden.show()
            STOP -> hidden.stop()
        }
        watch?.cancel()
        watch = scope.launch { hidden.state.collect { tell(it, startId) } }
        return START_NOT_STICKY
    }

    private fun tell(state: HiddenScreenState, startId: Int) {
        val goesOn = state.activity != null && state.activity != HiddenScreenActivity.Revoking
        // What the person has just done themselves needs no telling.
        val told = state.outcome != null && state.outcome != HiddenScreenOutcome.STOPPED && state.outcome != HiddenScreenOutcome.SHOWN
        if (goesOn || told) notices.notify(NOTICE, hiddenScreenNotice(this, state))
        if (!goesOn) {
            ServiceCompat.stopForeground(this, if (told) ServiceCompat.STOP_FOREGROUND_DETACH else ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private val notices: NotificationManager get() = getSystemService(NotificationManager::class.java)

    companion object {
        internal const val CHANNEL = "hidden_screen"
        internal const val CODE = "code"
        internal const val SHOW = "show"
        internal const val STOP = "stop"
        private const val NOTICE = 1

        /** For as long as the process lives: every beginning gets its notification, and what cannot have one is stopped. */
        suspend fun follow(context: Context, hidden: HiddenScreen) = hidden.state.beginnings().collect {
            try {
                ContextCompat.startForegroundService(context, Intent(context, HiddenScreenService::class.java))
            } catch (_: IllegalStateException) {
                // Android does not let an app that nobody looks at begin such a service.
                hidden.stop()
            }
        }
    }
}

/**
 * `true` once for everything that the person began. [HiddenScreenActivity.Connecting] does not count by itself: it is a step
 * of the pairing, but also the quiet return of the rights. A refused code is no new beginning either: Sidr is not in front
 * then, and Android would refuse the service.
 */
internal fun Flow<HiddenScreenState>.beginnings(): Flow<Boolean> = runningFold(false) { going, state ->
    when (state.activity) {
        null, HiddenScreenActivity.Revoking -> false
        HiddenScreenActivity.Connecting -> going
        else -> true
    }
}.distinctUntilChanged().filter { it }
