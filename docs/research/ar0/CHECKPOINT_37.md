# AR0.1 — checkpoint 37: route precedence, fallback semantics and model-origin evidence (part 1)

## 1. Provenance and scope

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; research parent acad5619e90e43022615efbbdceebe194bcbcb82, tree a9621bec628f14438c48d1aed1c5ad380780925d. SidrOS matched parent at entry. Immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f; 935 inventory entries (header names original inventory baseline 7afb441fa9c639243bb73154d8ca52972ea2bbfb). README method recovered; CP01–26 headings and scope/accounting recovered, CP27–35 finding/research-obligation summaries reviewed, CP08 and CP36 read in full. Prior passes are inherited, not independently recertified. Sole partial file matches inventory and CP08.

Primary source T = domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/router/RouteCommandUseCaseTest.kt, blob 9b11e60840f951b40a40018937954ea1ff1d0198 (150214 inventory bytes). Read 1–250, 251–490, 491–700, 701–840; contiguous complete declaration/body review 1–838 (839–840 start next comment, deliberately excluded from completed interval). CP08 already reviewed 1476–1536 and 1722–1767, not revalidated here. No CODE_PASS promotion. No test execution, mutation experiments, build, formal mechanization, device/provider invocation.

## 2. Cross-reference index (all source paths pinned)

D = domain/src/commonMain/kotlin/com/sidr/launcher/domain/; F = core/testing/src/main/java/com/sidr/launcher/core/testing/. Abbreviations below identify exact source, ranges in each finding; these are revalidations, not new passes.

| Key | Path (relative to D or F) | Blob SHA | Reviewed intervals |
|---|---|---|---|
| R | D/ai/router/RouteCommandUseCase.kt | e8d441bed4fafbcef7f1ac946946fb711bcb3338 | 250–732 |
| H | D/intent/HandleUserCommandUseCase.kt | 66c8a5fcfc618aad9ef2424ee0567f0ee9a0ca6d | 85–160,200–253 |
| S | D/agent/StartAgentSessionUseCase.kt | 52d8e5c647f13b92698fb74e611d0be7921eb552 | 1–118 |
| P | D/agent/TemplatePlanner.kt | 450650bce24f52426a84ff2245658d63ef087081 | 1–93 |
| E | D/agent/AgentExecutor.kt | b123c95ef02cd5c5111f9335cede5043beec70da | 100–190,240–280 |
| L | D/memory/plan/LearnedPlans.kt | 2768c93ac976b7a0128c213ae3bde38e0dcd7bc5 | 1–130 |
| I | D/ai/bridge/Interpretation.kt | 6ac46492a25ea3ab4acca108a12830b0992e3829 | 1–90,150–199 |
| FM | F/FakeModelPlanner.kt | 58ba807366101123aae13caa3e50f6ba32beacd4 | 1–28 |
| FB | F/FakeMentionBinder.kt | b9f49951dcb3ea76e5b30b4412613f9ef6a3386c | 1–62 |
| FA | F/FakeActionExecutor.kt | b5f5ef033a465b9790b5878b68ddc5958d87fb01 | 1–31 |

## 3. Reconstructed priority structure

Sample localOnly, provider and online → FastPath (may yield selected high-confidence search/missing app) → decided missing app to store-plan → only for Unknown/LowConfidence: whole alias/unique exact label if not yielded, deterministic planning, unresolved-target handling or learned replay ONLY on NoPlan → local-only message or decided FastPath result → no provider → offline → model planner and binding → card or validated session start, navigation/question/clarification, or typed fallback. R:307–482,495–545,558–703; H:89–158. The order is priority with conditional continuations, not a set of interchangeable planners. A fresh model proposal and a replay use different interpretation-card predicates; executor remains a separate boundary. This is a source-level description, not approval of current architecture.

## 4. Findings

### F37-01 — Model independence is weaker than local-route availability and channel confinement (HIGH)

FACT: T:216–309,550–600 expects zero fake model consultations in unavailable states, ordered local-only precedence when all three absent, empty outcome even offline, and a local deterministic session with a matching planner. R:307–320 reads flags, active provider and connectivity sequentially *before* calling FastPath, including empty or otherwise decided input; R:388–419 uses these sampled values. FM:14–27 is a scripted model port. STATIC: no short circuit prevents provider/connectivity reads in local-only mode. If a read throws or never returns (not shown by the normal fake), even a local answer may not be reached; the samples need not share an atomic epoch. Zero calls to this port is not proof of zero external traffic, availability of local computation or current-policy compliance at later disclosure. The tests do not exercise delayed/failed reads or policy changes during route. T:228–235 compares Kotlin outcomes, not serialized bytes. Extends F36-06/08, R31-A/C and R36-D/E. No reproduced failure.

### F37-02 — Decided, dispatched, session-created and goal-achieved are different predicates (HIGH)

FACT: T:400–461 expects AgentSessionStarted for unavailable app, no session for fake Executed; 472–505 excludes other Message and asserts exact free text versus extracted app name. FA:15–24 records and returns scripted success; H:234–253 maps Success to Executed. R:336–337,538–545 starts a plan for missing app; S:84–99 persists Running with cursor=0, empty observations/consents, PlanCreated. P:46–54,62–91 constructs launch followed conditionally by store search using step-0 resolved_query and APP_NOT_INSTALLED evidence. STATIC: T's 'achieved' wording cannot establish external launch or goal satisfaction; the missing-app plan may only reach a store, rather than install and launch the requested app. A session can be Running before any dispatch. Preserve distinct semantic milestones and conditional goal obligations, not just successful route classification. Extends R27-D, R33-D/E and F36-10.

### F37-03 — Fallback changes semantic outcome and can be effectful (HIGH)

FACT: T:317–369 distinguishes Declined on unknown text from yielded search (asserts Executed and action list), yielded missing app (asserts store session), and claimed empty app target (asserts user-word NoAppFound). T:371–392 checks clarification and one matcher/model call. R:464–481,495–528 prioritizes FastPath yield over claimed target; fallback is used on Declined/Unavailable and all non-Bound bindings for yielded text; claimed target alone is restored on NotFound but not on every other binding failure. R:465–467 returns other model outcomes directly. STATIC: failure fallback is a selection of an earlier interpretation and potentially dispatch, not merely recovery of a display string. Different types of failure can induce different effects from the same utterance. K1 priority is not evidence that the fallback fulfills the original intention, and one model-port call is not one wire request. Need a route-independent admissibility relation for fallback given intent evidence and current authority. Extends R34-A, R36-A/E; no observed unintended action.

### F37-04 — An epistemic message can overstate what the system has established (MEDIUM/HIGH)

FACT: T:317–325 expects UnderstoodNoAction when FM returns Declined; T:371–379 expects verbatim clarification. R:474–475 maps Declined with no prior fallback directly to UnderstoodNoAction. FM:23–26 returns the authored value, not a proof of interpretation. STATIC: a model response declining to plan is observationally compatible with no usable tool, misinterpretation, or inadequate model competence; the router outcome alone cannot distinguish these. The tests verify the output category, not that the model understood the actual intention. Distinguish a planner's reported abstention from demonstrated impossibility in the offered language and from inability of the entire system. Extends R34-E, R36-B and R29-D.

### F37-05 — Invalid plan and unrecognized command can collapse into the same continuation (HIGH)

FACT: T:522–542 supplies a stand-in plan using the first registry tool and literal x for required arguments; 550–641 tests NoPlan parity, session start and GoalShape.Free, with ShowApps not entering the agent path. S:52–59 converts a Planned value rejected by isRunnable into NoPlan; S:111–116 checks nonempty and InvocationValidator. R:367–385 replays learned knowledge on NoPlan, whereas a valid Planned whose later start fails continues to the model gate without replay; R:614,686–690 treats empty readable app differently from candidate choice/unreadability. STATIC: absence of a deterministic interpretation and rejection of an existing proposal need not carry the same epistemic or disclosure implications. Under the additional premises of no successful alias/label, no replay and open model gate, a rejected local plan can cause model consultation; a failed start can bypass available learned knowledge. Not a demonstrated privacy violation: intended behavior depends on explicit fallback policy and consent. The stub does not establish correct production semantic matching or that arbitrary required argument sorts accept x. Extends R34-A, R35-E, R36-D.

### F37-06 — Interpretation confirmation and execution authorization have different subjects (HIGH)

FACT: T:658–686 expects fresh user-origin store query with CONFIRM risk to create a model-marked session; direct fake executor remains unused. T:689–726 expects a pending app pick to return Interpreted and no save. T:734–780 uses equal WEB_SEARCH literal with different assigned origins: ModelGenerated returns card/no save, SaidBy(USER) starts. R:430–460,627–636 calls needsCard and startPlanned; L:129–130 defines card via choices or modelTextGoingOut. S:84–99 persists no consents. E:101–161 revalidates, obtains checkpoint and stops awaiting consent when required. STATIC: selecting the user interpretation, accepting outgoing model text, and authorizing effect execution are separate predicates; the test does not actually run the agent and its assertion on FA cannot observe the separate ToolExecutor. Evidence for consent enforcement comes from production engine code and dedicated tests, not this router test. Model label in outcome is useful but does not alone establish durable causal provenance (S stores plan, not full interpretation). Extends R27-B, R28-C, R34-A/B and R36-A.

### F37-07 — Local conversion is not causal independence of an external effect (HIGH research significance)

FACT: T:792–825 scripts a two-step interpretation with ModelGenerated duration and readOnDevice={1:duration}; marks cause immediate start, empty readOnDevice causes card. FB:35–45 accepts scripted binding or copies proposed origins/effects, no real lookup. I:38–53 represents readOnDevice as metadata; L:111–130 delegates outgoing model text predicate; R:627–636 trusts bound act for card selection. STATIC: the test isolates the metadata branch and does not verify duration parsing, numerical correctness, external alarm dispatch or that only a numeric value leaves a host. Even when a correct local transform maps model text to a number, the number can be causally determined by the model (e.g., different model-proposed durations yield different intended timers). Lexical egress, semantic influence and authorized effect parameters must be separated. This does not show that production binder emits a false mark; actual worker and binder correspondence required. Extends F34-08 and R34-B, R31-C, R36-C.

### F37-08 — Routing test composition has bounded assurance scope (MEDIUM)

FACT: T:136–192 uses fake matcher, app repository, direct executor, model planner, binder, flags, connectivity, agent store and registry; real HandleUserCommandUseCase, IntentActionResolver, StartAgentSessionUseCase and default TemplatePlanner. T:211–214 returns NoPlan deliberately. P:46–54 recognizes only AppNotInstalled; R:367–385 receives planner output independently of model port. T:828–837 defines CountingLessons that always misses replay and returns preselected shape when learnable is called. STATIC: router tests discriminate route transitions in a mixed real/fake assembly; they are not complete production integration or model-quality tests. Learning counter fixture is not evidence of successful durable teaching. Comments about historical mutation tests (T:468–470,491,629–631) are historical claims in source, not experiments executed here. No count of test successes or experimental results claimed. Extend R29-D, R30-C/D and R35-B.

## 5. Engineering candidates (not design decisions)

- Separate local planning and model-planning ports; explicit refusal/clarification/navigation and bound proposal variants.
- Narrowly typed fallback with prior interpretation retained instead of recomputing recognition.
- Explicit distinction between raw command and extracted typed goal; reference to observed value in conditional fallback plan.
- Session start validates shape and initializes empty observations/consents; interpretation card separated from execution gate.
- Origin-sensitive disclosure decisions and explicit unresolved choices, with potential for richer causal evidence.
- Tests with scripted inputs and real route/plan constructors as focused regression oracles; supplement with production-composition and trace tests.

## 6. Scientific obligations (HYPOTHESIS, not proof or novelty claim)

R37-A — Epoch-indexed priority semantics. Model a decision as transition (u,w,e,g) -> (route,p,w',e') where g is policy/capability epoch. Distinguish semantic miss, rejected proposal, unavailable dependency, failed persistence and unresolved choice. Seek a refinement where each allowed continuation preserves effect admissibility under current g and explicitly authorized disclosure. Test local route availability under unreachable remote configuration readers and changes between sample and dispatch. Extends R36-A/D/E and R33-B. Established bases: labeled transition systems, capability security, information-flow control.

R37-B — Epistemic semantics of planner abstention. Let I(u,w,e) be admissible intents; L(o) the language of plans for offering o. A reported Declined does not entail either I is identified or no p in L(o) satisfies any i in I. Seek conditions under which sound incompleteness statements are warranted, and separate policy rejection, grammar expressivity, computational bounds and heuristic failure. Extends R34-E and R36-B. Known computability/decision theory provides foundations, originality open.

R37-C — Route-independent fallback and effect refinement. Define G_i(w) goal predicate, B(u) prior interpretation, P(u) selected plan, S(g) persisted session, D(x) dispatch, O(x) observed effect. Neither S nor D implies G_i. For fallback f after error k require explicit witness of compatibility with authorized I and admissible effect class; store-plan success is a subgoal, not necessarily original G_i. Investigate preservation of intent/effect semantics across partial progress and uncertain outcomes. Extends R27-D, R33-A/D and R36-A/C.

R37-D — Causal influence versus representation egress. For conversion n(v), absence of transmitted literal v does not imply relational independence of output/effect from v. Define dep(n(v)) relative to counterfactual alternatives and separate visible string disclosure, value disclosure, intended declassification and authority to select effect parameter. Investigate when a device-validated transformed value is within confirmed user intent, including model-proposed temporal values. Extends R34-B, R35-C and R36-C/D. Known noninterference and provenance frameworks are relevant; no independent theorem claimed.

R37-E — Test oracle adequacy across route boundaries. Define observational projection O_T of an execution trace under the harness; if two traces agree on saved session, direct fake calls and model call count but differ in actual effect/authority/egress, this oracle cannot distinguish the difference without additional assumptions. Design discriminating schedule/adapter/negative tests and a model of production correspondence. This is a proposed research criterion, not an executed experiment. Extends R29-D, R30-C/D and R33-E.

## 7. Immutable overlay and accounting

| Path | Blob SHA | Status | Interval |
|---|---|---|---|
| T (full path in section 1) | 9b11e60840f951b40a40018937954ea1ff1d0198 | TEST_SCAN / PARTIAL (retained) | Newly complete review 1–838; fetched to 840; earlier CP08 bodies 1476–1536,1722–1767 |

| Category | CP36 | Delta | CP37 |
|---|---:|---:|---:|
| CODE_PASS | 561 | 0 | 561 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 567 | 0 | 567 (60.64%) |
| Partial | 1 | 0 | 1 (0.11%) |
| Unexamined | 367 | 0 | 367 (39.25%) |
| Total | 935 | 0 | 935 |

Eight findings, five research obligations. Line coverage is not file completion or proof coverage. CP08 reports 2832 split lines; 945 distinct line positions in union of complete CP37 interval and earlier CP08 body intervals, including comments/blanks in those ranges. EOF and full dependency correspondence remain pending.

## 8. Continuation and limitations

CP38: resume at 839, beginning next learning-card tests; extend sequentially in bounded complete-body intervals, recheck CP08 intervals when reached for coherent end-to-end coverage. Do not promote until all executable bodies/fixtures through EOF inspected. Then process remaining 367 unexamined files. No AR0.2, design approval or implementation. Prior history recovered by scope and finding summaries, not full independent re-audit; no compilation, runtime, network or formal proof. Significance is research priority, not verified security incident severity. CP37 chosen as bounded first segment due to file size and cross-check cost. Recommend continuing CP38 in this chat if context permits; new chat after the next segment if necessary.

## 9. Integrity protocol

Create one new document at exact parent tree, compare candidate and parent (single added path), check sole parent, register and current ref, then advance non-force with expected parent; verify actual ref, compare and register afterwards. No source, prior docs, tests or resources edited. Published SHA and checks reported externally.
