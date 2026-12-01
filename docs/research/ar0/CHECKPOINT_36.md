# AR0.1 — checkpoint 36: intent semantics and direct action execution

## 1. Provenance and scope

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 26c2127e84b022f4034839c9868cd6f5760994d8, tree bda7a808d234cc6ee61dfdf6aa3e0f4fb6546145. Branch SidrOS identical to parent at entry. SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f; 935 entries. CP08 TEST_SCAN and CP32–35 partial queue establish two outstanding promotions, both matching exact inventory SHA. All executable bodies of IntentActionResolverTest and HandleUserCommandUseCaseTest inspected in bounded ranges. Revisited resolver, handle/execute use cases, confidence policy, matcher, URL detector, second-goal recognizer, normalization, fake matcher/executor, Android executor and usage decorator, selected router branches. No recount. Earlier totals inherited, not exhaustive independent recertification. FACT = pinned source/assertion; STATIC = inference; HYPOTHESIS = research obligation. No EXPERIMENT or FORMAL results in this checkpoint.

## 2. Reconstructed dual execution semantics

HandleUserCommandUseCase normalizes input, calls matcher, pre-resolves confident launch, optionally downgrades missing-app compound commands, schedules history recording, branches on confidence, optionally yields search/missing-app to model routing, otherwise dispatches four direct ExecutableAction variants or returns typed navigation/confirmation/message. Explicit LauncherAction uses ExecuteActionUseCase and the same resolver/executor interfaces without matcher confidence. Agent plans instead use BridgeValidator/binding/InvocationValidator/AgentExecutor and per-step authority gates. Android direct executor dispatches platform intents; its Success represents normal synchronous return, not verified goal achievement. This is observed multi-path architecture, not a single proven universal reference monitor.

## 3. Findings

### F36-01 — Recognition confidence is neither calibrated probability nor authorization

FACT: HandleUserCommandUseCaseTest.kt:61–111 expects launch/search/URL/store dispatch at 0.90 and launch at 0.85; 128–162 checks 0.60/0.50 suggestion, 0.30 LowConfidence, 0.10 Unknown; 166–172 blank input bypasses matcher. IntentConfidencePolicy.kt:7–14 performs numeric comparisons. IntentCandidate.kt:3–7 has no numeric validity invariant. FakeIntentMatcher.kt:30–35 returns authored intent/confidence without interpreting input. RuleBasedIntentMatcher.kt:108–120,143–148,183–188 produces fixed scores for recognized shapes. HandleUserCommandUseCase.kt:93–128 trusts best candidate after limited launch correction. STATIC: these tests establish intended dispatch thresholds for scripted classification, not probability calibration or semantic truth. Values outside [0,1] are not rejected by the score type itself; e.g. positive infinity satisfies the auto threshold, NaN makes both comparisons false and reaches Suggest. These are conditional interface cases, not evidence of production matcher emitting such values. Recognition, semantic validity and effect authorization are distinct obligations. Extend F05-02, R34-A and R35-A.

### F36-02 — Direct action authority requires its own refinement contract

FACT: HandleUserCommandUseCase.kt:234–253 calls ActionExecutor directly for launch/search/URL/store; ExecuteActionUseCase.kt:26–67 also resolves and dispatches explicit actions without this confidence gate. HandleUserCommandUseCaseTest.kt:76–105,507–553 explicitly expects direct URL/store and launch dispatch with and without yield. CP08 and CP34/35 establish agent path's additional validation and consent boundaries. STATIC: neither direct path in isolation implements AgentExecutor's step checkpoint or journal. A direct user gesture and model proposal may intentionally demand different approval evidence; the scientific requirement is equivalent protection for equivalent authority/effect classes, not identical UI or forced extra consent. Need complete caller/path analysis and trusted input provenance. No demonstrated unauthorized dispatch or runtime bypass. Extend R30-A, R33-B, R34-A.

### F36-03 — Binding a target and executing that exact target are different predicates

FACT: IntentActionResolverTest.kt:41–47,166–188 verifies activityName propagation and pinned package identity, with no label fallback when pinned package absent. IntentActionResolver.kt:83–105 selects installed snapshot and pinned package; 140–145 preserves activity in LaunchAppAction. AndroidActionExecutor.kt:51–65 calls getLaunchIntentForPackage(action.packageName), not the supplied activityName, then startActivity. STATIC: the resolver test cannot establish exact activity-level execution; if the selected activity differs from the package's default launch intent, the actual recipient can differ at activity granularity. This refines F09-02; not an assertion that package-default behavior is unintended. Inventory snapshot and execution may also differ after removal/reinstall or profile changes; package identity alone is not version/signature/user-profile identity. Need declared target granularity and dispatch evidence. Extend R31-B, R33-B/E.

### F36-04 — Alias precedence is epistemically dependent on memory availability

FACT: IntentActionResolver.kt:109–138 prioritizes live exact stored alias, folded exact alias, then edge alias plus other labels, then labels (exact launch; edge confirmation). 148–167 treats failed find as null and catches noncancellation exception from alias observation as empty. IntentActionResolverTest.kt:241–285 checks alias, removed app, priority over exact label and edge alias launch; 292–308 checks collision with edge or exact competing label; 315–322 expects label launch when alias store unreadable. STATIC: compare two states with same label target B and intended alias to installed A, one readable and one failed on both alias reads. The first can launch A, second B. This is intended availability fallback at the tested boundary, but memory failure is not proof of no alias. The authored test of unreadable empty fake store does not assert the stronger case of an existing conflicting alias hidden by failure. Distinguish unknown mapping from absent mapping, consider policy-dependent abstention for irreversible actions. No observed production wrong launch. Extend R31-D, R35-E, F09-08.

### F36-05 — World-dependent recognition changes the interpretation of identical command bytes

FACT: HandleUserCommandUseCase.kt:101–109,215–225 downgrades to 0.30 only when launch resolution returns NoAppFound and SecondGoal.carriedBy; SecondGoal.kt:89–97 uses immediate conjunction/verb neighbors. HandleUserCommandUseCaseTest.kt:379–416 contrasts missing compound target, missing brand variant, and installed app named Pack and Send; 423–433 expects downgraded history score. RuleBasedIntentMatcher.kt:88–120,132–156,166–188 handles launch, install and search differently; search independently lowers confidence on SecondGoal. STATIC: the same utterance can be treated as app name when installed and as compound request when missing. This context sensitivity can be useful but an installed label is not proof that the user intended it rather than multiple actions. Installation branch does not invoke this second-goal heuristic, and adjacency rules cannot resolve all clauses/negation/quotation. Define competing intent interpretations and context as evidence, not authority. Extend R32-E, R34-A and R35-A.

### F36-06 — Address fallback is a route policy, not a general URL-safety or non-egress guarantee

FACT: HandleUserCommandUseCase.kt:143–158 suppresses yield on carriesUnsafeAddress; 200–204 checks whitespace-separated tokens, trims finite wrapping punctuation, and accepts only SearchFallback classification. UrlDetector.kt:45–105 distinguishes None, Url and SearchFallback by limited scheme/authority/TLD/query rules. HandleUserCommandUseCaseTest.kt:562–636 checks mixed-script, punycode, unknown bare TLD, query and punctuation cases, with fake matcher and executor; 644–665 asserts recognized safe-address verb commands yield. AndroidActionExecutor.kt:68–87,105–114 URL-encodes search query and hands off configured URI via ACTION_VIEW. STATIC: the suppression is conditional on recognizer output, not a proof about all URL syntax, parser agreement or website trust. None is not certified safe; an address classified SearchFallback can still be transmitted to a search recipient by another app. The tests verify no yield and the chosen action, not network traffic or browser behavior. Separate model disclosure from downstream search egress, and distinguish semantic suspicion from URL grammar. Extend F08-01, R31-A/C and R34-D.

### F36-07 — Normalized recognition representation can change effect payload

FACT: CommandNormalizer.kt:13–14 trims, collapses whitespace and lowercases whole input. HandleUserCommandUseCase.kt:89–94 passes that to matcher. RuleBasedIntentMatcher.kt:108–114,172–188,220–229 derives URL/search payloads from normalized input. IntentActionResolver.kt:60–75 forwards these values; AndroidActionExecutor.kt:82–87 forwards URL to viewUrl. IntentActionResolverTest.kt:145–149 checks a lowercase fixture URL; HandleUserCommandUseCaseTest.kt:85–94 supplies lowercase URL directly through fake matcher. STATIC: in the actual composed source path, 'open https://example.com/FileA' becomes 'open https://example.com/filea'; if the origin server distinguishes path case, dispatch can refer to a different resource. No HTTP request, device test or actual server behavior asserted. This closes the source-level propagation question in F05-03 for direct commands, not all ingress routes. Keep raw payload and normalized recognition view separate, with explicit transformation provenance. Extend R35-C and R34-B.

### F36-08 — Deferred execution lacks a self-contained freshness or exactly-once witness

FACT: FastPathAnswer.kt:12–35 carries Search(intent) or MissingApp(message), with no event ID/epoch. HandleUserCommandUseCase.kt:68–72 runYielded resolves and dispatches its supplied Search without matcher or history. Test 441–465 verifies yield versus immediate dispatch; 471–503 verifies recorded confidence and that a fabricated Search passed directly to runYielded creates no history row; 675–705 tests missing-app and compound cases. RouteCommandUseCase.kt:307–320 samples model gates once and 495–500,520–528 selects fallback. STATIC: yield token at this interface is a value, not a consumed capability; repeating runYielded with same value can invoke executor again, and the history test does not prove prior recognition exists. Caller may ensure single use and ownership, not established by this unit test. Policy changes between initial sampling and fallback require a defined validity interval; no actual duplicate or stale effect reproduced. Extend R28-A, R33-A/B and R34-A.

### F36-09 — History of recognition is not an authoritative audit trail of execution

FACT: HandleUserCommandUseCase.kt:115 launches record before branching; 264–283 reads history flag later, records normalized text/type/confidence and now(), ignores noncancellation failures. 311–321 maps OpenUrl/PlayStoreSearch to SEARCH. Tests 263–371 exercise fixed time, suggestion, failure/throw, null repository, enabled/disabled and throwing flag read. The test titled 'suggest and low-confidence matches' at 280–289 actually exercises only medium-confidence Suggest. 732–744 records attempted row even when scripted result is failure. STATIC: a recognition record may exist without dispatch, and a successful dispatch may have no row. Timestamp and flag refer to asynchronous record time, not necessarily original command/gesture time; later enable/disable may affect queued work. Need separate recognition telemetry and reliable effect/authority audit, plus explicit retention epoch semantics. No actual DB timing/privacy incident demonstrated. Extend F05-05, R28-C, R35-B.

### F36-10 — A successful direct result can conceal distinct downstream effects

FACT: HandleUserCommandUseCaseTest.kt:61–124 checks Executed and scripted failure, 102–117 of resolver test preserves WEB/APP/LOCAL target in action. FakeActionExecutor.kt:15–24 defaults to Success and merely appends action. AndroidActionExecutor.kt:68–71 returns Unsupported for non-WEB search, 90–114 may dispatch market intent or HTTPS fallback; launch success is normal return. UsageRecordingActionExecutor.kt:30–46 records successful package launch after dispatch, can rethrow cancellation while recording. STATIC: one generic Executed outcome does not identify recipient, actual resource, completion or whether an app launch was followed by recording failure/cancellation. Fake acceptance of a typed action cannot certify host support. Define host acknowledgement and effect evidence separate from intent satisfaction; model exception/cancellation after dispatch. Extend F09-02, R33-A/C and R34-C.

## 4. Engineering candidates

- Explicit typed recognition/resolve/execute outcomes; conservative distinction between missing inventory and technical failure.
- Preserve explicit pinned target rather than silently substituting same-label app; expose target identity granularity.
- Exact/edge distinction and competing-candidate confirmation; alias priority is useful when evidence is available.
- Deferred search representation and fallback without duplicate recognition logging; add causal ownership research.
- Separation of model reachability, deterministic resolution and explicit direct user actions.
- Structured recognition telemetry and safe typed failure vocabulary, not a substitute for effect audit.
- No architectural or implementation decision adopted.

## 5. Scientific obligations

R36-A — Path-independent authority semantics. Let direct, symbolic replay and model-proposed routes produce effects in the same semantic effect algebra. For each dispatch x require a route-specific evidence witness e satisfying common effect-class policy A(x,w,e). Equivalence of effect rights does not require identical UI. Define trusted gesture, actor, invocation digest, scope, freshness and target identity; prove mediation over direct and agent call graphs. Extend R30-A, R33-B and R34-A. Reference-monitor/capability theory is established; originality open.

R36-B — Context-indexed intent identification. Let I(u,w,e) be admissible interpretations of utterance u given observable world w and user evidence e. Recognition score c is not itself membership in I or authorization. Characterize when alias/label installation state narrows hypotheses and when missing observation leaves I unresolved; measure selective classification with abstention and distinguish name/compound ambiguity. Compare known linguistic disambiguation, calibration and decision theory. Extend R31-D, R34-A and R35-A.

R36-C — Representation-preserving recognition and target refinement. For raw input u, normalization n(u), extracted payload v and effect x, require an explicit relation preserving semantic identity of opaque values, not equality of normalized strings alone. For target identity granularity G (package/activity/profile/version), require a host witness linking binding to recipient at G, or label dispatch as weaker evidence. Investigate cross-route and cross-host refinement. Extend R34-B/C and R35-C/E.

R36-D — Epistemic semantics of fallback and privacy channels. Model observation result as Present/Absent/Unknown/Failure; define which fallback changes are allowed for each effect risk and authority scope. Distinguish model request, browser handoff, store dispatch and durable telemetry as separate channels with policies and explicit declassification. For an observer over full trace, investigate conditional noninterference, not simply absence of model call. Extend R31-A/C, R34-D and R35-D.

R36-E — Causal lifecycle of recognition and deferred effects. Let g be unique operation identity, R(g) recognition, Y(g) yield, D(g) dispatch, O(g) effect observation, H(g) history commit. Seek single-use/freshness invariants at relevant dispatch boundaries and a trace relation between telemetry and execution. H(g) does not imply D(g) or O(g); absence of H does not prove absence of D. Define policy epoch for queued writes and current fallback authority. Extend R28-A/C, R33-A/B/E and R35-B. No formal proof or novelty claim.

## 6. Immutable per-file overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/intent/IntentActionResolverTest.kt` | `1039b2d24030b10be279c67908afb03c0ce6afea` | CODE_PASS (promotion CP08 TEST_SCAN) | 1–334 full text including terminal empty line; resolver, identity, aliases and ambiguity |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/intent/HandleUserCommandUseCaseTest.kt` | `b591c12e3d77fc0e71554289832aa7f346b353a0` | CODE_PASS (promotion CP08 TEST_SCAN) | 1–260,261–510,511–761; terminal empty line 762 omitted by range API; all executable bodies |

1096 source split lines including terminal empty lines per CP08 count. No recount of revisited files. CODE_PASS is inspection, not test execution.

## 7. Accounting

| Category | CP35 | Delta | CP36 |
|---|---:|---:|---:|
| CODE_PASS | 559 | +2 | 561 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 565 | +2 | 567 (60.64%) |
| Partial only | 3 | -2 | 1 (0.11%) |
| Unexamined | 367 | 0 | 367 (39.25%) |
| Total | 935 | 0 | 935 |

Ten findings and five research obligations. Sole remaining partial: domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/router/RouteCommandUseCaseTest.kt, blob 9b11e60840f951b40a40018937954ea1ff1d0198, 150214 inventory bytes, CP08 TEST_SCAN.

## 8. Next and limitations

CP37: begin large RouteCommandUseCaseTest with bounded full-body ranges, record each covered interval and exact blob SHA; promote only after union covers full executable text. Prior CP08 scan not a substitute for complete range review. Focus route precedence, model gating/fallback, deterministic planner/replay, consent, provenance and state changes; split into multiple checkpoints if necessary. Then 367 unexamined files, host adapters, build/development tooling, resources and artifacts. Recommend fresh chat before CP37 due to large source and accumulated context. No Kotlin tests, host/network calls, builds, formal proof or new experiments. Static conditional examples and caller-dependent schedules are not reproduced failures. Significance assigned relative to research goal, not confirmed security severity. AR0.1 OPEN; AR0.2 requires owner approval.

## 9. Integrity

Only add CHECKPOINT_36.md to exact parent tree. Check candidate has one parent, one added path, unchanged register and expected branch head; update non-force with expected SHA, then verify new head, diff and register. No source, tests, builds, resources or previous research changes. Actual published SHA reported externally.
