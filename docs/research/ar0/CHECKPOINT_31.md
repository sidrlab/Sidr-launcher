# AR0.1 — checkpoint 31: capability disclosure, permission assurance and model-boundary evidence

## 1. Status and provenance

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 328eb62382ae5162815fa9f606a51036487beec8, tree bd9bfcd88e2b637ebf0a2ce3a69fe8829f83d342. Branch SidrOS and immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f verified at entry. Thirteen new executable/text source passes, no status promotion. Candidate ledger names checked across CP01–30 in three batches; no prior overlay rows for the thirteen files. CP01's initial domain files do not include them. Revisited permission checker/catalog/source, bridge offering/planner and inverse catalog at pinned SHA, no recount. FACT = pinned source observation; STATIC = inference; HYPOTHESIS = research obligation. No tests, external calls, device execution or formal proofs.

## 2. Reconstructed architecture

PermissionPresence queries process grants, Tier0IntentToolSource dynamically filters descriptors, worker rechecks before dispatch. BridgeFilter derives model offering from live registry levels and descriptions; BridgeModelPlanner constructs one offering per attempt sequence, reuses serialized schema/system for retry and passes offering plus current registry to validator. Protective tests combine manifest text scanning, hand-authored permission/action mappings, registry census, frozen IDs, simulated HTTP captures, reflection and real factory methods over fake local data. Separate evidence is necessary for capability existence, disclosure eligibility, current OS authority, user consent, executable binding, actual effect and goal satisfaction.

## 3. Findings

### F31-01 — Permission-manifest checks are scoped to a textual model
FACT: ToolPermissionManifestGuardTest.kt:101–154 declares an action-to-permissions map; 161–208 derives selected Kotlin roots and detects exact Intent( shapes only in files matching : ToolWorker; 217–224 extracts uses-permission tags and android:name with regex, excluding exact tools:node="remove". 232–319 verifies known INTERNET entry, expected worker list, count of recognized action expressions and presence of mapped permission names.
STATIC: useful independent mapping and nonvacuity controls, but not a merged manifest or installed-package check. XML comments, merge variants, attribute formatting and delegated intent construction are not modeled by this extraction. A comment containing an otherwise valid uses-permission tag can contribute a false-positive name under the regex. No such defect is asserted in the current manifest. A declared permission is not a granted permission or an observed effect. Actual requirements across OS versions/roles/responders need separately pinned evidence.

### F31-02 — Capability census and effective authority are different
FACT: ToolRegistryPermissionGuardTest.kt:73–85 grants everything and reads production catalog; 142–189 manually constructs four adapters using NoopWorker and one simulated shortcut, asserts nonempty shortcut tier. 201–233 tests rows and manifest declarations; 269–326 checks required authored IDs are included. ToolPermissionCatalogTest.kt:14–38 asserts unknown ID null, explicitly empty row and known alarm permission. ContextPermissionPresenceTest.kt:30–59 sets granted/denied state with Robolectric and Config.NONE. Actual catalog:60–62 distinguishes missing row from empty list; ContextPermissionPresence:34–35 reads checkSelfPermission. Tier0IntentToolSource:469–481 filters on current permission observations; worker:176–177 checks again.
STATIC: test graph shows structural coverage under assumed grants, not runtime availability, generated DI, actual role or host refusal semantics. Nonempty shortcut fixture does not establish HOME authority. Revocation after precheck and before dispatch remains a separate temporal contract. Distinguish explicit empty permission row from unknown mapping; neither establishes unrestricted user authorization.

### F31-03 — The frozen vocabulary and current offered capabilities are distinct sets
FACT: BridgeOfferingGuardTest.kt:18–35 uses ProductionGraph.federation, exact equality to nineteen IDs, no duplicates, nonvacuous shortcut/memory registration and exclusion. OfferedToolIdsFreezeGuardTest.kt:23–32 separately asserts FROZEN minus offered is empty, not reverse inclusion. ProductionGraph grants everything (CP30). BridgeOffering.kt:42–56 filters live registry by level and presence of descriptions; Tier0 source filters by permission. BridgeModelPlanner.kt:44–64 constructs offering per plan attempt sequence and reuses first request for retry.
STATIC: fixed vocabulary test and exact-set guard complement each other in controlled graph; neither guarantees all nineteen are offered on every device. Let F be stable authored vocabulary and O(w) effective offering; O(w) subset of F is the appropriate candidate invariant only after defining supported host/profile and description eligibility. A missing ID due to revoked permission need not violate the frozen identifier contract. A changing offering during retry creates separate freshness/validation obligations; no failure reproduced.

### F31-04 — Capability disclosure itself can encode private system state
FACT: BridgeOffering.kt:49–56, BridgeModelPlanner.kt:45–54 and Tier0IntentToolSource.kt:469–474 connect permission-filtered registry to system/schema sent to transport. ToolPermissionCatalog.kt:71,73,80 associates alarm/timer and uninstall with grant requirements. Existing payload guard allows authored tool schema (BridgePayloadGuardTest.kt:434–444).
STATIC: take two hypothetical states with the same command and authored descriptors but different SET_ALARM grant, holding other inputs fixed. If the alarm/timer tools otherwise qualify, their offering membership differs and the model-facing schema can distinguish the states. This is a conditional information-flow channel derived from actual code, not a detected leak, forbidden disclosure or executed experiment. Policy may intentionally permit the availability projection; specify that declassification explicitly and examine indirect dependencies. Freezing IDs is not freezing disclosures. Extends CP24, CP26, CP29-E.

### F31-05 — Body sentinel tests are stronger than a lexical policy declaration, weaker than universal privacy
FACT: BridgePayloadGuardTest.kt:159–240 plants synthetic dynamic/app/alias/choice/plan sentinels and four commands. 242–269 MockEngine captures TextContent and returns rejected then accepted synthetic responses; 277–341 calls actual factory/bridge/binder implementations over fake stores. 358–371 enumerates transport modes; 448–471 scans raw body substrings, verifies retry note and message count. 482–501 checks OpenRouter reasoning field delta under mock transport. 556–589 asserts selected local binding outcomes, learned read count, captured body count and exact user-command object.
STATIC: nonvacuity is substantive: fixtures are not simply absent and local resolution is exercised in the modeled graph. But finite sentinel absence does not exclude transformed/encoded data, derived predicates, control-flow/timing/count disclosures, headers, URL/logging or other transport paths. Prayer/calendar/usage sentinel names are not actual injected sources in this fixture. No real provider request made; no current leak inferred.

### F31-06 — Shared rendering oracle and direct signature reflection delimit evidence
FACT: BridgePayloadGuardTest.kt:388–432 blanks literals using current offering descriptions and verifies selected layout; 506–552 compares actual body system/schema to BridgeRendering of same offering and scans fixed text after blanking authored literals. Only PROMPT_ONLY branch asserts exact top-level key set; other branches compare nested schema. 743–784 checks constructors and provider method parameter types, including generic type names, for forbidden packages with positive controls.
STATIC: establishes selected serialization/projection correspondence relative to same renderer, not independent semantic approval of descriptions. A shared wrong descriptor or text can propagate to both input and expected result. Direct reflected signatures cannot prove transitive dependencies or absence of implicit data channels. Exact JSON shape for one mode must not be generalized to every mode. Need independent approved semantic inventory, decoded structural oracle and transitive information-flow evidence.

### F31-07 — Local replay evidence and model-path removal have different scopes
FACT: BridgePayloadGuardTest.kt:610–708 synthesizes paused/failed sessions and manually follows resumption; asserts no captured body, expected bound remainder card and fresh route control. 721–738 contrasts learned/unlearned command and counts first-request bodies. OneModelPathGuardTest.kt:39–62 scans src/main/commonMain Kotlin files for deleted symbols, with >300 nonvacuity; 65–74 and 92–117 counts selected ExecuteActionUseCase mentions/uses and direct web chip call within launcher.
STATIC: replay assertions are useful for specific routing scenarios, not proof of all resume UI or concurrency paths. Deleted-router vocabulary absence does not establish global unique model transport route, and excludes other KMP source-set patterns such as jvmMain. Explicit assistant generation (CP16–18), legacy direct action and host handoff remain distinct egress classes. No runtime violation claimed.

### F31-08 — Inverse well-formedness is not effect reversibility
FACT: ToolInverseCatalogGuardTest.kt:46–65 constructs authored federation with all grants/noop workers, compares 22 descriptors with inverse rows and prohibits durable tools marked undoable. 73–90 tests two previous-value cases, validates generated invocations and counts three. Actual ToolInverseCatalog.kt:37–71 derives aliases from observed stored phrase/previous app, returns NothingToUndo or NotUndoable for selected cases; 75–102 classifies authored tools.
STATIC: totality, durability classification and validator acceptance are useful, but no inverse executed and no equality of pre/post world state established. A valid inverse applied after intervening write may overwrite newer intent unless precondition/revision is checked elsewhere. No actual overwrite reproduced. Separate non-compensable effects from no effect and unknown evidence.

### F31-09 — Argument vocabulary and binding presence are not semantic equivalence
FACT: SortRegistryGuardTest.kt:33–46 checks declared subset of registered sorts, 56–63 asserts identity of duration/time/URL resolvers. AliasBindingGuardTest.kt:60–66 checks resolver via real factory, 77–117 checks model not asked and exact pinned launch plan for an alias. TextFoldingBindingGuardTest.kt:96–121 uses constant folding oneWord and checks injected ICU instance, resolver and learning key; 133–149 checks bridge derivability using deliberately collapsing fold; 160–179 replay; 191–232 direct route and bound package with zero model calls.
STATIC: dependency injection tests distinguish failure to propagate a supplied folding policy, not correctness of that policy. Constant folding maps unrelated strings to same value and intentionally allows derivability/selection in these fixtures. This is not evidence actual ICU behaves that way. Establish language-dependent normalization equivalence, stability of learned keys under migration, payload span preservation and safety of binding under equivalence classes. Plan created is not launched app observed.

### F31-10 — Lexical vocabulary independence is not semantic independence
FACT: AgentVocabularyGuardTest.kt:83–116 scans derived agent/tool/trace roots for named forbidden legacy and transport terms; 120–176 checks known files and raw-comment nonvacuity; 185–229 synthetic cases check imports, fully qualified references, trailing code and sanctioned terms. It uses CP30's non-lexer stripComments. OneModelPathGuardTest has a separate regex comment stripper (39–40).
STATIC: valuable discipline against named coupling, not a complete typed dependency or effect proof. Syntactic aliases, indirect calls, unmodeled source roots and lexical misclassification remain obligations. A domain kernel can use generic tool ports while still depending on host semantics through their contracts; prove abstraction adequacy rather than name absence.

## 4. Engineering candidates

- Explicit unknown-vs-empty permission mapping and fail-closed Tier0 checks at registry and worker boundaries.
- Independent stable identifier inventory plus exact-offering regression checks and nonvacuity.
- Captured serialized requests across multiple modes with positive local-binding controls and retry discipline.
- Reflection of generic dependency signatures as a lightweight regression check, supplemented by typed/transitive analysis.
- Separate inverse classification, invocation validation and durable-effect restrictions.
- Dependency injection probes that intentionally discriminate ignored normalization/resolver dependencies.
- Explicit local replay versus model fallback comparison. No architecture selection at AR0.1.

## 5. Scientific research obligations

R31-A — Declassification-aware capability semantics. Let W be possible host states, U authorized input, P policy, O(W) offering and Out(W,U,P) external trace. Candidate noninterference modulo declassification d: if d(W0)=d(W1), U,P equal, then authorized external observations of Out agree under declared nondeterminism. Determine whether capability membership, role/permission availability and version belong in d; if not, show counterexample conditional on grant-sensitive offering. Distinguish disclosure from effect rights. Extend R24-C, R29-E and R30-A.

R31-B — Capability identity and authority algebra. Represent stable semantic identity, implementation revision, declared availability, grant snapshot, user decision, execution lease and effect evidence as separate predicates. Define when O(w) subset F is necessary and when changing O invalidates a cached plan or consent. Revalidate across discovery, model response, binding, dispatch and recovery; prove revocation guarantee only at specified boundary. Extends R12-A, R27-B and R30-E.

R31-C — Compositional privacy evidence. Let oracle H see raw body and selected fields, while adversarial observer sees trace including structure, control flow and declared metadata. Construct paired-state tests with equal authorized input, changing private fixtures, normalized decoding, independent schemas and request cardinality; characterize sufficient observer completeness for noninterference. Reflection-based absence of direct ports is a structural premise, not conclusion. Relates R26-B and R30-C/D.

R31-D — Semantic quotient of linguistic normalization. For folding f, x~y iff f(x)=f(y). For operationally relevant meaning m, require an explicit admissible equivalence relation or ambiguity rule: f(x)=f(y) alone must not imply m(x)=m(y) without assumptions. Constant-f fixture demonstrates a discriminating injection oracle, not sound semantic quotient. Investigate normalization versioned keys, cross-host folding, learned-plan replay compatibility and preservation of original evidence.

R31-E — Conditional inverse correctness and governance. Define admissible forward effect f, inverse h, observed pre-state evidence e and current revision r. Seek conditions under which h(f(w),e) is equivalent to w while preserving independent intervening writes; distinguish validator acceptance, permission, execution and verified restoration. Extend R28-E. Separately require approval and manifest evidence to bind to actual compiled artifact and host variant (R30-E). No formal proof or novel theorem claim.

## 6. Immutable per-file overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `app/src/test/java/com/sidr/launcher/agent/ToolPermissionManifestGuardTest.kt` | `67b3a89bcaf80eebf3248b4501b9784cc4d2163f` | CODE_PASS | 1–322, intent/action mapping, worker and manifest regex checks. |
| `app/src/test/java/com/sidr/launcher/agent/ToolRegistryPermissionGuardTest.kt` | `f7d582abc686d88737fa325c297ef7d06dfe784a` | CODE_PASS | 1–329, manual graph, grant-all and shortcut control, permission rows. |
| `app/src/test/java/com/sidr/launcher/agent/BridgeOfferingGuardTest.kt` | `3f95910275d1f1a98844cfbb8b9e712572caf8a3` | CODE_PASS | 1–53, nineteen IDs exact set, exclusion and uniqueness. |
| `app/src/test/java/com/sidr/launcher/agent/OfferedToolIdsFreezeGuardTest.kt` | `8fd49f45f93ecd31b74532fca6eb8687ac5ee73a` | CODE_PASS | 1–59, independent frozen inclusion. |
| `app/src/test/java/com/sidr/launcher/agent/OneModelPathGuardTest.kt` | `3ebf981cf542b97ac5129516bd0e0bbef5e967be` | CODE_PASS | 1–120, source name/usage guard and web chip seam. |
| `app/src/test/java/com/sidr/launcher/agent/ToolInverseCatalogGuardTest.kt` | `ce08a124075f6fc5b5bdb8e6e30fa92dd47f6f81` | CODE_PASS | 1–93, inverse totality/classification and selected validation. |
| `app/src/test/java/com/sidr/launcher/agent/SortRegistryGuardTest.kt` | `8933e15a9d848cf17ff87243b7317f77caa037e2` | CODE_PASS | 1–66, declared/registered sorts and resolver identity. |
| `app/src/test/java/com/sidr/launcher/agent/AliasBindingGuardTest.kt` | `51ff69326cbd931ebd9c2b72e2c0eac3dd50ed45` | CODE_PASS | 1–120, alias DI and zero-model pinned launch plan. |
| `app/src/test/java/com/sidr/launcher/agent/AgentVocabularyGuardTest.kt` | `74861b400e42a668826b700ef1dcdc62315ced43` | CODE_PASS | 1–232, forbidden vocabulary, root and synthetic guard controls. |
| `app/src/test/java/com/sidr/launcher/agent/TextFoldingBindingGuardTest.kt` | `d549c6ab895892c9e5b7bb82c03e62c86d94d5d1` | CODE_PASS | 1–240, discriminating constant-fold injection across paths. |
| `app/src/test/java/com/sidr/launcher/agent/BridgePayloadGuardTest.kt` | `7a16afb820f1a35c07bac5c6a0a1ee04afce78bf` | CODE_PASS | 1–793 in two bounded ranges, executable lines; fixture, capture, retry, schema, local binding/replay and reflection. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ContextPermissionPresenceTest.kt` | `a4e334ef22939ddfafe6e0120cf28a8b4157a76e` | CODE_PASS | 1–61, Robolectric simulated permission polarity. |
| `data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ToolPermissionCatalogTest.kt` | `abd40b0e245b5a951118c7b347033c63e1560233` | CODE_PASS | 1–41, absent/empty/known row semantics and stability. |

All candidate paths and blob IDs match immutable inventory, no previous overlay hits. Comments generally filtered from executable passes; no exhaustive transitive review. Previously investigated code consulted without recount; remaining VM test partial unchanged. No complete production-adapter closure asserted.

## 7. Cumulative accounting

| Category | CP30 | Delta | CP31 | Percent |
|---|---:|---:|---:|---:|
| Primary (CODE_PASS + ARTIFACT_PASS) | 530 | +13 | 543 | 58.07% |
| Partial only | 25 | 0 | 25 | 2.67% |
| Unexamined | 380 | -13 | 367 | 39.25% |
| Total | 935 | 0 | 935 | 100.00% |

537 source/text passes + 6 artifact passes. Rounded sum 99.99%. Ten findings, five research obligations. Inherited counts not exhaustively independently reconciled.

## 8. Limits and next checkpoint

No new dynamic evidence, no test runs, no Android or model execution, no external novelty search or formal proof. CP31 concentrates on remaining agent guards and two permission tests; actual adapter bodies revisited without increment. The original VM-test body completion remains outstanding. CP32 should recover the actual immutable overlay, prioritize remaining PARTIAL files (bounded full executable bodies with exact ranges), unexamined platform adapters and tests, remaining build/resource/binary classification, then continue coverage. In particular consider doctrine/acceptance guards as code evidence only (not normative design premises), host permission/test variants and build graph closure. Design paired-state disclosure and lifecycle trace experiments as research plans only, no modifications. Recommend new chat now after CP29–31 to preserve context quality. AR0.1 OPEN; no AR0.2 without owner approval.

## 9. Integrity

Only add CHECKPOINT_31.md at exact parent. Check one parent, one added path, expected branch before non-force update, and post-publish branch/diff/register. Published SHA reported externally. No source, tests, configs, resources, existing documents or register changes.
