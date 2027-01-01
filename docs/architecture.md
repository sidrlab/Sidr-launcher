# Architecture

## Goal

Sidr Launcher is an AI-first Android launcher for Android 9+ (API 28+) that lets users start actions through text, voice, and contextual suggestions.

> **Design & agentic direction (pointers, not duplicated here).** Visual identity = "soft classic grey"
> ([spec](governing/2026-07-10-visual-identity-soft-grey-design.md)); target IA = **4 surfaces**
> (Home · App Drawer · Assistant · Settings). Six-layer agentic target A1–A6 in
> [agentic-os-architecture.md](agentic-os-architecture.md).

## Principles

- AI-first UX, but Android launcher behavior must remain reliable without AI.
- Launcher core features, including home screen, app grid, and app launch, must work fully offline.
- No AI feature should block launcher startup.
- **Understanding belongs to the model; execution belongs to the deterministic layer.**
  *(ADR "2026-08-19 — ADR 1/4 (agentic restart)"; replaces "fast local intent matching runs before any
  LLM call".)* FastPath — the deterministic, localized matcher — answers frequent exact commands without
  a model as a **latency optimization, not a filter on understanding**; the learned-plan cache replays
  already-understood goal shapes offline; everything else reaches the model planner, and a FastPath miss
  is no longer grounds to answer "Unknown command". Nothing the model proposes executes, gains rights or
  leaves the device except through the deterministic gates (`ToolRegistry` → argument validation →
  preconditions → risk gate / consent → loop bounds → egress allow-list → trace). Local-only / offline /
  no-key ⇒ FastPath + plan cache + an honest "this needs network", with byte-for-byte parity kept as a
  test.
- Cloud AI is the default generative path; local AI is optional and capability-gated.
- **Local inference runtime, when a local tier is built, is LiteRT / LiteRT-LM** (ADR "2026-08-19 — ADR
  2/4"), with `AICore` / Gemini Nano as a separate path on devices that have it. **ONNX Runtime Mobile is
  closed** — the NLU/classification/embedding stack (`:data:ai-local`, `LayeredIntentMatcher`,
  `NluConfidenceCalibrator`, `TextEmbedder`) was removed in Этап 0.3 of the agentic restart plan
  (2026-08-19); no model had ever been provisioned.
- AI features degrade gracefully without connectivity.
- Streaming responses use one unified contract: `Flow<AiChunk>`.
- Accessibility features are optional and require explicit user consent.
- API keys must never be stored in source code or plain `SharedPreferences`.
- Secret/API-key storage: `SecureSecretStore` port (`domain.security`) is **built** (Phase 5, Block J).
  Impl: Keystore AES-256-GCM, dedicated `sidr_secrets` DataStore (separate from the privacy-guarded
  `sidr_preferences` store), BYOK model — the user pastes their own provider key; a backend-proxy impl
  swaps in later behind the same port. `EncryptedSharedPreferences` is deprecated and is **not** used.
  DataStore (Block E) holds **non-secret data only** (provider config = base URL + model, not the key).
- API keys must not appear in logs, analytics events, or crash reports.
- Keep business logic independent from Android framework APIs where possible.

## Target stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM + Clean Architecture
- Hilt dependency injection
- Coroutines and Flow
- Ktor client for cloud AI and streaming
- Kotlin Serialization
- ~~ONNX Runtime Mobile with NNAPI where available~~ — closed 2026-08-19 (ADR 2/4); removed in Этап 0.3
- Navigation Compose
- DataStore
- Room
- WorkManager

## Performance budgets

> **Reworked 2026-08-19** (ADR "2026-08-19 — ADR 2/4 (agentic restart)"). These were previously written
> as one kind of number — "hard targets". They are now **three kinds**, because the single-kind version
> had already stopped constraining anything: cold start drifted 504 ms (best ever measured, release
> pre-R8) → 527 (R8) → 750 (Baseline Profile) → **766 ms** (final release), each step with a good local
> reason and no decision to point at; and the heap ceilings had **never been measured at all** (the
> "~98MB → ~75MB" figure recorded in Y1/Y2 is post-R8 APK size, not heap). An unreachable number stops
> being a constraint.

### 1. Invariants — do not float. A violation is a broken product.

- First home frame renders without a loading spinner. *(achieved)*
- FastPath feels instant: rule-based intent match `< 10ms`. *(achieved)*
- No AI feature blocks launcher startup; the offline core is never gated on the agent stack.
- The process survives backgrounding and trim without losing user-visible state.

### 2. Measured baseline + regression gate — floats only deliberately.

A block that worsens one of these requires a **recorded decision** (ADR line), not a silent regression.

| Metric | Baseline | How measured |
|---|---|---|
| Cold start, launcher visible | **766 ms** (SM-A325F, final release, 2026-07-04) | `am start -W`, drop-first protocol |
| Warm start | ~102 ms (same device/build) | `am start -W` |
| Heap, steady-state Home | **55 MB PSS** (SM-A325F, Android 13, release, 2026-08-19) — Native Heap 33 MB + Dalvik Heap 5 MB + Code/other 18 MB; Heap Alloc (Native+Dalvik malloc) ≈ 25 MB of that | `dumpsys meminfo`, 4 readings 5s apart at steady-state Home, first dropped |

`< 400 ms` cold start is retained as an **aspiration, not a ship gate** (already downgraded in
`CLAUDE.md`). Optional hardening: `MacrobenchmarkRule` + `StartupTimingMetric` / `MemoryUsageMetric` in
the existing `baselineprofile/` module, which today contains only `BaselineProfileGenerator.kt`.

### 3. Per device profile — genuinely floating. Mechanism kept unchanged.

Any feature that cannot meet its cost on a given profile **must degrade or be disabled on that profile**
(`DeviceProfile` `LOW_END` / `MID_RANGE` / `HIGH_END`). Remaining per-profile targets:

- App grid visible and interactive from cold start: `< 600ms`
- Cloud AI first streaming token on good network: `< 2000ms`
- ~~ONNX inference on `MID_RANGE`: `< 150ms`~~ — void, the ONNX tier is closed (ADR 2/4).
- ~~Heap ceilings 80 / 150 / 250 MB~~ — superseded by tier 2 above, whose 55 MB measured baseline
  (Этап 0.6) sits under all three anyway; the ceilings were never a gate, just unverified numbers.
  These numbers also do **not** settle local inference: a 1B model at int4 is 700 MB–1 GB resident (a
  different order entirely), while a small function-calling model on NPU is ~200–500 MB and may be
  memory-mapped — see ADR 2/4.

## Module layout

```text
app/                          Android launcher app, single NavHost, composition root, DI graph
core/                         Cross-cutting utilities and platform abstractions (kept thin)
core/ui/                      Design system, Compose components, theme
core/common/                  Presentation/state contracts: UiState, dispatchers, logging contracts,
                              navigation contracts (Routes, NavigationEvent)
core/android/                 Android helpers, DeviceProfile detection, PackageManager access,
                              SpeechInputSource Android implementation
core/testing/                 Shared fakes and test fixtures (built; bootstrapped Block B)
domain/                       Pure Kotlin: models, repository interfaces, use cases, OperationResult,
                              IntentMatcher / GenerativeAiEngine ports, DeviceCapability + routing policy
data/                         Repository implementations and data sources
data/repository/              Launcher repositories (InstalledApps, preferences, history), rule-based
                              matcher, Android ActionExecutor, Room (Block F) + DataStore (Block E)
data/ai-cloud/                Ktor cloud AI client, streaming adapter, the bridge's transport
                              (OpenAiCompatibleBridgeTransport)
data/prayer/                  Offline prayer-time calculation (adhan2), bundled city index, schedule cache
data/hidden-screen/           The hidden screen: pairing with the phone's own `adb` (Kadb), the helper process with its rights
feature/launcher/             Home screen, app grid, command input, interpretation / agent session cards,
                              learned-commands screen
feature/assistant/            Text/voice AI command UI and SpeechInputSource abstraction
feature/suggestions/          Stateless context-aware suggestions row (UI only; host VM owns state)
feature/settings/             Settings UI (built), incl. memory screens (aliases, learned choices)
feature/permission_education/ Permission education UI (built, Block G — real destination + request flow)
feature/prayer/               Prayer detail and prayer settings screens
consumer/jvm/                 Second consumer of the portable core (A0.5): headless JVM harness, depends on
                              :domain only, sandboxed file tools, same bridge
baselineprofile/              Baseline profile generator
build-logic/                  Gradle convention plugins (planned)
```

Exact module names may be adjusted during setup, but dependencies must preserve Clean Architecture boundaries.

**Target-structure decisions (resolved):**

- `OperationResult` / `OperationError` are **domain** contracts (not `core/common`). The domain layer must not depend on `core/*`.
- `core/data` is dropped. Persistence (Room, DataStore, encrypted storage) lives in the `data/` layer, not in `core`, to keep `core` thin and avoid a god-storage module.
- `data/repository` is the single host for launcher repositories, the rule-based `IntentMatcher` implementation, and the Android `ActionExecutor`.
- Route contracts (`Routes`, `NavigationEvent`) stay in `core/common` for now. Extract a dedicated `core/navigation` module when destinations grow beyond the current set, when a non-`feature`/non-`app` module needs them, or when build profiling shows `core/common` as a recompilation hotspot.
- `core/testing` (shared fakes/fixtures) is **built** (bootstrapped Block B); `build-logic` (Gradle convention plugins) remains a planned addition, created on first need.
- `feature/permission_education` is **built** (Block G) — `AppNavHost` routes its real destination, not a placeholder. `feature/settings` is **built** and routed by `AppNavHost` (see the Block G/H ADRs for the permission-education entry point).
- **Room** (Block F) uses **KSP** for its processor while Hilt stays on kapt (Fork 8 hybrid); schema is exported and versioned (`schemas/`, Fork 2), migration runway wired (`MigrationTestHelper`). **DataStore Preferences** (Block E) holds non-secret preferences/flags/profile-cache/last-known-suggestions only.

`SpeechInputSource` is a **domain** interface that abstracts Android `SpeechRecognizer`; its Android implementation lives in `core/android`. It must have a no-op or fake implementation (in `core/testing`) for tests and devices without available speech services.

`core/android` owns device capability detection:

```kotlin
enum class DeviceProfile {
    LOW_END,
    MID_RANGE,
    HIGH_END
}
```

`DeviceProfile` is decided from available RAM, CPU cores, NNAPI availability, GPU capability, thermal state, battery state, and connectivity. `LOW_END` devices should prefer rule matching and cloud routing when connected. `MID_RANGE` devices may use a local inference tier (LiteRT / LiteRT-LM, ADR 2/4) once one is built. `HIGH_END` devices may enable more local AI features, still gated by model availability, thermals, and battery state.

## Dependency direction

```text
app        -> feature/*, data/*, core/*
feature/*  -> domain, core/ui, core/common
data/*     -> domain, core/common, core/android
consumer/jvm -> domain only (nothing depends on it)
core/android -> core/common
core/ui      -> core/common
domain     -> Kotlin stdlib / coroutines only
```

The domain layer must not depend on Android, Compose, Ktor, Hilt, Room, DataStore, WorkManager, ONNX, **or on `core/*`**. `OperationResult` / `OperationError` are domain contracts and live in `domain`.

> Resolved (Block A, Phase 3): `OperationResult` / `OperationError` now live in `domain`
> (`com.sidr.launcher.domain.result`); the former `domain -> core/common` edge is gone and
> `domain`'s compile classpath is stdlib + coroutines only (guard-verified each block).

Feature modules expose route constants and composable destinations, but must not directly depend on other feature modules.

## Navigation

Navigation uses Navigation Compose with a single `NavHost` in the `app` module.

Navigation events flow in one direction:

```text
ViewModel -> NavigationEvent -> NavHost in app
```

Deep link support must cover:

- Launcher shortcut intents routing to the correct destination.
- Assistant entry from notifications.
- Safe fallback to launcher home when a destination is unavailable.

## AI execution pipeline

> **Target shape, decided 2026-08-19** (ADRs 1/4 and 4/4 of the agentic restart). The axis is
> **understanding vs. execution**, not "matching vs. generation":
>
> ```
> input ─▶ FastPath (deterministic, localized)  ──hit──▶ execute
>            │ miss                                        ▲
>            ▼                                             │
>          learned-plan cache  ──hit──▶ deterministic replay┤
>            │ miss                                        │
>            ▼                                             │
>          Planner (model)  ──▶ plan of 0..N steps ──▶ deterministic gates:
>                                 ToolRegistry → arg validation → preconditions →
>                                 risk gate / consent → loop bounds → egress allow-list → trace
> ```
>
> A **0-step plan is a spoken reply** (rendered by the Assistant screen); an N-step plan is a task
> (rendered by Tasks/Agents) — one `AgentSession` contract underneath, two surfaces above (ADR 4/4).
> A FastPath miss is **not** an "Unknown command". The sections below describe what is **built today**.

**As built today (2026-11-20):** one command route, `RouteCommandUseCase` (`domain/ai/router`), plus the
Assistant screen's generative pipeline (below), which is a different port and shares no code with it.

### Command route — as built today

An ordered chain of early returns (the KDoc of `RouteCommandUseCase` is the authoritative text):

1. **FastPath** — `RuleBasedIntentMatcher` via `HandleUserCommandUseCase`, offline, `en`/`ru`/`tr`
   vocabulary (`FastPathLocaleGuardTest`); trigger matching is locale-blind. Run exactly once.
2. **Decided but not achieved ⇒ the agent** — FastPath's «no such app» starts an `AgentSession`
   (`TemplatePlanner`: launch → offer the store).
   - **2b.** An undecided command is offered to the deterministic tool vocabulary (`ToolMatchPlanner`,
     `ToolSelector`); a plan starts a session, an unresolved target is answered on the device.
   - **2c.** A command the user taught (confirmed three times) is replayed from the **learned-plan cache**
     (`LearnedPlans`, Room table `learned_plans`) through the same validator and binder as step 7, with no
     model; the engine's consent card still applies.
3. **`localOnlyMode` on** ⇒ FastPath parity, the model is not consulted and nothing leaves the device
   (`DOC-ADL-3`). Steps 5/6: **no provider** / **offline** ⇒ an honest message naming which.
4. **Step 7 — the bridge, the one model path** (A4′ phase 3a): `ModelPlanner` (BYOK, OpenAI-compatible,
   `OpenAiCompatibleBridgeTransport`) receives the command and the authored tool descriptions; the answer is
   validated (`BridgeValidator`), bound on the device (`MentionBinder`) and shown as an **interpretation
   card**. Nothing runs before «Выполнить», and then only through the engine.

Every acting path ends in the engine: `AgentExecutor` → `ToolExecutor` (the only path to the world, one
call site below the consent checkpoint) over `ToolFederation`'s registry.

### Generative AI (assistant screen, Phase 5)

The assistant screen drives the generative pipeline via `GenerateReplyUseCase`:

1. User asks in a chat on the `AssistantScreen`; the question is kept in `ChatStore` first. Once it has its reply,
   `LearnFromChatUseCase` (in `@ApplicationScope`) asks the same provider what in it is worth remembering — the question, the
   reply before it and the saved facts go — and writes the proposed facts to `ChatMemoryStore` itself; the memory off, nothing is asked.
2. `GenerateReplyUseCase.generate(chatId)` reads **that chat's** turns and builds the `AiRequest` via
   `PromptContextBuilder` (positive allow-list: those turns, from the end within a ceiling, + a static system
   prompt with the user's instructions and, while the memory is on, their facts; no other chat, calendar / location / device context — fail-closed privacy guard).
3. `DefaultGenerativeRouter` asks the engine or says why it cannot:
   - **Local-generation slot** (empty; a future local runtime is LiteRT / LiteRT-LM per ADR 2/4)
   - **Cloud** (`OpenAiCompatibleGenerativeAiEngine`) — if online + provider config present + non-blank
     key in Keystore. Sends `POST {baseUrl}/chat/completions` (configurable base URL, free-text model,
     `Authorization: Bearer <key>`, `stream: true`). Parses SSE `choices[].delta.content` deltas. The
     connection is TLS 1.3 with X25519MLKEM768 or none (`PostQuantumTls`), for the bridge too.
   - Otherwise `Failed(reason)`: offline, or no provider / key. Never a canned reply.
4. `Flow<AiChunk>` is collected in `AssistantViewModel` (inside `viewModelScope` — survives rotation,
   cut on screen-leave); what arrived is kept as the reply, marked if it was cut.
5. `AssistantScreen` renders the reply as Markdown (`Markdown.kt`, commonmark-java) from `StateFlow<AssistantUiState>`: nothing
   in it loads by itself, and only a tap opens a link (`http` / `https` only).
6. Editing a sent question replaces it and everything after it (`ChatStore.reask`). Voice (`SpeechInputSource`) fills the
   composer and never sends.

Terminal events are **values, not exceptions**: `Completed(stopReason)` or `Failed(AiError)`;
`REFUSAL` is a success terminal (the model declined), not an error. All `AiError` subtypes are
mapped to `UiError` in the feature layer — the domain type never reaches the UI directly.

**Provider config** (base URL + free-text model string) is persisted in DataStore via
`AiProviderConfigRepository`. The **API key** is persisted in Keystore via `SecureSecretStore`
(BYOK, per-provider slot keyed by the host component of the base URL). The inline provider-settings
form on the assistant screen is the Phase 5 key-entry surface; it relocates to `:feature:settings`
in a later phase.

When the primary path fails, fallback order is:

```text
rule matcher (offline, always)
  -> local-generation slot (empty; LiteRT per ADR 2/4)
  -> cloud AI (if online + config + key present)
  -> the reason, said honestly
```

Each step must fail gracefully without crashing or blocking launcher functionality.

## State management

Each feature `ViewModel` exposes a single sealed `UiState` through `StateFlow`.

```kotlin
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data object Empty : UiState<Nothing>
    // retryable (Block H, H2): whether re-running the failed op could plausibly succeed. It is a
    // property of the state in context (the ViewModel decides it), not of UiError. The retry action
    // is NOT carried here (no lambda in a data class) — the UI calls a ViewModel method.
    data class Error(val error: UiError, val retryable: Boolean = false) : UiState<Nothing>
}
```

Rules:

- Single source of truth per concern (see the `LauncherViewModel` note below).
- Use `StateFlow<UiState>`, not `LiveData`.
- Streaming AI responses use a separate `Flow<AiChunk>` collected in the UI layer.
- UI never holds business logic.
- Error states must be recoverable without app restart — `OperationError → UiError →
  UiState.Error(retryable)` + a `retry()` ViewModel method (Block H, H2).

`LauncherViewModel` state shape — the launcher exposes **three independent `StateFlow`s**
(single-source-per-concern, not one source holding several states):

```kotlin
val uiState: StateFlow<UiState<LauncherUiState>>   // LauncherUiState(apps, suggestions); Loading/Empty/Error/Success
val commandInput: StateFlow<String>                // backed by SavedStateHandle (H3 process-death restore)
val commandFeedback: StateFlow<CommandFeedback>    // transient last-command result (ephemeral, not restored)
// + navigationEvents: Flow<NavigationEvent> via a Channel

data class LauncherUiState(
    val apps: List<InstalledApp>,
    val suggestions: List<Suggestion>,
)
```

Generative AI (Ph5) is **built and lives on the assistant screen**, NOT folded into `LauncherUiState`
(`aiState` was never added): `AssistantViewModel` holds its own `StateFlow<AssistantUiState>` with
`reply`, `status` (`Idle`/`Streaming`/`Error`), the open chat's `turns`, the list of `chats`, and `form` (provider config); `LauncherViewModel`
is not touched by the generative pipeline. `suggestions` is now built and stays single-owner on the
host `LauncherViewModel`: first paint comes from `SuggestionsCacheRepository` (display cache), then a
fresh `SuggestionEngine` result supersedes the cached repaint — never merged.

## Launcher responsibilities

- Provide a compliant Android launcher activity.
- Show installed apps and common actions reliably.
- Surface AI command entry and contextual suggestions.
- Degrade gracefully when AI, network, microphone, or accessibility permissions are unavailable.

## Permissions strategy

Required permission:

- `QUERY_ALL_PACKAGES`: launcher core app discovery.

Optional permissions:

- `SET_WALLPAPER`: launcher wallpaper features.
- `RECORD_AUDIO`: voice input.
- `READ_CALENDAR`: contextual suggestions.
- `ACCESS_COARSE_LOCATION`: contextual suggestions.
- `BIND_ACCESSIBILITY_SERVICE`: advanced automation.
- `RECEIVE_BOOT_COMPLETED`: suggestion warmup.

Rules:

- Never request optional permissions at startup.
- Request permissions only when the user triggers the related feature.
- Each denied permission disables exactly that feature.
- Never block launcher core on optional permissions.
- Never request `BIND_ACCESSIBILITY_SERVICE` without an explicit user-initiated consent flow.

Implemented in **Block G** (Fork 5 — "education ≠ request"): `:feature:permission_education` shows
rationale with **no** system dialog; the dialog is launched only on a feature trigger via
`ActivityResultContracts`. Status is checked through a `PermissionChecker` domain port
(`AndroidPermissionChecker` impl in `core/android`, over `checkSelfPermission`). The "dismissed /
don't ask again" flag is **per-feature** via `PermissionPrefsRepository` over DataStore (key
`perm_dismissed_<feature>`) — not a single global flag, so a denial disables exactly one feature.
Phase 4 wired the live `SET_WALLPAPER` trigger; Phase 7 then activated the dangerous-permission request
flows for `RECORD_AUDIO`, `READ_CALENDAR`, and `ACCESS_COARSE_LOCATION` through the same education surface.
`RECEIVE_BOOT_COMPLETED` is a normal best-effort warmup permission (no dialog). `BIND_ACCESSIBILITY_SERVICE`
is **neither requested nor educated** (deferred to Phase 8). Note: `PERMANENTLY_DENIED` is derivable only
from the request callback (`shouldShowRequestPermissionRationale`), not from `checkSelfPermission`; the
Phase-7 `refreshStatus()` work discharged the original dangerous-permission debt for these live flows.

## Data boundaries

- App inventory, usage context, and user preferences stay behind repository interfaces.
- Sensitive user context must not be sent to cloud AI unless explicitly required and allowed.
- Cloud requests should use minimal context and avoid secrets.
- API keys and sensitive credentials must not be logged, serialized into crash reports, or stored in plain preferences.

## Data persistence

`DataStore` Preferences stores:

- User preferences.
- Feature flags.
- Device profile cache.
- Last known suggestions.

`Room` stores (`SidrDatabase`, schema 6):

- App usage history (`app_usage`).
- Suggestion ranking history (`suggestion_ranking`).
- Intent match history for learning (`intent_match`).
- Learned resolutions (`resolution_preferences`, S2-1) and user aliases (`aliases`, S2-2).
- The one in-flight agent session (`agent_session`, `agent_plan_step`, `agent_trace_event`, A0) — empty at
  rest: every terminal state deletes it by cascade.
- The learned-plan cache (`learned_plans`, A4′ phase 4).
- The assistant's chats (`chat`, `chat_turn`, task 11): conversation text, kept until the user deletes the chat.

Every database and DataStore file is **left out of Auto Backup and device transfer**
(`android:fullBackupContent` / `android:dataExtractionRules` in the manifest, held by `BackupRulesGuardTest`,
`DOC-AML-4`) — memory and settings stay on the device and start from defaults on a new phone.

No persistence:

- Location history.
- Raw voice input.

Rules:

- All persistence must be behind repository interfaces (domain interface ↔ `:data:repository` impl +
  mapping; Room/DataStore types never cross into `domain` — Fork 4).
- Feature modules must not access storage directly (no `feature → data` edge; repositories injected from `:app`).
- Sensitive data is **excluded from persistence entirely** in Phase 4. Secret storage is deferred to
  Phase 5 (Fork 1) — `EncryptedSharedPreferences` is deprecated and not used. Intent-match history
  redacts arbitrary-content match types (SEARCH/UNKNOWN store a placeholder, never the query — Block F).
- Retention is enforced in the repository on write (row-count caps; the user's chats have none) and complemented by periodic
  WorkManager cleanup for stale usage-history rows.

## Background processing

`WorkManager` is used for:

- Daily suggestion pre-computation when battery conditions allow it.
- Usage data cleanup.

Rules:

- No background suggestion pre-compute on `LOW_END` by default.
- Suggestion pre-compute is gated by `aiSuggestionsEnabled`, scheduled as unique periodic work, and
  cancelled fail-closed when the gate is shut.
- Workers must respect battery saver mode.
- Workers must be idempotent and cancellable.
- Foreground services are not used unless strictly required.

## Error handling

Repository and use case operations return `OperationResult<T>` (owned by `domain`) and must not throw exceptions to UI.

Error categories (and their Block H, H2 retryability — a recoverable error becomes
`UiState.Error(retryable)` + a `retry()` ViewModel method, no process restart):

- `NetworkError`: show offline state, **retryable**.
- `AiUnavailable`: fall back to rule matcher (not button-retryable).
- `PermissionDenied`: show permission education UI (not retryable — granting is the fix).
- `DeviceNotCapable`: disable feature silently (not retryable).
- `UnknownError`: log non-sensitive context, show generic recovery UI, **retryable**.

`retry()` cancels any in-flight load (latest-wins) so a double-tap runs a single reload (Block H, H2).

Rules:

- Errors must never crash the launcher.
- Critical errors in AI paths must fall back gracefully.
- Crash reporting must exclude user content and keys.
- Logs must contain only non-sensitive diagnostic context.

## Testing strategy

- Domain use cases are covered by unit tests without Android dependencies.
- Intent matcher tests are table-driven and include confidence thresholds.
- Core screens have Compose preview tests.
- Data layer repositories have fake implementations for tests.
- Permission-denied, offline, and device-not-capable paths must be tested.

## Security model

API keys:

- Never stored in source code or version control.
- Never stored in plain `SharedPreferences`.
- `SecureSecretStore` is **built** (Phase 5, Block J). Impl: AES-256-GCM in the Android Keystore
  (`AndroidKeyStore` provider, `sidr_secret_aead_v1` alias, StrongBox-with-fallback), ciphertext
  persisted in a dedicated `sidr_secrets` DataStore. BYOK model — no developer key in the APK;
  backend-proxy impl swaps in later behind the same port. `EncryptedSharedPreferences` is deprecated
  and is **not** used.
- Never logged or included in crash reports.

User data:

- App inventory stays local.
- Usage history stays local.
- Calendar and location data are never sent to cloud AI.
- Cloud AI receives only the minimum required context.

Build security:

- R8 is enabled in release builds.
- Release artifacts, including R8 mapping files, must not contain API keys.
- Network security config enforces HTTPS only.

## Build expectation

The first implementation milestone is a compile-ready skeleton with stubs and interfaces, not complete business logic.

Release readiness requires validation on Android 9, 11, 13, and 14, plus memory profiling on the `LOW_END` device profile.

## Shipped surface — detail

> Moved out of `CLAUDE.md` verbatim on 2026-11-29 (its heading there was «Shipped surface (2026-11-21)»); `CLAUDE.md`
> only points here. Statuses: `CODE-GREEN` / `DEVICE-ACCEPTED` / `CLOSED` (defined at the top of `ai-context/current-status.md`).


Everything below is on `launcher--7` and `CODE-GREEN`; most of it `DEVICE-ACCEPTED` on the SM-A325F
(Android 13, the owner's own run; A4′ on 2026-11-21) **except** DS-5, I18N-1 and FastPath's `tr` forms
(the A4′ tail with its fix round: accepted 2026-12-27) — `CODE-GREEN` only, see `ai-context/known-debt.md`. Status vocabulary (Этап 0.5): `CODE-GREEN` (gate green,
no device claim) / `DEVICE-ACCEPTED` (owner ran on-device verification and signed off — an agent-driven
`adb`/`uiautomator` pass does not count) / `CLOSED` (both, plus any residual limitation named, not implied
absent).

- **Launcher core** — home, drawer, settings, launch; fully offline. **FastPath** —
  `RuleBasedIntentMatcher`, `en`/`ru`/`tr` vocabulary (`FastPathLocaleGuardTest`); trigger matching is
  **locale-blind**, only rendered strings need a locale switch.
- **BYOK cloud AI** — Assistant (SSE, OpenAI-compatible, chats kept in Room, key in Keystore; TLS 1.3 with X25519MLKEM768 or no connection) + **the bridge**, the one model
  path: a FastPath miss past the local-only / provider / connectivity gates (each blocked state says which) —
  and, online, FastPath's own confident search or missing app (tail batch 1) unless a whitespace word of it is an
  address `UrlDetector` only searches (an address glued to a word, a homograph in the TLD and undecided text still
  reach the model; no host check — owner 2026-11-27) —
  sends the command and our tool descriptions; an interpretation card comes back; nothing runs before
  «Выполнить» (but a learned command and, since 2026-11-22, a reading with no pick and no model text going out —
  D3 amended three times; a device-read duration/time is not model text), then only through the engine. A
  model-written app name binds on the device, after the answer, by exact label, alias or package tail.
- **Memory** (learned resolutions at streak ≥ 3, aliases; on-device, correctable) · **Suggestions**
  (time/usage offline, calendar/location permission-gated, WorkManager) · **Prayer** (offline `adhan2`,
  bundled city index, location rounded to 2dp before the port, never persisted) · **Design system v1.1**
  (`core/ui`, Roborazzi) · **i18n** (`en`/`ru`/`tr` via `sidrString`, four guard tests, owner-sign-off
  release gate).
- **Agent engine (A0)** — `domain/tool` + `domain/agent` + `domain/trace`; `ToolExecutor` the only path to
  the world (**one** call site below the consent checkpoint, `ToolExecutorCallSiteGuardTest` +
  `AgentExecutorTest`); deterministic `TemplatePlanner` over `GoalShape`, runs in every network state (a
  FastPath «no such app» → launch → offer the store); session in Room (schema 6), cascade-deleted on any
  terminal state (`AgentAtRestGuardTest`).
- **Second consumer (A0.5)** — `:consumer:jvm`, zero Android artifacts, same engine contracts, sandboxed
  file tools, `FilePlanner`, JSON session store, console harness walking both process-death shapes;
  `commonMain` footprint `GoalShape.Free` + its `NoPlan` arm.
- **Federated registry (A1′)** — `ToolFederation`'s `registry` and `executor` read one adapter list by
  construction; every tool declares `level`/`effect`, `EXTERNAL` provenance reaches the user
  (`DOC-ILM-2`); `requiresConsent(risk)` the one gate predicate (`DOC-ADL-1`); routing step **2b** tries a
  miss against the tool vocabulary in every local state; `ToolWorkerCallSiteGuardTest` holds the second hop.
- **Tool mass + selection (A1″)** — five acting tools (`set_alarm`; **`uninstall_app`**, first
  `CONFIRM`/`DURABLE`; three `launcher_memory` tools), eleven navigating screens (each `Intent` inline in
  its own `when` arm; `SAFE` because they perform no act); `ShortcutToolSource` (every app shortcut a tool
  whose name is data; gated by the `HOME` **role**); `ToolSelector` (authored beats dynamic, equal
  candidates **decline**, every token accounted for); `AppTargetResolver` resolves **above** the consent
  gate (fork F5) so the `CONFIRM` card names the package; permissions keyed on the registry; worker throws
  contained at the single call site; two-slot form `<A> <infix> <B> <suffix>`.
- **Learned-plan cache (A4′ phase 4)** — a model reading confirmed three times (one form + template) is kept as
  a form with slots (the user's words, word forms too since batch 3, except `web_search`/`open_url`) + the validated answer (`learned_plans`, schema 5); step **2c** replays it on the device
  through the same validator, binder and engine, in every network state; a card only for an owed pick (D3, third
  amendment); the session card says «Выученная команда» + «Забыть» (not a simple one: it closes itself,
  I12 — only Settings remains); Settings → «Выученные команды»; databases
  and DataStore out of Auto Backup / transfer (`BackupRulesGuardTest`); `:consumer:jvm` replays from a JSON file,
  but since tail batch 1 its `ask` never needs a card there and so never teaches (K12 + I5).
- **A4′** — see the stage table in `ai-context/current-status.md` and its block ADR. **PREVIEW surfaces** (Tasks / Agents / Activity / Terminal) —
  non-functional badged mock-ups, zero fabricated data (owner decision 2026-08-18: they stay).


## Contract → Owner module

> Which module owns which contract — **open before adding a class, a port or a file**. Moved out of `CLAUDE.md`
> verbatim on 2026-11-29.

| Contract / artifact | Owner module |
|---|---|
| Domain models (`InstalledApp`, `LauncherIntent`, `ExecutableAction`, `IntentMatchResult`, `AiChunk`) | `domain` |
| Repository & use-case interfaces (`InstalledAppsRepository`, `HandleUserCommandUseCase`) | `domain` |
| `OperationResult` / `OperationError` | `domain` |
| Ports: `IntentMatcher`, `IntentConfidencePolicy`, `GenerativeAiEngine` | `domain` |
| `ActionExecutor` contract + `ActionExecutionResult` | `domain` |
| `ActionId`/`ActionIds` (**frozen**), `LauncherAction`, `ActionDescriptor`, `ActionCatalog`, `ActionRiskLevel`, `requiresConsent(risk)` (the one risk → gate predicate, `DOC-ADL-1`) | `domain` |
| The bridge (A4′ phase 3a, the one model path): `ModelPlanner` + `ModelPlanning` / `BridgeModelPlanner` / `BridgeValidator` / `BridgeRendering` / `BridgeFilter` / `BridgeBudget` / `BridgeTransport` / `ToolDescriptions` / `MentionBinder` / `Interpretation` | `domain/ai/bridge` |
| `RouteCommandUseCase` (incl. step 2b — a FastPath miss tried against the tool vocabulary — step 2c, a learned command, and step 7, the bridge) | `domain/ai/router` |
| `ExecuteActionUseCase` (`LauncherAction` → resolve → execute → `CommandOutcome`; callers: the `in_app` tool worker and the web chip) | `domain` |
| Tool vocabulary — `ToolId`/`ToolIds`, `ToolDescriptor`/`ToolDurability`/`ToolLevel`/`ToolLevels`/`ToolEffect` (provenance, `DOC-ILM-2`), `ToolInvocation`/`ResolvedInvocation`, `ToolOutput`, `ArgSource`, `ToolResult`/`ObservedFact`, `InvocationValidator` | `domain/tool` |
| Argument sorts (A4′ phase 3b): `ArgSort`/`ArgSorts`, `SortResolver`/`SortResolution`, `ArgumentSorts` port (`CatalogArgumentSorts` in `:data:repository` since Task 3; was `ToolArgumentSorts`), the pure value sorts (`DurationSort`, `ClockTimeSort`, `UrlSort`), `TextFolding` port (`IcuTextFolding` on Android, JDK on JVM) + `AppNameMatcher` (word-form rule B-2), `LearnedChoiceKeys` | `domain/sort`, `domain/text`, `domain/memory/resolution` |
| Learned-plan cache (A4′ phase 4): `CommandForm`/`FormPart`, `PlanTemplate`/`TemplateStep`/`TemplateArg`, `LearnedPlan`, `LearnedForms` (learn/match/fill), `LearnedPlanStore` port + `Record`/`Forget`/`ObserveLearnedPlansUseCase`, `LearnedPlans`/`DefaultLearnedPlans`/`Replay` (replay through the bridge's validator and binder) | `domain/memory/plan` |
| The assistant's memory, sent with every chat question: `ChatMemory`/`Fact`, `ChatMemoryStore` port, `LearnFromChatUseCase`/`Learned` (fills it from the chats) | `domain/memory/chat` |
| Ports: `ToolRegistry`, `ToolExecutor` (**the only path to the world**; one call site, below the consent checkpoint), `ToolWorker` (per-adapter port, one hop below `ToolExecutor`, its own call-site guard) | `domain/tool` |
| `ToolAdapter` + `ToolFederation` (one object; `registry`/`all()`/`find()` and the sole `ToolExecutor` implementation read the same adapter list by construction; first-adapter-wins collision; **both faces derived per call since A1″**) | `domain/tool` |
| Agent engine — `AgentGoal`/`GoalShape`, `ExecutionPlan`/`PlanStep`, `AgentSession`/`ExecutionState`/`ConsentCheckpoint`/`RuntimeBudget`, `AgentExecutor`, `Planner`/`TemplatePlanner`/`CompositePlanner`, `PlanningResult`, the use cases (`Start`/`Run`/`ResolveConsent`/`Cancel`/`Resume`) | `domain/agent` |
| Ports: `AgentSessionStore`, `AgentSessionIdFactory` | `domain/agent` |
| `TraceEvent` / `ExecutionTrace` (no timestamps — the data layer stamps rows) | `domain/trace` |
| `PromptContextBuilder` + `OutboundContextPolicy` (outbound allow-list/guards) | `domain` |
| Pref models (`UserPreferences`, `FeatureFlags`, `CachedSuggestion`) + history models + their repos | `domain` |
| Permission contracts (`PermissionFeature`, `PermissionStatus`, `PermissionChecker`, `PermissionPrefsRepository`) | `domain` |
| `DeviceProfile`/`DeviceCapability` + `DeviceProfileProvider` port | `domain` |
| Suggestion + voice contracts; prayer domain (`PrayerContext`, `GetPrayerContextUseCase`) | `domain` |
| `RuleBasedIntentMatcher`, `InstalledAppsRepository` impl, `AndroidActionExecutor` | `data/repository` |
| `SystemIntentToolSource` (projects `ActionCatalog` → four `ToolDescriptor`s, level `in_app`: A0's two + `web_search`/`open_url` since A4′ phase 3a) + `SystemIntentToolWorker` (over the unchanged `ExecuteActionUseCase → IntentActionResolver → ActionExecutor` chain) + `RoomAgentSessionStore` | `data/repository` |
| `Tier0IntentToolSource`/`Tier0IntentToolWorker` (level `system_intent`, **fifteen tools in four families**: `set_timer`/`set_alarm` (both need `com.android.alarm.permission.SET_ALARM`); **`uninstall_app`** (the track's first `CONFIRM`/`DURABLE` tool, needs `android.permission.REQUEST_DELETE_PACKAGES`, refuses our own package); `show_alarms` + `open_camera`; and the settings-screen family `open_system_settings` / `open_wifi_settings` / `open_bluetooth_settings` / `open_battery_settings` / `open_data_usage_settings` / `open_display_settings` / `open_sound_settings` / `open_location_settings` / `open_notification_settings` / `open_app_info` — all `SAFE`, none needing a declared permission, `open_app_info` the only argument-carrying one. Every `Intent` is built **inline in its own `when` arm**: a shared helper would take the whole worker out from under `ToolPermissionManifestGuardTest`) + `ToolMatchPlanner`/`ToolVocabulary` (localized `en`/`ru`/`tr` reachability feeding `RouteCommandUseCase` step 2b; **bounded two-slot form** `<A> <infix> <B> <suffix>`) | `data/repository` |
| `AuthoredToolDescriptions` (the bridge's `ToolDescriptions`) + `DeviceMentionBinder` (the bridge's `MentionBinder`: binds the model's app mention on the device, after the answer) + `AppSortResolver` + `SortProvidesModule`'s registry (`SortRegistryGuardTest`, `:app`) | `data/repository` |
| `MemoryToolSource`/`MemoryToolWorker`/`MemoryToolIds` (level `launcher_memory`, all `SAFE`+`LOCAL`+`TRANSIENT`: `set_app_alias`, `forget_app_alias`, `forget_learned_choice` — thin adapters over `SaveAliasUseCase`/`DeleteAliasUseCase`/`DeleteLearnedChoiceUseCase`) | `data/repository` |
| `ShortcutToolSource`/`ShortcutToolWorker`/`ShortcutToolIds`/`ShortcutCatalog` (level `app_shortcut`; one tool per Android app shortcut, **name is data not a literal**; availability is the `android.app.role.HOME` **role** — without it the catalog is empty and the source advertises nothing) + `DynamicToolNames`/`DynamicToolName` | `data/repository` |
| `ToolSelector` (one command → at most one tool over a partly third-party registry: authored beats dynamic, a dynamic candidate must name its app, equal candidates **decline**, every command token must be accounted for) + `AppTargetResolver` (a name → one package or nothing, never a guess; consulted by the planner **above** the consent gate; windows + word forms since 3b) + `ToolPermissionCatalog` (production `ToolId` → manifest permissions; a missing row is **not** consent) | `data/repository` |
| DataStore impls + `PreferencesMapper`/`PreferencesKeys`; Room entities/DAOs/`SidrDatabase`/migrations/mappers; `LearnedPlanStoreImpl` (`learned_plans`, schema 5); `ChatStoreImpl` (`chat`, `chat_turn`, schema 6); `ChatMemoryStoreImpl` (`chat_fact`, `chat_setup`, schema 7) | `data/repository` |
| Suggestion providers + `SuggestionEngineImpl`; `SecureSecretStore` impl + `KeystoreSecretCipher` | `data/repository` |
| Cloud AI client (Ktor SSE engine, `OpenAiCompatibleBridgeTransport`) | `data/ai-cloud` |
| Offline prayer calculation (`AdhanPrayerCalculator`), city index, schedule cache DTOs | `data/prayer` |
| `HiddenScreen` port, its state and outcomes | `domain` |
| `AdbHiddenScreen` (the order of steps and every refusal), `PhoneDoor` (Kadb, settings, discovery), `HelperLinkProvider`; the helper process: `HiddenScreenHelper`, `HelperGate`, `ShellScreen` | `data/hidden-screen` |
| `HiddenScreenSettings` (rights given, tried, taken back), `HiddenScreenService` + `hiddenScreenNotice` (the work in sight, the code, «Show», «Stop») | `feature/settings` |
| `HiddenScreenRightsWorker` (the rights back after a restart) and the start of both in `SidrLauncherApp` | `app` |
| `AndroidPermissionChecker`, `AndroidDeviceProfiler` + `DeviceProfileClassifier`, `AndroidSpeechInputSource`, `PackageManager` access | `core/android` |
| `UiState`, dispatchers, logging contracts; `Routes`, `NavigationEvent` | `core/common` *(→ `core/navigation` on trigger)* |
| Design system, theme, primitives/controls, `sidrString`/`SidrStringOverlay`, Roborazzi goldens | `core/ui` |
| `SandboxToolIds`/`SandboxToolSource`/`SandboxToolWorker` (level `sandbox`, one adapter in the same `ToolFederation`) + `FilePlanner` + `JvmAgentSessionStore`/`JvmAgentSessionIdFactory` + `SessionDto`/`SessionMapper` + `ConsoleHarness`; since A4′ 3b the same bridge: `JdkBridgeTransport` (`PROMPT_ONLY`, https only) + `SandboxToolDescriptions` + `SandboxArgumentSorts`/`SandboxFileSort` + `SandboxMentionBinder` + `JdkTextFolding`; since A4′ phase 4 `JvmLearnedPlanStore` (learned commands in a JSON file) | `consumer/jvm` |
| Test fakes / fixtures | `core/testing` |
| Feature UI + ViewModels + feature-local presentation mappers | `feature/*` |
| Single `NavHost`, composition root, Hilt graph, DI modules, i18n guard tests, WorkManager wiring, doc guards (`DoctrineMatrixGuardTest`, `DeviceDatabaseReadGuardTest`, `ClaudeMdSizeGuardTest`, `DecisionsOrientationGuardTest`) | `app` |
| Gradle convention plugins | `build-logic` *(planned)* |
| Claude Code hooks: `tools/claude/guard-bash.sh` (PreToolUse), `tools/claude/codegraph-prompt-hook.sh` (UserPromptSubmit filter), each with a cases file and a test script | `tools/claude` |

