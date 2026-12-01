# AR0.1 — checkpoint 26: identity collisions, observational evidence and binary artifacts

## 1. Status and provenance

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent b42bfb2ad80e16e3d7e5e4690bc025885520c075, tree a43d3c08775397e8e5b633132e41580b9062c47f. SidrOS matched at start and before writing. Immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f. CP01–25 checked for candidate path/name occurrences; no earlier completed/partial ledger rows for the 12 candidates (references in CP23–25 do not constitute inspection). Six new executable-source passes and six new binary-artifact passes. ARTIFACT_PASS is a primary inspection of the actual pinned binary bytes and applicable content, not executable-code inspection or semantic certification. The combined primary-pass count now consists of 496 CODE_PASS plus 6 ARTIFACT_PASS = 502. The inherited 490 prior primary source passes are not exhaustively re-audited. No promotions, no new partials. All returned blob IDs and binary byte lengths match inventory. FACT = source observation; ARTIFACT = direct observation or computed measurement on pinned bytes; STATIC = conditional source-level consequence; HYPOTHESIS = research candidate. No application execution or formal verification. The data inspection itself was an actual bounded computational experiment on retrieved bytes, not a runtime test of SidrOS.

## 2. Scope

Finish remaining prayer-specific fake ports, home strip integration test, screenshot fixture/test and its five stored PNG baselines, and offline city dataset. Reinspect the city parser, city-selection projection, cache identity and UI component from CP23–25 without counting twice. This is a source-first study of generic service, identity and evidence semantics. No target platform, language or replacement architecture adopted.

## 3. Pinned binary inspection results

Retrieved all six binary files at the pinned source SHA using base64 encoding. Independently decoded the returned bytes for bounded inspection, compared blob metadata and byte lengths against the register. For PNGs, parsed signature, IHDR, chunk bounds, every chunk CRC and exact end, then visually inspected all five original images. For gzip, a bounded read-only JavaScript DEFLATE decoder (stored/fixed/dynamic blocks supported) decoded the payload and checked output size and trailer CRC32; no upstream download or artifact regeneration. The decoder was not independently formally verified. CRC is an integrity check, not authenticity. No repository data modified.

| Artifact | Bytes | Measured content |
|---|---:|---|
| prayer_summary_dark.png | 73209 | 720 × 2264, 8-bit RGBA, 3 IDAT chunks |
| prayer_summary_light.png | 73722 | 720 × 2264, 8-bit RGBA, 3 IDAT chunks |
| prayer_summary_fontscale2.png | 171897 | 720 × 4692, 8-bit RGBA, 6 IDAT chunks |
| prayer_summary_rtl.png | 73298 | 720 × 2264, 8-bit RGBA, 3 IDAT chunks |
| prayer_summary_pseudolocale.png | 85635 | 720 × 2264, 8-bit RGBA, 3 IDAT chunks |
| cities.gz | 293648 | 980448 decompressed bytes; 11 DEFLATE blocks; mtime=0; CRC32 d86a9ce5 |

All PNG signatures, parsed chunk CRCs and terminal bounds passed; all five visual images loaded. All 12 gallery entries are visible in each stored image. Fontscale2 uses a vertical layout; RTL reverses the visible horizontal time order; pseudolocale visibly expands status text but leaves hardcoded English fixture headings unchanged. No pixel-by-pixel regeneration, comparison threshold verification, contrast measurement, screen-reader test or live device rendering.

City payload: 19481 nonempty noncomment data rows, 195 distinct country-code strings, 297 distinct timezone-ID strings; zero exact duplicate data rows; zero rows failing this scan's six-column/nonempty/two-decimal-coordinate/range/uppercase-two-letter-country shape checks. This does not independently validate the IANA zone IDs, geography, source license or completeness. First line contains the GeoNames attribution and CC-BY 4.0 claim. Distinct display-label collisions: 592 labels map to more than one distinct (country, latitude, longitude, timezone) tuple. Definition uses exact display strings, not normalized search strings; no claims about number of all potentially ambiguous normalized names.

Selected directly observed rows (coordinates are public dataset values, not user location):

| Display name | Country | Latitude | Longitude | Zone |
|---|---|---:|---:|---|
| London | CA | 42.98 | -81.23 | America/Toronto |
| London | GB | 51.51 | -0.13 | Europe/London |
| Cazombo | AO | -11.90 | 22.90 | Africa/Luanda |
| Cazombo | AO | -8.73 | 15.37 | Africa/Luanda |
| Istanbul | TR | 41.01 | 28.95 | Europe/Istanbul |
| Makkah | SA | 21.43 | 39.83 | Asia/Riyadh |
| Kazan | RU | 55.79 | 49.12 | Europe/Moscow |

Reproduction recipe: decode pinned gzip blob, validate trailer length and CRC, UTF-8 split by newline, skip blank/comment lines, split each row on pipe, apply shape predicates above, group by column 2 display name and count groups with >1 distinct tuple of columns 3–6. No assertion that the recorded names or coordinates reflect current real-world geography.

## 4. Findings

### F26-01 — Real data falsifies label uniqueness and exposes UI identity collapse

ARTIFACT: 592 display labels have multiple distinct tuples. Cazombo has two different coordinate pairs with identical country and timezone (section 3). FACT: BundledCityIndex.kt:135–155 drops country and uses display name as PrayerLocation.label, retaining coordinates and timezone. PrayerSettingsScreen.kt:235–240 renders city.label and city.tzId, attaching the actual object to the action. GetPrayerContextUseCase.kt:111–118 compares provenance authority, method, school and location label, not coordinates or zone.
STATIC: if two Cazombo candidates occur in the result list, their displayed title and description are identical although the selection payloads differ. With fixed other setup fields their cache matching keys also coincide. The earlier conditional collision hypothesis CP23/25 now has a witness in the stored data; the selection flow and stale-write race have not been reproduced. Even country + timezone would not distinguish these two rows. A display label is neither a canonical identity nor a sufficient computational key.

### F26-02 — Golden fixture inputs are not identical to all bundled city inputs

ARTIFACT: Istanbul asset longitude 28.95; Makkah asset latitude 21.43. FACT: AdhanPrayerCalculatorGoldenTest.kt uses Istanbul longitude 28.98 and Makkah latitude 21.42; the tests construct locations directly. London GB and Kazan coordinate tuples agree with the corresponding golden inputs in this comparison.
STATIC: success of a selected numerical fixture would not directly certify the exact manual-picker tuple for Istanbul or Makkah. Both coordinate pairs may be legitimate alternative reference locations; no accuracy deviation computed or inferred. Test lineage should track actual production inputs and explicit spatial reference policy.

### F26-03 — An unavailable index is observationally conflated with a genuinely empty index

FACT: BundledCityIndex.kt:105–126 stores parseAsset result, including emptyList after noncancellation exception, in cachedCities. A failed load may therefore be cached for the lifetime of that instance. FakeCityIndex.kt:17–20 returns ordinary in-memory list without I/O state.
STATIC: missing/corrupt asset, legitimate empty index and unmatched query can all present empty results; a transient asset-opening failure may not be retried. The current frozen artifact passed bounded content inspection, not proof of host availability. Need typed distinction between no evidence, failed evidence acquisition and successful negative search.

### F26-04 — Fake search does not refine the complete production search semantics

FACT: FakeCityIndex.kt:17–20 performs case-insensitive contains, preserves input order and calls take(limit). BundledCityIndex.kt:72–103,177–180 handles nonpositive limits, normalizes diacritics, ranks prefixes above contains, then truncates.
STATIC: for a negative limit, the fake may throw while production returns empty; for certain diacritic/order fixtures the returned candidates differ. Fake passing tests cannot establish actual ranking or disambiguation. Treat a fake as an explicitly limited contract model, not interchangeable implementation for every property.

### F26-05 — In-memory state fixtures omit coupled persistence and sensor semantics

FACT: FakePrayerLocationProvider.kt:14–22 returns a scripted result and increments call count; no permission or actual sensing. FakePrayerPreferencesRepository.kt:20–42 emits state via MutableStateFlow, increments count, scripts failure; no shared-store cache invalidation. CP23/25 showed real shared-store edits and a separate cache write.
STATIC: test success in these fakes does not establish host permission checks, persistence durability or atomicity across independent service calls. The fixtures remain useful for branch and typed-failure assertions if their abstraction boundary is made explicit.

### F26-06 — Test harness headings can mask missing information in the component

FACT: PrayerSummaryGallery.kt:39–126 inserts a SidrSystemLabel before each component call. SidrPrayerSummary.kt:152–158 carries provenance and location in contentDescription; 176–203 draws time and degraded/empty status but deliberately does not draw provenance. Gallery comment at 18–20 describes a provenance/location fallback branch no longer present in current component body.
ARTIFACT: all five stored screenshots show headings VERIFIED CURRENT, CACHED FRESH, MANUAL LOCATION and UPDATING, but the component bodies beneath them display the same sample times/marker. No source/location text is visibly drawn; the final NO DATA and NO DATA — LOCATION FALLBACK bodies both show only NO DATA.
STATIC: a visual comparison of the entire gallery may distinguish cases via test-only headings even when production component pixels omit the distinction. This independently corroborates CP24's source-level observer-relative information loss for the stored visual baselines. Not a claim that current UI never communicates it through semantics or another surface. The archived pixels are not live application output.

### F26-07 — Visual configuration coverage is selected, not compositional

FACT: SidrPrayerSummaryScreenshotTest.kt:31–94 captures five cases, one viewport qualifier, SDK 34, native Robolectric graphics, dark/light, fontScale=2, RTL, en-XA; gallery literals supply names, times, provenance and headings. Test method bodies call captureRoboImage without explicit pixel threshold or record/verify mode parameters. The comment 79–82 explicitly limits pseudolocale evidence for real Russian and Turkish.
ARTIFACT: all five files structurally valid and visually inspected; vertical layout, RTL order and expanded status strings are visibly present as described in section 3. No combination of RTL + large font + different locale/device or actual Arabic-script prayer names in these fixtures.
STATIC: stored goldens are useful regression artifacts, but do not establish general accessibility, internationalization, current screenshot reproducibility or semantic correctness. Capture library configuration/CI record-vs-verify mode remains to inspect. No actual screenshot test executed.

### F26-08 — Positive/negative semantics-node checks are bounded end-to-end evidence

FACT: LauncherScreenPrayerStripTest.kt:100–110 changes/reset Main dispatcher; 112–205 assembles actual VM with many fakes (including separate fake stores, configured provider, test agent registry); 208–259 checks absence/presence of a node with content description containing "prayer times" under two independently constructed initial states; 269–298 checks Russian Fajr content description with fixed clock and absence of raw FAJR.
STATIC: test does not drive transition on one VM from unavailable to configured, change preferences during calculation, exercise navigation, reproduce actual screen-reader speech, or establish all absence conditions. A missing semantic node is not identical to no rendered pixels; positive control helps against vacuity but does not prove the universal property. The harness differs from production Hilt wiring. No test run.

### F26-09 — Artifact checksums and shape checks do not establish semantic lineage

ARTIFACT: all six stored binaries retrieved, size matched, PNG chunk CRC and gzip trailer CRC/size verified; rows checked with stated predicates. FACT: generator from CP25 downloads mutable upstream and does not persist upstream hash in emitted data; screenshots contain IHDR/IDAT/IEND only in inspected chunks, and fixture code defines capture settings.
STATIC: stored baseline or valid gzip bytes can be internally consistent without certified generation process, current provenance, numerical accuracy, or agreement with pinned dependencies. Need build evidence, exact upstream digests, test recipe/environment and explicit acceptance policies. No claim of compromised artifacts.

## 5. Engineering mechanisms to investigate for reuse

- Offline searchable data resource with injected input stream and bounded candidate results; lazy loading and synchronization, subject to failure-state refinement.
- Typed domain state and controlled fake ports; reusable only under explicit conformance scope.
- Stored visual regression evidence in multiple display configurations, coupled with semantic-node assertions.
- Separation of display projection, canonical entity identity and actual invocation/selection payload.
- Binary provenance inspection and resource checks independent of application execution.

## 6. Scientific research obligations

R26-A — Identity adequacy under projection. Let E be entities, V:E→O observer-facing representation, K:E→I operational key, and R relevant distinctions. Candidate adequacy property: V(x)=V(y) implies R(x)=R(y) for any decision requiring R; similarly K(x)=K(y) implies computational equivalence for cache reuse. Stored Cazombo records demonstrate non-injectivity for coordinate-sensitive R under the existing view/key. Investigate minimal disambiguators and identity independent of human labels, host and model provider. This is a concrete counterexample to uniqueness, not a proof of a general theory.

R26-B — Observation-indexed test adequacy. Define projection O_h by harness and O_p by production observer. Evidence of separability under O_h does not imply separability under O_p when the harness contributes extra labels. Require test oracles to remove fixture-only information and check the production channel. Study visual/semantic equivalence classes and their relation to R24-A/R25-E.

R26-C — Knowledge of absence vs absence of knowledge. Distinguish Ok(empty), Unavailable(reason), Partial(evidence), and Negative(query,coverage). Formulate conditions for sound negative inference, retry policy and observable degradation. Connect to evidence-aware service contracts and reasoning under partial observability.

R26-D — Contract-model refinement. For port P, property set Q and fixture F, study conditions under which test traces over F are admissible abstractions of production traces, and when the reverse direction is required for coverage. Design differential tests for ranking, negative limit, failure and concurrency. A fake need not emulate every property, but evidence claims must respect the refinement relation.

R26-E — Provenance-bound artifact verification. Distinguish byte integrity I, shape S, identity consistency K, semantic validity V, reproducibility R and authenticity A. No universal implication from I∧S to V∧R∧A. Establish artifact certificates with independently justified predicates and replayable analysis recipes. These directions remain hypotheses/obligations, not novelty or formal proof claims.

## 7. Per-file immutable overlay

CODE_PASS: source body inspected. ARTIFACT_PASS: pinned binary content primarily inspected as above, not certified and not counted as executable code. Both count once in the primary-inspected total.

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `core/testing/src/main/java/com/sidr/launcher/core/testing/FakeCityIndex.kt` | `aa2fbbbd3d9fe71f0a98f4a83753cfd49349e71c` | CODE_PASS | 11–22 search and query trace. |
| `core/testing/src/main/java/com/sidr/launcher/core/testing/FakePrayerLocationProvider.kt` | `663076c89fd999af2e8d72e11fd6382293f8b7cd` | CODE_PASS | 12–23 scripted sensing result. |
| `core/testing/src/main/java/com/sidr/launcher/core/testing/FakePrayerPreferencesRepository.kt` | `4c20d5c5a449ef9b3a3c2491e1d864ce4d4a64c5` | CODE_PASS | 16–44 state, failure, writes. |
| `core/ui/src/test/java/com/sidr/launcher/core/ui/component/PrayerSummaryGallery.kt` | `96d5a0ee3f50eabfbb87faff9e1084aed97d7578` | CODE_PASS | 23–129 all 12 gallery entries. |
| `core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrPrayerSummaryScreenshotTest.kt` | `90c7af3313ccb3b7b5ca44b5bc020b934a698e43` | CODE_PASS | 31–95 five capture configurations. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherScreenPrayerStripTest.kt` | `eabd2f95bfe5aaf84bae5aac0772840433ae824c` | CODE_PASS | 93–324 VM assembly, three assertions/fixtures. |
| `core/ui/src/test/screenshots/prayer_summary_dark.png` | `bc0dc1b29d811a0fc82e5ed40605ab9a59db571f` | ARTIFACT_PASS | CRC/shape, visual inspection; dark baseline. |
| `core/ui/src/test/screenshots/prayer_summary_light.png` | `edd8a5942ee281cd3836330b2fd99e1513408b22` | ARTIFACT_PASS | CRC/shape, visual inspection; light baseline. |
| `core/ui/src/test/screenshots/prayer_summary_fontscale2.png` | `643801bbb2a93b07208774c727b434e04984ef5d` | ARTIFACT_PASS | CRC/shape, visual inspection; vertical layout. |
| `core/ui/src/test/screenshots/prayer_summary_rtl.png` | `cb1d3fa17e8f7ae2b7db197f0b74f298dd6ba8cb` | ARTIFACT_PASS | CRC/shape, visual inspection; mirrored ordering. |
| `core/ui/src/test/screenshots/prayer_summary_pseudolocale.png` | `1dfa5db614ab05fda9edc9bf0486e8ef46ba648a` | ARTIFACT_PASS | CRC/shape, visual inspection; expanded status labels. |
| `data/prayer/src/main/assets/prayer/cities.gz` | `2de3d6dcde90abc4e59bc4bd906153d7b913d419` | ARTIFACT_PASS | Full payload decompressed, CRC and rows measured, identity collisions. |

Revisited without counting: BundledCityIndex.kt, PrayerSettingsScreen.kt, SidrPrayerSummary.kt; earlier cache-key and golden fixture evidence from CP25. Earlier checkpoint text/name occurrences checked in batches; no complete independent reconstruction of cumulative ledger.

## 8. Cumulative accounting

| Category | CP25 | Delta | CP26 | Percent |
|---|---:|---:|---:|---:|
| Primary inspected (CODE_PASS + ARTIFACT_PASS) | 490 | +12 | 502 | 53.69% |
| Partial only | 28 | 0 | 28 | 2.99% |
| Unexamined | 417 | -12 | 405 | 43.32% |
| Total | 935 | 0 | 935 | 100.00% |

Primary subtotal 496 code/source passes and 6 binary passes. 9 findings; 5 research tasks. Existing register remains immutable. New ARTIFACT_PASS classification explicitly introduced for binary artifacts as a subcategory of primary inspection; not an alteration of old entries or a claim of certification.

## 9. Limits and next checkpoint

No app build, Gradle/test run, regenerated screenshot, Android execution, live accessibility test, upstream source verification, numerical accuracy experiment, geographic validation, or formal proof. The binary inspection is genuine but bounded to supplied pinned bytes, custom decoder and observed pixels. No independent SHA computation; connector-returned blob IDs matched inventory. No claim that all prayer-related transitive dependencies have been exhausted. CP27 should return to outstanding launcher/session lifecycle and concurrent execution, prioritize earlier partials, review actual call sites, state ownership and cancellation/recovery invariants, then remaining host adapters and build inventory (including screenshot comparison mode). AR0.1 OPEN; AR0.2 not started. Continue current chat for the next coherent batch if sufficient context; new chat only on natural handoff or actual context/connector limitation.

## 10. Integrity

Only add this document on CP25 parent. Verify diff before branch update and branch/immutable register afterwards. No change to source, tests, resources, configurations, previous checkpoints or register. Actual published commit SHA reported externally.
