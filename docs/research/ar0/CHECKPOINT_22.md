# AR0.1 — checkpoint 22: capability presentation, permission knowledge and speech-input trust boundaries

## 1. Status and provenance

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research control parent: cb776d7c99cffe194c199aab812f3cb615c426bb; SidrOS branch matched at start. Immutable inventory blob 708151990a65855e8093094fe9f07be4ed46020f. Checked CP01–21 overlays for candidate path duplication and CP21 continuation/accounting. 27 new initial passes (14 implementation/fixture Kotlin files, nine test files, one Gradle config, three XML resources); no new partials or promotions. All new source retrieved at pinned SHA; blobs match original register. Cumulative 443/935, 30 partial, 462 unexamined. Prior launcher and domain passes not counted again. FACT denotes code/config/assertion observation; STATIC denotes derived conditional scenario; HYPOTHESIS denotes research candidate. DYNAMIC and FORMAL: no new results.

## 2. Scope

Complete the five preview routes identified at CP19, their test sources and common banner; reconstruct permission education, dismissal persistence, voice input adapter and callback lifecycle; compare consent resource text in three languages and inspect permission module configuration. Read complete executable bodies or complete XML/config entries of files in ledger. Targeted review of previously examined launcher wiring. Ordinary localized resources, full launcher concurrency, wider build and resource adapters deferred to preserve depth.

## 3. Reconstructed mechanisms

The five preview composables render fixed example content with a shared not-live banner. Tasks can navigate to Moments; Moments and Terminal have back callbacks. Terminal holds local text, clears it on submit, and its transcript column has no children. Agent controls and sample execution consent controls have empty callbacks. These are reachable presentation artifacts, not runtime implementations of the depicted functions.

PermissionEducationViewModel derives a feature from navigation state, samples PermissionChecker, observes a feature dismissal flag and updates UI status from result callbacks and resume checks. Screen maps feature to Android permission, offers system request or settings recovery, and distinguishes its own rationale from system dialog. PermissionPrefsRepositoryImpl has a persistent key for wallpaper alone; all other features return false and accept a no-op setter. All five current PermissionFeature enum entries are requestable.

VoiceModule binds singleton SpeechInputSource to AndroidSpeechInputSource. LauncherScreen checks microphone permission on tap; LauncherViewModel checks mic preference and availability, delegates to LauncherVoiceInput; partial text follows command edit path, final text follows edit then submit. Android adapter builds a callbackFlow, posts recognizer creation and teardown on main looper, prefers on-device recognizer and otherwise uses system recognizer with offline preference, emits first nonblank hypothesis, normal completion or typed error. Availability is an OR of four host observations.

## 4. Findings and evidence

### F22-01 — Five advertised surfaces are previews, not executable subsystems
FACT: ActivityPreviewScreen.kt:35–98 hardcodes four timeline rows and persistence copy; AgentsPreviewScreen.kt:41–109 has sample agent, tool/permission labels and empty control callbacks; TasksPreviewScreen.kt:40–58,69–117,145–169,192–214 renders static intent, plan, execution, consent and result samples; MomentsPreviewScreen.kt:45–75,86–147 contains three static outcomes and empty action callbacks. TerminalPreviewScreen.kt:71–145 maintains local input only; transcript column is empty and submit clears input/focus. AppNavHost route mapping was identified at CP19; current finding is grounded in actual screen bodies, not earlier design documents.
Conclusion: no task execution, agent pause, activity retrieval, remediation or interpreter invocation implemented in these screen bodies. This does not rule out separate domain/runtime capabilities elsewhere. Do not count preview features as delivered system capabilities.

### F22-02 — Honesty markers are useful but not capability enforcement
FACT: SidrPreview.kt:36–78 supplies badge and banner, banner has overridable text and heading semantics. The five screens call it. Activity/Agents/Tasks preview tests assert banner and example text; Moments test asserts three chip labels. TerminalPreviewScreenTest.kt:36–43 checks banner and prompt only, despite broad test name; 45–62 exercises a sample input, submits, asserts text gone and zero transcript children. SidrPreviewTest.kt:18–26 checks two labels.
STATIC: a visible label is not a proof that no external action occurred; the terminal test oracle checks displayed semantics, not external effects. The current terminal body itself contains no interpreter call. Other preview tests do not interact with the inert actions. Banner semantics and effect authority are independent. Research should distinguish display claims from evidence-bearing capability state.

### F22-03 — Permission dismissal persistence is inconsistent with requestability
FACT: PermissionFeature.kt:29–41 declares all five entries requestable. PermissionEducationScreen.kt:194–200 offers Don't show again for requestable non-granted features. PermissionEducationViewModel.kt:60–67,123–135 observes and writes per-feature dismissal, optimistically sets local true. PermissionPrefsRepositoryImpl.kt:36–66 has key only for WALLPAPER; for VOICE_INPUT, CALENDAR_SUGGESTIONS, LOCATION_SUGGESTIONS, PRAYER_LOCATION reads flowOf(false) and setter returns Success(Unit) without persistence.
STATIC: for any of these four features a dismissed UI state can be true in the current VM, yet a recreated VM reads false from the real repository. A successful return from setter is not durable acknowledgment. PermissionPrefsRepositoryImplTest.kt:67–81 explicitly asserts no-op success for VOICE_INPUT and describes it as dormant; the enum now declares it requestable. PermissionEducationViewModelTest.kt:97–128 tests fake persistence for default wallpaper, not these live-feature cases. This is a code-level inconsistency, not a measured device failure.

### F22-04 — Permission state is knowledge reconstructed from observations, not a single fact
FACT: PermissionEducationViewModel.kt:44–57 defaults absent or unrecognized feature to WALLPAPER; 92–105 live GRANTED wins, prior PERMANENTLY_DENIED persists against any non-grant, otherwise live status wins; 114–120 maps request callback booleans. PermissionEducationScreen.kt:72–96 samples on resume, uses shouldShowRequestPermissionRationale after callback (fallback true if no Activity). AndroidPermissionChecker.kt previously counted CP20 supplies basic grant/deny observation; no durable permanent-denial state in this VM. Test file 142–172,188–242 asserts reconciliation and unknown-argument fallback with fakes.
STATIC: a newly created VM with checker DENIED has no historical permanent-denial knowledge, whereas existing VM can retain PERMANENTLY_DENIED for the same checker observation. If requestability changes while grant remains denied, refresh cannot independently resolve it. Unknown feature routes show wallpaper rationale rather than explicit unknown/error; actual wallpaper effect still requires subsequent user action. Distinguish policy authority, observed grant, historical evidence and recovery affordance.

### F22-05 — Purpose-specific disclosure does not establish purpose-specific enforcement
FACT: PermissionRationale.kt:19–28 maps each feature to separate rationale; PermissionEducationScreen.kt:214–220 maps both location suggestion and prayer location to ACCESS_FINE_LOCATION. Separate resource strings describe different uses. Screen chooses CTA/status from feature and checker state, not a scoped authorization token. PermissionEducationScreen.kt:270–291 starts wallpaper chooser/settings and silently catches ActivityNotFoundException.
Conclusion: the disclosure distinction is valuable, but this screen/adapter mapping does not itself enforce use-limited capability grants, report successful picker/settings action, or ensure user-understood purpose. Other policy gates remain outside scope. Do not infer OS permission equals system-wide consent for arbitrary reuse.

### F22-06 — Voice recognition preference is not verified locality
FACT: AndroidSpeechInputSource.kt:136–155 chooses on-device only on supported API with availability true; otherwise createSpeechRecognizer and EXTRA_PREFER_OFFLINE=true. Error mapping 162–176 includes network/server errors. VoiceModule.kt:22–30 binds Android adapter. No speech-source backend identity or locality in delivered Partial/Final/Error values at 78–103.
STATIC: when on-device branch unavailable, fallback service behavior is outside this implementation; offline preference does not establish that audio stays on device. No network inspection or external service execution. The inspected English/Russian/Turkish copy says recognition is preferred on-device, not that it is always local.
Implication: portable sensory capability must expose actual processing locus, service identity, data-use authority and confidence independently from preferred mode.

### F22-07 — Availability signals are not executable capability certificates
FACT: AndroidSpeechInputSource.kt:185–224 availability combines framework, on-device, resolvable service and resolvable activity signals by OR. Execution at 108–119 and 136–144 calls SpeechRecognizer APIs, not the resolved speech activity. SpeechRecognizerAvailabilityTest.kt:9–55 explicitly accepts activity-only and service-only snapshots and checks all false.
STATIC: an activity-only snapshot yields available=true without a corresponding activity invocation in listen(). This does not establish actual recognition failure on any device, but the observation is insufficient to certify the selected execution path. LauncherViewModel.kt:208–225 recomputes showMic on preferences emissions, not on explicit recognizer-availability changes; startVoiceInput at 536–545 rechecks availability.
Implication: separate discovery, verified readiness, authorization and successful execution.

### F22-08 — Recognition event transport loses evidence and has incomplete failure fencing
FACT: AndroidSpeechInputSource.kt:69–134 uses callbackFlow, ignores trySend results, extracts only top nonblank result (179–182), sends Ended even if no usable final text, and closes on result/error. It uses AtomicBoolean to handle queued create after teardown and main-thread cleanup with stop/cancel caught. createRecognizer/setRecognitionListener/startListening at 108–119 are in a posted callback without local exception mapping; destroy at 129 is not caught. LauncherVoiceInput.kt:45–58 cancels old job and collects new one, ignores Ready and Ended, no explicit session generation fence or catch at this seam. FakeSpeechInputSource.kt:18–56 emits scripted states sequentially, retains language tags.
STATIC: empty result bundle leads to Ended without Final or Error; consumer silently ignores Ended. If trySend fails (closed or unavailable buffer space), result delivery is not checked. If posted setup throws, it is not translated to the typed Error at this boundary. Old/new session quiescence is not proved by cancel() alone; actual scheduling and platform callback semantics need dynamic checks. No claimed resource leak, crash or dropped transcript reproduced.
Implication: session-scoped sensory events with explicit terminal outcome, backpressure/failure policy and resource-release acknowledgment are useful research candidates.

### F22-09 — Speech becomes command input before certainty is established
FACT: LauncherScreen.kt:151–159 checks RECORD_AUDIO on tap and routes to education if denied. LauncherViewModel.kt:426–443 maps Partial to commandSession.onChanged, Final to onChanged then submit, Error to feedback. startVoiceInput at 536–545 checks user preference and source availability, not microphone status itself. AndroidSpeechInputSource.kt:179–182 keeps only top hypothesis and no confidence.
STATIC: partial hypothesis can replace the current command input; final transcript submits through normal command path without a separate voice-transcript review at this seam. This does not bypass downstream command consent policies or prove unauthorized effects. Programmatic startVoiceInput bypasses screen-level permission check; OS permission remains external enforcement. Need inspect cancellation of active recognition when preference changes, backgrounding and interaction with simultaneous keyboard edits; no exhaustive call-site claim.
Implication: sensor observation, interpreted intent and authorized execution are distinct states.

### F22-10 — Consent text can diverge semantically across locales and from implementation
FACT: permission_education values/strings_locked.xml:15 and values-tr/strings_locked.xml:12 say tap/touch microphone; values-ru/strings_locked.xml:12 says hold microphone icon. LauncherScreen.kt:151–159 implements tap callback; LauncherVoiceInput.kt:45–58 starts a collection without a release callback in that class. English/Russian/Turkish location rationale (17/14/14) says recent fix; previously counted LocationSuggestionProvider.kt at CP20 checks existence without age threshold; revalidation needed before broader claim. All three resource files have five matching rationale keys. Turkish prayer text uses 'kaydedilmez' which can mean not recorded/saved although earlier clause mentions rounding before storage; interpretation requires language/owner review.
Conclusion: concrete tap-vs-hold wording discrepancy is present; background/no recording and location retention guarantees are not proven by these strings. Owner-review comments are not a technical proof or verified signature. Consent semantics should be validated against actual transitions and cross-language equivalence; no copy changes.

### F22-11 — Permission feature modularity is useful but host-bound
FACT: feature/permission_education/build.gradle.kts:1–33 uses Android library, Compose, Hilt, compileSdk 37, minSdk 28, JVM 17; 35–56 depends on core common/ui, domain, Android UI/lifecycle and Hilt; no direct feature/data project dependency listed. Test deps include core testing, JUnit and coroutine test. Actual Screen binds Android ActivityResult, manifest permissions and settings; VM uses domain interfaces and SavedStateHandle.
Conclusion: separation of policy-facing view model and host UI/adapter is promising, but compile-time module direction is not portability proof or a security boundary. Build not run; transitive dependency graph and Gradle convention checks pending.

## 5. Engineering mechanisms worth further analysis

- Explicit preview labeling and separation of simulated and actual execution.
- Feature-specific permission explanations and resume-time grant reconciliation.
- Domain speech interface and host-specific callback adapter with typed errors.
- Shared command path for keyboard and voice; injected/scriptable sensory source.
- Main-thread recognizer teardown and cancellation-aware resource lifecycle.
- Per-feature preference repository interface; actual missing keys are a limitation, not a reusable guarantee.

## 6. Research tasks

R22-A — Evidence-backed capability semantics. HYPOTHESIS: for a capability c and context s, distinguish advertised A(c,s), discovered D(c,s), authorized G(c,s), executable E(c,s) and observed success O(c,s). Neither A nor D alone implies E. Seek sufficient evidence for readiness and authority under host changes, with separate simulation mode. F22-01/07 provide examples, not a general impossibility theorem.

R22-B — Epistemic authorization and durable intent. Model observations of permission state as non-injective projection from host state; study memory of stronger observations, revocation, re-requestability, purpose-bound authority and durable user decisions. Distinguish successful storage, no-op acknowledgment, ephemeral display and recoverability. F22-03/04/05.

R22-C — Trustworthy sensory-to-intent transition. Investigate typed sensory evidence (session, modality, source, confidence, processing locality, timestamps, finality), explicit cancellation/termination semantics and authorization before effects. Study safety and liveness under overlapping sessions, buffer loss and host errors. F22-06/08/09.

R22-D — Semantic correspondence of user-facing claims. Investigate how to associate localized consent and status propositions with executable predicates and evidence, including translation equivalence and simulation-vs-live classification. Test oracles should distinguish actual external effects from display alone. F22-02/10.

No final architecture, platform choice, new proof or novelty claim.

## 7. Limits

Static source/config/resource inspection only. No build, tests, UI render, microphone access, recognition, network experiment, device permission request, filesystem mutation, or formal verification. Framework/service contracts not independently verified. The five screen classification concerns these concrete bodies, not all project functionality. Scope autonomously limited to coherent preview, permission and voice seam; remaining resources, build configs, launcher concurrency and previous partials remain open. Existing findings used only for continuity and duplicate accounting.

## 8. Ledger

All paths at pinned source. CODE_PASS is first executable or configuration/resource pass, not acceptance. No previously counted file included in increment.

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/preview/ActivityPreviewScreen.kt` | `0021c44c489d8808a375bf7da0415878e8092e69` | CODE_PASS | 35–98 static timeline. |
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/preview/AgentsPreviewScreen.kt` | `c1de147b4755c9b82b95055f390b8f9831359418` | CODE_PASS | 41–109 mock agent and inert actions. |
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/preview/MomentsPreviewScreen.kt` | `f61b96c37b17a400b51ed4dbba09e6ccef201941` | CODE_PASS | 45–148 static result/partial/error, back callback. |
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/preview/TasksPreviewScreen.kt` | `475bee325b5f4e73b478e8fa9333e99affa758f3` | CODE_PASS | 40–215 static intent/plan/execute/result, inert gate. |
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/preview/TerminalPreviewScreen.kt` | `987e6fd62e9505850efbcdcfb888a66a8592f945` | CODE_PASS | 71–197 local input, empty transcript. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/preview/ActivityPreviewScreenTest.kt` | `0257edd16891b77b8a6a884edb986095c3aaf074` | CODE_PASS | 21–46 text visibility. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/preview/AgentsPreviewScreenTest.kt` | `f04a807d515e0f4b0b58d3db80730327b4a5939b` | CODE_PASS | 18–41 banner and title. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/preview/MomentsPreviewScreenTest.kt` | `10eef4134ed83562cf9b74859518a41dbd14bab7` | CODE_PASS | 19–49 three status labels. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/preview/TasksPreviewScreenTest.kt` | `8a1eac4a380d972582836d246fb18a55b187eb0f` | CODE_PASS | 20–45 banner and plan disclaimer. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/preview/TerminalPreviewScreenTest.kt` | `7055d5068c480e4d76731d72dbd5b6a63cf94a8f` | CODE_PASS | 31–62 initial display and one submit interaction. |
| `core/ui/src/main/java/com/sidr/launcher/core/ui/component/SidrPreview.kt` | `b94099a29194949ef8cf327a5f0abf25804bdb64` | CODE_PASS | 36–79 badge/banner. |
| `core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrPreviewTest.kt` | `a0d27074e872b0fb4423e9a26c57a7bc918430c4` | CODE_PASS | 13–28 labels. |
| `feature/permission_education/src/main/java/com/sidr/launcher/feature/permission_education/PermissionEducationScreen.kt` | `a982b4ec04bd460c07dbd21236763d11fafef734` | CODE_PASS | 59–291 permission request, lifecycle, rationale, settings/picker. |
| `feature/permission_education/src/main/java/com/sidr/launcher/feature/permission_education/PermissionEducationViewModel.kt` | `45e7968cf1565a2e9a52f22a008c74a2615f163c` | CODE_PASS | 35–151 status reconciliation, optimistic dismissal. |
| `feature/permission_education/src/main/java/com/sidr/launcher/feature/permission_education/PermissionRationale.kt` | `71a77578bb892a6bd962390154fe49f621626d12` | CODE_PASS | 18–28 purpose-specific resource mapping. |
| `feature/permission_education/src/test/java/com/sidr/launcher/feature/permission_education/PermissionEducationViewModelTest.kt` | `2c1417fa0fa1fa0f8b4e2910cbbf1a37dc009461` | CODE_PASS | 24–243 fake permission transitions and dismissal. |
| `data/repository/src/main/java/com/sidr/launcher/data/repository/preferences/PermissionPrefsRepositoryImpl.kt` | `b1b58381bf30c15156b9e4eca9ff4a2f09e4bdf1` | CODE_PASS | 31–67 wallpaper-only persistent key. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/preferences/PermissionPrefsRepositoryImplTest.kt` | `24b61d5f2f3a1a6c7c626d063e001ad7f4164382` | CODE_PASS | 20–82 reopen and stale dormant-feature assumption. |
| `feature/permission_education/build.gradle.kts` | `ea76bbcb7fb49efb1790b33016e1613ae79bb06d` | CODE_PASS | 1–57 Android module, dependencies. |
| `feature/permission_education/src/main/res/values/strings_locked.xml` | `ce1fe0c91d4eb1327836d32ae84513f41b6a7bd1` | CODE_PASS | 13–19 five English rationales. |
| `feature/permission_education/src/main/res/values-ru/strings_locked.xml` | `423decc5c82f0351017fb17c674e1b0483ce87de` | CODE_PASS | 10–16 hold-mic wording. |
| `feature/permission_education/src/main/res/values-tr/strings_locked.xml` | `220ead0989cd0a39bb4b440dd40a9c4689401887` | CODE_PASS | 10–16 touch-mic wording and prayer wording. |
| `app/src/main/java/com/sidr/launcher/di/VoiceModule.kt` | `b1c8228d7d1c1f2c86813e6ca7e2519a002dfb11` | CODE_PASS | 22–31 singleton binding. |
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherVoiceInput.kt` | `58f0e2bd8bb23a17fb11c62c4ea3dea07cb1cfb0` | CODE_PASS | 32–59 cancel-and-restart event dispatch. |
| `core/android/src/main/java/com/sidr/launcher/core/android/voice/AndroidSpeechInputSource.kt` | `f3dd351f316830aaf3459b98636a3873f33e78fd` | CODE_PASS | 56–225 recognizer, events, cleanup, availability and locality. |
| `core/android/src/test/java/com/sidr/launcher/core/android/voice/SpeechRecognizerAvailabilityTest.kt` | `39452bc47d432e8010e5e261ba81dfc3d9c08fea` | CODE_PASS | 7–56 Boolean availability cases. |
| `core/testing/src/main/java/com/sidr/launcher/core/testing/FakeSpeechInputSource.kt` | `548c123f83eedd9a1d8f6f8d5ffeddd6491a3142` | CODE_PASS | 18–57 scripted event source. |

Revalidated without increment: PermissionFeature.kt (d9cb731a0b5983d45398c6f4af65c0e228f7ea6b, CP06); LauncherViewModel.kt (e4bb2b3f48afea44b04d7ab39ee27eedb8285ffa, CP15, lines 204–225,426–447,536–545); LauncherScreen.kt (0a47322292156de48529293d5f43236845ee8757, prior PARTIAL, targeted 148–159,216–217, remains partial). Other previously identified implementations referenced as context, not counted or independently revalidated here.

## 9. Cumulative statistics

| Category | CP21 | Delta | CP22 | Percent |
|---|---:|---:|---:|---:|
| CODE_PASS | 416 | +27 | 443 | 47.38% |
| Partial only | 30 | 0 | 30 | 3.21% |
| Unexamined | 489 | -27 | 462 | 49.41% |
| Total | 935 | 0 | 935 | 100.00% |

11 new findings, four research tasks; no new dynamic or formal results. Domain test count unchanged.

## 10. Next checkpoint

CP23: inspect remaining Android resource/capability adapters (connectivity, wallpaper, prayer location, host action seams as inventory permits), verify consent resource claims against actual implementations, then resume outstanding launcher presentation/concurrency and Gradle build configurations. Prior partials remain open. AR0.1 OPEN; no AR0.2, final design or implementation.

## 11. Integrity procedure

Create exactly one new research file as child of explicit CP21 commit. Compare candidate commit and then published head; report actual resulting SHA after verification. Do not edit source, tests, build configuration, SOURCE_REGISTER.tsv or prior documents.
