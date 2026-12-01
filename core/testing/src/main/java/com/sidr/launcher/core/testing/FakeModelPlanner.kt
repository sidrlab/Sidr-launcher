package com.sidr.launcher.core.testing

import com.sidr.launcher.domain.ai.bridge.ModelPlanner
import com.sidr.launcher.domain.ai.bridge.ModelPlanning

/**
 * In-memory [ModelPlanner]. Returns [answer] (default `Declined` — the router
 * answers it «понял команду, но Sidr так пока не умеет» (`CommandMessage.UnderstoodNoAction`), not FastPath's outcome,
 * unless FastPath yielded or step 2b handed a target over, which the device then answers) and records what it was
 * asked. The property names are the ones every "the model was (not) asked" assertion reads.
 */
class FakeModelPlanner(var answer: ModelPlanning = ModelPlanning.Declined) : ModelPlanner {

    var planCallCount: Int = 0
        private set

    /** The last command the model was asked about; `null` until [plan] is called. */
    var lastCommand: String? = null
        private set

    override suspend fun plan(command: String): ModelPlanning {
        planCallCount++
        lastCommand = command
        return answer
    }
}
