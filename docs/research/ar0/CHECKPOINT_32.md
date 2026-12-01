# AR0.1 — checkpoint 32: partial-ledger closure, presentation authority and localized policy evidence

## 1. Status and provenance

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 66948fe9a9004635b88e218eea7c42c2d97087d5, tree ee2c6cd0085cb5d17df8f42b956c7d0760364adc. Branch SidrOS matched at entry. SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f, 935 entries. README method and CP01–31 retrieved; headings, accounting and overlay transitions reviewed, CP31 in full and relevant CP28/29 and CP04/07/08 partial history inspected. Not an independent full re-review of every earlier argument. Reconstructed partial ledger by applying chronological TEST_SCAN/PARTIAL and CODE_PASS/ARTIFACT_PASS transitions from CP04/07/08/15–21/24/25/27–29, checked against inventory: exactly 25 active partial paths. CP32 promotes ten existing partials, no new paths or artifacts counted. All ten returned source blob IDs agree with immutable inventory. FACT = pinned text/assertion observation; STATIC = conditional inference; EXPERIMENT = bounded computation on source data; HYPOTHESIS = research obligation. No application execution, test runs, build or formal proof.

## 2. Partial inventory and closure rule

Before CP32: 18 domain test sources, one LauncherViewModelTest, six settings locale XML files. Promote a path only once after the union of explicitly inspected executable/implementation ranges covers the source; a declaration scan alone is insufficient. Existing register remains immutable; overlays are chronological.

LauncherViewModelTest.kt (4189 returned lines including terminal blank): CP32 reads all remaining executable text ranges 801–1529, 1566–2099, 2948–3309, 3440–3469, 3651–3704, 3858–4019 (1871 numbered lines inclusive). Retrieved in ten bounded ranges, identical blob metadata, comment-only lines filtered in display. CP28 completed 2330–2755, 2810–2947, 3310–3439, 3470–3585, 3740–3857, 4030–4189. CP29 completed 1–800, 1530–1565, 2100–2329, 2756–2809, 3586–3650, 3705–3739, 4020–4029. Their union is 1–4189 without gaps. CP16 declaration outline supplements but is not a substitute. CODE_PASS now justified on the accumulated documented executable-text passes, not a semantic acceptance or assertion of successful tests.

## 3. Findings

### F32-01 — Presentation filtering is not an execution permission check
FACT: LauncherViewModelTest.kt:1160–1207 expects suggestions to exclude an uninstalled clock package while keeping an installed package and a navigation route; 1318–1341 directly supplies an unknown package suggestion to onSuggestionClicked and expects LaunchAppAction with package id and null activity. 1237–1266 and 1343–1370 preserve an installed app's activity. STATIC: test specifications distinguish projection eligibility from handler acceptance. If the handler can receive stale or otherwise unprojected input, filtering visible suggestions alone cannot enforce authority. No reachable unauthorized host launch demonstrated; actual executor and platform mediation remain independent. Relates CP20/21 and CP31.

### F32-02 — Explicit route choice can change interpretation without changing command bytes
FACT: LauncherViewModelTest.kt:1910–1953 expects WEB chip to bypass matcher, trim a leading search verb, and treat a compound buffer as one web query; 1986–1993 expects SITE to traverse normal matcher. 1956–1983 clears ambiguous-choice learning after WEB. 2965–3005 waits for Run on model navigation, while 3015–3032 expects FastPath app-grid navigation directly. STATIC: raw text is insufficient to determine consent and intent semantics. Route identity, input epoch, destination, provenance and effect scope should be part of evidence. A browser handoff may export the user-supplied compound text but is not evidence the second goal was executed. Connects CP05, CP28/29, CP31.

### F32-03 — Voice finality is a protocol event, not authenticated intention
FACT: LauncherViewModelTest.kt:1747–1779 distinguishes partial text (no executor call) from scripted final recognition (one fake launch); 1782–1815 covers unavailable and permission denied; 1820–1858 checks mic preference and disabled no-op. STATIC: synthetic final proves an intended routing contract only, not speaker identity, correct recognition, local speech processing or freedom from delayed/duplicate callbacks. Explicit input channel and event identity must accompany an execution lease. Extends CP22 and CP28/29.

### F32-04 — Learning commits require causal scope, and evidence is not execution success
FACT: LauncherViewModelTest.kt:2045–2093 tests an ambiguity token, selected candidate and clearing the input. 3154–3200 expects dismissal after first of two picks to produce neither session nor learning; Run blocked with second choice outstanding. 3204–3255 learns only after Run under separate mentions, including two mentions of same app set. 3263–3294 supplies no learning token for uninstall but learns later launch. 3651–3678 uses LAUNCH_APP for a fixture goal phrased as uninstall (CP29 observation reaffirmed), so cannot demonstrate uninstall semantics. STATIC: binding, approval, learning, invocation and achieved effect require separate event types. A fixture with contradictory goal/action is not an end-to-end oracle of semantic goal satisfaction. Extends CP04, CP27–29.

### F32-05 — Observation design can erase the distinction between success and presentation
FACT: LauncherViewModelTest.kt:3898–3913 scripts Effected then expects simple session card to disappear. 3917–3978 scripts an undoable effect and checks card stays; 3982–4018 preserves two-step or Observed-only session. 3440–3464 uses ModelGenerated value then requires card/Run and AwaitingConsent, after which proposed-by-model display mark is false; 3873–3889 expects mark on a direct model-started session without prior card. STATIC: current marker is presentation history, not a complete provenance label; disappearance is not evidence of achieved external goal. Distinguish origin, user approval, tool result, effect observation and surface dismissal. No external effect observed. Extends CP24/27/28/29.

### F32-06 — Independent cache and preference tests expose time-dependent state contracts
FACT: LauncherViewModelTest.kt:906–1052 uses separate gates for installed apps and refresh; first paint route-only then package label rehydrated, fresh result replaces cached one. 1055–1158 tests disabling/enabling suggestions. 1392–1478 covers usage ordering and VM's lack of direct usage writes; 1586–1676 checks favorites re-projection without package reload, two slow writes, and failed write. 1680–1695 uses fixed clock and 15-day versus 2-day records. STATIC: tests isolate useful local schedules but do not establish all cross-process writers, concurrent refresh/disable schedules, actual clock boundary at exactly 14 days, or durable atomicity. Extend CP20/21 and CP29.

### F32-07 — Local-only disclosure and privacy semantics must be channel-indexed
FACT: settings locked XML EN:44–49, RU:36–41, TR:37–42 distinguishes provider-directed command egress in online mode from on-device interpretation in local-only mode, explicitly says requested searches/links open in browser. All three include local storage claims, confirmation for risky steps, card condition for choices/model-written outbound text. Historical EN header:34–38 and RU header:29–33 describe Turkish signature pending at Nov 22; TR header:13–15 claims subsequent Nov 28 owner approval, while preserving Nov 22 draft note at 32–34. These are attributed source-comment claims, not authenticated approvals. CP17/18 previously found separate explicit assistant path; CP19 discussed backup policies; CP31 capability disclosure. STATIC: broad 'nothing sent to your AI provider' cannot be generalized to all channels or interpreted independently of scope and explicit assistant policy; 'stored only on device' requires persistence/backup/log/migration evidence, not a string. Determine visible wording vs reachable behavior before concluding mismatch. Header chronology demonstrates need for versioned attestations, not a current Turkish review failure assertion.

### F32-08 — Resource structural parity is experimentally testable; meaning is separate
EXPERIMENT: on six fetched XML texts, removed XML comments, extracted literal string elements using /<string\s+name="([^"]+)"[^>]*>([\s\S]*?)<\/string>/g, extracted and sorted numbered placeholders using /%\d+\$[a-z]/g. Ordinary strings: 59 entries each EN/RU/TR; locked: 6 each; no duplicate keys, missing/extra keys or numbered placeholder multiset mismatch against EN in each group. This is actual bounded source-data computation, not AAPT compilation or full XML/format parser, translation validation, digest verification or test run. FACT: ordinary resources distinguish learning evidence, alias precedence, user declaration, preferences and destructive prompts. STATIC: structural equality does not imply equivalence of rights, quantifier scope or privacy claims. Build-selected locale and installed artifact remain separate evidence.

### F32-09 — Host-relative offering can be parameterized independently of the model
FACT: BridgeOfferingTest.kt:21–46 constructs fake descriptors and authored descriptions; 51–83 excludes memory/shortcuts even with description, admits new described tool at known level, rejects unknown level; 92–102 contrasts sandbox and Android policies on same registry; 106–118 fails closed when a description is absent. STATIC: consumer-specific projection is a concrete candidate portability mechanism. Level membership and description existence do not establish description truth, consent, execution authority or permission freshness. Extends CP10/11 and CP31.

### F32-10 — Lexical derivability and semantic intent remain distinct
FACT: DerivabilityTest.kt:15–81 tests whole words, rejection of partial and inflected forms, Turkish dotted I, Arabic diacritics, apostrophe variants, blank and SaidBy versus ModelGenerated attribution. TemplatePlannerTest.kt:26–95 checks launch then store, bound resolved_query reference, previous APP_NOT_INSTALLED fact gate, validator acceptance, registry risks and typed rationale; 99–126 expects NoPlan for incomplete registry, blank or free-text goal. STATIC: lexical membership does not imply user's intended use of substring or authority for a particular effect; typed plan preconditions are only as reliable as observations and host adapter semantics. Template plan validity is not goal satisfaction. Extends CP03/05/10/13/31.

## 4. Engineering candidates

- Immutable chronological coverage overlays with explicit partial ranges and promotion.
- Split UI projection from execution capability check; preserve route/epoch/destination in intent evidence.
- Gate input on typed final recognition and retain text/voice parity while separating source assurance.
- Delayed learning commit after required choices and explicit Run; step-scoped learning tokens.
- Distinguish observed-only, acted, undoable and multistep result presentation; preserve independent provenance.
- Gated cache/refresh fixtures and injected clocks; separate display freshness from persistent consistency.
- Locale key/placeholder parity plus separately reviewed safety copy and versioned attestations.
- Host-specific capability projection and typed template fallback with observation-dependent references. No reuse decision or new architecture adopted.

## 5. Scientific obligations

R32-A — Intent/authority separation. Define projection V(w), direct handler H(x,w), executable capability A(w,x), user event token e. Require Effect(H(x,w)) => A(w,x) and Valid(e,x,w); x in V(w) alone neither necessary nor sufficient for A. Define stale/out-of-projection event behavior and compare hosts. Extend R31-B and CP28/29 epoch work.

R32-B — Causal learning algebra. For interpretation i, required choice set C(i), evidence epoch g, approval u and learning write L, seek invariant L(i,c,g) => c in C(i) AND selected(i,c,g) AND approved(i,u,g) AND not invalidated(i,g) for interpretation-card teaching. Distinguish direct explicit alias creation and other learning modes. Add separate effect-dependent learning policy if desired; present code does not establish one universally. Verify in model of cancellation, supersession and replay. Extend CP04/27/28.

R32-C — Observation adequacy. Let trace T, UI projection P(T), semantic goal predicate G(w), executor observation O. Investigate conditions under which P(T) determines O or G. If different traces with same P have unequal G, UI alone is not sufficient evidence of satisfaction. Preserve provenance across approval without requiring display of every event. Extend CP24/27/29.

R32-D — Multilingual disclosure refinement. For policy semantics S and interpreted locale claim C_l, require Behaviors(host,mode,channel) subset Allowed(C_l) under explicit scope; for safety-equivalent locales, compare allowed behavior sets rather than key equality. Separate provider routing, explicit assistant, browser, OS speech, backups/logs. Define attestation tuple (artifact digest, locale, policy revision, reviewer identity, approval evidence, scope), with authenticated reviewer binding separate from reproducible content digest. Extend R31-A/C and R30-E.

R32-E — Model-independent evidence semantics. Let lexical derivability D(u,v), semantic relation M(u,tool,arg,v), effect authorization A. D does not imply M or A without assumptions. A host-relative offering O_h and typed fallback plan require observations with host-specific soundness guarantees. Define sound observation refinement across hosts and verify template preconditions before external effects. Extend R31-D, CP10/13. No originality claim or proof.

## 6. Immutable per-file overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherViewModelTest.kt` | `ed72aa5a7e025fa430cae451fc373b888e0ec6a7` | CODE_PASS (promotion CP16/28/29) | Remaining 801–1529,1566–2099,2948–3309,3440–3469,3651–3704,3858–4019; accumulated union 1–4189. |
| `feature/settings/src/main/res/values/strings.xml` | `90041e98434cde72c1651bd13caafbcaf2fba3cc` | CODE_PASS (promotion CP17) | 1–96 ordinary keys, learning and preferences. |
| `feature/settings/src/main/res/values-ru/strings.xml` | `8bc3047088f944368dd8cdaf65b5d1fad8d5bad3` | CODE_PASS (promotion CP17) | 1–85 Russian ordinary keys. |
| `feature/settings/src/main/res/values-tr/strings.xml` | `3b31d30f2cea377e68ab2ab96d3c9647cca53c20` | CODE_PASS (promotion CP17) | 1–85 Turkish ordinary keys. |
| `feature/settings/src/main/res/values/strings_locked.xml` | `e0108ded08920887179ac538345b4d1488077ed6` | CODE_PASS (promotion CP17) | 1–51 disclosure, destructive consequences, chronology. |
| `feature/settings/src/main/res/values-ru/strings_locked.xml` | `11a559cf982d0f0f650b42a70e103f9f10c1c4b0` | CODE_PASS (promotion CP17) | 1–43 safety copy and attributed review token. |
| `feature/settings/src/main/res/values-tr/strings_locked.xml` | `30c785f309e88ee84474489350a70e2ab8f04964` | CODE_PASS (promotion CP17) | 1–44 safety copy and later attributed review token. |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/bridge/DerivabilityTest.kt` | `a9864609e5b2ec01c24b14dee6724b3ed8c28e1d` | CODE_PASS (promotion CP07 TEST_SCAN) | 1–84 all test bodies, lexical derivability and attribution. |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/bridge/BridgeOfferingTest.kt` | `4108d328b9b1ada08fb7f934ce884c2683b2b000` | CODE_PASS (promotion CP07 TEST_SCAN) | 1–121 all bodies, host level projection. |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/agent/TemplatePlannerTest.kt` | `39664b84ba9c941574d4834d595bf83b90cc804d` | CODE_PASS (promotion CP07 TEST_SCAN) | 1–129 all bodies, typed fallback and registry constraints. |

All are prior partials; no recount of complete paths. CODE_PASS for XML is consistent with prior CP19/22/24 text configuration convention, not executable or compiled certification.

## 7. Remaining partial queue (15 paths)

Paths below relative to domain/src/jvmTest/kotlin/com/sidr/launcher/domain/. These are queue entries, not new passes.

| Relative path | Blob SHA | Prior partial |
|---|---|---|
| memory/plan/LearnedPlanReplayTest.kt | caaa92e16f5b62f8a915e667a324adadffd1eaf1 | CP04 |
| memory/plan/LearnedFormsTest.kt | d33f6db6b8e3d31a9ac5cb6eba950fbdb8cc7996 | CP04 |
| agent/AgentExecutorTest.kt | fad395e9edb34fcf3dabcd4edff9b1ce56b748be | CP07 |
| agent/AgentSessionUseCasesTest.kt | 07f7b40cbd3e5bbc1d1ccaf6fcf886683b42b5b8 | CP07 |
| agent/ResumeAgentSessionUseCaseTest.kt | cdbbb508b8079f46bbb6ea9133efc4150b1661f1 | CP07 |
| agent/UndoAgentSessionUseCaseTest.kt | a9cbb4849c6da13e9babd8dbfc8ec0569221508b | CP07 |
| ai/bridge/BridgeModelPlannerTest.kt | 0100b7f231d98edaca63ae6584348da608cd010e | CP07 |
| ai/bridge/BridgeRenderingTest.kt | f10a9d3434f31a2397172306e50a02584fe9a657 | CP07 |
| ai/bridge/BridgeValidatorTest.kt | 5812f22cf59440f5c3c798790d6224ad1b906d37 | CP07 |
| ai/bridge/InterpretationTest.kt | 10ebe1e416d2dc23b05a020188480940262de724 | CP07 |
| ai/bridge/ToolSchemaWeightTest.kt | 7e7ddbc102fa27196b11eebe88589331aaf7470d | CP07 |
| tool/InvocationValidatorTest.kt | 384b7abe336aee74ef06c6fdebc7c5ed3684481c | CP07 |
| ai/router/RouteCommandUseCaseTest.kt | 9b11e60840f951b40a40018937954ea1ff1d0198 | CP08 |
| intent/HandleUserCommandUseCaseTest.kt | b591c12e3d77fc0e71554289832aa7f346b353a0 | CP08 |
| intent/IntentActionResolverTest.kt | 1039b2d24030b10be279c67908afb03c0ce6afea | CP08 |

## 8. Cumulative accounting

| Category | CP31 | Delta | CP32 |
|---|---:|---:|---:|
| CODE_PASS | 537 | +10 | 547 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 543 | +10 | 553 (59.14%) |
| Partial only | 25 | -10 | 15 (1.60%) |
| Unexamined | 367 | 0 | 367 (39.25%) |
| Total | 935 | 0 | 935 |

Counts inherited from CP31 except partial set explicitly reconciled. Ten findings and five research obligations. No independent exhaustive reconciliation of all 543 prior completed entries.

## 9. Limits and next checkpoint

CP32 deliberately prioritizes completion of existing partials over new paths. Remaining platform adapters, build files, binary artifacts and additional resources not advanced except the six locale XML files. CP33: prioritize AgentExecutorTest, AgentSessionUseCasesTest, ResumeAgentSessionUseCaseTest and UndoAgentSessionUseCaseTest using bounded full-body ranges and separate actual-effect vs fake-observation evidence. Continue unexamined host adapters and build/resource/binary classification with verified ledger disjointness; inspect screenshot reference bytes and provenance separately from actual runtime screenshot results. Large router test may require multiple explicit increments. No application tests or formal verification; source experiment only. Stay in current chat for CP33 if context permits; use new chat after one or two checkpoints or sooner for large router test, referencing this checkpoint. AR0.1 OPEN; AR0.2 requires owner approval.

## 10. Integrity

Candidate commit adds only CHECKPOINT_32.md to exact parent, verify one parent and one added path before non-force branch update with expected SHA, then verify branch and immutable register. No source, tests, configurations, resources, prior notes or SOURCE_REGISTER.tsv edits. Published SHA reported externally.
