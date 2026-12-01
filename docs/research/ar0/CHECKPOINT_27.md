# AR0.1 — checkpoint 27: execution ownership, causal consent and truthful session observations

## 1. Status and provenance

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 65e7a0ce8685447fda8d0cc7605bc020e69f4c47, tree 9fdaafeddc2188ea3f648c3d01f38313f08debfc. Branch SidrOS matched before investigation and writing. Immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f. Reviewed previous checkpoint overlays for all four candidate paths; CP15 marked two as partial, two presentation test sources had no previous ledger entries. Four complete source passes, including two promotions and two new files; 2157 lines including comments/blank terminal lines across these four files. Existing production session coordinator, domain run/start/consent/cancel, fake store, Room store/DAO, ViewModel and selected command/surface call sites revalidated without recount. FACT = source observation; STATIC = conditional consequence or schedule, not reproduced; HYPOTHESIS = research obligation. No application execution, empirical concurrency test or formal proof. This increment refines previous CP02/07/13–16 concerns, not a claim that every issue is newly discovered.

## 2. Architecture reconstructed

A persisted Running plan is attached through LauncherAgentSession.attach in a coroutine. The attachment reads active session, compares ID, and calls runner with that snapshot. The runner holds a local current value, persists prepare before perform, persists post-call state, and saves/deletes terminal state. UI publishes completed or consent/paused state through several StateFlows. StartPlanned and the Android Room store use a single replaceable durable session slot. Consent persists a conditional step-level decision, reloads the active slot, then resumes. Cancellation at the domain boundary is deletion of the stored session; UI dismiss clears the card. Continue, Undo and Retry share a collaborator-local busy guard; attach, resolve and cancel do not use that guard. Learned/model marks are transient and intentionally scoped to the shown session. Rendering maps tool identifiers and typed results to localized labels, using observation evidence before cursor state. Dynamic tool labels and provenance are supplied by callers. This is an agent-session coordination mechanism, not evidence of a multi-agent OS scheduler.

## 3. Findings and evidence

### F27-01 — Cancellation of storage is not revocation of execution ownership

FACT: CancelAgentSessionUseCase.kt:5–7 implements cancellation solely by store.delete(id). LauncherAgentSession.kt:171–184 and 307–329 launch jobs without a shared execution handle, cancel deletes the currently shown ID then clears UI; it does not cancel a running attachment/resolution job. RunAgentSessionUseCase.kt:24–65 iterates a local snapshot and saves it without checking that the active slot still belongs to that execution. RoomAgentSessionStore.kt:70–81 forwards unconditional save and delete to DAO; AgentSessionDao.kt:122–137 replaces the slot, including removing every other ID.
STATIC schedule: R(A) prepares and suspends inside perform; cancellation of A deletes its row; R(A) returns, saves next(A) and can recreate A, then proceed if Running. If a new B has acquired the slot, the old save can instead replace B. This requires overlapping calls, no cancellation of the runner from an external owner, and successful store writes. No such host execution observed. Existing test at LauncherAgentSessionTest.kt:287–302 cancels a paused session after prior work completed; it does not hold an in-flight step while cancelling. Distinguish cancellation request, revocation of permission to initiate another step, acknowledgement, already-committed effect and persistence cleanup. Refines previous single-slot/persistence findings.

### F27-02 — A local busy guard is not exclusive session ownership

FACT: LauncherAgentSession.kt:264–300,337–363 guards Continue/Retry/Undo with busy, whereas attach at 171 and resolve at 307 do not share it. LauncherCommandSession.kt:493–496 attaches AgentSessionStarted outcome in a separate coroutine. StartAgentSessionUseCase.kt:84–99 creates fresh session and unconditionally saves it. Room DAO 122–137 enforces cardinality of durable slot, not ownership by an execution job. LauncherAgentSessionTest.kt:248–260,406–415 tests two adjacent Continue/Undo invocations before scheduler advancement.
STATIC: two jobs holding the same ID or different snapshots can overlap even if one row is stored at any instant; a valid snapshot is not an exclusive lease. Attach tests check active ID only once, before suspension in run; old completion can publish or overwrite state after a newer operation. Full UI reachability of every overlap is still to examine in LauncherScreen/LauncherViewModelTest and command-session controls. The local guard is valuable for its actual main-thread call boundary, not a global scheduler invariant.

### F27-03 — Consent write and execution claim are not one causal transaction

FACT: ResolveConsentUseCase.kt:21–42 calls recordConsentIfPending(id,index,granted), then separately reads store.active(), copies whatever active object was returned to Running and invokes run; no equality check current.id == id after the read. AgentSessionDao.kt:77–86 tests ID, step index, NULL consent and session state AwaitingConsent, but does not compare cursor or an invocation digest/revision. FakeAgentSessionStore.kt:41–52 does not even check existence of the addressed step. LauncherAgentSessionTest.kt:264–284 calls confirm, advances to idle, then confirms again and advances.
STATIC: a successful conditional write for A followed by replacement with B before the active read can cause the decision path to start a runner over B. It does not necessarily transfer A's consent to B: B may re-gate, or already have a runner. A wrong-index pending row can meet SQL conditions if it exists and its consent is null. Conditional SQL provides useful deduplication under its stated predicates, not binding of all execution inputs to one authorization event. No dynamic exploit claimed.

### F27-04 — The user-facing approval event does not carry a complete immutable referent

FACT: AgentSessionSurface.kt:182–197 passes checkpoint.index only in onConfirm/onDeny. LauncherViewModel.kt:562–580 forwards only stepIndex. LauncherAgentSession.kt:303–322 captures _session.value inside the launched coroutine, then resolves that ID with the supplied index. Presentation.kt:318–363 renders dynamic label before considering arguments; known pinned launch/uninstall branches can show both human label and package; alias branch chooses label over package when present; other multi-argument steps can fall back to goal text. Lines 383–398 use shared InvocationValidator for display, substituting localized source-step markers when references fail to resolve.
STATIC: a queued callback from A can be interpreted against a newer displayed B with the same index if the display changes before the coroutine captures state. A display string may omit effect-relevant arguments or be based on dynamic metadata that changes later; a rendered description is not a cryptographic or semantic commitment to a particular resolved invocation. Reachability of stale events in real Compose and sufficiency of labels for each action still open. Shared binding logic is valuable; formal consent identity requires more.

### F27-05 — Restore may report a state that was not durably committed

FACT: LauncherAgentSession.kt:233–257 clears transient marks; active Failure and absence both return early; terminal branch calls delete without checking result; normal branch calls store.save(paused) and shows paused without checking result. RoomAgentSessionStore.kt:60–68 may delete corrupt row and return typed failure; launcher restore does not expose that failure. LauncherAgentSessionTest.kt:134–210 covers successful restore, repeated pause and terminal cleanup; 545–559 injects first save failure on Continue rather than restore.
STATIC: an unsuccessful pause save can still publish a paused card over a different persistent state; unsuccessful terminal cleanup can leave the terminal row. Loss of observability differs from failure to recover. Need fault injection per boundary and explicit restore failure state. No actual disk error tested in this session.

### F27-06 — Pending invocation evidence is not evidence of effect absence

FACT: LauncherAgentSessionTest.kt:316–347 saves executor.prepare(store.active), explicitly asserts tools.invocations.isEmpty() before simulated crash, then verifies one invocation and one ToolInvoked/StepStarted event after restart. RunAgentSessionUseCase.kt:27–39,55–63 persists intent before call and outcome after call. CP07 found the same limitation in domain-level fixtures.
STATIC: the fixture covers a crash before external invocation, not after effect but before durable result. Two histories with the same persisted pending record can differ in whether the external action committed. Repeating the call may be necessary in one history and duplicate an effect in the other; trace uniqueness does not settle it. Requires external idempotency keys, reconciliation capability or explicit unknown outcome policy. No production exactly-once guarantee inferred.

### F27-07 — Transient provenance is session-keyed but view publication lacks one atomic snapshot

FACT: LauncherAgentSession.kt:128–151 binds learnedMark/modelMark to IDs; show updates _session, _undoReview, _resumeFailed, _remainderOffered, _learned and _proposedByModel sequentially. Attach sets marks after run and before show; forgetLearned captures the mark before launch and clears it only if still equal after successful deletion (208–216). Restore clears marks intentionally. Test 610–677 covers learned mark/delete/session transitions; 713–769 uses gated executor to prove a specific intended schedule: prior card remains while a later session runs, Forget targets the prior command, and later completion publishes its own mark.
STATIC: useful protection for the tested identity relationship, but no single immutable versioned UI snapshot spans every field; independent collectors or stale events require a stronger consistency argument. Test covers one controlled interleaving, not general overlapping attach/undo/cancel or durable origin history. No claim of an observed mixed-frame glitch. Also note VM onClosedItself at 325 compares normalized goal text to current input, not a command-generation token; equal text can occur in distinct submissions.

### F27-08 — Execution, observation, handoff and success are distinct; projection still compresses uncertainty

FACT: AgentSessionPresentation.kt:520–566 maps observation type first, then skip trace, cursor and session state. everyStepExecuted at 615–621 accepts all nonfailed observations including Observed and HandedOff. anyStepHandedOff at 633–634 is distinct; AgentSessionSurface.kt:256–270 prioritizes partial execution title before handed-off title. PresentationTest.kt:110–295 asserts selected state and observation cases; SurfaceHandedOffTest.kt:150–165,228–239 pins exclusive exact titles and non-vacuity under handoff-only and handoff+skip fixtures.
STATIC: valuable distinction between whether an operation was invoked, what was observed, whether its external result is known, and whether goal achieved. Under mixed skip+handoff, title foregrounds partial run, while handoff remains a step-level property. A malformed trace/observation disagreement is not detected by projection because observation wins; whether such data can reach production requires additional persistence checks. A state marker saying CURRENT can follow Running+cursor without a recorded actual invocation. Rendering is a projection of recorded evidence, not independent observation of the world.

### F27-09 — Authorization causes are many-dimensional even when a chip is singular

FACT: AgentSessionPresentation.kt:488–492 selects DurableEffect before MissingPermission before ordinary Confirmation; trace retains reason set (earlier engine study). At 433–444 provenance label depends on current provided level/effect, and nonexternal effect returns null. PresentationTest.kt:322–391 checks selected tool ID mappings, external/local and unknown-level fallback. At 401–450 it checks an exact resolved consent sentence using a constructed fixture and no-op callbacks.
STATIC: a destructive marker need not communicate every independent required permission or cause of consent; descriptor provenance is not an execution-time attestation. A renderer reusing live registry metadata can describe the current descriptor rather than the historical one under which an effect occurred. No conclusion that all normal cards misrepresent actual permission status. Need map decision-relevant reasons to what the user can observe, and bind evidence to registry version. Continue R24-A/R26-A/B.

### F27-10 — Selected test oracles are useful but concurrency and causal guarantees exceed them

FACT: LauncherAgentSessionTest.kt:112–131 builds real domain use cases over fake store and injected scope; tests use runTest/advanceUntilIdle and one gated executor. Fake store save/delete/consent bodies are immediate in-memory operations (26–53). PresentationTest.kt:194–228 checks marker grouping, not words themselves; test comments refer to a separate resource guard. SurfaceHandedOffTest.kt uses constructed snapshots and no-op callbacks. No runtime mutation test or host process death executed here.
STATIC: these tests cover specific contracts and include useful discriminating positive/negative oracles. Sequential double confirmation is not an overlapping consent race test; one invocation trace after a before-call crash is not exactly-once effect evidence. Pure mapping tests and actual surface composition tests are complementary, not substitutable. Need controlled interleavings at store boundaries and external-effect fault points, production adapter conformance tests and invariant checking.

## 4. Engineering mechanisms — research candidates

- Persisted intent before tool execution and separated prepare/perform transitions; retain distinction between intent and result evidence.
- Explicit startup pause, non-repeated pause event, recovery reroute/rebind and user-selected compensation.
- Conditional consent recording; evolve into causally bound authorization and exclusive execution claim.
- Session-scoped provenance marks and specific guarded forget operation.
- Typed observation/handed-off/failed/skipped/waiting states, independent plan-level predicates and localized label mapping.
- Controlled coroutine gates, exact-text positive/negative assertions and non-vacuity checks.

No retention/redesign decision is made in AR0.1.

## 5. Research obligations

R27-A — Execution ownership and revocation. Model each running execution by (sessionId, generation, ownerLease). Candidate transition condition: Commit(s,g,delta) implies Active=(s,g) and valid ownership at the commit linearization point. Define revocation semantics for future effect initiation distinct from already begun effect and cleanup. Explore fencing tokens, durable tombstones and atomic conditional updates; no final choice of storage or concurrency algorithm. F27-01/02.

R27-B — Causally bound consent. Candidate approval object C=(sessionId, generation, stepId, resolvedInvocationDigest, policyVersion, authority, expiry). An effect requiring consent may start only if an admissible, still-current approval for the exact referent was acquired; articulate single-use vs repeatability and revocation. Include UI observation of the same referent and the atomic execution claim, rather than merely matching index. F27-03/04/09. No mechanized theorem.

R27-C — Recovery under indistinguishable histories. Let Obs(H) be the durable recovery record and Eff(H) indicate external commit. For histories H0,H1 with Obs(H0)=Obs(H1), Eff(H0)=0, Eff(H1)=1, a deterministic policy reading only Obs cannot distinguish the two. Under non-idempotent external effect and no reconciliation, an unconditional replay risks duplication in H1; unconditional omission risks missing effect in H0. Formalize assumptions, outcome uncertainty and admissible recovery policies; test all crash cuts. F27-05/06. This is a conditional mathematical argument, not a formally checked proof or originality claim.

R27-D — Epistemic execution traces. Model separately requested, authorized, started, externally committed, observed and goal-satisfied predicates; include incomplete/unknown histories and handoff. Define a view projection preserving specified propositions, and revision-consistent snapshot publication. Connect to R24-A, R26-B and previous evidence-aware service obligations. F27-07/08/09.

R27-E — Test adequacy for concurrent intellectual execution. Build a trace-model harness with explicit suspension points between authorization, active reload, effect, persistence and publication. Compare schedules and mutations, check linearizability/ownership and recovery invariants with real adapter conformance. Distinguish structural counterexample from observed execution. F27-10.

## 6. Immutable per-file overlay

CODE_PASS means complete first source-body pass, not test execution or acceptance. Source links use pinned 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6.

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/agent/AgentSessionPresentation.kt` | `7ed9f5befd03ef63c6e5ca6b1921498d7654e086` | CODE_PASS (promotion from CP15 PARTIAL) | 64–634 tool names, argument resolution, provenance, consent and observation projections. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/agent/LauncherAgentSessionTest.kt` | `52a741d718e1ae93814bfe890eee7b1525f2a84b` | CODE_PASS (promotion from CP15 PARTIAL) | 82–769 all fixture/test bodies, recovery, duplicate actions, consent, undo, learned marks and gated execution. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/agent/AgentSessionPresentationTest.kt` | `a2983046c7092f1a5201ed7c11d7e24657c2dd0b` | CODE_PASS | 76–510 selected pure and rendered assertions. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/agent/AgentSessionSurfaceHandedOffTest.kt` | `b350feb6bcaaa92b06b9bedb88c5d2a07a0eae53` | CODE_PASS | 65–239 mutually exclusive titles, combined case and non-vacuity. |

Revalidated without counting: LauncherAgentSession.kt (CP15), RunAgentSessionUseCase.kt, CancelAgentSessionUseCase.kt, ResolveConsentUseCase.kt, StartAgentSessionUseCase.kt, RoomAgentSessionStore.kt, AgentSessionDao.kt, FakeAgentSessionStore.kt (CP14); LauncherViewModel.kt and AgentSessionSurface.kt selected call sites, LauncherCommandSession.kt selected prior call path. No new count for prior source files. Candidate paths checked through all CP01–26 and their blob IDs matched inventory.

## 7. Cumulative accounting

| Category | CP26 | Delta | CP27 | Percent |
|---|---:|---:|---:|---:|
| Primary inspected (CODE_PASS + ARTIFACT_PASS) | 502 | +4 | 506 | 54.12% |
| Partial only | 28 | -2 | 26 | 2.78% |
| Unexamined | 405 | -2 | 403 | 43.10% |
| Total | 935 | 0 | 935 | 100.00% |

Primary subtotal: 500 source passes, 6 artifact passes. 10 finding identifiers and five research tasks. Ledger total inherits earlier checkpoints; no exhaustive independent reconstruction of all 935 statuses. Register remains immutable.

## 8. Limits, decisions, next checkpoint

No Gradle build/test, scheduler or real host execution, reproduced interleaving, fault injection, independent formal proof or novelty review. Source-derived schedules depend on overlap/reachability and adapter behavior; do not present them as measured failures. This smaller four-file batch prioritizes depth on long files and repeated cross-boundary inspection, not file-count optimization. CP28: complete partial LauncherScreen.kt and LauncherViewModelTest.kt in bounded ranges; inspect exact control disablement, effect of new command supersession, current UI generation and callbacks, restore/dispatch tests, and remaining surface provenance/undo tests. Keep partial until full bodies read; continue with host adapters and build inventory. AR0.1 OPEN; no AR0.2 without owner approval. Recommend new conversation at next natural checkpoint or now if accumulated source and tool output threatens reliable context; this is a qualitative handoff, not an asserted context-window metric.

## 9. Integrity

Add only CHECKPOINT_27.md to pinned research parent; verify candidate diff, update branch conditional on expected parent, verify published head and unchanged register. No source, test, build, resource, previous document or register changes. Actual commit SHA reported externally.
