package com.sidr.launcher.data.repository.intent

import com.sidr.launcher.core.testing.FakeActionExecutor
import com.sidr.launcher.core.testing.FakeInstalledAppsRepository
import com.sidr.launcher.domain.intent.DefaultIntentConfidencePolicy
import com.sidr.launcher.domain.intent.ExecutableAction
import com.sidr.launcher.domain.intent.HandleUserCommandUseCase
import com.sidr.launcher.domain.intent.IntentActionResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AddressCaseSeamTest {
    private val executor = FakeActionExecutor()
    private val handle = HandleUserCommandUseCase(
        matcher = RuleBasedIntentMatcher(),
        resolver = IntentActionResolver(FakeInstalledAppsRepository()),
        executor = executor,
        confidencePolicy = DefaultIntentConfidencePolicy(),
        recordingScope = CoroutineScope(SupervisorJob()),
    )

    @Test fun `an opened address keeps its path as typed`() = runTest {
        listOf(
            "example.com/Docs/ReadMe" to "https://example.com/Docs/ReadMe",
            "открой https://Example.com/Docs/ReadMe" to "https://example.com/Docs/ReadMe",
            "HTTP://example.com/A" to "http://example.com/A",
            "example.com/Docs/ReadMe aç" to "https://example.com/Docs/ReadMe",
            "example.com/a/B/" to "https://example.com/a/B/",
            "GitHub.com" to "https://github.com",
            "github.com/JetBrains/kotlin/blob/master/ReadMe.md" to "https://github.com/JetBrains/kotlin/blob/master/ReadMe.md",
            "https://web.archive.org/web/2020/https://example.com/Page" to "https://web.archive.org/web/2020/https://example.com/Page",
        ).forEach { (typed, opened) ->
            executor.reset()
            handle.handle(typed)
            assertEquals(typed, listOf(ExecutableAction.OpenUrlAction(opened)), executor.executedActions.toList())
        }
    }
}
