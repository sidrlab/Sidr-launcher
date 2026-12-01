# AR0.1 — checkpoint 50: epistemic configuration, lifecycle and representation invariants

## 1. Provenance and scope

OPEN. Source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; research parent c040c5870fca99a0b354f80d195931e312c24267; tree 92231c31fd21dc0e13646949c8c26868864d1ab6. Live branch matched. SOURCE_REGISTER.tsv 708151990a65855e8093094fe9f07be4ed46020f at source and parent. CP41 ba8bb4c471ced2e96e5f3a173180ac31e9346934; CP49 59d494dda4ba7d69382236254292cdd1177e95ca. All 357 CP41 appendix tuples match the 935-row register; 85 exclusions leave 272 distinct pending paths. Source-to-parent: 48 ahead, zero behind, only CP02–49 added. Scope: preference test evidence, lifecycle guard, cross-host text folding and repository test configuration. Previously completed production paths re-read for dependency evidence. No architecture decision.

## 2. New complete reads (FACT)

All ten paths and blob SHAs matched pinned source and inventory. Ranges are newline-split positions including terminal empty position. 591 positions; 19 annotated tests read (2+6+2+6+3), zero executed. Declarative manifest, gitignore and properties classified CODE_PASS as configuration inputs with operational semantics, not generated evidence artifacts.

| Index | Path | Blob SHA | Status | Positions |
|---:|---|---|---|---|
| 136 | consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/text/JdkTextFoldingTest.kt | 025cb918c14bbfcc282421874e7099134a2c45cf | CODE_PASS | 1–36 |
| 198 | core/testing/src/main/java/com/sidr/launcher/core/testing/FakeUserPreferencesRepository.kt | 1284637f97ebf76800ceddbc2b944669ed382c54 | CODE_PASS | 1–40 |
| 367 | data/repository/src/main/AndroidManifest.xml | cc947c56799598205b8fb518f3ba95843c1bab71 | CODE_PASS | 1–2 |
| 458 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AgentAtRestGuardTest.kt | 0720b8174e5251d1eed0a770ecf3836c3be0fe28 | CODE_PASS | 1–235 |
| 516 | data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/PreferencesTestSupport.kt | 3f751fe4500611acdfc236fae1617780f94f8b4c | CODE_PASS | 1–17 |
| 517 | data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/PrivacyInventoryGuardTest.kt | 566a277a74ea64aa3688cf2e63598baf5e10bd30 | CODE_PASS | 1–57 |
| 519 | data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/UserPreferencesRepositoryImplTest.kt | 90ee7941bc7264b9a2fc5db2b718a120da2910ac | CODE_PASS | 1–131 |
| 526 | data/repository/src/test/java/com/sidr/launcher/data/repository/text/IcuTextFoldingTest.kt | 8d84f1042eb8d695099ea133ac80d9d361361ecc | CODE_PASS | 1–53 |
| 527 | data/repository/src/test/resources/b15/.gitignore | 543fec7f01597c10adb3f0a63708c9fd70adea3a | CODE_PASS | 1–18 |
| 528 | data/repository/src/test/resources/robolectric.properties | 979b5eebcf6c90ce5be12452aa155aaf797a083e | CODE_PASS | 1–2 |

Prior complete dependency witnesses fetched at pinned source, not recounted:

| Path | Blob SHA | Positions |
|---|---|---|
| data/repository/src/main/java/com/sidr/launcher/data/repository/preferences/UserPreferencesRepositoryImpl.kt | 10d7a1abef2c3b5f5b0f08c4ece6c04f5d41adc6 | 20–39 |
| data/repository/src/main/java/com/sidr/launcher/data/repository/preferences/FeatureFlagRepositoryImpl.kt | ea49ebd46cfb6a24e322e1381987c7b855af54b4 | 20–39 |
| data/repository/src/main/java/com/sidr/launcher/data/repository/preferences/PreferencesKeys.kt | cbd89ed8207b3966bdc8a988c410da4c5b90e544 | 1–191 |
| data/repository/src/main/java/com/sidr/launcher/data/repository/preferences/PreferencesMapper.kt | 07a20f3dbfa3e5d7e9fd1e53eba437e69af84abe | 23–135 |
| data/prayer/src/main/java/com/sidr/launcher/data/prayer/PrayerPreferencesKeys.kt | 9247034f6055188eb84f9a241ac2fc2639d841d7 | key declarations (complete file parsed) |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/UserPreferences.kt | f27f7f347a5a7ad57b8248846eb8db4b9a9f0b28 | 3–52 |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/FeatureFlags.kt | 013cc8aec40040c46baa1b7b3b31dc392efe610b | 3–21 |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/ai/router/RouteCommandUseCase.kt | e8d441bed4fafbcef7f1ac946946fb711bcb3338 | 301–425 |
| data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/FeatureFlagRepositoryImplTest.kt | 129d2eb56bec65dd23bff5276b9e60d252c64b4d | 27–71 |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/text/TextFolding.kt | 268382e3c1d691987913212c302a4f4da30388d7 | 1–90 |
| consumer/jvm/src/main/kotlin/com/sidr/launcher/consumer/jvm/text/JdkTextFolding.kt | 0c629572d2ae096da755b5c0569eca3061ad6d44 | 16–35 |
| data/repository/src/main/java/com/sidr/launcher/data/repository/text/IcuTextFolding.kt | c8c2cb4b164531ce180630ddf8aebb1c161944e3 | 14–40 |
| domain/src/jvmTest/kotlin/com/sidr/launcher/domain/text/PlainTextFoldingTest.kt | 49a5145c7f9e8854c11096e554f37b534b3a8efe | complete file |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/memory/resolution/LearnedChoiceKeys.kt | a3ba12a66142444ea6a3def4cf4d4e150c8f2383 | 8–45 |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/agent/RunAgentSessionUseCase.kt | 3a9047427acdeb13e2deb9701761c047010dcc59 | 24–76 |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/agent/CancelAgentSessionUseCase.kt | 5c33d57dc81528a14d8c3c4fd114e25c7d323906 | 5–8 |
| data/repository/src/main/java/com/sidr/launcher/data/repository/agent/RoomAgentSessionStore.kt | f522b599616242ae16971fcf07ebd41014d2d0c6 | 60–103 |
| data/repository/src/main/java/com/sidr/launcher/data/repository/db/dao/AgentSessionDao.kt | 5a32fa17eaaa52c71789cd6f136c4dd0a7dfa5ef | 29–138 |

## 3. Performed static checks (not product test execution)

Extracted literal PreferencesKey declarations and ALL_KEY_NAMES membership; compared declaration identifiers and actual persisted-name strings. Results: 33 declarations, 33 unique strings, 33 listed members, zero missing/extra within PreferencesKeys; ten prayer key strings extracted from the second module, all ten present; zero case-insensitive denylist substring matches among 33 names. This proves consistency of inspected declarations under extraction, not complete runtime store census or value confidentiality. No generated store read, git ignore test, JDK/ICU execution or Android test.

## 4. Findings

F50-01 (CRITICAL conditional confidentiality risk) — A failure to read policy is mapped to a permissive default. FACT: FeatureFlagRepositoryImpl:25–28 catches IOException and emits emptyPreferences; PreferencesMapper:67–79 selects defaults when keys absent; FeatureFlags:20 defaults localOnlyMode=false. RouteCommandUseCase:311–320 reads this Boolean, provider and network; 390–419 calls modelPlanner.plan(command) after local-only, undecided, provider and online gates. STATIC witness: stored localOnlyMode=true; flag flow fails with IOException; other required observations succeed (provider non-null, online true); command remains undecided and no local branch returns. Router receives false and reaches model call. Whether a particular IOException also prevents provider read depends on shared-store failure and timing; this is a conditional reachable branch under stated independent observations, not a reproduced leak or assertion that all store failures transmit. FeatureFlagRepositoryImplTest:27–70 covers normal defaults, round trip and reopen, not this fault or nondefault localOnlyMode. Prior R47-A applies symmetrically: unknown policy is not evidence of permission. Links R31-C, R42-B/C, R45-E, R46-F, R47-A.

F50-02 (HIGH) — Configuration replacement is not revision-safe independent field update. FACT: PreferencesMapper:53–86 writes entire user-preference or flag object; 444:30–38 and 439:30–38 use edit; 198:27–37 fake replaces entire state after optional failure. UserPreferences:15–20,41–48 and PreferencesKeys:63–87 document historical defaults/key changes and abandoned keys with no migration. STATIC: writers deriving disjoint updates from same old snapshot can commit last-writer-wins object, losing an unrelated change even if each edit is atomic. Absent value vs explicitly set old default vs user intent vs unreadable state are distinct. Changing defaults or renaming keys can select a different behavior without new user choice; deliberate documented policy is not proof of semantic conservativity. No actual lost update or unauthorized change reproduced. Links R45-B/E, R47-D, R49-A/E.

F50-03 (HIGH; positive static census with limited predicate) — Inventory completeness and semantic privacy differ. FACT: section 3 closes literal inventory census for frozen source; 517:37–55 checks forbidden substrings and nonempty Set, not declarations vs inventory or duplicate declarations (set construction erases duplicates). PreferencesKeys:54–62,121–148 declares free strings, ordered app names and rounded location-related fields; 126–134 explicitly names 'loc' rather than 'location'. STATIC: absence of forbidden name terms cannot imply absence of sensitive values. A benign key may carry arbitrary content; an unlisted key may remain invisible; lexical rename can change verdict without changing stored information. Not an observed unauthorized persistence; no assertion that allowed rounded location is forbidden. Actual producers, recipients, purpose and retention require separate analysis. Links R45-A/F, R46-A/C, R49-01.

F50-04 (HIGH) — Preference round-trip guarantees depend on admitted domain. FACT: PreferencesMapper:28–64 joins pinned strings with newline, splits and drops empties; 519:28–129 checks defaults, same-instance round trip, clean reopen via scope cancellation, order/set, empty list and count. 516:15–16 makes fresh DataStore on supplied file/scope. UserPreferences:3–52 stores strings/int/list/set without constructor validation; comments state packages only. STATIC: unrestricted lists ['a\nb'] and ['a','b'] share carrier; empty elements also disappear. On valid nonempty package names without newline, ordered-list encoding is injective; tests use that domain. Fake 198:27–37 preserves arbitrary values directly, unlike mapper; fake error is pre-update scripted only. Read IOException in 444:25–28 indistinguishable from genuine absent defaults at output; clean reopen not power-loss or concurrent update. No observed malformed package record, no actual restart performed. Links R45-A/B, R46-B/D/F, R49-A/E.

F50-05 (HIGH) — Cross-host text equivalence is property-relative, not Unicode canonical invariance. FACT: TextFolding:7–15,23–45,63–89 defines shared character folding without normalization, different word segmenters (plain/JDK/ICU). JDK 122:18–34 and ICU 455:23–39 use platform root-locale BreakIterator then shared pieces. 136:15–34 and 526:21–51 pin six common fixtures, plus Cyrillic file and ICU CJK/Thai examples; comments report dictionary-dependent limit, not a new measurement. STATIC counterexample to canonical invariance: precomposed U+00E7 'ç' remains 'ç'; canonically equivalent sequence U+0063 U+0327 'c' + combining cedilla loses mark to 'c'. These are source-derived outcomes, not run results. Shared algorithm does not establish identical Unicode/library versions, segmentation or all key outputs. LearnedChoiceKeys:39–44 keys by folded words; thus segmentation can alter retrieval/forgetting compatibility for unchanged text across host or version. Actual key discrepancy for specific names depends on CommandNormalizer/slot extraction and platform runtime; no differential execution claimed. Links R42-E, R45-B, R47-F, R49-A/B.

F50-06 (HIGH; positive bounded evidence design) — Terminal-state deletion guards test logical absence with nonvacuous controls. FACT: 458:86–94 uses in-memory Room; 117–133 asserts preexisting session, steps, trace, then absence of active row and children for given id. 147–218 exercises Completed, explicit cancellation, refused consent, Failed and Blocked with tailored budgets; refusal checks invocation count; 225–233 negative control AwaitingConsent retains data. STATIC: better discrimination than empty-store-only assertion; test scope is logical table state and fake tool execution under successful storage, not persistent-disk erasure, physical remanence, external effects, all possible session ids or process crash. The phrase 'on disk' in comments is stronger than this in-memory fixture. 528:1 pins SDK 34 in module properties; 367:1 empty library manifest is not final merged app manifest. No actual execution. Links R27-C, R45-D, R46-E, R48-B/E.

F50-07 (HIGH) — Terminal state and successful cleanup are distinct transitions. FACT: RunAgentSessionUseCase:30–65 persists intent and later state; 68–76 saves then deletes terminal session and propagates either failure; CancelAgentSessionUseCase:7 delegates delete. RoomAgentSessionStore:70–88 and AgentSessionDao:122–138 declare atomic replacement, separate deletion; 60–67 corrupt recovery read can delete. STATIC: if terminal save succeeds and delete fails or execution stops before delete, terminal record can remain; caller receives Failure if delete returns Failure. Thus unconditional 'terminal implies empty' is not established by the successful-path oracle; a successful cleanup contract may be adequate under explicitly scoped premises. Concurrent cancel versus stale save is a separate interleaving requiring caller serialization/revision proof; no actual session resurrection established. At-rest test does not inject either write/delete failure or crash. Links R27-B/C, R45-D, R46-E, R47-D/E, R49-E.

F50-08 (MEDIUM/HIGH) — Research data minimization and reproducibility must be specified jointly. FACT: 527:1–18 documents noncommitted app/shortcut inventory and personal phrasing inputs, three ignore patterns and aggregate-report intent. STATIC: gitignore does not enforce secrecy for tracked/force-added inputs or external artifacts; aggregation can retain distinguishing information under small cohorts/auxiliary knowledge. Input exclusion deliberately limits exact third-party replication, and a report of counts without inputs is evidence of reported measurements, not a replayable experiment. No attempt to access private fixture values, no claim that they exist locally or are absent from all Git history. Study synthetic fixtures, provenance, reproducibility scope and release policy. Links R31-C, R45-A/F, R46-C, R48-E.

## 5. Scientific obligations (HYPOTHESIS)

R50-A — Authority under partial policy observation. Let P be policy states and A(p,u) allowed effects for request u. For observation o with compatible policies gamma(o), conservative authorization is A_safe(o,u)=intersection_{p in gamma(o)} A(p,u). Under an observation-only decision rule, universally policy-sound effect set B must satisfy B ⊆ A_safe. If both local-only and remote-permitted policies remain compatible after failure, remote disclosure cannot follow from that observation alone. CP50 F50-01 provides a conditional separating branch. Study snapshot consistency across flag/provider/network and revocation epoch; distinguish absent policy initialization from unavailable policy. Known epistemic and fail-closed principles; not novelty or mechanized proof. Links R45-E, R47-A, R49-F.

R50-B — Configuration semantics and concurrent refinement. Model configuration fields K, revisions R and per-field intended update delta. For independent disjoint updates delta1,delta2, define expected commutation on protected fields, delta1∘delta2(s)=delta2∘delta1(s), with conflict policy for overlapping updates. Whole snapshot replacement based on stale revision need not refine delta. Establish explicit default provenance (unset, chosen, inherited, migrated, unknown), versioned interpretation and authority-preserving migrations; no silent inference of user consent from a default. Links R45-B/C, R47-D/E, R49-A/E.

R50-C — Value-sensitive privacy and constrained reproducibility. Let N be names, V values, E effect/provenance trace. A lexical guard observes projection N, whereas privacy property q may depend on V,E and recipient. Require q factor through joint authorized evidence or specify noninterference on protected observations. Research dataset release is also an observation projection; measure reproducibility relative to permitted equivalence of inputs, not unconditional disclosure. Study minimum sufficient statistics under a confidentiality policy, not assumed anonymity from counts. Links R45-A/F, R46-A/C, R48-E.

R50-D — Representation equivalence and portable knowledge keys. Let canonical equivalence relation ~ on strings and K_h,v(s) key function on host/version. If key semantics must respect ~, require s~t ⇒ K_h,v(s)=K_h,v(t) on specified domain; cross-host invariant additionally requires comparable K_h,v and K_k,w under declared translation. A character fold can violate ~ even while satisfying finite contract rows. Analyze overfolding collisions and underfolding splits, Unicode version/segmentation dependence, semantic congruence with referent binding and deletion keys. Do not equate canonical normalization with actual word meaning. Links R42-E, R45-B, R47-F, R49-A/B.

R50-E — Lifecycle safety and residual information. Define state tuple (sessionState, persistentRows, cleanupResult, effectTrace). Distinguish terminal(s), successfulCleanup(s), logicalEmpty(s), physicalUnrecoverability(s). Candidate invariant successfulCleanup(s) ⇒ logicalEmpty(s) for authorized scope; stronger terminal(s) ⇒ logicalEmpty(s) requires atomicity/recovery premises. Model save/delete/crash/failure interleavings and freshness, refusal semantics and proof scope for nonvacuous test witnesses. Study liveness of eventual cleanup without asserting it from a finite test. Links R27-C, R45-D, R46-E, R48-B/F, R49-E.

R50-F — Evidence-carrying configuration and test models. For observation projection O_h of configuration, memory and lifecycle at host h, define equivalence only on admitted inputs and declared fault traces. Transfer properties from fake/fixture to implementation only if refinement includes relevant invalid inputs, policy failures, actual storage boundary and host/version differences. Distinguish model assumption, runtime observation, and proof obligation. Links R46-A/B/F, R48-A/E, R49-B/C.

Synthesis: a universal intellectual environment must distinguish knowledge, current policy, policy observability, representation equivalence and lifecycle cleanup. No implementation selection, formal proof, experiment or originality verdict. Links to LSM are conceptual only.

## 6. Accounting and handoff

| Category | CP49 | Delta | CP50 |
|---|---:|---:|---:|
| CODE_PASS | 651 | +10 | 661 |
| ARTIFACT_PASS | 12 | 0 | 12 |
| Primary total | 663 | +10 | 673 (71.98%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 272 | -10 | 262 (28.02%) |
| Total | 935 | 0 | 935 |

Exact cumulative exclusion indices from the 357-entry CP41 appendix, after CP42–50 (95 unique):
117,143,154,155,156,159,160,787,788,801,
163,174,203,786,789,790,791,798,823,824,
48,162,204,205,216,225,269,369,456,797,
402,409,411,413,420,422,423,424,426,428,
166,175,177,186,405,498,499,500,501,503,504,505,
208,220,221,809,810,882,883,884,885,886,887,
267,275,276,468,487,846,847,848,898,899,900,
135,358,359,360,361,362,363,364,732,739,750,
136,198,367,458,516,517,519,526,527,528.

Reconstruct remaining queue directly from CP41 appendix minus these indices; compare every tuple to pinned source register; no previously complete path recounted. CP51 priority: remaining JVM consumer integration/host tests (127–132,137–140), coherent bounded batch based on full content sizes. Then remaining domain/Android tests, build/tool configs, resources and artifacts. Owner requests concise technical chat report; all mathematical theory and evidence here. Recommend new chat after CP50, anchored by final verified commit and this handoff. AR0.2 prohibited until AR0.1 complete and owner approves.

## 7. Integrity and limitations

Static reads and literal inventory comparison only. No build, tests, device/host run, fault injection, actual disclosure/deletion, Unicode execution, private dataset access, mechanized proof or literature-priority review. F50-01 is conditional on successful independent provider/network observations and local miss; no incident asserted. F50-05 is a source-derived character-folding counterexample, not an executed cross-host key comparison. Configuration files treated as operational input; no implementation modifications. Publish one new document only, exact parent, no force update, expected-head verification before and after. Final SHA in chat report.
