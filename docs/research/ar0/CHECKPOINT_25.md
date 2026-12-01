# AR0.1 — checkpoint 25: numerical service assurance, evidence provenance and reproducibility

## 1. Status and provenance

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 3bfe86684ef779bf07fd768d0965f538c5d77137, parent tree 28eaf75bb28944cdf9bca6b77b590fb37b5dc122. Branch SidrOS matched at start and before writing. Immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f; 935 inventory entries. Recovered README methodology, CP01–24 headings/accounting and candidate-path occurrences, CP24 in full, relevant CP08/19/23 evidence. No independent exhaustive re-audit of earlier checkpoints. Eleven new files and one promotion from CP08 TEST_SCAN, for 12 CODE_PASS increments. All ledger blobs match pinned source and original inventory. Prior production files consulted again, not counted. FACT = directly observed implementation/configuration/assertion/comment (comment claim separately attributed); STATIC = conditional source-level consequence; HYPOTHESIS = research candidate; no DYNAMIC or FORMAL results.

## 2. Actual architecture

The domain snapshots setup, time and location zone, emits a matching same-day cache, calls an abstract calculator with location/method/school/date, records provenance and emits fresh computation or explicitly stale/unavailable result. Android adapter delegates numerical work to adhan2 and adapts absolute instants, without deriving the date itself. Golden tests exercise fixed input tuples; DST tests convert returned instants via java.time; scripted fakes test orchestration without calculating actual times. The ordinary preference store is provided as a singleton at the Android composition root, and both prayer repository/cache bind to it; atomic edits do not encompass a complete cross-suspension calculation. The offline city-data generator is a separate build-time Python utility downloading a mutable upstream dataset and writing a compressed asset. The regular UI resources present guarantees concerning privacy, deletion and timezone. This is evidence about one deterministic service, not a preselected architecture for SidrOS.

## 3. Findings

### F25-01 — Recalculation success is not independent verification
FACT: GetPrayerContextUseCase.kt:76–98 labels any calculator Success VERIFIED_CURRENT, creates provenance from requested setup and the previously captured clock; it does not compare result.value.dateInLocationTz with today. FakePrayerCalculator.kt:26–40 returns its scripted result verbatim; GetPrayerContextUseCaseTest.kt:107–155 asserts schedule equality, provenance and freshness, including success despite cache write failure. AdhanPrayerCalculator.kt:53–71 copies requested date into the result.
STATIC: a conforming port implementation returning Success with a wrong-day schedule, or a schedule with correct labels but wrong instants, can receive VERIFIED_CURRENT and be cached. This is a contract counterexample, not evidence that the current numerical adapter returns such data. Fresh computation, structural validity, accuracy, and independent certification are different predicates.

### F25-02 — Golden-oracle provenance is heterogeneous and coverage selected
FACT: AdhanPrayerCalculatorGoldenTest.kt:51–130 documents official table for Istanbul, third-party computational sources for Makkah, London and Kazan, and independent recomputations claimed in comments for discrepant Asr values. Lines 69–79 and 94–109 explicitly record selecting dates to avoid high-latitude disagreement and matching the specified high-latitude convention. Lines 151–309 contain four full five-prayer-plus-sunrise fixtures and a Hanafi Asr case. Only three named method keys are covered numerically. The broader catalog success test was studied at CP23.
STATIC: fixed examples can establish local regression expectations if executed, not uniform accuracy for all methods, dates or locations. Selection conditioned on agreement reduces representativeness for the disputed regimes; choosing a convention is a legitimate specification decision but is not independent evidence of accuracy of every convention. The source comments describe previous cross-checks, not independently audited evidence in CP25. No external tables, source snapshots, astronomical calculation or upstream library version were independently verified here.

### F25-03 — Time-only tolerance weakens the advertised numeric bound
FACT: GoldenTest.kt:318–342 converts epoch to LocalTime (loses date), calculates Duration.between(expected, actual).abs().toMinutes(), then accepts <= 2. At 172 only the Istanbul case separately checks schedule.dateInLocationTz metadata; other cases primarily check time-of-day. The metadata assertion does not inspect each instant's date.
STATIC: 2 min 59 sec of deviation can pass; a full-day offset with identical local clock values can pass the time-only check, even when the date field remains correct. Linear LocalTime distance also does not model midnight wraparound. Desired oracle should distinguish civil-date relation and absolute-instant error, with a specified policy for events legitimately belonging to adjacent civil dates. No test execution or observed numerical failure.

### F25-04 — DST tests establish selected conversion properties, not broad timezone independence
FACT: AdhanPrayerCalculatorDstTest.kt:52–105 asserts Dhuhr offsets and selected date checks around London transitions and Riyadh seasons; 109–139 reads the same instant using two explicit zones, without varying JVM default; 143–184 checks unsupported method and polar failure. Lines 7–18 state that transition expectations derive from the same java.time tzdata. Adapter 39–79 uses coordinates, civil date and method; tzId is not supplied to its numerical library.
STATIC: converting one instant through two zones is not a metamorphic test of recalculation under changed device/default timezone. Many wrong instants on the same day satisfy the offset checks. Verify dependency version and default-zone invariance via separately isolated processes, date-boundary and DST fixtures, not process-global mutations in parallel tests. Polar Failure expectation is a selected case, not proof of totality or a religious ruling.

### F25-05 — Same-store composition confirmed; causal consistency remains open
FACT: PersistenceProvidesModule.kt:24–39 creates one unqualified Singleton DataStore<Preferences> with file sidr_preferences; PrayerBindsModule.kt:19–31 binds repository/cache to injected implementations. CP23 verified shared-store setup edits remove cache keys, whereas independent cache writes carry no revision comparison. GetPrayerContextUseCaseTest.kt:174–255 covers same-day/cache fallback and method mismatch; 284–323 verifies location-date request and zone status. FakePrayerScheduleCache.kt:26–45 is in-memory, with no shared transaction with preferences.
STATIC: a computation started at revision r can finish after a setup edit r+1 and repopulate cache; matching label/method/school may allow a result from another coordinate/zone input to be treated as fresh. The singleton resolves composition identity, not the cross-operation race. Need revision-fenced write, exact request identity and interleaving tests. No actual race reproduced.

### F25-06 — Structural type constraints do not establish semantic truth
FACT: PrayerModels.kt:82–94 enforces nonblank fields, coordinate ranges and decimal rounding; 109–121 validates names/count and sunrise label but not chronology/date membership; 135–145 requires a nonblank provenance label. PrayerModelsTest.kt:24–162 exercises those constructor constraints. PrayerTestFixtures.kt:42–64 constructs synthetic times and provenance. PrayerPortFakesTest.kt:20–59 checks fake search, scripted location and in-memory setup.
STATIC: five correctly named instants with arbitrary or equal epoch values can satisfy the constructor. A syntactically valid time-zone string is not necessarily valid until resolved by another layer. Kotlin read-only List does not by itself guarantee deep immutable ownership of an externally supplied mutable list. Fakes demonstrate interface shape and control paths, not host sensing, numerical correctness or durable semantics. No claim that actual normal call sites mutate these lists.

### F25-07 — Reproducible compression is not reproducible acquisition
FACT: tools/prayer/build_city_index.py:42–48,75–84 fetches a mutable URL, records Last-Modified and extracts named ZIP entry; 87–146 filters, rounds, deduplicates exact output rows; 149–161 fixes gzip mtime and filename; 164–177 prints metadata. Output includes attribution, but not upstream content hash or version manifest. Pinned binary cities.gz exists in inventory, not inspected in CP25.
STATIC: identical input and compatible deterministic toolchain can produce identical output, but a new fetch may contain different rows or ordering. A printed date is not an immutable identity. Output generation is not an atomic replace and no raw archive integrity manifest is emitted by this utility. This is a supply-chain reproducibility obligation, not a claim of compromised upstream data or license violation.

### F25-08 — Source membership does not imply emitted artifact membership
FACT: build_city_index.py:113–115 adds golden geonameid to golden_found before nonblank/range checks at 119–129 and deduplication at 131–135; missing test 137–146 checks golden_found; 176–177 prints golden city present. Output rows omit geonameid and retain names/country/rounded coordinates/zone.
STATIC: a golden row with parseable numeric fields but blank tz_id is added to golden_found, then discarded; if all IDs were found, generation may finish and print present although that identity is absent from output. Exact-line deduplication is not an identity proof, and same-label places remain possible. CP23 city-index tests assert selected searches/count/zone, not this generator counterexample. No actual asset omission observed.

### F25-09 — User-facing guarantees require separate evidence and language precision
FACT: base strings.xml:22–29 promises location never sent/logged and describes deletion; ru strings.xml:14–21 mirrors no logging; tr strings.xml:14–21 uses 'kaydedilmez' (not recorded/saved) while also referring to saved location. CP23 confirms persistent setup and CP24 identifies limits of privacy scanners and clearSetup failure handling. Base 33–38 documents stable English identity vs display label; all three regular resource files contain matching named keys and placeholders on inspection.
STATIC: localized no-logging wording may be understood as no persistence, contradicting the feature's intended saved location. Absolute privacy and successful deletion assertions are stronger than existing bounded test evidence. No independent localization or privacy certification, no actual leakage claim. Separate network/log/persistence guarantees, explicit scope and failure visibility.

### F25-10 — Time of observation, computation and validity are distinct
FACT: GetPrayerContextUseCase.kt:60–76 captures now before cache read/emission and calculation; 78–95 uses that time for computedAtMillis and nextPrayer. GetPrayerContextUseCaseTest.kt:259–279 uses fixed clocks; 338–351 test named 'cached Available (fresh and stale)' scripts successful recalculation and thus checks fresh cache and verified current, not stale on that path. Fixtures:17–18,42–55 construct fixed epochs.
STATIC: a suspended computation crossing a prayer boundary or local midnight can emit a context labelled current while nextPrayer/day reflects the earlier observation. This can be appropriate snapshot semantics only if its time basis is explicit and consumer freshness is managed; no timed experiment here. Need separately model observedAt, computedAt, emittedAt, validity interval and clock source.

## 4. Engineering mechanisms (research candidates, not architecture decisions)

- Pure service port and host-specific numerical adapter; typed failures with cancellation distinction.
- Explicit civil date, location zone, injected clock and absolute instants; separate stale state and provenance.
- Scripted fakes record requests and permit failure injection without fabricating success by default; pair with independent numerical oracles and host integration tests.
- One shared preference store supports atomic local setup/cache invalidation edits; revision-fenced cross-operation semantics remain a candidate.
- Offline data transformation with deterministic gzip header and explicit attribution; extend with immutable source identity and output membership validation.
- Separate semantic IDs, localized labels, user-visible privacy and failure contracts.

## 5. Scientific research obligations

R25-A — Evidence-indexed computation. Candidate formal distinction: for request x, returned y and evidence e, Success(x,y), WellFormed(y), Current(x,y,t) and Validated(x,y,e,epsilon) must not be conflated. Define exact observation/reference semantics; correctness claim requires separately justified oracle and error relation. A type-correct result may violate validation (F25-01/06). Study an evidence-carrying service contract independent of model provider and host.

R25-B — Metrological oracle adequacy. For absolute instants T and independently specified reference R, require |T-R| <= epsilon using exact units, with explicit civil-date policy Z(T). For test suite A define equivalence of implementations by equal observable assertions; a mutation changing date, seconds or convention can remain equivalent under A. Construct targeted mutations and falsification cases, not a blanket theorem of numerical correctness. Account for uncertainty of reference and disputed conventions (F25-02/03/04).

R25-C — Causal service snapshots. Let r be monotonic setup revision, k be canonical request fingerprint including coordinates, zone, algorithm/version, method and date, and e a cache record. Candidate acceptance: e.r = current.r AND e.k = current.k; commit only if revision still matches. Separate consistency at commit from freshness at observation and define allowed stale disclosure. Model suspension and delayed writes; examine counterexamples and compare with prior session persistence obligations (F25-05/10).

R25-D — Artifact lineage and reproducible evidence. Let A be exact upstream bytes, C a versioned transformation/configuration, E execution environment, B emitted artifact. Record digests for A and B, C and E, and test membership predicate on B rather than presence in A. Investigate deterministic transforms vs authenticated source, semantic data completeness, selective loss and reproducible build evidence (F25-07/08). No novelty or formal-proof claim.

R25-E — Contract-to-evidence traceability. Map each user-facing proposition q to its scope, locale semantics, supporting test/analysis/proof, and unresolved assumptions. Distinguish storage, network, logs, deletion request and completed deletion. Study composition with observer-relative presentation from R24 (F25-09).

## 6. Immutable per-file overlay

CODE_PASS = first implementation/test/resource source inspection, not certification or test execution. All source links use pinned SHA 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6.

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| data/prayer/src/test/java/com/sidr/launcher/data/prayer/AdhanPrayerCalculatorDstTest.kt | 5f8c08e99cb7e5298322adcef4c78da70c6245df | CODE_PASS | 52–199 offset/date checks and typed failure. |
| data/prayer/src/test/java/com/sidr/launcher/data/prayer/AdhanPrayerCalculatorGoldenTest.kt | 01fc24434469e89c9b1b4897edec58e55069eb54 | CODE_PASS | 51–130 reference claims; 151–349 fixtures and time-only tolerance. |
| domain/src/jvmTest/kotlin/com/sidr/launcher/domain/prayer/GetPrayerContextUseCaseTest.kt | 47675750c70a1108b22864240d8008d2665b48dd | CODE_PASS (promotion from CP08 TEST_SCAN) | 33–370 all assertions and helpers. |
| domain/src/jvmTest/kotlin/com/sidr/launcher/domain/prayer/PrayerModelsTest.kt | e0b370ef82899d9e757033d62e5a80c8551e2768 | CODE_PASS | 19–162 constructor rejection and acceptance. |
| domain/src/jvmTest/kotlin/com/sidr/launcher/domain/prayer/PrayerPortFakesTest.kt | a8d0eb8fceff141d6c038bc71f6e2dcd064be8af | CODE_PASS | 20–59 selected fake behavior. |
| domain/src/jvmTest/kotlin/com/sidr/launcher/domain/prayer/PrayerTestFixtures.kt | 7aa8212c9befa0e354a229b6867f5a5a0bd3acbb | CODE_PASS | 13–64 synthetic time and provenance. |
| core/testing/src/main/java/com/sidr/launcher/core/testing/FakePrayerCalculator.kt | d5f09ebc6c65bf6fa3c50e46b92734e9203826f5 | CODE_PASS | 17–41 scripted result and requests. |
| core/testing/src/main/java/com/sidr/launcher/core/testing/FakePrayerScheduleCache.kt | 32e192e78de031dade023a1e1366a20520753aea | CODE_PASS | 13–45 in-memory cache and failure injection. |
| feature/prayer/src/main/res/values/strings.xml | 35c4ed075b8b231445332d856c41a78b075dab27 | CODE_PASS | 11–51 privacy/reset/zone copy and stable display label. |
| feature/prayer/src/main/res/values-ru/strings.xml | e3a0d1b7cfe5ed9adac7d7ae6a630180e4bd7593 | CODE_PASS | 4–37 Russian UI copy. |
| feature/prayer/src/main/res/values-tr/strings.xml | a741a6c2a8cd2f6527bcd6b7a372500552ecd720 | CODE_PASS | 4–37 Turkish UI copy. |
| tools/prayer/build_city_index.py | d603851709568536822326e2997d7f83f66c83f7 | CODE_PASS | 42–181 acquisition, filter, identity check, deterministic compression. |

Revalidated (not counted): PersistenceProvidesModule.kt (CP19), PrayerBindsModule.kt and AdhanPrayerCalculator.kt (CP23), GetPrayerContextUseCase.kt and PrayerModels.kt (CP06). Candidate names checked against CP01–24 full returned checkpoint texts; only CP08 partial for GetPrayerContextUseCaseTest and CP24 plan references found. Inherited coverage totals not independently reconstructed across all 935 entries.

## 7. Cumulative accounting

| Category | CP24 | Delta | CP25 | Percent |
|---|---:|---:|---:|---:|
| CODE_PASS | 478 | +12 | 490 | 52.41% |
| Partial only | 29 | -1 | 28 | 2.99% |
| Unexamined | 428 | -11 | 417 | 44.60% |
| Total | 935 | 0 | 935 | 100.00% |

10 finding identifiers, five scientific tasks, no new dynamic or formal evidence. Source register stays immutable; append this document as the overlay.

## 8. Limits, decisions and next checkpoint

No compilation, test execution, numerical reference retrieval, external data download, decompression or regeneration of city asset, Android execution, simulated interleaving, or formal verification. Historical comment claims are not independently reproduced. The source-only scope was chosen to complete a coherent evidence analysis, not to validate religious/astronomical rules. Binary asset and screenshot bytes remain pending, as do remaining fakes, launcher strip test and screenshot fixtures. A connector per-script call limit required smaller checkpoint-reading batches; no failed batch counted as inspection.

CP26: finish remaining prayer fixture/preview/screenshot test sources and binary artifact classification (inspect exact bytes if safely accessible; otherwise explicit pending), then return to pending launcher/session concurrency and remaining host adapters and build inventory. Prefer coherent batches without double counting; keep CP08/CP16–21 unresolved partials visible. Existing code is research material only. AR0.1 OPEN; no AR0.2 without owner approval. Continue current conversation for a small coherent follow-up if context remains usable; new chat at a natural checkpoint after several additional batches or when tool/context limitations impede reliable accounting. No invented context-window metric.

## 9. Integrity

Only add CHECKPOINT_25.md on the pinned research parent. Verify candidate diff before advancing SidrOS with expected parent, and published head/diff afterwards. No changes to source, tests, build, inventory, previous research documents or normative architecture. Actual published SHA belongs in the external completion report (a commit cannot contain its own hash).
