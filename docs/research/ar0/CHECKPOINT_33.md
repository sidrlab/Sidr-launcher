# AR0.1 — checkpoint 33: external effect uncertainty, recovery authority and compensation

## 1. Provenance and scope

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 8c8bccbe9013f6010ed663b4d7b8abdced9dca53, tree 36317ea023b01fb018ac6cfeb7feb455fa8843e0. Branch matched at entry; immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f. CP32 queue identifies four CP07 TEST_SCAN paths; full executable bodies now read in bounded ranges. All four blobs match inventory. Seven already-covered production files revisited: AgentExecutor, AgentSession, RunAgentSessionUseCase, ResolveConsentUseCase, ResumeAgentSessionUseCase, UndoAgentSessionUseCase, Compensation. Two previously inspected fake fixtures also revisited. No recount. FACT = pinned source/assertion; STATIC = conditional consequence; HYPOTHESIS = proposed obligation; no DYNAMIC or FORMAL results. Findings refine CP02/07/13/14/27–29/31–32, not claims of priority or confirmed runtime failures.

## 2. Actual execution boundary

AgentExecutor.advance calls prepare then perform (80). prepare requires Running, skips when already mid-step (101–104), checks cursor/budget/precondition (105–114), validates invocation (116–126), gates with consent (131–141), resolves arguments (148–154), then records StepStarted and ToolInvoked (159–161). RunAgentSessionUseCase saves the prepared state before perform (30–39), saves changed result (55–62), persists terminal state and deletes active session (68–75). perform checks Running, mid-step trace index and matching tool ID (195–201), resolves arguments again (208–220), starts independent coroutine (248–249), awaits timeout (252), records observation and moves cursor (274–287). No host transaction or durable external idempotency receipt is demonstrated at this domain boundary.

## 3. Findings

### F33-01 — Durable intent is not a durable effect
FACT: AgentSessionUseCasesTest:152–175 probes fake store at invocation entry, finding ToolInvoked but no ToolObserved. AgentExecutorTest:236–244 explicitly proves by test assertion that prepare records ToolInvoked without calling the tool. RunAgentSessionUseCase:30–62 separates prepare save, perform, result save. AgentSession:214–218 identifies last unobserved invocation.
STATIC: two histories can have identical persisted state: crash before invocation, or crash after a non-idempotent external effect before result save. Resuming the latter may repeat the effect. This is conditional on external adapter behavior and reachable crash schedule, not reproduced on a host. The journal name ToolInvoked is not evidence of actual dispatch. Extends CP07 and CP27.

### F33-02 — Recovery tests establish trace uniqueness, not external exactly-once
FACT: AgentExecutorTest:568–577 and 728–770 call prepare before simulated restoration; no first external call in pending step. ResumeAgentSessionUseCaseTest:199–210 does the same; 289–321 and 460–475 fabricate an in-flight trace and then use a fresh fake executor. FakeToolExecutor:15–23 appends invocation and returns scripted result, no external state. STATIC: tests can discriminate duplicated trace/invocation within modeled recovery but cannot distinguish effect-before-crash from not-yet-invoked. A single recorded invocation in the restored process is not a global at-most-once effect guarantee.

### F33-03 — A bounded await does not bound the lifetime of a host effect
FACT: AgentExecutor:248–272 launches an independently supervised async call, awaits it with timeout, maps timeout to HandedOff and cancels in finally; 284 blocks the session on cut. AgentExecutorTest:313–334,378–397 tests cooperative delay; 410–432 uses Dispatchers.IO plus blocking latch, asserts HandedOff and virtual currentTime=1000, releases latch finally; 442–468 asserts no next step in same plan after cut.
STATIC: actual wall-clock measurement is not established by currentTime from runTest. Cancellation request is not acknowledgement of quiescence. A non-cooperative worker may remain live and act after Blocked or after caller cancellation. Tests do not execute a late real effect. The same-plan gate does not itself guarantee isolation against other sessions or independent host writers. Extends CP28/29.

### F33-04 — Prepared authority is temporally distinct from current authority
FACT: AgentExecutor:103 returns unchanged on pending invocation, skipping prepare gates; perform:195–220 checks state, step index, tool identity and resolved arguments, not the current risk/durability checkpoint. prepare checkpoint:328–359 takes max of plan risk and registry risk, plus raised risk, declared permission gate and durability. AgentExecutorTest:782–817 tests stale risk before prepare, 908–960 tests reason sets, 980–1009 compares deterministic and model-origin gates.
STATIC: with a prepared/persisted SAFE invocation and a changed live descriptor after preparation, domain perform does not re-run checkpointFor. A current host worker may reject, so this is a domain-level reauthorization obligation, not a demonstrated permission bypass. A consent indexed only by step cannot by itself attest to target/argument/policy revision. Define freshness lease and invalidate or reauthorize after recovery. Extends CP27/31.

### F33-05 — Conditional consent write and ownership of the resumed state differ
FACT: ResolveConsentUseCase:26–41 conditionally writes consent for id/index, then separately reads active and runs a Running copy; no explicit equality check of returned current.id against requested id here. AgentSessionUseCasesTest:99–113 resolves sequentially; 260–298 verifies one consent event and order before StepStarted. FakeAgentSessionStore:41–52 checks id, AwaitingConsent and absence of existing index, but not cursor equality in this fixture.
STATIC: if an independent writer replaces active between successful consent write and active read, this use case by itself does not bind resumed snapshot to the consent transaction. Outer coordinator and production store may exclude such schedule; their guarantees need separate composed proof (CP27). Fake store sequential test is not evidence of concurrent database linearizability or validation of mismatched indices.

### F33-06 — Persistence failure and terminal cleanup need different evidence
FACT: AgentSessionUseCasesTest:128–136 sets failNextSave before run; fake save:26–34 fails once before updating state. RunAgentSessionUseCase:32–34 returns failure before perform on prepare-save failure; 59–61 returns failure after perform if result save fails; 68–75 saves terminal then deletes. Tests 83–96,116–125,236–248 assert absence of active session after completion/cancellation/failure.
STATIC: pre-effect write failure and post-effect write failure have distinct world semantics. The tested first-write failure does not model post-effect persistence failure. Absence of active session is not proof of secure erasure, absence of external effects or existence of a durable audit receipt. Test separate save/delete cut points with a persistent effect ledger. Extends CP14/27.

### F33-07 — Recovery policy is sensitive to action evidence and provenance
FACT: AgentSession.replansOnResume:179–183 excludes undo, mid-step and any Effected/HandedOff; ResumeAgentSessionUseCase:79–120 may continue, replan, request route or card, or fail; 140–147 suppresses remainder on pending step, undo or cut. Tests:107–155 contrasts replan after observation with continuation after effect;166–195 distinguishes ordinary handoff;214–242 prohibits replanning undo goal;273–281 and333–364 require route;403–416 creates reindexed model remainder with no re-execution;485–524 fails unresolved references without executing.
STATIC: recovery is a semantic operation over evidence, not simply restart. Its soundness requires authoritative observations, consistency of trace and observation map, and preserved goal/provenance across remainder renumbering. A fixture goal for uninstall at 334 uses LAUNCH_APP at 337 and therefore does not validate uninstall semantics. Extends CP28/29/32.

### F33-08 — Timeout is encoded indirectly, not as a distinct outcome
FACT: AgentSession.cutCallMayStillAct:198–199 is Blocked and last cursor observation HandedOff. AgentExecutor:262–284 uses HandedOff plus Blocked for a clock cut. ResumeAgentSessionUseCaseTest:427–451 toggles only state from Blocked to Failed in a synthetic snapshot to contrast remainder availability; UndoAgentSessionUseCaseTest:125–168 similarly distinguishes ordinary handoff and cut with state. 
STATIC: composite classification can be valid for reachable states but depends on preserved invariants across persistence, migration and corruption. A primitive HandedOff does not say whether external activity may still be running. Investigate explicit uncertainty/liveness evidence and monotone transitions to quiescent state; no misclassification of a reachable current session established.

### F33-09 — Compensation is a new operation, not proof of restoration
FACT: UndoAgentSessionUseCase:35–44 requires terminal and no cut, then starts new plan. Compensation:32–40 reverses step list, includes Effected inverses and nonundoable HandedOff, omits Observed/Failed;51–64 derives inverse plan with current risk and no precondition;74–84 resolves forward args to select inverse. Undo tests:75–104 checks inverse invocation and consent;108–136 partial effect and blocked cut;178–224 canceled-after-effect vs unfinished/no-effect. 
STATIC: scripted Effected for inverse confirms no actual world restoration. Skipping failed observations assumes failure does not conceal partial external mutation; host contract must establish this. Reverse order alone does not ensure inverse law under concurrent edits, noncommuting actions or incomplete observations. Extends CP28 and R31-E.

### F33-10 — Execution bounds and conditional plan semantics require explicit quantifiers
FACT: AgentExecutor:105–114 checks end, cursor budget and skips; 285–286 uses trailing failures;380–383 counts adjacent failed observations. Test:181–201 tests step limit and maxConsecutiveFailures=1 with two scripted failures but only one advance; 607–678 shows unresolved refs after consent and skip without resolving; 484–565 rejects already-observed/mismatched pending traces.
STATIC: the failure test establishes intended fail-fast on one failure, not behavior over long failure sequences or interruptions. Step cursor budget counts positions, including skipped positions, not measured total calls across retries/restarts. Consent-before-resolution can be intentional, but actual approved value needs causal binding. Prove bounded transition counts only under explicit state well-formedness and ownership assumptions.

## 4. Engineering candidates

- Prepare/perform separation with durable intent, trace and explicit failure channels.
- Fail-closed invocation validation, typed reference resolution, skipped-step precondition, conservative max risk.
- Independent execution budget and blocking following uncertain timeout.
- Typed recovery outcomes Ran/NeedsRoute/NeedsCard, with undo plan distinguished from original goal.
- Compensation through same mediated execution engine with current risk.
- Positive and negative fixture controls, trace order and exact resolved invocation probes.
These are candidates only; no reuse or architecture decision made.

## 5. Research obligations and mathematical formulations

R33-A — Indistinguishability under external crash. Let persistent state J and external world W. Histories h0 (prepare then crash) and h1 (prepare, external effect, crash before observation save) may satisfy J(h0)=J(h1), W(h0)!=W(h1). If recovery sees only J and operation is non-idempotent, re-execution risks duplication in h1, omission risks non-completion in h0. Conditional argument, not formal proof or novel theorem. Investigate host-enforced idempotency key, atomic effect/receipt contract, reconciliation or explicit Unknown. Extend R32-C.

R33-B — Temporal authority and ownership. Define token tau=(session,step,invocation digest,policy revision,principal,epoch). Candidate: Dispatch(x,t) implies Valid(tau,x,t) AND Owns(session,epoch,t). Establish linearization point between consent and dispatch, revalidation after restore, and stale-writer exclusion for store updates. Separate capability availability from authorization; extend R31-B and R32-A.

R33-C — Quiescence-aware scheduling. Distinguish wait deadline, cancellation request and acknowledgement. Require conflicting new operation y to be excluded while prior x may still act, unless isolation or commutativity is established. Define resource footprint conflict relation, quiescence witness and cancellation semantics per host. Test real monotonic elapsed time and noncooperative late-effect fixture; no runtime test in CP33. Extend CP29 and R32-C.

R33-D — Effect evidence and compensation. For forward f and inverse g, prove g(f(w),e) equivalent to w only under explicit evidence e, version/precondition and interference assumptions. For partial effects or uncertain handoff, derive a conservative allowed compensation set. Compare ordinary handoff, clock cut, thrown exception, partial success and acknowledged completion. Extend R31-E.

R33-E — Recovery refinement. Define well-formed session invariant I over plan, cursor, consents, observations and trace, with epoch and evidence consistency. Seek simulation of original and resumed execution modulo authorized replan, valid reference substitution and already observed effects. Separate progress/termination of engine from eventual real-world goal satisfaction. Use fault matrix at prepare save, dispatch, effect, observation save, terminal save, delete; vary late worker, failed persistence, concurrent approval, and policy revision. No architecture or proof adopted.

## 6. Immutable overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/agent/AgentExecutorTest.kt` | `fad395e9edb34fcf3dabcd4edff9b1ce56b748be` | CODE_PASS (promotion CP07 TEST_SCAN) | 1–230,231–460,461–690,691–870,871–1012; terminal blank omitted by range API. |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/agent/AgentSessionUseCasesTest.kt` | `07f7b40cbd3e5bbc1d1ccaf6fcf886683b42b5b8` | CODE_PASS (promotion CP07 TEST_SCAN) | 1–220,221–425; terminal blank omitted. |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/agent/ResumeAgentSessionUseCaseTest.kt` | `cdbbb508b8079f46bbb6ea9133efc4150b1661f1` | CODE_PASS (promotion CP07 TEST_SCAN) | 1–185,186–365,366–527; terminal blank omitted. |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/agent/UndoAgentSessionUseCaseTest.kt` | `a9cbb4849c6da13e9babd8dbfc8ec0569221508b` | CODE_PASS (promotion CP07 TEST_SCAN) | 1–227 full text. |

Total 2191 source lines including terminal blank lines as reported by prior/full ranges. All executable bodies reviewed; comment-only lines filtered from display. No new unexamined paths counted.

## 7. Accounting

| Category | CP32 | Delta | CP33 |
|---|---:|---:|---:|
| CODE_PASS | 547 | +4 | 551 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 553 | +4 | 557 (59.57%) |
| Partial only | 15 | -4 | 11 (1.18%) |
| Unexamined | 367 | 0 | 367 (39.25%) |
| Total | 935 | 0 | 935 |

Remaining partials (paths relative to domain/src/jvmTest/kotlin/com/sidr/launcher/domain/): memory/plan/LearnedPlanReplayTest.kt; memory/plan/LearnedFormsTest.kt; ai/bridge/BridgeModelPlannerTest.kt; ai/bridge/BridgeRenderingTest.kt; ai/bridge/BridgeValidatorTest.kt; ai/bridge/InterpretationTest.kt; ai/bridge/ToolSchemaWeightTest.kt; tool/InvocationValidatorTest.kt; ai/router/RouteCommandUseCaseTest.kt; intent/HandleUserCommandUseCaseTest.kt; intent/IntentActionResolverTest.kt. Original hashes in CP32 queue. No independent exhaustive reconciliation of earlier full passes.

## 8. Next and limits

CP34: prioritize remaining bridge planner/rendering/validator/interpretation/schema-weight and invocation-validator partials in manageable batches, then learning/replay and routing. Continue remaining unexamined platform adapters, build and resource/binary artifacts; not advanced in CP33 because priority is the four execution tests. No compilation, test execution, fault injection, external effects, formal proofs or novelty review. Recommend new chat now for CP34 to avoid accumulated large source context, anchor at actual published SHA. AR0.1 OPEN; no AR0.2 without owner approval.

## 9. Integrity

Only add this file to exact parent; verify one added file, one parent, expected head before non-force branch update and verify branch/register afterwards. No changes to source, tests, builds, resources, prior docs or SOURCE_REGISTER.tsv.
