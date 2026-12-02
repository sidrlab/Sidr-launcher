# CHECKPOINT 65 — Configuration, build and representation contracts

AR0.1 OPEN. Full primary disposition, not execution or acceptance.

## 1. Provenance (FACT)

Source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6, tree ca0458ba95715779b98728eb9c06a22cd4acc1f1; parent ff5c318a9576453ee22192a324a19420b1ba2fc3, tree bc18e0cef964e6e7bc158be9192847e618792e96; register 708151990a65855e8093094fe9f07be4ed46020f; CP64 2577e8d60f36c7482d807f515e672194e941cf64. Entry branch matched; compare source→parent 63 ahead, zero behind, only 63 added checkpoint docs. Source tree recursive nontruncated, 1097 blobs; all 935 registry path/SHA/size/mode tuples matched again. CP64 residual 43, exact 21 configuration/Kotlin group selected, no repeat. Every primary file fully retrieved and inspected at source SHA; returned blob SHA and UTF-8 length matched register. Total 32737 bytes. Lines newline-split positions including terminal empty position. No independent Git-object hash computation.

Inherited taxonomy: 19 configs and 2 Kotlin; semantic reclassification: 4 tool/environment control configs (0,3,5,904), 2 ignore policies (1,2), 1 release shrink policy (8), 7 Gradle declarations (106,108,339,769,785,881,902), 1 comment-only catalog stub (910), 2 executable Kotlin (107,888), 2 hook fixture JSON (912,915), 1 label contract (922), 1 golden tokenization vector fixture (928). No accounting change due to refined taxonomy. 107 is one instrumentation test declaration, not production runtime module. All file counts disjoint.

| Index | Path | Blob SHA | Bytes | Mode | Full lines | Disposition |
|---:|---|---|---:|---|---|---|
| 0 | .claude/settings.json | 3ef24c3282e488211692cae7962d145aa2e2259d | 1486 | 100644 | 1–62 | CODE_PASS |
| 1 | .codegraph/.gitignore | d20c0fe4bdba98d3521079d2535222adddb2bf0c | 229 | 100644 | 1–6 | CODE_PASS |
| 2 | .gitignore | f3bcc6ebe5185b445c325fa117f64e50d121a3ec | 171 | 100644 | 1–16 | CODE_PASS |
| 3 | .kodik/hosting.toml | 0dbd51b5ff0fa79d39a448dc0cacb09a348093d7 | 501 | 100644 | 1–24 | CODE_PASS |
| 5 | .mcp.json | 0549a5119ca883769bf5457951f0d3e97f150eb1 | 303 | 100644 | 1–21 | CODE_PASS |
| 8 | app/proguard-rules.pro | da1cbd29bc9ca9389e7bce6f5c4becd250f6ff3b | 1503 | 100644 | 1–42 | CODE_PASS |
| 106 | baselineprofile/build.gradle.kts | 9149caee7a24d8c54bc22d16c385be75f04f799d | 1006 | 100644 | 1–40 | CODE_PASS |
| 107 | baselineprofile/src/main/java/com/sidr/launcher/baselineprofile/BaselineProfileGenerator.kt | 9d97baf10811fc91545f749fb865f031715dc1d0 | 1242 | 100644 | 1–41 | CODE_PASS |
| 108 | build.gradle.kts | 186029bda5073b82c57cc36a620a1f45727c1090 | 767 | 100644 | 1–17 | CODE_PASS |
| 339 | data/ai-cloud/build.gradle.kts | a85d5a5d09b2e22a0ae3a05df909533436706c02 | 1234 | 100644 | 1–44 | CODE_PASS |
| 769 | feature/assistant/build.gradle.kts | 1e2f6796c74f0289119d64fc70b642105dcd6b23 | 1887 | 100644 | 1–71 | CODE_PASS |
| 785 | feature/launcher/build.gradle.kts | 1c6de2f6f3243c8a6113f8e28c820946c1f8020f | 1790 | 100644 | 1–70 | CODE_PASS |
| 881 | feature/settings/build.gradle.kts | 0da3edff865f5f560d8d96932ac6d3f72b2b6ccf | 2053 | 100644 | 1–73 | CODE_PASS |
| 888 | feature/settings/src/main/java/com/sidr/launcher/feature/settings/SettingsLabels.kt | 79696b1498e9af6b98b3c0de94c66c8c3e89bce8 | 1968 | 100644 | 1–44 | CODE_PASS |
| 902 | feature/suggestions/build.gradle.kts | 9c057fefcc81778d1a6700c35b165b9f899ff0dd | 814 | 100644 | 1–40 | CODE_PASS |
| 904 | gradle.properties | e3eb43b1a0c0312f3cf45c6526667a77f3d19a0a | 962 | 100644 | 1–20 | CODE_PASS |
| 910 | libs.versions.toml | e3e58ef05c5e3496ab0fed3bc8448cc0bd7448c4 | 157 | 100644 | 1–3 | CODE_PASS |
| 912 | tools/claude/codegraph-prompt-hook-cases.json | a9e605145242ac67fae5140c96a1246c1125b2d0 | 1915 | 100644 | 1–16 | CODE_PASS |
| 915 | tools/claude/guard-bash-cases.json | 68bcbe6aa962f8a95d7ad4f62dad6c7f4b552b8a | 7325 | 100644 | 1–243 | CODE_PASS |
| 922 | tools/nlu/data/labels.json | c2f9c5bd2843949e20c206c2706f5936097cd3ad | 813 | 100644 | 1–25 | CODE_PASS |
| 928 | tools/nlu/golden_tokenization.json | ba36a08fc82153e4d48df442004a02844ff68261 | 4611 | 100644 | 1–371 | CODE_PASS |

## 2. File-level findings

FACT = source facts; STATIC = source-derived implication/countermodel; HYPOTHESIS = research model; no runtime claims. Related file indices are dependencies, not new dispositions.

### 0 — .claude/settings.json
FACT: allowlist includes broad Gradle, codegraph, gate, database-pull and origin push patterns, selected Git reads; deny patterns destructive push; UserPromptSubmit and Bash PreToolUse command hooks to 914/917. STATIC: permission patterns are not a semantic sandbox; actual effect depends on host matching, hook invocation and interpreter. Allowed Gradle task may run arbitrary build logic, read-only-looking command may have host side effects; no security assurance from string allowlist. Deny/allow precedence and external host behavior not executed. Scope is developer agent, not SidrOS runtime. Combined guard is a policy composition problem; CP66 shall analyze complete scripts, including parsing and failure paths. Distinguish user approval of command family, target and effect. No attempt to bypass guard.

### 1 — .codegraph/.gitignore
FACT: wildcard ignores directory contents, exception itself. STATIC: local graph/daemon data excluded from untracked discovery, but tracked files not retroactively removed and ignore is not access control. Local index freshness and identity not established by absence in Git. Independent states with same repo tree may have different graph answers. Research relevance: observation cache with explicit provenance/version; no claim CodeGraph semantics.

### 2 — root .gitignore
FACT: excludes IDE/Gradle/local.properties/build and native/compiler output patterns. STATIC: scope includes root and nested build, not all sensitive or generated data; tracked files remain tracked, ignoring doesn't enforce confidentiality or reproducibility. Local properties can change build without source SHA change. Reproduction must name environment and artifact hashes; not infer hygiene guarantee from patterns alone.

### 3 — .kodik/hosting.toml
FACT: managed local hosting-analysis state, analyzing, hostable=false; blank deployment/runtime/commands, empty env/blockers, machine-specific absolute workspace and historical timestamp. STATIC: hostable=false in unfinished analysis is not proof of mathematical impossibility of hosted SidrOS; empty blockers not success. Same source cloned elsewhere invalidates path. No deployment performed. Distinguish environment-specific diagnostic from capability theorem and avoid propagating local path into portable architecture.

### 5 — .mcp.json
FACT: local stdio codegraph executable; context7 stdio through npx -y package name without version pin. STATIC: same Git SHA does not fix executable identity, npm resolution or remote data. Configuration names server but does not prove trust, permission scope, data minimization or response correctness. npx resolution may vary by time/cache/registry. Reproduction demands pinned executable/dependency and declared authority; no external executable run.

### 8 — app/proguard-rules.pro
FACT: Hilt/Dagger, Worker, Room DB/entities/DAOs, serializer metadata/Companion, ONNX and Ktor keep/dontwarn rules. App7:78–82 enables release minification/resource shrinking and uses this file. STATIC: broad keep/dontwarn patterns preserve/suppress declared class categories, not formal compatibility or safe runtime behavior. Unused rules can outlive removed runtime module (ONNX rule plus absent data:ai-local tree below). Suppressing warnings does not resolve missing class; success in debug doesn't imply release equivalence. Need separately observed release build and reflected invocation behavior; no R8 executed.

### 106 — baselineprofile/build.gradle.kts
FACT: Android test/Kotlin/baseline plugins, SDK compile37 target36 min28, arm64-v8a, explicit target :app, asset filters for other trace binaries, Java17, JUnit/UIAutomator/macro benchmark dependencies. P7 target and baselineprofile configuration agree in selected snippets. STATIC: instrumentation profile coverage restricted to declared ABI/environment and scenario; compile SDK is not exercised platform range. Asset exclusions and cross-ABI behavior require actual packaging/measurement. Compatibility comments historical, not independently checked latest version. No device/build.

### 107 — BaselineProfileGenerator.kt
FACT: JUnit AndroidJUnit4, one startupHomeReady collects profile of PACKAGE_NAME; pressHome/start explicit LauncherActivity, waits 5 seconds for English text substring, ignores Boolean wait result. STATIC: wait returns false and code proceeds, no assertion that home ready or correct target UI semantics; locale change or screen text mismatch can remain accepted if collection completes. Profile captures scenario, not startup time or all runtime paths. Distinguish measurement event, scenario success and actual performance. One test declaration; no experiment.

### 108 — root build.gradle.kts
FACT: plugin aliases apply false, Kotlin Android/JVM/MPP/serialization/compose/kapt, Android app/library/test, baseline, KSP/Hilt co-declaration. P905 catalog declares versions; 911 sets repositories. STATIC: plugin declaration without applying isn't runtime dependency guarantee, shared classloader intent not established by source comment. Version selection and actual dependency graph depend on Gradle resolution; no Gradle sync or external compatibility validation.

### 339 — data/ai-cloud/build.gradle.kts
FACT: Android library/Kotlin/serialization, SDK37/28 Java17; core/common+domain, coroutines, JSON/Ktor Android; mock transport and core/testing test-only; SSE dependency absent. P340/341 HTTP and streaming implementation use these interfaces. STATIC: Android transport binding confines this adapter, not domain contract; mock engine doesn't establish platform network behavior (CP64). Dependency declarations do not certify no transitive network provider or no additional egress. Provider independence at domain level does not prove host-independent actual execution.

### 769 — feature/assistant/build.gradle.kts
FACT: Compose, Hilt/kapt, resource-aware JVM tests, SDK37/min28 Java17; core/common/core/ui/domain direct module dependencies; no direct feature/data; Robolectric/Compose test manifest debug. STATIC: syntactic direction holds for declared project edges, not all transitive/reflection/DI effects; JVM semantic tests and Android rendering differ. No external app data authorization guarantee from graph. Relevant CP60–63.

### 785 — feature/launcher/build.gradle.kts
FACT: same direct module direction and Compose/Hilt test harness, with launcher namespace. STATIC: structurally matching configuration does not prove equivalent behavior or shared runtime state; shared UI/domain may mediate dependencies. Test/debug manifest and resources not release evidence. Host adapter and interface separation useful, not proof of OS portability.

### 881 — feature/settings/build.gradle.kts
FACT: similar Compose/Hilt with appcompat additional; no direct app/data/feature module; comment says WorkManager resync through domain SuggestionScheduling. CP64 193/52/53 distinguishes calls and effects. STATIC: dependency inversion removes declared compile edge, not causal effect on external scheduler; port contract must encode relevant effect/authority. Same unit harness does not prove end-to-end scheduling. No Gradle graph resolved.

### 888 — SettingsLabels.kt
FACT: theme SYSTEM/LIGHT/DARK and accent GREY/GREEN/AMBER mapped to resource IDs, wrappers use sidrString or raw value. Dependency 890 constants system/light/dark/grey/green/amber match exact six branches. STATIC: total mapping over six known keys, fallback total over strings but comment "never blank" false for empty string input; no guard. Unknown key may expose identifier rather than localized meaning. Separate persistent identity, localized projection and semantics; duplicate or misleading translated labels possible without ID collision. No runtime Compose test; resource correctness not inferred from identifier name.

### 902 — feature/suggestions/build.gradle.kts
FACT: lightweight Compose Android library, core/common/core/ui/domain direct dependencies, no Hilt/kapt or unit test harness declared here. STATIC: smaller direct dependency set doesn't prove privacy, resource isolation, correct suggestions or no other tests elsewhere. Domain port and outer wiring responsible for provenance and authority, CP64.

### 904 — gradle.properties
FACT: heap 2048m UTF8, parallel/cache on; AndroidX, nontransitive R, buildconfig false; builtInKotlin=false and newDsl=false explicit compatibility choice, official style. STATIC: parallel/caching can change build scheduling and reused results; reproducibility demands sound inputs/cache key and environmental control. Disabling built-in DSL reflects migration constraint, not eternal need. P905 pinned declared versions 9.3.1 AGP / 2.4.10 Kotlin / 2.3.11 KSP / 2.60.1 Hilt; no external latest or compatibility claim.

### 910 — root libs.versions.toml
FACT: comment-only stub names actual gradle/libs.versions.toml (905); no independent entries. STATIC: filename existence isn't catalog contract; tooling scanning root only may infer empty/missing dependencies. Source-of-truth path and consumer resolution needed. No duplicate catalog contents here.

### 912 — codegraph-prompt-hook-cases.json
FACT: parse succeeded; 13 records, 8 skip, 5 run. Covers machine/session notification markers, pasted content, skill load, empty/conceptual, CamelCase/snake_case/path/backticks/package. P913 reads cases with jq and sends synthetic cwd; P914 uses text markers and regex then invokes codegraph or exits. STATIC: test classification labels intended cost/selection behavior, not semantic need for code context. A genuine request containing marker may be suppressed; tokenless real reference may need retrieval. Same input string can represent quoted data or actual intent. Full hook/test source pending CP66; no run; no claims all expected cases pass.

### 915 — guard-bash-cases.json
FACT: parse succeeded; 48 records, 25 pass, 23 block. Covers ordinary push, destructive push classes, Gradle instrumentation and masked output, destructive device commands, safe read/install and false-positive boundaries. P916 compares exit code 2 to block; P917 extracts command, splits and applies patterns; full guard research deferred to CP66. STATIC: finite fixture acceptance not equivalence of command policy, shell execution can depend on environment and expansion; test labels distinguish lexical forms but no evidence actual effective behavior or host enforcement. Comments with changing owner policy are historical intent, not current authorization. No commands in fixtures executed, no device touched.

### 922 — labels.json
FACT: JSON internal consistency verified programmatically: seven index_to_label entries, label_to_index inverse and num_labels match; order LAUNCH_APP, SEARCH, OPEN_SETTINGS, SHOW_APPS, HELP, OPEN_ASSISTANT, UNKNOWN. CLEAR intentionally absent per comment. 931:41 LABELS same order, 63 logits size; referenced Kotlin NluLabel.kt and OnnxModelSpec absent in recursive source tree (also no ai-local or WordPieceTokenizer path), 911 includes ai-cloud only. STATIC: internal contract agrees with training script but no current Kotlin runtime counterpart to validate. Historical/dormant artifacts cannot prove active local NLU, and ordering mismatch warning remains logically valid only if consumer exists and uses argmax index. No retraining/export. Source of truth claim unresolved at pinned revision, not missing registered source.

### 928 — golden_tokenization.json
FACT: maxLen12, seven cases: simple words, subword, accented text, punctuation, unknown, whitespace/case, long input truncated. Programmatic static comparison against 933 (27 vocabulary lines): all input_ids, attention_mask, token_type_ids lengths 12; each ID equals token index or PAD index after tokens; mask ones on listed tokens then zeros; type IDs all zero, 7/7 consistent. No tokenizer invoked. Case open camera and case/space variant same vectors; long input removes suffix. STATIC: these are internal fixture consistency checks, not tokenizer conformance, runtime inference or intent equivalence. Distinct commands with identical normalized/truncated token vectors may need distinct intents; no decoder recovers lost suffix. Fixture vocabulary not actual model vocabulary proof; absent runtime path as above. 926 generator and 929 text twin pending.

## 3. Findings and research synthesis

F65-01 developer permissions are host-interpreted policy, not semantic authority enforcement (0/5/912/915).
F65-02 ignored files and unpinned environment break source-SHA sufficiency for reproducibility (1/2/3/5/904).
F65-03 release shrink behavior not implied by debug tests or keep/dontwarn declarations (8).
F65-04 startup readiness wait result not asserted (107), measurement adequacy gap.
F65-05 direct dependency direction is not transitive/effect noninterference proof (339/769/785/881/902).
F65-06 raw settings fallback may be blank for empty input (888); ID != localized semantics.
F65-07 fixed declared toolchain versions do not prove resolved graph or compatibility (108/904/910).
F65-08 lexical hook case sets finite, intended labels and current behavior distinct (912/915).
F65-09 NLU consumer references absent in pinned tree; internal label table/training order match but current runtime contract not verified (922).
F65-10 tokenization representation noninjective; fixture vectors consistent, no actual model/tokenizer conformance (928).

## 4. Mathematical formulations (STATIC/HYPOTHESIS)

M65-01 — policy semantic soundness. Let syntactic command x, host environment e and trace T(x,e), forbidden predicate B over traces. A syntactic guard G is sound for permitting actions iff for all admissible x,e, G(x)=allow implies no forbidden T(x,e). If host interpretation nondeterministic quantify every admitted trace. Equivalently, allow only command classes whose possible effect set lies inside policy. Observational equivalence of strings is inadequate when environment can change effects; finite fixtures cover neither all strings nor all worlds. A conservative guard may reject safe commands; completeness separate. This is CP62/63 authorization fiber criterion applied to development policy, not proof of actual hooks. CP66 must inspect parsing, host contract and failure modes separately.

M65-02 — reproducibility as function with hidden parameters. Build/evaluation result b=F(s,d,e,c), source tree s, resolved dependencies d, environment e, cache state c. Source-only determinacy iff F constant on admissible fibers of projection to s. Same s with different executable resolution or local properties can yield different b. Sufficient conditional route: fixed authenticated inputs, deterministic F, cache observational equivalence, documented environment. No empirical deterministic-build claim. Cache identity must include all semantics-relevant inputs; CP64 temporal state and CP60 observation factorization.

M65-03 — dependency topology vs causal reachability. Compile graph G_c and runtime effect graph G_e are distinct relations. Absence of direct edge f→d in G_c does not imply no path in G_c or G_e. Construct f→port, outer adapter implements port, dispatch leads to d; syntactic acyclicity may coexist with effect. To prove noninterference for protected state H require all allowed causal traces preserve H under stated authority, not only edge direction. Domain port boundaries may support such proofs but require contracts. CP64 scheduling and transport examples.

M65-04 — measurement adequacy. Let W represent readiness predicate, T trace, O measurement outcome. If collection success does not require W (107 wait Boolean ignored), there is a possible trace with not W and successful collection under harness behavior allowing it. Then O success not sufficient readiness witness. Claim conditional on harness no other independent check; no measured counterexample. Add independent readiness/effect observation or narrow property; CP63 model of oracle sufficiency.

M65-05 — representation contract. Let class set L, training bijection b:L→{0..n−1}, consumer decoding d. Correct interpretation of every possible index iff d∘b=id_L (on class set); inverse existence requires injectivity of b. Source JSON self-inverse verified, Python list agrees; runtime d absent in pinned tree, no transfer. More general tokenizer τ:strings→vectors; a desired intent property I factors through τ iff I constant on τ-fibers. Case/space equivalence intentional only when goal semantics invariant; suffix truncation counterexample if omitted suffix changes goal. Distinguish label ordering, tokenization, classifier correctness and authorization.

M65-06 — stable identity and display. Let persistent key k and locale l, display D(k,l); stable semantic identity must depend on k and declared semantics, not display equality. For display-only selection, necessary/sufficient identifiability is distinct relevant semantic classes have disjoint display fibers in admitted locale/state. Fallback D(k,l)=k guarantees nonblank only if k nonblank (counterexample empty unknown key); totality is not quality. Links CP60 UI and CP63 authorization.

## 5. Limits and accounting

Static analysis and deterministic in-memory JSON/array consistency checks only (FACT of computation, not execution of repository programs). No Gradle sync, build, instrumentation, external MCP/npm command, Bash fixture execution, NLU runtime/export, external version verification, literature priority or mechanized FORMAL. Production/dependency excerpts selected; CP66 tools still pending despite limited dependency rereads. No code/config fixes or architectural decisions. LSM connection conceptual: source projection and representation fibers delimit information; no formal cross-theory equivalence.

New dispositions: 0,1,2,3,5,8,106,107,108,339,769,785,881,888,902,904,910,912,915,922,928.
CP64 892 +21 = 913/935 (97.65%); CODE_PASS 859, ARTIFACT_PASS 54, partial 0, pending 22 (2.35%). Exclusions 335 unique, CP41 residual 357−335=22.
CP66 tools 14: 908,909,913,914,916,917,918,919,920,926,927,930,931,932.
Then data 4: 921,923,924,925; text 4: 4,13,929,933. Do not treat dataset/large profile as PASS without full retrieval. AR0.1 OPEN, no acceptance.

Publication: exact parent, only new CP65 document, compare candidate and update with nonforce expected parent; verify source/register/previous checkpoints.
