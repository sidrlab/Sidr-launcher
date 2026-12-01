# AR0.1 — checkpoint 29: navigation epochs, execution lifetime and host measurement validity

## 1. Status and provenance

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 6b2f375e43304a031bc234ada4873fe17d6f1456, tree d5f2863261a62104c5e0691880a86aa1a0d38bf4. Branch SidrOS matched at entry and before candidate construction. Immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f. Recovered README, CP01–28 headings/status/research tasks and relevant ledger entries, read CP01, CP16, CP28 in full and CP19 relevant findings. Retrieved all prior documents to check candidate ledger rows in bounded batches; no full re-review of all their substantive arguments. Seven new complete text-source/configuration passes, one extended partial, no promotion. AppNavHost already CODE_PASS in CP19; it and its navigation guards (CP18) are revisited without recount. FACT = source observation; STATIC = conditional inference; HYPOTHESIS = proposed research obligation. No new execution or formal proof.

## 2. Reconstructed architecture

LauncherActivity increments homeResetSignal on every received new intent (91–95). AppNavHost handles this signal and tab switches by keeping Home as stack base (75–80,175–180,225–229); footer and tab-bar clicks call NavController directly (148–154). LauncherViewModel exposes Channel.BUFFERED.receiveAsFlow, uses trySend and does not inspect its result (152–176). Home's event collection is a composition-scoped LaunchedEffect (AppNavHost 236–242); its command, voice, app and agent coordinators use viewModelScope (LauncherViewModel 184–187,196–200,296–312,402–405,426–431). Learning also has applicationScope (297,403). Thus presentation lifecycle, VM lifetime, application jobs, durable agent record and external effects are separate boundaries. Existing source does not demonstrate a global supervisor that unifies them. Host probes are diagnostic instrumentation, not runtime mediation.

## 3. Findings

### F29-01 — Navigation event transport lacks a causal destination witness
FACT: NavigationEvent.kt:8–14 contains only NavigateTo(route:String) or NavigateBack. LauncherViewModel.kt:153–176 has a buffered channel and ignores trySend result. AppNavHost.kt:194–213 applies the route or pops current stack, without checking source entry, operation identity or generation. Home collection is tied to composition, not a separate durable delivery protocol (236–242).
STATIC: if Home's collector stops while its VM survives, an accepted buffered event may be consumed on later composition and change a stack no longer matching the original gesture. A full/closed channel may reject trySend without an explicit delivery error; receiving and successfully applying are also separate. Actual transition/disposal and timing depend on framework behavior; no reproduced stale navigation, lost event or unconditional delivery guarantee. Refines F19-04 and F28-04.

### F29-02 — UI navigation and execution revocation are not equivalent
FACT: AppNavHost.kt:75–80,148–154,175–180,225–229 directly navigate without commandSession.supersedeWaitingCommand; LauncherViewModel.kt:169–172 only calls that method via navigateByUser. CP28 established pending-command cancellation does not cover independent confirmed-start jobs; CP27 established separate session coordinator ownership. Home is retained by noninclusive popUpTo. Home viewModelScope is passed into the coordinator and command session.
STATIC: leaving a visible screen, popping a destination, cancelling a command coroutine, revoking a session's effect rights and acknowledging a durable cancellation are distinct transitions. A retained Home VM can continue work even if a Home reset occurred. A session tied only to that VM may conversely stop on destruction while a durable session record remains. Neither behavior is a universal background-execution specification. Evaluate policy for each operation rather than cancel all work on navigation. Device/runtime verification pending.

### F29-03 — Navigation guards verify lexical wiring, not temporal guarantees
FACT: AppNavHostReentryGuardTest.kt:10–48 checks source substrings, e.g. LaunchedEffect(homeResetSignal), navigateHome and manifest singleTop. AppNavHostLoggingGuardTest.kt:11–28 filters lines with Log. and searches selected textual patterns. LauncherViewModelTest.kt:1269–1315,1373–1386,1715–1741,2948–3032,3298–3305 establishes authored assertions about event payloads with active first()/collect consumers. Lines 2965–3005 check no navigation before Run for two navigation readings.
STATIC: these checks can pass without exercising stack, disappearing/reappearing collectors, queued stale navigation, duplicate Home resets, event rejection, process recreation or framework logging. Encoding assertion 2948–2959 is not an Android round-trip experiment. A source-string check for a reset function does not establish its behavior under concurrent event delivery. No tests run.

### F29-04 — A transient VM field is not proof of non-retention of route data
FACT: Routes.kt:16–50 percent-encodes assistant prompt UTF-8 bytes into route strings. AppNavHost.kt:309–324 registers a nullable argument and reads it from backStackEntry.arguments. Fallback logging is payload-free in this helper (199–205); no explicit argument consumption/wipe there. CP18 previously identified the retention question.
STATIC: percent encoding is transport encoding, not confidentiality. Avoid inferring that prompt is never persisted from absence of SavedStateHandle in AssistantViewModel; navigation argument lifecycle is a separate mechanism. No claim that Android actually persisted this prompt or logged it externally.

### F29-05 — VM tests strengthen local temporal evidence but use selected schedules and fixture boundaries
FACT: LauncherViewModelTest.kt:199–390 uses StandardTestDispatcher, fake store/registry/executor and independently constructed SupervisorJob recording/application scopes. 405–465 bridge harness separately creates router flags (localOnlyMode=false) while passing fakeFlagRepo to VM and separate connectivity checker. 655–759 holds reload behind CompletableDeferred and tests adjacent retry calls; 906–1052 tests staged app-list/cache/refresh gates; 1650–1676 checks two adjacent pins and failed write; 2242–2300 requires subscription before calculation. 765–814 reuses SavedStateHandle between constructed VMs. 1464–1478 asserts one executor call and no VM usage write.
STATIC: explicit gates are useful causal evidence when executed, but StandardTestDispatcher plus two sequential calls is not an exhaustive concurrency model; two VMs sharing a handle is not actual process death. Independently supplied flags and connectivity permit fixture states that may differ from production DI. No VM-scoped job destruction or real lifecycle transition is exercised by those particular bodies; do not generalize across the unreviewed full test suite. Test design rather than test-run result.

### F29-06 — Candidate selection, authorization and external execution remain distinct
FACT: LauncherViewModelTest.kt:1956–1983 tests WEB selection clearing learning token; 2107–2124 asserts out-of-candidate tap records no preference; 2162–2197 seeds three prior choices and checks preferred launch plus preference row count. That latter count alone does not distinguish an in-place modification of the same row. 2756–2808 constructs model interpretations with value origins, choice candidates and fingerprint; 3154–3290 selected assertions cover two picks in order, Run blocked until both, and head uninstall pick/later launch learning. 3589–3678 tests unresolved target starting a session with no model ask; the fixture's goal text says uninstall while its pending invocation uses LAUNCH_APP (3590–3592), so it does not establish actual uninstall semantics.
STATIC: candidate membership, binding, recorded preference, authority and effect correctness require distinct independent oracles. Repeated choice evidence is not itself a general right to execute. Refines R13-C, R15-C, R28-C. No defect reproduced.

### F29-07 — Observed disappearance of a card is not agent termination evidence
FACT: LauncherViewModelTest.kt:3873–3912 expects a direct model-started session to carry the mark, dismissal to clear it, and a simple completed fake web search to remove the card. 3917–4018 expects undoable, multistep and look-only sessions to stay. The actual VM state/card and trace/effect are different observables (CP27/28).
STATIC: UI cardinality and visibility cannot determine number of live sessions, persistence or actual world-state changes. A host-independent interface needs an explicit mapping of visible work to durable session identities and terminal evidence. No global supervisor or cross-host portability claimed.

### F29-08 — A host measurement can have real effects despite being called a test
FACT: LauncherAppsProbe.kt:20–77 logs package/UID, role permission, shortcut query VALUE/NULL/EXCEPTION, package inventory and sampled labels/IDs, then calls startShortcut on the first enabled shortcut. Tier0IntentProbe.kt:65–88 logs identity/action/data/extras and starts activities; 138–146 refuses two protected package names before issuing uninstall intent; other targets allowed. No assertions of expected behavior in these methods. ShortcutCatalogDumpProbe.kt:53–78,97–118 does not launch activities; it reads the production adapter/repository and logs names or app package/label, counts and end markers.
STATIC: diagnostic execution needs an explicit authority and data-handling boundary; a read-only catalog dump is distinct from effectful measurements. An Android test method name is not a sandbox. Package inventory, labels, arguments and exception strings can expose user/context information; no actual leak or probe invocation in this review. Do not run effectful methods indiscriminately.

### F29-09 — Production correspondence is versioned, not implied by a probe's intent
FACT: Tier0IntentProbe.kt:100–111 sends EXTRA_SKIP_UI=false; adjacent comment states the production worker now uses true. This is a source mismatch with the claimed production-shaped measurement, pending direct worker confirmation at exact SHA. 246–281 manually creates catalog/source and uses production ShortcutToolIds.PREFIX; comments 234–244 describe archived log predating corrected predicate, not newly verified measurement. 298–316 takes arbitrary supplied texts and logs match/decline but contains no independent expected-output oracle. 65–68 logs package and UID without rejecting unexpected identity.
STATIC: probe code, production code, caller role/permission, input, host version and archived evidence must be linked explicitly; changing any semantic parameter may invalidate transfer of earlier observations. Returned normally is dispatch evidence, not effect confirmation. Measurement is not a formal proof nor evidence of all hosts.

### F29-10 — Diagnostic fixture provenance and build portability are separate
FACT: ShortcutCatalogDumpProbe.kt:55–78 logs an empty catalog as either no HOME role or no published names; count/end markers aid completeness but do not prove origin or integrity; 101–117 distinguishes failure from success for app list. Two dumps are separate methods without shared revision. core/common/build.gradle.kts:1–13 and core/testing/build.gradle.kts:1–15 are Kotlin JVM, toolchain 17; common depends on coroutines and javax.inject, testing on domain, coroutines, JUnit4 and coroutine test. gradle/wrapper/gradle-wrapper.properties:1–7 pins Gradle 9.5.0 URL and validateDistributionUrl=true, no distributionSha256Sum in this file. app/src/test/resources/bridge-measure/.gitignore:1–3 ignores corpus.tsv, models.txt and report*.
STATIC: a non-Android JVM module seam is useful but not evidence of independently buildable OS runtime on all hosts. URL validation is not an explicitly pinned expected ZIP digest in this file. Ignored fixture/report names imply a local acquisition/provenance obligation, not that those files cannot exist elsewhere or are guaranteed private. No build, download or binary integrity check performed.

## 4. Engineering candidates

- Typed navigation event port decouples feature VM from NavController; refine delivery/identity semantics without prematurely choosing host.
- Noninclusive stack normalization and singleTop are useful UI mechanisms, not session lifecycle management.
- Explicit temporal gates, controlled fake clocks, negative effect assertions and candidate membership checks in test fixtures.
- Distinct read-only and effectful probes; app-identity measurement, structured JSON rows, counts/end markers, explicit NULL/EXCEPTION distinctions.
- JVM-only common/test modules and explicit toolchain version; verify portability by build and host conformance, not module names.

## 5. Scientific research obligations (not architecture decisions)

R29-A — Navigation causal consistency (extends R28-A/R19-A). Let v=(entryId,epoch) denote presentation authority, g operation identity, e event. Candidate safety: ApplyNav(e,v) implies Owner(e)=v at linearization, or a separately authorized global transition. Define Accepted, Delivered, Applied, Rejected, Expired and acknowledged as distinct predicates; explore buffered delivery and exactly-once logical application under lifecycle changes. Durable background result can be published to g without stealing foreground v. Counterexample schedule: enqueue e under v0, leave v0, activate v1, consume e without an epoch check. This is an abstract trace, not observed runtime.

R29-B — Product lifecycle semantics. Represent state as (V,P,S,A,W) for presentation, process/VM, durable session, authority and external world. Distinguish hide(V), dispose(P), revoke(A), cancel(S), observe(W). For a chosen policy, establish no-new-effect after revocation linearization, subject to explicit already-dispatched/unknown effects. Study refinement of Android and future hosts to that model; relates R14-B, R27-A/C, R28-A/E. No selected scheduler or kernel.

R29-C — Experimental transfer and noninterference. Let measurement M(p,h,i,c) depend on probe revision p, host h, caller authority i and configuration c. Transfer to production implementation q for property Q requires equivalence/refinement of relevant trace projection, not merely common API name. Record semantic parameters, inputs and result provenance, and bound log projection to authorized observation. Probe alarm mismatch and archived-prefix comment supply candidate differential experiments; no new historical reproduction. Relates R25-D and R26-D/E.

R29-D — Discriminating test adequacy. For property Q on traces, harness oracle O is insufficient if exists t_good,t_bad with Q differing and O equal. For chosen test domains construct mutants/schedules for stale queued navigation, rejected sends, duplicate learning write with unchanged row count, confirmed start after new command, scope destruction, effect-before-persistence and fixture-policy divergence. Separate counterexample to an oracle from counterexample to production implementation. Relates R21-07, R26-B, R27-E, R28-D.

R29-E — Observational completeness of capability census. Separate Unknown, Unavailable(reason), Empty(coverage), and Snapshot(entries,revision). For two independently acquired snapshots C and A, require declared temporal compatibility before measuring resolver decline rates over their join. Study provenance minimization, reproducible acquisition and adversarial labels under explicit authority. Relates R12-A, R22-A and R26-C.

## 6. Immutable per-file overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `app/src/androidTest/java/com/sidr/launcher/probe/LauncherAppsProbe.kt` | `7760448dc5fa7108836d32eac102d6eecb608ccc` | CODE_PASS | Complete 1–81: identity, permission/query observation, sample and real shortcut dispatch. |
| `app/src/androidTest/java/com/sidr/launcher/probe/ShortcutCatalogDumpProbe.kt` | `54cd674255e5f09dc84f36ccaa7d4ecf6622bf06` | CODE_PASS | Complete 1–125: production adapter/catalog and installed-app read, JSON logs, completion and failure semantics. |
| `app/src/androidTest/java/com/sidr/launcher/probe/Tier0IntentProbe.kt` | `d5766c0b679295c632be125733d4732b5944927e` | CODE_PASS | Complete 1–325: effectful intent probes, identity and precondition logs, manual adapter wiring, selector measurement. |
| `core/common/build.gradle.kts` | `6850af5ac21da22e35e013c501f47b2231d451ac` | CODE_PASS | Complete 1–14: JVM 17, coroutine and annotation deps. |
| `core/testing/build.gradle.kts` | `db56d28960e80b439c51db7be0e99f1c66671781` | CODE_PASS | Complete 1–16: JVM 17 and test fixture dependency boundary. |
| `gradle/wrapper/gradle-wrapper.properties` | `1a704683a00238cd4d05f55dd79bdc7614d90f4c` | CODE_PASS | Complete 1–8: wrapper config, URL/version, timeout, no explicit digest. Text config, not binary wrapper inspection. |
| `app/src/test/resources/bridge-measure/.gitignore` | `6769b11532f68e78010cb356d27a0a0e702eb4d1` | CODE_PASS | Complete 1–4: ignored measurement input/output patterns. Classified as text configuration, not binary artifact. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherViewModelTest.kt` | `ed72aa5a7e025fa430cae451fc373b888e0ec6a7` | PARTIAL (extended; no increment) | All CP28 omitted intervals retrieved from pinned source. Executable-text pass (comments filtered) 1–800,1530–1565,2100–2329,2756–2809,3586–3650,3705–3739,4020–4029. Selected declarations/assertions and synchronization/interaction lines (not complete body pass) 801–1550,1551–2329,2948–3309,3440–3469,3586–3739,3858–4029. First two extracts output-capped; tails revisited at 1530–1565 and 2100–2329. CP16 outline and CP28 ranges remain applicable. No full status claim. |

All new entries match immutable inventory and were PENDING there. No matching prior per-file overlay row across CP01–28; CP01 initial 12 domain files do not include candidates. Revisited without count: AppNavHost.kt 52e0cae745b5abfd647a2cdd95342a5c475a6f75 (CP19 CODE_PASS); navigation guards 9f544f360ce9b5348cb4a176f1a9dadd1b3011f1 and dc553b51b4eb316bb9ac9d42ceb5e9d7adaa502a (CP18 CODE_PASS); LauncherActivity, NavigationEvent, Routes, LauncherViewModel selected wiring; CP27/28 coordinator and command evidence. No exhaustive independent reconciliation of all prior overlays.

## 7. Cumulative accounting

| Category | CP28 | Delta | CP29 | Percent |
|---|---:|---:|---:|---:|
| Primary (CODE_PASS + ARTIFACT_PASS) | 509 | +7 | 516 | 55.19% |
| Partial only | 25 | 0 | 25 | 2.67% |
| Unexamined | 401 | -7 | 394 | 42.14% |
| Total | 935 | 0 | 935 | 100.00% |

510 text/source passes + 6 artifact passes. 10 findings, 5 research directions. Inherited counts not independently exhaustively reconciled. SOURCE_REGISTER remains immutable; overlay is the increment.

## 8. Limits and next checkpoint

No tests, probes, builds, provider calls, binary downloads, runtime interleavings, formal proofs or external novelty survey. Retrieved omitted VM test ranges, but large sections were inspected via selected assertions/interaction lines rather than every executable line; explicitly not claiming complete semantic research of that file. Status retained PARTIAL as requested. This checkpoint emphasizes actual navigation and instrumentation/configuration, not a full pass of remaining production platform adapters. CP30: complete executable-body scrutiny of remaining VM-test intervals if needed for final closure, preserve partial status until separately justified; inspect actual Tier0IntentToolWorker at pinned SHA against probe parameter, build task/fixture handling and remaining host adapters/guard tests. Prioritize unexamined paths rather than repeat full passes. Add a lifecycle trace test plan covering disappearance/re-entry, home reset, queue rejection and effect-before-persistence. No AR0.2 without owner approval. No replacement architecture or novelty conclusion. Continuing in this conversation is possible for a bounded CP30; switch if context becomes excessive.

## 9. Integrity

Only add CHECKPOINT_29.md. Candidate created from exact parent tree, inspect parent/diff before non-force conditional ref update, verify branch head, diff and register afterward. No modifications to production, tests, configurations, resources or previous documents. Published commit SHA and verification results reported externally.
