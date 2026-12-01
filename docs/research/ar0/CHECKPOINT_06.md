# AR0.1 — checkpoint 06: remaining domain interfaces and contextual services

Status OPEN. Control source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Continues checkpoint 05 (cd917999aec93ec6b8a91caec184f6b40bd77769). 57 additional executable-code passes; cumulative 169/935, 766 pending initial code pass. All 162 commonMain files now have an initial executable-code pass in the register/overlays; comments, test and transitive semantic verification remain incomplete (including previous scans). No build/test/device execution. One large connector batch reached its per-script tool call limit; resumed with smaller batches and counted only returned source. No code or prior documents modified.

## Domain closure (first pass only)

Provider IDs, active configuration and generative stream are abstract ports. Bridge transport and direct response generation are separate. Secret storage and permission checker are also ports, not evidence of cryptographic storage or global authorization. Device profiles express coarse hardware suitability. History, preferences and suggestion cache are distinct from learned procedures and session trace. Suggestions have provider/context/ranking/scheduling seams; heuristic ranker deduplicates actions and weights source/score/time, not general autonomous scheduling.

Prayer module is a domain-specific example of deterministic computation with explicitly typed unavailability, result provenance, date/time-zone state, freshness, and precision-restricted location data. A cache is tied to method/madhab/location label in current domain implementation. Voice input is an event stream separate from model inference. These services may be evidence for generalizable interfaces, not an argument to impose their current platform or application types on a new OS.

## Findings and obligations

- F06-01: Separate direct generation use case calls engine with prompt context and no local-only check in the use case; verify caller and router enforcement, transport configuration, credential separation and error sanitization. Do not infer global non-egress from model-planner route alone.
- F06-02: Permission status, permission-education dismissal, risk, tool availability and principal identity are different concepts. Current interfaces do not establish a general authorization calculus. Trace host permission checks and direct action paths. Device capability denotes resource properties, not authority.
- F06-03: Usage history and AI suggestions default off in domain data class, local-only false; persisted defaults and actual configuration paths pending. Intent match history stores normalized text and lacks explicit deletion in port; inspect retention/cleanup and user controls. Cache records are not equivalent to trusted facts.
- F06-04: Prayer cache match checks location label but not coordinates, timezone or location source. Different locations with identical labels may reuse mismatched data if upstream does not invalidate; inspect concrete cache and setup update paths. VERIFIED_CURRENT denotes successful calculation, not independent validation. Cache-write result ignored. Time/physical correctness and rounding must be tested.
- F06-05: Prayer model excludes precise coordinates by constructor invariant and constrains schedule labels; useful example of representation-level privacy/invariants, not proof of whole-path privacy (raw acquisition, serialized data, logs, egress pending).
- F06-06: Suggestion ranking is heuristic and deterministic conditional on input; no proof score calibration or safety of resulting action. Need trace provider data, scheduling and supported-action gates; voice input may use network depending on concrete implementation.
- F06-07: Shared domain already includes JVM/Android-oriented types (e.g. Java time/Locale usage and NNAPI/property/package/activity concepts). Common source boundary does not imply independence of arbitrary OS/device/language. Reconstruct exact imports/build graph before portability assessment.

## Scientific questions, not architecture decisions

How to preserve evidence quality (freshness, provenance, uncertainty and typed unavailability) across heterogeneous deterministic and probabilistic services; how to distinguish epistemic observations from resource authority; how to make data-minimization constraints compositional rather than dependent on comments. These questions originate in observed code, not an adopted future design or originality claim.

## Per-file overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/ai/AiChunk.kt` | `50cab055ff502a52364078405e41cf539d707117` | CODE_PASS | Streaming text, completed/stop reason, failed events; optional token usage. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/ai/AiChunks.kt` | `bd648c9e8aaa5cb79a7a4beb26a802f3115758b0` | CODE_PASS | Concatenates text chunks, ignores non-text events; caller must distinguish failure/completion. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/ai/AiError.kt` | `ef19136dc0070b56953381db25d97552e7054806` | CODE_PASS | Closed provider error vocabulary with optional detail/status/retry metadata; transport sanitization pending. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/ai/AiProviderConfig.kt` | `8584be334718ced9eed8abb3a665f03f31e68245` | CODE_PASS | Provider/base URL/model/display name and active config flow, set/clear port; secrets separate. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/ai/AiProviderId.kt` | `81c6dfa5fbaa3d83d5f33d6c6eae63e9474c8667` | CODE_PASS | Provider/model IDs are inline strings, no protocol constraint. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/ai/AiRequest.kt` | `8a2f607c233a795b9ce240dd38cb9fa985af15fc` | CODE_PASS | Messages with user/assistant roles, optional system/model, max output and stop sequences. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/ai/GenerateReplyUseCase.kt` | `e2c0cb90d8cd416613f7a2746c3cd02e878e25db` | CODE_PASS | Separate generation path calls engine with PromptContextBuilder request; no local-only check here, inspect caller/router. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/connectivity/ConnectivityChecker.kt` | `c8483bc510ced8a22c226043aed940116c8dd7f5` | CODE_PASS | Synchronous online flag and connectivity Flow. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/device/AppBuildInfo.kt` | `c111284b0a56724336276ea09b35cda4a84a369a` | CODE_PASS | Version-name port. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/device/DeviceCapability.kt` | `ddbc548ea367aea5f2650fe8722a193a3f36cf8a` | CODE_PASS | RAM/cores/NNAPI/thermal/battery properties; no allocator/scheduler. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/device/DeviceProfile.kt` | `c9716122d354c3b2a414a5e9c3c673372cfaeb01` | CODE_PASS | Three coarse device classes. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/device/DeviceProfileProvider.kt` | `647a0cc2feddad098e68e56e32b6200594ceaad4` | CODE_PASS | Profile and raw capability query port. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/permission/PermissionChecker.kt` | `07fecff4c597c6fbf7f3cd33400b15e836f3504a` | CODE_PASS | Feature -> permission status interface. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/permission/PermissionFeature.kt` | `d9cb731a0b5983d45398c6f4af65c0e228f7ea6b` | CODE_PASS | Five requestable feature categories; not generic capability authorization. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/permission/PermissionPrefsRepository.kt` | `c9d819dd3437d23225d832ef16c7485d3e39e159` | CODE_PASS | Feature education dismissal read/write; distinct from permission grant. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/permission/PermissionStatus.kt` | `9b962b9baa45917975828edcaae14dfd131dc0b1` | CODE_PASS | Granted/denied/permanently denied vocabulary. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/security/SecureSecretStore.kt` | `0ec0bba5bc9543d2f6817482435cdaa528797c61` | CODE_PASS | String secret get/put/remove port, per-provider API key names; no storage/crypto guarantee from interface. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/history/AppUsageRecord.kt` | `6bc3581f221a50681e2b9564c7c447f1bf5208b0` | CODE_PASS | Package ID, last-used timestamp, launch count. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/history/IntentMatchHistoryRepository.kt` | `ad813679cc115ddd6282666cb08887969c8a3e51` | CODE_PASS | Observe and record intent matches, no explicit deletion port. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/history/IntentMatchRecord.kt` | `45681db47b66475af82d2a066351153f15bfa3f8` | CODE_PASS | Normalized text, type, confidence and timestamp. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/history/IntentMatchType.kt` | `eb93509f6f339e65d44ba79dc5f3564b5941dd63` | CODE_PASS | Five match categories. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/history/SuggestionRankingRecord.kt` | `53369fe99f97f915a4b45eeb99bc24bacb1f2e33` | CODE_PASS | Action ID/label/score/update time. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/history/SuggestionRankingRepository.kt` | `f6d4d239dd30f7061977421d3e5a4cced2a326a5` | CODE_PASS | Observe/upsert ranking records. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/history/UsageHistoryRepository.kt` | `a1102e7730c07cdab9ddd9257e394bd7bab8caf8` | CODE_PASS | Observe app usage, record launch, cleanup by cutoff. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/model/InstalledApp.kt` | `5b0f22bf77a60ec99b9f369888a8b57e7cfd69c4` | CODE_PASS | Package, label, optional activity identity. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/CachedSuggestion.kt` | `22758fdf1e63120a900aff5006780ab77eaf20b5` | CODE_PASS | Label and action ID only. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/DeviceProfileCacheEntry.kt` | `0b3aa0c627d15339c8d1e9c5b6fc289eb2274223` | CODE_PASS | Low-end flag and cached timestamp. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/DeviceProfileCacheRepository.kt` | `e2e80d21a1add496997a6690d5a43b9b65fad1ab` | CODE_PASS | Observe/update/clear cached profile. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/FavoriteEdits.kt` | `3cab787db7abd03db03d2fd96e949246005d845b` | CODE_PASS | Pure pin/unpin/hide transforms maintain disjoint pinned/hidden state when pin/hide applied. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/FeatureFlagRepository.kt` | `89eca41e7263f1981c3325548ad3576e89bcd33b` | CODE_PASS | Observe/update flag set. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/FeatureFlags.kt` | `013cc8aec40040c46baa1b7b3b31dc392efe610b` | CODE_PASS | AI suggestions and usage history default off; local-only mode defaults false; runtime storage defaults pending. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/SuggestionsCacheRepository.kt` | `a45c7cfe97c652f7e898b89b6759bf2bfce5f04d` | CODE_PASS | Observe/update cached suggestion list. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/UserPreferences.kt` | `f27f7f347a5a7ad57b8248846eb8db4b9a9f0b28` | CODE_PASS | UI prefs, favorites, mic enabled by default, default web search template; actual validation/use pending. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/preferences/UserPreferencesRepository.kt` | `d262430a961a80fc0046647a9c9f694e69bdfbdd` | CODE_PASS | Observe/update user preferences. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/repository/InstalledAppsRepository.kt` | `cf72fbf0a07e32a3d769833f67df5e02763d3340` | CODE_PASS | Suspend installed-app enumeration with OperationResult. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/result/OperationError.kt` | `0433681e3c02ac06253144762acb70ccdf46bc16` | CODE_PASS | Network/AI/permission/device/unknown failures. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/result/OperationResult.kt` | `aa9af4d4a83574ae090c8a3c08a50c4eba3ccc96` | CODE_PASS | Covariant success/failure sum type. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/result/TestFixtures.kt` | `2b262d2040e19a4069f483a2c7b3dd3240f76256` | CODE_PASS | Success/failure constructors in commonMain, no runtime test execution. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/suggestions/Suggestion.kt` | `5fa541957a31b71619612447574a7d358b02dd70` | CODE_PASS | Label/action/source/score; sources include usage/time/calendar/location/semantic. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/suggestions/SuggestionActionTargetResolver.kt` | `f078a18385c0d795da5b197aea4f33189bc6d915` | CODE_PASS | Alarm/camera anchors, resolved label/action, supported-action check. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/suggestions/SuggestionContext.kt` | `d3c37e621eabdb321f6a6e6ccabac0f8e19b8a5d` | CODE_PASS | Time of day, timestamp, optional typed prefix. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/suggestions/SuggestionEngine.kt` | `69f370f9d2cfd6a29ec5951028e8531b6600ee04` | CODE_PASS | Observable suggestions and refresh result port. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/suggestions/SuggestionProvider.kt` | `126e65cff189477ef396526c5db56a166b3ccca2` | CODE_PASS | Candidate production port from context. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/suggestions/SuggestionRanker.kt` | `6e9f2a28d7298cc00aabce243150368b98d97bc3` | CODE_PASS | Heuristic weighted score using source and time priors, deduplicates by action ID, deterministic sorting, cap default 5. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/suggestions/SuggestionScheduling.kt` | `acaa984211f7333c9701ea54341a4efc52700e6d` | CODE_PASS | Ensure-scheduled port; no general agent scheduler semantics. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/CityIndex.kt` | `857a82074932886be25d49adcbe5d42b24909f59` | CODE_PASS | Local city search port, query/limit. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/GetPrayerContextUseCase.kt` | `54d1205bc207ce1e1bea6184896deef41a305a5d` | CODE_PASS | Reads setup, validates zone, derives local date/time-zone conflict; emits matching fresh cache then local calculation, stale fallback or unavailable. Cache matching compares authority/method/madhab/location label only; write result ignored. Next prayer strictly after current instant. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/PrayerCalculator.kt` | `cf5666757e0bcf90691081efcf0a3301ceacf44a` | CODE_PASS | Local-date/location/method/madhab calculation result interface. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/PrayerContext.kt` | `989cea5bd66863d8e5b130fc8929a9fa77da89ad` | CODE_PASS | Unavailable or available schedule with provenance, freshness, timezone state and next prayer; nonempty invariant. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/PrayerLocationProvider.kt` | `880b4bb26cc74760e665f1249afc3d78fa6709aa` | CODE_PASS | Optional location result port. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/PrayerModels.kt` | `32a73bcedd4cbdcbc96b9f80badd541381570bcf` | CODE_PASS | Constructor invariants require 2dp coordinates and valid ranges, exactly five named prayers and optional labeled sunrise; authority LOCAL_CALC, provenance, freshness and zone conflict enums; not proof of physical accuracy. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/PrayerPreferencesRepository.kt` | `9294b9e7cf5ee296181f3d3e8eb4eb6e44eff646` | CODE_PASS | Observable setup, save/clear method/madhab/location. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/PrayerScheduleCache.kt` | `102ba09a270f4d4b06fb5c543121880ec5d40d2a` | CODE_PASS | Read/write/clear schedule plus provenance. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/prayer/SupportedPrayerMethods.kt` | `f16fcfcf6fa155688f17fb514272a36c086074f1` | CODE_PASS | Eleven named calculation method IDs/labels; mapping to implementation pending. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/voice/SpeechInputSource.kt` | `f4611db35287a561a7b4239f23beb81696c86902` | CODE_PASS | Availability and stream of recognition state with optional language tag. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/voice/SpeechRecognitionError.kt` | `c88e136659b1bb8a2d10f17a4dbd57385659bd6a` | CODE_PASS | Unavailable/permission/no match/busy/network/timeout/unknown. |
| `domain/src/commonMain/kotlin/com/sidr/launcher/domain/voice/SpeechRecognitionState.kt` | `d847b30e858f2faec5397770b93ea2253f56743f` | CODE_PASS | Ready/partial/final/error/ended event algebra. |

Next: validate ledger coverage across all overlays and inspect domain jvmTest (77 files by inventory minus build and commonMain; previously inspected/scanned files to revalidate), then platform composition and concrete workers, stores, providers, all remaining build/resources/tooling. AR0.1 open, no AR0.2.
