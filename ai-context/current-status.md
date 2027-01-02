# Current Status

> **One page, true as a whole.** At every slice close it is re-read whole and corrected where the slice falsified it
> — a line is replaced, not appended to; history stays in git and the ADRs. If it disagrees
> with an ADR, the ADR wins. Statuses: `CODE-GREEN` (gate green, no device claim) / `DEVICE-ACCEPTED` (the owner ran it
> on the phone and signed off; an agent-driven `adb`/`uiautomator` pass does not count) / `CLOSED` (both, every residual
> named). The file as it stood before 2026-11-29 (1 985 lines, every header entry since 2026-07) is verbatim at
> `docs-archive-2026-12:ai-context/archive/current-status-2026-11-29.md`. Last re-based: 2026-12-30.

## Now

- **Active:** A2/A3, slice 1b is next. The new development process (ADR [2026-12-30](../docs/adr/2026-12-30-development-process.md)) is in
  force, and the chat's branch is merged into `master`, the one main branch.
- **Task 11, the assistant chat:** slices 1–4 `DEVICE-ACCEPTED`; slices 5–6 (pictures and files, web search)
  come after A2/A3 (owner, 2026-12-30).
- **The A4′ acceptance tail is `CLOSED`** 2026-12-28 (ADR «2026-12-28 — Хвост приёмки A4′: закрыт, команды повторной приёмки прогнаны владельцем по записям телефона»): thirteen tasks, the fix round, three fixes. The
  owner's «всё ок» of 2026-12-27 had left no typed command on the phone, so six commands were run again on build `af73625`
  and confirmed; what still rests on that one phrase is named in the ADR.
- **Gate:** `GATE GREEN` **2252 / 0 / 0**, 2027-01-02 (`51a53af`) — `:domain` 715 · `:data:repository` 536 · `:feature:launcher` 338 · `:core:ui` 131
  · `:app` 103 · `:consumer:jvm` 102 · `:feature:assistant` 72 · `:data:ai-cloud` 66 · `:feature:settings` 65 · `:data:hidden-screen` 40 · other four 84;
  the floor (`tools/gate-baseline.tsv`) is the same, up from 2194. Android Lint (`:app:lintDebug`) is a part of it. Roborazzi last green
  2026-12-28, `:app:assembleRelease` 2027-01-02 (`51a53af`).
- **Three fixes 2026-12-27**, `DEVICE-ACCEPTED` the same day (the failed app-list read itself is held by tests only): in local-only mode the
  Assistant chat sends nothing and offers only the way to Settings; an app list that cannot be read no longer erases aliases and learned choices;
  an opened address keeps the case of its path. What the same check found and left open — the last item of
  [known-debt.md](known-debt.md).
- **Task 12, first slice** `DEVICE-ACCEPTED` 2026-12-27 on build `d24817f` :
  the model's question stays on Home and the answer is appended to the command. Its question is not sent back, so «да»
  means little; leaving Home drops the question. The phone holds no typed command from that acceptance either.
- **Task 11, slice 1 — the assistant chat** (ADR «2026-12-27 — Чат с памятью и постквантовый канал: реплики разговора хранятся и уходят провайдеру»):
  chats kept in Room (schema 6), earlier turns of the same chat go to the provider, post-quantum TLS or no connection. `DEVICE-ACCEPTED`
  2026-12-27 on build `768fb74` (the owner's answer: «всё ок»); the three `ru`/`tr` lines signed the same day.
- **Task 11, slice 2** `DEVICE-ACCEPTED` 2026-12-27 on build `af73625`: Markdown replies, editing a sent question, search and naming of chats, voice into the
  composer; no schema change. The trial's two findings are fixed and accepted.
- **Task 11, slice 3** `DEVICE-ACCEPTED` 2026-12-28 on build `00d4d1a` ([design](../docs/specs/2026-12-27-chat-design.md), ADR «2026-12-28 — Память чата, поправка: наполняется сама»):
  a memory shared by all chats that fills itself — one more request per question to the same provider, which proposes facts; the device
  writes them and names every saved, replaced and dropped one under the reply — one switch, and custom instructions; schema 7. The phone's
  records of the trial show one fact added by itself and removed; a corrected fact and the new-chat entry left no record (an empty chat
  is kept nowhere) and rest on the owner's «все ок». Coming back from Home opens a new chat.
- **Task 11, slice 4** `DEVICE-ACCEPTED` 2026-12-30 on build `17eb6c2` (ADR «2026-12-30 — Анклав напрямую: Tinfoil только с проверкой и без отката; память чата пишет и веру»):
  a request to Tinfoil leaves only for an enclave the phone has verified, for chat, memory and commands alike. The trial's finding: the memory
  now also writes faith, health and views the user states about themselves. An enclave's refusal was not met on the phone (tests hold it).
- **Approximate location only** `DEVICE-ACCEPTED` 2026-12-30 on build `c945732`: the app no longer declares or requests the precise one.
  The phone's records show a read by the new build and the new dialog; choosing a city after a refusal rests on the owner's «все ок». Not tried
  on Android 9–12, where the change matters most.
- **A2/A3, slice 1a — the hidden screen and its rights** `DEVICE-ACCEPTED` 2027-01-01 on build `9ddbea7` (ADR
  [2027-01-01](../docs/adr/2027-01-01-hidden-screen.md)): rights given by a 6-digit code, tried, stopped, shown, taken back, and back by themselves after a
  restart. The phone's records stand behind every item tried, a locked phone without a cable among them. The trial's finding: without «always
  allow» for the network the rights do not come back, and the screen now says so. A key deleted in the phone's settings was **not** tried there
  (the owner accepted without it; tests hold it).
- **Next:** slice 1b — check and read a chat in WhatsApp and Plus, by the [spec](../docs/specs/2026-12-31-agent-context-memory-design.md), §6, its
  behaviour list accepted — [handoff.md](handoff.md).
- **Open owner questions:** the tail's thirteen, in one list — the closing ADR; the older ones (N3, `secure_delete`, R14-38,
  E6-R2/R3) — [handoff.md](handoff.md), «Спросить владельца».
- **Beside the track:** `origin/SidrOS` — architecture research, documents only (`docs/research`), no approved architecture;
  the A2/A3 spec does not wait for it (owner, 2026-12-31).

## Stages

| Stage | State · date · gate | Full record |
|---|---|---|
| **1** strategic ADR package | ✅ 2026-08-19 | ADR 1/4 … 4/4 |
| **0.1–0.7** sign-off, FastPath `ru`/`tr`, ONNX deleted (APK 78 → 6.8 MB), `CLAUDE.md` compressed, honest statuses, measured budgets, I18N residue | ✅ 2026-08-19 | ADRs «Этап 0.2 … 0.7» |
| **2** toolchain (AGP 9.3.1 / Kotlin 2.4.10 / Gradle 9.5.0 / compileSdk 37) + `:domain` → KMP | ✅ 2026-08-19 | ADR «Этап 2» |
| **3** Master Plan (retired 2026-12-30) + doctrine matrix | ✅ 2026-08-19 | ADR «Этап 3» |
| **4.0** `llmRouterEnabled` → `localOnlyMode` | ✅ `DEVICE-ACCEPTED` 2026-08-22 | ADR «Этап 4.0» |
| **4** A0 thin agentic spike | ✅ `CLOSED` 2026-08-22; review round 2026-08-23 (gate 1158), its re-check dropped by the owner 2026-12-30 | ADRs «Этап 4 (A0)», «Сквозное ревью блока A0» |
| **4.5** A0.5 second consumer | ✅ `CODE-GREEN` 2026-08-26; device acceptance **not applicable** | ADR «Этап 4.5 (A0.5)» |
| **5** A1′ federated `ToolRegistry` | ✅ `CLOSED` 2026-09-10 (`ru-RU` only) | ADR «Этап 5 (A1′)» |
| **5.5 / 5.5b** A1″ tool mass + selection, phases 0–3b | ✅ `CLOSED` 2026-09-20, gate **1439**, `ru`/`tr`/`en`; signed build `db1e75d` **unfixed** | ADR «Этап 5.5 (A1″)» |
| **6** A4′ runtime, spec `docs-archive-2026-12-30:docs/superpowers/specs/2026-09-21-a4-runtime-design.md` | ✅ `CLOSED` 2026-11-21, gate **1914**, `ru` + `tr`: phases 0 **1463** · 1 **1485** · 2 **1560** · 3a **1673** · 3b **1821** · 4 **1910**, one owner acceptance at the end | block ADR «2026-11-21 — Этап 6 (A4′)…»; phase ADRs 3a (two), 3b, 4, «D3, поправка»; records in the `§HANDOFF` archive |
| **7** A4′ acceptance tail (twelve tasks), then A2/A3/A5/A6 | tail plan: batch 1 `CODE-GREEN` 2026-11-23, gate **2014** (a host check built and dropped 2026-11-27); batch 2 `CODE-GREEN` 2026-11-27, gate **2073**; batch 3 `CODE-GREEN` 2026-11-27, gate **2078**; acceptance 2026-11-28, fix round 2026-11-29, gate **2110**; three fixes, gate **2118**, and `DEVICE-ACCEPTED` 2026-12-27; tail `CLOSED` 2026-12-28, gate **2157**; A2/A3/A5/A6 — [roadmap](../docs/roadmap.md) | ADRs «Пачка 1 хвоста A4′…», «D1, поправка…», «D3, вторая поправка…», «Пачка 2 хвоста A4′…», «Пачка 3 хвоста A4′…», «Раунд исправлений хвоста A4′…», «Хвост приёмки A4′: закрыт…» |

The four strategic ADRs (2026-08-19): **1/4** understanding belongs to the model, execution to the
deterministic layer — `llmRouterEnabled` inverted onto `localOnlyMode` / `flag_local_only`, default
`false`, old key orphaned, no migration; **2/4** platform re-baseline — ONNX closed, local runtime is
LiteRT / LiteRT-LM (alternative ExecuTorch; AICore separate), `AppFunctions` / `MCP` first-class sources;
**3/4** portable core — `:domain` is KMP, two consumers, **`ActionIds`' seven values frozen byte-for-byte**
(`launch_app` is a Room PK), and since phase 3a the outbound contract is the **nineteen offered `ToolId`s**,
values frozen, count not (`OfferedToolIdsFreezeGuardTest`); **4/4** Assistant ⊕ Agent — one loop, two
surfaces, a 0-step plan *is* a spoken reply. **The A1 fork is decided** (owner fork F1): parallel
vocabulary + federation, identity C — `ToolId`/`ToolDescriptor` are the agent's vocabulary,
`ActionCatalog` one adapter among N, a projected `ToolId` derived from its `ActionId`.

Beside the ADRs: [docs/roadmap.md](../docs/roadmap.md) — what is chosen and in what order, `DONE` of the agentic shell;
the **doctrine matrix** (31 `DOC-*` rules:
[docs/governing/sidr-doctrine-matrix-v1.0.md](../docs/governing/sidr-doctrine-matrix-v1.0.md)) — cite a rule
by ID, never paraphrase; its third column is a real test name or an honest `<нет>`, and
`DoctrineMatrixGuardTest` fails the build on a false class name (it reads `` `XTest` ``, `` `XTest#fn` `` and,
since 2026-11-17, `` `XTest > name` `` — rule rows only). Owner decisions in force: **two consumers from
the start** (2026-08-21, ADR «Развилка агентного трека»: `:consumer:jvm` is real, block A0.5, fork F6) and
**two principles** (2026-11-07, ADR «Два принципа агентной ОС…»: the command set is unbounded and grows by
registering sources, the gate set is finite and the same for every command; whatever can run on the device
runs there, the cloud is an accelerator). Beside them a **draft for discussion, not a decision**:
[docs/governing/sidr-ontology-v0.1.md](../docs/governing/sidr-ontology-v0.1.md).

**Tool count is reported split, always:** A1″ built sixteen authored tools, five of them acting; the
federation held **twenty** at its close (four predate the block); since A4′ phase 3a **twenty-two authored
tools, nineteen offered to the model** (`web_search`/`open_url` became tools; `launcher_memory`'s three
are not offered).

## What is proven how far

- **`DEVICE-ACCEPTED` on the SM-A325F (Android 13, the owner's own runs):** the launcher core, FastPath (`ru`, `en`),
  BYOK Assistant + the bridge, memory, suggestions, prayer, the design system v1.1, A0, A1′, A1″ (`ru`/`tr`/`en`,
  signed build `db1e75d` unfixed), A4′ (2026-11-21), the A4′ tail (run 2026-11-28, its changed items and the three fixes
  of 2026-12-27 — 2026-12-27, six commands run again 2026-12-28; items marked `[!]` / `[-]` in the checklist stay as marked).
- **`CODE-GREEN` only:** DS-5 (its checklist dropped by the owner 2026-12-30); I18N-1 (verified only by agent-driven
  `adb`/`uiautomator` — offline path, live TalkBack, fontScale 2.0, the per-app-language picker untested); DS-6B's MWL
  times (cross-implementation only); FastPath's `tr` forms.
- **Not applicable:** A0.5's device acceptance (`:consumer:jvm` has no device).

## Not claimed

- **Performance:** cold start 766 ms release median (`< 400 ms` aspirational); heap 55 MB PSS steady Home (2026-08-19);
  `baselineprofile/` has no startup/memory metric.
- **Untested:** Android 9 / 11 / 14, real `LOW_END` hardware, STT `Ready`/`Partial` (OQ#4), boot warmup after a
  physical reboot. **No local inference runtime** (ONNX deleted; LiteRT / LiteRT-LM is a new design, ADR 2/4).
- **A4′ round, not run or not produced** — the block ADR, «Чего раунд НЕ покрыл»: among them what a cancelled
  uninstall's finished card reads, a budget-cut plan, Part C entirely. **Not claimed by design:** the budget stops the
  wait, not the act; a learned command is not multilingual (each wording its own streak); «Забыть» does not erase the
  bytes (SQLite free pages); memory and settings start from defaults on a new phone.
- **The fix round** (step 1a by label, the model's usual app name and package tail, the one-card uninstall, a
  device-read duration/time, 2c with no card, launches recorded by the engine, equal widths, the favourite's long
  press) — accepted 2026-12-27 by one answer, the six main commands confirmed 2026-12-28; what R6 showed was never written down; the latency Ф8 never measured; the Home alarm chip removed until A6 (restore from
  `494e2383`). Decision 8 is not delivered for search (owner: «Не для шагов наружу»).
- **`DecisionsOrientationGuardTest`** holds that every file of `docs/adr/` in force has its line, not that the line is true.
- Every open debt with its address: [known-debt.md](known-debt.md).

## Where to look

Rules and the gate — `CLAUDE.md`; the next step — [handoff.md](handoff.md); what is in force — [decisions-orientation.md](decisions-orientation.md);
new ADRs — [docs/adr/](../docs/adr/); the frozen log (archive by address) — [decisions.md](decisions.md); how to write an ADR or a spec, the
phone — [docs/agents/](../docs/agents/); architecture and module ownership — [docs/architecture.md](../docs/architecture.md); what was
removed 2026-12-30 — `git show docs-archive-2026-12-30:<path>`.
