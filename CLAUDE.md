# CLAUDE.md — Sidr Launcher

> Rules, commands and pointers that every session needs. State lives on the status page, the next step in the handoff, history in git
> and the ADRs. Ceiling 12 000 bytes (`ClaudeMdSizeGuardTest`): over it, text moves out.

AI-first Android launcher (Android 9+ / API 28+) driven by text, voice and context. Multi-module Kotlin, Jetpack Compose, Clean
Architecture (MVVM, Hilt, Coroutines/Flow). Direction: AI launcher (done) → a portable agent core with two consumers, Android and PC
(`:consumer:jvm`) → an agentic OS: consented automation and one AI shell.

> **Где мы, простыми словами:** чат с ассистентом работает. Срезы 1–4 приняты на телефоне: чат, оформление и голос,
> «Свои инструкции» и память между чатами, которая наполняется сама, шифрование до анклава Tinfoil. Принят и
> невидимый экран: вы даёте права кодом, Sidr открывает там приложение, не занимая ваш экран. Дальше — зайти так в WhatsApp и Плюс,
> прочитать чат, потом ответить. После — картинки и поиск в чате.

Answer the owner's «где мы» with these lines; keep them true at every slice close. The owner reads Russian: behaviour lists,
questions and reports are in Russian.

## The slice

A theme is a short [spec](docs/agents/spec.md), its slices — the riskiest first — and one [ADR](docs/agents/adr.md) at the end. **The
slice is the unit of work:** one slice, one session; an unrelated question goes to its own. You write the code yourself; a slice too
big for a session is split.

1. **Read** the [handoff](ai-context/handoff.md) — next action, open questions; the slice's section of the spec; the
   [open debt](ai-context/known-debt.md) it touches; then the code to change with its tests and contracts.
2. **Agree the behaviour list** before any code (class А — none): at most ten lines — what the owner will see on the phone, every
   choice made for them, what they will try. Code starts on their «да»; the agreed list goes into the slice's section of the spec.
   A slice that departs from the spec corrects the spec first, with the owner.
3. **Code** by the class below; skill `codebase-design` before a new class or interface, `simplify` once at the end. Then the scoped
   run that `tools/gate.sh --owed` names; commit on `SCOPED GREEN`.
4. **One review** of that commit. Every Important finding is fixed; a Minor one only when a user would really meet it, the rest are
   named in the report. One wave of fixes, scoped again, no second review.
5. **The phone** ([how](docs/agents/phone.md)). The owner tries the debug build by the list; each finding gets a failing test, a fix and
   a scoped run. Their «всё ок» is checked item by item against the phone's records. A slice with nothing to see on the screen is
   accepted by its tests and the owner's «да».
6. **Close** — skill `sidr-close-slice`: the full gate if it is owed, the record once, commit and push.

| Class | What | Tests | Review |
|---|---|---|---|
| **А — small** | comments, documents, imports, renames, wording on the screen | none new; comments only → `tools/comment-only-diff.sh <base>`; wording only → no run at all | none |
| **Б — behaviour** | UI, logic outside class В | two or three scenarios per item of the list; a new or rebuilt screen — one test that it renders with realistic data | `reviewer` |
| **В — dangerous** | card, consent, egress, doctrine, migrations, deleting guarded code, lifecycle / coroutines, a closed sum with exhaustive `when`s in several modules, the gate itself | every refusal path, and one batch of mutations (skill `sidr-mutation-batch`) | `reviewer-deep` |

A disputed case takes the higher class. Subagents are for the fresh reviewer and for a search over very many files.

## Writing code

- **Simplicity first.** The least code that does the task: every option, abstraction and defence has a user today and is not already
  given by the platform. What «Hard rules» demands early (gates, ports, the second consumer) is never excess.
- **Surgical.** Every changed line traces to the task; dead code you did not make is named in the report. Two readings of the task → ask
  before the work starts.
- **Tests hold behaviour** — not colours, paddings, wording, platform guarantees or what another test already holds. A bug starts with
  a failing test. A new guard is written when its rule has already been broken, or for class В. A redundant old test is deleted in the
  slice that touches its code, and the floor goes down in the same commit.
- **A comment says why**, usually in up to three lines (eight on an important interface), with at most one ADR link; dates, slice
  numbers and history stay in git. An old long comment is cut when a slice touches its file.
- **The owner's words and data from the phone** are never written into documents, tests, commits or memory: only «there is a record» or
  «there is none». The repository is public.

## Commands

```
export SIDR_JDK17=/usr/lib/jvm/java-17-openjdk          # Gradle cannot parse the newer default JDK
tools/gate.sh --owed                                    # what changed since the last full gate and which run it needs
tools/gate.sh --scoped :module:testDebugUnitTest … :domain:jvmTest :app:testDebugUnitTest
tools/gate.sh                                           # the full gate, about 11 minutes
./gradlew -Porg.gradle.java.installations.paths=$SIDR_JDK17 <task> > <log> 2>&1; echo $?
    # :core:ui:verifyRoborazziDebug — core/ui touched;  :app:assembleRelease — library, R8, manifest, build; before a merge
tools/device/pull-agent-db.sh <dir> "<SQL>"             # the phone's database, read only
git push origin <branch>                                # `origin` = GitHub; a diverged branch is fetched and merged
```

- Before running or judging a gate — skill `sidr-gate`. The guards that read other modules' sources and the documents live in `:app` and
  `:domain`, so a scoped run takes both.
- Instrumented tests on the owner's phone, deleting an app there and `git push --force` are the owner's alone.
- `master` is the one main branch; a theme is a branch off it, merged as `sidr-close-slice` says.

## Hard rules

- `domain` is pure Kotlin (stdlib + coroutines), `kotlin.multiplatform` (`android` + `jvm`): production code in `commonMain`, tests in
  `jvmTest`; no Android, no JVM-only API, no `core/*`.
- **A closed sum in `commonMain` is not a one-file edit.** One `GoalShape` value cost four files in three modules: the else-free `when`s
  live outside `:domain`, and `:domain:jvmTest` never compiles them. An open value type over `String` (`ToolId`, `ActionId`) cost none.
- Interfaces in `domain`, implementations in `data/*`; UI holds no business logic. Before adding a class or a port open
  `docs/architecture.md` § «Contract → Owner module».
- No `feature -> feature` dependency. One `NavHost`, in `app`; ViewModels emit `NavigationEvent` and never touch `NavHostController`.
- Repositories and use cases return `OperationResult<T>`; nothing is thrown to the UI.
- **Understanding belongs to the model, execution to the deterministic layer** (ADR 1/4).
  1. **FastPath** answers frequent exact commands without a model: a latency optimization, not a filter on understanding.
  2. The **learned-plan cache** replays already-understood goal shapes, offline.
  3. Everything else goes to the **model planner**: a FastPath miss is not an «Unknown command».
  4. What the model proposes acts or leaves the device only through the gates: `ToolRegistry` → argument validation → preconditions →
     risk gate / consent → loop bounds → egress allow-list → trace, plus rollback.
  5. `localOnlyMode` / no provider / offline ⇒ FastPath + plan cache + an honest statement of which of the three it is. The model planner
     is not consulted and nothing leaves the device; plan replay may still change what FastPath decided (`DOC-ADL-3`).
- **Proposing and executing never merge.** One `AgentSession` may both speak and act, but `GenerativeAiEngine`, `IntentMatcher`,
  `Planner` and `ModelPlanner` stay different ports (ADR 4/4).
- **Nothing the model proposes runs before the card's «Выполнить»**, except a learned command and a fresh reading that owes no pick and
  sends no model-written text out (`needsCard()` false). Both go through the same engine with every gate; a risky step asks consent
  every time (D3 in the decision map, `OneModelPathGuardTest`).
- **The command set is unbounded, the gate set is finite and the same for every command.** Commands grow by registering sources of
  `ToolDescriptor`s (`ActionCatalog` is one of N); gates stand from the first slice; autonomy is added only with consent.
- What can run on the device runs there; the cloud is an accelerator. Home, the app grid and launching work offline and without AI;
  optional permissions never block startup.
- **User-facing text is picked in the feature layer** by `sidrString(R.string.…)`: `domain` and ViewModels emit typed results
  (`CommandMessage`, `CommandFailure`, `CommandFeedback`). Strings and their `en` / `ru` / `tr` ship in the feature's commit.
- Outbound content is a **positive allow-list** (`OutboundContextPolicy`), widened only by an ADR with a guard proving that a planted
  sentinel stays on the device.
- **Frozen** (ADR 3/4): the seven `ActionIds` values byte for byte (`launch_app` is a Room key); the values of the nineteen offered
  `ToolId`s, not their count.
- A doctrine rule is cited by its ID (`DOC-*`), never paraphrased. The tool count is reported split: 22 authored, 19 offered to the model.

## Do not

- Don't create `core/data`: it was dropped from the target structure.
- Don't bring back `EncryptedSharedPreferences`: secrets go through the Keystore-backed `SecureSecretStore` port.
- Don't resurrect the deleted ONNX stack (`LayeredIntentMatcher`, `LocalInferenceGate`, `ModelStore`, `TextEmbedder`,
  `:data:ai-local`): a local runtime is a new design on LiteRT / LiteRT-LM (ADR 2/4).
- Don't unify the `Failed` / `Completed` divergence of A0.5 §6.3 («the thing you asked about is not there» ends `Failed` on
  `:consumer:jvm`, `Completed` on Android): a recorded finding, held by `CoreVocabularyFreezeGuardTest` and `AgentLoopTest`.

## Where to look

| What | Where |
|---|---|
| What is accepted and how far it is proven; the three statuses | [ai-context/current-status.md](ai-context/current-status.md) |
| Decisions in force — whole before a spec, by topic for a slice | [ai-context/decisions-orientation.md](ai-context/decisions-orientation.md) |
| ADR files, and when one is mandatory · the frozen log up to 2026-12-30 | `docs/adr/`, [docs/agents/adr.md](docs/agents/adr.md) · `ai-context/decisions.md` |
| Modules, contract → owner, shipped surface | [docs/architecture.md](docs/architecture.md) |
| Chosen themes in order · ideas, a new one written down at once | [docs/roadmap.md](docs/roadmap.md) · [docs/improvements-ru.md](docs/improvements-ru.md) |
| Specs of open themes · layers A1–A6 | `docs/specs/` · [docs/agentic-os-architecture.md](docs/agentic-os-architecture.md) |
| Doctrine matrix · design system · ontology, a draft and not a decision | [docs/governing/](docs/governing/) |
| Removed documents, when an address leads there | `git show docs-archive-2026-12-30:<path>`, older — `docs-archive-2026-12:<path>` |
