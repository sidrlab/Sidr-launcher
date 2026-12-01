# AR0.1 — checkpoint 39: fallback equivalence, channel-scoped privacy and learning reachability (part 3)

## 1. Provenance and scope

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; research parent 41cf346b6b3d929388152d95581ae33214ea02fc, tree 9522b551959214530a699f834c6bcf8ab20d456f; branch compare identical at entry. Immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f, independently counted 935 inventory entries. README and AR0 README recovered; CP37–38 read, CP27–36 finding/research headings and obligations recovered. CP01–26 inherited via CP37's recovery/accounting; attempted direct batch exceeded connector call limit, not an independent recertification. No prior pass re-counted.

Primary T = domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/router/RouteCommandUseCaseTest.kt, blob 9b11e60840f951b40a40018937954ea1ff1d0198 (150214 inventory bytes). Fetched 1720–1920,1921–2110,2111–2300,2301–2490; contiguous complete review 1720–2379, rechecking CP08 1722–1767. Read ahead into aliases but reserve 2380 onward for coherent CP40; no promotion. Revalidated bridge fixture 1650–1690. No tests executed.

## 2. Pinned source cross-references

D = domain/src/commonMain/kotlin/com/sidr/launcher/domain/; A = data/repository/src/main/java/com/sidr/launcher/data/repository/. All intervals are source at pinned SHA, not HEAD; supporting reads do not create new file dispositions.

| Key | Path | Blob SHA | Intervals |
|---|---|---|---|
| R | D/ai/router/RouteCommandUseCase.kt | e8d441bed4fafbcef7f1ac946946fb711bcb3338 | 307–545,558–703 |
| H | D/intent/HandleUserCommandUseCase.kt | 66c8a5fcfc618aad9ef2424ee0567f0ee9a0ca6d | 65–253 |
| U | D/intent/UrlDetector.kt | 7fc94082010f83f4e5d82f05e754cb801b4ba211 | 1–131 |
| B | D/ai/bridge/BridgeModelPlanner.kt | 1680ee52dd37993ceda5d5f692aafa8aa85f867b | 36–74 |
| I | D/ai/bridge/Interpretation.kt | 6ac46492a25ea3ab4acca108a12830b0992e3829 | 150–199 |
| L | D/memory/plan/LearnedPlans.kt | 2768c93ac976b7a0128c213ae3bde38e0dcd7bc5 | 107–130 |
| E | D/agent/AgentExecutor.kt | b123c95ef02cd5c5111f9335cede5043beec70da | 101–161,328–359 |
| W | A/agent/SystemIntentToolWorker.kt | 429acfaeef02c2c24bce5eec85ff1a3f76ac3c77 | 36–94 |
| C | A/agent/SystemIntentToolSource.kt | 47348b3dc628c960aec65095f056b6e48ce754f7 | 48–86,95–113 |
| X | A/intent/AndroidActionExecutor.kt | 60f73b11bfab1ce829db37ac81a939aa54e6059b | 40–115 |

## 3. Findings

### F39-01 — Model-channel silence is not global non-disclosure (HIGH)

FACT: T:1722–1760 asserts equal OpenSearchAction, Executed, zero counted model calls and empty scripted bridge requests under local-only, missing provider, offline individually. Unlike pure planner stubs, T:1667–1683 wraps real BridgeModelPlanner over FakeBridgeTransport. H:143–145 yields only when allowed, H:234–253 directly executes search. X:68–79,105–115 constructs encoded query URL from current provider template and hands it to ACTION_VIEW. STATIC: a successful direct action can transfer the query to another app even in local-only; external network transmission depends on recipient behavior/connectivity. Zero bridge requests is evidence about that port, not the browser, store, logs or all channels; the fake cannot observe host dispatch. No actual traffic or defect reproduced. Extends F32-07, F36-06, F37-01.

### F39-02 — Equality of fallback outcome is a weak observational equivalence (HIGH)

FACT: T:1768–1820 checks all ModelUnavailableReason entries, Declined and three binding failure classes with same search action, one match and model consultation per command; T:2059–2095,2123–2155 checks store-plan goal and invocations on fallback. R:474–499,520–528 uses yielded fallback without repeating matching; H:68–72 resolves the retained intent later. B:44–64 can send two requests on invalid/unreadable reply. STATIC: under reachable model and no earlier successful local route, the same final action can follow either no model request or model request(s), delay, failed interpretation and a later resolution/dispatch; equal Kotlin outcomes do not imply equal external trace, authority epoch, cost or confidentiality. Tests use fixed stubs and assert one matcher invocation, not one real request, durable history event or exactly-once external effect. The fallback uses retained intent, not a frozen resolved effect. Extends F37-03, R33-E, R36-E. No equivalence claim about a changing world.

### F39-03 — Lexical exclusion is not a route-invariant safety predicate (HIGH)

FACT: T:1829–1913 scripts confident search/missing app with a homograph, punctuation or adjacent words and model answers that would change route; expects no model invocation. T:1921–1939 controls with safe ASCII address, three model calls. H:200–204 splits on whitespace, strips ADDRESS_WRAPPING and matches only SearchFallback. U:45–69,83–105 returns None for non-matching scheme/shape including TLD failing ASCII regex (114); H:191–198 explicitly documents limitations. STATIC: an undecided utterance or a domain-shaped token that fails TLD shape rather than classifying as SearchFallback is outside this exclusion; e.g. a Cyrillic letter in final TLD causes None, provided the extracted token reaches classify unchanged. This is a scoped classifier result, not evidence of actual navigation or a new discovered vulnerability. W:54–62 delegates open_url to UrlSort.normalized, not UrlDetector; X:82–87 does not recheck host. The engine risk checkpoint remains separate. Tests script matcher and do not establish production recognition completeness; withholding a model also does not mean withholding browser query (F39-01). Extends R31-D, R36-A/C/D. Need distinguish recognition refusal from authorization prohibition; do not claim a universal URL-security theorem.

### F39-04 — A local binding can preserve model causal dependence while eliminating verbatim transfer (HIGH)

FACT: T:2001–2051 asserts bound query Claude origin ModelGenerated, package Ours, appWords points to query; starts model-marked session without interpretation card. T:2188–2218 with different scripted binding (no appWords) yields card; T:2230–2269 sets app_label as model words, package Ours, then executes real domain RunAgentSessionUseCase/AgentExecutor with FakeToolExecutor; expects AwaitingConsent, zero invocations, exactly RISK_LEVEL + DURABLE_EFFECT trace, both package and label in step. L:111–130 defines exemption and needsCard; R:627–636 starts validated plan; E:120–161,328–359 gates effect. C:48–86, W:54–62,74–79 and X:51–65 show launch pin and query have separate roles. STATIC: provenance label Ours means locally produced package, not independence from model selection; the target can depend on the model's proposed name even when no literal name is transferred to host launch API. Neither binding fake nor asserted consent trace proves the production binder, authentic UI rendering, current target identity at dispatch or authorization after consent. Useful positive evidence of gate separation for the fixture; not a live uninstall. Extends F34-08, F37-06, F38-03/09.

### F39-05 — Epistemically different failures can map to the same visible claim (HIGH)

FACT: T:2104–2119 expects ValueNotUnderstood(model word) vs Generic failure for a claimed target, whereas yielded search/missing-app restores original intent for all three failures. T:2277–2294 collapses Declined, all Unavailable reasons and NotFound to NoAppFound(user word), no saved session; T:2301–2311 preserves candidate pick and no model call; T:2364–2379 also gives same NoAppFound when model unavailable at entry. R:379–380,495–528,614,686–690 implements distinct precedence; I:194–199 separates typed binding errors. STATIC: given initial readable empty target observation, final NoAppFound can conceal materially different model evidence (abstained, failed, alternative absent) and differing disclosure history; none establishes a complete search of intended referents. NotFound of model alternative and unavailability of model are not logically equivalent. User-word restoration is useful, but public diagnostic equivalence does not imply internal evidence equivalence. Need a truth-preserving abstraction and independently preserved causal diagnostics. Extends R34-D, R36-D, R38-B.

### F39-06 — Acquisition rules depend on future replay reachability (HIGH research significance)

FACT: T:2321–2336 and 2345–2360 compare same proposed interpretation with pick required, claimed target or missing-app yield versus undecided route: first has null learnable, second nonnull. R:337,355–385,448–459,655–671: replay occurs only under NoPlan in undecided branch; lesson eligibility excludes claimed and yielded missing app and demands needsCard. STATIC: the implementation suppresses potentially learned interpretations based on current branch structure, not their intrinsic validity. With fixed missing-app classification and closed model gate, replay unreachable; with open gate and yielded missing app, replay may be reached if NoPlan, so unconditional exclusion is conservative rather than necessary for all states. Changes of vocabulary/observations can change reachability; the tests establish lesson candidate presence, not actual acquisition, pinning or eventual replay. This is a concrete instance of reachability-conditioned knowledge admission, extending F38-01/07, R35-E, R38-C/D. No theorem of completeness or novelty asserted.

### F39-07 — Availability of a fallback does not guarantee preservation of the original goal (HIGH)

FACT: T:1956–1965 asserts OpenAssistant rather than browser execution for model ToAssistant; T:1994–1998,2059–2095 checks store plan in user's words, including FromStep(0,resolved_query). R:465–467 returns navigation/question/clarification directly, not fallback; R:538–545 starts store goal or returns message. W:74–89 maps resolved query and missing-app observation; X:90–115 hands off to store/browser and maps accepted dispatch to success. STATIC: the same utterance can select answer request, external search, launch or store session depending on interpretation and current route. Equality of stored user wording is not equality of goal semantics, and store handoff is not installation/launch. Prior CP37 goal/session distinctions apply; no proof that each alternative is a refinement of intended goal. Extends R27-D, R36-B, R37-C, R38-E.

## 4. Engineering candidates (not architecture decisions)

- Count model entry and transport requests independently; record channel-specific egress.
- Retain yielded structured intent for single recognition and user-origin fallback; separate recognized intent from effect identity and authorization.
- Pair safety-negative tests with positive controls; use actual matcher and platform boundary in subsequent tests.
- Separate local transformation provenance from upstream causal dependence, and interpretation gate from current effect consent.
- Preserve typed errors internally even where public fallback is intentionally equal.
- Paired learning tests conditioned on route reachability; explicit compatibility across changing vocabulary and world observations.

## 5. Scientific obligations (HYPOTHESIS)

R39-A — Multi-channel observational refinement. Let trace h include model requests M, host handoffs H, authorization A, external effect E, observation O and resource vector C. Let pi_out(h) project final outcome and pi_ch(h) project disclosure per recipient. Define equivalence h ~_J h' iff every declared projection in J agrees. Determine minimal J and conditions under which fallback preserves intended action, authority and allowed disclosure, rather than only pi_out. Paired histories with equal final action and unequal model-request projection distinguish weak from strong parity. Extend R31-C, R36-D/E, R37-E. Known basis: trace semantics and observational equivalence.

R39-B — Causal provenance under binding. For model output m, world w, target t=B(w,m), distinguish syntactic origin orig(t), causal dependency dep(t), and authorization Auth(t,e). Local construction does not erase m from dep(t) when changing m with w fixed can change selected t. Seek a compositional evidence calculus for data and control dependencies and explicit conditions for declassification; no implication from dep to Auth. Extend R34-B, R37-C and R38-D. Known basis: information flow, provenance, capability security.

R39-C — Reachability-conditioned acquisition and conservative extension. Define Reach_K(u,w,V,g) as reachability of replay in the router before fresh model invocation, K learned knowledge, V current vocabulary, g policy state. Let Eligible(c) be evidence-valid candidate admission. Separate Eligible from existence of admissible future states where Reach_K holds, and from preservation for all states in a declared replay domain. Seek exact conditions for V -> V' to preserve reachable learned interpretations modulo intent equivalence and current authority. Route exclusion is a policy choice, not a necessary epistemic axiom. Connection to LSM Research: compare this operational preservation problem with conservative extension/expressivity/knowability, without asserting their equivalence or modifying that project. Extend R38-C, R35-E.

R39-D — Failure abstraction with evidence semantics. Let K(h) be supported propositions and q(h) public outcome. Require each asserted proposition of q(h) to be supported by K(h); when q(h)=q(h') but K differs, preserve necessary diagnostics at a declared observer rather than infer equal knowledge. Define failure taxonomy across model availability, binding, and world observation; investigate appropriate abstraction/refinement and policy-dependent disclosure. Extend R38-B, R34-D and R37-A.

R39-E — Intent-preserving alternative actions. Given intent relation I(u,w,e), define admissible fallback f as a plan whose possible effects satisfy a specified goal refinement or explicit user-authorized alternative, and whose authority/disclosure is current. A browser query, an assistant question and a store search need not be equivalent under this relation. Study partial satisfaction and honest outcome claims with unknown host effects. Extend R36-B, R37-C and R38-E.

No FORMAL or EXPERIMENT results, no independent literature/novelty determination. These formulations are prospective research, not established SidrOS theorems.

## 6. Immutable overlay and accounting

T: TEST_SCAN / PARTIAL retained. CP37 1–838, CP38 839–1719, CP39 1720–2379. Earlier CP08 ranges 1476–1536 and 1722–1767 now both revalidated. Contiguous 2379/2832 reported split-line positions (~84.00%, includes comments/blanks). Remaining 453 reported positions 2380–2832; verify actual EOF rather than rely on count. Read-ahead not counted.

| Category | CP38 | Delta | CP39 |
|---|---:|---:|---:|
| CODE_PASS | 561 | 0 | 561 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 567 | 0 | 567 (60.64%) |
| Partial | 1 | 0 | 1 (0.11%) |
| Unexamined | 367 | 0 | 367 (39.25%) |
| Total | 935 | 0 | 935 |

Seven findings, five research obligations. No new complete file; no duplicate counting.

## 7. Next and limitations

CP40 begins 2380, alias/label precedence, model notification and remaining fixture/tests through verified EOF. Compare production alias/label selection, current world observation and learning semantics, then promote only if whole executable file accounted for. Remaining 367 unexamined files unchanged. Selected 2379 as coherent completed test boundary before alias block. Recommend continue CP40 in current chat if sufficient context; new chat before wider remaining-file traversal if necessary. No AR0.2, design or implementation.

Tests were read, not run. No device/provider/network experiments, compilation, or formal proofs. Cross-reference source inspection is targeted; no claim of complete production runtime correspondence, vulnerability exploitation or new theorem. Earlier CP01–26 direct batch was limited; inherited coverage retained. Significance denotes research priority.

## 8. Integrity protocol

Prepare single added file on exact parent tree; compare candidate with parent and verify parent, register, checkpoint content, live ref. Non-force update with expected parent; verify ref, compare, register and checkpoint after publication. No prior document, code, test, build or artifact edited. Published SHA reported externally.
