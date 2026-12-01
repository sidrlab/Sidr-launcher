# AC0 — handoff

2026-12-01: owner explicitly requested branch SidrOS and name SidrOS. Initial AC0 research bundle created; existing architecture not changed. Source baseline a6f74be5e449d9d0b4f47a63adb7ae6af7663a54. This is not approval of every technical proposal from chat.

Next research tasks:
1. Enumerate all modules and code ports; trace dispatch, legacy non-agent path, all egress, permission and cancellation call sites. Review tests vs actual contracts.
2. Read ADR journal by exact headings from decisions-orientation; reconcile tail status, B1–B17, all improvement proposals and review decisions. Record source SHA + paths + precise sections. Separate accepted/deferred/rejected/superseded/unknown.
3. Build threat model + invariant table + independent counterexamples. Assess applicability to Android and JVM separately. Prioritize consent/egress, recovery, authorization at dispatch and A6.
4. Refine ontology and formal model, exact AC1 scenario and contracts; complete coverage map A2/A3/A5/A6 → target architecture. Compare alternatives and estimate migration by dependency.
5. Conduct systematic literature review and independent technical/mathematical critique, then request owner decision on architecture. No code or governing-document edits without explicit approval.

Open decisions: final DSL surface syntax; precise AC1 shared capability and observations; optional local inference block timing; semantics of grant override (recommend never mandatory gates); scope of audit retention; host trust and identity; system integration platform/device; formal verification depth. Proposed naming/ordering AC1/K1/I1/OS1–3, two-platform sequence and SIL are architect recommendations only.

Acceptance of AC0 requires all source coverage accounted for, unresolved issues explicit, source-derived facts separate from hypotheses, independent review, owner approval. Current bundle does not meet that gate. No tests/build executed in this research session.
