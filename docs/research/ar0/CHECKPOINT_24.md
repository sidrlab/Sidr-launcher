# AR0.1 — checkpoint 24: epistemic presentation, semantic compression and privacy evidence

## 1. Status and provenance

OPEN. Pinned source: 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent: 642df2b57f5574afd7816afcfd7e14582a349ef4; branch matched at start. Immutable inventory blob 708151990a65855e8093094fe9f07be4ed46020f. CP01–23 consulted for overlap and continuation, not independently re-audited. 18 previously unexamined files and one prior TEST_SCAN promoted to CODE_PASS: 6 production Kotlin files, 9 test files including promotion, 3 XML resources and 1 Gradle config. Cumulative 478/935 CODE_PASS, 29 partial, 428 unexamined. All ledger blobs match original register and pinned source. FACT = direct source observation; STATIC = derived conditional scenario, not reproduced; HYPOTHESIS = research candidate. No DYNAMIC or FORMAL results.

## 2. Scope and actual architecture

Completes a coherent presentation/authorization batch around the local computational service from CP23: detail/settings screens, labels, section routes, home projection, shared UI component, selected tests and locked terminology. Completes reading the CP08 partial privacy guard. Actual host request path checks ACCESS_FINE_LOCATION at settings screen and again in provider (CP23); choice of city is manual and offline. Method/madhab choices automatically persist through settings VM when both present. Full settings page presents explicit destructive confirmation for clear location/setup. Detail reads domain context and renders schedule, separate sunrise row, status, and settings links; Home mapper uses context's location zone. Shared summary visually displays times and degraded marker, supplies semantic descriptions for accessibility. The feature has Android library/Compose/Hilt dependencies on domain and core only at direct project-dependency level.

## 3. Findings and pinned evidence

### F24-01 — Independent epistemic dimensions collapse into one status
FACT: PrayerDetailScreen.kt:186–192 and PrayerSummaryMapper.kt:100–106 map time-zone conflict before freshness into one SidrPrayerSummaryStatus; SidrPrayerSummary.kt:46–88,146–158,176–181 renders a single status label and marker. PrayerSummaryMapperTest.kt:133–153 explicitly asserts priority for VERIFIED_CURRENT + CONFLICT, and CACHED_STALE with MATCHES_DEVICE separately.
STATIC: CACHED_STALE + CONFLICT maps to the same displayed status as VERIFIED_CURRENT + CONFLICT. The stale distinction is not recoverable from that status; detail also shows separate conflict warning at 128–134, not an independent freshness warning. No actual UI render. A warning being visible does not establish completeness of relevant warnings.

### F24-02 — Evidence supplied to presentation is not necessarily visibly communicated
FACT: SidrPrayerSummary.kt:116–120 requires only nonblank provenance when prayers nonempty; 152–158 supplies provenance/status/location in contentDescription; 176–203 draws degraded marker and times, but never draws provenance/location text; 207–233 prayer names are semantic descriptions, not visible cell text. Detail uses the same component at PrayerDetailScreen.kt:108–113; its settings rows at 136–154 visibly give method/madhab/location, but no independent visible provenance frame is rendered there. Home uses typed provenance projection in PrayerSummaryMapper.kt:60–63,84–93,114–120.
STATIC: visual-only observation of the shared strip cannot distinguish certain sources or calm statuses (e.g. CACHED_FRESH vs VERIFIED_CURRENT with identical times). This does not imply actual screen-reader inaccessibility; semantics and real accessibility behavior differ. Comment claiming full provenance shown on detail is not by itself evidence of an explicit visible frame. Candidate requirement: define which distinctions must remain available to each intended observer.

### F24-03 — Presence-only provenance invariant is weaker than semantic attribution
FACT: SidrPrayerSummaryInvariantTest.kt:13–34 accepts arbitrary nonblank string "cached" for a one-cell schedule; SidrPrayerSummarySemanticsTest.kt:32–54 uses two cells, status VerifiedCurrent and string "astronomical authority"; shared invariant at SidrPrayerSummary.kt:116–120 does not check names/count, next-marker uniqueness, source validity or correspondence to data. Component firstOrNull at 147 produces a single aggregate next-prayer description while each cell at 215–232 can render its own next marker.
STATIC: caller-provided multiple isNext values or unrelated nonblank provenance can satisfy the UI invariant. Normal domain mapping constrains some of these cases (five names and one next enum); the reusable component alone does not certify them. Not a claim that current normal call sites produce malformed lists. Test design should separate generic view contract from stronger domain-specific semantic contract.

### F24-04 — Home and detail use different timezone sources
FACT: PrayerSummaryMapper.kt:73–83 uses ZoneId.of(available.locationTzId) with no fallback; PrayerDetailScreen.kt:108–123,165–174,237–243 formats with uiState.tzId, falling back to system default if missing/unparseable. CP23 established independent outer/inner setup reads in PrayerDetailViewModel.kt:48–58 and GetPrayerContextUseCase.kt:41–58. Mapper test 38–57,97–113 intentionally sets different device zone and checks correct location-zone times.
STATIC: if wrapper zone and inner context diverge during a concurrent update, detail and Home may format the same epoch differently. Detail fallback can silently use device zone rather than surface a missing zone error; valid normal domain use case resolves zone before Available. No reproduced inconsistency. A single authoritative context should carry display-critical conversion metadata.

### F24-05 — Presentation scope is not a permission boundary
FACT: PrayerSettingsSection.kt:17–34 maps unknown/absent section to null (whole page). PrayerSettingsScreen.kt:121–183 conditionally displays sections and destructive rows only on full page; 275–300 local confirmation state calls onConfirmed after explicit confirm. VM callbacks are not restricted by section (CP23). PrayerDetailViewModelTest.kt:64–118 asserts distinct route strings and pattern shape; PrayerSettingsViewModelTest.kt:276–307 checks section parsing and unchanged persistence semantics.
Conclusion: scoped navigation and clear confirmation valuable as interaction controls, but neither establishes scoped capability authority or runtime route security. Invalid route expands presentation scope, not automatic execution. Tests compare emitted strings, not actual navigation runtime.

### F24-06 — Confirming deletion is distinct from successful deletion
FACT: PrayerSettingsScreen.kt:166–181 and 283–294 uses destructive gate, resets confirming before calling VM. Settings VM clearSetup ignores typed failure then resets UI (CP23, PrayerSettingsViewModel.kt:183–191); clearLocation branches on result at 194–202. Settings test 165–200 covers successful fake clear operations only.
STATIC: user confirmation followed by a typed clearSetup failure can leave durable data intact while view appears reset. This is not a demonstrated filesystem failure or physical erasure claim. UI should distinguish requested, authorized, committed and independently observed deletion; no assumption about policy requiring automatic erase on revocation.

### F24-07 — Typed identity and localized names are separated, but vocabulary coverage is not equivalence
FACT: PrayerLabels.kt:24–44 and PrayerSummaryMapper.kt:132–158 duplicate method-key mappings to resource IDs with raw-key fallback. Device label rendered by source tag in settings 327–332, detail 228–233, Home 188–195, leaving CITY label verbatim. Locked XML base 30–58 has 19 Class B entries (6 names, 11 methods, 2 madhab labels) and untranslated provenance frame; ru/tr 19–41 reproduce 19 keys and contain owner-review text comments. MethodLabelCoverageTest.kt:25–35 checks non-null mapping for every catalog entry in detail feature only; HomeLocationLabelTextTest.kt:31–63 checks base/ru and CITY/null cases; PrayerProvenanceTextTest.kt:33–55 asserts two base-locale rendered frames.
STATIC: duplicate mappings can drift despite stable domain identifiers; coverage of resource ID does not establish translation correctness or semantic equivalence. Owner-review comment records provenance, not cryptographically verified signature. No independent religious terminology judgment; no modifications to strings.

### F24-08 — Privacy field allowlist and sentinel oracle are bounded observations
FACT: PrayerLocationPrivacyGuardTest.kt:46–61 asserts exact four allowed categories; 65–90 reflects top-level declared AiRequest fields and banned field-name substrings. 95–139 checks raw sentinels in message/system/toString and allows user-entered city. 148–179 plants location in FakePrayerPreferencesRepository, reads it back, builds unrelated command through a fresh PromptContextBuilder; fake prefs are not passed to builder.
STATIC: this fixture demonstrates independence at this direct construction boundary, not full application composition, nested arbitrary data, encoded/derived location, serializer, network transport, platform service or other outbound channels. A transformed sentinel may evade substring checks. No actual disclosure observed. Preserve distinction between user-supplied location and implicit context propagation.

### F24-09 — Lexical confinement tests are not whole-program noninterference
FACT: PrayerLocationPrivacyGuardTest.kt:183–274 checks import lines and known reader path set; helper 366–371 only includes .kt files whose paths contain /src/main/, excluding commonMain and other source sets from repo-wide import scan. Prayer-specific scan at 209–240 explicitly includes commonMain/prayer. Guard 5 at 278–320 scans named directories for forbidden terms, not dependency graph. Guard 6 at 324–362 scans data/prayer, feature/prayer and core/android/prayer .kt files for Log. or println, not domain/prayer or all consumers; helper repoRoot 373–379 searches for settings.gradle.kts. Nonempty checks are present.
STATIC: fully-qualified references, indirect wrappers, other source sets/languages, other logging APIs and derived/transitive flows are outside these specific lexical assertions. A same-file added location read could preserve path set. False positives from comments/strings also possible. No claim of an existing leak or failed test. Full source of this previously partial test now inspected, but source scanners were not executed.

### F24-10 — Test names must not exceed their actual oracles
FACT: PrayerSettingsViewModelTest.kt:100–219 covers normal setup/write/clear/device success; 223–272 covers error/no fix and city search; 276–307 covers route semantics. No delayed device-result versus manual selection, clear failure, overlapping save, cancellation or actual permission UI scenario here. PrayerDetailViewModelTest.kt:64–118 focuses route events, not time advancement or cache/data consistency. SidrPrayerSummarySemanticsTest.kt:37–98 checks selected visible/semantic properties and token mapping, not actual screen-reader behavior or combined warning retention. PrayerSummaryMapperTest.kt:97–177 checks selected mapping conditions; no CACHED_STALE + CONFLICT oracle preserving both.
Conclusion: these fixtures are useful regression controls, but do not discharge CP23 concurrency/freshness questions or CP24 epistemic presentation requirements. No test execution claimed.

### F24-11 — Layered modularity is reusable, but current host remains Android
FACT: feature/prayer/build.gradle.kts:1–57 declares Android library, compileSdk 37, minSdk 28, JVM17, Compose/Hilt, domain/core direct project dependencies, test deps. PrayerSettingsScreen.kt:58–82 binds Android permission check; view models and mapper are separate, shared component accepts rendered values/semantic description. No direct feature-to-data project dependency in this config.
Conclusion: candidate separation computation -> context -> presentation, typed IDs -> localization, action gate -> domain operation, host-specific adapter. Module declarations do not certify portability, transitive isolation, or a universal OS abstraction. Build not run.

## 4. Engineering mechanisms to retain as research candidates

Typed method identifiers separated from labels; independent domain freshness/time-zone state; semantic accessibility alongside visual presentation; explicit destructive confirmation; scoped settings navigation; non-vacuous lexical guards and outbound category allowlist; isolated local computational service and separate host permission adapter. These are candidates only, not accepted final architecture.

## 5. Research tasks

R24-A — Semantically faithful compression. HYPOTHESIS: let X be internal epistemic states, V a presentation projection, and Q decision-relevant propositions. For a specified observer/channel, require V(x)=V(y) implies q(x)=q(y) for every q in Q, or make the unresolved proposition explicitly unknown. Study minimal representations preserving independent warnings, provenance, authority and uncertainty under display/resource constraints. Counterexample at F24-01 for Q containing stale status. No general theorem or novelty claim.

R24-B — Observer-relative evidence. Distinguish nonblank metadata, typed provenance, visible/accessible evidence, source authentication and semantic validity; establish explicit view contract and corresponding test oracles. Study user acknowledgment vs durable effect, including deletion. F24-02/03/05/06.

R24-C — Purpose-sensitive information-flow noninterference. Candidate property: under fixed authorized user input U and policy P, varying unrelated private context H must not change externally observable trace T except explicitly permitted declassification. Formulate observation model (body, headers, endpoint, timing, logs and effects) and permitted context; do not infer noninterference from field-name or sentinel checks. F24-08/09.

R24-D — Stable semantic identifiers and host-independent rendering. Study identity, localization equivalence, time-zone snapshot consistency and test adequacy across platforms. F24-04/07/10/11.

## 6. Per-file overlay

All paths pinned to original source. CODE_PASS means primary source inspection, not semantic acceptance.

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `feature/prayer/src/main/java/com/sidr/launcher/feature/prayer/PrayerSettingsScreen.kt` | `de64998f88b9423af20217a733dce39f70316209` | CODE_PASS | 57–332 permission, selection, gated deletion and location labels. |
| `feature/prayer/src/main/java/com/sidr/launcher/feature/prayer/PrayerDetailScreen.kt` | `390afa9d9f26ee91463eaeeedc27efdb215d93f5` | CODE_PASS | 49–243 context projection, status priority and zone fallback. |
| `feature/prayer/src/main/java/com/sidr/launcher/feature/prayer/PrayerLabels.kt` | `f6c35f4ec2ac524b083cb8b49a8d70490a3918c2` | CODE_PASS | 24–44 stable IDs and localized resource map. |
| `feature/prayer/src/main/java/com/sidr/launcher/feature/prayer/PrayerSettingsSection.kt` | `86ae9f44ac0fd237eb0bc80cb467e250109863ef` | CODE_PASS | 17–35 section route, unknown fallback. |
| `feature/prayer/build.gradle.kts` | `eadcfb2a9f1049f969409b5277bd423e21dbeeac` | CODE_PASS | 1–57 host module dependencies. |
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/PrayerSummaryMapper.kt` | `acdfd4d0a6f8660cbf400a6fdeed84064e974341` | CODE_PASS | 23–202 Home context and localization projection. |
| `core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrPrayerSummary.kt` | `dfc94500c688ce7284523dbe8f9dc2564b68b3b1` | CODE_PASS | 33–234 one status, provenance presence, visible/semantic split. |
| `feature/prayer/src/test/java/com/sidr/launcher/feature/prayer/PrayerDetailViewModelTest.kt` | `80eca401410b21deab27ab20842781ad18d22727` | CODE_PASS | 32–119 route oracles. |
| `feature/prayer/src/test/java/com/sidr/launcher/feature/prayer/PrayerSettingsViewModelTest.kt` | `80ddb1c1b934a57bcc211a24148351a5796e1676` | CODE_PASS | 44–308 settings, location, search, route fixtures. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/PrayerSummaryMapperTest.kt` | `ea19c1bfb7f3df48b939e4b4afae88b0ee873fd2` | CODE_PASS | 34–178 zone, status and typed provenance tests. |
| `feature/prayer/src/main/res/values/strings_locked.xml` | `1285c57e0be1c98369f2813849f88b49eb69ae11` | CODE_PASS | 30–58 untranslated frame and locked terminology. |
| `feature/prayer/src/main/res/values-ru/strings_locked.xml` | `39e6811bc7c53766eb1b29951dfd302f8d75a0e5` | CODE_PASS | 19–41 Russian labels. |
| `feature/prayer/src/main/res/values-tr/strings_locked.xml` | `90953fd5e403bee7cd7514b7f1142d72c4ae325f` | CODE_PASS | 19–41 Turkish labels. |
| `core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrPrayerSummaryInvariantTest.kt` | `5c0624c900b27e202b852c62e179e3003d4d3522` | CODE_PASS | 11–35 nonblank provenance invariant. |
| `core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrPrayerSummarySemanticsTest.kt` | `58edd4eb8bad2449db8986afb0d99eb38a13d307` | CODE_PASS | 27–99 semantic labels, next marker, clickability, tokens. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/HomeLocationLabelTextTest.kt` | `c5802e03742be62f04c88da3af3ceb807c22dfc1` | CODE_PASS | 25–64 source-specific localized label tests. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/PrayerProvenanceTextTest.kt` | `c6086ffe60a76f29cc1c069c19b6faced5cd1661` | CODE_PASS | 27–56 two provenance frames. |
| `feature/prayer/src/test/java/com/sidr/launcher/feature/prayer/MethodLabelCoverageTest.kt` | `7f284db7eb857d5cfdf5bebd75db03e5442296c5` | CODE_PASS | 23–37 catalog-to-resource coverage. |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/prayer/PrayerLocationPrivacyGuardTest.kt` | `e59313c3a79987f8192bb38b3a59fadc68cc9832` | CODE_PASS (promotion from CP08 TEST_SCAN) | 42–380 all guard bodies, fixture and scanner helpers. |

Prior CP23 VM/use-case evidence referenced with exact file/line ranges, not re-counted. Source link convention: https://github.com/sidrlab/Sidr-launcher/blob/2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6/<path>#L<start>-L<end>.

## 7. Cumulative accounting

| Category | CP23 | Delta | CP24 | Percent |
|---|---:|---:|---:|---:|
| CODE_PASS | 459 | +19 | 478 | 51.12% |
| Partial only | 30 | -1 | 29 | 3.10% |
| Unexamined | 446 | -18 | 428 | 45.78% |
| Total | 935 | 0 | 935 | 100.00% |

Eleven new finding identifiers, four research tasks; one domain test partial promoted. No dynamic or formal results.

## 8. Limitations, decisions and next checkpoint

No build, test execution, device rendering, screen-reader exercise, HTTP observation, static scanner execution, formal proof, or independent religious/mathematical accuracy verification. CP24 deliberately restricted to actual UI, presentation tests, locked vocabulary and one completed privacy guard; regular localized resources, golden/DST tests, remaining domain test scans, asset, production shared DataStore identity, other resource adapters and build inventory remain open. No assertion that previous counts were exhaustively audited. Scope autonomously chosen to preserve depth.

CP25: inspect remaining prayer numerical accuracy/DST fixtures and GetPrayerContextUseCaseTest (CP08 partial), verify input/date and reference oracle provenance, shared DataStore binding and outstanding resources; then proceed through remaining launcher/session concurrency, host adapters and build configuration. Recommend fresh conversation at this completed checkpoint (natural research handoff, primary coverage crossed half, context accumulated); resume from actual published SHA with this file and earlier overlays, not from summaries alone. Do not invent a context-window exhaustion metric. AR0.1 remains OPEN, no AR0.2 or implementation.

## 9. Integrity procedure

Create only new CHECKPOINT_24.md on CP23 parent. Compare candidate and published head. No source/test/config/register or prior document edits. Actual commit SHA reported after verification.
