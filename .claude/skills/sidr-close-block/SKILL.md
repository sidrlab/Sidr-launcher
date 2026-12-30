---
name: sidr-close-block
description: Close a Sidr slice, block or phase — gate, ADR, status sync, handoff, commit and push.
disable-model-invocation: true
---

# Closing a slice or a block

> **Being replaced** by `sidr-close-slice` (`docs/adr/2026-12-30-development-process.md`). Until then: `§HANDOFF` is
> `ai-context/handoff.md`; an ADR is a file in `docs/adr/` by `docs/agents/adr.md`, the log is frozen; «A block or a phase» no longer applies.

Run by the owner as `/sidr-close-block`; any agent closing one may read this file. Each step ends on its check. A slice
takes the short path; a block or a phase — the nine steps.

## A slice

1. **Acceptance.** The owner's words as said, the build's sha, and each item of the slice's brief beside the phone's own
   record of it (`tools/device/pull-agent-db.sh`). An item that should have left a record and did not is asked about now.
   Check: every item has a record, or is named as resting on the owner's word.
2. **Gate.** The one boundary run, after the owner's acceptance (skill `sidr-gate`, «Which run is owed»). Check:
   `GATE GREEN` at or above the floor on the accepted code, the floor raised if tests were added.
3. **Record.** The slice's section of its design (what was found, what stays open); the slice's line on
   `ai-context/current-status.md`; the «где мы» lines in `CLAUDE.md`; an open remainder → `ai-context/known-debt.md`. An
   ADR (steps 5–6 below) only for a decision that binds later work. Check: no line still calls the slice «next».
4. **Handoff.** `§HANDOFF` holds the next action, the 5–10 files the next slice starts from, the open questions and the
   phone's setup; what is accepted and at which gate stays on the status page. Check: one screen, every path exists.
5. **Commit and push** — step 9 below, after a scoped `:app` run on the final text of the documents.

## A block or a phase

1. **Scope.** Done exactly as the block's section of the plan says, nothing widened. Check: every plan task has a
   ledger line `complete` or a named ruling.
2. **Gate.** The code as it stands has a green boundary run (skill `sidr-gate`, «Which run is owed»): run one only if code
   changed since the last green one, otherwise quote that run and its sha. Plus `:app:assembleRelease` if release-affecting
   work has not had one. Check: `GATE GREEN` at or above the floor, per-module counts compared with the prediction, the
   floor raised if tests were added.
3. **Triage the ledger** (`.superpowers/sdd/<plan>/progress.md` is git-ignored and dies with `git clean -fdx`).
   Rulings and the mutation table → the ADR; addresses for the next session → `§HANDOFF`; debt →
   `ai-context/known-debt.md`; a process rule paid for by a case → §0 «Механика SDD-блока» of the track plan. Check:
   every ruling of the ledger has a destination.
4. **One guard reviewed by «what did it catch in its life»** — from history (`git log -S` on the test name, ledgers,
   mutation records), not from feeling. Check: one line in the ADR — what it caught, or «nothing, holds nothing →
   candidate for deletion, the owner decides».
5. **ADR** appended **at the end** of `ai-context/decisions.md`, by the template below. Check: ≤ 150 lines.
6. **Orientation.** The ADR heading verbatim as a line of `ai-context/decisions-orientation.md` with its mark; lines of
   ADRs it replaced re-marked («заменён → …»); the «в силе сейчас» block corrected. Check:
   `DecisionsOrientationGuardTest` green (it catches a missing line, not a false mark — the mark is yours to get right).
7. **Status.** The «где мы» lines in `CLAUDE.md` § «Current goal», in plain words; `ai-context/current-status.md` re-read whole and true
   as a whole — a status page with one false claim is worse than none; `ai-context/known-debt.md` carries the block's
   residuals and marks what it closed. Check: `ClaudeMdSizeGuardTest` green; no sentence of the status page
   contradicts the new ADR.
8. **Plan and handoff.** The block's section in the track plan marked ✅ with one result paragraph; `§HANDOFF` rewritten
   for the next session, its live part ≤ one screen; the old live part is replaced, git history keeps it. Check: `§HANDOFF` fits one screen and names the next action.
9. **Commit and push** — the agent does both (owner decision 2026-11-17): `git push origin <branch>`, `origin` =
   GitHub named explicitly (the second remote is Codeberg); never a force push — a diverged branch is fetched and
   merged. Never commit on a red gate. Work is never left only in the tree:
   a commit, or an explicit «this is a draft, I drop it». Check: `git status` clean, `git log origin/<branch> -1` = local HEAD.

## ADR template

```
## <YYYY-MM-DD> — <block>: <outcome in one line>

**Статус:** `CODE-GREEN` | `DEVICE-ACCEPTED` | `CLOSED` · гейт N / 0 / 0 (по модулям) · коммиты <a>..<b> · план <path>

### Решения
<owner decisions and controller rulings, one line each: what — why — cost if wrong>

### Остатки
<what is not done or not claimed, each with its address; the same lines go to ai-context/known-debt.md>

### Вопросы владельцу
<numbered, each answerable as а/б>

### Свидетельства
<gate breakdown predicted vs observed; the mutation table; review verdicts; the device run, if any; the guard of step 4>
```

The ADR names files, tests and commits; it does not retell the code — the code is its own source.
