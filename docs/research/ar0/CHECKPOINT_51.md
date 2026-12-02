# AR0.1 — checkpoint 51: referential integrity, inverse effects and host boundary evidence

## 1. Provenance and scope

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; research parent e9875e6f75243a98471cb1decbabe112bac6f3cb; tree 0f10373e8a8d63c8f2dae6601be9d0b504717dd5. Live SidrOS matched at entry and before candidate construction. README, CP41 and CP50 read, CP42–49 provenance, findings and research-obligation summaries recovered from pinned full documents (not a full reread of all historical evidence). SOURCE_REGISTER.tsv 708151990a65855e8093094fe9f07be4ed46020f at source and parent. All 357 unique CP41 appendix tuples agree with the 935-row registry; 95 unique exclusions in CP50 belong to the appendix, leaving 262 unique paths. Source-to-parent: 49 ahead, zero behind, exactly CP02–50 added. CP41 blob ba8bb4c471ced2e96e5f3a173180ac31e9346934; CP50 e9336d70a39de64a1f88cb7cd68cb3110d651077. Bounded coherent batch of eight JVM tests on adapter contracts, filesystem authority, sort/binder, inverse and transport. Defer two large integration harness files 127–128 (54,577 bytes together) to CP52. No architecture decision.

## 2. Full reads (FACT)

All eight complete UTF-8 texts fetched by pinned path; returned SHA and UTF-8 byte count matched registry in every case. Positions are newline-split positions including terminal empty position. 1,041 positions; 46 annotated test methods read, zero executed. Paths below are relative to consumer/jvm/src/test/kotlin/com/sidr/launcher/consumer/jvm/.

| Index | Relative path | Blob SHA | Positions | @Test | Status |
|---:|---|---|---|---:|---|
| 129 | ModuleIsolationTest.kt | ecccdf84af2947d126dfd2e16a5b0121c44823f0 | 1–39 | 2 | CODE_PASS |
| 130 | bridge/JdkBridgeTransportTest.kt | 6641382bfa9b2ec45d277f8a50e5d7e98fd5b054 | 1–254 | 10 | CODE_PASS |
| 131 | bridge/SandboxFileSortTest.kt | dc8479eeef5c7ae37c2d771c59fd20394abdab74 | 1–70 | 3 | CODE_PASS |
| 132 | bridge/SandboxMentionBinderTest.kt | e50104f01799b557ed87cdd2a9e2a90f21e6e850 | 1–142 | 2 | CODE_PASS |
| 137 | tool/SandboxToolContractTest.kt | a9ff1e345fe3e15ba10aa6d508395428efb03824 | 1–103 | 2 | CODE_PASS |
| 138 | tool/SandboxToolInversesTest.kt | cece9945ef2689ac4937abcd38bc8cd67d1467c2 | 1–48 | 4 | CODE_PASS |
| 139 | tool/SandboxToolSourceTest.kt | a9b470127bf30730d53cfd0f912b6bbb61191850 | 1–74 | 5 | CODE_PASS |
| 140 | tool/SandboxToolWorkerTest.kt | 131b97d8a372253fd06338448123fb616cdf242f | 1–311 | 18 | CODE_PASS |

Pinned dependency rereads (not new dispositions; paths relative to consumer/jvm/src/main/kotlin/com/sidr/launcher/consumer/jvm/ unless otherwise stated):

| Index | Path | Blob SHA | Evidence positions |
|---:|---|---|---|
| 112 | bridge/JdkBridgeTransport.kt | ee98358a42a9cf29a055fdc98d99825b8d7fe69e | 39–257 |
| 113 | bridge/SandboxFileSort.kt | ede3bfd8586f1db2277768634a80a6b8c15175b2 | 25–114 |
| 114 | bridge/SandboxMentionBinder.kt | 2cf680a5b08244a618f8d881d09b11ae66d08110 | 27–180 |
| 124 | tool/SandboxToolInverses.kt | d314072bd389ed8627c425dbb01217f2ac7182b5 | 15–34 |
| 125 | tool/SandboxToolSource.kt | 8467d9d24184b7798158e9066d3e27014ab972e2 | 25–89 |
| 126 | tool/SandboxToolWorker.kt | 404d9e857527bf7e6e517ade412fcffd0127be6b | 44–175 |
| 679 | domain/src/commonMain/kotlin/com/sidr/launcher/domain/tool/InvocationValidator.kt | c70ef9f11f5ded6ce7881df2d6d136c8776f9132 | 119–148 |
| 342 | data/ai-cloud/src/test/java/com/sidr/launcher/data/aicloud/OpenAiCompatibleBridgeTransportTest.kt | 8da99f0e3bf03b913442e53fd7c2bb08a6645068 | 124–172,477–480 |

Index 342 is still pending in the ledger: targeted golden extraction only, not a primary full semantic review.

## 3. Executed static checks (not product experiments)

Reconstructed residual index/path/blob triples; checked eight returned SHAs and exact UTF-8 byte counts; counted newline positions and @Test declarations. Extracted and concatenated the three raw string fragments of GOLDEN_STEPS_WITH_REFERENCE from 130:248–251 and 342:477–480; equal 209-character ASCII payloads. This establishes equality of those literal fixtures now, not equivalence of two parsers or an enduring synchronization guard. No class loading, HTTP calls, filesystem mutations, product tests or formal verification performed.

## 4. Findings

F51-01 (HIGH; conditional referent-integrity defect) — A lexical link refusal is not a referent refusal. FACT: 126:90–104,117–130 checks isRegularFile(NOFOLLOW_LINKS) on the result of contained; 145–175 first normalizes then uses toRealPath on an existing path (default follows links). 113:41–44 and 126:93–96 describe no symbolic-link action. STATIC countermodel: stable sandbox contains a regular file X and an in-sandbox symbolic link L to X; a direct resolved invocation naming L passes contained as X, then regular-file check on X, so the action concerns X, not L. This contradicts an unconditional reading of the link-refusal comment; not a demonstrated production authorization bypass or outside-root deletion. 140:85–144 covers outside, dot-dot and intermediate symlink with absent leaf, not this existing in-root leaf alias. Path replacement between check and effect is an additional already documented residual (126:107–115). Links R43-A, R44-C, R47-F.

F51-02 (HIGH; conditional observation-scope mismatch) — Search and selection do not use the same admissible referent predicate. FACT: 126:69–87 walks a contained directory and uses isRegularFile without NOFOLLOW_LINKS; 113:70–84 uses NOFOLLOW_LINKS for file selection. STATIC: under a filesystem with symlinks, an in-root leaf link to an outside regular file can satisfy find_file's predicate and expose the link path and positive regular-file observation; sort excludes it. This is an observation-boundary discrepancy (not a file-content read or proof that any external deletion succeeds). Subsequent worker containment can reject an outside real target. 140:36–65 tests ordinary hit/miss and 211–237 root checks, not leaf-link search. Distinguish allowed directory enumeration from allowed referent inspection and from mutation authority. Links R42-B, R46-C, R50-A.

F51-03 (HIGH; contextual reversibility countermodel) — An inverse invocation can address a different object. FACT: 124:16–33 derives Undo.By solely from returned renamed_path and previous_name strings. 138:16–45 verifies construction with synthetic outputs, not execution. 140:270–309 verifies simple rename/nonoverwrite cases; 125:79–83 labels rename SAFE/TRANSIENT because it is undoable although it writes durable state. STATIC abstract trace: rename object x from p to q, later replace object at q by distinct y while p is free, then inverse(q,p) moves y, not x; all path-based preconditions of the inverse can hold in a stable sandbox. Even with unchanged object, occupation of p can make undo fail. Nonoverwrite race separately acknowledged in worker KDoc. Not a reproduced incident; existence of a callable compensator is weaker than restoration. Links R44-C, R45-E, R48-D, R49-E.

F51-04 (HIGH; direct and indirect binding inequivalence) — Name ambiguity policy is not preserved by arbitrary composition. FACT: 113:75–88 resolves multiple exact files to Choice; 114:110–129 refuses Choice for direct FILE literal, but 132:79–138 explicitly expects find followed by a FromStep deletion to bind; 126:75–79 takes first exact filename in traversal order. 679:119–135 resolves prior nonblank output, not a uniqueness predicate. STATIC two ordinary same-name files: direct binding refuses the choice; indirect find→reference selects a traversal-dependent path before any later consent/effect stage. Thus the two routes have distinct epistemic contracts even with the same user words. No claim that the eventual consent gate is bypassed; its behavior is reserved for CP52. 131:54–67 tests sort choice, not agreement with worker search. Links R42-E, R43-B, R44-A/C, R47-F.

F51-05 (HIGH; positive bounded contract with semantic gap) — Exact key equality cannot certify witness adequacy. FACT: 137:38–87 has five Effected fixtures across four tools including miss and zero-output delete; checks branch and declared/emitted key sets, plus nonempty schema existence. 140:49–65 checks blank miss; 679:125–130 rejects blank reference. 139:20–72 pins arity/key/risk/durability and exact four registry ids. STATIC: a nonblank wrong path has same key set as correct path; two outputs with equal keys need not carry equal information or authority. Effected workspace info/find do not by themselves denote world mutation, and an Effected blank search is not successful acquisition of a referent. A future unlisted tool can evade the fixed Case list even if another test detects registry list change. Links R43-E, R44-A, R46-A, R48-E.

F51-06 (HIGH; isolation evidence is narrow) — Compile/classpath portability and confinement are different. FACT: 129:22–35 asserts two budget constants, ToolId construction and failure of Class.forName("android.content.Intent"). STATIC: failure of one load (including initialization/linkage failures) is compatible with other Android classes being loadable; no Android class does not imply no filesystem/network authority. 140 invokes worker directly, not the production federation/consent path; 126:15–29 explicitly distinguishes those boundaries. 140:183–201 skips unreadable-directory branch when prerequisites cannot be achieved; 130:101–107 tests real sender's rejection before sending, whereas other transport cases use fake sender. No executed build, classpath inventory, sandbox or guard test in CP51. Links R42-D, R44-D, R46-B, R48-E.

F51-07 (HIGH; cross-host protocol evidence has explicit residuals) — Same fixtures and schema do not imply same language or same transport guarantees. FACT: 130:62–93 asserts exact prompt-only request, key separation and golden response; 143–155 asserts seven malformed shapes; 163–224 checks host-based reasoning-cap agreement. 112:168–236 decodes first choice, permits primitive coercion to text, defaults non-object args to emptyMap and strips fenced content; 112:238–243 maps 429 to RateLimited(null), with missing headers explicitly documented at 101–102. STATIC fixture equality was checked in §3. A common accepted sample cannot decide equality on all inputs or preservation of retry metadata. Parsing and semantic validation are distinct; e.g. non-object args can reach RawStep with emptyMap, not necessarily an admissible execution. No universal parser-equivalence claim. Links R43-E, R46-B, R49-B/C, R50-F.

F51-08 (HIGH; cancellation and resource boundary) — Terminating the wait is not terminating an effect or bounding every resource. FACT: 130:228–237 checks cancellation propagated from a fake sender; 112:62–75 explicitly notes wait cancellation does not necessarily abort remote exchange. 140:248–260 supplies a 20,000-component argument; 126:164–175 iterative ancestor resolution replaces recursion; 113:71–74 materializes all regular paths. STATIC: stack-recursion removal does not establish input-size-independent memory/time bounds; whole-tree sort materialization depends on world size. A provider may already have received a request before local cancellation, so cancellation alone cannot witness nondisclosure or remote completion. 112:53–54 explicitly excludes live-network verification. Links R42-C/D, R46-F, R50-A/E.

## 5. Scientific obligations (HYPOTHESIS; not mechanized results)

R51-A — Referent-sensitive authorization. Let N be names, I stable semantic object identities, w world revision, rho_w:N⇀I resolution, and A(p,i,e,g) current authorization. A path-based consent c=(p,n,e,g) alone cannot ensure the chosen object remains authorized if rho changes. Model link policies as distinct predicates on name, traversal and object. Require authority at effect linearization with the intended identity/revision, or a conservative refusal when observation does not determine it. F51-01/02 expose the distinction; links R43-A, R44-C, R47-D/F, R50-A.

R51-B — Contextual inverse and identity persistence. Given forward F on a domain D, witness W(s), intervening environment transition T and compensator G, specify desired observable quotient alpha. Candidate strong contract alpha(G(T(F(s)),W(s)))=alpha(s) only for explicitly admissible T. Necessary information criterion for deterministic recovery: if two admissible (s,T) yield the same observed poststate and witness, their desired recovery targets must coincide. This is an elementary fiber condition; F51-03 is an abstract countermodel to path-only recovery with object substitution. Separate existence of an inverse description, present applicability, execution authority and verified restoration. No assumption of universal rollback. Links R48-D, R49-E, R45-E.

R51-C — Composition-sensitive epistemic expressivity. Let K(u,w) be candidate referent set for user words, and pi a selection operator. For direct and derived target routes to refine a common authorization semantics, composition must carry enough evidence to discriminate singleton, ambiguous, absent and unavailable observations, unless a declared policy explicitly authorizes selection. A projection selecting one element cannot in general preserve cardinality or user's intended identity. Model refinement between direct binding and output-derived binding under policy, not merely equal string types. LSM connection: an observation language extended by references need not preserve earlier distinguishability or admissibility; conceptual link to relative knowability and expressivity, not an asserted LSM theorem. Links R42-B/E, R43-B, R44-A, R50-D.

R51-D — Multi-layer isolation. Define class-loader reachability, host effect reachability, object boundary and network recipient as separate projections of system state/trace. Characterize confinement by authorized effect traces rather than absence of one class symbol. Transfer test evidence only on specified environment and fault domains, including skipped cases. Links R44-D, R46-B/C, R48-E.

R51-E — Cross-host protocol refinement. For parser P_h and request encoder E_h, define canonical wire subset D, semantic validation V, and observation Q including errors, retry metadata, cancellation and actual disclosure. Seek conditions for V∘P_h and V∘P_k equivalence on D and explicit differences elsewhere; shared golden is a finite witness only. Investigate whether extending a language preserves the admissible plan set modulo an explicitly stated translation and policy. Conceptual link to LSM expressivity preservation; no literature or formal originality verdict. Links R49-B/C, R50-F.

R51-F — Resource- and time-indexed effect assurance. Model invocation trace with accept, bind, authorize, send, apply, acknowledge, cancel and cleanup events. Distinguish cancel-wait, cancel-request, cancel-effect and evidence of completion. Require declared bounds on input representation, enumeration cardinality, time and memory for each host under stated scheduler/filesystem assumptions; derive only the guarantees actually observed by the oracle. Links R42-D, R46-F, R50-E.

Synthesis: referential identity is not a path, a reference output is not an authorization witness, and reversibility is a contextual property of transitions and preserved evidence rather than an adapter label. No final architecture decision; no theorem mechanized, no product execution or novelty review.

## 6. Accounting and handoff

| Category | CP50 | Delta | CP51 |
|---|---:|---:|---:|
| CODE_PASS | 661 | +8 | 669 |
| ARTIFACT_PASS | 12 | 0 | 12 |
| Primary total | 673 | +8 | 681 (72.83%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 262 | -8 | 254 (27.17%) |
| Total | 935 | 0 | 935 |

Reconstruct CP51 queue from CP41 appendix minus CP50 §6's 95 unique indices and new indices 129,130,131,132,137,138,139,140 (103 cumulative exclusions). Next CP52: AgentLoopTest.kt (127) and ConsoleHarnessTest.kt (128), integration-level consent, binding, replay, recovery, isolation and undo evidence; read in full, splitting bounded tool output as required. Remaining tests, tools, configuration, resources and artifacts then follow. Recommend continuing current session if sufficient context remains; otherwise anchor to this checkpoint and verified SHA.

## 7. Integrity and limitations

Only this new document may be added. Use parent tree and exact parent, compare candidate before branch movement; expected-head update without force, then recheck branch and registry, source-to-head and parent-to-head comparison. Historical documents remain unchanged. FACT means literal pinned evidence; STATIC countermodels are conditional semantic deductions, not reproduced incidents; HYPOTHESIS obligations are research proposals, not formal proofs. No EXPERIMENT or FORMAL status assigned. No source change, actual test execution, network activity, filesystem fault injection, exploitation, or literature review. AR0.1 OPEN; AR0.2 prohibited pending completion and owner approval.
