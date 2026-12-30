---
name: sidr-mutation-batch
description: Mutation batch procedure for this repo — proving that guard tests hold their property by planting faults (a plant table, one module per run, revert, final clean run). Use when a plan task or review asks for mutations, a guard is new, or a class-В change needs its plants run.
---

# Mutation batch

A green run of a new guard proves nothing; a planted fault that turns it red does. Per-mutation method (one shell
invocation per plant, `trap … EXIT` revert, assert the plant landed, read the failure message) is in
`.claude/agents/mutation-prover.md` — the `mutation-prover` agent carries it. This file is the batch around it.

1. **Commit the legitimate change first.** `git checkout -- <file>` restores the whole file, the change included.
   Done when `git status --porcelain` shows no edit in any file a plant will touch.
2. **Write the plant table before running anything:** one row per plant — file, the exact edit, the guard it must
   kill, the predicted `FAILED ::` set (test names), the module. Done when every row has a predicted set. A plant
   through a port is checked against the implementation's conditional write first: a plant the implementation silently
   ignores proves nothing.
   - A test of an **absence** (nothing sent, nothing written, refused) goes red against the positive path written *without*
     the refusal, never against a stub: a stub returns nothing anyway. One that cannot go red so is named in the report.
   - A change that joins layers carries one test **across the seam**: four layers green in isolation once shipped a dead feature.
3. **Route:** a table with plants and predictions → `mutation-prover`; a plant to design, a cross-module or
   message-proved red set, a privacy / egress / consent guard, or a NOT PROVED to diagnose → `mutation-prover-deep`.
   Short given plants the controller may run itself in the foreground — `SIGKILL` from a session restart does not run
   `trap`, so after any restart look at the tree first.
4. **One module per run:** `tools/gate.sh --scoped :module:testTask` for each module of the red set (skill `sidr-gate`).
   Done when each row has its observed `FAILED ::` set and exit code beside the predicted one.
5. **Revert and verify after every plant:** `git status --porcelain` and `git diff --stat`, real output. Done when the
   tree matches step 1's commit and the legitimate edits are still there.
6. **Judge each row:** observed = predicted → proved; a green plant → a finding about the guard, never a retry until
   red; a compile error → the plant proved nothing, redesign it so the scan fails.
7. **Finish with a clean run** from a cleared tree — the last action of any mutation-proving task. Inside a slice:
   `tools/gate.sh --scoped` of every mutated module and `:app`, done at `SCOPED GREEN`; the slice's own boundary gate
   comes after the phone. Closing a block: `gradlew --stop`, then the boundary run, done at `GATE GREEN` at the floor.
   The table (plant · predicted · observed · verdict) goes into the block's ADR, or the slice's section of its design.
