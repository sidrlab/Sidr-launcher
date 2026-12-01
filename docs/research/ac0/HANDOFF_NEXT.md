# AC0 — research handoff, increment 2

Parent research commit e85b8ac9d27bec80e7bebc05f0a02b1caf0a5f20. Source baseline a6f74be5e449d9d0b4f47a63adb7ae6af7663a54. Owner asked to continue. Added only research documents:
- FORMAL_KERNEL.md — abstract LTS, epistemic semantics, authority/consent/admission, 7 invariants, 8 countermodels.
- PORTABILITY.md — trace refinement vs equivalence/progress; proof sketches and prerequisites.
- KERNEL_EVIDENCE.md — 15 source anchors; finite illustrative M0 experiment; security risks.
- AC1_SCENARIO.md — proposed cross-host integrity checking scenario and gate.
- BACKLOG_MAP.md — B1–B17 source-based disposition map.
Prior HANDOFF.md remains historical. Nothing governing approved or changed.

Next:
1. Independent review of formal semantics, especially non-atomic host dispatch, authority denotation, temporal assumptions, uncertain outcomes and type/footprint composition. Refine theorem statements to non-vacuous, mechanizable obligations. Select exact AC1 adapter/IR approach without breaking frozen vocabulary. User approval before Rocq production or code.
2. Complete ADR journal exact headings and proposal A–G disposition; reconcile current code with actual decisions and unresolved owner issues. Full module inventory exists as tree enumeration only; inspect source port and egress call paths, stores, DI, test guard coverage; check JVM/Android concurrency handling separately. Audit not exhaustive.
3. Deep related work comparison on capability security, semantic refinement, HTN and synthesis, cognitive architecture and existing agent OS. Bibliographic searches performed, no exhaustive review or originality proof.
4. Create consolidated AC0 coverage matrix, risk/decision register, independent review package. No changes to existing code/tests/governing docs, no PR merge, no deployment.
No Kotlin build, device run, Rocq verification or formal independent review executed. M0 is only a small abstract exhaustive schedule exercise, not a claim about current runtime. Technical proposals SIL, revised admission, capability contracts, immutable digest scenario and formal proof roadmap are unapproved recommendations.
