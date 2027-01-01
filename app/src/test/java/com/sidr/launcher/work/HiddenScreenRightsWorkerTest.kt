package com.sidr.launcher.work

import androidx.work.ListenableWorker.Result
import org.junit.Assert.assertEquals
import org.junit.Test

class HiddenScreenRightsWorkerTest {
    @Test fun `the rights are called back six times at most`() {
        assertEquals(Result.success(), HiddenScreenRightsWorker.afterAttempt(restored = true, attempt = 0))
        assertEquals(
            List(5) { Result.retry() } + Result.failure(),
            (0..5).map { HiddenScreenRightsWorker.afterAttempt(restored = false, attempt = it) },
        )
    }
}
