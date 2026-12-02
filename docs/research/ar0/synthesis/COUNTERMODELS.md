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

## S1b.1 — CP02–04 conditional witnesses

- CM10 / S1-F013,F020: saved S after prepare. h0=save(S), crash; h1=save(S), effect(e), crash before next save. Same durable S, different effect occurrence. Repeating non-idempotent e may duplicate h1; refusing may omit h0. External idempotency/observation or transaction can change this result. No claim production recovery UI permits repetition.
- CM11 / S1-F014: non-cooperative worker executes e after timeout, caller returns HandedOff/Blocked. Host cancellation contract would invalidate this witness. No device run.
- CM12 / S1-F015: earlier adapter A initially omits t; B declares t SAFE. After prepare A declares same t with different effect; dispatch selects A. Marker stores t, not adapter identity/revision. Registry mutation assumed, no reachability claim.
- CM13 / S1-F016,F020: conditional write for session a returns true; writer saves b; active returns b; resolver copies b Running. Per-call lock cannot exclude this history. Also unset consent for existing non-current index passes JVM predicate in AwaitingConsent. Caller/DAO reachability open.
- CM14 / S1-F017: effects e1,e2, inverse only for e1: plan only inverse(e1); world need not return to initial. Even total inverses require success and noninterference premises.
- CM15 / S1-F018: step 0 observation Effected, step 1 PreviousStepObserved(f). Remainder removes step 0, retains guard at index 0, reads absent observation[-1] in fresh session. The original guard was also false because Effected is not Observed. This witnesses lost referent, NOT changed truth value. Actual producer restrictions and general guard preservation open.
- CM16 / S1-F019: resolve of literal for unregistered ID returns ResolvedInvocation (no registry parameter); normalized("https://") returns "https://" without host. Neither certifies effect admission.
- CM17 / S1-F022: single schema-valid step with PreviousStepObserved, fresh empty observations; skipped then Completed. External goal can remain false. Production generation unverified.
- CM18 / S1-F023: P1=Unresolved, P2=Planned; [P1,P2] returns Unresolved; reverse order Planned. No commutativity.
- CM19 / S1-F024,F030: "do not open X" contains "open X" under ordinary word folding; lexical inclusion does not entail permission. No measured error rate.
- CM20 / S1-F025,F030: two Acts with same steps/no choices but different origin maps project to same plan. External model-generated literal can change needsCard without changing plan availability. Binder/approval constraints may exclude an Act.
- CM21 / S1-F027: A={x,y}, B={x,z}; record x twice in A then once in B, same key/context, distinct fingerprints, successful sequential stores. Streak=3 with fingerprint(B); policy on B and SAFE returns AutoResolve. No actual UI call-frequency claim.
- CM22 / S1-F028: Failure and Success(emptyList()) yield installed={}; successful delete removes stored x in both. Failure does not imply physical absence.
- CM23 / S1-F029: two writers read count n, both upsert n+1, final n+1 instead of n+2. Conditional on store interleaving, not demonstrated race.

