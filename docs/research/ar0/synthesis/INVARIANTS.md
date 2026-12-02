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

## S1b.2 — recovery, bridge and procedural learning (partial)

- INV14 (E02-020,021): under Room transaction semantics, load reads row/steps/trace in one transaction, replace removes other session IDs and replaces children within one transaction; mapper rejects empty plans and missing observation for ToolObserved. No global trace well-formedness, effect transaction, or lease theorem.
- INV15 (E02-022,025; E01-004; E02-013): Android restore does not directly dispatch; pending nonterminal snapshot gets Paused (or already Paused is shown). For stable plan, serialized local runner, pending marker survives pause/resume and prepare does not append another before perform. This is marker uniqueness for that transition, not effect uniqueness or a full inductive reachability theorem.
- INV16 (E02-026,028,029): nonterminal or cut-call snapshot excludes undo review; constructed nonempty inverse plan must pass startPlanned. This is local gate reuse, not inverse correctness or complete authority mediation.
- INV17 (E03-008,009): at most two explicit ask calls on an ordinary plan invocation; same offering feeds rendering and validator, retry note depends on closed error class and merges unknown/not offered. Registry and transport configuration may vary independently; no global noninterference.
- INV18 (E04-009): learn success implies nonempty fixed-word skeleton, nonadjacent slots, nonoverlapping whole-token spans, capped form key and self-match returning extracted texts. The self-match criterion is lexical, not semantic, and public forms need not satisfy it.
- INV19 (E04-012): after successful JVM upsert the written list has at most 200 rows including newly written row, provided capped finishes and write succeeds. No byte, read-time, durability or concurrent record increment bound.
- INV20 (E04-013): only NeedsConfirmation enters this preference path; missing launch descriptor gives CONFIRM; auto decision yields directive and reordered fallback. No execution result or authentication assertion.

## S1b.2 — P2: cross-host recovery, effect contracts, learning provenance

- INV21 (E02-030; E02-031; E02-032; E02-033; E02-022; E02-025): Android Paused branch wires explicit Continue to session controller. Console restores stored goal, emits paused presentation and passes resumed snapshot into runner before a new consent question. This is a static distinction in entry protocols; no equivalence or universal reachability claim.
- INV22 (E02-037; E02-038; E02-005): on the Tier0 worker path a missing catalog row or false required permission query prevents dispatch on that invocation. Successful query is not a durable authorization lease.
- INV23 (E02-040; E02-041; E02-037): deterministic parser success constrains duration seconds to [1,35996400] and clock pair to [0,23]×[0,59]. Resolver retains text, worker reparses; no timezone/date or host-effect theorem.
- INV24 (E04-014; E04-011): assuming successful Room transaction, cap>=1 and unique form key, count after capped upsert is <=cap; written row is excluded from eviction. No bound on all writers, bytes, or concurrent increments.
- INV25 (E04-015; E04-016; E04-017; E02-033): recorded preference requires matching token and membership; grid callback adds success premise, card path instead adds accepted pick/interpretation premise. Fresh learned form requires successful start, not completed execution.
- INV26 (E04-018; E04-019): the tested policy's fingerprint comparison uses current candidates and last recorded fingerprint. The tested update permits streak continuation across changed candidates. No same-context historical streak theorem.

## S1b.3 — P1

- INV27 (E02-046; E02-047; E02-049): restricted serial trace lifecycle I. Fixed n-step index=position plan, cursor c in [0,n]; each i<c has exactly one StepSkipped or exactly one StepStarted, ToolInvoked and ToolObserved in order, with observation map exactly agreeing on observed indices. Every lifecycle index belongs to [0,n), every ToolInvoked tool ID equals the fixed plan step ID at that index. No lifecycle events above c; if c<n, at c at most one start/invoke pair in that order, no observation or skip; if c=n there is no pending pair. Assume stable snapshots, linear successors, normal returned start/prepare/perform, legitimate pause/resume, exact restore if included. Proof below in LIMITATIONS. No global concurrency, arbitrary copy, replan, storage-error or physical effect claim.
- INV28 (E02-050; E03-012): routeAction invokes ActionExecutor only in four listed executable cases; other cases return outcomes. Model-path guard is lexical, not semantic information-flow analysis.
- INV29 (E03-013; E03-014): for identical extracted carrier text and JSON library semantics, inspected parseAnswer/stepOf/argValue/referenceOf/unfenced transforms agree on RawAnswer or null; parsed ref has exact two named fields, integer step, string key. No validity of index or envelope equivalence.
- INV30 (E03-015; E03-016): exchange rejects missing required config/key or initial non-HTTPS prefix before post/send. No final destination, retry, cancellation or credential-lifetime theorem.
- INV31 (E04-025; E04-026; E04-024; E04-004; E04-005): ordinary Settings observe setup calls best-effort prune before list collection; retry re-enters flow. View entry is not explicit delete authorization.
- INV32 (E04-027; E04-028; E04-029): with positive cap C, successful upsert/count/eviction, no interference and Room semantics, post-upsert count N yields final min(N,C). No spanning transaction or guarantee newly written row retained.
- INV33 (E04-031; E04-021; E04-024): ordinary alias fallback returns AutoLaunch only for Outcome Unknown with normalized App alias and current sampled package membership; otherwise preserves original result. Directive not effect certificate.

## S1b.3 P2 — concrete composition and bounded census

- INV34 (E02-051; E02-052; E02-053): within the exact 162-file domain commonMain raw lexical scan, explicit ResolvedInvocation constructor site found only at InvocationValidator.resolve, excluding type declaration. Resolve success fixes the ID and maps supplied argument sources; no exclusivity beyond scanned explicit syntax or authorization implication.
- INV35 (E02-054; E02-055; E02-056): each inspected Android DI/JVM harness construction obtains registry and executor from one federation object. Its snapshots are recomputed; per-call first adapter rule is not cross-call revision equality.
- INV36 (E02-057; E02-058): with main-confined entry to one controller, busy set synchronously before launching continue/undo blocks a second such entry until finally clears it. Does not include attach, consent, cancel, other controllers or processes.
- INV37 (E02-062; E02-063; E02-064; E02-065; E02-067): under pinned provider wiring, both direct FastPath and four in-app tool routes that execute an action use the decorated Android ActionExecutor. Distinct upstream gates remain distinct; no universal external-effect census.
- INV38 (E02-066): a recording attempt in the decorator follows a returned successful LaunchAppAction and enabled flag; no guarantee of durable record or returned success on post-delegate cancellation.
- INV39 (E03-017): pinned default Android provider chooses PROMPT_ONLY; CM43 requires a nondefault mode or alternate construction.
- INV40 (E04-032–037; E04-025; E04-026): default navigation screens obtain the concrete pruning ViewModels with matching injected inventory and persistence ports; ordinary initialization reaches the prune-before-display path subject to coroutine and repository completion.

## S1b.4 P1 — lexical closure and additional local boundaries

- INV41 (E02-051; E02-068; E02-071–074): for the declared 469-file raw scan and exact regex, no additional explicit ResolvedInvocation constructor found outside InvocationValidator.resolve; shownArgs uses a resolver-produced value for display. This is not a compiler/type-flow result and does not exclude implicit copy or generated paths.
- INV42 (E02-069; E02-070): drawer launch entries construct LaunchAppAction directly; permission education helpers call Context.startActivity without a ToolExecutor or ActionExecutor invocation in the body. UI branch guards are distinct from agent consent.
- INV43 (E03-018; E03-019): on ordinary collection, router chooses one engine and emits its flow; selected cloud engine reads configuration again before posting. Selection, actual egress and successful generation are separate events.
- INV44 (E02-016; E02-020; E02-075): successful Room replaceSession is a transactional replacement, not a revision compare-and-swap. Cancel controller clears UI after its store call but does not cancel a runner job in that body.
## S1b.5 P1 — UI, jobs and stream boundaries

- INV45 (E02-076–081): on the same-ID resume branch, Continue starts work without replacing the displayed paused snapshot before return; Paused supplies both Continue and dismiss, and cancel has no busy guard in the inspected controller. Running card's own branch supplies neither. Conditional on ordinary callback delivery, not a device trace.
- INV46 (E02-057; E02-078; E02-079): cancellation of command pending Job is not cancellation of its separately scope-launched attach sibling; ViewModel lifetime remains a common external premise.
- INV47 (E03-021): stream success classification depends on last recognized stop metadata and sticky refusal, not presence of DONE; ordinary EOF and DONE both terminate, per-line deadline resets even on ignored lines.
- INV48 (E03-008; E03-022–024): request offering and retry fields are fixed within planner attempt except retry note; Android config is read independently on ceiling selection and each exchange; JVM fields are fixed per transport instance. No final wire destination theorem.
- INV49 (E04-025; E04-038): fresh loading/error branch renders no Add form; normal initial prune precedes list/form data emission. Forget callback passes stable ID of captured displayed alias, not a revision token.


## S1b.6 P1 — source-level composition
- INV50 (E02-082–085): concrete resolver allocates a fresh mutable map and binds strings; the concrete perform path captures that resolved value. Public type and shallow-copy semantics do not certify provenance or deep immutability. No alternate actual caller established.
- INV51 (E02-084–088; E02-020; E02-075–081): successful prepared save precedes dispatch; cancel deletes by ID but has no runner token. Individual Room operation boundaries are not a shared execution/revocation boundary.
- INV52 (E03-027–033): provider form has a concrete navigation and save path; nonblank key is written before config and blank key skips write. No common revision transaction across the two stores.
- INV53 (E03-033): secret cleanup acts by preference key, not by expected encoded value; successful individual edits do not bind the cleanup to its read revision.
- INV54 (E03-034–036; E03-021): assistant constructs one verbatim user message, then projects Completed to Done; the local cancellation action and terminal UI status do not establish remote completion or remote abort.


## S1b.6 P2 — dependency contract and egress scope
- INV55 (E03-020; E03-025; E03-047–049; EXT03-01–05; EXT03-07): on the inspected declared version path, Ktor implicit redirect excludes POST and engine-level redirects are disabled; JDK17 default policy is NEVER. Conditional on actual resolved artifact and unchanged client configuration.
- INV56 (E03-022; E03-025; E03-047–048; EXT03-02; EXT03-04; EXT03-06–08): application asks, send-pipeline executions, physical transmissions and remote processing are distinct counts; cancellation of a wait does not certify remote abort.
- INV57 (E03-049; EXT03-05; EXT03-09): parser consumes single data lines, not generic assembled SSE events; clean EOF defaults COMPLETE without requiring provider terminal evidence.
- INV58 (E03-037–038; E03-045–046): local network policy does not establish policy or actual behavior of recipient of external intent.
- INV59 (E03-039–041): executable teacher-training main exits; future downloader document not runtime implementation proof.
- INV60 (E03-039; E03-042–044; E03-050): development acquisition and measurement entry points require their own scope and provenance; runtime request analysis is not a repository-wide no-network theorem.


## S1b.7 P1 — semantic/test boundary and memory revision
- INV61 (E02-089–090): first-adapter precedence is a local derivation property; uniqueness of ID within a winning adapter and cross-call stable revision require additional premises.
- INV62 (E02-057; E02-075; E02-091): busy gate and test scheduler premises are operation-specific, not a global same-ID lease or revocation protocol.
- INV63 (E02-087; E02-092–093): coherent transactional read does not imply mapper-valid snapshot; cleanup by ID is not conditional on row revision.
- INV64 (E02-094–095; E03-046; E04-040): tool metadata and returned acknowledgment do not identify recipient completion; local memory writes may persist despite TRANSIENT classification.
- INV65 (E04-039–040; E04-021–022; E04-005; E04-032; E04-034; E02-055): declared memory adapter and Settings prune share store binding; no transaction couples sampled target and key deletion across these routes.
- INV66 (E04-039; E04-021–022; E04-030; E02-042): inverse is reconstructed from key and previous target, not expected current value or revision; no atomic read/write/inverse contract.
- INV67 (E04-042–044; E04-015–017): confirmation, record invocation, successful start, actual effect and pinned replay are distinct events; fixture record count is not a causal event certificate.

## S1b.8 P1 — host effects, local execution and morphology
- INV68 (E02-096–100): permission declaration, sampled grant, delivery and scheduling submission are distinct.
- INV69 (E02-101–103; E03-056): worker success is not a durable cleanup/refresh postcondition; gate samples are not revocation.
- INV70 (E03-051): speech fallback is an explicit host boundary; offline preference is not a recipient execution certificate.
- INV71 (E03-052–056): active-network validation, callbacks, host reads and ranking are different observations.
- INV72 (E03-057): measurement has distinct configuration/corpus; dry-run exits before live client construction.
- INV73 (E02-001–003; E02-011; E02-025; E02-104; E01-004): isolated coherent prepare/perform fragment has conditional cursor/trace progression, not closed production transition system.
- INV74 (E04-045; E04-009; E04-049): non-null matcher is not an equivalence relation; self-match constrains extracted slots.
- INV75 (E04-006; E04-009; E04-046–048; E03-002): replay revalidates and rebinds text; origin and target can change even with stable inventory.
- INV76 (E04-007; E04-015; E04-042–043; E04-046): text-derived origin, record count, start and completed effect are distinct provenance layers.

## S1b.9 P1 — host revisions, lifecycle epochs and teaching admission
- INV77 (E02-105–111; E02-095): declared shortcut host query, observed catalog, registry offering and dispatched launcher call are separate stages; none carries an end-to-end host lease.
- INV78 (E02-106; E02-108; E02-112–113): volatile publication orders assignments, not sample revisions; sequential fake test assertions cannot establish freshness under overlap.
- INV79 (E02-107–109; E02-117): one-shot startup flag records attempted start rather than successful registration; HOME result handling is not a refresh contract.
- INV80 (E04-024; E04-033; E04-054): row-level inventory is a projection of activities, not a unique package set; exact singleton choice depends on projected multiplicity.
- INV81 (E02-114–116; E02-102): cached profile, remembered UI flag and live capability samples do not share a revision.
- INV82 (E02-118; E02-070; E02-096; E02-117): historical permission UI status, current sampled grant and delegated picker/settings/role completion are different propositions.
- INV83 (E02-017; E02-006; E02-013; E02-026; E02-003; E02-022; E01-004; E02-104): conditional lifecycle induction is per immutable plan epoch; exact recovery and authorized same-epoch consent are premises, not consequences of the actual persistence protocol.
- INV84 (E03-003; E02-009; E02-013; E02-017): suffix of a pure proposed-conversion plan preserves None guards and contiguous indices, conditional on successful reference transformation; no claim of semantic equivalence.
- INV85 (E04-050–055; E02-062; E03-005): original CM72 single launch command is captured by declared deterministic route under its readable stable-inventory premises.
- INV86 (E04-047; E03-003; E04-006; E04-055; E04-015): single exact app-only model step without choice or other outbound model text cannot produce a teaching lesson through the inspected fresh-card gate.

## S1b.9 P2
- INV87 (E04-050; E04-056; E04-057; E04-073–075): CM77 compound launch remainder fails whole-name binding and loses confidence before yield; original CM72 single-input exclusion remains intact.
- INV88 (E04-058–062; E04-055): conditional default 2b miss leaves the replay branch reachable, without a claimed target.
- INV89 (E04-063–070; E03-001; E03-003; E04-009): a separate external model-text step can supply the required teaching card while an exact app mention supplies a morphology slot; prompt instructions alone do not exclude this response.
- INV90 (E04-003; E04-006–009; E04-047–048; E04-072): pinning counts successful records of a template, not an equality proof of old and new app bindings; same command and inventory can select another target under CM77.
- INV91 (E02-003; E02-005; E02-050; E02-065; E02-067; E04-054): pinned launch request resolves current inventory by package, and normal host return is not an external effect receipt.
- INV92 (E04-071; E04-042–044; E04-049): test fixtures support their local assertions only; direct pin and scripted binding do not establish production acquisition or replay semantic equivalence.

## S1b.10 P1
- INV93 (E04-076–078): key/parse preserves canonical token parts without embedded spaces or marker-as-word, not all public forms; nonempty decoded template is not validated replay.
- INV94 (E04-078; E04-079): cap and equal-priority victim equivalence are separate properties; only Android includes explicit form tie-break.
- INV95 (E04-076; E04-078; E04-009): row and learning length caps do not imply pre-decode byte/time or lifetime path-gate bounds; JVM blank file reads empty.
- INV96 (E04-080): lexical temp cleanup scope exceeds set of files proved owned by this store; path-local mutex is not filesystem ownership.
- INV97 (E04-077–079; E04-081–082; E04-007): canonical single-row sequential successful writes in CM77 are compatible with inspected codecs/caps; tests do not authenticate confirmation history.

## S1b.11 P1
- INV98 (E04-083–085; E04-090): serialized Run consumes its card lesson once; successful start and recorded shape are distinct from executed effect, risk consent and authenticated event identity.
- INV99 (E04-091–093; E04-006): ordinary successful bound fresh console ask under the fixed sandbox graph has no interpretation-card teaching route; replay does not teach.
- INV100 (E04-086–090; E04-098): both ordinary Android forget surfaces select a form key, not a persisted row revision. Mark equality protects only UI update.
- INV101 (E04-083; E04-090; E04-011/012): successful individual store operations do not make record and forget atomic as a pair; delete need not suppress already scheduled records.
- INV102 (E04-088; E04-094–097): display SAFE is a rendering placeholder; callback and serial deletion tests do not certify runtime authorization or revision-scoped forgetting.
- INV103 (E04-083–085; E04-090; E04-097; E04-072): declared Android Run path is compatible with CM77's three successful starts; actual provider response, execution and scheduling remain premises.

## S1b.11 P2
- INV104 (E04-099–104; E04-107/108): seven Android and two JVM default argument-sort rows form a finite declared graph; registered APP adapter is not called by the two Android named binding routes, and cannot preserve irreversible flags by projection alone.
- INV105 (E04-103–105; E04-119/120): absent/unsorted literals and admitted references are distinct from resolved literals; NoPlan and unavailable outcomes have different routing implications.
- INV106 (E04-102/104/105; E04-111; E04-002): app source origin, candidate class, durability and launch-only preference jointly decide whether a package binds or pick is owed; head membership is not event provenance.
- INV107 (E04-104–106; E02-040/041): fresh numeric classification and remainder classification differ; current timer/alarm request carries parsed numeric extras, not original duration/time words. No host effect theorem.
- INV108 (E04-107/108; E04-119/120; E02-044): sandbox FILE name resolution, reference evaluation and kept path checks are separate from stable file identity or complete recipient execution.
- INV109 (E04-102/104/105; E04-111/121): CM77 uses the unchanged exact-label and unsorted-query branches; ambiguity, alias or inventory revision requires a new case, not universal preservation.
- INV110 (E04-109–118): named sort test assertions support their local fixture contracts; not generated graph or executed integration evidence.

## S1b.11 P3
- INV111 (E02-119–122): conditional consent write excludes a second write on the same unchanged null cell, not a new session or revision across the later read; neither concrete predicate checks cursor.
- INV112 (E02-122/123): failed persistence/delete and visible transitions must be modeled separately; caller forwards route/remainder after delete returns even on Failure.
- INV113 (E02-124–126; E02-128): inverse catalog coverage is a finite classification theorem for declared IDs, not effect reversibility or current registry availability.
- INV114 (E02-122/123/126–128): source-level lifecycle case partition and fixture assertions do not establish global live-attempt uniqueness or observed effects.

## S1b.12 P1
- INV115 (E02-129/130; S1-F159): same normalized JVM session path and per-operation serialization do not entail an exclusive live runner; a whole-attempt lease is a distinct premise.
- INV116 (E02-131; E02-089/111; E04-065/040/092): a finite declared source-family partition distinguishes fixed/cached membership from permission and catalog samples; no cross-call revision is encoded by federation identity.
- INV117 (E03-051/058–060; E02-129): distinguish speech acquisition, final-text routing, and independently configured JVM transport; a gate on one stage is not a proof for the other stages.
