# AR0.1 — checkpoint 38: evidence-conditioned learning, replay and epistemic routing (part 2)

## 1. Scope and provenance

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 71d80e95d8b1f6d61a8e990d8333fedd0b8997e8, tree 1023427a5ab3230f2c1d909326122ff7b51ed7ce; branch matched at entry. Register blob 708151990a65855e8093094fe9f07be4ed46020f unchanged, 935 inherited entries. Continue CP37, CP35 (learning), CP28 (UI causality), CP33–34 (execution and validation). Primary T = domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/router/RouteCommandUseCaseTest.kt, blob 9b11e60840f951b40a40018937954ea1ff1d0198, 150214 bytes. Fetched bounded intervals 839–1060,1061–1280,1281–1480,1481–1725. Complete newly reviewed interval 839–1719; 1720–1725 begins next test and excluded from complete-body interval. CP08's 1476–1536 revalidated within this interval. No promotion or recount.

## 2. Revalidation source index

D = domain/src/commonMain/kotlin/com/sidr/launcher/domain/; F = core/testing/src/main/java/com/sidr/launcher/core/testing/. Paths with prefixes expanded as in CP37. Referenced line ranges are pinned source, not current default branch.

| Key | Path | Blob | Evidence ranges |
|---|---|---|---|
| R | D/ai/router/RouteCommandUseCase.kt | e8d441bed4fafbcef7f1ac946946fb711bcb3338 | 355–405,430–482,627–703 |
| L | D/memory/plan/LearnedPlans.kt | 2768c93ac976b7a0128c213ae3bde38e0dcd7bc5 | 81–108,129–130 |
| LF | D/memory/plan/LearnedForms.kt | 2dc658bae57f2a0a378fc69c0493ce238fde0f36 | 45–155 |
| LU | D/memory/plan/LearnedPlanUseCases.kt | e174449b11d31d5d9172282dd68d6c0aa597d2d7 | 14–40 |
| E | D/agent/AgentExecutor.kt | b123c95ef02cd5c5111f9335cede5043beec70da | 101–161,328–359 |
| S | D/agent/StartAgentSessionUseCase.kt | 52d8e5c647f13b92698fb74e611d0be7921eb552 | CP37:52–59,84–116 |
| UI | feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherCommandSession.kt | c59081d9609654d08aa92a4494a0b47e858b8899 | 502–508,561–592,650–668 |
| TM | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/ToolMatchPlanner.kt | 4817bdf4d290f255722456dd5451998bda66f60d | 142–165,185–219,250–274 |
| FX | domain/src/jvmTest/kotlin/com/sidr/launcher/domain/memory/plan/LearnedPlanFixtures.kt | 4792802af7f759da749f86ecfe04d068e803d7d1 | 29–95 |
| BF | domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/bridge/BridgeFixtures.kt | 0b12dd5070ecbdb3b113c19968893e3ee44bbfa4 | 137–170 |
| FS | F/FakeAgentSessionStore.kt | daea549023dc38064913718475aeeb429709ff65 | 15–53 |
| FL | F/FakeLearnedPlanStore.kt | eeae6bdfe7bf155aa2e8d8e095b93a717aaedfdd | 16–48 |

All comparison sources were previously counted; targeted revalidation only. A guessed standalone Planner.kt path returned 404; no evidence claimed from that retrieval. Bind membership assertions below are grounded in the test, not a new inspection of the binding implementation.

## 3. Findings

### F38-01 — Learning eligibility is counterfactual, not mere presence of a card (HIGH)

FACT: T:845–869 contrasts same scripted search literal with USER vs ModelGenerated origins; no-card start has zero learnable calls, required card has one. T:884–916 checks no lesson when save fails or registry rejects a no-card plan. R:448–460 computes eligibility from no claimed target, no missing-app yield and needsCard true, before attempting start; L:129–130 defines needsCard. FS:26–34 models save failure before mutation. STATIC: visually identical card categories may have different learning eligibility based on why the card appeared. Required confirmation and recovery UI are different evidence sources. Test verifies a lesson candidate, not user confirmation or durable learning; failure fake does not represent ambiguous partial commit. Extend R35-B, R37-A/E.

### F38-02 — Accepted interpretation can become durable knowledge before effect authorization or success (HIGH)

FACT: UI:569–589 consumes card and lesson, records picks, starts session, then schedules recordLearned before applying AgentSessionStarted; UI:661–668 writes on applicationScope; LU:15–34 increments matching template streak/confirmations without execution result or confirmation-event identity. S:84–99 creates Running with empty observations/consents; E:131–141 later may request or deny effect consent. T:1597–1620 asserts learnable shape before pick, not a write. STATIC: if eligible risky plan is confirmed on interpretation card and session starts, lesson may be recorded even if effect consent is subsequently denied or execution fails; not a reproduced failure and may be intentional learning of meaning rather than action quality. Distinct choice-record path even precedes successful start (UI:575–582). Need typed evidence categories and causal scope, not interpreting pin as verified successful procedure. Extends CP28/F28-06, R35-B, R37-C.

### F38-03 — Replaying a learned command retains current risk mediation, not historical authority (HIGH)

FACT: T:1393–1425 asserts pinned erase form creates session online/local-only and binds substituted app; 1435–1464 checks ambiguous current target requires pick; 1476–1495 checks learned search skips interpretation card and rows unchanged; 1505–1528 runs real RunAgentSessionUseCase/AgentExecutor over fixture registry and FakeToolExecutor, asserts AwaitingConsent, zero tool invocations, exact RISK_LEVEL trace and URL. T:1538–1557 fresh same search requires card and constant lesson. R:655–671 skips needsCard for replay but invokes startPlanned; L:95–103 revalidates and rebinds; E:328–359 combines plan/current risk and other reasons. BF:137–170 defines fixture registry incl CONFIRM URL. STATIC: positive source/test evidence of separated interpreter and executor gates for this case. Learned pin is not a reusable blanket grant; no actual test execution this checkpoint, no host-level universal mediation proof, no evidence of behavior after approval. Extend R33-B, R35-E, R36-A.

### F38-04 — Fixture pinning and learning provenance are not interchangeable (HIGH)

FACT: FX:45–50 calls actual LearnedForms.learn then directly upserts a row with streak=confirmations=threshold, timestamp zero; no UI or repeated historical confirmation event. T:1379,1393–1425,1478,1507 use that helper. FL:35–38 simply updates in-memory map. FX:70–82 marks app_label USER unconditionally when binding app and package Ours; fixture has limited exact mention matching. L:95–103 uses real validator and fake binder in T:1339–1374. STATIC: replay tests establish response to a trusted pre-pinned state, not its legitimate causal construction, current user identity or production binding provenance. A direct write that sets counts can be observationally identical to several genuine confirmations at this seam. Not a claim that production stores accept unauthorized writes. Extend F35-01/06, R34-B, R35-B.

### F38-05 — Semantic failure classification governs disclosure and can differ across local reasoning mechanisms (HIGH)

FACT: T:1066–1112 maps scripted NotFound to user message and Unavailable to failure, one model call; 1175–1206 protects unreadable claimed target from model consultation; 1268–1319 contrasts synthetic non-app unresolved target and bridge NotUnderstood; 1566–1583 asserts learned binding miss sends command to model when reachable, local-only message otherwise. TM:214–219 distinguishes no app and unreadable list; 267–271 maps unreadable value words to NoPlan but unavailable resolver to unresolved unreadable. R:379–384,686–690 gates claimed target; L:83–103 collapses store failure, ambiguity, rejected validation and all binding failures to Replay.Miss. STATIC: an unavailable learned binder may yield model consultation on open route whereas a corresponding deterministic unreadable target stops locally. Distinguish observation failure from semantic rejection across routes; scope of this result is the branch with no earlier answer, open gate, and returning Failure/Unavailable (not throw). The fail-safe test of readable non-app empty target uses synthetic producer, not proof of reachability in shipped planner. No demonstrated data leak. Extend R31-C, R36-D, R37-A.

### F38-06 — Procedural generalization changes target scope even when plan shape is preserved (HIGH)

FACT: T:1393–1406 binds Vemblic after pinning 'сотри lumora'; 1435–1464 requires choice for two candidates; 1597–1620 learns Slot(0) from pre-binding proposed steps and rejects bare all-slot command. LF:71–104 forms slots from lexical occurrences, constants for model text of external-search/URL tools, refuses overlap, all-slot, adjacent slots, overlength or failed match roundtrip; 115–143 matches uniquely and fills template. R:459 uses original answer.steps not bound steps. STATIC: selected package at learning time is not the learned constant; this portability is useful but form matching is not proof that the same operation is intended for every substitution, or that future target consent already exists. The no-all-slot rule constrains syntax not semantic role. Replayed rows are not reinforced by successful or unsuccessful use (T:1493). Need evidence-scoped substitutions and separate validation of template, binding and current effect. Extends R35-A/C/E.

### F38-07 — Priority of acquired knowledge is contextual, not monotonic in available knowledge (HIGH research significance)

FACT: T:1628–1649 seeds matching pinned forms; scripted decided FastPath, deterministic Planned and claimed Unresolved each bypass store reads, with only claimed empty target reaching model. R:355–385 permits replay only on NoPlan; 655–671 may abandon replay if start fails; 448–449 excludes claimed target/missing app from learning. T:1692–1718 expects confident search yielded to model, fake direct executor untouched. STATIC: adding a higher-priority recognized tool or changing available app observations can prevent use of previously pinned knowledge without changing that knowledge. An added rule can replace the selected action, not just increase expressivity. No claim that this is intrinsically incorrect; policy must define precedence, compatibility and intent preservation. Extend R35-E, R36-B, R37-A/C.

### F38-08 — A whole-plan presentation is not atomic external execution (MEDIUM/HIGH)

FACT: T:931–987 checks two proposed steps become one card, one fake binder/model consultation and no saved session; 990–1023 checks assistant/navigation outcome and each enumerated unavailable reason; 1035–1062 asserts no interpretation card on three scripted deterministic routes. R:430–467 performs one bind and returns typed outcome; E:101–161 processes step-by-step, may skip/reject/await consent. STATIC: one interpretation and one card do not establish transactional all-or-nothing world effects, successful tool calls, actual navigation or absence of subsequent assistant submission. Test count is port-level, not wire-level. Whole-plan confirmation must have defined scope under partial execution and re-binding. Extend R27-B/D, R33-D/E, R37-E.

### F38-09 — Choice membership is not fresh-world authorization (HIGH)

FACT: T:1216–1239 asserts ChooseTarget, no saved session, rejects package outside offered list and starts session with chosen package and label via direct domain call; fixture target/registry T:1122–1158. E:328–359 evaluates risk, permission metadata and durability at engine checkpoint. STATIC: test confirms offered-set membership for fixture and resulting invocation, not actual UI event authenticity, continued app identity or permission at later execution. It does not run engine in this particular pick test. A target choice is evidence selecting a referent, not authority to perform every possible effect on it. Extend R31-B, R32-A/B, R36-A/C.

## 4. Engineering candidates

- Counterfactual learning eligibility (required interpretation review vs fallback presentation).
- Distinct learned and learnable marks; replay does not silently reinforce itself.
- Unique pinned-form selection plus current validation and re-binding; ambiguous target prompts instead of guessing.
- Risk gate remains separate for learned URL; tested at real domain engine seam with fake executor.
- Distinguish unavailable observation from empty candidate list in symbolic routing.
- Preserve step order in a whole interpretation, retain per-step execution consent and conditional state transitions.

No adoption/design decision made.

## 5. Scientific obligations (HYPOTHESIS)

R38-A — Evidence-typed learning. Define events I(c,p) interpretation accepted, S(p) session created, A(p,j) effect authorized, O(p,j) effect observed, G(p) goal satisfied. Define separate learning predicates L_sem, L_auth, L_perf and demonstrate exact implication assumptions for each. Current recording supports interpretation evidence conditioned on start, not necessarily L_perf. Seek event-identity/epoch constraints and counterexamples under duplicate/reordered events. Extends R35-B, R37-C.

R38-B — Epistemic fallback uniformity. Model failure classes Absent, Ambiguous, Unavailable, Invalid and Unknown across observation/planning/replay. Define disclosure transition policy D(k,r,g) where k failure, r route and g authority epoch. Determine when quotienting failures preserves policy and when it changes observable egress. Compare paired histories under same user intent and differing memory availability. Extends R36-D and R37-A.

R38-C — Nonmonotonic selection with expanding vocabulary. Let Select(K,V,w,u) be route/plan selection with learned knowledge K, tool vocabulary V, world w. V subset V' does not by itself imply equivalent selected plan or preservation of K's applicability. Seek extension conditions expressed as compatibility of priorities, interpretation equivalence and authority scope; distinguish increased expressive capacity from preserved behavior. Extends R35-A/E, R36-B and R37-C. Related foundations include nonmonotonic reasoning and conservative extensions; no novelty established.

R38-D — Replay under changing targets and authority. For learned template t, binding B(w,t[s]), require independently witnessed applicability of substitution s, identity/refinement of target, current A(effect,w,g) and current consent where required. A pinned form is a candidate interpretation, not a capability grant. Study policy and registry changes including changes of effect semantics with unchanged tool ID. Extends R31-B, R35-C/E, R36-A/C.

R38-E — Partial-plan evidence composition. Let plan steps x_0..x_n, history h, goal G(w), and approval witness c for displayed plan. Characterize when step-local evidence and preconditions imply goal satisfaction and when compensation/re-authorization is required after partial execution or world change. Whole-card approval is not a transaction. Extend R33-A/D/E and R37-E.

Known bases include provenance, capability security, nonmonotonic reasoning, program refinement, epistemic logic and trace semantics. No literature survey, proof or novelty determination in this increment.

## 6. Immutable overlay and accounting

T retains TEST_SCAN / PARTIAL. CP37 completed 1–838; CP38 completes 839–1719. CP08 1476–1536 now revalidated; prior 1722–1767 remains separately reviewed, not revalidated. Contiguous coverage 1–1719, union 1765 of 2832 reported split-line positions (62.32%, includes blank/comment lines). No full-file promotion until all executable parts and EOF verified.

| Category | CP37 | Delta | CP38 |
|---|---:|---:|---:|
| CODE_PASS | 561 | 0 | 561 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 567 | 0 | 567 |
| Partial | 1 | 0 | 1 |
| Unexamined | 367 | 0 | 367 |
| Total | 935 | 0 | 935 |

Nine findings, five research obligations. No test, build, external provider, device or formal execution; reading assertions is not passing them. Prior CP37 context used for S and source links; source comments about previous acceptance not treated as independent experiments. Static possible behaviors explicitly conditional. A guessed source path 404 did not affect count or claims. Methodological decision: stop at complete test boundary 1719 before next search gating block.

## 7. Next

CP39 resume at 1720; revalidate earlier CP08 1722–1767 and continue sequentially to EOF in bounded ranges, possibly CP40. Focus model gating, fallback, causal learning restrictions and safety of route changes. Then remaining 367 files. Recommend new chat after CP38 for remaining large file segments, preserving CP38 commit and exact coverage. AR0.1 OPEN; no AR0.2 until explicit owner approval.

## 8. Integrity

Single new file on exact parent tree; verify comparison (one added path), sole parent, unchanged register and branch lease before non-force update; verify actual head, diff, register and checkpoint blob after update. No change to code, prior docs or other artifacts. Published SHA reported externally.
