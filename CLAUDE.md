# CLAUDE.md — Sidr Launcher

> Read-first for every session: current state, rules, pointers; history lives in the ADR log. Ceiling 16 000 bytes
> (`ClaudeMdSizeGuardTest`): a red guard means «move text out», never «raise the ceiling». Text before the 2026-11-29
> cleanup: `a6f74be5:CLAUDE.md`.

## What this is

AI-first Android launcher (Android 9+ / API 28+). Text / voice / contextual commands.
Multi-module Kotlin + Jetpack Compose + Clean Architecture (MVVM, Hilt, Coroutines/Flow).
The offline launcher core (home, app grid, app launch) must work fully without AI.
Vision: **Stage 1 — AI Launcher** (closed) → **portable agent core**, two consumers, Android + PC (`:consumer:jvm`)
→ **Agentic OS** (consented automation + the AI shell).

## Current goal

- **Active track: agentic.** Plan [2026-08-18-agentic-track-restart.md](docs/superpowers/plans/2026-08-18-agentic-track-restart.md):
  §0 session protocol; `§HANDOFF` at its end is the live part only.
- **Now:** the A4′ acceptance tail ([plan](docs/superpowers/plans/2026-11-21-a4-acceptance-tail.md)) — batches 1–3, the
  fix round and three fixes, gate **2118**, `DEVICE-ACCEPTED` 2026-12-27. Task 12's first slice (the answer to the model's question)
  `DEVICE-ACCEPTED` 2026-12-27, gate **2125**. Next: the tail's formal close (`/sidr-close-block`,
  the owner runs it), then the A2/A3 spec (tasks 11–12).
- **Status page:** [ai-context/current-status.md](ai-context/current-status.md) — every stage, what is `CODE-GREEN` /
  `DEVICE-ACCEPTED`, what is next. **Open debt:** [ai-context/known-debt.md](ai-context/known-debt.md) — open it before
  planning a block, before calling a debt closed, at every close.
- **In force beside the plan:** two consumers from the start; two principles — the command set is unbounded and grows
  by registering sources, the gate set is finite and the same for every command; whatever can run on the device runs
  there, the cloud is an accelerator. The Master Plan governs how blocks run; the doctrine matrix holds 31 `DOC-*`
  rules — cite a rule by ID, never paraphrase.
- **Tool count is reported split, always:** 22 authored tools, 19 offered to the model (`launcher_memory`'s three are not).

| Stage | State · gate |
|---|---|
| 4.5 A0.5 second consumer | `CODE-GREEN` 2026-08-26; device acceptance not applicable |
| 5 A1′ federated `ToolRegistry` | `CLOSED` 2026-09-10 |
| 5.5 A1″ tool mass + selection | `CLOSED` 2026-09-20, gate 1439 |
| 6 A4′ runtime | `CLOSED` 2026-11-21, gate 1914 |
| 7 A4′ acceptance tail, then A2/A3/A5/A6 | tail `DEVICE-ACCEPTED` 2026-12-27, gate 2118; formal close pending |

## Shipped surface

Status vocabulary: `CODE-GREEN` (gate green, no device claim) / `DEVICE-ACCEPTED` (the owner ran on-device verification
and signed off — an agent-driven `adb`/`uiautomator` pass does not count) / `CLOSED` (both, plus every residual
limitation named, not implied absent). Most of the below is `DEVICE-ACCEPTED` on the SM-A325F; `CODE-GREEN` only:
DS-5, I18N-1, FastPath's `tr` forms. Detail: `docs/architecture.md` § «Shipped surface — detail».

- **Launcher core** — home, drawer, settings, launch; fully offline.
- **FastPath** — `RuleBasedIntentMatcher`, `en`/`ru`/`tr`; trigger matching is locale-blind.
- **BYOK cloud AI** — Assistant (SSE, chats kept in Room, key in Keystore; post-quantum TLS or no connection) + **the bridge**, the one model path: a command goes out with our
  tool descriptions, an interpretation card comes back; it runs only as the hard rules below allow.
- **Memory** (learned resolutions, aliases; on-device) · **Suggestions** · **Prayer** (offline `adhan2`).
- **Design system v1.1** (`core/ui`, Roborazzi) · **i18n** `en`/`ru`/`tr` via `sidrString`.
- **Agent engine (A0)** — `ToolExecutor` the only path to the world; `TemplatePlanner`; session in Room (schema 6).
- **Second consumer (A0.5)** — `:consumer:jvm`: zero Android artifacts, same engine contracts, sandboxed file tools.
- **Federated registry (A1′)** — `ToolFederation`; `requiresConsent(risk)` is the one gate predicate (`DOC-ADL-1`).
- **Tool mass + selection (A1″)** — acting tools, settings screens, app shortcuts as tools; `ToolSelector`;
  `AppTargetResolver` resolves above the consent gate.
- **Learned-plan cache (A4′)** — a reading confirmed three times replays on the device (step 2c), in every network state.
- **PREVIEW surfaces** (Tasks / Agents / Activity / Terminal) — badged mock-ups, zero fabricated data; they stay.

## Hard rules

- `domain` = pure Kotlin (stdlib + coroutines only). No Android, no `core/*`. It is `kotlin.multiplatform` (`android` +
  `jvm`): production code lives in `commonMain` — nothing JVM- or Android-specific there. Tests live in `jvmTest` (JUnit4 isn't `commonTest`-portable).
- **A closed sum in `commonMain` is not a one-file edit.** One `GoalShape` value cost four files in three modules: the
  exhaustive else-free `when`s live outside `:domain`, which `:domain:jvmTest` never compiles. Open value types over
  `String` (`ToolId`, `ActionId`) cost zero for the same addition.
- Interfaces in `domain`; implementations in `data/*`. UI holds no business logic. Which module owns which contract:
  `docs/architecture.md` § «Contract → Owner module» — open it before adding a class or a port.
- The agent's vocabulary is `ToolId`/`ToolDescriptor`; `ActionCatalog` is one adapter among N (fork F1).
- No `feature -> feature` deps. Single `NavHost` in `app`. ViewModels emit `NavigationEvent`; they never touch
  `NavHostController`.
- Repository/use-case ops return `OperationResult<T>`; never throw to UI.
- **Understanding belongs to the model. Execution belongs to the deterministic layer** (ADR 1/4).
  1. **FastPath** (deterministic, localized) answers frequent exact commands without a model. It is a **latency
     optimization, NOT a filter on understanding**.
  2. The **learned-plan cache** replays already-understood goal shapes deterministically and offline.
  3. Everything else goes to the **model planner**. A FastPath miss is **no longer** grounds to answer "Unknown command".
  4. Nothing the model proposes executes, gains rights, or leaves the device except through deterministic gates:
     `ToolRegistry` → argument validation → preconditions → risk gate / consent → loop bounds → egress allow-list → trace.
  5. `localOnlyMode` / no provider / offline ⇒ FastPath + plan cache + an honest statement of which of the three it is —
     never "Unknown command", which blames the command for the system's state. Parity means exactly two things: **the
     model planner is not consulted and nothing leaves the device.** Deterministic plan replay is part of the local path
     and **may** change an outcome FastPath decided (`DOC-ADL-3` — cite the ID, the text moves).
- **Understanding vs. execution, not matching vs. generation** (ADR 4/4). One contour may both speak and act (one
  `AgentSession`; a 0-step plan *is* a spoken reply); **proposing** and **executing** never merge. `GenerativeAiEngine`
  (→ `Flow<AiChunk>`), `IntentMatcher` (→ `IntentMatchResult`), the structured `Planner` and the bridge's `ModelPlanner`
  stay different ports.
- **Nothing the model proposes runs before the interpretation card's «Выполнить», and then only through the engine —
  except a learned command** (a form + template the user confirmed three times, step 2c) **and a fresh reading that owes
  no pick and sends no model-written text out** (`needsCard()` false, step 7; marked «Предложено моделью», teaches
  nothing). Each starts its session through the same engine with no gate skipped; a risky step's consent card is asked
  every time (D3 and its amendments — see the orientation file; `OneModelPathGuardTest`).
- **Boundaries are laid on the first slice, for two tools — not "when needed":** registry as the only path to the
  world, argument validation, consent gate, loop limits, trace, egress allow-list, rollback. Functionality scales with
  need; boundaries do not.
- Launcher core works fully offline; optional permissions never block startup.
- **User-facing text never originates in `domain` — and not in a ViewModel either.** They emit typed results
  (`CommandMessage`, `CommandFailure`, `CommandFeedback`); the feature layer picks the string via `sidrString(R.string.…)`
  (`HardcodedUiTextGuardTest`, `StringSeamGuardTest`).
- **Strings and all `en`/`ru`/`tr` translations ship in the same commit as the feature** (`LocaleCompletenessGuardTest`).
- Outbound content is a **positive allow-list** (`OutboundContextPolicy`), widened only by an ADR and only with a guard
  test proving a planted sentinel never leaves the device.
- **Frozen** (ADR 3/4): `ActionIds`' seven values byte-for-byte (`launch_app` is a Room PK); the nineteen offered
  `ToolId` values — values frozen, count not (`OfferedToolIdsFreezeGuardTest`).

## How we work

Every change has a class; every plan task carries a line `Класс: А/Б/В`. A disputed case takes the higher class.

| Class | What | Executor | Check |
|---|---|---|---|
| **А — small** | comments, KDoc, doc prose, imports, pin tests, renames | `implementer` (sonnet) or the controller | gate + mechanical check (`tools/comment-only-diff.sh` for `.kt`, doc guards, same test count); **no review** |
| **Б — behaviour** | UI, logic outside consent / egress | `implementer` | **one** review per batch |
| **В — dangerous** | card, consent, egress, doctrine, migrations, deleting guarded code, lifecycle / coroutines, a closed sum with exhaustive `when`s in several modules, the gate itself | `implementer-critical` | `reviewer-deep` per task + mutations in one batch |

- Always, for every class: the final branch review and a boundary gate — **one per batch, before the commit**. After a
  green one, a later edit inside one module that is not class В and does not touch `domain` needs only
  `tools/gate.sh --scoped` of that module and `:app` (owner, 2026-12-27); anything wider reruns the boundary gate. Small findings from a review go in one wave at
  the end, with no re-review. This overrides the SDD skill's «review every task and every fix round».
- Owner questions are asked before the plan is executed. Tasks are grouped by file, not by finding.
- A mechanical violation gets a check, not a rule.
- A rendering assertion whose expected values share substrings proves nothing; realistic fixtures are the dangerous ones.
- Dispatching subagents: skill `sidr-subagent-routing`. Proving guards by mutation: skill `sidr-mutation-batch`.

## Build & verification gate

- **JDK 17** (`SIDR_JDK17=/usr/lib/jvm/java-17-openjdk` on this machine): the default JDK is newer and Gradle cannot
  parse it.
- Gate: `./gradlew :domain:jvmTest testDebugUnitTest assembleDebug :consumer:jvm:test` — plus
  `:core:ui:verifyRoborazziDebug` when `core/ui` is touched and `:app:assembleRelease` for release work — **run through
  `tools/gate.sh`**: no arguments = the boundary run (`GATE GREEN` only at or above the floor — the sum of `tools/gate-baseline.tsv`);
  `--scoped :module:task …` for a TDD step or a mutation (`SCOPED GREEN` is not a boundary gate).
- **Never pipe `gradlew` through `tail`** (it masked a red gate as exit 0; `tools/claude/guard-bash.sh` refuses it).
  **`--rerun-tasks`, never `--rerun`** (a silent all-`UP-TO-DATE` false green). Counts come from the JUnit XML only.
- How to run and read a gate — the floor, the per-module breakdown, the two environmental false reds, `gradlew --stop`
  before a boundary run that follows mutations: skill `sidr-gate`.
- Phone: read agent tables only with `tools/device/pull-agent-db.sh` (a bare read misses the WAL); instrumented tests on
  the owner's phone are run only by the owner.

## Closing a block

Closed = boundary gate green · ADR appended to `ai-context/decisions.md`, its heading in `decisions-orientation.md` ·
its stage line here · `ai-context/current-status.md` true as a whole · `§HANDOFF` live part ≤ one screen · committed
**and pushed** by the agent (`git push origin <branch>`, `origin` = GitHub; never a force push — a diverged branch is
fetched and merged). Checklist and ADR template: `.claude/skills/sidr-close-block/SKILL.md` (the owner runs
`/sidr-close-block`; any agent may read the file).

## Do not

- Don't create `core/data` (dropped from the target structure).
- Don't fold generative AI into the `IntentMatcher` contract.
- Don't re-introduce `EncryptedSharedPreferences` — deprecated; secrets go through the
  `SecureSecretStore` port (Keystore-backed).
- Don't resurrect the deleted ONNX stack (`LayeredIntentMatcher`, `LocalInferenceGate`, `ModelStore`,
  `TextEmbedder`, `:data:ai-local`). A future local runtime is a **new design** on LiteRT/LiteRT-LM,
  not a restoration (ADR 2/4).
- Don't widen `ActionIds` or change its seven string values (ADR 3/4).
- Don't unify the `Failed`/`Completed` divergence of A0.5 §6.3. The same reality — "the thing you asked
  about is not there" — ends `Failed` on `:consumer:jvm` and `Completed` on Android, because the
  observation vocabulary is a closed two-value enum. That is a **recorded finding owned by A1′**, not a
  defect awaiting repair (owner instruction 2026-08-23), and it is held mechanically by
  `CoreVocabularyFreezeGuardTest` and by `AgentLoopTest`'s named divergence test. A diff that touches
  either to make the two agree is a revert, not a result.
- Don't add autonomy without consent, and don't route around the risk/permission gates.
- Don't put history back into this file.

## Source of truth

| What | Where |
|---|---|
| Architecture, module layout, contract → owner module, shipped surface in detail | [docs/architecture.md](docs/architecture.md) |
| Open debt — what is not `CLOSED`, with addresses | [ai-context/known-debt.md](ai-context/known-debt.md) |
| ADR log — an archive by address (appended, never cut) | [ai-context/decisions.md](ai-context/decisions.md) |
| What is in force; every ADR heading verbatim — **read whole** | [ai-context/decisions-orientation.md](ai-context/decisions-orientation.md) |
| Status page | [ai-context/current-status.md](ai-context/current-status.md) |
| Track plan (§0 protocol, live `§HANDOFF`) | [plan](docs/superpowers/plans/2026-08-18-agentic-track-restart.md) |
| Doctrine — `DOC-*` rules, the test per rule | [docs/governing/sidr-doctrine-matrix-v1.0.md](docs/governing/sidr-doctrine-matrix-v1.0.md) |
| Master Plan — blocks A0…A6, DoD, change-control | [docs/governing/sidr-agentic-master-plan-v1.0.md](docs/governing/sidr-agentic-master-plan-v1.0.md) |
| Agentic target architecture A1–A6 · roadmap | [docs/agentic-os-architecture.md](docs/agentic-os-architecture.md) · [docs/roadmap.md](docs/roadmap.md) |
| Design system rulebook | [docs/governing/sidr-design-system-master-plan-v1.2.md](docs/governing/sidr-design-system-master-plan-v1.2.md) |
| Ontology v0.1 — **a draft for discussion, not a decision** | [docs/governing/sidr-ontology-v0.1.md](docs/governing/sidr-ontology-v0.1.md) |
| Live specs and task plans | `docs/superpowers/specs/` · `docs/superpowers/plans/` |
| Closed plans and specs, the `§HANDOFF` archive, the old status page — deleted 2026-12-24; open one only when an address leads there | `git show docs-archive-2026-12:<path>` (list: `git ls-tree -r --name-only docs-archive-2026-12 docs/superpowers ai-context/archive`) |
| Project skills: `sidr-gate`, `sidr-mutation-batch`, `sidr-subagent-routing` (load on their own); `sidr-close-block` (the owner runs it) | `.claude/skills/` |
