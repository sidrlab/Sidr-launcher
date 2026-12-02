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

## S1b.3 — P2: bounded producer census and concrete composition

Parent 14b6c45a3cc897a93ee6854790103f18ee034881; source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; source register 708151990a65855e8093094fe9f07be4ed46020f. Evidence additions 24, STATIC findings 10, invariants 7, countermodels 4. No new primary disposition or FORMAL/EXPERIMENT result. CP05 material only cross-boundary dependency, not consolidation.

### Reproducible bounded raw census

Sort SOURCE_REGISTER.tsv paths lexicographically. Select .kt under conventional /src/main/, /src/commonMain/, /src/androidMain/, /src/jvmMain/. Candidate total 469, including baselineprofile and core/testing (not asserting they ship). Domain commonMain subset 162, read at source SHA in nine disjoint 18-file batches [0,162), all blob SHA matched register. Non-domain candidate subset 307; read first 54 in three disjoint 18-file batches [0,54), all matched. Additional individually cited non-domain source reads are not credited toward contiguous coverage. Regex (raw source including comments, not parser): /\\b(?:ResolvedInvocation|ToolExecutor|ToolWorker|ToolFederation|ToolAdapter|ActionExecutor|InvocationValidator|BridgeTransport|ModelPlanner|GenerativeAiEngine|ModelPlanning|toolExecutor|toolWorker)\\b|\\.executor\\b|\\.worker\\b|\\b(?:startActivity|startService|sendBroadcast|HttpClient)\\b/. Domain explicit constructor at InvocationValidator L135; ToolInvocation L35 declaration; AgentExecutor L120 validates, L148/L208 resolves, L249 invokes; Compensation L79 resolves for inverse; RemainderPlanner L71 resolves for literal; StartAgentSessionUseCase L115 validates; ToolFederation L116 dispatches worker; ToolInverses L34 takes resolved input. GenerativeAiEngine and BridgeTransport are distinct ports; BridgeModelPlanner and GenerateReplyUseCase distinct consumers; direct action calls in HandleUserCommandUseCase and ExecuteActionUseCase. These are explicit-token findings, not inferred type-flow or compiler graph. No scan of generated Hilt code, reflection, implicit extension calls, all host API variants or external libraries. Complete remaining 253 non-domain candidates in sorted order before claiming even full conventional lexical coverage. Build-model closure and semantic dispatch closure separate obligations.

### Corrections
- COR22: Android singleton federation/runner and same-object registry/executor wiring are established; do not infer serialization or same snapshot revision (S1-F073).
- COR23: CM42 excludes the same-controller main-confined continue/undo overlap while busy is true, not attach/command/cancel or different controllers. A stronger actual same-ID duplicate-entry witness remains open (S1-F074).
- COR24: CancelAgentSessionUseCase L5 guarantee of next step never starting between transitions does not follow from L7 delete plus runner loop without independent revocation premise. CM50 is conditional, not observed behavior.
- COR25: CM43 Android FORCED_TOOL is nondefault at pinned Android DI, which explicitly selects PROMPT_ONLY. Do not classify as default-path divergence (S1-F079).
- COR26: CM22/S1-F067 now has matched concrete DI and actual navigation destinations. Ordinary init path is source-level conditional reachable given inventory failure, stored rows and successful deletion; no measured device incident (S1-F080).

### Composition obligations

Let A be the live local runner state and D the durable current row. Delete changes D only in the inspected cancellation body. The implication D=absent => no next physical dispatch is not an invariant of the abstract combined transition relation: CM50 supplies a step with A still Running, then save and perform. Proof would require a premise connecting revocation to every live A and to any subsequently accepted save/dispatch; neither uniqueness of injected object nor controller-local busy implies it. Restricted I (INV27) may continue to hold in A throughout CM50, so lifecycle well-formedness is strictly different from authority freshness. Under main-confinement premise INV36, same-controller continue/undo interleavings while busy are excluded; do not extrapolate this to all possible caller histories.

Let Q map a history to session trace, U to recorded launch history, B to worker result. CM51 shows an action may occur outside the agent event vocabulary. CM53 shows successful delegate return need not extend U. CM52 shows B may identify query without package or eventual goal. Thus sound conclusions about target identity, physical acknowledgment, terminal user goal and durable evidence require explicitly different predicates. Even the pair (Q,U) does not generally certify absence of a launch: use a direct launch with disabled usage history versus no launch, restricting comparison to those projections, not all app state. This instantiates S1-F071; no claim all logs or other OS observables coincide. The same separation applies to successful forgetting: a deleted row is distinct from authorization to delete the inspected revision, and absent display from absent physical row. The actual Settings wiring discharges the binding premise of CM22, not the environment or successful-deletion premises.

### Exact continuation

CP02–04 remain PARTIAL. P3: finish non-domain conventional lexical scan indices [54,307); preserve SHA checks and record exceptions; inspect actual source sets/build configuration, inferred receiver/constructor/copy and callable-reference flows, tool implementations and every direct/external dispatch class. Review launcher tap paths, store replacement/CAS and recovery/cancel schedules; distinguish conditional CM42/CM48/CM50 from demonstrated caller reachability. Complete actual model generation/router and transport egress census (default and alternate modes), config/retry/redirect assumptions and tests; review history/alias/preference/learned-plan callers and pruning test premises. Then sequential CP05–68 consolidation in maximal coherent packages. Local checkout unavailable (DNS); connector source reads and Git-object publication only, no build/test/device or mechanized proof. S1 PARTIAL, AR0.1 OPEN. Do not enter S2/AR0.2.

## S1b.4 — P1: complete conventional lexical scan, alternate effects and revision boundaries

Parent 3b8d3f1a935427014e8e0fc085dc2894dfe43662; source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; register 708151990a65855e8093094fe9f07be4ed46020f. Precheck recursive trees nontruncated; 1097/1097 original blob paths, hashes and modes unchanged; 73 added research blobs. Added 10 FACT evidence, 5 STATIC findings, 4 local invariants and 4 conditional countermodels; zero new primary dispositions, FORMAL or EXPERIMENT. CP02–04 remain PARTIAL; CP05–68 not consolidated.

### Completed bounded census

Use prior P2 selection exactly: lexicographic path order, conventional /src/main/, /src/commonMain/, /src/androidMain/, /src/jvmMain/ Kotlin suffix; domain paths start domain/ (162); non-domain 307. Read pinned non-domain indices [54,307) in fourteen disjoint 18-file batches [54,306) and final [306,307). Each returned blob SHA matched SOURCE_REGISTER.tsv; zero missing or mismatched results. First SessionMapper.kt, last SuggestionsRow.kt. Together with P2's recorded prior batches this completes conventional raw lexical coverage 469/469 (162+307). The new scan used the same regex as P2, including comments; results below are all matching files and inclusive matching line numbers, not a list of actual dispatches. All other indices in [54,307) had no match. No compiler, AST, generated-code or external API closure follows.

| Index | Path | Blob SHA | Matching lines |
|---:|---|---|---|
| 57 | consumer/jvm/src/main/kotlin/com/sidr/launcher/consumer/jvm/tool/SandboxToolInverses.kt | d314072bd389ed8627c425dbb01217f2ac7182b5 | 4;16 |
| 59 | consumer/jvm/src/main/kotlin/com/sidr/launcher/consumer/jvm/tool/SandboxToolWorker.kt | 404d9e857527bf7e6e517ade412fcffd0127be6b | 4;7;16-18;24;26-27;42;44;69;84;90;117 |
| 76 | core/testing/src/main/java/com/sidr/launcher/core/testing/FakeActionExecutor.kt | b5f5ef033a465b9790b5878b68ddc5958d87fb01 | 4;8;12 |
| 80 | core/testing/src/main/java/com/sidr/launcher/core/testing/FakeBridgeTransport.kt | e51884f125c698a293a41a619f4d544503e0bc49 | 4;9;11;17 |
| 86 | core/testing/src/main/java/com/sidr/launcher/core/testing/FakeGenerativeAiEngine.kt | 623cb56b49bd693cabfd97515173e35a03d33ea2 | 5;11;22 |
| 92 | core/testing/src/main/java/com/sidr/launcher/core/testing/FakeModelPlanner.kt | 58ba807366101123aae13caa3e50f6ba32beacd4 | 3-4;7;14;23 |
| 108 | core/testing/src/main/java/com/sidr/launcher/core/testing/FakeToolExecutor.kt | 9d959ddda1a245e81b9c457d1edc6a40c4982ae0 | 4-5;12;15;17;19 |
| 158 | data/ai-cloud/src/main/java/com/sidr/launcher/data/aicloud/OpenAiCompatibleBridgeTransport.kt | d076a4ab7385380b4b210fe7eb3e7e6f105503e4 | 7;16;65;73-74;93;98 |
| 159 | data/ai-cloud/src/main/java/com/sidr/launcher/data/aicloud/OpenAiCompatibleGenerativeAiEngine.kt | c5ff313e425bf39a13f7bd9c458a660df3f5c60f | 9;13;42;58;76 |
| 176 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/SystemIntentToolWorker.kt | 429acfaeef02c2c24bce5eec85ff1a3f76ac3c77 | 10;15;20;22;29;34;36;54 |
| 177 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/Tier0IntentToolSource.kt | a3d56c5a51b6a5735b331e321050e5dc1fe1948c | 134;246;478 |
| 178 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/Tier0IntentToolWorker.kt | c426b013f6cd742c7b3fa52a0bddeb28a87d7788 | 13;15;24;48;100;105;108;135;163;165;186;247;267;284;301-302 |
| 179 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/ToolInverseCatalog.kt | f7297d65af5139def83e8b3e1a3af631126c2435 | 6;37 |
| 180 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/ToolMatchPlanner.kt | 4817bdf4d290f255722456dd5451998bda66f60d | 67;285 |
| 181 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/ToolPermissionCatalog.kt | 5372c3f9433fea6e37b53de5c60da20ad88e30c1 | 15;75 |
| 183 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/ToolVocabulary.kt | 7833d26b61d7e892f3ec5e24e0caacff83f7db26 | 190 |
| 186 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/memory/MemoryToolWorker.kt | eb823b9f9cc595a5fd85b586424a73fba3775ccd | 16;19;39;64;66 |
| 189 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/shortcut/ShortcutCatalog.kt | 05823f16154295d5c96fb762ad0dfe3ebf1fe356 | 14;52 |
| 192 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/shortcut/ShortcutToolIds.kt | eefd8a4a0b5d91cebd72a7068243ef4dd5309880 | 17 |
| 193 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/shortcut/ShortcutToolSource.kt | 127b10a03a91628190e6cac8d68afdac6936df66 | 20 |
| 194 | data/repository/src/main/java/com/sidr/launcher/data/repository/agent/shortcut/ShortcutToolWorker.kt | 1ef1d1170cf02987630089272213e0fbb6e6d5f3 | 7;9;49;57;71;73 |
| 196 | data/repository/src/main/java/com/sidr/launcher/data/repository/ai/DefaultGenerativeRouter.kt | ca66a50c5613d411bef028c771fc9e5d366ed7dc | 6;30;36-37;47 |
| 197 | data/repository/src/main/java/com/sidr/launcher/data/repository/ai/StaticFallbackEngine.kt | 8bfe62da400c658187b183ca44db1be169d30311 | 6;17 |
| 232 | data/repository/src/main/java/com/sidr/launcher/data/repository/intent/AndroidActionExecutor.kt | 60f73b11bfab1ce829db37ac81a939aa54e6059b | 9;21;38;59;96;108 |
| 234 | data/repository/src/main/java/com/sidr/launcher/data/repository/intent/UsageRecordingActionExecutor.kt | eaafe1f2534a980d528507655a04677359803998 | 5;13;21;24;28 |
| 259 | feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/AppDrawerViewModel.kt | df3a333961b3a497d5991c37dee8be00da024ec2 | 9;34;44 |
| 265 | feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherAppLaunch.kt | 5efd6114c57f58878ac5c4fff970581685855d5a | 4;40;79 |
| 270 | feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherScreen.kt | 0a47322292156de48529293d5f43236845ee8757 | 140;952 |
| 273 | feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherViewModel.kt | e4bb2b3f48afea44b04d7ab39ee27eedb8285ffa | 40;94;362 |
| 277 | feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/agent/AgentSessionPresentation.kt | 7ed9f5befd03ef63c6e5ca6b1921498d7654e086 | 16;258;385 |
| 287 | feature/permission_education/src/main/java/com/sidr/launcher/feature/permission_education/PermissionEducationScreen.kt | a982b4ec04bd460c07dbd21236763d11fafef734 | 273;282 |
| 303 | feature/settings/src/main/java/com/sidr/launcher/feature/settings/SettingsScreen.kt | 1812a0119332a4dc84ec5ed8be3a4d275fff2029 | 55;302 |

Of these, core/testing hits are fake implementations; app build declares core/testing as testImplementation and baselineprofile separately, not ordinary production implementation (E02-073). Settings and domain/JVM build declarations examined, not evaluated Gradle graph; other module scripts, variant/generated roots and actual compiler type-flow remain open. Raw match does not detect inferred receiver copy, aliases, callable references without target tokens, or arbitrary direct external API forms. No claim of exhaustive effect mediation. AgentSessionPresentation shownArgs resolves a concrete invocation for display and then reads args; this supplements producer/consumer graph without adding an executor call. Drawer tap/IME and permission education direct intent helpers enlarge alternative-effect census; neither is evidence of model bypass.

### Corrections / refinements

- COR27: extend INV34 lexical scope to all conventional candidates (INV41), but no universal type-level constructor restriction. Display layer is an additional resolver consumer.
- COR28: single ToolExecutor mediation cannot be promoted to universal ActionExecutor mediation of Android effects: permission education invokes Context.startActivity directly under its own UI branches (CM54).
- COR29: assistant cloud eligibility is not a stable configuration binding; selection and exchange read separately, and the HTTP exception net starts after config/key/body preparation (CM55/56). Bridge and assistant remain distinct paths.
- COR30: Room replacement is not CAS: successful replacement after deletion can recreate a session. Controller cancel body does not cancel a runner job. CM50 store premise strengthened; the actual scheduling and UI reachability remain open. Corrupt-read cleanup also deletes by ID, not revision (CM57).

### Composition and precise reachability status

CM42: conditional runner schedule remains; same-controller continue/undo exclusion retained. No concrete duplicated same-ID attach or other caller schedule established. CM48: stale-key deletion remains conditional, prior prune/replace bodies retain no revision guard; actual concurrent UI write schedule and external serialization unresolved. CM50: store side confirmed by E02-016/E02-020 (replaceSession upserts after deleting other IDs, no prior-existence check) and cancel controller by E02-075; a live runner can continue in abstract transition relation. Need actual surface availability and coroutine/caller interleaving proof. No production exploit or measured incident asserted. CM57 extends the same decision/act revision issue to corrupt recovery cleanup.

Let D be a durable snapshot projection, R be the revision justifying a decision and A the subsequently acted-on referent. Transactional read/write only constrains individual D snapshots. If key equality does not imply revision equality, a key-only act can affect a different R than the decision. The three cases CM48, CM50 and CM57 require distinguishing stale decision, cancellation/recreation and corrupt-read cleanup, not collapsing them into one observed bug. Similarly select(A) at t1 and exchange(B) at t2 are independent observations unless a common config revision is an invariant. These are STATIC implications and conditional schedules, not novel general theorems or global architectural guarantees.

### Exact continuation

P2: semantic producer/dispatch closure after completed lexical scan: inspect all build scripts and generated/variant assumptions, inferred types/copy/callable references and alternate host APIs (including UI activity-result routes, shortcuts, memory worker and OS services); do not repeat 253-file raw scan. Read concrete caller/visibility and cancellation paths to refine CM42/48/50 and CM57; audit actual restore, consent and stale revision interleavings. Finish transport model egress including assistant request encoding/SSE, config update paths, actual client construction, JVM redirects, retries and tests, distinguish library assumptions from verified source. Finish CP02–04 obligations before CP05–68 semantic packets. Local checkout blocked by DNS; pinned GitHub file reads and Git objects used. No compilation, runtime tests or mechanization; source-wide lexical completion is not full semantic audit. S1 PARTIAL; AR0.1 OPEN. No S2/AR0.2/implementation.
## S1b.5 — P1: concrete paused-card cancellation, stream and configuration boundaries

Parent 35f812d9d1076bbd78ae9b22bf6b3f734f710637; source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; register 708151990a65855e8093094fe9f07be4ed46020f. Precheck: recursive trees nontruncated, original 1097/1097 blob paths/hash/mode equal, 73 added research blobs. Added 14 FACT evidence, 6 STATIC findings, 5 invariants, 3 countermodels. No new primary disposition or FORMAL/EXPERIMENT status. CP02–04 PARTIAL; CP05–68 not consolidated.

### Build declaration review (bounded)

Read all 21 pinned paths ending .gradle.kts or libs.versions.toml from recursive tree, checking each returned SHA. The declared scripts expose KMP androidTarget/jvm and sourceSets in domain, JavaExec main classpath in consumer/jvm, app buildTypes and kapt, data/repository sourceSets configuring schema assets plus KSP Room and kapt Hilt, feature launcher/assistant/settings/prayer/permission_education kapt, and Ktor version 3.0.1 in gradle/libs.versions.toml. No additional source root detected by sourceSet/srcDir/generated/variant/buildTypes/productFlavors token review except these declared configurations and guard include patterns. This is not Gradle evaluation or proof of generated-source absence; inspect generated bindings and actual compiler-resolved symbols before claiming semantic closure. No repeated conventional Kotlin lexical census. ToolInvocation.kt L35 (638976559ea2cc8b192d7d29c6c9b5991a59908e) is public data class; Kotlin constructor/copy and read-only Map interface alone cannot prove validator-origin or deep immutable args. Earlier explicit-token producer result unchanged. No actual implicit copy producer certified or excluded in this pass.

### Composition refinement

CM50 now has a concrete conditional surface route: on restored Paused deterministic same-ID plan (already acted or pending, with remaining work), Continue invokes controller resume on viewModelScope. Resume uses paused.resumed() on the branch that does not replan or return a remainder. This copy preserves ID. While resume/runner suspends, displayed _session is still the old Paused card; its secondary dismiss invokes ViewModel.dismissAgentSession -> cancel() without busy guard. Let runner complete a nonterminal step, save its successor, then suspend at a later prepare/save boundary. If user dismiss is delivered and delete succeeds before the next prepared save is accepted, runner can recreate the row and perform next step, provided live scope and no independent cancellation/serialization. Alternatively delete before the pending save commits suffices for the store recreation subclaim; physical order still requires schedule. Running card itself does not offer dismiss, and AwaitingConsent uses deny, so do not generalize this path. Same-controller continue/undo exclusion survives. No measured trace; actual lifecycle/button delivery and feasible scheduling with concrete worker/Room dispatchers remain assumptions. CM42 same-ID double attach remains conditional, not shown by independent scopes. CM57 corrupt-row read/replacement/delete requires a reachable corrupt row and overlapping same-ID writer; no stronger evidence here.

CM48: AliasesContent loading branch has no Add form, so the initial prune and a new save from that freshly rendered form do not overlap under ordinary rendering. Separate jobs alone do not prove this UI witness. Existing queued save, retry, alternate writer or stale callback need independent reachability evidence. Explicit forget captures display model and sends stableId, strengthening decision/act revision obligation without demonstrating a replacement interleaving. No blanket serialization claimed.

### Transport

Assistant SSE projection has no requirement of DONE or recognized terminal metadata before default COMPLETE on clean EOF; line deadlines do not establish time to meaningful token or total stream duration. Distinguish normal EOF, exceptional termination and actual remote completion. Application-level retry uses fixed offer and original command but config is separately read for ceiling and each ask; a change can redirect the second application request to another configured endpoint without a common revision binding. This is different from HTTP redirect. Android client constructors lack explicit redirect/retry policies; JVM builder lacks explicit redirect policy (comment claims JDK default NEVER, library contract not independently audited here). No claim that either client follows a particular redirect or retries POST. Ktor catalog is declared version only; MockEngine test source not runtime evidence of production client. Assistant request DTO maps user/assistant roles and supplied system/limits, no full source-wide egress closure. No external library audit or network measurement.

### Corrections
- COR31: CM50 is now source-level conditional UI reachable on the stated paused same-ID continuation route; not a general Running-card cancel affordance or observed incident (S1-F087).
- COR32: pending command cancellation differs from cancellation of scope-launched attach runner (S1-F088); no same-ID double entry established.
- COR33: Completed(COMPLETE) and token deadline must not be read as explicit provider completion or meaningful-token bound (S1-F089).
- COR34: fixed bridge request does not imply fixed configured endpoint across asks (S1-F090).
- COR35: fresh alias loading form exclusion narrows CM48, not an external serialization proof (S1-F092).

### Exact continuation

Finish semantic producer/copy/alias/callable-reference and alternative external API closure (workers, actual compiled/generated roots); analyze concrete CM42 double-entry, CM57 corrupt-load reachability, CM48 competing writers and CM50 resumed runner dispatch/Room/UI scheduling; inspect actual provider configuration UI, secret edits, assistant prompt caller, all alternate network egress including model downloads, actual library redirect/retry behavior and tests. Complete CP02–04 before CP05–68 maximal coherent packages. DNS prevents local checkout; no compiler, Gradle evaluation, runtime tests, experiments or mechanization. S1 PARTIAL, AR0.1 OPEN. No S2/AR0.2/implementation.
