# AR0.1 — checkpoint 41: exact ledger reconciliation and semantics of host composition

## 1. Provenance and scope

OPEN. Source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; research parent 1db4d7d0216bb84efc0dd9632643329d1c2d7d50, tree 6cf5c341c6db2f05b593668990ee3876d6b4d496. SidrOS matched at entry. SOURCE_REGISTER.tsv 708151990a65855e8093094fe9f07be4ed46020f matched both pinned source and research head, 935 distinct paths. README reviewed. CP01–40 retrieved in bounded batches; CP01 and registry supply original 12 passes, CP02–36 ledger rows reconstructed, CP37–40 special T transitions resolved; CP27–40 finding headings and selected evidence/obligations recovered, CP40 read in full. This is a complete disposition reconciliation, not an independent full reread of every prior source file or proof. Source-to-parent comparison: 39 commits ahead, zero behind, exactly CP02–40 added, no modifications to source, inventory or previous documents.

## 2. Exact reconciliation (FACT about recorded evidence)

Enumerate data rows of immutable TSV zero-based, excluding its two comment lines and column header. Process CP01 baseline and chronological explicit per-file ledger rows using (path, blob SHA) identity. CODE_PASS_REVALIDATED does not increment coverage. TEST_SCAN and PARTIAL represent one partial state; subsequent CODE_PASS/ARTIFACT_PASS promotes rather than adding a new path. Repeated partial 833 in CP28/29 and 723 in CP37–39 does not increment. CP34 abbreviated paths expanded under domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ with matching inventory SHA; CP37–40 T resolved to router test index 723 and SHA 9b11e60840f951b40a40018937954ea1ff1d0198. CP40 promotes it; no return to queue.

One discrepancy found in CP25, ledger row FakePrayerScheduleCache.kt: recorded 32e192e78de031dade023a1e1366a20520753aea, whereas register row 185 and pinned source return 32e192e78de031dade023a1e1366a18520753aea. Correcting a single hex digit is not inferred merely from count: fetched exact pinned path, matching register SHA, reviewed full text positions 1–47 (46 nonterminal, terminal newline-split position). The in-memory fake has scriptable read/write failures, increments writeCount before failure branch and clears stored unconditionally (lines 17–45); this matches CP25 description. Revalidation establishes CODE_PASS on the correct blob. Historical SHA remains unchanged in CP25; this note is its correction. Before correction strict matching leaves that pass unresolved; after correction no mismatched path/blob disposition, no duplicate new completion, no active partial. This does not assert that all prior reads were flawless or certify historical execution.

| CP | CODE_PASS | ARTIFACT_PASS | Partial | Unexamined |
|---|---:|---:|---:|---:|
| 1 | 12 | 0 | 0 | 923 |
| 2 | 51 | 0 | 0 | 884 |
| 3 | 65 | 0 | 0 | 870 |
| 4 | 90 | 0 | 4 | 841 |
| 5 | 112 | 0 | 4 | 819 |
| 6 | 169 | 0 | 4 | 762 |
| 7 | 184 | 0 | 22 | 729 |
| 8 | 215 | 0 | 20 | 700 |
| 9 | 224 | 0 | 20 | 691 |
| 10 | 242 | 0 | 20 | 673 |
| 11 | 258 | 0 | 20 | 657 |
| 12 | 276 | 0 | 20 | 639 |
| 13 | 291 | 0 | 20 | 624 |
| 14 | 308 | 0 | 20 | 607 |
| 15 | 319 | 0 | 23 | 593 |
| 16 | 324 | 0 | 27 | 584 |
| 17 | 332 | 0 | 34 | 569 |
| 18 | 352 | 0 | 31 | 552 |
| 19 | 376 | 0 | 30 | 529 |
| 20 | 403 | 0 | 31 | 501 |
| 21 | 416 | 0 | 30 | 489 |
| 22 | 443 | 0 | 30 | 462 |
| 23 | 459 | 0 | 30 | 446 |
| 24 | 478 | 0 | 29 | 428 |
| 25 | 490 | 0 | 28 | 417 |
| 26 | 496 | 6 | 28 | 405 |
| 27 | 500 | 6 | 26 | 403 |
| 28 | 503 | 6 | 25 | 401 |
| 29 | 510 | 6 | 25 | 394 |
| 30 | 524 | 6 | 25 | 380 |
| 31 | 537 | 6 | 25 | 367 |
| 32 | 547 | 6 | 15 | 367 |
| 33 | 551 | 6 | 11 | 367 |
| 34 | 557 | 6 | 5 | 367 |
| 35 | 559 | 6 | 3 | 367 |
| 36 | 561 | 6 | 1 | 367 |
| 37 | 561 | 6 | 1 | 367 |
| 38 | 561 | 6 | 1 | 367 |
| 39 | 561 | 6 | 1 | 367 |
| 40 | 562 | 6 | 0 | 367 |

Exact CP40 unexamined index set (inclusive ranges): 0-6,8,13,16,21-22,27,29,32-34,39,42,48,56-65,68,70,92-93,95-101,106-108,117,127-132,135-140,143,154-156,159-160,162-163,165-167,169-181,186-187,189-201,203-208,210,213-221,224-267,269,271-276,281-321,327-339,342,358-364,367,369,402,405,409,411,413,420,422-424,426,428,456-458,460-463,465,467-468,470-481,487,498-501,503-505,508-511,516-517,519,526-528,715,726,732,739,750,763,769,774-783,785-791,797-798,801,809-810,816-824,826,828-831,834,846-848,858,860,862,881-888,898-900,902,904,906,908-910,912-933. Queue order here is canonical inventory order for reproducibility, not execution priority; prioritize platform/production then tests/build/tools/resources/artifacts. Appendix lists full path and SHA for the CP41 residual queue; CP40 queue is that appendix union the ten new rows below. No separate mutable register.

## 3. CP41 new full executable-code reads (FACT)

Ten previously unexamined composition files from app DI. All returned blob SHAs matched immutable inventory. Full UTF-8 text read; ranges include terminal empty newline-split position. No build or generated Hilt graph inspection.

| Index | Path | Blob SHA | Status | Positions and evidence |
|---|---|---|---|---|
| 16 | app/src/main/java/com/sidr/launcher/di/ActionBindsModule.kt | d78932e0842f1c964ac27c2908a79cd226c67157 | CODE_PASS | 1–25; ActionCatalog singleton binds DefaultActionCatalog |
| 21 | app/src/main/java/com/sidr/launcher/di/ClockModule.kt | a99db0faf6f6ba718272b0692f3975c87ea34176 | CODE_PASS | 1–24; UTC wall-clock binding, not monotonic-time contract |
| 22 | app/src/main/java/com/sidr/launcher/di/CloudEngine.kt | 8e30b5b5cafceba878cad427aaf9c70d7409128a | CODE_PASS | 1–15; Binary-retained DI qualifier only |
| 27 | app/src/main/java/com/sidr/launcher/di/FallbackEngine.kt | 54fa73310e09189f72636593734f2d8e076ca220 | CODE_PASS | 1–15; Binary-retained DI qualifier only |
| 29 | app/src/main/java/com/sidr/launcher/di/HistoryBindsModule.kt | 7a1db6bfd6bd8e5fa123d244c1a70f7c01e0b59c | CODE_PASS | 1–41; Three history interface bindings |
| 32 | app/src/main/java/com/sidr/launcher/di/MemoryBindsModule.kt | 2136c608ea238a1a4dbef754c2a52b0c9344a64f | CODE_PASS | 1–44; Resolution preference, alias, learned-plan stores |
| 33 | app/src/main/java/com/sidr/launcher/di/MemoryProvidesModule.kt | 3fc268c9840b94008a9d5a3fb1705122807f04e2 | CODE_PASS | 1–169; Full provider/decorator chain and memory operations |
| 34 | app/src/main/java/com/sidr/launcher/di/PermissionModule.kt | 813c68d8c769704ff607b0feb5f9fb7d73d5a98b | CODE_PASS | 1–28; Android application Context constructs PermissionChecker |
| 39 | app/src/main/java/com/sidr/launcher/di/RepositoryModule.kt | 56e0a050cdf4b722788c4e56e36229aebb9b38de | CODE_PASS | 1–29; Installed apps and Android suggestion target resolver |
| 42 | app/src/main/java/com/sidr/launcher/di/SortProvidesModule.kt | 55dd53cc5b2d49051b7518c8d7a6427edc7e44f1 | CODE_PASS | 1–42; Explicit host-specific sort registry; no FILE mapping |

Cross-checks (not re-counted), pinned source paths/SHAs/ranges:

| Path | Blob SHA | Positions |
|---|---|---|
| core/android/src/main/java/com/sidr/launcher/core/android/permission/AndroidPermissionChecker.kt | 1c12c760103856808fed009908fdb32d0eebfb25 | 1–49 |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/permission/PermissionChecker.kt | 07fecff4c597c6fbf7f3cd33400b15e836f3504a | 1–17 |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/memory/alias/ResolveCommandWithAliasUseCase.kt | 92f33f626907573cd9c8f3e543334d2d7d0c2144 | 1–55 |
| domain/src/commonMain/kotlin/com/sidr/launcher/domain/memory/resolution/ResolveCommandWithPreferenceUseCase.kt | 9ecc3304b6ce40072c1fe6826baf0e01a7609488 | 1–75 |
| data/repository/src/main/java/com/sidr/launcher/data/repository/ai/DefaultGenerativeRouter.kt | ca66a50c5613d411bef028c771fc9e5d366ed7dc | 1–61 |

## 4. Findings

F41-01 (HIGH) — Type-level separation is not host-semantic independence. FACT: PermissionModule:22–26 constructs AndroidPermissionChecker with ApplicationContext; RepositoryModule:17–27 binds installed-app and Android suggestion-target implementations. PermissionChecker:14–16 only declares status; AndroidPermissionChecker:30–46 maps two distinct purposes to ACCESS_FINE_LOCATION and returns GRANTED/DENIED. STATIC: a held platform permission cannot distinguish authorization for these purposes under that projection. A compatible signature on another host is insufficient to establish equivalent purpose scope, revocation or freshness. No bypass or actual unauthorized access demonstrated. Extends R31-A/B, R40-B/C.

F41-02 (HIGH) — The semantic universe of values is composition-dependent. FACT: SortProvidesModule:33–40 maps APP, DURATION, CLOCK_TIME, URL; no FILE entry. APP is injected; other entries use named resolver objects. STATIC: consumers using this particular map cannot obtain FILE via lookup; this does not prove no FILE operations elsewhere or that each resolver is pure. A shared type universe is larger than the installed resolver universe. Host-independent syntax and operational availability have different quantifiers. Extends R31-B, R39-C, R40-C.

F41-03 (HIGH) — A wired knowledge mechanism may still be unreachable. FACT: MemoryProvidesModule:52–53 wraps router; 67–79 constructs preference decorator with folding/catalog/store; 159–167 wraps it with alias decorator. ResolveCommandWithPreferenceUseCase:39–67 reads preference only for NeedsConfirmation, while alias decorator:37–52 reads alias only for Outcome(Unknown). STATIC: if upstream never returns Unknown for a class of inputs, the outer alias's fallback branch is unreachable for that class despite injection and storage. CP40 reports bare alias handling in upstream router; do not infer global dead code merely from comments. Composition order can preserve interface types while eliminating access to an acquired fact. Extends R39-C/R40-A/D.

F41-04 (HIGH) — Selecting interchangeable engines is weaker than failure-tolerant or semantically invariant generation. FACT: CloudEngine:12–14 and FallbackEngine:12–14 are qualifier declarations, not algorithms; DefaultGenerativeRouter:43–58 selects one engine inside flow, using connectivity/config/key and emitAll, with no catch-and-retry branch in that method. STATIC: selection does not prove fallback after selected-engine failure, result equivalence, causal model independence or non-egress. Qualifiers are a composition mechanism, not security labels. No provider invoked. Extends R39-A/D and R40-D/E.

F41-05 (MEDIUM/HIGH) — Single-instance binding does not establish transactionality, consistent time or stable knowledge. FACT: HistoryBindsModule:23–39 binds three history ports; MemoryBindsModule:25–42 binds three distinct memory ports; MemoryProvidesModule:81–155 exposes record/observe/delete/prune operations and shared injected stores. ClockModule:20–22 supplies Clock.systemUTC(). STATIC: scope annotations alone establish neither atomic transitions across stores nor monotonic clock behavior, consistent snapshots, causal provenance or time-of-use authority. An observation based on wall-clock time requires a separate temporal contract. No generated graph, DB transaction, or host time experiment. Extends R27-C, R33-D, R40-E.

F41-06 (MEDIUM) — A catalog is distinct from mediated effects. FACT: ActionBindsModule:17–23 binds DefaultActionCatalog to ActionCatalog; MemoryProvidesModule:67–79 injects it into preference resolution; resolver:54–66 uses descriptor risk/default CONFIRM and may produce AutoLaunch directive. STATIC: catalog risk is used in deciding resolution, but that is not itself execution permission or effect verification. Changes to catalog interpretation can change learned reachability. Extends R36-B, R38-C, R40-A.

## 5. Engineering candidates (not architecture decisions)

Explicit composition root; domain ports for storage, naming, permission observation, resolver registry, clock and generation. Injected common folding in preference resolution; explicit distinct memory categories; named engine bindings; capability-scoped resolver map. Preserve distinctions between adapter contract, composition selection, runtime availability and actual effect; no new design approved.

## 6. Scientific obligations (HYPOTHESIS, not novelty or formal proof)

R41-A — Host-semantic refinement. For host h let traces Tr_h(p,w), observation abstraction alpha_h and effect/authority relation E_h. Seek a common abstract contract S with alpha_h(Tr_h(p,w)) subseteq S(p,alpha_h(w)); define adequacy separately (which permitted abstract actions are realizable). A port signature is neither soundness nor adequacy. Purpose-index authority A(h,principal,purpose,e,t) should not be identified with one permission Boolean. Links R40-B/C, R31-B.

R41-B — Composition-indexed expressivity and epistemic reachability. For composition c, registry R_c and routing transition relation T_c, distinguish representable knowledge K, persisted knowledge P_c and operationally reachable K_c(u,w) = {k | some admissible T_c execution actually consults k}. Seek preservation of K_c under composition extension subject to intent/effect equivalence. Added decorator or registry member need not preserve previous reachability; R39-C/R40-A. Conceptual connection to LSM conservative extension and knowability, no equivalence theorem or changes to LSM.

R41-C — Engine substitution with observational contracts. Given engines e1,e2 and observation projections O_intent, O_effect, O_channel, define substitution relative to explicitly chosen projections and authorized contexts rather than interface equality. Distinguish selection policy sigma(w) from recovery policy rho(history,error), and characterize when replacement preserves admissible traces, causal lineage and disclosure. Links R39-A/D, R40-D/E.

R41-D — Temporal consistency of distributed knowledge. Define revisions r_i and observation times t_i for independent stores; seek necessary/sufficient conditions for a joint epistemic snapshot and valid effect authorization. Distinguish civil/wall time, monotonic elapsed time, revision order and happens-before. Singleton scope is not evidence of a consistent cut. Links R27, R33-D, R40-E.

Known bases: behavioral refinement, abstract interpretation, observational equivalence, access control and information flow, composition and trace semantics, consistent cuts. No literature/novelty determination; no EXPERIMENT or FORMAL result. Research hypotheses rather than universal claims.

## 7. Accounting and next

| Category | CP40 reconciled | Delta | CP41 |
|---|---:|---:|---:|
| CODE_PASS | 562 | +10 | 572 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 568 | +10 | 578 (61.82%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 367 | -10 | 357 (38.18%) |
| Total | 935 | 0 | 935 |

CP42: prioritize residual production host adapters and common runtime components, e.g. inventory index 117 JvmAgentSessionIdFactory, 143 AndroidAppBuildInfo, 154–156 common result/state/DI qualifiers, 159–160 loggers; follow actual dependencies and complete executable bodies. Queue canonical order is not research priority. Continue this chat if enough context; a new chat is advisable after CP42 or if queue processing context is constrained. No AR0.2 until AR0.1 complete and owner approval.

## 8. Integrity and limitations

Static source inspection, not executed tests, build, generated DI graph, device, network or formal proof. Historical ledger audit does not recertify each old implementation review. Matched ledger paths and SHA to pinned register, with CP25 corrected and re-read; did not individually refetch all 935 blobs. Prior source and register unchanged by source-to-parent comparison. No new design choice; autonomous scope decision: exact queue reconciliation and ten small related composition modules, corrected CP25 as separate overlay not new coverage. Prepare one new checkpoint blob on exact parent tree; compare candidate, verify sole parent, register and exact checkpoint blob/content, verify live ref, then advance non-force with expected parent and check again. Published SHA external to document.

## Appendix: exact CP41 residual queue (357 data rows, canonical immutable register order)

Index is zero-based data row. Each row reproduces path and blob SHA from SOURCE_REGISTER.tsv; size/mode remain in immutable register. All are unexamined in the reconciled overlay, not necessarily never referenced in earlier targeted cross-checks.

```tsv
index	path	blob_sha
0	.claude/settings.json	3ef24c3282e488211692cae7962d145aa2e2259d
1	.codegraph/.gitignore	d20c0fe4bdba98d3521079d2535222adddb2bf0c
2	.gitignore	f3bcc6ebe5185b445c325fa117f64e50d121a3ec
3	.kodik/hosting.toml	0dbd51b5ff0fa79d39a448dc0cacb09a348093d7
4	.kotlin/errors/errors-1781512088972.log	1219b509f098479c6674bbb228c2331631ac72f9
5	.mcp.json	0549a5119ca883769bf5457951f0d3e97f150eb1
6	AndroidManifest.xml	b83e0285fe3b944ed02fa7663877e4d3c52e0815
8	app/proguard-rules.pro	da1cbd29bc9ca9389e7bce6f5c4becd250f6ff3b
13	app/src/main/baseline-prof.txt	6ff80478b1b5dacc3fa4d5c773a07e1aa7cc6772
48	app/src/main/java/com/sidr/launcher/navigation/SidrTabScaffold.kt	6e4fbee7607b2a47ea2af4d09a29e1f644f10385
56	app/src/main/res/drawable/ic_launcher_foreground.xml	e87ce2770ea2522c5b0707f4cd23152b46ffa88c
57	app/src/main/res/drawable/ic_launcher_monochrome.xml	21e1cbf12035126a0f156f03b82e94acbbffe406
58	app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml	c78bee3b5389a6288c92bbb3c835771012efc2b3
59	app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml	c78bee3b5389a6288c92bbb3c835771012efc2b3
60	app/src/main/res/values-ru/strings.xml	39b07f873d06d8fbe6137e6c8616eb435bf45116
61	app/src/main/res/values-tr/strings.xml	092612cc9d71c87b3e503334d8cfc39d8105b980
62	app/src/main/res/values/colors.xml	caf47f5efdf3d6fe2efdf544093d1c62dd9f83c6
63	app/src/main/res/values/strings.xml	7f54c0279a95253bef065c1ec673b47b7a023f47
64	app/src/main/res/values/strings_locked.xml	b370b57e9f476f186b1ea5a523aebed40d215b23
65	app/src/main/res/values/styles.xml	84fa079dac07941b592c42275feebb649fbf5b3d
68	app/src/main/res/xml/locales_config.xml	49b86dcc53b5100edf6e97dca0800375a53d32eb
70	app/src/test/java/com/sidr/launcher/acceptance/DeviceDatabaseReadGuardTest.kt	5e296903ba77dce6ddb8fa50589b8d9459e5ebc1
92	app/src/test/java/com/sidr/launcher/context/ClaudeMdSizeGuardTest.kt	498010930e5fc57051db5192d6a7bc9107ec9296
93	app/src/test/java/com/sidr/launcher/context/DecisionsOrientationGuardTest.kt	748a7211ffb2a88aef8241f56d5231d8b17b6ac7
95	app/src/test/java/com/sidr/launcher/doctrine/DoctrineGuardTest.kt	cc11783b70048cabde0d753afd99e50b46cd5976
96	app/src/test/java/com/sidr/launcher/doctrine/DoctrineMatrixGuardTest.kt	2051b7bbb55b5dd23cb3b2192d5e209e3fb339f8
97	app/src/test/java/com/sidr/launcher/i18n/DomainIdentifierLeakGuardTest.kt	2b68278570397a156ec5aca42272c1f5f44feebe
98	app/src/test/java/com/sidr/launcher/i18n/HardcodedUiTextGuardTest.kt	78ec25382db49bfcc92614248695fedc0c16cd23
99	app/src/test/java/com/sidr/launcher/i18n/LocaleCompletenessGuardTest.kt	6efc3d356c0a12db23b5006183829ff4626776b9
100	app/src/test/java/com/sidr/launcher/i18n/StepStateWordDistinctnessGuardTest.kt	dbd7327ba7d228b6af284900f5b86ce00ca51116
101	app/src/test/java/com/sidr/launcher/i18n/StringSeamGuardTest.kt	c46e5b01757d90548e3a8ade1304213b38a6e96d
106	baselineprofile/build.gradle.kts	9149caee7a24d8c54bc22d16c385be75f04f799d
107	baselineprofile/src/main/java/com/sidr/launcher/baselineprofile/BaselineProfileGenerator.kt	9d97baf10811fc91545f749fb865f031715dc1d0
108	build.gradle.kts	186029bda5073b82c57cc36a620a1f45727c1090
117	consumer/jvm/src/main/kotlin/com/sidr/launcher/consumer/jvm/store/JvmAgentSessionIdFactory.kt	16796e19a53aea9027cc154e1b86ec2c8083857c
127	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/AgentLoopTest.kt	6c51ec6963d3c24ac7b3cf19267475f4eecc99aa
128	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/ConsoleHarnessTest.kt	d3ee0bbd5bb2938c59f28dbba32bff218420ca1e
129	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/ModuleIsolationTest.kt	ecccdf84af2947d126dfd2e16a5b0121c44823f0
130	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/bridge/JdkBridgeTransportTest.kt	6641382bfa9b2ec45d277f8a50e5d7e98fd5b054
131	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/bridge/SandboxFileSortTest.kt	dc8479eeef5c7ae37c2d771c59fd20394abdab74
132	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/bridge/SandboxMentionBinderTest.kt	e50104f01799b557ed87cdd2a9e2a90f21e6e850
135	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/store/JvmLearnedPlanStoreTest.kt	fb729dd86722c4005160985729954c8fb072ee58
136	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/text/JdkTextFoldingTest.kt	025cb918c14bbfcc282421874e7099134a2c45cf
137	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/tool/SandboxToolContractTest.kt	a9ff1e345fe3e15ba10aa6d508395428efb03824
138	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/tool/SandboxToolInversesTest.kt	cece9945ef2689ac4937abcd38bc8cd67d1467c2
139	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/tool/SandboxToolSourceTest.kt	a9b470127bf30730d53cfd0f912b6bbb61191850
140	consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/tool/SandboxToolWorkerTest.kt	131b97d8a372253fd06338448123fb616cdf242f
143	core/android/src/main/java/com/sidr/launcher/core/android/device/AndroidAppBuildInfo.kt	2d7a698f2fb108d7fe2d968a099a98456d46154a
154	core/common/src/main/java/com/sidr/launcher/core/common/UiError.kt	5b8deb3138b59d43bbc79f79964364bebc9a3bb4
155	core/common/src/main/java/com/sidr/launcher/core/common/UiState.kt	f6776a8bd33a02a18b86bae1e0b0954bb6e37dce
156	core/common/src/main/java/com/sidr/launcher/core/common/di/DispatcherQualifiers.kt	b3b2b80a72affae875aef242966a2610c6960bc8
159	core/common/src/main/java/com/sidr/launcher/core/common/result/NoOpResultLogger.kt	9f10503f38ef136420efd9f864a0ee23e64f4473
160	core/common/src/main/java/com/sidr/launcher/core/common/result/ResultLogger.kt	84eab4037494c7220e5778688ac1198aead9e0bc
162	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeActionCatalog.kt	1dff1d3689973dd4b945c67c8cd53b43632e1d25
163	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeActionExecutor.kt	b5f5ef033a465b9790b5878b68ddc5958d87fb01
165	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeAiProviderConfigRepository.kt	23dd8b4772f6755b52946aedb94ee8060698e6d0
166	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeAliasStore.kt	d51c2a8dd2276ae94de3c1f7a0496b149a815e4c
167	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeBridgeTransport.kt	e51884f125c698a293a41a619f4d544503e0bc49
169	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeConnectivityChecker.kt	44be4b34a8ad355f88478585a218f83b67a664ec
170	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeDeviceProfileCacheRepository.kt	a695e79cedcfd7035f25d51a11f602c2ec32589a
171	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeDeviceProfileProvider.kt	e26aaa3d163ebccbca225d9595a2bcde40175559
172	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeFeatureFlagRepository.kt	06282439cb649897fdcb1cea11045ca7ff26bebf
173	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeGenerativeAiEngine.kt	623cb56b49bd693cabfd97515173e35a03d33ea2
174	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeInstalledAppsRepository.kt	30cfbd8925307db33e2a8188a3f631e4bbbecc77
175	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeIntentMatchHistoryRepository.kt	b60dda7247f03100bd8f931a3ef11ae5593ff0b6
176	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeIntentMatcher.kt	5f9c7282c7601ed365e689c80a15dbd35c7897ee
177	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeLearnedPlanStore.kt	eeae6bdfe7bf155aa2e8d8e095b93a717aaedfdd
178	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeMentionBinder.kt	b9f49951dcb3ea76e5b30b4412613f9ef6a3386c
179	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeModelPlanner.kt	58ba807366101123aae13caa3e50f6ba32beacd4
180	core/testing/src/main/java/com/sidr/launcher/core/testing/FakePermissionChecker.kt	58fba72ec6f3b487b7ab9c57522b182e633a05bb
181	core/testing/src/main/java/com/sidr/launcher/core/testing/FakePermissionPrefsRepository.kt	db98c540a0232f09f8f9da39bdaf488259f4bacd
186	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeResolutionPreferenceStore.kt	b28e224acfbc4c6e39d082da8cf00929782ca59f
187	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeSecureSecretStore.kt	bd1f648a30ff12a3ed4e8c2900389a2b5cff26a5
189	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeSuggestionActionTargetResolver.kt	b7537b51cb47fdb82647b3d4f4ce932c7b083065
190	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeSuggestionEngine.kt	829fd35a8c1d492461fd2d6f94bf163665bf6ed5
191	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeSuggestionProvider.kt	620ae7af1af2580d815016f6b058c73dc272ff00
192	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeSuggestionRankingRepository.kt	90e849db4b6f9491c2748e05faa7cb5743d79a49
193	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeSuggestionScheduling.kt	326f48e24aed53b22247fac6954da4ce03ec4c0f
194	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeSuggestionsCacheRepository.kt	c85341473a92bf7e0dd35b1f5a2e3fdd621d28d7
195	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeToolExecutor.kt	9d959ddda1a245e81b9c457d1edc6a40c4982ae0
196	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeToolRegistry.kt	494f7bd26fddafb41dc11008175d222bd441635b
197	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeUsageHistoryRepository.kt	60f5c069f4bcc7a443b8f60e323448120bfee879
198	core/testing/src/main/java/com/sidr/launcher/core/testing/FakeUserPreferencesRepository.kt	1284637f97ebf76800ceddbc2b944669ed382c54
199	core/testing/src/main/java/com/sidr/launcher/core/testing/NoOpIntentMatcher.kt	8b31c131ac94e37018030d50317d08f43f5d153f
200	core/ui/OFL-IBMPlexSans.txt	c35c4c618fab33da8695177b3a6cefe0810b7b28
201	core/ui/OFL-JetBrainsMono.txt	39f39512196a1e3421c6cc66894a1546c4510381
203	core/ui/src/main/java/com/sidr/launcher/core/ui/component/AppTile.kt	ec7d911eaedd3c32b812b733f95d37bc7e91a8f3
204	core/ui/src/main/java/com/sidr/launcher/core/ui/component/CommandBar.kt	7cf5122d31db9971aa6f240e06e46dad8d811464
205	core/ui/src/main/java/com/sidr/launcher/core/ui/component/ConfirmActionCard.kt	ebbcb33e09847d28d73bdf0297390ae722876756
206	core/ui/src/main/java/com/sidr/launcher/core/ui/component/EmptyState.kt	2beccf6b1459e41ecd11026827b6b443bbe728ff
207	core/ui/src/main/java/com/sidr/launcher/core/ui/component/ErrorState.kt	2926333924503729698729ec5cf28f2c0d6b3e44
208	core/ui/src/main/java/com/sidr/launcher/core/ui/component/LearnedChoiceRow.kt	fdbfad10d84faa457ebbbbc15b49a33e75ac5ffa
210	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SectionHeader.kt	9c43f38d4a09ddd7c86dbfcfb461f93b47d3f619
213	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrAssistant.kt	27337ae8e1652947024e6e51dd1e2f397a197b84
214	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrButton.kt	1c2830a0654ff7d1ae6411519821847062494a61
215	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrChip.kt	a96baa6636192b2ee480e6cb2bfa5d035912bcc9
216	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrCommandPrompt.kt	7bd036ff0ebfda7e13b1de104c844a3d800438ef
217	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrContextMenu.kt	f0cb00fce2d3c32b198c0fa594ed2f34dd7bff4d
218	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrForgetGate.kt	d5774367095b703dae3344e7c7b25c65e764e9c4
219	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrIconButton.kt	f1c7696ea43c3de32d5164779eb94c059c56b7d9
220	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrMemoryDisclosure.kt	28f659f58dc695a2f893bda8a296ea0cda39eedd
221	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrMemoryItem.kt	38fee3cb50bd1472e0c08031112dd0fa47f16b6c
224	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrRow.kt	1e2092ac7db140f624ff0dc2f8b22d01837763a6
225	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrScaffold.kt	72146924100296f3bd64c06b41feb329069dd660
226	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrSearchField.kt	663f57daf6d95f6e2b1b06a5a1ff9b85cf26c413
227	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrTopBar.kt	c1df19e0f9410c62067c8d59f590cf579baa40a5
228	core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrUniversalInput.kt	5e793d945d1fd48b5147eae4459a05bcce5bbdf6
229	core/ui/src/main/java/com/sidr/launcher/core/ui/component/TopBarIcon.kt	fc0f9b72d602312ba581443f92cfc08a97739010
230	core/ui/src/main/java/com/sidr/launcher/core/ui/i18n/SidrStrings.kt	c7a8354a6169517cf068385e66cb0dcaeb26f83f
231	core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrDivider.kt	9b531cfec2cd23f4f37dd8722d6ea21008709d87
232	core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrFocusRing.kt	6562f9d248032ae661b6009e6c93da772c6ef65a
233	core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrProgress.kt	9f6f473f3597b2f35bfba9b3751ba199aeaa9765
234	core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrProvenanceLine.kt	842c2fd2908807adc41b3ae7d2defccb281e57e1
235	core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrStatusMarker.kt	228ad5702cf8bc29f5326e3584664c4013f4655c
236	core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrSurface.kt	9fbef6881bea78ff12d64b068914aed56d0c7a0b
237	core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrSystemLabel.kt	152035acb50a76653e421234b3069c1b7d3a6c51
238	core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrText.kt	97afbcba01f0357a081145a7af34fef3a1c35e21
239	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/Color.kt	09cd75c20cbd07cbcec39d9c06c12737f65462e7
240	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/Motion.kt	1f75b2b14b9dd2a3712fdc941a917e6f120207cd
241	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/Shape.kt	3e407a5821efc63d6edff150c8a4cb1a8530161c
242	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/SidrColors.kt	a910ce510668a121560427781d7c6fc8f64a96da
243	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/SidrTextStyles.kt	74d1264cb5737cda6f09cdd240f80ee2ca8e614b
244	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/Spacing.kt	77de37a23c44743dd42764c0548288e419f0fcc8
245	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/Strokes.kt	125a81b7a6164da4285540295c6c8bf1ff5b7523
246	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/Theme.kt	2077c66721de97269bc970f2ae78dfaf7b983778
247	core/ui/src/main/java/com/sidr/launcher/core/ui/theme/Type.kt	e6ee0da6068a597e91f10c01129fca5a6c1d45a2
248	core/ui/src/main/res/drawable/ic_assistant_24.xml	30c588835e6ca4736a4a1942834fb83fa15a5d35
249	core/ui/src/main/res/drawable/ic_mic_24.xml	1ffd70b7efa76579254df83cc0332a1aaf821aa4
250	core/ui/src/main/res/drawable/ic_terminal_24.xml	8945385eb46b41f6ee708038f6d7d6c25a0d449a
251	core/ui/src/main/res/font/ibm_plex_sans_bold.ttf	1d66b1a2e96d5e33d6f5fa8e81e76b4e5621d240
252	core/ui/src/main/res/font/ibm_plex_sans_medium.ttf	a3826c4e9ab3f2d6e64e0c9aea7122ea3431e174
253	core/ui/src/main/res/font/ibm_plex_sans_regular.ttf	bd6817d5202895da5ac4fad88de3da71e652881a
254	core/ui/src/main/res/font/ibm_plex_sans_semibold.ttf	09ec8cdae8208c26165db0c87da409cda8c26ae4
255	core/ui/src/main/res/font/jetbrains_mono_bold.ttf	8c93043de6454ad2d5575f0751150c6551d9c588
256	core/ui/src/main/res/font/jetbrains_mono_medium.ttf	97671156df256e850498054fdebcd41d74a65d6b
257	core/ui/src/main/res/font/jetbrains_mono_regular.ttf	dff66cc50702c75abd025dcf49f62a4dcc2d72de
258	core/ui/src/main/res/font/jetbrains_mono_semibold.ttf	a70e69bd21aa901f93ffa280f691cf513d13859d
259	core/ui/src/main/res/values-ru/strings.xml	5b42e98d241fc3f76b12b06a2d0b9245c771abf8
260	core/ui/src/main/res/values-tr/strings.xml	cce038a0d4fea7915d9e79fce4a8f5d0b914ad6f
261	core/ui/src/main/res/values/strings.xml	807bde40ff6c93b513ff1a483373dfde7e9939a2
262	core/ui/src/main/res/values/strings_locked.xml	a21585098ad8f5e92e1c190711593ddc2f36f094
263	core/ui/src/test/java/com/sidr/launcher/core/ui/component/AssistantGallery.kt	27aa6899936e6be0eee1fad545a1b9c3de64e00c
264	core/ui/src/test/java/com/sidr/launcher/core/ui/component/ControlGallery.kt	b4cd02da8fc12a9438476291db435bf313bd0a86
265	core/ui/src/test/java/com/sidr/launcher/core/ui/component/ControlsDependencyGuardTest.kt	52dd0e18c6dc6a4f80ffb05997d993dfeeefdc99
266	core/ui/src/test/java/com/sidr/launcher/core/ui/component/ControlsScreenshotTest.kt	83aebe39a883d93ab93e59973a12abfaec0bb419
267	core/ui/src/test/java/com/sidr/launcher/core/ui/component/MemoryGallery.kt	faff0663826db183f47ff887ba6a1e6b5c65bd50
269	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrActionGateTest.kt	3e909935c040e6e5990ae01b0c7376a64c378a85
271	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrAssistantScreenshotTest.kt	bd9873c12551aee81f4e25c31beb5c4894a1ff51
272	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrAssistantSemanticsTest.kt	ba9e6bf6c2f519cfde9e625b0755cb93b7c51788
273	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrButtonTest.kt	c56472c790857061f8ef3f872a89e1def81df636
274	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrChipTest.kt	bca06c42612b568949b08654a7f4b5ca58a1de70
275	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrMemoryScreenshotTest.kt	e2d265c942fe20fbb89e52d84ac07b36660fe0db
276	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrMemorySemanticsTest.kt	ab5c5f90ddef3684b0de7261e9652da7f512cd59
281	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrResultSurfaceScreenshotTest.kt	d5326a32fea182d3eff7698852866f383c8195ea
282	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrRowSemanticsTest.kt	87ba28072175dda7004b56cfcb56976a5104e7f6
283	core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrUniversalInputTest.kt	e01a3392c3f3b6cd7f97b16fe7ee71e8f4213ff7
284	core/ui/src/test/java/com/sidr/launcher/core/ui/i18n/PseudolocaleBarrierGuardTest.kt	1e546823a6c62b00de653fa46e9539fb0a513f3e
285	core/ui/src/test/java/com/sidr/launcher/core/ui/i18n/SidrStringsTest.kt	e5f4e40aa40417b4bf3c16d6992bab9dc3055098
286	core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/PrimitiveDependencyGuardTest.kt	d18108358a85bc94b71caa87346dea88e1628eeb
287	core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/PrimitiveGallery.kt	9c60b348fecb6959c4fd03afa2bbb77680ca6e81
288	core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/PrimitiveSemanticsTest.kt	18d6bb1f4838a5bad4f371fb6f5753c6be1914aa
289	core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/PrimitivesScreenshotTest.kt	ac486d16b9faf18cb617d1eeb76779fc146808e6
290	core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/ProvenanceFormatTest.kt	1af412e0a8bbf403fd9d2d2e961714f57da40908
291	core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/SidrStatusTest.kt	24d5d9bcc12688313f0c0f31185e91a5e5fc09b0
292	core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/SidrSurfaceToneTest.kt	bcde93de2c950db5c8c7f23346b625300fc636cb
293	core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/SidrTextRoleTest.kt	27b5f28610084d3b879cf4eba6d8191b41bf070a
294	core/ui/src/test/java/com/sidr/launcher/core/ui/theme/SidrThemePreviews.kt	cbe54f9b8d48f221234c0e204ef734a5371fa7dc
295	core/ui/src/test/java/com/sidr/launcher/core/ui/theme/SidrThemeTest.kt	005c3c722a02b1e052957965bc33a40cd7420ba4
296	core/ui/src/test/java/com/sidr/launcher/core/ui/theme/StrokesTest.kt	3010926b413078a676ba08b97fdf4a714e6e8ea5
297	core/ui/src/test/java/com/sidr/launcher/core/ui/theme/ThemeScreenshotTest.kt	b88d99b2557cfe9549d47bdd7680d469c280673e
298	core/ui/src/test/java/com/sidr/launcher/core/ui/theme/ThemeTokensTest.kt	2c9378984dee15622ff4c4b91d8e0190670121dc
299	core/ui/src/test/java/com/sidr/launcher/core/ui/theme/TypographyRoleTest.kt	4baa024b6020247686f37763260bd990667394e8
300	core/ui/src/test/resources/robolectric.properties	dba8216580882fa91d5e3ba471c2a3d293a9bf80
301	core/ui/src/test/screenshots/amber_sample_dark.png	12967c16b2c669d8f8ba6f11083937205893a567
302	core/ui/src/test/screenshots/amber_sample_light.png	55db0cd688bcebe90cd67775c63ae4e32e2b5871
303	core/ui/src/test/screenshots/assistant_dark.png	c3971bc0acba7653ec66d21b9176ee591d0115df
304	core/ui/src/test/screenshots/assistant_fontscale2.png	d311c6c3626054da0ac5cb16c59b56b25aa4f134
305	core/ui/src/test/screenshots/assistant_light.png	942444fe82a1243f611b50c216cacede88743ef1
306	core/ui/src/test/screenshots/assistant_pseudolocale.png	ed3dfc5da5edb51994b28de71606fe9793406fdb
307	core/ui/src/test/screenshots/assistant_rtl.png	8b1dd337bad03b0b8e246c8a69fcff4e3e15f268
308	core/ui/src/test/screenshots/context_menu.png	b7391ccbde3392ce969c7ed02381329c3c73ca47
309	core/ui/src/test/screenshots/controls_dark.png	8f4beac7ea15e88b03e07a10689c3b3849446f07
310	core/ui/src/test/screenshots/controls_fontscale2.png	659c2b8c452463f8236262300efeabb35795933c
311	core/ui/src/test/screenshots/controls_light.png	526cae1b7c033c8b19cbb5eb6f4d51124cc81f3b
312	core/ui/src/test/screenshots/controls_rtl.png	dc53595464e76f66e969f0d5592fe4cd68fb11de
313	core/ui/src/test/screenshots/green_sample_dark.png	6fafb2d2a95ba2efe04ca1903a59812282411094
314	core/ui/src/test/screenshots/green_sample_light.png	809c4535f2dae5c7658fe2d896e2759581b23f76
315	core/ui/src/test/screenshots/grey_sample_dark.png	0cc93b6ed9adc0c7e9311e96d6f2dc6a6ecca28a
316	core/ui/src/test/screenshots/grey_sample_light.png	8f57f09ff55cc0bac29a6233136dc1bb9a53ee78
317	core/ui/src/test/screenshots/harness_smoke.png	34040db0f63ca6154663d5992d5363cd4127f772
318	core/ui/src/test/screenshots/memory_dark.png	e04a1bf65db2204434dca484898c4813f66b36da
319	core/ui/src/test/screenshots/memory_fontscale2.png	e7b723a1fa3b6a4d79c586bc3cde7ee06922f983
320	core/ui/src/test/screenshots/memory_light.png	71ce369c77f9f1d680c99c46939fd7a0ab0db2ff
321	core/ui/src/test/screenshots/memory_rtl.png	8705324c75bbe82f0903a8b99963f2430292e711
327	core/ui/src/test/screenshots/preview_controls.png	5fe24cd76eb61623e3b39262f7b5fdf13fb5bee5
328	core/ui/src/test/screenshots/preview_controls_fontscale2.png	36bcd6ccda954a70e6638127b9f9d4e98f6d4d2a
329	core/ui/src/test/screenshots/preview_controls_light.png	8914837416804f7671af48be9fbe6e54b9af9f9f
330	core/ui/src/test/screenshots/preview_controls_rtl.png	aabc27c51ea3c5384bf3b8826519a9ba89ccd388
331	core/ui/src/test/screenshots/primitives_dark.png	d085a0202c6809d83e88bc0450646904a6d82aeb
332	core/ui/src/test/screenshots/primitives_fontscale2.png	898032d0d76a20dda106a6c1b979759e0e2b58fd
333	core/ui/src/test/screenshots/primitives_light.png	559554817d3d9e833c067b42a1a15233b35d4ae0
334	core/ui/src/test/screenshots/primitives_rtl.png	1eaab772c865fb4e6cbb5ec78018490c219ab7bd
335	core/ui/src/test/screenshots/result_surface_equal_actions.png	e6bbf88daa59752277564db0e5e85e6f367602bb
336	core/ui/src/test/screenshots/universal_input_idle.png	dfa44771b672f53841acdbfd456039f5316a2765
337	core/ui/src/test/screenshots/universal_input_light.png	ec32afbc4d9b8355de61012cf965df2fe818c275
338	core/ui/src/test/screenshots/universal_input_typing.png	8c8ef7725470a4bf9750c729e95d9ee8357e4b43
339	data/ai-cloud/build.gradle.kts	a85d5a5d09b2e22a0ae3a05df909533436706c02
342	data/ai-cloud/src/test/java/com/sidr/launcher/data/aicloud/OpenAiCompatibleBridgeTransportTest.kt	8da99f0e3bf03b913442e53fd7c2bb08a6645068
358	data/repository/build.gradle.kts	ff2da6f18f2bd9b1f416e435b26ed0c7e8838b47
359	data/repository/schemas/.gitkeep	525b1ce3e7001e6a5cbaf5021995773dc0a8b194
360	data/repository/schemas/com.sidr.launcher.data.repository.db.SidrDatabase/1.json	28ea40cd41a9595e4099cdd24f21991da4605ce2
361	data/repository/schemas/com.sidr.launcher.data.repository.db.SidrDatabase/2.json	6e7da2a2ae9f528c43c603d5409f0945257b0446
362	data/repository/schemas/com.sidr.launcher.data.repository.db.SidrDatabase/3.json	363add3629fe7e3503c18f9cf7c21e0590207da8
363	data/repository/schemas/com.sidr.launcher.data.repository.db.SidrDatabase/4.json	cc34f61c59184920189700c4560467677fb1835a
364	data/repository/schemas/com.sidr.launcher.data.repository.db.SidrDatabase/5.json	2af361ae054882925a3307e9b1ea01761d74fd44
367	data/repository/src/main/AndroidManifest.xml	cc947c56799598205b8fb518f3ba95843c1bab71
369	data/repository/src/main/java/com/sidr/launcher/data/repository/action/DefaultActionCatalog.kt	7fa46e8d84e4b29d1f4b60ffeba29983b095e611
402	data/repository/src/main/java/com/sidr/launcher/data/repository/db/IntentMatchHistoryRepositoryImpl.kt	add04d00af76368091e624499dd3981ff5b3f5e1
405	data/repository/src/main/java/com/sidr/launcher/data/repository/db/RoomColumnNames.kt	625d0d1e7b286e1126d1e8094ad7f077034c3cd0
409	data/repository/src/main/java/com/sidr/launcher/data/repository/db/converter/IntentMatchTypeConverter.kt	79d5a8eb6ea8b00ac6a11599456e6f7c76fec1d5
411	data/repository/src/main/java/com/sidr/launcher/data/repository/db/dao/AliasDao.kt	d060a3b8dd71ae3423b48b29babf7818cb6629df
413	data/repository/src/main/java/com/sidr/launcher/data/repository/db/dao/IntentMatchDao.kt	476de9fb6093b57045dcff383ec2473aedebecb5
420	data/repository/src/main/java/com/sidr/launcher/data/repository/db/entity/AliasEntity.kt	84e9325700e96da81019497dae20f20734232b76
422	data/repository/src/main/java/com/sidr/launcher/data/repository/db/entity/IntentMatchEntity.kt	3032a07be86da1ff5deb9c7d4384619db6554bda
423	data/repository/src/main/java/com/sidr/launcher/data/repository/db/entity/LearnedPlanEntity.kt	599574c72f599e819e33470fecde9f93e8388b74
424	data/repository/src/main/java/com/sidr/launcher/data/repository/db/entity/ResolutionPreferenceEntity.kt	626cfd1c0c8c2a178b795a7847fd4f62c696a971
426	data/repository/src/main/java/com/sidr/launcher/data/repository/db/mapper/AliasMapper.kt	44cdd995c1424373a16b28f7dac7bf87dc9cb28d
428	data/repository/src/main/java/com/sidr/launcher/data/repository/db/mapper/IntentMatchMapper.kt	e13e79f4a72c3d9172c33a950d60492dbd0e875d
456	data/repository/src/test/java/com/sidr/launcher/data/repository/action/DefaultActionCatalogTest.kt	594823a2b5b2d84012610f376545288a5ce33dd7
457	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AgentActingSeamTest.kt	87cb1cbb9f4e7a546552d5a2f7e37828752ab0fb
458	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AgentAtRestGuardTest.kt	0720b8174e5251d1eed0a770ecf3836c3be0fe28
460	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AppSortResolverTest.kt	a66bd176e792be1fd716fd8ce49b1d94496549d1
461	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AppTargetResolverTest.kt	9ba49db13ce174c98490d8cceaeed462dbb7aa11
462	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AppTargetsFixture.kt	9d63acc4908c49fbd9666142ab27d9a8c1083e20
463	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AuthoredToolDescriptionsTest.kt	6e5c566972fb7de7296536556968fbd7db6c2709
465	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/DeviceMentionBinderTest.kt	fc509c811dd638e73cd381088745f92f1c616e16
467	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/FreeTextGoalEndToEndTest.kt	22582aa49f32c5c9a1faa48f6a9d52c0e91b4ad2
468	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/LearnedPlanSeamTest.kt	562dd1196d67fdb6ae4153e5bef19feb6e875a41
470	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/SelectionDeclineMeasurement.kt	eab27f8cfdf346384a75a57a27320505215f8539
471	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ShortcutStalenessEndToEndTest.kt	9c78d0f5d9262d1dbf276652a23d9d7aedaad497
472	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/SortResolversFixture.kt	090a8b235c7121ebab1231dca8372325959dcdfb
473	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/SystemIntentToolContractTest.kt	dc699878e428ae035c23bb485808b8e40695203a
474	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/SystemIntentToolSourceTest.kt	3ba42d75e8ced4b2fee2afbadd57a83cdfa29b81
475	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/SystemIntentToolWorkerTest.kt	2a660c0f1d132fe255359ff9215286b7ce295836
476	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/Tier0IntentToolSourceTest.kt	ee43d8dd9060c4602bde8ce97bef722367b1b83e
477	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/Tier0IntentToolWorkerTest.kt	9cc6619f5080bcf978582b47902f0832f44ef8a0
478	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/Tier0ToolExecutionEndToEndTest.kt	966f36c006a7dc2ba4dbe306fcec02ac5cfefbc9
479	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ToolArgumentSortGuardTest.kt	8d765c2db3026bdf301c87751f757e011bac773c
480	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ToolInverseCatalogTest.kt	a425cb07d1b6fa7391301c9ea15e82967d991b5e
481	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ToolMatchPlannerTest.kt	41d6e9c9b585e0eba455623840a4836d1fd9a848
487	data/repository/src/test/java/com/sidr/launcher/data/repository/agent/memory/MemoryToolSourceTest.kt	c119d2b9c0417e4c11a283f6152df7340fceb1bc
498	data/repository/src/test/java/com/sidr/launcher/data/repository/db/AliasDaoTest.kt	95c208258899d40d867a42d9f6a8389d2d9793af
499	data/repository/src/test/java/com/sidr/launcher/data/repository/db/AliasStoreImplTest.kt	244fbce2b44792af8b95a2c0b931d72f81fcec0a
500	data/repository/src/test/java/com/sidr/launcher/data/repository/db/IntentMatchHistoryRepositoryImplTest.kt	7ed583bb47794e7db349200c5780307daddbdf3e
501	data/repository/src/test/java/com/sidr/launcher/data/repository/db/LearnedPlanStoreImplTest.kt	07a04850bb5d839cb5736540ac5e6c82a6a6b037
503	data/repository/src/test/java/com/sidr/launcher/data/repository/db/ResolutionPreferenceDaoTest.kt	b778c77d58fdae3ed60672a463ac27bdfc4adfee
504	data/repository/src/test/java/com/sidr/launcher/data/repository/db/ResolutionPreferenceStoreImplTest.kt	c0bf0c807bbca698c3cbe6a3f5cab7c0c848dbc0
505	data/repository/src/test/java/com/sidr/launcher/data/repository/db/RoomColumnNamesGuardTest.kt	39e7cd85cbc034f76afc9cb908806c88f537a8ae
508	data/repository/src/test/java/com/sidr/launcher/data/repository/intent/FastPathLocaleGuardTest.kt	7177d57aea561d11402702b9d72715b66444edb4
509	data/repository/src/test/java/com/sidr/launcher/data/repository/intent/FastPathOverflowSeamTest.kt	5cda9e899084c50270d39ca829641ce33df80857
510	data/repository/src/test/java/com/sidr/launcher/data/repository/intent/MissingAppToModelSeamTest.kt	c16012720b1c9b5a7f1feaea6171ad5313d238b9
511	data/repository/src/test/java/com/sidr/launcher/data/repository/intent/RuleBasedIntentMatcherTest.kt	c23c4f9b563ff9e8b7050130c782a15280bc5316
516	data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/PreferencesTestSupport.kt	3f751fe4500611acdfc236fae1617780f94f8b4c
517	data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/PrivacyInventoryGuardTest.kt	566a277a74ea64aa3688cf2e63598baf5e10bd30
519	data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/UserPreferencesRepositoryImplTest.kt	90ee7941bc7264b9a2fc5db2b718a120da2910ac
526	data/repository/src/test/java/com/sidr/launcher/data/repository/text/IcuTextFoldingTest.kt	8d84f1042eb8d695099ea133ac80d9d361361ecc
527	data/repository/src/test/resources/b15/.gitignore	543fec7f01597c10adb3f0a63708c9fd70adea3a
528	data/repository/src/test/resources/robolectric.properties	979b5eebcf6c90ce5be12452aa155aaf797a083e
715	domain/src/jvmTest/kotlin/com/sidr/launcher/domain/ai/bridge/BridgeFixtures.kt	0b12dd5070ecbdb3b113c19968893e3ee44bbfa4
726	domain/src/jvmTest/kotlin/com/sidr/launcher/domain/intent/ExecuteActionUseCaseTest.kt	7894f90cb5e671e51bc345627efea0fe34b5956b
732	domain/src/jvmTest/kotlin/com/sidr/launcher/domain/memory/AgentOutcomePassThroughTest.kt	924839124ca4ec39bf458f34f6c20d0e483886dc
739	domain/src/jvmTest/kotlin/com/sidr/launcher/domain/memory/plan/LearnedPlanFixtures.kt	4792802af7f759da749f86ecfe04d068e803d7d1
750	domain/src/jvmTest/kotlin/com/sidr/launcher/domain/memory/resolution/ResolveCommandWithPreferenceUseCaseTest.kt	21669c9ea4e92bd4c3639fb70080b3c99f9948b2
763	domain/src/jvmTest/kotlin/com/sidr/launcher/domain/text/AppNameMatcherTest.kt	8afbfc066d8f0be3fa29d5d951498ca233399e7a
769	feature/assistant/build.gradle.kts	1e2f6796c74f0289119d64fc70b642105dcd6b23
774	feature/assistant/src/main/res/values-ru/strings.xml	71ec32ef3d7339b4df32b3309958d1b1dfeafb95
775	feature/assistant/src/main/res/values-ru/strings_locked.xml	47648817e5d0f6fa816a540d6e359f0e22a1d6e7
776	feature/assistant/src/main/res/values-tr/strings.xml	daa802a94605f1006303c27ca72f902b3fc1d7e3
777	feature/assistant/src/main/res/values-tr/strings_locked.xml	413889adc9b2c6391eccfa9e57727996d2882b75
778	feature/assistant/src/main/res/values/strings.xml	a1f8dc2841b050b8bcc011788f571b67129418a8
779	feature/assistant/src/main/res/values/strings_locked.xml	3ff6dbc5ef1a1455b833d9daa842ca2598790898
780	feature/assistant/src/test/java/com/sidr/launcher/feature/assistant/AssistantPresentationTest.kt	257871c381f9ec51a31893547f873b0c7acc9854
781	feature/assistant/src/test/java/com/sidr/launcher/feature/assistant/AssistantProviderKeyFieldTest.kt	b5c191d00396df8ae8487b5bd2dfdfc4e3dd02c1
782	feature/assistant/src/test/java/com/sidr/launcher/feature/assistant/AssistantScreenTest.kt	7b82f54d51072eb12c4d1f30cf5c61eff10da6b6
783	feature/assistant/src/test/java/com/sidr/launcher/feature/assistant/AssistantStrings.kt	e287e40a703b4042bc572b8bceecf0da1294c71b
785	feature/launcher/build.gradle.kts	1c6de2f6f3243c8a6113f8e28c820946c1f8020f
786	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/AppDrawerScreen.kt	5e9ad421fad6f243f62d4a0cbb2d80eb49640968
787	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/AppDrawerUiState.kt	b22d1283526362e57efa93d1c20c8941294257ee
788	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/AppDrawerViewModel.kt	df3a333961b3a497d5991c37dee8be00da024ec2
789	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/AppIcon.kt	edb2341a4c65fad63345068d81678d1c6b638afe
790	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/CommandFeedback.kt	4ac4bf6cf4a3c624b460f2c17fe6327f42d8d7ef
791	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/FavoritesPicker.kt	4d260f0b8adf9e915939225cb2daae37b53c466d
797	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherDevConsole.kt	02faae5d3eeeec64ec6624d386a6999f232b0531
798	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherPresentation.kt	469898d1f12e3c0ab9191ab92eed495d8a66d1ca
801	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherUiState.kt	957dd229e7b7a643fa91897f95dfec5eb0812f12
809	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/learned/LearnedCommandsScreen.kt	cfe4c83d371173f1e57335dbf7c617a9be754644
810	feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/learned/LearnedCommandsViewModel.kt	1297bd93f3cc2de3cc9c3ef712feb40e76c98b3c
816	feature/launcher/src/main/res/values-ru/strings.xml	6e7f1333e1fa82bd0da4f465839715fa55b766de
817	feature/launcher/src/main/res/values-ru/strings_locked.xml	e27ab65f7023b6517f9b760edffc2a26875bdf88
818	feature/launcher/src/main/res/values-tr/strings.xml	cfbe941c5d7d358970cd3500a5d43b50e9c33887
819	feature/launcher/src/main/res/values-tr/strings_locked.xml	27f423f61a365731484b248c3656b328216f3701
820	feature/launcher/src/main/res/values/strings.xml	02d88aca3950e9765e27751da5df2e53bd77cf06
821	feature/launcher/src/main/res/values/strings_locked.xml	3fbdae719e587812076ac56933806f5a727602fd
822	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/AgentUseCaseFixtures.kt	ccd589ea981677550c8aab9df59cbd8ebb3b1c54
823	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/AppDrawerGroupingTest.kt	0141f4c879da42833b8b706c65b32d066a6fd723
824	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/AppDrawerViewModelTest.kt	e36399753478a75ccf0b268b1cc1ee804fba584c
826	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/InterpretationSurfaceTest.kt	235d6a334571324ef8d13f535ba047d2c2349489
828	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherPresentationTest.kt	2a4b0969bd35ebc98df2353742c5a874e4c5e8b8
829	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherScreenAgentProvenanceTest.kt	f6106474a59ec688b6e5656141ffd8b195c8baa9
830	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherScreenFavoritesTest.kt	4d2cbd6c25efa15301ac5d5ed93486fe0bb86f58
831	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherScreenInterpretationTest.kt	167b172d53e6b30483fe2fe64ba2f97feb0439fe
834	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/MethodLabelCoverageTest.kt	cb1b368259da687e41c2808db92143d357d10401
846	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/learned/LearnedCommandsScreenForgetGateTest.kt	79ae81381f402ed99b20c877131e8b6e0a836bff
847	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/learned/LearnedCommandsScreenStepLineTest.kt	3e650f54f272a6a50d0ecc949dbabc034941b1b9
848	feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/learned/LearnedCommandsViewModelTest.kt	78fb95c95a49d66b6a636716bb70ccf6618aa291
858	feature/permission_education/src/main/res/values-ru/strings.xml	78b91ea9aba3917e8a9df086d6523df69efa1b94
860	feature/permission_education/src/main/res/values-tr/strings.xml	77588103d4860a984a067f93985a57a3291fb9d6
862	feature/permission_education/src/main/res/values/strings.xml	b5f679401f0c5dcad9f54a1aa921ea0464538c67
881	feature/settings/build.gradle.kts	0da3edff865f5f560d8d96932ac6d3f72b2b6ccf
882	feature/settings/src/main/java/com/sidr/launcher/feature/settings/AliasMemoryUiModel.kt	d972cfadbbcb51c1c7fe9c63bb65e7adc40b1c01
883	feature/settings/src/main/java/com/sidr/launcher/feature/settings/AliasesScreen.kt	d3c7300284087fe1c38f581506baaff157bb586c
884	feature/settings/src/main/java/com/sidr/launcher/feature/settings/AliasesViewModel.kt	b8df1ab5a77ca89d234b4bd1230bfacab58b441e
885	feature/settings/src/main/java/com/sidr/launcher/feature/settings/LearnedChoiceMemoryUiModel.kt	22d74973e9bea152c52877c4209286df90ad6b2d
886	feature/settings/src/main/java/com/sidr/launcher/feature/settings/LearnedChoicesScreen.kt	ee2b11046e1253d53c716b220424b323b7a87443
887	feature/settings/src/main/java/com/sidr/launcher/feature/settings/LearnedChoicesViewModel.kt	dcf71f7d8174308a63b5246cc344aa7c3f109586
888	feature/settings/src/main/java/com/sidr/launcher/feature/settings/SettingsLabels.kt	79696b1498e9af6b98b3c0de94c66c8c3e89bce8
898	feature/settings/src/test/java/com/sidr/launcher/feature/settings/AliasesScreenTest.kt	2b727e4793b0999050cc02d4c323290ec522b25a
899	feature/settings/src/test/java/com/sidr/launcher/feature/settings/AliasesViewModelTest.kt	573d20a7163274b35a70e3731071366a78fedd94
900	feature/settings/src/test/java/com/sidr/launcher/feature/settings/LearnedChoicesViewModelTest.kt	132f0b69717558aef09b883f29d532edbfd74fab
902	feature/suggestions/build.gradle.kts	9c057fefcc81778d1a6700c35b165b9f899ff0dd
904	gradle.properties	e3eb43b1a0c0312f3cf45c6526667a77f3d19a0a
906	gradle/wrapper/gradle-wrapper.jar	a4b76b9530d66f5e68d973ea569d8e19de379189
908	gradlew	f5feea6d6b116baaca5a2642d4d9fa1f47d574a7
909	gradlew.bat	9b42019c7915b971238526075306ffba3b666dd5
910	libs.versions.toml	e3e58ef05c5e3496ab0fed3bc8448cc0bd7448c4
912	tools/claude/codegraph-prompt-hook-cases.json	a9e605145242ac67fae5140c96a1246c1125b2d0
913	tools/claude/codegraph-prompt-hook-test.sh	4028ca868a853ee8b9753e7b0d83075942aa372c
914	tools/claude/codegraph-prompt-hook.sh	adac14c6960ea39ae6bac4e6905d694acfb02a6c
915	tools/claude/guard-bash-cases.json	68bcbe6aa962f8a95d7ad4f62dad6c7f4b552b8a
916	tools/claude/guard-bash-test.sh	67c362deeb7f5a8b29f8f108a5cd243fd7f25a6c
917	tools/claude/guard-bash.sh	fc60aa3062c68df83d8e3eaf9bf2c9842869d6b5
918	tools/device/pull-agent-db.sh	6a863800f7b737b005899614e5acd93437a80d0a
919	tools/gate.sh	51424dc78b337e5456bd0913e0bf31c8e5baf48e
920	tools/measure-bridge-transport.sh	aa7310c6a929c78059cf2f34faf1adf308ceefa1
921	tools/nlu/data/intents.jsonl	7ca4272709e7dd6e186965715a24327929f0ba00
922	tools/nlu/data/labels.json	c2f9c5bd2843949e20c206c2706f5936097cd3ad
923	tools/nlu/data/test.jsonl	6ae6665356c9913db28e966fe000751b8fe89a70
924	tools/nlu/data/train.jsonl	45af55cb4203c00b2e6f58c790b727b7d11c8979
925	tools/nlu/data/val.jsonl	c67d38c07f1fd1ac091a210effeef337ef057337
926	tools/nlu/gen_golden_vectors.py	efb0784f85cfde47c785e8e62b5c9684704ff9da
927	tools/nlu/generate.py	a7cae000200cf53a95dee50ef8f7a3d1d2c6b44d
928	tools/nlu/golden_tokenization.json	ba36a08fc82153e4d48df442004a02844ff68261
929	tools/nlu/golden_tokenization.txt	21e462ccfe53652492b253692d0ba19cd51fbd1b
930	tools/nlu/make_placeholder_model.py	9879ada6e9920775c9b83fee859305b997e9c3cc
931	tools/nlu/train_export.py	40209f9c7e44f3f7864660ef5876e0289c4d2663
932	tools/nlu/validate.py	fc8991e963a8137e94d3c4484eea3f57ffaf7c3c
933	tools/nlu/vocab.mini.txt	8e9a871d70f2103d5519317381d4ab73cf6277fb
```
