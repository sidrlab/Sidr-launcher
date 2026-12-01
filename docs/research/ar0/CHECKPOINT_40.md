# AR0.1 — checkpoint 40: precedence of explicit knowledge, world-dependent recognition and causal observation (part 4; router test closure)

## 1. Provenance and scope

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 913e7e099ea89aeb2e2b5e7922e8d76702d2d8c9, tree eaf2498f8896b605cb9afed23173409515df032d; SidrOS identical at entry. Immutable register 708151990a65855e8093094fe9f07be4ed46020f, 935 entries independently counted. Continue CP39 in same session; CP27–39 context and prior coverage inherited, not independently recertified.

T = domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/router/RouteCommandUseCaseTest.kt, blob 9b11e60840f951b40a40018937954ea1ff1d0198, 150214 inventory bytes. Fetched 2380–2535,2536–2685,2686–2850 (last actual nonempty line 2831, class closing brace). Full UTF-8 fetch returned same SHA, 2832 newline-split positions including terminal empty position 2832, and 94 lines declaring @Test (counted textually, not executed test count). Complete contiguous review 2380–EOF; CP37 1–838, CP38 839–1719, CP39 1720–2379. Prior CP08 partial intervals revalidated by CP38/39. Read T:75–215 again for wiring. No test run, compilation, device or provider invocation. CODE_PASS means inspected executable source, not successful tests or semantic proof.

## 2. Pinned cross-reference index

D = domain/src/commonMain/kotlin/com/sidr/launcher/domain/; A = data/repository/src/main/java/com/sidr/launcher/data/repository/; F = feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/; C = core/testing/src/main/java/com/sidr/launcher/core/testing/.

| Key | Path | Blob SHA | Intervals |
|---|---|---|---|
| R | D/ai/router/RouteCommandUseCase.kt | e8d441bed4fafbcef7f1ac946946fb711bcb3338 | 307–419,558–608 |
| N | D/intent/CommandNormalizer.kt | c8cd0a745cc88fd8cdb1051400ca47bccebc99f7 | 1–15 |
| I | D/intent/IntentActionResolver.kt | fe669c376bdbeb74e385d61223a28fd3b43a71a9 | 60–178 |
| M | D/text/AppNameMatcher.kt | d5c9e183b18ff107f85fd57a8899b255fb5aeed2 | 61–154 |
| S | D/agent/StartAgentSessionUseCase.kt | 52d8e5c647f13b92698fb74e611d0be7921eb552 | 60–118 |
| Q | D/ai/router/ModelAskedSignal.kt | 7009f07c90d0988d48513bbf7a213fa18a4d12cb | 21–30 |
| B | D/ai/bridge/BridgeModelPlanner.kt | 1680ee52dd37993ceda5d5f692aafa8aa85f867b | 36–74 |
| P | A/agent/AppTargetResolver.kt | 0741a9ae21d4c9be34dd7424fd7305096a89ea6e | 108–164,177–190,209–277 |
| DB | A/db/AliasStoreImpl.kt | 34a87768ea13bdfeb8a7a5cfc3abe1f5864b3e3a | 23–59 |
| AP | A/InstalledAppsRepositoryImpl.kt | 73ca05f30b9ad28edd87c8247e887f56afd54a78 | 22–54 |
| FA | C/FakeAliasStore.kt | d51c2a8dd2276ae94de3c1f7a0496b149a815e4c | 10–33 |
| UI | F/LauncherCommandSession.kt | c59081d9609654d08aa92a4494a0b47e858b8899 | 207–270,417–505 |
| EV | F/ModelAskedEvents.kt | 6c546279525484db11822ef73c3f619c5b4f5982 | 24–35 |
| DI | app/src/main/java/com/sidr/launcher/di/BridgeProvidesModule.kt | aa6501e14dab1a2a2955392aec796db7bf41081c | 90–176 |

All supporting reads are targeted cross-checks, not new file dispositions.

## 3. Findings

### F40-01 — Priority of explicit user knowledge is conditional rather than absolute (HIGH)

FACT: T:2414–2429 asserts same pinned launch for bare alias online/local-only; 2458–2467 reserves decided Help over an alias; 2475–2514 puts alias ahead of a scripted tool; 2561–2573 excludes even a whole-command alias when search yielded. T:2649–2658,2679–2717 similarly puts decided FastPath over label, and label over scripted tool. R:337,355–385,558–608 implements these priorities; aliases then exact single label only in undecided, nonyielded branch. STATIC: explicit naming does not universally override built-in language; a new higher-priority recognition or changed classification can suppress a stored alias without editing it. Conversely installing an app with a uniquely matching label can suppress a previously available tool. The tests script matcher and tool planner, not production vocabulary reachability. Extends R38-C/R39-C from learned procedures to explicit declarative naming and ambient observations.

### F40-02 — Availability of private knowledge can affect external observables without transmitting its contents (HIGH)

FACT: T:2522–2532 asserts no fake bridge request when alias resolves; T:2438–2451 with stale alias target expects one model invocation online and none local-only; T:2725–2741 changes installed list under same command, with real bridge over scripted transport: absent label triggers one model entry and nonempty request list, present label none. R:558–582 and 388–419 selects path from private observations; B:44–61 includes command in request. STATIC: under same command, open model gate, no alias/other successful local route and differing private label observations, the model-channel request-presence projection can differ. A recipient with suitable command/operation knowledge could infer information from this observable; no claim recipient actually has such auxiliary knowledge or observed leakage. Payload allow-list alone does not prove noninterference; intentional local-first routing may require explicit declassification/scope. Positive control is strong at this seam, but fake transport asserts presence rather than actual wire behavior. Extends R31-A/C, R39-A.

### F40-03 — Lookup failure, stale knowledge, ambiguity and failed session start share a continuation (HIGH)

FACT: R:558–565 returns null for missing app repository, alias read failure/absence, unsupported target, unreadable app list and stale package; 576–608 returns null for nonunique/nonexact label or unsuccessful session start. DB:23–30 distinguishes read failure from absence at store boundary; DB:55–58 collapses observeAll upstream errors to empty list; FA:16–32 supports find failure but T:2438–2451 only checks stale alias; T:2618–2645 checks duplicate label and word form. P:215–234 preserves find failure as Unavailable, unlike bare launch. STATIC: if a local alias or label start fails, route can try another interpretation, and under open gate with no further local result can consult model. This conflates inability to observe/persist with inability to interpret. An alias may exist and be applicable even though its execution session cannot be saved. No demonstrated duplicate effects or leak; requires distinguishing typed failures, commit status and fallback authorization. Extends F38-05, F39-05, R38-B/R39-D.

### F40-04 — Shared lexical matching does not imply equivalent naming or effect semantics across routes (HIGH)

FACT: T:2414–2429 bare alias returns session, T:2540–2551 explicit launch with alias returns Executed and direct fake action, T:2635–2645 bare label form falls through. N:13–14 normalizes; R:558–582 exact alias store lookup and one exact label; I:94–105 and 109–137 adds folded aliases and alias forms, allows launch or choice, direct pinned path rechecks package; P:215–234 has exact alias, exact label before forms and failure handling, not same route. STATIC: same referent reached with different utterance structure may use distinct authority/trace boundaries; same lexical relation can be sufficient for direct launch, insufficient for binding or irrelevant for bare alias. T:174–192 wires real resolver with PlainTextFolding, fakes and default router folding; DI:90–102,150–176 supplies IcuTextFolding and production binder. Test examples do not establish all locales, all host identities or actual dispatch mediation. Extends R31-D/R36-A/C/R39-B.

### F40-05 — Uniqueness depends on identity granularity and observation completeness (MEDIUM/HIGH)

FACT: T:2587–2614 expects unique exact folded label; T:2618–2628 two distinct packages same label do not start plan. R:579–582 uses singleOrNull on M:118–132 exact list, which preserves rows (not deduplicated by package); AP:26–46 maps launcher activity observations to InstalledApp without deduplication. I:94–102 pinned path takes first matching package. STATIC: if host returns multiple matching activity rows of one package, exact-list cardinality can exceed one while package cardinality equals one; bare label can fall through although package target is unique, whereas selecting activity vs package may have different semantics. No actual Android fixture/device run; possibility conditional on returned rows. A successful observation is a launcher-visible snapshot, not proof of all installed objects. Define intended identity quotient before deciding uniqueness. Extends R29-E, R31-B/R36-C, R38-D.

### F40-06 — Persisted plan equality can erase distinction between sources of knowledge (HIGH)

FACT: T:2393–2406 creates expected alias plan with GOAL_DIRECT; T:2594–2598 uses same constructor for exact label; R:565,582,590–605 calls identical pinnedLaunch; S:84–99 stores goal, plan, cursor, empty observations/consents, PlanCreated, not alias/label selection evidence in that constructor. STATIC: for the same words and package, comparing plan/goal projection cannot tell whether explicit user naming or observed exact label caused selection. If historical evidence needs revision checks, revocation or explanation, this projection alone is insufficient; different session IDs do not encode why. No claim all other histories or logs are identical. Extend R34-B, R35-B, R39-B with explicit knowledge-source evidence vs observational knowledge.

### F40-07 — Notification precedes model-planner entry, not necessarily a network request or delivery to the originating command (HIGH)

FACT: T:2756–2813 asserts shared log [] or [signal,model] across ten serial cases; case helper does not assert returned outcome, and model wrapper logs before delegating fake planner. R:418–419 invokes synchronous port once immediately before model planner. Q:21–30 has no operation identifier and nonthrowing/nonblocking contract; EV:24–35 singleton SharedFlow<Unit>, replay default zero, buffer one, drop oldest, tryEmit; DI:134–135 wires singleton; UI:219–239 subscribes child collector, accepts only if pending === self. B:36–64 can time out before first ask or issue two asks. STATIC: signal means intention to invoke planner, not request transmitted, answer received or computation underway; event can be lost and under overlapping producer/subscriber schedules a late old emission after a new subscriber attaches can be misattributed (conditional on stale producer reaching signal; no reproduced schedule). Pending ownership of subscriber does not authenticate producer identity. Serial oracle cannot distinguish these histories or prove UI delivery. T case list omits missing-app yield and bare label as separate positive/negative cases, though branch structure supplies supporting evidence. Extends R28-A/R30-A/D, R37-E/R39-A.

## 4. Engineering candidates (not adoption decisions)

- Priority-aware local symbolic vocabulary with explicit exceptions for reserved/decided routes.
- Recheck current existence of stored referent before producing pinned plan; separate name from executable identity.
- Negative privacy tests paired with positive control at bridge transport seam.
- One matching abstraction across consumers, but explicit policy parameter for different effect classes.
- Lightweight model-entry observation port distinct from transport and engine; add evidence identity in future research rather than changing code now.
- Distinguish interpretation, plan construction, session persistence, authorization, dispatch and verified goal.

## 5. Research obligations (HYPOTHESIS)

R40-A — Stable priority of knowledge. Let P(u,w,V,K) select among explicit alias, observed label, tool, learned form and model. Define protected scope D_K and semantic equivalence ~_I. Seek conditions under which extending V or changing unrelated world observations preserves P modulo ~_I for D_K. Existence of a higher-priority competing interpretation may defeat stability. This relates to conservative extension and expressivity in LSM Research; no transfer or equivalence theorem established. Extends R38-C/R39-C.

R40-B — Control-flow privacy under local-first routing. Let external observation O_M(h) include request existence, timing and permitted payload. For worlds w0,w1 with equal public/declassified observation d(w0)=d(w1), define candidate noninterference O_M(h(w0,u))=O_M(h(w1,u)) under equal authorized u and schedule assumptions. T:2725–2741 motivates a conditional distinguishing pair when local label presence differs; decide whether request existence must be declassified or protected. Do not infer network-level confidentiality from fake request counts. Extends R31-A/C, R39-A.

R40-C — Typed evidence of naming and object identity. Let snapshot S(w) contain rows, equivalence relation ~_e reflect identity needed by effect e, and candidate set C(u,S). Define uniqueness relative to quotient C/~_e, not raw cardinality, only under explicit coverage and freshness assumptions. Separate alias evidence E_a, label observation E_l and current authorization A_e; same resulting target does not make these evidence types interchangeable. Extends R31-B, R36-C, R39-B/D.

R40-D — Epistemically admissible degradation. Distinguish NoKnowledge, StaleReferent, Ambiguous, Unavailable, InvalidPlan, FailedCommit. Define admissible continuation F(k,w,e,g) for evidence k, intended effect e and current policy g; determine when quotienting failures preserves intent, effect mediation and disclosure. Include partial or unknown persistence outcomes. Extends R38-B, R39-D/E.

R40-E — Causal observation of intellectual processes. Let g identify operation, N(g) planner-entry notification, P(g) planner call, T(g,i) transport attempt, R(g) result, UI(g) presentation. Seek event-correlation invariants, temporal ordering and loss-tolerant truthful projections. N does not imply T without additional progress assumptions; a receiver epoch alone does not determine producer epoch. Study overlap, cancellation, retries and multiple observers. Extends R28-A, R30-D and R37-E.

Known bases: nonmonotonic reasoning, observational equivalence, information flow and declassification, identity equivalence, trace semantics and concurrent event correlation. No literature/novelty determination, EXPERIMENT or FORMAL result.

## 6. Immutable overlay and accounting

T promoted TEST_SCAN / PARTIAL -> CODE_PASS. Exact blob unchanged. Full contiguous coverage 1–2832 newline-split positions (2831 nonterminal positions, terminal empty 2832), including 94 @Test declarations textually counted. CP40 453 new positions including EOF, no double count of CP39 read-ahead. Full-file pass inherited cumulatively from CP37–40, not independent rereview of prior intervals.

| Category | CP39 | Delta | CP40 |
|---|---:|---:|---:|
| CODE_PASS | 561 | +1 | 562 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 567 | +1 | 568 (60.75%) |
| Partial | 1 | -1 | 0 |
| Unexamined | 367 | 0 | 367 (39.25%) |
| Total | 935 | 0 | 935 |

Seven findings, five research obligations. No previous document or immutable register edited.

## 7. Continuation and limitations

CP41: derive remaining-file queue by subtracting cumulative checkpoint dispositions from immutable inventory, checking exact paths/blobs and counts before new coverage; prioritize pending platform adapters, tests/build/tool artifacts in established AR0.1 order. Do not guess the next unexamined path from raw register PENDING alone (register immutable). No partial files remain in inherited overlay. 367 unexamined remain. Recommend new chat with CP40 handoff before queue reconstruction. No AR0.2 or implementation.

Static inspection only. Test declaration count is not a run count. No formal proof, runtime/transport/device experiment or vulnerability reproduction. Chose closure boundary at actual EOF; distinguished physical final newline from reported split positions. Production cross-references are selected, not comprehensive semantic proof. Prior coverage inherited. Significance is research priority.

## 8. Integrity protocol

Create single added checkpoint on exact parent tree, verify candidate parent, diff, immutable register, checkpoint blob and live ref; advance non-force with expected parent, then independently verify live head, diff, register and published blob. No source, build configuration, resource, test or prior note modified. Published SHA reported externally.
