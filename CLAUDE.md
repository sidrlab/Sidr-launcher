# CLAUDE.md — Sidr Launcher

> Read-first for every session: current state, rules, pointers; history lives in the ADR log. Ceiling 16 000 bytes
> (`ClaudeMdSizeGuardTest`): a red guard means «move text out», never «raise the ceiling».

## What this is

AI-first Android launcher (Android 9+ / API 28+). Text / voice / contextual commands.
Multi-module Kotlin + Jetpack Compose + Clean Architecture (MVVM, Hilt, Coroutines/Flow).
The offline launcher core (home, app grid, app launch) must work fully without AI.
Vision: **Stage 1 — AI Launcher** (closed) → **portable agent core**, two consumers, Android + PC (`:consumer:jvm`)
→ **Agentic OS** (consented automation + the AI shell).

## Current goal

> **Где мы, простыми словами:** делаем чат с ассистентом. Срезы 1–3 приняты на телефоне: чат, оформление и голос,
> «Свои инструкции» и память между чатами, которая наполняется сама. Срез 4 — шифрование до анклава — написан
> и проверен ревью, ждёт телефона. Сразу за ним — проект контекста агента (A2/A3), потом картинки и поиск в чате. Это задача 11, этап 7: A4′ закрыт.

Answer the owner's «где мы» with these lines; keep them true at every slice close.

- **Next action:** `§HANDOFF`, the live end of the
  [track plan](docs/superpowers/plans/2026-08-18-agentic-track-restart.md); the slices — the
  [chat design](docs/superpowers/specs/2026-12-27-chat-design.md). Branch `task-11-chat`.
- **Every stage and gate number:** [ai-context/current-status.md](ai-context/current-status.md). **Open debt:**
  [ai-context/known-debt.md](ai-context/known-debt.md) — open it before planning a block, before calling a debt closed,
  at every block close.
- **In force beside the plan:** two consumers from the start; two principles — the command set is unbounded and grows
  by registering sources, the gate set is finite and the same for every command; whatever can run on the device runs
  there, the cloud is an accelerator. The Master Plan governs how blocks run; the doctrine matrix holds 31 `DOC-*`
  rules — cite a rule by ID, never paraphrase.
- **Tool count is reported split, always:** 22 authored tools, 19 offered to the model (`launcher_memory`'s three are not).

## Shipped surface

What is built, capability by capability: `docs/architecture.md` § «Shipped surface — detail». How far each is proven:
`ai-context/current-status.md` § «What is proven how far». PREVIEW surfaces (Tasks / Agents / Activity / Terminal) are
badged mock-ups with zero fabricated data; they stay.

`CODE-GREEN` / `DEVICE-ACCEPTED` / `CLOSED` are defined at the top of the status page; only the owner's own run on the
phone makes `DEVICE-ACCEPTED`.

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

### The slice — the unit of work (owner, 2026-12-28)

One slice, one session; an unrelated question or a research goes to its own session. In order:

1. **Read** `§HANDOFF`, the slice's section of the design, then the code to be changed with its tests and contracts, as
   the work reaches it — located with `codegraph explore`. An ADR is read by its address.
2. **Code**, then `tools/gate.sh --scoped` of every changed module **and `:app:testDebugUnitTest`** — the guards over
   strings, wiring and documents live in `:app`. Commit on `SCOPED GREEN`.
3. **One review** of that commit. Every Important finding is fixed; a Minor one only when a user would really meet its
   scenario — the rest are named in the report. One wave of fixes, scoped again, no re-review.
4. **The phone.** The owner tries the debug build; each finding gets a test and a fix, scoped again. A slice that changes
   the schema first has its migration tests green and a copy of the phone's database taken.
5. **One boundary gate**, after the owner's acceptance — the only one of the slice. Red: fix and rerun; a fix that
   changes behaviour goes back to the phone. Then push. A session that ends earlier pushes its commits and writes in
   `§HANDOFF` that the gate is owed.
6. **Record:** the status page, the «где мы» lines above, `§HANDOFF` with the 5–10 files the next slice starts from. An
   ADR only for a decision that binds later work.

`:app:assembleRelease` runs for a new or updated library, an R8 / manifest / build change, and before a branch is merged.

### Change classes

Every change has a class; every plan task carries a line `Класс: А/Б/В`. A disputed case takes the higher class.

| Class | What | Executor | Check |
|---|---|---|---|
| **А — small** | comments, KDoc, doc prose, imports, pin tests, renames | `implementer` (sonnet) or the controller | scoped run + mechanical check (`tools/comment-only-diff.sh` for `.kt`, doc guards, same test count); **no review** |
| **Б — behaviour** | UI, logic outside consent / egress | `implementer` | **one** review per slice or batch |
| **В — dangerous** | card, consent, egress, doctrine, migrations, deleting guarded code, lifecycle / coroutines, a closed sum with exhaustive `when`s in several modules, the gate itself | `implementer-critical` | `reviewer-deep` (per slice; per task in an SDD block) + mutations in one batch |

- **The boundary gate is owed again only when code changed since the last green one.** Then an edit inside one module
  that is not class В and does not touch `domain` needs only the scoped run of that module and `:app`; anything wider
  reruns the gate. Documents only → scoped `:app`.
- An SDD block of several tasks also ends with a final branch review; for a single slice, step 3 is that review. This
  overrides the SDD skill's «review every task and every fix round».
- Owner questions are asked before the plan is executed. Tasks are grouped by file, not by finding.
- A mechanical violation gets a check, not a rule.
- A rendering assertion whose expected values share substrings proves nothing; realistic fixtures are the dangerous ones.
- Dispatching subagents: skill `sidr-subagent-routing`. Proving guards by mutation: skill `sidr-mutation-batch`.

## Build & verification gate

- **JDK 17** (`SIDR_JDK17=/usr/lib/jvm/java-17-openjdk` on this machine): the default JDK is newer and Gradle cannot
  parse it.
- Gate: `./gradlew :domain:jvmTest testDebugUnitTest assembleDebug :consumer:jvm:test` — plus
  `:core:ui:verifyRoborazziDebug` when `core/ui` is touched — **run through `tools/gate.sh`**: no arguments = the boundary run (`GATE GREEN` only at or above the floor — the sum of `tools/gate-baseline.tsv`);
  `--scoped :module:task …` for a TDD step or a mutation (`SCOPED GREEN` is not a boundary gate).
- **Never pipe `gradlew` through `tail`** (it masked a red gate as exit 0; `tools/claude/guard-bash.sh` refuses it).
  **`--rerun-tasks`, never `--rerun`** (a silent all-`UP-TO-DATE` false green). Counts come from the JUnit XML only.
- How to run and read a gate — the floor, the per-module breakdown, false reds, when to stop the daemons: skill
  `sidr-gate`.
- Phone: read agent tables only with `tools/device/pull-agent-db.sh` (a bare read misses the WAL); instrumented tests on
  the owner's phone are run only by the owner.

## Closing a slice or a block

A slice closes by steps 5–6 above. A block closes on: a green boundary gate of the code as it stands · ADR appended to
`ai-context/decisions.md`, its heading in `decisions-orientation.md` · the «где мы» lines here ·
`ai-context/current-status.md` true as a whole · `§HANDOFF` live part ≤ one screen. Both end committed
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
- Don't unify the `Failed`/`Completed` divergence of A0.5 §6.3: "the thing you asked about is not there" ends `Failed`
  on `:consumer:jvm` and `Completed` on Android. It is a **recorded finding**, not a defect (owner, 2026-08-23), held by
  `CoreVocabularyFreezeGuardTest` and `AgentLoopTest`; a diff that makes the two agree is a revert.
- Don't add autonomy without consent, and don't route around the risk/permission gates.
- Don't put history back into this file.

## Source of truth

The status page, the open debt and the track plan are linked in «Current goal».

| What | Where |
|---|---|
| Architecture, module layout, contract → owner module, shipped surface in detail | [docs/architecture.md](docs/architecture.md) |
| ADR log — an archive by address (appended, never cut) | [ai-context/decisions.md](ai-context/decisions.md) |
| What is in force; every ADR heading verbatim — **read whole** before an architectural decision, a spec or a block close; for a slice, search it by topic | [ai-context/decisions-orientation.md](ai-context/decisions-orientation.md) |
| Doctrine — `DOC-*` rules, the test per rule | [docs/governing/sidr-doctrine-matrix-v1.0.md](docs/governing/sidr-doctrine-matrix-v1.0.md) |
| Master Plan — blocks A0…A6, DoD, change-control | [docs/governing/sidr-agentic-master-plan-v1.0.md](docs/governing/sidr-agentic-master-plan-v1.0.md) |
| Agentic target architecture A1–A6 · roadmap | [docs/agentic-os-architecture.md](docs/agentic-os-architecture.md) · [docs/roadmap.md](docs/roadmap.md) |
| Design system rulebook | [docs/governing/sidr-design-system-master-plan-v1.2.md](docs/governing/sidr-design-system-master-plan-v1.2.md) |
| Ontology v0.1 — **a draft for discussion, not a decision** | [docs/governing/sidr-ontology-v0.1.md](docs/governing/sidr-ontology-v0.1.md) |
| Live specs and task plans | `docs/superpowers/specs/` · `docs/superpowers/plans/` |
| Closed plans and specs, the `§HANDOFF` archive, the old status page — deleted 2026-12-24; open one only when an address leads there | `git show docs-archive-2026-12:<path>` (list: `git ls-tree -r --name-only docs-archive-2026-12 docs/superpowers ai-context/archive`) |