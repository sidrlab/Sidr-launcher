# AR0.1 — checkpoint 23: local computational services, spatial evidence and causal cache consistency

## 1. Status and provenance

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 37b6beed204cc1ebaa2e93ec2911a2ecf877ed56; SidrOS matched at start. Immutable inventory blob 708151990a65855e8093094fe9f07be4ed46020f. Reviewed CP01–22 overlays for candidate path duplication, CP22 ledger and continuation. Sixteen new initial passes: ten implementation files, five test/fixture files, one build configuration. No new partials, no promotions. Cumulative 459/935 CODE_PASS, 30 partial, 446 unexamined. All new ledger blobs match immutable inventory and pinned source. Prior domain and host adapter files were revalidated, not counted again. FACT = directly observed code/config/assertion; STATIC = conditional consequence, not executed; HYPOTHESIS = research candidate. No DYNAMIC or FORMAL results.

## 2. Scope

Examine a coherent local computational service (prayer context), device location, local city index, calculator, persistence/cache, settings/detail view models, wiring and selected tests. Revalidate connectivity and location-suggestion observations for comparison. This is an architectural study of generic context-dependent computation, not a religious ruling or independent validation of prayer-time accuracy. Defer remaining UI, golden/DST tests, asset inspection, broader privacy guards, wallpaper and Gradle inventory to later checkpoints rather than count incomplete reading.

## 3. Actual mechanisms

PrayerProvidesModule wires AdhanPrayerCalculator, BundledCityIndex reading prayer/cities.gz, AndroidPrayerLocationProvider and GetPrayerContextUseCase with Clock.systemDefaultZone(). PrayerBindsModule binds preferences and schedule cache implementations. Domain computation is independent of generative inference: explicit method, madhab, rounded coordinates and civil date feed Adhan adapter; it maps the result to five labelled epoch-millisecond instants and sunrise.

Device location adapter checks permission, reads last-known fixes from GPS/NETWORK/PASSIVE, selects maximum wall-clock fix time, rounds coordinates before constructing PrayerLocation, labels every device result Current location and assigns system-default timezone. Manual alternative searches a bundled compressed asset by normalized prefix/substring. Settings VM seeds saved configuration once, tracks user selections, saves when method and madhab are present, warms cache asynchronously; detail VM observes setup and invokes context flow.

GetPrayerContextUseCase reads a setup snapshot, resolves zone, samples clock, reads cache, emits same-day matching cache if present, then calculates and emits fresh result or stale fallback/unavailable. Preferences writes invalidate cache keys in the same edit; separate cache write stores schedule and provenance. Provenance contains authority, method, madhab, label, computation time and source, not full computation input.

## 4. Architectural findings and evidence

### F23-01 — Local symbolic/numerical service is a useful intelligence boundary
FACT: PrayerProvidesModule.kt:38–76 and PrayerBindsModule.kt:19–31 assemble distinct ports for computation, city knowledge, sensor observation and storage. AdhanPrayerCalculator.kt:39–79,82–117 maps explicit method and school to library parameters, rounded coordinates and civil date; unsupported method returns typed failure. data/prayer/build.gradle.kts:1–48 declares Android library/JVM17, domain/core, calculation and serialization dependencies. No neural-model request in these bodies.
Conclusion: local deterministic-style domain calculation behind replaceable port is an engineering candidate for SidrOS. Exact determinism across library versions, astronomical correctness, religious acceptability and platform independence are not established; adapter is Android-module/JVM based.

### F23-02 — The freshest available fix is not necessarily fresh
FACT: AndroidPrayerLocationProvider.kt:56–90 checks feature grant, takes last-known fix, rounds, constructs device-source object. Lines 97–109 choose maximum Location.time with no age/accuracy threshold; 119–130 constant label and candidate provider set. PrayerModels.kt:75–95 carries no measurement timestamp/accuracy; range and exact rounding checks operate on resulting value. LocationSuggestionProvider.kt:34–73 independently checks presence of any non-null fix; no timestamp threshold. Its locked rationale (CP22, values/strings_locked.xml:17) says recent fix; revalidated implementation does not enforce age.
STATIC: arbitrarily old or future-timestamped fix can qualify if returned and rounded coordinates are valid; selection of maximum time does not bound age. No live GPS experiment. No assertion that host actually returns such a fix on a particular device.
Implication: separate observation existence, measurement time, quality and applicability.

### F23-03 — Spatial observation and civil-time jurisdiction can diverge
FACT: AndroidPrayerLocationProvider.kt:64–78 assigns ZoneId.systemDefault().id, not a zone resolved from coordinates. GetPrayerContextUseCase.kt:54–66 derives day from location.tzId and compares its ZoneId with clock.zone. PrayerProvidesModule.kt:67–76 supplies Clock.systemDefaultZone().
STATIC: if cached location belongs to region A but device zone corresponds to B, result may contain coordinates of A and zone B. If both supplied zone IDs equal, MATCHES_DEVICE does not certify geographic correspondence. Conversely distinct zone IDs with equivalent offsets can be classified CONFLICT. No claim of measured timezone/DST failure.
Implication: time source, location evidence and jurisdictional time rules are distinct resources; equality of metadata is not independent corroboration.

### F23-04 — Privacy-minimized data is still location data
FACT: AndroidPrayerLocationProvider.kt:64–78 rounds before domain; PrayerModels.kt:83–94 enforces two-decimal coordinates and range. PrayerPreferencesRepositoryImpl.kt:86–106 stores rounded latitude, longitude, timezone, label and source as strings. It clears location fields on null or full clear. No network call in inspected provider/repository/calculator bodies. GetPrayerContextUseCase.kt:42–76 uses persisted setup without a live permission check.
STATIC: stored approximate coordinates remain location information; repeated selections may distinguish places. Revoking the Android permission prevents new observations at provider check, but the existing persisted setup can still be used by this use case until separately changed. No claim that revocation should erase explicitly saved city/device setup under an approved policy. No proof of absence of outbound paths elsewhere, physical erasure, backup isolation or anonymity.
Implication: distinguish acquire, coarsen, persist, derive, reuse, export and erase authorizations. Two decimals is quantization, not anonymization.

### F23-05 — Provenance projection is non-injective over semantic inputs
FACT: PrayerModels.kt:135–146 provenance has no coordinates or timezone; GetPrayerContextUseCase.kt:111–118 matches authority/method/madhab/locationLabel only, not source, coordinates, timezone, calculator/data version. PrayerScheduleCacheImpl.kt:94–115 serializes this projection. AndroidPrayerLocationProvider.kt:119 uses the same label for all device positions.
STATIC: two different rounded coordinates with identical label/method/madhab satisfy matchesSetup, even if their computed schedules differ. Same-day comparison at GetPrayerContextUseCase.kt:72–74 is not sufficient to distinguish those inputs. Sequential save invalidation mitigates this, but matcher itself is not a full identity check (see F23-06). No claim of actual incorrect prayer time.
Implication: evidence needed to validate a result must separate semantic input classes, while minimizing private data.

### F23-06 — Atomic invalidation does not fence delayed producers
FACT: PrayerPreferencesRepositoryImpl.kt:52–78 writes setup and removes cache keys in one DataStore edit; PrayerScheduleCacheImpl.kt:70–79,94–115 writes entry without comparing current setup/revision. GetPrayerContextUseCase.kt:42–88 reads setup before calculation and later writes. PrayerSettingsViewModel.kt:165–179,250–259 starts best-effort warming after save, separate from other consumers. PrayerPreferencesRepositoryImplTest.kt:152–218 uses a shared store and checks sequential same-label change and clear invalidate previous cache.
STATIC schedule, conditional on shared store, overlapping producers and delivery without cancellation: (1) A reads S1 and begins calculation; (2) B saves S2, clears prior cache; (3) A completes, writes schedule under S1; (4) C reads S2 and old result. If S1 and S2 share method/madhab/label, and date matches, matcher accepts it as CACHED_FRESH. Even after full clear a delayed writer can repopulate cache keys; use case returns NOT_CONFIGURED until a setup exists, so repopulation is not immediate display. No device reproduction, and production DI identity of shared storage not independently traced in this checkpoint. Test shows sequential atomic invalidation, not this schedule.
Implication: invalidation needs causal/revision-aware publication or equivalent synchronization; deletion and late writes must be considered together.

### F23-07 — Freshness and correctness are different properties
FACT: GetPrayerContextUseCase.kt:60–107 samples now once; labels successful calculator return VERIFIED_CURRENT, ignores typed cache-write result, emits stale matching cache on calculator failure. PrayerModels.kt:109–121 checks exactly five names and sunrise label, not epoch ordering, date consistency or astronomical correctness. Test fixtures in PrayerPreferencesRepositoryImplTest.kt:58–76 and PrayerScheduleCacheImplTest.kt:43–63 use very small arbitrary epoch values for 2026 dates.
STATIC: a structurally valid calculator success with a mismatched schedule date or arbitrary instants can be labelled VERIFIED_CURRENT by use case (no check against requested today after return). A cache from a future date is not excluded from CACHED_STALE if recompute fails and provenance matches. Clock/zone can change during calculation; nextPrayer uses the earlier sampled now. These are limits of validation at this seam, not a defect claim about actual Adhan output. Adhan adapter sets returned date equal to requested input.
Implication: distinguish recomputed, structurally valid, semantically validated, timely and durable outcomes; labels should not overclaim verification.

### F23-08 — Reactive detail view does not use one explicit snapshot
FACT: PrayerDetailViewModel.kt:48–58 uses flatMapLatest over setup, then calls getPrayerContext.get(), which independently reads preferences.setup().firstOrNull() at GetPrayerContextUseCase.kt:42; wrapper tzId is captured from outer setup. No explicit clock tick in this detail pipeline.
STATIC: if outer and inner setup reads differ during concurrent update, wrapper tzId may describe a different snapshot from context.locationTzId until replacement/cancellation. If setup emits no changes, crossing a prayer time or civil midnight does not itself cause this pipeline to recalculate. Other UI refresh mechanisms not fully inspected. No observed UI bug.
Implication: single-snapshot semantics and temporal reevaluation are generic requirements for context views.

### F23-09 — Settings acknowledgement and latest user intent are not fully synchronized
FACT: PrayerSettingsViewModel.kt:102–127 initial seed applied only if three fields untouched; 139–147 city search guards by query equality; 165–179 captures snapshot and launches save; 183–191 clearSetup ignores typed result and resets local state; 194–202 clearLocation reads persisted snapshot and writes copy; 211–240 device resolution updates location on completion, no generation fence.
STATIC: a typed clear failure can reset UI while durable setup remains. A late device fix can replace a city selected after the request started; overlapping saves or clear can race, subject to scheduling/store ordering. Query equality guards different queries but not ABA histories; deterministic immutable city index may make same-query results equivalent, so no claim of actual wrong search result. One-time seed guard protects new edits but may discard untouched persisted fields when only one field was selected before seed. No concurrent VM experiment.
Implication: distinguish intent revision, operation result, durable state and optimistic view; avoid using UI reset as proof of erasure.

### F23-10 — Local knowledge index trades availability for observability
FACT: BundledCityIndex.kt:67–110 loads once under Mutex, caches parsed list and ranks normalized prefix before substring; no explicit secondary semantic tie-break. Lines 112–126 return empty list on asset exception, cached by loadParsedCities. Lines 128–164 skip invalid rows, ignore countryCode for search, validate basic shape/rounding, not ZoneId.parse. Lines 171–180 NFD plus combining-mark removal and lowercase. BundledCityIndexTest.kt:41–116 asserts sample hits, diacritic matching, miss, 10k–20k parsed row count and parseable zones for bundled data.
STATIC: a temporary asset opening failure can memoize empty index for instance lifetime, indistinguishable from no matches to caller. Equal-rank results follow supplied order rather than explicit geographic relevance. The tests, if passing, establish fixture properties, not completeness/accuracy of all geographic records. Asset bytes not inspected or decompressed in this checkpoint.
Implication: knowledge index needs explicit data provenance, availability and fault status, not just an empty result.

### F23-11 — Connectivity is an observation rather than remote capability
FACT (revalidation, no new file count): AndroidConnectivityChecker.kt:35–40 checks active network INTERNET+VALIDATED, 45–70 callback emits true onAvailable and validates callback network on capabilities changes, conflates emissions. AndroidPermissionChecker.kt:30–47 maps feature grants to OS booleans; both location purposes share the same manifest permission.
STATIC: presence of an available network and current validated active network are not equivalent observations. A network event can yield a different Boolean from synchronous sample; neither proves reachability of particular model, service or action. Revalidation of CP19/20 findings, new comparative implication for spatial/service resource abstraction, not a new measured failure.
Implication: host capability discovery should carry source, scope, validity horizon and tested endpoint, separating availability from authority and outcome.

### F23-12 — Test oracle limits and compatibility defaults
FACT: AdhanPrayerCalculatorSupportedMethodsTest.kt:35–67 checks all catalog methods return Success in one Istanbul/date fixture for two schools, not numerical accuracy. PrayerScheduleCacheImplTest.kt:156–258 checks missing provenance/malformed JSON/incomplete instants and old payload default CITY; PrayerScheduleCacheImpl.kt:54,124–148,172–180 ignores unknown keys, defaults missing source to CITY and validates structural reconstruction. PrayerPreferencesRepositoryImplTest.kt:220–233 expects IOException to mean no setup; cache tests 261–276 expect IOException to mean no cache. PrayerPreferencesTestSupport.kt:15–16 creates temporary DataStore; reopen tests do not start a separate OS process.
Conclusion: corruption rejection and compatibility fixtures are useful but do not prove original source classification, semantic correctness, failure differentiation or crash-consistent durability. Golden/DST, domain privacy and actual data tests remain to inspect/execute. No test pass claimed.

## 5. Engineering candidates

- Replaceable local computational service with explicit domain parameters and typed failures.
- Sensor adapter that minimizes precision before domain/persistence.
- Offline knowledge index with normalized lookup and one-time loading.
- Explicit authority, source, calculation method, freshness and time-zone state in results.
- Atomic co-update of configuration and invalidation keys.
- Cache-first context flow with explicit stale fallback and injected clock.
- Structural deserialization checks, failure fixtures and method-coverage tests.

These are research materials, not adopted architecture or platform/language decisions.

## 6. Scientific research tasks

R23-A — Privacy-preserving, sufficient provenance. HYPOTHESIS: let F(s) be a computational service result and p(s) an admissible provenance projection. A cache equivalence relation induced by p is semantically sufficient for reuse if p(s1)=p(s2) implies F(s1) and F(s2) are equivalent under an explicit outcome equivalence, fixed semantic version and relevant date/authority policy. Exact output equality may be stronger than necessary. Find minimal evidence satisfying sufficiency without exposing unnecessary spatial/behavioral information; investigate revision tokens and input commitments, collision and inference threat models. Not a theorem about SidrOS or proof that hashing solves privacy.

R23-B — Causal consistency of context caches. Model setup revisions, invalidation, asynchronous calculation and publication. Investigate invariant that published result is attributable to active revision or explicitly stale historical context, including clear/revocation and overlapping readers. Separate atomicity of one store transaction from causal correctness across operations. F23-06 provides a conditional schedule, not dynamic evidence.

R23-C — Spatiotemporal epistemic resources. Model sensor measurements with source, timestamp, uncertainty, precision, spatial scope, civil-time jurisdiction and permission; separate observed existence from present validity. Investigate conditions for cross-host replacement preserving decision-relevant semantics. F23-02/03/11.

R23-D — Layered computational verification. Separate success, structural validity, semantic correctness, independent calibration, freshness and durability. Research test oracles and explicit failure/unknown semantics for local services and knowledge assets. F23-07/10/12.

## 7. Limitations and open questions

Static inspection only. No build, tests, clock/GPS/network/Android experiment, asset decompression, external calculator validation, religious validation, concurrency or formal proof. Shared-storage production identity, broader call sites, UI refresh, backup and actual location export/retention are not comprehensively audited. Prior CPs consulted for path accounting and continuation, not independent code evidence; previous counts not independently reconstructed. Scope autonomously narrowed to coherent context-service seam, rather than wallpaper and broader build inventory. No implementation change or AR0.2 decision.

## 8. Per-file overlay

All CODE_PASS entries are initial executable/config reading at pinned source, not semantic acceptance.

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `app/src/main/java/com/sidr/launcher/di/PrayerBindsModule.kt` | `9f492198b888d33ad49488bda25a2b4c523380fc` | CODE_PASS | 19–31 repository/cache bindings. |
| `app/src/main/java/com/sidr/launcher/di/PrayerProvidesModule.kt` | `a5c8670403692ff538898b55fc0c61388f75a95c` | CODE_PASS | 38–76 calculator, city asset, sensor, clock composition. |
| `core/android/src/main/java/com/sidr/launcher/core/android/prayer/AndroidPrayerLocationProvider.kt` | `1f4a407402f4357e82fc3e71fb61e442a21ce6d3` | CODE_PASS | 51–131 permission, last-known selection, rounding, device zone. |
| `data/prayer/src/main/java/com/sidr/launcher/data/prayer/PrayerPreferencesKeys.kt` | `9247034f6055188eb84f9a241ac2fc2639d841d7` | CODE_PASS | 21–59 setup/cache keys and invalidation helper. |
| `data/prayer/src/main/java/com/sidr/launcher/data/prayer/PrayerPreferencesRepositoryImpl.kt` | `7ed1ca26ce87c41958937969daf7281ad2e03774` | CODE_PASS | 42–137 atomic edit, rounded location persistence, parse degradation. |
| `data/prayer/src/main/java/com/sidr/launcher/data/prayer/AdhanPrayerCalculator.kt` | `8dd74aa4410542926a61f3ad7a83d4b70aae6c8e` | CODE_PASS | 37–119 method mapping, numerical service and result adaptation. |
| `data/prayer/src/main/java/com/sidr/launcher/data/prayer/BundledCityIndex.kt` | `641d49e646e5020aff73687deeeab68b07c2c65e` | CODE_PASS | 56–182 lazy compressed data index and normalization. |
| `data/prayer/src/main/java/com/sidr/launcher/data/prayer/PrayerScheduleCacheImpl.kt` | `18f2d622e8152a462697abb35c9ddd574c644966` | CODE_PASS | 49–181 cache serialization, no revision fence, compatibility default. |
| `data/prayer/build.gradle.kts` | `5cb5acdb12e3f329c6c27dad211d4213b6391f6f` | CODE_PASS | 1–48 module dependency declarations. |
| `feature/prayer/src/main/java/com/sidr/launcher/feature/prayer/PrayerSettingsViewModel.kt` | `47439976c5dac6f3884df8e6dfb57dea5e54e3d5` | CODE_PASS | 36–287 initial seed, search/save/clear and location/cache jobs. |
| `feature/prayer/src/main/java/com/sidr/launcher/feature/prayer/PrayerDetailViewModel.kt` | `9f7f5f0303fb524623c8368e4c0b7fb3317d77ee` | CODE_PASS | 26–77 reactive setup wrapper and context flow. |
| `data/prayer/src/test/java/com/sidr/launcher/data/prayer/AdhanPrayerCalculatorSupportedMethodsTest.kt` | `0468bcdc4642499df0c81cc61f76b6fd3e8988e3` | CODE_PASS | 23–68 method-success coverage fixture. |
| `data/prayer/src/test/java/com/sidr/launcher/data/prayer/BundledCityIndexTest.kt` | `ef5e18a4c41c2c339e3bf1a0f055a991062082a7` | CODE_PASS | 25–118 asset search/count/zone assertions. |
| `data/prayer/src/test/java/com/sidr/launcher/data/prayer/PrayerPreferencesTestSupport.kt` | `97b20924698f1449e81c9b5b2e39da824caca1e3` | CODE_PASS | 15–16 test store factory. |
| `data/prayer/src/test/java/com/sidr/launcher/data/prayer/PrayerPreferencesRepositoryImplTest.kt` | `1c0a7fedd345fee7eb7ed33375344424eef96469` | CODE_PASS | 36–234 round-trip, sequential invalidation, IO fixture. |
| `data/prayer/src/test/java/com/sidr/launcher/data/prayer/PrayerScheduleCacheImplTest.kt` | `9fa94fd24f44819c78d50887a08780f8a5c2122a` | CODE_PASS | 33–277 cache round-trip, corruption, backward defaults. |

Revalidated without increment: GetPrayerContextUseCase.kt (54d1205bc207ce1e1bea6184896deef41a305a5d, domain CP06); PrayerModels.kt (32a73bcedd4cbdcbc96b9f80badd541570bcf, domain CP06); AndroidConnectivityChecker.kt (007942ee1c8210daf5c503a4700dc19c2fb40def, CP19); LocationSuggestionProvider.kt (e8edf035ebb31c7be26f783bea7ebdd7f08a62a1, CP20); AndroidPermissionChecker.kt (1c12c760103856808fed009908fdb32d0eebfb25, CP20). Existing locked permission rationale from CP22 used for direct comparison, not counted again. Source links: /blob/2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6/<path>#L<start>-L<end>.

## 9. Cumulative statistics

| Category | CP22 | Delta | CP23 | Percent |
|---|---:|---:|---:|---:|
| CODE_PASS | 443 | +16 | 459 | 49.09% |
| Partial only | 30 | 0 | 30 | 3.21% |
| Unexamined | 462 | -16 | 446 | 47.70% |
| Total | 935 | 0 | 935 | 100.00% |

Twelve finding identifiers (F23-11 explicitly comparative revalidation), four research tasks. Domain test counts unchanged. No new dynamic or formal results.

## 10. Next checkpoint

CP24: continue actual prayer presentation, resource/consent text and VM tests, then golden/DST and privacy guard evidence as coherent batches allow. Inspect shared DataStore binding, remaining host adapters and broader build configurations; resume earlier partial launcher/session files. AR0.1 OPEN; AR0.2 not started.

## 11. Integrity procedure

Create only this new research document, child of explicit CP22 SHA. Compare candidate then published head. No previous document, source, test, config or register edit. Actual resulting SHA and verification reported externally after publication.
