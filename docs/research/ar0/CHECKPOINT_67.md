# CHECKPOINT 67 — Final corpus: dataset semantics and baseline-profile provenance

AR0.1 OPEN. Final primary file package complete, not independent acceptance or proof of product correctness.

## 1. Provenance and method (FACT)

Source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; tree ca0458ba95715779b98728eb9c06a22cd4acc1f1; parent f9e8c5f2a5745a38faaac7bdc9a74c0a68bec1f1, tree 5a8d022d99c0f3a5418abc360dcf94323ffc2393; register 708151990a65855e8093094fe9f07be4ed46020f; CP66 c4a7b88c2f13577be401ecdba8199e7a5b3e02fc. Entry branch matched. Source→parent compare 65 ahead/0 behind, exactly 65 added checkpoint docs. All 8 CP66 residual indices selected. All source texts retrieved in full at pinned SHA, including 1,905,793-byte baseline profile. API returned blob identity and measured UTF-8 bytes matched each registered tuple. Total 3379271 bytes. No independent Git-object hash recomputation. Mode/path checked against CP65 full source-tree reconciliation. All rows of large files processed programmatically in memory; selected semantic anomalies inspected directly. This is complete structural/content scan, not individual native-language annotation review or runtime profiling. No repository code executed. New dispositions:

| Index | Path | Blob SHA | Bytes | Mode | Full lines | Disposition |
|---:|---|---|---:|---|---|---|
| 4 | .kotlin/errors/errors-1781512088972.log | 1219b509f098479c6674bbb228c2331631ac72f9 | 185 | 100644 | 1–5 | CODE_PASS |
| 13 | app/src/main/baseline-prof.txt | 6ff80478b1b5dacc3fa4d5c773a07e1aa7cc6772 | 1905793 | 100644 | 1–18863 | CODE_PASS |
| 921 | tools/nlu/data/intents.jsonl | 7ca4272709e7dd6e186965715a24327929f0ba00 | 736137 | 100644 | 1–3332 | CODE_PASS |
| 923 | tools/nlu/data/test.jsonl | 6ae6665356c9913db28e966fe000751b8fe89a70 | 165594 | 100644 | 1–745 | CODE_PASS |
| 924 | tools/nlu/data/train.jsonl | 45af55cb4203c00b2e6f58c790b727b7d11c8979 | 393460 | 100644 | 1–1784 | CODE_PASS |
| 925 | tools/nlu/data/val.jsonl | c67d38c07f1fd1ac091a210effeef337ef057337 | 177083 | 100644 | 1–805 | CODE_PASS |
| 929 | tools/nlu/golden_tokenization.txt | 21e462ccfe53652492b253692d0ba19cd51fbd1b | 885 | 100644 | 1–9 | CODE_PASS |
| 933 | tools/nlu/vocab.mini.txt | 8e9a871d70f2103d5519317381d4ab73cf6277fb | 134 | 100644 | 1–28 | CODE_PASS |

Line positions are newline-split, including terminal empty positions where present. 13 ends without LF, 18,863 actual rules. 921/923/924/925 each final LF, actual rows one less than ledger line positions.

## 2. Primary text and profile

### 4 — Kotlin error log
FACT: five newline-split positions, Kotlin version 2.0.21, daemon unexpectedly terminated at startup attempt #1 with exit code 0 while output says ready. Current catalog 905 declares Kotlin 2.4.10 (CP65). STATIC: dated/stale diagnostic not current toolchain failure evidence. Contradiction of process exit success and service readiness exemplifies event-typing: code 0 and readiness text do not establish liveness or usable daemon. No complete environment, timestamp interpretation, actual failure cause or reproduction. Root ignore patterns do not remove already tracked log. No change.

### 13 — baseline-prof.txt
FACT full scan: 18,863 distinct nonempty rule lines, no comments; 4,242 class-only rules (distinct classes), 14,621 method rules (distinct method targets), 4,253 distinct owner descriptors. No duplicate lines or method targets. Flag counts none=4,242, SP=14,582, HSP=5, P=34. All match checked restricted syntax: H/S/P prefix, owner L...;, optional method name, parentheses with descriptor sequence and nonvoid/void return descriptor. This is shape check, not full Android profile parser validation. 102 namespace buckets (androidx/kotlinx first two path components; com/org/ai first three except com/sidr/launcher as unified group). Top: androidx/compose 10,824 (2,190 classes, 8,634 methods); kotlinx/coroutines 1,532 (326/1,206); com/sidr/launcher 1,089 (315/774); androidx/datastore 942; androidx/work 814; androidx/navigation 528; androidx/lifecycle 411; kotlin/collections 264; androidx/collection 249; androidx/core 245; androidx/activity 227; androidx/emoji2 203; androidx/room 200. Rule cardinality is not invocation frequency or importance.

FACT: 110 rules contain com/sidr/launcher/data/ailocal/ descriptor reference, including 80 owner rules (23 class,57 method); 1 owner rule ai/onnxruntime/OrtException. Example 13 refers to SidrLauncherApp.getModelManager returning former data/ailocal/provision/ModelManager and OnnxIntentClassifier with OnnxModelSpec. CP65 recursive source tree has no data/ai-local, NluLabel, OnnxModelSpec, WordPieceTokenizer paths; settings.gradle.kts excludes module. Current baseline profile generation in 107 waits for English text but ignores wait result. STATIC: concrete stale-reference evidence across pinned source and profile; profile could be historical or built from different source/dependency configuration, exact provenance not established. Do not infer current installed binary contains those classes from profile strings. Profile entries not runtime call graph, executed coverage, timing or current supported capabilities. Generated names and dependencies not one-to-one source-file mapping, cannot infer all absent names are stale. Build/R8/ART may ignore or rewrite unmatched references; exact behavior not checked. No profile generation or binary execution; need build identity, generation revision, device/workload, validated rule mapping and measured effect before performance claims.

### 929 — golden_tokenization.txt
FACT: maxLen header 12, seven rows of base64 UTF-8 input and token/ID/mask/type fields. Independently reconstructed complete flat text from CP65 JSON 928 with standard base64 encoding and space-joined arrays, including final LF; byte-for-byte equality with source 929. Thus two serialized representations agree for all seven cases, not two independent experiments. No Kotlin consumer in source tree. STATIC: serialization consistency is weaker than tokenizer semantic correctness; both derived from same generator 926, common oracle. Case/space and accent normalization, OOV and truncation are lossy. No generator executed.

### 933 — vocab.mini.txt
FACT: 27 distinct tokens, indices by line; first four PAD=0, UNK=1, CLS=2, SEP=3; whole words and ## continuation tokens, punctuation. CP65 7/7 ID and mask checks. STATIC: small fixture exercises intended paths, not multilingual coverage or real embedding alignment. No actual model vocabulary verified; source lacks runtime consumer. Duplicate special-token index would be semantic error despite valid file text; none in this fixture.

## 3. Full data scan (921,923,924,925)

FACT: parse every nonblank JSONL line; all 3,331 master and 3,331 split records valid JSON, exact field set text,label,lang,split,source,reviewed,family_key,model; checked nonempty text, enum labels/lang/split/source, Boolean reviewed, nonempty string family_key, nullable/string model. Zero schema violations by this stated predicate. No claim language tags or label meanings validated by schema. Every text NFC normalized and trimmed as stored. Master and concatenated train/val/test exact full-record multiset equality (all eight fields in fixed order), 0 missing/extra rows, no exact duplicate full rows; every split field agrees with filename.

| File | Rows | Seeds | Generated | reviewed=true | Families | NFC duplicate excess | folded duplicate excess | folded conflicting-label groups | max word proxy +2 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 921 master | 3331 | 288 | 3043 | 288 | 400 | 1 | 66 | 4 | 46 |
| 924 train | 1783 | 288 | 1495 | 288 | 344 | 1 | 34 | 3 | 10 |
| 925 val | 804 | 0 | 804 | 0 | 28 | 0 | 0 | 0 | 46 |
| 923 test | 744 | 0 | 744 | 0 | 28 | 0 | 0 | 0 | 27 |

Fold here = NFC trim, Unicode default lowercase, NFD remove Mn, collapse whitespace; diagnostic abstraction, NOT actual runtime tokenizer or exact Python/HF equivalence. NFC duplicate excess = rows minus unique NFC trimmed texts. One duplicate text in master and train (seed telegram in en/tr, same label); no conflicting NFC label group. All seeds reviewed=true and all generated reviewed=false. Review flag indicates recorded provenance assertion, not independent expert review. 91.35% generated/unreviewed. No row above word-count proxy threshold48; actual WordPiece length/UNK not verified (real/pruned vocabulary absent). 400 distinct family keys, 112 generated families and 288 unique seed keys, no family spans multiple label/lang cells. Largest generated families 44 rows (more than nominal per-call 22); repeated call grouping or over-generation possible, exact history not identified.

### Counts per label × language (FACT)

Order of columns en,ar,tr,ru for each split. Labels ordered by 922/931/932.

| Label | Master en/ar/tr/ru | Train | Val | Test |
|---|---|---|---|---|
| LAUNCH_APP | 127/161/165/152 | 78/80/90/75 | 24/40/38/39 | 25/41/37/38 |
| SEARCH | 147/182/171/158 | 82/94/84/88 | 34/44/43/38 | 31/44/44/32 |
| OPEN_SETTINGS | 105/141/150/137 | 52/65/76/71 | 29/35/41/34 | 24/41/33/32 |
| SHOW_APPS | 134/161/82/78 | 76/79/42/46 | 33/42/20/18 | 25/40/20/14 |
| HELP | 91/97/92/92 | 50/54/54/54 | 22/22/19/20 | 19/21/19/18 |
| OPEN_ASSISTANT | 86/90/84/85 | 49/48/46/49 | 21/20/19/21 | 16/22/19/15 |
| UNKNOWN | 94/95/94/80 | 54/51/49/47 | 22/22/22/22 | 18/22/23/11 |

Every master cell above 932 minima (30 non-UNKNOWN,20 UNKNOWN); no class above85% one language (counts table); val/test each cell ≥10. Record count quotas hold, not independent semantic sample count.

### 921 — master corpus
FACT: 3,331 records, 288 seeds and 3,043 generated; model counts null288, gemini-2.5-flash-lite727, gemma-3-27b-it695, qwen3-235b-a22b853, gemini-2.5-flash768 (full slugs in source). Contains at least two clear model-output prose records mislabeled as Turkish SEARCH utterances: long English explanatory paragraphs beginning "The utterances incorporate Turkish agglutination" (val, word proxy46) and "(22 utterance: weather, locations, recipes" (test). Both within proxy threshold; source generator accepts content/reasoning and labels requested cell without semantic check (927). These are concrete content defects rather than hypothetical parser concerns. Four diagnostic folded-label conflicts (see below), no full native-language annotation performed. STATIC: schema validity/quotas do not entail target language, user utterance or correct intent. Master exactly agrees with current splits but current ontology and provenance not established.

### 924 — training corpus
FACT: 1,783 rows, all seeds plus 1,495 generated (727 gemini-2.5-flash-lite,768 gemini-2.5-flash); 344 families. No exact full-row duplicates, one NFC duplicate text (different lang). 34 folded excess, three folded conflicting-label groups within training. STATIC: multiple labels on same normalized observation create a representational conflict for any classifier using this fold alone; not proof actual runtime tokenizer is identical. Seeds all in train, no independently reviewed held-out set. Training support defined by historical 7-class task not current agent action space.

### 925 — validation corpus
FACT: 804 generated rows, 28 families (one per label/lang cell), models gemma-3-27b-it377, qwen3-235b-a22b427. No internal NFC/fold duplicate or folded label conflict. One clear English meta-response in Turkish SEARCH, val. No reviewed rows. STATIC: validates generalization to specific other synthetic generators, not real user distribution. Selection by family key aligns with model identity. Validation data cannot serve as independent human ground truth.

### 923 — test corpus
FACT: 744 generated rows, 28 families, models gemma-3-27b-it318, qwen3-235b-a22b426. No internal NFC/fold duplicate or folded label conflict. One clear English meta-response in Turkish SEARCH, test. No reviewed rows. STATIC: one family per cell, correlated samples from a generation call or repeated key; row-based independence not established. Test and val share two generator identities but separate family keys. Train generated model set disjoint from val/test generated model set, intentional or incidental via lexical ordering; confounds source/model distribution with split. No measured classification accuracy, no inference from counts.

### Pairwise leakage and conflicts (FACT)

| Split pair | Exact text intersection | NFC text intersection | Family key intersection | Full row intersection | Diagnostic fold intersection |
|---|---:|---:|---:|---:|---:|
| train/val | 0 | 0 | 0 | 0 | 16 |
| train/test | 0 | 0 | 0 | 0 | 11 |
| val/test | 0 | 0 | 0 | 0 | 5 |

32 distinct fold groups cross split; 1 with conflicting labels. Four conflicting master fold groups, actual data:
- Turkish "bugün hava nasıl" SEARCH train vs "Bugün hava nasıl" UNKNOWN val (case-only change).
- "Hesap makinesini aç" LAUNCH_APP train vs lowercase version UNKNOWN train.
- "Uygulamaları aç" LAUNCH_APP train vs lowercase version SHOW_APPS train.
- "Uygulamalarıma bak" LAUNCH_APP train vs lowercase version SHOW_APPS train.

All four differ only by case, so even default lowercase (without accent stripping) merges them. Diagnostic overlap 32 is not necessarily semantic leakage for every group; normalized equivalence is a reproducible warning. One exact conflict in case-insensitive interpretation across train/val and three in train establish label nonconstancy on case-fold fibers. Example additional fold pairs include "talk to ai" train/val, "youtube acılsın" train/test, "flights to rome next week" val/test under declared transform. No exact row/family overlap; preserve this positive result and distinguish CP66 potential defects from actual corpus state. No independent semantic near-paraphrase classifier or human evaluation. No exact model tokenizer inferred.

## 4. Findings (10 groups)

F67-01 stale Kotlin diagnostic version, exit 0 != readiness (4). F67-02 baseline profile references former ai-local module (13, CP65), provenance unresolved. F67-03 profile rule count != execution frequency, current build coverage or performance (13). F67-04 flat and JSON golden agreement is shared representation, not independent reference proof (929/928/926). F67-05 mini vocabulary internally unique, no actual model identity proof (933). F67-06 full master/split record and quota/known family consistency holds (921/923/924/925), positive invariant. F67-07 two concrete non-utterance English meta-responses tagged Turkish SEARCH in held-out records (921/923/925). F67-08 folded intersection32 and conflicting-label groups4, one across splits; exact/NFC/family checks do not capture them. F67-09 91.35% unreviewed generated, all held-out unreviewed; generated train and held-out disjoint model identities, evaluation confounding and independence unproven. F67-10 actual token-length/UNK/label/intent semantic adequacy not established by proxy/schema and obsolete consumer reference.

## 5. Mathematical formulations (STATIC/HYPOTHESIS)

M67-01 — lower bound for representation conflict. Let dataset D multiset (x,y), observation tau(x), deterministic classifier h(tau(x)). For each fiber u let n_{u,y} count labels. Minimum possible number of errors on D over all such h equals sum_u (sum_y n_{u,y} − max_y n_{u,y}), by independent majority choice per fiber; lower bound applies without assuming model capacity or learnability, and weighted variant analogous. For four observed distinct conflicting case-fold fibers each has two distinct labels, so at least four dataset errors for any classifier using only case-fold representation (conditional on these labels as target, not actual semantic truth); 4/3331≈0.120% lower bound. Cannot claim actual runtime errors, consumer absent. For single cross-split conflicting pair, fitting train label at that fiber forces val error if deterministic case-insensitive. Links CP65 representation factorization and CP66 split leakage.

M67-02 — exact partition vs observational independence. Full-record multiset partition equality, disjoint family keys and NFC text sets proved for actual data by complete scan. For observation equivalence tau, no leakage in tau sense iff images tau(D_i) pairwise disjoint. Counterexample measured 32 common folded fibers despite exact disjointness. Stronger semantic paraphrase independence requires a validated relation, not any arbitrary normalization; not established. Exact grouping necessary for a narrower property, insufficient for stronger. CP62/LSM observation distinction conceptual.

M67-03 — provenance-conditioned evaluation. Let data generation model M and split S, label Y, text X; train and held-out generated supports of M disjoint in this corpus. Observed error E[L|S=test] estimates loss under test distribution only given independence/representativeness assumptions. Without identified target user distribution P*, no general bound on E_{P*}[L] follows from synthetic score alone: two target worlds assign mass to different error fibers but same test data. Stratify by family/model/lang and independently reviewed real tasks; correlation reduces effective independent units, no numeric effective sample size claim without covariance. Distinguish model transfer test from human-domain validation.

M67-04 — artifact provenance vs syntax. Let profile A generated by build b, workload w and runtime e via process P(b,w,e). Syntax predicate Valid(A) and stored identity hash do not entail b=b_current or that A improves runtime. Same valid string list can derive from distinct builds/workloads; stale references demonstrate a discrepancy to resolve. Necessary evidence for current provenance: authenticated generation inputs and matching identity or verified mapping; actual improvement requires controlled comparative measurement. Same as CP64/66 effect separation. No performance claim.

M67-05 — representation equality vs independent witness. Serialize common vector object z into JSON j(z), flat f(z); equality f(decode(j(z)))=stored flat checks compatibility of encodings on current fixture, not correctness of z relative to reference tokenizer. If both encodings derive from same incorrect z, check passes. Need independent semantic oracle with property reflection, CP63/64. Distinct serialized formats do not add semantic information when one factors through other. LSM relationship conceptual only.

## 6. Accounting and limitations

New dispositions 4,13,921,923,924,925,929,933. CP66 927 +8 = 935/935 (100.00%); CODE_PASS 881; ARTIFACT_PASS 54; partial 0; pending 0. CP41 residual 357−357=0 (incremental accounting; full historical independent disposition reconciliation still required). Source texts full byte-length retrieval checked; deterministic in-memory scans of every JSONL row and profile rule, no execution of repository scripts or binaries, no local Gradle/ART/ONNX or external provider; no native-language expert exhaustive review, current classifier evaluation or actual tokenizer verification. No literature review, mechanized FORMAL, no claim originality. No repairs. All original source and prior research documents unchanged.

Primary corpus coverage complete; AR0.1 remains OPEN pending full historical reconciliation, synthesized defect/invariant/obligation catalog, external reference/binary provenance audit and independent fundamental scientific/technical review plus owner decision. No AR0.2. Publication exact parent only new CP67, candidate compare, nonforce expected-head update and post verification.
