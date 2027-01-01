package com.sidr.launcher.work

import android.content.Context
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sidr.launcher.domain.hiddenscreen.HiddenScreen
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenRights
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/** Brings the rights for the hidden screen back after the phone restarted, as soon as there is Wi-Fi. */
@HiltWorker
class HiddenScreenRightsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val hidden: HiddenScreen,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = afterAttempt(hidden.restore(), runAttemptCount)

    companion object {
        private const val UNIQUE_NAME = "sidr_hidden_screen_rights"

        /** A helper that outlived Sidr's process comes by itself within a second or two. */
        private const val MEET_MS = 3_000L
        private const val ATTEMPTS = 3

        /**
         * Once for a process, not at every loss of the rights: a phone that keeps refusing would have its debugging
         * switched on and off for ever.
         */
        suspend fun enqueueIfAway(context: Context, hidden: HiddenScreen) {
            delay(MEET_MS)
            if (hidden.state.first { it.rights != null }.rights != HiddenScreenRights.AWAY) return
            val wifi = NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build()
            val request = OneTimeWorkRequestBuilder<HiddenScreenRightsWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkRequest(wifi, NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.KEEP, request)
        }

        /** [attempt] is counted from zero. */
        internal fun afterAttempt(restored: Boolean, attempt: Int): Result = when {
            restored -> Result.success()
            attempt + 1 < ATTEMPTS -> Result.retry()
            else -> Result.failure()
        }
    }
}
