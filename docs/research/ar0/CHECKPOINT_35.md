# AR0.1 — checkpoint 35: causal semantics of learning and replay of acquired procedures

## 1. Provenance and scope

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 17ac6ffb558fe18a23fed20eecca2136b1cc8e6d, tree e94e625957b1252d65af7061a71a0fcc821535ab. Branch identical to parent at entry. SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f, 935 inventory rows. CP04 initial TEST_SCAN rows and CP32–34 outstanding queue establish two promotions; both exact source blob SHAs match. No new previously unexamined paths. Earlier totals inherited; no exhaustive independent recertification.

FACT = observed pinned source/assertion; STATIC = deduction with premises; EXPERIMENT = explicitly scoped executed computation on an independent abstraction; HYPOTHESIS = research obligation; no FORMAL result. All executable bodies of LearnedPlanReplayTest and LearnedFormsTest inspected. Revisited LearnedForms, LearnedPlans, LearnedPlan, LearnedPlanUseCases, LearnedPlanFixtures, FakeLearnedPlanStore, AppNameMatcher, TextFolding, RouteCommandUseCase, LauncherCommandSession and selected Room store/evidence code, without recount. CP04, CP14, CP27–28, CP32–34 relationships preserved.

## 2. Reconstructed learning lifecycle

A fresh model proposal is validated and locally bound. RouteCommandUseCase attaches a learnable shape only for eligible fresh readings that needed the interpretation card; the shape is made from pre-binding proposed steps. The card's Run consumes local choices and starts a session; after successful start, procedure evidence is recorded asynchronously. LearnedForms derives a word/slot form and template with Slot, Constant or Ref. RecordLearnedPlanUseCase compares templates and increments or resets streak. A pinned form is eligible for replay at threshold three. DefaultLearnedPlans requires exactly one matching pinned form, fills the template and reruns current BridgeValidator and local binder. Router can start replay without fresh text card when no choice is owed; runtime consent remains separate. A replay is not a new learning observation. This is bounded symbolic procedural memory, not general induction or model retraining.

## 3. Findings

### F35-01 — Repeated confirmation is evidence of repeated acceptance, not procedural correctness

FACT: LearnedPlan.kt:72–79 stores shape, streak, confirmations and timestamp; resolution/Model.kt:6 threshold is three. LearnedPlanUseCases.kt:15–34 reads prior row, increments same-template streak/total or resets streak on changed template. LauncherCommandSession.kt:569–588 records procedure after successful start, whereas choices with tokens are recorded before start; 661–670 writes asynchronously. LearnedPlanFixtures.kt:46–49 directly constructs a row with requested streak and confirmations, bypassing actual recording; LearnedPlanReplayTest.kt:68–88 tests threshold eligibility, not three independent UI confirmations. STATIC: a successful session start need not be execution or goal success (CP33). Repeated identical proposals and confirmations can be correlated and wrong; count is not a probability or universal authorization. Current record signature does not contain a distinct confirmation event ID, effect evidence or authority revision. Outer callers may enforce causal constraints; no demonstrated duplicate production event. Extend R32-B and R33-B/E.

### F35-02 — Generalization changes the scope of what was confirmed

FACT: LearnedForms.kt:74–104 transforms unique whole-token spans of SaidBy arguments into slots, preserves distinct spans and rejects overlaps, slot-only and adjacent slots; match/roundtrip uses original command. LearnedFormsTest.kt:60–66,118–162,184–210,252–272 checks slots, sharing, repeated words, token boundaries, ambiguity and ordering. LearnedPlanReplayTest.kt:68–81 trains one uninstall wording and rebinds to two different invented apps. STATIC: confirmation of a finite set of instantiated operations does not entail correctness for every future substitution, even when unique syntactic decomposition and binding succeed. The form 'сотри …' retains no semantic type restriction of its slot itself beyond the template's later validation/binding. Rebinding correctly to a newly installed app is useful but does not prove the user meant that operation in a new context; runtime risk gate is not an intent theorem. Need admissible substitution domain, context and authority scope. Extend R34-A and R31-D.

### F35-03 — A shared lexical slot is not proof of shared semantic role

FACT: LearnedForms.kt:96,103,163–174 deduplicates exact spans and maps every argument using that span to the same TemplateArg.Slot. LearnedFormsTest.kt:119–136 explicitly expects one slot for two tools, and 252–261 checks numbering independent of argument ordering. STATIC: an identical textual occurrence may participate in distinct semantic roles with different types, preconditions or authority domains. Sharing an index enforces value equality of raw substitution, not equivalence of downstream resolved entities. For cross-tool slots define per-use constraints and the intersection of admissible bindings; reject or request clarification if incompatible. No current invalid shared binding reproduced. Relates R34-C evidence-indexed references and R32-E.

### F35-04 — Morphological matching is a heuristic relation, not an equivalence relation

FACT: LearnedForms.kt:82–92 and 243–261 uses AppNameMatcher.wordsMatch for non-SaidBy values, except WEB_SEARCH/OPEN_URL, and replaces a unique edge match with a slot; an exact match in this branch remains a constant. AppNameMatcher.kt:62–71,145–153 defines prefix/ending thresholds without language-specific semantic evidence. LearnedFormsTest.kt:280–297,324–346 checks morphological slot conversion, ambiguous edge refusal and exact-model constant. EXPERIMENT: independently implemented the ASCII word-pair predicate in JavaScript using the pinned thresholds and both branches; pairs abcde/abcdefg and abcdefg/abcdefghi yielded edge (false), abcde/abcdefghi yielded no match (null). This small counterexample demonstrates nontransitivity of the modeled relation; not Kotlin or linguistic benchmark. STATIC: transitive closure cannot be assumed to preserve meanings. Applying app-name heuristic to non-app/non-text-egress tools changes learned values without a fresh semantic justification. Actual safety depends on the binder and tool policy. Extend R31-D and R34-B.

### F35-05 — Roundtrip verifies decomposition, not preservation of exact data or confirmed action

FACT: LearnedForms.kt:102 compares match(form,command) with spans.map(valueOf), not with original ProposedStep values or a semantic execution relation. 265–267 takes original token substring then trims SLOT_EDGE_PUNCTUATION; LearnedPlan.kt:19 includes '.', '?', quotes and brackets in that set. LearnedFormsTest.kt:185–188 expects terminal exclamation trimmed, 214–232 checks an internal URL path and case preservation. STATIC: for a syntactically valid URL ending in a literal dot in its path, e.g. https://example.invalid/file., the extraction can remove that dot, changing the raw URL relative to the command; the self-match check uses the same trimming function and cannot discriminate this loss. Distinct URL resources may therefore be represented by a common extracted string. This is a source-level example, not a live URL request or reachable execution failure. Lexical wrappers and opaque typed values require different losslessness contracts. The test called 'search or an address' at 304–316 constructs only WEB_SEARCH; OPEN_URL model-constant case is not independently exercised in that body. Extend R34-A/B.

### F35-06 — Persistence compresses causal provenance; replay can reclassify origin

FACT: LearnedPlan.kt:53–65 templates preserve Slot/Constant/Ref, tool IDs and args but not original per-value origin, descriptor revision, user confirmation identity or effect result. LearnedForms.kt:76–92 branches on SaidBy (any principal at this boundary), tool ID exception and edge matching; 163–174 serializes arguments. LearnedPlans.kt:95–103 fills then calls current validator with current command. BridgeValidator.kt:128–131 reclassifies origins using Derivability. LearnedFormsTest.kt:69–82,85–116,305–346 checks constants and references. STATIC: a retained model constant may later be lexically present in a new command and acquire SaidBy classification at replay; this is current lexical attribution, not proof that historical generation provenance disappeared. Nor does pre-binding compilation structurally prohibit arbitrary package-like strings in stored constants; normal caller/descriptions constrain them separately. Persisted form+template is a lossy projection of the causal history. Keep historical origin and current evidence/approval distinguishable; no claim of actual forbidden disclosure. Extend R34-B, R32-B and F34-08.

### F35-07 — Revalidation is valuable, but a current vocabulary does not certify semantic continuity

FACT: LearnedPlans.kt:81–105 reads store, selects one pinned match before any validation, regenerates RawAnswer, filters against current offering and binds to current world. LearnedPlanReplayTest.kt:90–128 tests removed level (row retained), unavailable target after earlier binding, overlapping forms, and failed reads. 132–187 tests needsCard distinctions using synthetic Act instances. LearnedPlanFixtures.kt:59–95 simulates app lookup, not Android/host binding. RouteCommandUseCase.kt:384 puts replay on deterministic NoPlan path before local-only gate; 449–459 attaches fresh lesson only under specific conditions; 655–671 starts replay if plan available without consulting needsCard; 627–635 fresh path does consult it. STATIC: same tool ID and acceptable argument grammar can survive a change of effect interpretation or authority policy; revalidation does not establish compatibility of the original approval scope with new semantics. Conversely two matching forms cause a miss even if one would fail validation or both would produce an equivalent plan: conservative abstention, not completeness. A miss may fall through to fresh model path when policy allows; no claim that local-only reaches model. Replay tests do not execute external tools or establish authority/rebinding semantics. Extend R31-B, R33-B and R34-A.

### F35-08 — Bounded persistent form length does not bound search cost independently of command length

FACT: LearnedPlan.kt:7–13 caps form and constant length at 64 and declared rows at 200. LearnedForms.kt:115–120 requires one assignment, 178–201 recursively enumerates token-aligned slot ends; early termination occurs only after two matches, and the slot loop itself does not break at that threshold. LearnedFormsTest.kt:167–180 tests caps; 199–202 tests two-way ambiguity. EXPERIMENT: independently ran an ASCII single-word-token adaptation of assignmentsOf in JavaScript, with fixed valid grammar a … a … a … z (three slots), inputs n repetitions of a, no z. Counted each entry to walk, including failed cases, exactly as the modeled recursion; n=12:188, 24:1818, 48:16310, 96:138606 visits; zero matches throughout. This demonstrates growth in an explicit reduced model, not Kotlin timing, memory, actual reachable form training, real device or global worst-case theorem. STATIC: the store cap does not remove per-match combinatorial exploration; the code has no local command-length or visit budget in match itself. Investigate bounded dynamic programming counting 0/1/many assignments with unique witness extraction and caller input limits. Extend CP04-F04-05 and R34-E.

### F35-09 — Asynchronous learning and invalidation need causal identity and atomicity

FACT: RecordLearnedPlanUseCase.kt:20–34 separates find and upsert. LauncherCommandSession.kt:661–670 uses applicationScope and ignores noncritical record failure; ForgetLearnedPlanUseCase.kt:43–50 deletes by form. FakeLearnedPlanStore.kt:23–42 has scripted read failure and unbounded state, no transactional history. LearnedPlanStoreImpl.kt:53–69 maps reads and transaction-capped writes; 73–77 deletes unreadable row by form; 101–121 persists projection. STATIC: two concurrent same-form confirmations can both read n and write n+1; a queued old record can write after a forget, or stale unreadable-row cleanup can delete a replacement if an independent writer intervenes. These schedules require concurrent reachability not established here; transaction within upsert alone cannot make separate read/update atomic. Define learning event identity, serialization/linearization, deletion epoch and whether 'forget' means removal now or durable invalidation of earlier queued evidence. Extend F04-04, R32-B, R33-B. No concurrency experiment on Room or observed production loss.

## 4. Engineering candidates

- Local symbolic replay with current offering validation and local rebinding, independent of fresh model inference.
- Conservative rejection of ambiguous segmentation, multiple matching forms and unavailable bindings.
- Token-aligned parameterization, ordered reference preservation, bounded form/constant storage and explicit pin threshold.
- Distinguish historical confirmed procedure, current substituted values, current consent and actual effect observations.
- Reuse of common validator/binder across fresh and learned proposals; shared fake fixtures as unit-test scaffolding, not host assurance.
- Explicit forget operation and fall-through on unreadable store; need causal invalidation contract.
- No decision on reuse, architecture or implementation.

## 5. Scientific obligations

R35-A — Sound generalization of procedural knowledge. Let H={(u_i,p_i,e_i)} be finite confirmed histories, L(H)=(f,t) a learned form/template, M(f,u)=s unique substitution, B(w,t[s]) current binding, I(u,w) admissible intent set. Seek necessary/sufficient conditions for B(w,t[s]) to refine a goal in I(u,w) over an explicit domain D_f. A finite H alone cannot distinguish two intent functions agreeing on H but disagreeing at an unseen u in a sufficiently expressive hypothesis class. This conditional identifiability argument is known in learning theory; contribution candidate is integrating authorization/effect evidence and abstention into a procedural OS calculus. No general theorem proved. Extend R32-B, R34-A.

R35-B — Evidence-conditioned learning algebra. Define a confirmation event c=(id,principal,interpretation digest,choice evidence,policy revision,epoch) and independent execution evidence x. Model record/forget as operations on an event log with deduplication and epoch-aware projection; candidate invariants: same c contributes at most once; a revoked old epoch cannot reconstitute knowledge after forget; acceptance evidence does not imply x or goal success. Differentiate preferences, procedures, declarations and verified learned facts. Examine concurrency and retention semantics; do not prescribe architecture. Extend R33-B/E and R34-B.

R35-C — Semantics-preserving substitution and provenance. Let a slot s have use sites U_s; each site has declared admissibility predicate P_i(v,w), and transformation T_i. Candidate admissible substitutions satisfy all P_i and relevant authority constraints; proof obligation covers semantic refinement of each T_i and role-specific identity. Define lossless lexical projection for opaque values separately from normalization for natural language. Preserve historical generation dependencies and current user evidence as distinct provenance components, with explicit declassification. Extend R34-B/C, R31-D.

R35-D — Resource-bounded recognition with explicit uncertainty. For form f and input u define count C(f,u) of token-aligned matches and recognition output 0/1/many/unknown-budget. Study equivalence of a capped dynamic-programming count to enumeration, including reconstruction of unique span vector and exact original-value semantics. Under resource cut, no proof of uniqueness from first solution alone. Compare established automata, parsing, dynamic programming and selective classification; novelty open. Extend R34-E.

R35-E — Temporal validity and portability of learned knowledge. Define capability contract version r, original approval scope A_0, replay world w and current r'. Characterize compatibility relation r~r' preserving effect meaning, data disclosure, binding and authorization within an explicit domain. Require separate current dispatch witness when approval is insufficient or revoked. Evaluate cross-host normalization, policy drift, stale evidence and changed effect implementations. Integrate R31-B, R33-B/D/E and R34-A/D. No novelty or proof claim.

## 6. Immutable per-file overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/memory/plan/LearnedPlanReplayTest.kt` | `caaa92e16f5b62f8a915e667a324adadffd1eaf1` | CODE_PASS (promotion CP04 TEST_SCAN) | 1–225, all executable bodies, replay validation, rebinding, misses and card criteria |
| `domain/src/jvmTest/kotlin/com/sidr/launcher/domain/memory/plan/LearnedFormsTest.kt` | `d33f6db6b8e3d31a9ac5cb6eba950fbdb8cc7996` | CODE_PASS (promotion CP04 TEST_SCAN) | 1–360, all executable bodies, slot/constant/ref extraction, ambiguity, morphology, resource caps |

585 split lines including terminal empty lines. No recount of revisited files. CODE_PASS signifies source inspection, not test execution or acceptance.

## 7. Accounting

| Category | CP34 | Delta | CP35 |
|---|---:|---:|---:|
| CODE_PASS | 557 | +2 | 559 |
| ARTIFACT_PASS | 6 | 0 | 6 |
| Primary total | 563 | +2 | 565 (60.43%) |
| Partial only | 5 | -2 | 3 (0.32%) |
| Unexamined | 367 | 0 | 367 (39.25%) |
| Total | 935 | 0 | 935 |

Remaining partials: intent/IntentActionResolverTest.kt (1039b2d24030b10be279c67908afb03c0ce6afea), intent/HandleUserCommandUseCaseTest.kt (b591c12e3d77fc0e71554289832aa7f346b353a0), ai/router/RouteCommandUseCaseTest.kt (9b11e60840f951b40a40018937954ea1ff1d0198), relative to domain/src/jvmTest/kotlin/com/sidr/launcher/domain/. Nine findings, five research obligations and two scoped independent computations (not application tests).

## 8. Next and limits

CP36: prioritize IntentActionResolverTest and HandleUserCommandUseCaseTest, using bounded full-body ranges and evidence on direct action, alias/folding and authorization paths. Then large RouteCommandUseCaseTest in explicit increments, with no promotion until all ranges covered. Continue unexamined host adapters and build/tool/resource/binary classification after closing partials. No Kotlin test, build, model call, actual effect, Room concurrency experiment, performance timing, formal proof or comprehensive novelty review. The two JavaScript computations are reproducible abstractions of specified source rules, not executed project code or evidence of runtime failure. All counterexamples requiring caller assumptions or concurrency need reachability review. Stay in current chat for CP36 if context permits, fresh context recommended before large router test. AR0.1 OPEN; no AR0.2 without owner approval.

## 9. Integrity

Add only CHECKPOINT_35.md to exact parent tree. Candidate commit must have one parent and one added file, verified before branch update with expected parent SHA and after publication. Register blob unchanged; source, tests, builds, resources and prior research files untouched. Report actual published SHA externally.
