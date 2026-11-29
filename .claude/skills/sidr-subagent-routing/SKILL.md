---
name: sidr-subagent-routing
description: Subagent routing for this repo — which agent and model a task goes to by its change class (А/Б/В), what a dispatch carries, who runs Gradle. Use before dispatching any implementer, reviewer or mutation-prover subagent here.
---

# Routing subagents

The three change classes and their checks are defined in `CLAUDE.md` § «How we work»; this file says who gets what.

| Work | Agent | Review |
|---|---|---|
| Class А — comments, KDoc, prose, pins, imports | `implementer` (sonnet) or the controller itself | none: the gate + the task's mechanical check |
| Class Б — UI, logic outside consent / egress | `implementer` (sonnet) | one `reviewer` per batch |
| Class В — card, consent, egress, doctrine, migrations, deleting guarded code, the gate, lifecycle / coroutines, a closed sum with exhaustive `when`s in several modules | `implementer-critical` | `reviewer-deep` per task + one mutation batch (skill `sidr-mutation-batch`) |
| Final review of a branch | `reviewer` when behaviour did not change; `reviewer-deep` when it did | — |

1. **Class first.** Write the task's class into the ledger before dispatching; a disputed case takes the higher class.
2. **A fresh agent per task and per fix wave**, with a narrow brief as a file. Resuming an old implementer grows its
   context (one fix-wave agent reached 4.9 MB); the cost is context × turns.
3. **The dispatch carries:** the brief path, the interfaces earlier tasks produced, the controller's rulings on any
   ambiguity, the report-file path. No session history.
4. **Gradle runs in the foreground, one build at a time.** Implementers run their scoped gate; reviewers do not run
   Gradle by default — the controller runs the gate (two builds at once collide); in doubt a reviewer runs only
   `tools/gate.sh --scoped` for one module.
5. **No implementer spawns a reviewer or helper.** Review comes from the controller after the report.
6. **Small review findings** wait for one wave at the end with no re-review; behaviour on the consent / card / egress /
   doctrine path keeps its review.
7. **Spend on review by risk:** a cheaper implementer seat is caught by an undiscounted reviewer seat (A4′ phase 4: both
   tasks with a below-critical implementer that went wrong were caught by `reviewer-deep`).
