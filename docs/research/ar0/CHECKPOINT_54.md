# AR0.1 — checkpoint 54: compositional assurance, capability identity and transitive effects

## 1. Provenance and scope

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; research parent 124b247acb6e6bf772c76fdb3c9a91a591654ff3, tree 47df816651bfb4d76a93f35ec57556e78a56a3a7. Live SidrOS matched; source-to-parent 52 ahead, zero behind, exactly CP02–53 added. SOURCE_REGISTER.tsv 708151990a65855e8093094fe9f07be4ed46020f at parent and source; CP53 blob a6ef1fc5111de6e7f389f8b62e02c948b80cc4a7. Reconstructed 357 unique CP41 tuples against 935-row registry, zero path/blob mismatches; excluded CP50 §6's 95 indices, CP51 eight, CP52 two, CP53 four (109 unique, all present); 248 pending at entry. Dedicated large doctrine guard review; no normative or architectural decision.

## 2. Full primary read (FACT)

| Index | Path | Blob SHA | Positions | @Test | Status |
|---:|---|---|---|---:|---|
| 95 | app/src/test/java/com/sidr/launcher/doctrine/DoctrineGuardTest.kt | cc11783b70048cabde0d753afd99e50b46cd5976 | 1–968 | 8 | CODE_PASS |

Fetched complete UTF-8 blob; SHA and exact 61,894 byte count match registry. Read in chunks 1–320,321–640,641–968; positions include terminal empty newline position. Eight annotated methods read, zero executed. Previously completed dependencies (not counted again), pinned SHA matches registry:

| Index | File | Blob SHA | Evidence positions |
|---:|---|---|---|
| 18 | AgentProvidesModule.kt | 0494ce572f62385190d2234c3484f85cc74486d8 | 123–139,264–289 |
| 682 | ToolFederation.kt | fb6da2c37da3a21861ad6c5e06daaa94352e0778 | 17–119 |
| 545 | CompositePlanner.kt | 97b45e5944b7ddc32035bce66947a9c49577d1cc | 17–39 |
| 396 | ShortcutToolSource.kt | 127b10a03a91628190e6cac8d68afdac6936df66 | 15–85 |
| 397 | ShortcutToolWorker.kt | 1ef1d1170cf02987630089272213e0fbb6e6d5f3 | 27–40,69–85 |
| 379 | SystemIntentToolWorker.kt | 429acfaeef02c2c24bce5eec85ff1a3f76ac3c77 | 32–94 |
| 7 | app/build.gradle.kts | f3f5870b9617f27ea8c1c712e85fb9e61623f86d | 343–371,404–446,501–526 |

Static inspection only: verified ledger, blob SHA, byte size, method count, declared read-set against explicit source-input patterns. Historical mutation measurements in KDoc are documentary assertions, not CP54 experiments. In particular 95:60–73 explicitly distinguishes six historically mutation-tested properties from two author-tested graph properties awaiting independent prover round; neither is newly validated here.

## 3. Eight oracle classes (FACT)

| Positions | Observation | Predicate actually checked |
|---|---|---|
| 308–323 | Provider result, post-dedup registry | Ordered distinct descriptor-level list equals four constants |
| 336–374 | Provider result, post-dedup registry | Reached authored ids in risk map, equality of ratings, nonempty prefix family and uniform rating |
| 396–406 | Replicated adapter list, before federation | Id list equals its distinct list |
| 494–563 | Replicated registry, separately constructed fake dynamic source, presentation and ToolId texts | Symbol/literal/resource membership, sampled dynamic labels nonblank |
| 576–615 | Thirteen hardcoded adapter-related files after stripComments | Six network-name substrings absent |
| 660–702 | Raw composition-root text | Count four regex constructions, ordered level spellings, count/extraction agreement |
| 721–745 | Raw composition-root text | First matching CompositePlanner(listOf(...)) contains two expected tokens in order |
| 869–913 | Replicated adapter list, before federation | Authored risk-map inclusion/equality and sampled dynamic family pin |

The shared replicated adapter accessor has an authored-id containment floor and a shortcut-prefix existence floor (154–186). Provider invocation directly calls Kotlin function with constructed sources and faked worker leaves (246–287); not a generated/injected Hilt component run. Neither runtime invocation nor planner behavior is executed by these assertions.

## 4. Findings

F54-01 (HIGH; bounded positive and residual) — Pre- and post-dedup projections are complementary but do not cover real input identity. FACT: 95:154–186 builds separate replica; 396–406 checks pre-federation ids there; 246–273,308–374 checks graph-provider output only. 682:85–97 chooses first adapter per id and filters by adapter identity. STATIC: a second declaration of an id within the same adapter survives that filter, because both occurrences have the winning adapter identity; descriptorById then uses associateBy (60), collapsing that list with last descriptor for same id. Hence all() need not be a unique-id enumeration even within one snapshot, although cross-adapter precedence is first-wins. Different adapter duplicate hidden from post-dedup tests; replica uniqueness need not describe modified actual provider inputs. Requires a registry returning duplicates; no current production duplicate established. Positive: pre-dedup inspection catches duplicate in the sampled replica. Links R43-A, R44-A, R53-A/B.

F54-02 (HIGH) — Level reachability does not establish dispatch provenance or required-id conservation. FACT: 95:310 uses descriptor.level distinct, not actual ToolAdapter.level, worker identity, or registry-to-worker relation; 337–374 checks reached risk map inclusion, not converse; required-id floor is only in 154–186. 682:114–116 invokes adapter.worker selected by id. STATIC: replace one reached adapter's registry with a restricted registry retaining a single correct tool at same level, with remaining ids/risk correct; distinct levels and risk tests still pass. Replica is unaffected if change is confined to provider composition. Likewise worker behavior can change independently without changing registry; direct provider checks never dispatch. A changed registry/worker pairing at the same level is not excluded by equality of level/risk projections. These are conditional composition countermodels, not current wiring defects; 18:133–138 presently wires four matching named pairs. Links R44-A/C, R48-E, R51-D, R53-A.

F54-03 (HIGH) — Lexical adapter census and actual composition are not equivalent. FACT: 95:669–701 scans raw module text, unlike KDoc 79–87's description of stripComments reuse; it counts regex occurrences anywhere, asserts exact ordered spellings. STATIC: comments containing a matching ToolAdapter construction contribute to count and may cause false RED; dead/unrelated matching code is observationally indistinguishable from a reachable construction to the lexical predicate. The graph-level checks strengthen this but cannot detect all same-level additions, replacement or hidden collisions (F54-01/02). Direct call of provideToolFederation is not an audit of generated DI bindings, host variations or consumer reachability. Third assertion at 694–701 is implied by success of count=4 and list equality to four elements; useful diagnosis if isolated, redundant in the present sequential test. No Kotlin compilation or mutation run. Links R46-A/B, R53-A/B.

F54-04 (HIGH) — Planner membership is not a routing contract. FACT: 95:723–744 searches first matching raw-text pattern, splits commas, checks two names; 18:264–267 actual provider returns both; 545:17–37 returns first Planned or Unresolved and falls through only on NoPlan. STATIC: unchanged list spelling can coexist with planner behavior that claims every request or never returns a plan; routing reachability of later planner depends on preceding NoPlan, and preservation of Unresolved matters for subsequent processing. A comment matching old list can satisfy regex even if implementation changes elsewhere. Legitimate syntax preserving semantics can fail. No actual routing violation or disclosure demonstrated here. Links R44-A, R49-F, R51-E, R53-A.

F54-05 (HIGH; acknowledged and extended) — Surface-token coverage does not ensure user-visible referent or provenance. FACT: 95:494–563 checks stripComments text, extracted ToolId declarations and sampled dynamic names; 516–518 builds names source independently from federation source. KDoc 466–492 documents historical dynamic and authored false GREENs under unreachable rendering arms. STATIC: presence of correct resource or literal anywhere is compatible with never using it; a wrong but nonblank qualifier/name meets sampled predicate. Domain symbolic contains can match a longer identifier with same prefix; exact quoted literal branch does NOT by itself match a longer quoted literal (distinguish comment 463–464 from implementation 554). Separate static fake snapshots do not test concurrent catalog changes; 396:61–85 recomputes usable for all() and names() separately. UI label existence, correct identity, revision alignment and rendered provenance are distinct. Links R43-A/D, R47-F, R51-A/C.

F54-06 (HIGH) — Network-name exclusion is neither coverage of every registered adapter nor transitive effect confinement. FACT: 95:578–602 lists thirteen files (four in-app/Tier0, nine shortcut-related), no MemoryToolSource/Worker despite fourth adapter at 163 and 263–271; forbidden six strings, contains check 604–614. The scan excludes helpers outside named files by construction (571–574). 379:36–38,54–62 delegates web search/open URL to action execution; 397:36–40 hands capability to Android LauncherApps. STATIC: absence of six spellings cannot establish no egress through delegated applications or other unobserved API mechanisms. Conversely benign identifier with forbidden substring can be rejected. This is a concrete omission in guard read-set, not evidence memory tools currently transmit data, nor a claim all delegated operations egress. Distinguish launcher process network, OS IPC, recipient effects, actual data flow and authorized delegation. Links R46-C, R51-D, R52-D, R53-A.

F54-07 (HIGH) — Consistency of risk metadata does not establish contextual safety or coverage of all dynamic worlds. FACT: 95:792–852 has hand-written 22 authored ratings and uniform SAFE dynamic family; 338–373,871–912 classify family solely by id prefix; 202–218 samples exactly one shortcut and grantsEverything at 113. 396:29–34 explicitly acknowledges third-party shortcut may perform immediate action; 67–74 labels all EXTERNAL/SAFE/TRANSIENT. STATIC: same descriptor rating is compatible with distinct effect semantics; behavior may vary for same shortcut id by app version/context while all label tests stay green. Matching map and source values can be jointly wrong, as KDoc 765–772 acknowledges. Prefix membership does not attest supplier identity; risk totality over available sampled set is not universal host-/permission-/revision-parametric risk adequacy. No shortcut execution or platform permission experiment. Links R44-B/C, R48-C/E, R51-A, R52-C.

F54-08 (HIGH) — Within-call consistency is weaker than temporal capability continuity. FACT: 682:85–116 reads each adapter once per snapshot but reconstructs on each all/find/invoke; 396:61–85 observes catalog independently; 95 graph tests read static fixture. STATIC: an id observed at planning can resolve to a different supplier at dispatch after first adapter stops declaring it and a later colliding supplier remains. The invocation id alone does not encode supplier revision. Even without collision, a third-party shortcut can change semantic action while retaining id. Requires such dynamic changes/collisions; neither shown in current runtime. No global atomic snapshot across separately changing registries is established by sequential single reads. Positive: one snapshot couples cross-adapter ownership and descriptor selection under unique-per-adapter premise; missing id at dispatch returns failure. Links R42-A, R44-C, R51-A/F, R52-C.

F54-09 (MEDIUM/HIGH; bounded positive) — Build read-set declarations cover named textual source locations, but not the full semantic authority chain. FACT: 7:404–426 declares domain, repository, launcher and JVM source dirs; 511–518 repo-wide main Kotlin pattern; 95:494–563,576–615,660–745 reads pinned main/commonMain Kotlin files inside those paths. STATIC: all explicitly read source locations in these three/four lexical test classes match the declared patterns/directories; unlike CP53 cross-module test-file gap, no missing explicit source-input class demonstrated here. This establishes path-pattern coverage, not actual Gradle cache correctness, complete discovery of transitive dependencies or execution of these tests in every gate. Historical mutation records not replayed. Links R53-C.

## 5. Research obligations (HYPOTHESIS; no mechanization)

R54-A — Composition integrity with multiset declarations. Let ordered adapters A=(a_i), each with declaration sequence D_i and worker W_i. Define first-owner i(x)=min{i:x occurs in D_i}. Current selection retains every occurrence in winning D_i; uniqueness of flattened selected ids follows iff for every reached x its winning source contributes exactly one occurrence (assuming distinct adapter identities in list; repeated same adapter identity needs separate exclusion). Stronger pre-dedup uniqueness is sufficient, not necessary. Define evidence for actual composition, supplier, occurrence identity and descriptor/worker compatibility separately. Elementary deduction from 682:85–97, not a Rocq theorem. Links R43-A, R44-A, R53-A/B.

R54-B — Capability continuity and dispatch refinement. Define state-dependent resolution rho_t(id)=(supplier,descriptor,worker,revision). Require authorized execution trace to refine interpretation at observation/consent, or fresh validation under declared policy when rho changes. Distinguish global snapshot coherence from per-source atomic read. Study cross-host and time-indexed capability identity, not presume immutable id semantics. Links R51-A, R52-B/C.

R54-C — Ordered composition and reachable expressivity. For planner sequence P_i and request u, reachability of branch i requires preceding results all NoPlan. Adding a planner can reduce reachability of later planners even when vocabulary grows; preserving old observable behavior requires an explicit refinement condition on overlap and terminal result semantics. LSM conceptual connection: language extension and operational expressivity preservation are distinct. No imported LSM theorem or originality claim. Links R44-A, R51-E, R53-E.

R54-D — Transitive effect closure. Let component graph have typed invocation/IPC/delegation edges, and trace observation include recipients, payloads and effects. Absence of selected lexical symbols on finite source set cannot imply effect confinement unless assumptions connect that observation to all reachable traces. Specify closure relative to declared trust boundary, permitted effects, host and fault model; distinguish opaque external capabilities and authorized delegation. Links R46-C, R51-D, R53-A.

R54-E — Joint oracle adequacy under changing environments. Let O=(O_pre,O_post,O_text,O_risk,O_label) on state/trace X, and Q desired invariant. Exact decision needs saturation of Q on joint O fibers (CP53 R53-A); conjunction of individually sound predicates may prove only their respective claims, not stronger unobserved authority. Add environment/permission/catalog revision and actual effect evidence where needed; characterize distinguishing countermodels and independent mutation adequacy on an explicitly finite mutation set. Links R48-E, R53-A/B/C.

R54-F — Contextual risk soundness. Define admissible effect traces E(id,c) and policy A(p,e,c); constant rating r(id) is a sound abstraction only relative to a specified upper bound and context domain. If two contexts with same observed metadata require different gate decisions, a metadata-only classifier cannot be simultaneously exact in both; conservative rejection is separate from exactness. Study authority of dynamic supplier metadata and evidence for risk revision. Links R44-B/C, R50-A, R52-C, R53-A.

## 6. Accounting and handoff

| Category | CP53 | Delta | CP54 |
|---|---:|---:|---:|
| CODE_PASS | 675 | +1 | 676 |
| ARTIFACT_PASS | 12 | 0 | 12 |
| Primary total | 687 | +1 | 688 (73.58%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 248 | -1 | 247 (26.42%) |
| Total | 935 | 0 | 935 |

Residual = CP41 appendix minus CP50 §6's 95, CP51 eight, CP52 two, CP53 four and CP54 index 95 (110 unique exclusions). CP55: remaining i18n guard tests starting 97,98,99; inspect exact residual and size before choosing batch; continue coverage of remaining tests, tools, configurations, resources and artifacts. Suggest continuing session only while full source evidence can be retained.

## 7. Integrity and limitations

Only new CP54 document, exact parent tree, compare before expected-head nonforce update, recheck branch/register/diffs afterward. FACT literal pinned evidence; STATIC conditional deductions; HYPOTHESIS research obligations. No EXPERIMENT or FORMAL assignment, no build/JUnit/Hilt/device/network execution, no historical mutation replication, no code changes, no literature priority review. AR0.1 OPEN; AR0.2 prohibited until completion and owner approval.
