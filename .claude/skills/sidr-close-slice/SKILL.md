---
name: sidr-close-slice
description: Close a slice of this repo once the owner has accepted it — gate, record, handoff, push; and the last slice of a theme — ADR, merge into `master`. Use when the owner says a slice is accepted.
---

# Closing a slice

Each step ends on its check.

1. **Acceptance.** Put each item of the behaviour list beside the phone's own record of it (`docs/agents/phone.md`, «Приёмка»). An item
   that should have left a record and did not is asked about now. Check: every item has a record, or is named as resting on the owner's word.
2. **Gate.** `tools/gate.sh --owed`; the full gate if it says so (skill `sidr-gate`). Check: the run it asks for is green on the accepted
   commit, and the floor is raised if tests were added.
3. **Record once.** Each fact goes to its one place:
   - what is accepted, the build, the gate → the slice's line of `ai-context/current-status.md`, the page re-read whole;
   - the «где мы» lines of `CLAUDE.md`;
   - what stays open → `ai-context/known-debt.md`, and what the slice closed is marked there;
   - what was found and how the design changed → the slice's section of the spec;
   - a decision that already binds the next slices → an ADR (`docs/agents/adr.md`); otherwise it waits for the theme's end.
   Check: no page still calls the slice «next».
4. **Handoff.** `ai-context/handoff.md` is rewritten, not appended to: the next action, the 5–10 files it starts from, the open questions
   to the owner. Check: one screen, and every path in it exists.
5. **Commit and push.** Scoped `:app` on the final text of the documents, then `git push origin <branch>`; a diverged branch is fetched and
   merged. Check: `git status` is clean and `git log origin/<branch> -1` is the local HEAD.
6. **The copy of the phone's database** taken for this slice is deleted.

A session that ends before its slice is accepted pushes its commits and leaves one line in the handoff: what is owed.

## The last slice of a theme

1. Offer the owner `/improve-codebase-architecture` over the theme's code; they choose what is worth fixing.
2. One ADR for the theme, by `docs/agents/adr.md`; its line in `ai-context/decisions-orientation.md`, the lines it replaces removed.
3. The spec leaves the tree: what still lives moves to the ADR, `known-debt.md` or `docs/architecture.md`, git keeps the rest. The theme
   leaves `docs/roadmap.md`. Check: `git grep` finds no link to the removed file.
4. The full gate and `:app:assembleRelease`, both green on the branch's last code commit.
5. The owner's «да», then the merge into `master` without a pull request, and the push. The next theme starts as a branch off `master`.
