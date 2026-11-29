package com.sidr.launcher.domain.agent

import com.sidr.launcher.domain.result.OperationResult
import com.sidr.launcher.domain.tool.InvocationCheck
import com.sidr.launcher.domain.tool.InvocationValidator
import com.sidr.launcher.domain.tool.ToolRegistry
import com.sidr.launcher.domain.trace.ExecutionTrace
import com.sidr.launcher.domain.trace.TraceEvent

/**
 * Goal -> plan -> a persisted `Running` session. `NoPlan` returns `null` and writes nothing; so does
 * `Unresolved` — a target the user must pick is not a plan, and step 2b reads it through
 * [planning], never through [start].
 *
 * **The plan is validated here too, not only before every step.** The shape check runs at plan time
 * **and** again before every step; without the first, whatever a `Planner` returned would be persisted
 * unread. For `TemplatePlanner` that costs nothing — it cannot emit an invalid plan — and the
 * model's plans arrive here too, through `startPlanned` from the interpretation card — validated against
 * the whole federation, the engine's second line behind the bridge's validator. The difference is
 * between an unrunnable plan that was never written and one that is on disk, on screen, and carrying
 * the raw command text until its first step fails.
 *
 * A rejected plan is returned as `Success(null)`: the same answer as `NoPlan`, which the caller
 * already handles by keeping the FastPath outcome untouched. Failing *open to the previous behaviour*
 * is the honest move — the user asked for something the deterministic layer had already answered.
 */
class StartAgentSessionUseCase(
    private val planner: Planner,
    private val store: AgentSessionStore,
    private val ids: AgentSessionIdFactory,
    private val registry: ToolRegistry,
) {
    /** Plans [goal] and persists a `Running` session; `Success(null)` when there is nothing to run. */
    suspend fun start(goal: AgentGoal): OperationResult<AgentSessionId?> {
        val plan = plan(goal) ?: return OperationResult.Success(null)
        return when (val started = startPlanned(goal, plan)) {
            is OperationResult.Failure -> started
            is OperationResult.Success -> OperationResult.Success(started.value?.id)
        }
    }

    /**
     * The first attempt's answer for [goal], persisting nothing (B-6) — what
     * `RouteCommandUseCase` step 2b reads, because it must tell the three answers apart: [PlanningResult.Planned]
     * only when the plan is runnable against the registry NOW (an unrunnable one is [PlanningResult.NoPlan],
     * the fail-open [start] gives it); [PlanningResult.Unresolved] passed through untouched —
     * the target is the user's to pick, and nothing is validated or written before the pick. The request
     * carries no prior observations: a first attempt has observed nothing (fork F2-3.1).
     */
    suspend fun planning(goal: AgentGoal): PlanningResult =
        // Exhaustive with no `else`: a fourth variant must decide here what it means
        // before a session exists, and the compiler is what makes its author decide.
        when (val planned = planner.plan(PlanningRequest(goal), registry)) {
            is PlanningResult.Planned -> if (isRunnable(planned.plan)) planned else PlanningResult.NoPlan
            is PlanningResult.Unresolved -> planned
            PlanningResult.NoPlan -> PlanningResult.NoPlan
        }

    /**
     * [planning]'s plan, for a caller that has no user to ask — [start] (step 2's plan). A target the
     * user must pick is not a plan here: [PlanningResult.Unresolved] is `null`, never a guess.
     * `ResumeAgentSessionUseCase` does NOT read this: it reads [planning], so
     * that a resumed 2b pick goes back to the route instead of ending `Failed` as a "no plan" would.
     */
    suspend fun plan(goal: AgentGoal): ExecutionPlan? =
        // Exhaustive with no `else`, the second half of this file's address.
        when (val planned = planning(goal)) {
            is PlanningResult.Planned -> planned.plan
            is PlanningResult.Unresolved -> null
            PlanningResult.NoPlan -> null
        }

    /**
     * Persists a `Running` session for [plan] and returns it — a plan the caller built itself (an
     * undo) or took from [plan]. `Success(null)` when [plan] is not runnable: validated
     * here too, so no caller can persist an unchecked plan.
     *
     * **Saving REPLACES whatever session the store held** — the store keeps one session at rest (Room:
     * `replaceSession` deletes every other id; JVM: one file). That is what lets a fresh plan supersede
     * a stale one atomically on resume.
     */
    suspend fun startPlanned(goal: AgentGoal, plan: ExecutionPlan): OperationResult<AgentSession?> {
        if (!isRunnable(plan)) return OperationResult.Success(null)
        val session = AgentSession(
            id = ids.newId(),
            goal = goal,
            plan = plan,
            cursor = 0,
            state = ExecutionState.Running,
            observations = emptyMap(),
            consents = emptyMap(),
            trace = ExecutionTrace(listOf(TraceEvent.PlanCreated(plan.steps.size))),
        )
        return when (val saved = store.save(session)) {
            is OperationResult.Failure -> saved
            is OperationResult.Success -> OperationResult.Success(session)
        }
    }

    /**
     * Every step's shape checks out against the current registry, and there is at least one step.
     *
     * The emptiness check is the engine's, not the type's: `ExecutionPlan(emptyList())` stays
     * constructible because ADR 4/4 makes a 0-step plan a real shape — "a 0-step plan *is* a
     * spoken reply". The engine has no surface for that reply, and a 0-step session would run to `Completed`
     * having done and traced nothing, reporting success for a goal nothing acted on. Whoever builds
     * the spoken-reply surface removes this line and puts the reply behind it.
     */
    private fun isRunnable(plan: ExecutionPlan): Boolean {
        if (plan.steps.isEmpty()) return false
        return plan.steps.all { step ->
            val preceding = plan.steps.filter { it.index < step.index }.map { it.invocation.id }
            InvocationValidator.validate(step.invocation, preceding, registry) is InvocationCheck.Valid
        }
    }
}
