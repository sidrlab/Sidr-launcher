# AR0 — Architectural Reconstruction of SidrOS

Status: APPROVED RESEARCH DIRECTION (owner assent in conversation, 2026-12-01); OPEN. No approved replacement architecture. Working branch SidrOS. Baseline 7afb441fa9c639243bb73154d8ca52972ea2bbfb; inherited production source baseline a6f74be5e449d9d0b4f47a63adb7ae6af7663a54.

## Goal
Reconstruct and independently conceive a universal intelligent operating environment independent of device, underlying operating system and model supplier, reusing useful implemented mechanisms rather than treating historical design choices as axioms. Assess whether it may serve as an OS distribution on one or more hosts; no host or language preselected. Scientific inquiry and engineering feasibility both required.

## Procedure
AR0.1 — source-first reconstruction. Pin file/blob inventory, inspect production, dependency graph, configuration, resources, tests, security and observable behavior. Prioritize domain, then host implementations, wiring/UI, remaining modules, tools and tests; explicitly classify generated/binary files. Separate actual semantics from comments and tests from proof. Track coverage, failures and contradictions.
AR0.2 — architectural capital. Classify each mechanism as candidate for retention unchanged, abstraction/extraction, redesign or replacement; decisions need dependency/evidence and compatibility analysis.
AR0.3 — independent scientific concept. Begin only after source reconstruction reviewed; derive system abstractions and architecture from ultimate purpose, not prior A-blocks, languages or draft AC0. Establish assumptions, falsifiable claims, alternatives, known work and research obligations; do not claim originality from integration alone.
AR0.4 — reconciliation. Return to historical documents and owner constraints to identify lost requirements/ideas, safety obligations and migration implications. Obtain owner approval before implementation or normative changes.

## Safeguards
Old docs, AC0, its incomplete independent audit, source, tests and governing docs remain untouched. AR0 supersedes AC0 only as immediate research workflow, not existing normative rules. No authority/safety/privacy guarantees may be silently removed. No implementation, branch reset, deletion, merger or changes to current runtime in this research increment. No commitment to particular target platform, implementation language, agent semantics or new kernel architecture yet.
This is a source-first reconstruction, not a blind clean-room study: earlier AC0 and governing docs were already read in this conversation. Prior familiarity cannot be erased; prevent inherited design from being premises by tagging evidence and deferring historical reconciliation.
New notes under docs/research/ar0/ only; folder name, phase labels and ledger scope selected by investigator. Preserve prior audit's coverage and do not count it as finished.

## Acceptance
Explicit disposition for all in-scope source artifacts and verification limitations; reproducible architecture reconstruction; evidence-backed reuse assessment; independent conceptual alternatives and scientific critique; subsequent comparison against prior obligations and owner decision. No freeze until these gates met.
