# Positive invariants — S1a (partial)

All are STATIC local propositions; no FORMAL status, no runtime acceptance. Evidence IDs resolve to EVIDENCE_REGISTER.tsv at source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6.

- INV01 (E01-001,003,013): requiresConsent(r) iff r != SAFE in the pinned enum. ExecutionState.isTerminal iff the state belongs to {Completed, Cancelled, Failed, Blocked}. RuntimeBudget.Default gives (8,2,10000 ms). None implies complete mediation, reachable state correctness, or termination.
- INV02 (E01-010,011): ToolExecutor.invoke accepts ResolvedInvocation, whose args have String values rather than ArgSource. Failed carries CommandFailure and no output member. This is syntactic separation, not a certificate of semantic validation.
- INV03 (E01-004,012): for record(e), the returned snapshot's event list equals old events concatenated with e, assuming ordinary list semantics and no concurrent mutation. This is a property of one transition; public construction and persistence require additional invariants.
- INV04 (E01-005,007): the generation and planning ports have different signatures and result domains. Separation of ports is not behavioral equivalence or isolation.
- INV05 (E01-009): READ_ON_DEVICE is exactly {DURATION, CLOCK_TIME} in the pinned declaration. This neither proves worker output restrictions nor a general type-and-effect calculus.

## S1b.1 — CP02–04 cross-layer slice

- INV06 (E02-001,003,017): on ordinary run with changed prepared snapshot and successful save, perform follows save. Newly started session has empty consent/observation maps and PlanCreated. No universal persistence barrier for advance or already-pending snapshot.
- INV07 (E02-004,005): within one federation snapshot, first adapter declaring ID wins; effectiveRisk >= plan risk for the lookup used. Independent snapshots unbound; duplicate descriptors inside winning adapter not excluded.
- INV08 (E02-008): reverse review of recorded Effected/HandedOff; HandedOff NotUndoable; inverse plan only Undo.By with contiguous indices and registry risk or DANGEROUS.
- INV09 (E02-009,010,011): constructor checks index=position; suffix preserves indices and shifts surviving backward refs. No general guard preservation or immutable list aliasing claim.
- INV10 (E02-012; E03-001): runtime validation rejects undeclared names and invalid backward schema links; bridge admits nonempty bounded plans, offered tools and accepted backward named refs. Resolution alone implies neither.
- INV11 (E03-005,006): localOnly=true at sampled read excludes later model planner on this route; builder puts passed command in single USER message plus configured system prompt. No global egress conclusion.
- INV12 (E04-002,003): default AutoResolve implies target membership, streak >=3, consent-exempt risk and matching current fingerprint for supplied snapshot; not same-set historical streak.
- INV13 (E04-006,008): replay Bound requires unique pinned matching form, current bridge validation as Proposed and binder Bound. No semantic replay soundness theorem.

