package com.sidr.launcher.domain.agent

import com.sidr.launcher.domain.tool.ArgSource
import com.sidr.launcher.domain.tool.ObservedFact
import com.sidr.launcher.domain.tool.ToolIds
import com.sidr.launcher.domain.tool.ToolInvocation
import com.sidr.launcher.domain.tool.ToolRegistry

/**
 * A deterministic planner — the seed of the learned-plan cache, not a stand-in for the model.
 *
 * It replays one already-understood goal shape offline and for free, which is what makes the agent
 * work in local-only mode without anything leaving the device. The model planner is a separate
 * port.
 *
 * **It never names a destination.** Risk, schema and identity all come from the registry, so when
 * F-Droid, a vendor site or Galaxy Store is registered, choosing among them is a planner concern and
 * the engine below is untouched.
 *
 * Step 0 re-attempts the launch that FastPath already tried. That is deliberate: the plan must be
 * self-contained across a process restart — it cannot depend on an observation that lives outside the
 * session.
 *
 * **What that re-attempt buys, and what it does not.** If the process died *before*
 * step 0 recorded its observation — `cursor == 0`, or the mid-step shape where `ToolInvoked` carries
 * no `ToolObserved` — the resumed session runs step 0 again, so an app installed in the meantime is
 * launched and step 1 skips on its precondition. It is **not** the
 * path a user takes: [AgentSession.resumed] continues from the persisted cursor, so a session that
 * already observed `APP_NOT_INSTALLED` keeps that observation and opens the store even if the app was
 * installed while the plan sat paused. Re-checking a precondition against a world that moved on is a
 * staleness concern, distinct from the wall-clock budget ([RuntimeBudget.maxStepWallClockMs] bounds
 * how long **one call** may take, not how old a **fact** may be), and belongs to
 * the resume path rather than to a half-patch here. Layer 1 of the two
 * staleness layers on [AgentSession.resumed] — read that KDoc for the full account and Layer 2.
 *
 * **Step 1 binds rather than repeats.** Writing the same literal into both steps would let the two
 * silently disagree about what was being searched for — nothing would tie the copies together. Step 1
 * searches for exactly what
 * step 0 failed to find, because it is the same value and not a second copy of it. The key is a plain
 * string on purpose: `InvocationValidator.validate` rejects it as `UNDECLARED_OUTPUT` the moment
 * `launch_app` stops declaring it, so drift fails closed at plan time instead of at run time.
 */
class TemplatePlanner : Planner {

    override suspend fun plan(request: PlanningRequest, registry: ToolRegistry): PlanningResult =
        when (val shape = request.goal.shape) {
            is GoalShape.AppNotInstalled -> planMissingApp(shape, registry)
            // THIS planner does not plan free-text goals — reading raw text is not its job.
            // Answering `NoPlan` here is the honest "I recognise nothing", not a stub. It is not
            // the whole Android answer: the app binds
            // `CompositePlanner(TemplatePlanner, ToolMatchPlanner)`, so a `Free` goal falls through
            // this arm to the tool matcher.
            is GoalShape.Free -> PlanningResult.NoPlan
        }

    private companion object {
        /** The output `launch_app` declares and step 1 binds to. */
        const val RESOLVED_QUERY = "resolved_query"
    }

    private fun planMissingApp(shape: GoalShape.AppNotInstalled, registry: ToolRegistry): PlanningResult {
        val query = shape.query.trim()
        if (query.isEmpty()) return PlanningResult.NoPlan

        val launch = registry.find(ToolIds.LAUNCH_APP) ?: return PlanningResult.NoPlan
        val store = registry.find(ToolIds.PLAY_STORE_SEARCH) ?: return PlanningResult.NoPlan

        return PlanningResult.Planned(
            ExecutionPlan(
                listOf(
                    PlanStep(
                        index = 0,
                        invocation = ToolInvocation(launch.id, mapOf("query" to ArgSource.Literal(query))),
                        risk = launch.risk,
                        precondition = StepPrecondition.None,
                        rationale = StepRationale.GOAL_DIRECT,
                    ),
                    PlanStep(
                        index = 1,
                        invocation = ToolInvocation(
                            store.id,
                            mapOf("query" to ArgSource.FromStep(0, RESOLVED_QUERY)),
                        ),
                        risk = store.risk,
                        precondition = StepPrecondition.PreviousStepObserved(ObservedFact.APP_NOT_INSTALLED),
                        rationale = StepRationale.APP_NOT_INSTALLED_FALLBACK,
                    ),
                ),
            ),
        )
    }
}
