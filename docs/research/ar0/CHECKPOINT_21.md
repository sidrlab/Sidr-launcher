# AR0.1 — checkpoint 21: temporal projections, user authority and the limits of executable test evidence

## 1. Status and provenance

OPEN. Source under examination: `2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6`. Research control parent: `0d45b4960da3f32b266736b9245dacebbf77cbd1`. Branch SidrOS matched this SHA at the start. Immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f contains 935 entries (its header refers to the original inventory baseline 7afb441fa9c639243bb73154d8ca52972ea2bbfb; source retrieval for this checkpoint uses the explicitly pinned source). Reviewed CP01–20 headings, cumulative accounting and candidate-path occurrences; CP20 read in full. Candidate blob SHA values match the original register. 13 additional executable-code passes (3 production, 10 test sources), including promotion of LauncherAppList.kt from PARTIAL. No other partial added. Prior source passes used for cross-check, not counted twice. Inherited cumulative baseline is not an independent exhaustive re-audit of earlier conclusions.

Evidence convention: **FACT** = directly observed implementation or executable test assertion; **STATIC** = conditional scenario derived from code, not executed; **HYPOTHESIS** = research candidate; **DYNAMIC** and **FORMAL** = no new results. Test source inspection never means a passing test. Historical architecture statements and comments are not evidence of runtime guarantees.

## 2. Scope

Complete the CP20 suggestion/profile test follow-up and the app inventory, usage projection, preferences and favorites seam. Read all executable bodies of the 13 files in the ledger. Re-read specific previously examined implementation paths to evaluate the tests. Preview/permission/voice and broader build configuration are deferred to CP22 rather than included as superficial scans.

## 3. Actual mechanisms

- LauncherAppList maintains nullable raw load result and eagerly combines that result, history records, suggestion state and preferences into UI state. Null yields a shell with cached suggestion labels; failed inventory yields an error; successful nonempty inventory is reordered by history and projected into favorites. It injects a clock function. Load cancels the previous job and launches repository fetch; retry clears raw result then loads.
- InstalledAppsRepositoryImpl queries Android MAIN/LAUNCHER activities and maps package, label, activity name; no package-level deduplication at this seam. SecurityException maps to PermissionDenied, other Exception to UnknownError.
- deriveFavorites selects distinct installed pinned packages first, then eligible history entries not pinned or hidden, subject to a 14-day lower timestamp bound. The combined list is capped by favoritesCount. FavoriteEdits separately changes pin/hide lists. Usage records are not mutated by these transformations.
- UserPreferencesRepositoryImpl reads DataStore snapshots; update writes a supplied preference snapshot through PreferencesMapper. LauncherAppList.dismissSetupHint reads first snapshot, modifies one field and sends the resulting snapshot back.
- SuggestionEngineImpl tests exercise provider composition, permission-denial degradation, supported-action filtering, deduplication, bounded projection and fake persistence. Additional tests cover provider fixtures, ranking repository via in-memory Room, cache repository reopen and bounds, resource classifier and deliberately lossy cache mapping.
- UsageRecordingActionExecutorTest covers the post-dispatch recording decorator using fakes and one real worker/use-case/resolver chain with fake host execution.

## 4. Findings and source evidence

### F21-01 — Reactive projection is not a clock-driven temporal invariant
**FACT:** LauncherAppList.kt:83–119 combines four flows and calls nowMs() only when transforming an emission; 180–208 filters automatic favorites with lastUsedEpochMs >= nowMs - 14 days. No timer/clock flow appears in this combine. The exact threshold is inclusive.
**STATIC:** For an installed, unpinned, unhidden app with timestamp t, at a computation time t+14d it remains eligible. If none of the input flows subsequently emits, the stored state can continue to display it at t+14d+epsilon. Future timestamps are also eligible (no upper bound). A new input emission can recalculate eligibility. This is not a measured screen failure, nor a claim about all other UI refresh triggers. LauncherAppListFavoritesTest.kt:43–54 validates discrete snapshots at 13, 14, 15 and 40 days, not passive expiration.
**Implication:** Temporal policies require explicit evaluation time and a liveness contract for reevaluation.

### F21-02 — User authority has a bounded and conditional projection
**FACT:** LauncherAppList.kt:197–208 deduplicates pinned identifiers, excludes unavailable packages, filters hidden only in automatic candidates, and takes the first favoritesCount. FavoriteEdits.kt:11–29 removes hidden status on new pin and removes pin on hide; existing-pin early return does not repair a contradictory snapshot. Tests LauncherAppListFavoritesTest.kt:29–41, 66–110 cover ordering, hide/unhide, unavailable pins and cap.
**STATIC:** With four installed pinned packages and cap three, the fourth is absent despite explicit pin; zero hides every pin. This is intentionally asserted by tests at 100–110. If a contradictory stored snapshot lists the same package pinned and hidden, pinned wins in deriveFavorites. The normal edit path avoids the contradiction for fresh edits from consistent state, but this is not validation of all persisted input states.
**Implication:** Distinguish user intent, eligibility, capacity and representation. Do not interpret absence from UI as consent withdrawal or loss of intent.

### F21-03 — Distinct host identities are collapsed at different granularities
**FACT:** InstalledAppsRepositoryImpl.kt:25–46 enumerates launchable activities and retains activityName. LauncherAppList.kt:144–155 maps usage by package; 198–206 maps installed activities by package and selects one using associateBy. Two distinct activity descriptors under one package share history; favorites pick the last matching element of the supplied list. Grid can keep both. No package deduplication in the repository. LauncherAppListFavoritesTest.kt:16–27 fixtures have one activity per package.
**STATIC:** Given two visible activities under the same package, their grid ranking evidence is identical while one is represented in a favorite; selected representative can depend on inventory order. No live PackageManager experiment. No conclusion that every device exposes multiple such activities.
**Implication:** Portable resource identity should distinguish namespace, logical application, action endpoint and authority.

### F21-04 — Presentation fallback collapses evidence state
**FACT:** LauncherAppList.kt:67–74 and 83–99 substitutes default preferences and empty usage on flow errors; raw null is represented as UiState.Success shell; raw error as UiState.Error; successful empty inventory as UiState.Empty. InstalledAppsRepositoryImpl.kt:47–53 labels any caught SecurityException QUERY_ALL_PACKAGES without inspecting its cause. UserPreferencesRepositoryImpl.kt:25–28 maps IOException to empty preferences; other exceptions propagate.
**STATIC:** For a successful inventory, a history stream failure and genuine absence of history can yield identical app ordering/favorites. Null raw inventory and a loaded snapshot may produce different evidence despite both labeled Success. No claim that downstream presentation cannot expose other diagnostics.
**Implication:** Separate epistemic status (unknown, unavailable, denied, empty, stale) from application data and presentation readiness.

### F21-05 — Cancellation is a request, not a commit fence
**FACT:** LauncherAppList.kt:121–139 calls cancel(), then launches a replacement; no join, revision, or generation check before assigning rawAppsResult.value. InstalledAppsRepositoryImpl.kt:22–54 uses withContext, performs synchronous PackageManager query, catches Exception inside its body.
**STATIC:** At the general repository-interface boundary, if an old implementation fails to cooperate with cancellation and returns a result after the replacement publishes, no explicit version fence in LauncherAppList prevents a stale publication. This is conditional on execution/dispatcher semantics; the concrete withContext path may suppress delivery on cancellation. No reproduction, and no assertion that the concrete Android adapter exhibits the schedule. The favorites tests exercise pure projection, not overlapping loads.
**Implication:** A portable scheduler must separate cancellation signaling, quiescence and permission to publish.

### F21-06 — Snapshot edits can overwrite independent user choices
**FACT:** LauncherAppList.kt:163–175 reads a preferences snapshot, then writes copy(setupHintDismissed=true); UserPreferencesRepositoryImpl.kt:30–37 passes the entire snapshot to a DataStore edit; PreferencesMapper.kt:53–61 writes favorites count, pinned/hidden and setup-hint fields from that snapshot.
**STATIC:** Assume A reads P0, B commits a new favorites list P1, then A commits P0 with only the hint bit changed. The fields shared by the mapper can revert B's change. Serialization of the individual edits does not make the earlier read-plus-modify sequence atomic. No concurrent datastore run; no claim of a tested race or all callers being vulnerable.
**Implication:** User choices should be modeled as intent-scoped mutations or versioned transactions, not merely entire copied snapshots.

### F21-07 — Test discrimination: the dedup fixture does not distinguish raw-score ranking
**FACT:** SuggestionEngineImplTest.kt:189–237 compares RECENT_USAGE 0.5 with FREQUENT_USAGE 0.9 and expects FREQUENT_USAGE. SuggestionRanker.kt:45–58,62–83 weights by source/time; in this pair both raw and weighted order favor FREQUENT_USAGE (0.855 > 0.5).
**STATIC:** A mutant deduplicating by raw score rather than weighted score also satisfies this pair's asserted winner; this test alone cannot distinguish the two algorithms, regardless of its explanatory comment. A discriminating fixture could use recent 0.98 vs frequent 1.0: raw favors frequent, weighted favors recent (0.98 > 0.95). This is a proposed fixture, not an implemented test or mutation experiment. Other ranker tests may already distinguish them; not a suite-wide inadequacy claim.
**Implication:** Test evidence must be classified by the competing hypotheses its oracle excludes, not merely its assertion count.

### F21-08 — Coverage of degradation is narrower than resilience and privacy
**FACT:** SuggestionEngineImplTest.kt:52–65 fixes aiSuggestionsEnabled=true and defaults to fakes; 67–101 checks projected ranking values and cached pair; 103–149 uses real calendar/location providers against fake denial and fake offline providers; 151–187 tests target filter; 239–272 tests bounded result. SuggestionEngineImpl.kt:70–103,122–147 has additional flag-off, exception, cancellation and typed persistence-failure branches.
**FACT (scope):** No dedicated test in this file exercises a transition from enabled to disabled, out-of-order overlapping refresh, failing persistence, provider timeout, or actual network isolation. Its round-trip is against fake repositories and does not assert ranking timestamp at 86–91. TimeOfDaySuggestionProviderTest.kt:21–55 tests fake resolved vendor anchors and unresolved fallback; UsageSuggestionProviderTest.kt:27–65 separates recency/frequency and empty history, but not malformed/future time or policy reuse. These are useful local fixtures, not proofs of host availability or privacy noninterference.
**Implication:** Evidence-preserving degradation must distinguish unavailable, denied, absent and failed observations.

### F21-09 — Persistence and resource tests specify deliberate abstractions, not end-to-end guarantees
**FACT:** SuggestionRankingRepositoryImplTest.kt:32–100 sets up in-memory Room, exercises upsert, raw score order and sequential cap pruning. SuggestionsCacheRepositoryImplTest.kt:37–74 and DeviceProfileCacheRepositoryImplTest.kt:38–71 reopen a temporary DataStore using different coroutine scopes in the same test process; they check a narrow round-trip, bounds or clear. They do not start or kill an OS process.
**FACT:** DeviceProfileCacheMappingTest.kt:11–31 explicitly expects HIGH_END and MID_RANGE both restore as MID_RANGE; DeviceProfileClassifierTest.kt:11–59 explicitly expects missing thermal signal to be thermalOk, batteryOk to negate power saver, and sample classification thresholds.
**STATIC:** The tests, if passing, enforce these coarse decisions, not full profile preservation or actual resource safety. Sequential cap coverage is not a concurrent cap invariant. Clean reopen is not crash-consistent recovery evidence.
**Implication:** Specify which properties a cache must preserve for downstream decisions; evidence quality and unknown resource values must remain distinguishable.

### F21-10 — Execution acknowledgement and learning acknowledgement differ
**FACT:** UsageRecordingActionExecutor.kt:30–46 delegates first and conditionally records successful launch; reads usage flag after delegation, propagates CancellationException, ignores other throwable and the result of recordLaunch. UsageRecordingActionExecutorTest.kt:47–121 covers success/failure/off/non-launch/typed recording failure/flag exception/cancellation; 127–157 covers one fake delegate call, one fake record and an integrated real worker/use-case/resolver chain with a fake delegate.
**STATIC:** Delegate can return Success, then cancellation in the recording phase prevents the caller receiving that Success. This does not undo the already acknowledged host effect. Retry semantics could duplicate an effect without idempotency/receipt protocol; no actual duplication observed. Typed history write failure need not change action result. The test at 109–121 explicitly checks cancellation propagation, not effect rollback, and its fake launch does not demonstrate actual Android activity use.
**Implication:** Separate effect commitment, caller acknowledgement and memory recording; no learning evidence inferred from dispatch alone.

## 5. Engineering mechanisms worth retaining as research material

- Pure, clock-injected derived state and separate user edits (testable independent of a model).
- Distinct explicit preference and inferred-use pathways; capacity-limited projection.
- Host resource descriptor adapter and action anchor resolution.
- Narrow durable cache projections, bounded history, and observable fallback shell.
- Post-execution observation decorator and compositional fake-host fixtures.
- Testable seam between scoring, capability eligibility and projection.

These are candidates for analysis, not selection of Kotlin, Android or any final architecture.

## 6. Research tasks

**R21-A — Temporal validity and projection liveness.** HYPOTHESIS: model a decision projection P(S,t) and observable UI U(t). For a validity predicate V(x,S,t), distinguish snapshot soundness (x in P(S,t) implies V at evaluation time) from live soundness (x in U(t) implies V at observation time). The code supplies a conditional counterexample to the latter for automatic favorites if input emissions cease after evaluation. Investigate necessary scheduling assumptions, expiry notifications, bounded staleness and monotonic vs wall-clock time. Explicit pins require a separate eligibility predicate; no global theorem claimed.

**R21-B — Authority-preserving bounded views and identity.** Study preservation of explicit user choices under capacity, unavailable endpoints, contradictory edits, package/endpoint identity and versioned mutations. Separate reversible presentation exclusion from intent deletion.

**R21-C — Evidence-discriminating tests.** For a property h and competing implementations h', characterize an oracle's discriminating ability via their different observable traces under a test input. Ranker example F21-07 supplies a candidate counterexample to treating test count as evidential coverage. Combine targeted mutations, time schedules and failure injection; no mutation run or proof conducted.

**R21-D — Effect/acknowledgement/memory consistency.** Study causal receipts, separate execution and observation outcome types, revisioned publication and idempotent retries, including cancellation after a possible irreversible external effect. No design commitment or claim of novel theorem.

## 7. Limitations and open obligations

Only static source inspection. No compilation, JUnit/Robolectric/Room/DataStore test execution, device run, actual host effect, mutation testing, concurrency experiment or formal proof. No external Android/library contract treated as established beyond the code. Prior reports used for accounting and research continuity only; not as independent evidence. Full transitive dependency analysis, all call sites, lifecycle observation and clock semantics remain open. Earlier partials remain outstanding except LauncherAppList. The narrower checkpoint boundary was selected autonomously to keep the usage/projection/test evidence coherent; preview, voice, permission education and build checks are deferred, not declared completed.

## 8. Per-file ledger overlay

All listed blobs were fetched at source SHA 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6 and match the immutable inventory. CODE_PASS means complete initial executable-code reading, not semantic acceptance.

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherAppList.kt` | `eeb05a4a33588027f20af6b5103dac9f22d1fd20` | CODE_PASS (promoted from CP20 PARTIAL) | 48–208: reactive projection, load, snapshot edit, pure favorites. |
| `data/repository/src/main/java/com/sidr/launcher/data/repository/InstalledAppsRepositoryImpl.kt` | `73ca05f30b9ad28edd87c8247e887f56afd54a78` | CODE_PASS | 17–54: activity-level inventory, label sort and error mapping. |
| `data/repository/src/main/java/com/sidr/launcher/data/repository/preferences/UserPreferencesRepositoryImpl.kt` | `10d7a1abef2c3b5f5b0f08c4ece6c04f5d41adc6` | CODE_PASS | 20–38: snapshot read/write, IOException mapping. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherAppListFavoritesTest.kt` | `cc29625de43bdf16dba1e82cf5c7f619666a308b` | CODE_PASS | 16–115: snapshot authority, cap, freshness and edits; no live expiration. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/suggestions/SuggestionEngineImplTest.kt` | `5147c50e1d2c645050413de54ebb2db39ae854fe` | CODE_PASS | 50–272: fake persistence, denial, filter, non-discriminating dedup pair, cap. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/suggestions/TimeOfDaySuggestionProviderTest.kt` | `d43512202352e296c212474ed2d99a30476eb61c` | CODE_PASS | 21–56: fake vendor anchors, unresolved targets. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/suggestions/UsageSuggestionProviderTest.kt` | `a3776fe82e90efbb9e97fa447017754d7cacc029` | CODE_PASS | 24–65: distinct recency/frequency paths, empty history. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/db/SuggestionRankingRepositoryImplTest.kt` | `9f14b9197eeacfab4dc83e010a6c8e673f9308f7` | CODE_PASS | 27–101: in-memory Room, sequential raw-score cap. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/SuggestionsCacheRepositoryImplTest.kt` | `793c1c3975894bf12ff90cc62d04effd43fbd3ba` | CODE_PASS | 22–74: same-process reopen, special characters, bounded cache. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/DeviceProfileCacheRepositoryImplTest.kt` | `24f975efb1efece5b89c6ccbb956425eb3e5de98` | CODE_PASS | 23–72: null/reopen/clear, no OS restart. |
| `core/android/src/test/java/com/sidr/launcher/core/android/device/DeviceProfileCacheMappingTest.kt` | `0061e7654218d5cad14107b300771775962dd51a` | CODE_PASS | 11–32: explicit lossy projection assertions. |
| `core/android/src/test/java/com/sidr/launcher/core/android/device/DeviceProfileClassifierTest.kt` | `1b267848fdd1b7b16dc7d7f676ca807f7fbcafc8` | CODE_PASS | 11–59: sample classifier thresholds, unknown thermal, power-save mapping. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/intent/UsageRecordingActionExecutorTest.kt` | `c842e89390029a199081f564df0cf913aadb35b7` | CODE_PASS | 38–157: fake launch/record, cancellation, integrated worker path. |

Revalidated without count change: SuggestionEngineImpl.kt (798a80345d080c85a02cedf8ddb39711cfd26618, CP20); domain SuggestionRanker.kt (6e9f2a28d7298cc00aabce243150368b98d97bc3, CP06); domain FavoriteEdits.kt (3cab787db7abd03db03d2fd96e949246005d845b, commonMain first pass CP06); UsageRecordingActionExecutor.kt (eaafe1f2534a980d528507655a04677359803998, CP09); targeted PreferencesMapper.kt (07a20f3dbfa3e5d7e9fd1e53eba437e69af84abe, previously examined mapping, lines 31–61). Source links may be formed as /blob/2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6/<path>#L<start>-L<end>.

## 9. Cumulative AR0.1 accounting

| Category | CP20 | Delta | CP21 | Percent |
|---|---:|---:|---:|---:|
| Initial CODE_PASS | 403 | +13 | 416 | 44.49% |
| Partial only | 31 | -1 | 30 | 3.21% |
| Unexamined | 501 | -12 | 489 | 52.30% |
| Total | 935 | 0 | 935 | 100.00% |

Ten new finding identifiers, four research tasks. Domain test inventory unchanged. No new dynamic or formal results.

## 10. Next checkpoint

CP22: inspect actual preview screen bodies and tests, permission education/voice and related resource adapters, then continue outstanding partial launcher concurrency/presentation and build configurations as capacity permits. Keep original source SHA and immutable inventory, overlay new evidence only. AR0.1 remains OPEN; no AR0.2, implementation or final architecture decision.

## 11. Integrity procedure

Create a single added research document on top of the explicit research parent. Verify candidate commit comparison shows only this new path, then update branch without replacing unrelated work; verify published head and comparison. No existing source, test, configuration, register or earlier document is edited. The resulting commit SHA and actual verification are reported after publication rather than guessed inside this file.
