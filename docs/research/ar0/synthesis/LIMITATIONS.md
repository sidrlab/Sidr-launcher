# Limitations and continuation — AR0.1 S1a

Status: PARTIAL. CP69 already existed at 3cfb031847987cdd9865dc58fcab9b3934eec5ad, direct child of the task's control HEAD bfc5c925250de103489ced4efc4d24adc6c893ad. It added only CHECKPOINT_69.md (1014 lines); its 958-record index is a navigation aid, not a normalized semantic evidence register. This increment is additive and does not overwrite it.

## Integrity checks

Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6 resolves to tree ca0458ba95715779b98728eb9c06a22cd4acc1f1. Recursive source tree was nontruncated, 1097 blobs; immutable register blob 708151990a65855e8093094fe9f07be4ed46020f, 935 rows, 935 unique paths, zero mismatches in path/SHA/size/mode. Register hash at source and current parent agrees; CP68 blob matches 07116eaeca8862778879656c3e490d7abc08dc86. Source coverage remains 935/935 as recorded by CP68; zero new dispositions. This does not independently replay all disposition transitions or validate all semantic findings.

## Scope and method

README, CP01–03 and CP68 read; CP69 synthesis sections and index excerpts inspected. CP01's twelve initially marked CODE_PASS files directly retrieved at pinned source; the ActionRiskLevel dependency also read. Evidence register covers 13 files, 14 local evidence records; findings register has 12 local deductions, including conditional countermodels. Source references join to the immutable register. Evidence ranges are inclusive and may be disjoint; CP01 has no original finding IDs, so use its table labels and cited later findings. Later checkpoint references here identify provenance, not completed independent revalidation of those checkpoints. Source comments are statements to check, not verified runtime facts. No FORMAL results, builds, device runs, external source audits, or binary execution.

## Corrections / qualifications (historical documents unchanged)

- COR01: ConsentPolicy KDoc L9–11 wording is not a general theorem for insertion below SAFE; CM01 distinguishes current predicate from hypothetical enum extension.
- COR02: sole-constructor/producer discipline asserted by ToolInvocation and ToolExecutor KDoc is not enforced by the public ResolvedInvocation data constructor alone; CM07. Actual source-wide call sites remain to be verified.
- COR03: append-only and 1:1 trace wording is not a universal type invariant; INV03 is local, CM08 demonstrates representational limitation. Global protocol remains open.
- COR04: pending invocation detection assumes an appropriate per-index trace lifecycle; CM03 is a representable countermodel without a reachability proof. No defect classification before checking executor/resumption and valid trace invariant.

## Next work

Continue S1 from CP02: read each full checkpoint through CP68, match substantive claims to exact source ranges, consolidate only equivalent statements with preserved provenance, expand dependency links and positive/negative evidence, and validate every register foreign key. Resolve the CP01 transitive obligations in the relevant later groups, especially constructor/call sites, trace well-formedness and persistence, registry/consent binding, and egress. CP69 index categories must not be counted as unique findings or proved results. S1 remains OPEN/PARTIAL; no S2, no AR0.2, no owner acceptance.

## S1b.1 — first semantic packet: execution, model boundary, learning (CP02–04)

Parent de5490d2e5cc5d991e0307d02fd5820c99132bf8; source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; tree ca0458ba95715779b98728eb9c06a22cd4acc1f1. CP68 and register blobs matched parent directory; source-to-parent compare 69 ahead, zero behind, 73 changes all checkpoint or synthesis paths. README, CP68, CP69 sections 1–4 and first/last index excerpts, five synthesis docs and CP02–04 inspected. CP03 full semantic obligations and CP04 remaining mechanisms still pending. New evidence from direct pinned source rereads, not a full reread of every disposition in CP02–04.

Added 34 FACT evidence, 19 STATIC findings, 8 local invariants, 14 witnesses. No EXPERIMENT/FORMAL, no new primary dispositions. S1a IDs retained. S1 and CP02–04 remain partial.

### Corrections/refinements
- COR05 (CP02 F02-05): cut predecessor is Effected/HandedOff, while PreviousStepObserved requires Observed. Original and fresh boundary guards both false absent negative-index observation. Structural referent loss is real, changed truth value not established (CM15).
- COR06 (CP02 F02-01 / AgentExecutor KDoc): ToolInvoked precedes actual invoke, not occurrence certificate. Save barrier belongs to runner, not isolated advance. Actual recovery UI/host gate pending (CM10).
- COR07 (CP03 F03-04 / RouteCommandUseCase L388): localOnly return follows deterministic planning branch; "planner is never consulted" cannot mean all planners. Excludes later model planner on this route, not local planning. No global egress/revocation conclusion.

### Cross-cutting scientific obligation (STATIC, not FORMAL)
Let H be admissible crash histories, P their durable session projection, E(h) effect occurrence. Exact classification from P requires E constant on every P-fiber (CP69 Q02/Q05). CM10 gives a conditional two-history witness violating this premise. Likewise authority needs equivalence of admitted and dispatched effects, not equal ToolId (CM12). Preference observes a summary (target, streak, latest fingerprint), not sequence of context-tagged confirmations; CM21 shows summary cannot certify same-context streak. Related projection limitations, not final architecture or imported theorem. Distinguish possible history from production reachability.

### Continuation
CP02–04 PARTIAL (cross-layer slice). Resume within CP02: remaining test guards/caller protocol, descriptor/permission/inverse/sort contracts, restore/persistence dependencies; then CP03 BridgeModelPlanner/Rendering/transport and remaining router gates; CP04 LearnedForms, alias/resolution/display, tests, record/replay authority and complexity/caps. Cross-check later CP05+ sources as needed. CP01 CM03/CM07 and egress/identity obligations remain open. CP05–68 not consolidated. CP69 full index not reread; no source-wide call-site census, build/tests/device runs, external/binary audit, independent review or proof of production exploitability. S1 PARTIAL; AR0.1 OPEN; no S2 or AR0.2.

## S1b.2 — packet P1: recovery and representation boundaries

Parent cf5dd3ac2548e0c949435f946dfde78353331194; pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; register 708151990a65855e8093094fe9f07be4ed46020f. CP02–04 targeted reread and direct evidence from 19 source paths (including later host dependencies); no new primary dispositions. CP68 and CP69 provenance/matrix reread, not full 958-row appendix. Added 19 FACT evidence, 13 STATIC findings, 7 local invariants and 9 countermodels. No EXPERIMENT or FORMAL. S1 and CP02–04 remain PARTIAL, AR0.1 OPEN.

### Corrections/refinements (historical files unchanged)

- COR08 (CP02 F02-07): Room transaction boundary is now explicitly checked at DAO declaration; it constrains table snapshots, not atomic effect acknowledgement or cursor/consent authorization. Mapper's single result home makes decoded trace internally consistent even for distinct representable original histories (CM24). Not a claim of reachable corruption.
- COR09 (CP02 F02-08): restore tests assert state/event changes and field preservation on a fixture with cursor=1 but no observation or skip. They cannot establish reachable trace lifecycle or storage round trip (CM26).
- COR10 (CP03 F03-05): authored schema in BridgeRequest is not necessarily transmitted; JVM encoder omits it, Android mode selects it. A shared bridge port is not provider/transport semantic equivalence.
- COR11 (CP04 F04-06): declared plan-row cap has concrete JVM enforcement on successful upsert; Android delegates capped DAO, not independently established yet. Distinguish row cap from input, byte and replay cost bounds.

### Scientific synthesis — STATIC, not FORMAL

Let H be the admissible histories, D the durable codec projection, P the authorization projection, M the learned-form projection and W(h) the relevant effect/knowledge query. For any projection X, an exact decoder exists on X(H) iff ker(X|H) subset ker(W|H): necessity by function composition, sufficiency by defining the decoder as the unique W-value in each nonempty fiber. This elementary result is already CP69's factorization, not claimed new. New cross-layer applications are the Room codec's noninjectivity for representable traces (CM24), the one-marker/two-effect history conditional on replay (CM25), and the lexical self-match's failure to guarantee effect preservation (CM31). If admissibility restricts H to one observation per index and all persisted trace results equal the step map, CM24's pair is excluded; proving that restriction inductively under real caller/restore transitions is a separate obligation. Authorization and recovery need binding of effect identity, not merely index/tool identity. Learned self-consistency is weaker than semantic refinement. These applications cannot be combined into a system theorem until H and observational/effect equivalences are specified and independently justified.

Matcher bound: n folded words, m form parts, k slots. At each slot at most n possible endpoints, fixed words have at most one continuation; for each depth the number of prefixes is at most (n+1)^k, so recursive calls at most (m+1)(n+1)^k; the per-frame slot loop contributes up to n further elementary iterations, excluding folding, substring, equality and allocation costs. Thus an upper bound on scan work is O(m*(n+1)^(k+1)) under unit costs, not a tight lower bound. For fixed k polynomial in n; for variable k this upper bound alone does not prove polynomial or nonpolynomial actual worst case. Early exit after two matches does not prevent exhaustive failed searches. Public CommandForm constructor not restricted to learned grammar; for learned form the 64-character key limits k, but no caller input bound or end-to-end time certificate shown.

### Exact continuation

Remain in CP02–04: (1) source-wide ResolvedInvocation constructor and ToolWorker call census including inferred types, all compiled roots and direct world paths; prove or refute inductive reachable trace invariant, review actual restore UI enabling and JVM caller, Room/JVM codec and DAO tests, stale concurrent writes; (2) bridge remaining transport parsing/config/redirect/retry boundaries, route gates and source-wide model/egress calls; (3) LearnedPlanDao capped transaction, learning confirmation and alias/resolution record callers, forgetting/eviction races, tests and morphology/argument binding; (4) outstanding CP02 descriptor, permissions, inverse implementations, sort parsers and test premises. Then CP05–68 in semantic packets. No source-wide census, tests, device run, mechanized proof or external/binary audit in this packet. CP05–68 not consolidated. Do not advance to S2/AR0.2.

## S1b.2 P2 — recovery, compensation and knowledge acquisition

- COR12: console restore prints old goal but does not require an explicit new decision before runner invocation. Android Paused Continue is wired through actual screen and view-model. Distinguish disclosed continuation from freshly authorized continuation (S1-F045).
- COR13: Room and JVM codecs have different trace-result projections; neither common type nor round-trip tests establish equivalence on arbitrary representable states (S1-F046).
- COR14: the successful-launch description of preference learning is accurate for grid callback, not all callers. Card picks are scheduled for recording before plan start; fresh procedural recording follows start, not effect (S1-F055).
- COR15: Room capped transaction now inspected; postcondition holds under stated cap and successful transaction premises. Direct upsert and stale-delete schedules remain outside it (S1-F053, S1-F054).
- COR16: streak continuation across changed candidate sets is explicitly expected by existing recording test. Earlier conditional countermodel concerns the stronger same-set history claim, not an observed failed test (S1-F056).

### Composition obligations
For a history h, distinguish C(h)=confirmation, A(h)=successful start, X(h)=completed effect, and L(h)=stored learning projection. The inspected paths permit L with C but without A (card preference), and L with A but without X (procedural form); neither implication L=>X nor a universal C=>A follows. A knowledge predicate about effect success factors through L iff it is constant on each admissible L-fiber; this requires causal provenance beyond streak/key, not an asserted production impossibility. Analogously, effect identity after compensation must be stable across the interval, or inverse semantics must explicitly account for interference. Local checks of permission, identifier, path, and result are insufficient to establish that stability. No new architecture proposed.

### Exact continuation
CP02–04 still partial: source-wide ResolvedInvocation producer / ToolWorker / external effect census (including inferred types and all compiled roots); prove or refute inductive trace lifecycle under real concurrency, restore, store errors and stale revisions; remaining bridge parser/config/redirect/retry and routing boundaries, model egress census; alias and preference persistence and pruning, confirmation provenance across all callers, test-premise reconciliation. Distinguish representability from admissible reachability. Local checkout unavailable in this session; connector reads pinned individual paths. No tests executed, no runtime exploit demonstrated, no FORMAL result. CP05–68 consolidation pending. Keep S1 PARTIAL and AR0.1 OPEN. Do not enter S2/AR0.2.

## S1b.3 — P1: lifecycle induction, guard, wire and forgetting composition

Parent 5cc4cb2100dbf25e11748a64bccce01695b3259d; source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; register 708151990a65855e8093094fe9f07be4ed46020f. Precheck: both recursive Git trees nontruncated, 1097 original blobs unchanged; 935 unique register rows match path/SHA/size/mode; 73 new checkpoint/synthesis blobs; source-to-parent 72 ahead/0 behind. All five synthesis docs read and cited source paths directly inspected at pinned SHA; CP05 F05-01 is cross-boundary dependency only. Added 22 FACT evidence, 14 STATIC findings, 7 invariants, 9 countermodels. No new primary dispositions, EXPERIMENT or FORMAL.

### Corrections
- COR17: GuardSourceText KDoc L25–29 understates false positives: string literal can count as call; URL string can hide actual code. Filesystem root derivation is not compiler graph (CM41).
- COR18: strict JSON parse is not schema checking; nonobject args become empty, forced-mode function name unchecked by decoder. No accepted bad plan asserted (CM43/CM44).
- COR19: resolution preference retention uses separate calls unlike learned-plan capped transaction; stale count over-eviction and eviction of written row possible (CM49).
- COR20: CM22 now has concrete failure producer and Settings entry paths, conditional on DI and successful deletes; not observed data loss. Empty display not physical deletion.
- COR21: alias save Success may be no-op; caught message is not necessarily category-only despite SaveAliasUseCase KDoc L9–11. No external disclosure asserted.

### Restricted lifecycle proof (STATIC paper induction)

Define T as trace projected to StepSkipped, StepStarted, ToolInvoked, ToolObserved with indices/results, I as INV27. Base: startPlanned initializes c=0, empty T and map. Prepare: non-Running or already pending unchanged; with no pending and c<n, index=position. Failed precondition appends skip(c) and increments c; validation rejection, unresolved/denied consent, binding rejection and end/budget cases leave T,c unchanged; cleared invocation appends start(c), invoke(c,plan[c].toolId), cursor unchanged; the new marker matches the plan by construction. When c=n, prepare ends without a lifecycle event. All lifecycle indices stay in [0,n). Earlier indices resolved exactly once, no observation at c, so actual pending predicate recognizes the new marker. Perform: non-Running/no pending unchanged. Under I and fixed plan the marker resolves at c with matching tool; failed rebind adds observed(c,Failed), map value and increments c; returned worker result (including mapped exception or timeout) adds observed(c,r), map update and increment, terminal event does not alter T. Parent cancellation/no return is outside this relation. Legitimate pause/resume appends only non-lifecycle event; exact restore preserves I by premise. Finite linear induction proves I in this restricted subsystem.

CM03 repeat same-index marker and CM24/CM34 duplicate same-index observations are excluded by I, not by public types or a global reachability result. This does not prove codec injectivity on all states, real restore closure, or reliable trace of physical effects. Real consent/restore/compensation/store error transitions, arbitrary copy, stale revisions and concurrency remain to be checked. Save of prepared snapshot then failed result save is not atomic effect commitment. CM42 has individually I-valid branches but combined physical count two. Global effect-count invariant must quantify over live attempts and durable revisions, not just snapshots. No architecture proposed.

### Composition of information loss and authority (STATIC)

For admissible H and query W:H->Y, projection X:H->D, deterministic g:D->E, ker(X) subset ker(g composed with X) by equality substitution. If W is not constant on X-fibers it cannot factor through g(X) on same H; conversely if W constant on X-fibers and g never merges fibers with different W then W factors through g(X). Independent observation Z can refine partition: ker((X,Z))=ker(X) intersect ker(Z). Re-encoding X cannot refine it. Proven restriction of H (I excludes CM03) differs from acquiring independent evidence; claiming a restriction without closure cannot exclude witness. Elementary application of CP69 factorization, not novelty claim.

CM42 separates branch trace from global effect count; CM44 raw type from decoded text; CM47 stored existence from display; CM22 inventory failure from absence. CM48 separates knowledge key from revision whose invalidity justified deletion; analogously CM12 admission and CM37 compensation distinguish identifier/path from actual referent. Authority justified for one revision does not imply authority over arbitrary later same-key referent. Compositional proof needs stated stability interval or independent evidence at decision/act boundary. No production exploit demonstrated.

### Exact continuation

CP02–04 PARTIAL. Next P2: enumerate compiled roots and audit all ResolvedInvocation producers including copy, constructors, inferred aliases and callable refs; ToolExecutor/ToolWorker/direct ActionExecutor/world call census; actual build source sets, DI and caller serialization. Register has 469 conventional main/commonMain/androidMain/jvmMain .kt candidates (not a compiler-resolved census). Extend I to actual restore/consent/compensation/store error transitions; resolve conditional reachability CM42/CM48/CM22 with binding and scheduling evidence. Complete transport config/redirect/retry/library assumptions, source-wide model/egress calls, alias/preference tests. CP05–68 not consolidated; CP05 F05-01 only cross-reference. Local checkout blocked by DNS; GitHub pinned reads and Git objects available. No tests, build, device run, external library audit or mechanized proof. S1 PARTIAL, AR0.1 OPEN. Do not enter S2/AR0.2.
