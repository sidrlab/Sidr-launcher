package com.sidr.launcher.work

import androidx.work.ListenableWorker.Result
import org.junit.Assert.assertEquals
import org.junit.Test

class HiddenScreenRightsWorkerTest {
    @Test fun `the rights are called back three times at most`() {
        assertEquals(Result.success(), HiddenScreenRightsWorker.afterAttempt(restored = true, attempt = 0))
        assertEquals(
            listOf(Result.retry(), Result.retry(), Result.failure()),
            (0..2).map { HiddenScreenRightsWorker.afterAttempt(restored = false, attempt = it) },
        )
    }
}
