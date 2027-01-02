# Known debt — Sidr Launcher

> What is **not** `CLOSED`, one line per debt: what · status · address · full text. Item numbers are kept exactly as
> ADRs and KDoc cite them. **Open this file** before claiming a debt closed, before writing a spec (its residuals
> are here), and at every slice close (add the slice's residuals; mark what it closed — strike nothing silently).
> `CLOSED` is never a zero-debt claim (DS-6B precedent). «The archive» / «`§HANDOFF` archive» below is
> `docs-archive-2026-12:docs/superpowers/plans/2026-08-18-agentic-track-restart-handoff-archive.md` (`git show`). «ADR «…»» with a date before
> 2026-12-30 is a heading of the frozen log `decisions.md`; «Master Plan» and «track plan» are at `docs-archive-2026-12-30`.

- **A0 (ADR «Этап 4 (A0)»; `DEVICE-ACCEPTED` 2026-08-22):** **(1)** §12.8 unreachable by any user path
  — fixed by A4′ phase 2 (F2-3.1) for a plan that has only looked, seen 2026-11-21 (A4′ §A8, not-installed branch); an acted
  **model** plan comes back as its remainder card since 3b Task 11 (Android; the JVM restore still continues
  on pre-pause observations — B-10 parity gap), an acted **deterministic** plan continues from the cursor
  (B-10, named); **(2)** the plan list is not
  drawn in `AwaitingConsent`; **(3)** §12 item 8 needed agent intervention. The re-check of the 2026-08-23 fix round
  was dropped by the owner 2026-12-30.
- **A0.5 (ADR «Этап 4.5 (A0.5)»):** **(1)** four vocabulary findings → A1′ (`ObservedFact` §6.3 — owner
  decision, see `CLAUDE.md` § «Do not»; `CommandFailure`; `StepRationale`; `ArgType`); **(2)** `DURABLE_EFFECT` inert —
  closed by A4′ phase 2; **(3)** JVM sandbox limits (symlink name leak, TOCTOU, `rename_file`); **(4)**
  `JvmAgentSessionStore` (`FileLock` proved by nothing; no `SessionDto` version → A5; orphaned `.lock`);
  **(5)** the two consumers disagree what `pausedForRestore()` records → A4′.
- **A1′ (ADR «Этап 5 (A1′)» § «Приёмка на устройстве»):** read agent tables **only with
  `tools/device/pull-agent-db.sh`** (a bare read misses the WAL and lies both ways;
  `DeviceDatabaseReadGuardTest` scans `docs/agents` and `docs/specs`). Residuals: **(1)** `DOC-ADL-1` closure
  rests on the single call site, not `ConsentPolicyTest`; **(2)** `core/testing/src/main/java` scanned by
  neither call-site guard (owner-level); **(3)** step 2b fails open to the model on any non-`Success` from
  the store — a disk error decides the send (→ A4′; its third fail-silent instance,
  `LauncherAgentSession.continueSession`'s `null` branch, closed by 3b Task 11); **(4)** closed by A1″ phase 0
  (`DoctrineGuardTest.declaredRisk`); **(5)** `PlanStep.line` keyed on argument **count**; **(6)**
  `sayaç ayarla` judged and accepted 2026-09-20; **(7)** of A0.5's four: `ObservedFact` untouched,
  `CommandFailure` rejected with a measured reason, `StepRationale.label` deleted, `ArgType` one value
  (fork F6); F5 closed for deterministically resolvable arguments only; **(8)** worker throws — closed by
  A1″ phase 0 (contained at `AgentExecutor.perform`); **(9)** `ToolPermissionManifestGuardTest`'s two blind
  spots — closed for permissions by `ToolRegistryPermissionGuardTest`, worker holder list still file-keyed;
  **(10)** deleted `goal_text` readable from the SQLite file image (`secure_delete` → owner / A4′).
- **A1″ (ADR «Этап 5.5 (A1″)» § «Приёмка на устройстве»; signed build `db1e75d` unfixed):** `tr`
  **triggers** all judged (zero unjudged); A4′'s `tr` **strings** judged in its Part D (2026-11-21); not covered: §A8 sampled, wire never captured, Part C not run, P2 not
  narrowed. Findings **(a)** cancelled uninstall reads «выполнено» — repaired in code by phase 0
  (`HandedOff`); **(b)** `HOME`-role grant unseen by a live process (`ShortcutRefreshTrigger`) — excluded
  from A4′, own address; **(c)** silent BYOK misconfiguration and **(d)** no answer to a question —
  closed by phase 3a, seen 2026-11-21. Four checklist defects → rule: a line predicting a visible rendering is a
  hypothesis until run once. Residuals: **(1)** `app` resolved regardless of `required` (R14-37) — closed
  in code by phase 0 (`ToolArgumentSorts`, since 3b Task 3 `CatalogArgumentSorts`); step-line rendering
  still keys on `"app"`/`"app_label"` (not taken by 3b; open); **(2)** self-uninstall refusal fires **after** consent
  (R14-38; owner decision to move it); **(3)** `NoPlan` at 2b from an unresolved name sends the raw
  command off-device (R14-39) — narrowed by 3a, **closed by 3b Task 5** (answered on the device; value
  slots → model by E6-R1); **(4)** closed; **(5)** `ToolWorker` holder list file-keyed, «add a tool» guard
  surface not enumerable in advance (five → eight lists) — closure = spec §8.2 for workers; **(6)** two-slot
  form bounded by **order** (Turkish); **(7)** only `uninstall_app` reads arguments by name; **(8)**
  `DoctrineGuardTest`'s authored branch has `String.contains` blindness; **(9)** timing-sensitive
  `:data:ai-cloud` test (skill `sidr-gate`); **(10)** `open_app_info` line renders the package; **(11)**
  `open_location_settings` `emptyList()` unmeasured (P2); **(12)** `open_battery_settings` ROM-dependent.
- **Method debt (A1″, binding):** eight cases of evidence not describing what it claims (R14-15/28/31/36/
  40/43×2, the `open_app_info` pin; R14-44 at gate level). **(a)** a rendering assertion whose expected
  values share substrings proves nothing — realistic fixtures are the dangerous ones; **(b)** the last
  action of a mutation-proving task is a gate re-run from a cleared `build/test-results`.
- **A4′ (block ADR «2026-11-21 — Этап 6 (A4′)…», `CLOSED` 2026-11-21):** accepted on the phone; items **not run**
  are listed in that ADR («Чего раунд НЕ покрыл»), the **twelve owner rulings** are its task table (not debt).
  3a residuals (`§HANDOFF` «Фаза 3a A4′»): **(1)** orphan `Running` row on a mid-save supersede/cancel (2c too);
  **(2)** F3a-C — closed by the tail's task 3 (step 1a; seen 2026-11-28, bare «tg»); **(3)** learned
  choices across FastPath/bridge — closed by 3b Task 7 (one key); **(4)** closed (`UrlSort`); **(5)** the bridge
  ceiling is cooperative; **(6)** budget pinned per host (40 s OpenRouter + cap, 50 s elsewhere), corpus labels the
  agent's draft; **(7)** closed. **3b named limits** (archive): a fold-exact name binds with no pick on FastPath
  («открой lumora» → «Lumora+»; `uninstall_app` asks), a symbols-only label cannot be typed; a broken alias table
  reads as «no alias forms»; pre-2026-11-17 learned-choice orphans; JVM harness one consent per invocation;
  `NeedsCard` drops an acted step's undo (latent). **Phase 4** (ADR «2026-11-20 — A4′ ф4…»): **(1)** the learned mark
  is process memory (fork 4-5); **(2)** B-5 fails open online (JVM ends it); **(3)** not learnable: no-space scripts,
  a value cutting a token, a form with no word, adjacent slots, > 64 chars; each wording its own streak (§8.1
  «multilingual for free» not delivered; a slot takes the user's word forms since batch 3, a search/address keeps a constant); **(4)** closed —
  `MigrationTest` 11/0 on the phone; **(5)** backup rules `CODE-GREEN` only, memory **and every setting** start from
  defaults on a new phone; **(6)** closed, seen; **(7)** a replayed URL ending «)» is cut (not produced on the phone);
  **(8)** a forgotten row stays in SQLite free pages (A1′ (10)). **Ruled 2026-11-21 (`ADL3: b`):** FastPath answering «найди …»
  confidently with the remainder as query (B15, §A1) is FastPath behaviour, not a `DOC-ADL-3` breach — **task 13**.
- **A4′ tail, batch 1 (ADR «2026-11-22 — Пачка 1 хвоста A4′: маршрут команды и карточка», tail `CLOSED` 2026-12-28):** its
  residuals and owner questions are in that ADR (I12 × K4 no trace; homograph links — answered 2026-11-27,
  host check dropped, named limits there; `tr` signatures — signed 2026-11-28; a partly false
  locked line; alias forms + the dead alias decorator; `DOC-NYH-4` anchor name).
- **A4′ tail, batch 2 (ADR «2026-11-27 — Пачка 2 хвоста A4′: интерфейс», tail `CLOSED` 2026-12-28):** residuals
  (nav-bar gap over the keyboard, favourites writes; the alarm chip removed by the fix round) and four owner questions are in that ADR.
- **A4′ tail, batch 3 (ADR «2026-11-27 — Пачка 3 хвоста A4′: слот выученной формы по формам слова», tail `CLOSED` 2026-12-28):**
  residuals (`play_store_search` outside the constant set, the set is hand-kept, a model correction taken
  for a form) and one owner question are in that ADR.
- **A4′ tail fix round (ADR «2026-11-29 — Раунд исправлений хвоста A4′ после приёмки 2026-11-28», `DEVICE-ACCEPTED`
  2026-12-27):** residuals (FastPath-hit latency Ф8, Samsung system apps by the model's English name, an invented alarm
  time set unseen, «Messenger» binding Telegram) and five owner questions are in that ADR.
- **A4′ tail, close (ADR «2026-12-28 — Хвост приёмки A4′: закрыт, команды повторной приёмки прогнаны владельцем по записям телефона», `CLOSED` 2026-12-28):** the tail's
  thirteen open owner questions are listed there. **(1)** no record on the phone, only the owner's word of 2026-12-27: the two-step
  «открой клод и поставь таймер…», favourites after launches by command, R6 (calculator, «разбуди меня утром»), the `youtu.be` path;
  **(2)** the same for the first slice of task 12 (its acceptance precedes the day's first recorded command); **(3)** FastPath-hit
  latency (Ф8) still unmeasured; **(4)** a form learned from «открой …» before the tail does not replay offline (step 2
  answers before 2c); **(5)** `ToolPermissionManifestGuardTest` never caught a forgotten permission — a candidate for deletion, the
  owner decides; **(6)** closed 2026-12-30 — `decisions-orientation.md` keeps only what is in force, ceiling 12 000 bytes.
- **Context cleanup (ADR «2026-12-24 — Чистка контекста и процесса: закрыта решением владельца без граничного гейта»):** **(1)** closed — boundary gates are green since 2026-12-27; **(2)** ~447 re-commented Kotlin files were reviewed without the code
  beside them — a few false comments are likely; **(3)** `tools/comment-only-diff.sh` misses a `$$"…"` nested in a `${…}`
  template (none in the repo); **(4)** history labels in test names and string literals; **(5)** the KDoc of
  `ToolPermissionManifestGuardTest` points at «Known debt» in `CLAUDE.md` (now this file); **(6)** closed — the owner ran
  `/sidr-close-block` 2026-12-28.
- **A0 engine gaps:** the engine stops **waiting** at the budget (phase 2), not the **act**; binder never
  measured; the clock is the dispatcher's, not a port; a persisted `Failed` loses its `CommandFailure`
  variant; `GoalShape` stays at one value (A4′ declined `B1`'s licence, spec §10.2). **Guards D1–D11** (`§HANDOFF`
  archive): owner-level D1, D3/D8 (declare `domain/src` in the same commit as a new production source set);
  cheap D2, D4, D6, D7, D9, D10; D11 closed by phase 2.
- **`CODE-GREEN`, not `DEVICE-ACCEPTED`:** I18N-1 verified only by agent-driven `adb`/`uiautomator`; DS-6B's MWL times
  cross-implementation-verified only. DS-5's checklist was dropped by the owner 2026-12-30.
- **Performance:** cold start 766 ms (`< 400 ms` aspirational); heap 55 MB PSS (2026-08-19);
  `baselineprofile/` has no startup/memory metric. **Release gate:** `checkOwnerReviewedLocaleStrings`
  checks a content signature (`OWNER-REVIEWED <date> sha256:<16 hex>`). **Turkish morphology:** closed at
  confirmation level by 3b (B-2: `telegramı aç` is offered «did you mean», learned at streak ≥ 3 for a launch,
  never bound alone; no language tables). **Untested:**
  Android 9/11/14, LOW_END hardware, STT `Ready`/`Partial` (OQ#4), boot warmup after a physical reboot.
- **«Back» after a tool lands in the other app's stack, not in Sidr** (was `B17` of the Master Plan; owner 2026-09-20: write down, do not
  build). Tools start from the application context, where `FLAG_ACTIVITY_NEW_TASK` is mandatory. Three seams: `ContextIntentLauncher` (the
  authored tools), `AndroidActionExecutor` (also a tap in the app drawer — `CLEAR_TASK` there would reset other apps), `ShortcutToolWorker`
  (the publisher's intent, no flag possible). Nothing measured; the nearest measurement speaks against `CLEAR_TASK`. Before any design:
  measure on the phone where focus lands after «back» for each flag set. Shape worth designing — a launch policy declared on the tool's descriptor.
- **Not owned by any block:** `RoomColumnNames` is hand-written and its guard scans **it**, not the
  entities or the exported schema (a forgotten column passes; matters since `goal_text` is raw command
  text; agrees with `schemas/…/5.json` today).
- **Found by the 2026-12-24 check of `origin/SidrOS` against the code** (three more, fixed and `DEVICE-ACCEPTED` 2026-12-27: the
  chat ignored local-only mode; an unread app list erased aliases and learned choices; an opened address lost its case).
  Open: **(1)** `FeatureFlagRepositoryImpl` answers a DataStore read failure with the defaults, so `localOnlyMode` reads
  `false` for that moment; **(2)** `CancelAgentSessionUseCase` does not stop a `run()` already going (its KDoc says it
  does; barely reachable today, matters for longer plans); **(3)** 239 groups of same-named cities cannot be told apart in
  the prayer city picker (two Ereğli 476 km apart).
- **Chat slice 3 (ADR «2026-12-28 — Память чата, поправка: наполняется сама», `DEVICE-ACCEPTED` 2026-12-28):** **(1)** the memory's request that
  fails (a provider's 429 above all; a free OpenRouter model has a daily limit, and the memory doubles the requests) loses the fact in silence;
  **(2)** the chat's error does not tell the account's limit from the provider's overload; **(3)** no ceiling and no undo for facts the
  model drops; **(4)** a fact being edited in Settings loses the typed text if the model changes it in that minute; **(5)** Android killed Sidr on
  2026-12-28 00:39 (build `af73625`) for background CPU — 8.5 s in 5 min against a limit of 2 %; the cause is not known.
- **Before the first chat slice that brings in foreign text (pictures, files, web search):** the chat's memory must not learn from it. Today
  `LearnFromChatUseCase` sends up to 2 000 characters of the previous reply and the whole question, pasted text included, and only `INSTRUCTION` asks the
  model to skip them — ADR «2026-12-28 — Защита агента от инъекций: правило двух, парсер без инструментов, метка «стороннее»».
- **Chat slice 4 (ADR «2026-12-30 — Анклав напрямую: Tinfoil только с проверкой и без отката; память чата пишет и веру», `DEVICE-ACCEPTED` 2026-12-30):** **(1)** the attestation request has
  no overall deadline and no size limit (the verifier's README asks for 30 s and 32 MiB); **(2)** a server error on it reads as «the enclave could not
  be verified»; **(3)** a refusal by the enclave check was never seen on the phone; **(4)** `useLegacyPackaging` keeps the APK small and should go
  back before a store bundle.
- **Android Lint (in the full gate since 2026-12-30; older findings in `app/lint-baseline.xml`, 24):** four texts are cased or formatted by
  `Locale.getDefault()` in composition and do not follow a language change without a restart of the activity (`NonObservableLocale`).
- **A2/A3 slice 1a, the hidden screen (ADR [2027-01-01](../docs/adr/2027-01-01-hidden-screen.md), `DEVICE-ACCEPTED` 2027-01-01):** **(1)** a key deleted in the phone's
  settings was never met on the phone, tests hold it; **(2)** a network the phone asks about and is answered later than 30 s leaves wireless debugging on until
  Sidr's next action; **(3)** on Android 14+ the notification of the work can be swiped away; **(4)** another phone with debugging on in the same Wi-Fi can hide
  ours; **(5)** the «done» notification outlives a revocation; **(6)** the key stays in the process's memory after a revocation until the process ends; **(7)** no
  tests: `HiddenScreenService.onStartCommand` and `tell`, the enqueueing of `HiddenScreenRightsWorker`, `PhoneDoor.ownServices`; **(8)** `spake2-java` is GPL-3.0:
  before Sidr is given to anyone, a compatible licence or a replacement.
