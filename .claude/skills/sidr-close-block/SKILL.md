---
name: sidr-close-block
description: Close a Sidr block or phase — gate, ADR, status sync, handoff, commit and push.
disable-model-invocation: true
---

# Closing a block

Run by the owner as `/sidr-close-block`; any agent closing a block may read this file. Each step ends on its check.

1. **Scope.** Done exactly as the block's section of the plan says, nothing widened. Check: every plan task has a
   ledger line `complete` or a named ruling.
2. **Gate.** A boundary `tools/gate.sh` under JDK 17 (skill `sidr-gate`), plus `:app:assembleRelease` for
   release-affecting work. Check: `GATE GREEN` at or above the floor, per-module counts compared with the prediction,
   the floor raised if tests were added.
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
7. **Status.** The stage line in `CLAUDE.md` § «Current goal»; `ai-context/current-status.md` re-read whole and true
   as a whole — a status page with one false claim is worse than none; `ai-context/known-debt.md` carries the block's
   residuals and marks what it closed. Check: `ClaudeMdSizeGuardTest` green; no sentence of the status page
   contradicts the new ADR.
8. **Plan and handoff.** The block's section in the track plan marked ✅ with one result paragraph; `§HANDOFF` rewritten
   for the next session, its live part ≤ one screen; the old live part moved verbatim to the handoff archive under
   its original heading. Check: `§HANDOFF` fits one screen and names the next action.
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
