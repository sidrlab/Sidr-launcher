# Countermodels — S1a (partial)

All countermodels establish limited logical non-implications. Unless separately proven reachable, they are not observed exploits or production traces. Source evidence is in EVIDENCE_REGISTER.tsv; findings in FINDINGS_REGISTER.tsv.

- CM01 / S1-F001: hypothetical enum (NEW, SAFE, CONFIRM, DANGEROUS), same predicate. NEW is ungated and SAFE gated. Thus the KDoc L9–11 in ConsentPolicy cannot mean every new level below SAFE is itself gated; the actual code exempts the first. Current enum behavior unchanged.
- CM02 / S1-F003: RuntimeBudget(0, -1, -1) is representable; the data class has no constructor validation. Executor behavior not established.
- CM03 / S1-F004: event list [ToolInvoked(i,t), ToolObserved(i,r), ToolInvoked(i,t)]. Last invocation exists but any earlier same-index observation makes midStepInvocation() null. Whether repeat indices can occur in valid session traces is an open reachability condition; no assertion of defect in a valid run.
- CM04 / S1-F005: two engines implementing the same signature return different text streams for the same request. Signature equality does not entail output or trace equivalence.
- CM05 / S1-F006: abstract allowed field name messages carrying a value with disallowed origin. A lexical field check passes without establishing a value-provenance property. No actual transport behavior inferred.
- CM06 / S1-F007: ModelPlanning.Proposed(emptyList()) and ProposedStep with overlapping args and refs are representable. A USER label is constructible without authentication. The bridge validator may reject such values; this is not a runtime bypass claim.
- CM07 / S1-F010: ResolvedInvocation(id, mapOf("x" to "arbitrary")) is directly constructible. No type witness proves validator passage. The KDoc in ToolInvocation L30–34 and ToolExecutor L31–33 states a sole-producer discipline; whether that discipline holds requires a call-site audit, not the type alone.
- CM08 / S1-F011: ExecutionTrace(emptyList()) may be constructed independently after a nonempty trace. The type by itself enforces neither append-only history nor authenticated persistence. No claim about a valid persistence path.
- CM09 / S1-F012: a registry implementation whose find(id) reads changing environment can return different descriptors on successive calls. The interface does not forbid this; actual federation semantics belong to CP02 and later evidence.
