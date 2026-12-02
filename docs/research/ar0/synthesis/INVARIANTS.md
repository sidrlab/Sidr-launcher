# Positive invariants — S1a (partial)

All are STATIC local propositions; no FORMAL status, no runtime acceptance. Evidence IDs resolve to EVIDENCE_REGISTER.tsv at source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6.

- INV01 (E01-001,003,013): requiresConsent(r) iff r != SAFE in the pinned enum. ExecutionState.isTerminal iff the state belongs to {Completed, Cancelled, Failed, Blocked}. RuntimeBudget.Default gives (8,2,10000 ms). None implies complete mediation, reachable state correctness, or termination.
- INV02 (E01-010,011): ToolExecutor.invoke accepts ResolvedInvocation, whose args have String values rather than ArgSource. Failed carries CommandFailure and no output member. This is syntactic separation, not a certificate of semantic validation.
- INV03 (E01-004,012): for record(e), the returned snapshot's event list equals old events concatenated with e, assuming ordinary list semantics and no concurrent mutation. This is a property of one transition; public construction and persistence require additional invariants.
- INV04 (E01-005,007): the generation and planning ports have different signatures and result domains. Separation of ports is not behavioral equivalence or isolation.
- INV05 (E01-009): READ_ON_DEVICE is exactly {DURATION, CLOCK_TIME} in the pinned declaration. This neither proves worker output restrictions nor a general type-and-effect calculus.
