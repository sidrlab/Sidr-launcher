# AR0.1 — checkpoint 55: semantic localization, observation distinguishability and translation boundaries

## 1. Provenance and scope

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; parent 3e84d2775d07919c7b833508903926e0c6bf1130, tree e429a4363e0cb848c6497e047d8e4b9936085aaa. Live SidrOS matched; source-to-parent 53 ahead, zero behind, exactly CP02–54 added. SOURCE_REGISTER.tsv 708151990a65855e8093094fe9f07be4ed46020f at both refs. CP54 blob 8fb8d8080b813334a7477ef8b3d28fe5f2b64d50. Reconstructed 357 CP41 appendix tuples against 935 rows, no path/blob mismatch; 110 unique exclusions (CP50 §6 95, CP51 eight, CP52 two, CP53 four, CP54 one), all in appendix, 247 pending. Extend the prioritized 97–99 batch to adjacent 100–101 and their production seam and locale configuration (230,68), a coherent bounded localization group. No normative or architectural change.

## 2. Full primary reads (FACT)

All complete pinned UTF-8 contents fetched; returned SHA and exact byte count matched immutable register. Positions include final empty newline position. 836 positions, 42,517 bytes, 11 annotated methods read, zero executed.

| Index | Path | Blob SHA | Positions | @Test | Status |
|---:|---|---|---|---:|---|
| 97 | app/src/test/java/com/sidr/launcher/i18n/DomainIdentifierLeakGuardTest.kt | 2b68278570397a156ec5aca42272c1f5f44feebe | 1–182 | 3 | CODE_PASS |
| 98 | app/src/test/java/com/sidr/launcher/i18n/HardcodedUiTextGuardTest.kt | 78ec25382db49bfcc92614248695fedc0c16cd23 | 1–214 | 3 | CODE_PASS |
| 99 | app/src/test/java/com/sidr/launcher/i18n/LocaleCompletenessGuardTest.kt | 6efc3d356c0a12db23b5006183829ff4626776b9 | 1–267 | 3 | CODE_PASS |
| 100 | app/src/test/java/com/sidr/launcher/i18n/StepStateWordDistinctnessGuardTest.kt | dbd7327ba7d228b6af284900f5b86ce00ca51116 | 1–53 | 1 | CODE_PASS |
| 101 | app/src/test/java/com/sidr/launcher/i18n/StringSeamGuardTest.kt | c46e5b01757d90548e3a8ade1304213b38a6e96d | 1–42 | 1 | CODE_PASS |
| 230 | core/ui/src/main/java/com/sidr/launcher/core/ui/i18n/SidrStrings.kt | c7a8354a6169517cf068385e66cb0dcaeb26f83f | 1–71 | 0 | CODE_PASS |
| 68 | app/src/main/res/xml/locales_config.xml | 49b86dcc53b5100edf6e97dca0800375a53d32eb | 1–7 | 0 | CODE_PASS |

Pinned dependency evidence, not counted as new primary dispositions (indices resolve full paths through registry):

| Index | File | Blob SHA | Evidence positions |
|---:|---|---|---|
| 7 | app/build.gradle.kts | f3f5870b9617f27ea8c1c712e85fb9e61623f86d | 219–239,501–526 |
| 806 | AgentSessionPresentation.kt | 7ed9f5befd03ef63c6e5ca6b1921498d7654e086 | 510–525,569–597 |
| 889 | SettingsScreen.kt | 1812a0119332a4dc84ec5ed8be3a4d275fff2029 | 84,196–199 |
| 816 | feature/launcher/src/main/res/values-ru/strings.xml | 6e7f1333e1fa82bd0da4f465839715fa55b766de | 155–162 |
| 818 | feature/launcher/src/main/res/values-tr/strings.xml | cfbe941c5d7d358970cd3500a5d43b50e9c33887 | 155–162 |
| 820 | feature/launcher/src/main/res/values/strings.xml | 02d88aca3950e9765e27751da5df2e53bd77cf06 | 228–235 |
| 911 | settings.gradle.kts | 10e6d80a5d9e6978c9322f000148e60c326d8395 | module include declarations |

Resource files remain at prior ledger status; only targeted state-key extraction here, not full semantic review.

## 3. Executed static checks (not product experiments)

Reconciled exact inventory and byte counts. Extracted supported locale tags from 68, switcher tags from 889, gate literals from 7; respectively {en,ru,tr}, {en,ru,tr}, {ru,tr}, matching 99:27. Independently extracted eight state string values per locale from pinned 816/818/820; 8/8 raw distinct within each of three locales, 24 entries total. Compared current eight branches of 806:588–597 to eight keys in 100:22–31 by inspection; current mapping uses a separate matching key for every state. This is a bounded positive static result, not a full resource audit, translated semantic evaluation, JUnit run, runtime accessibility or overlay test.

## 4. Findings

F55-01 (HIGH) — Identifier leakage is a semantic dataflow property, not a line-prefix property. FACT: 97:75–87 defines sink and anchored patterns; 124–134 considers only first match per sink regex per line, matching prefixes of RHS rather than parsing whole expression. STATIC: bind raw enum name to a local variable, then pass the variable to display sink; the final sink does not expose the domain projection to the regex. Multiline assignment and a positional Text call similarly evade this oracle; prefix matching also catches name.name.uppercase(), not solely a whole raw expression as KDoc implies. Number toString can be legitimate and matched (explicit exemption 104–107). A single surface can require localized labels, stable protocol identifiers and data-authored names under different policies. No existing undiscovered leakage demonstrated. Links R43-C, R50-C/D, R53-A, R54-E.

F55-02 (HIGH) — Hardcoded text detector is neither language-aware nor syntax-aware. FACT: 98:62–67 checks case-insensitive substrings, 107–129 looks for double-quoted literals with >=2 consecutive letter chars after stripping simple interpolation patterns; 145–163 skips comments and approximates preview nesting by counting raw braces. STATIC: single-letter meaningful labels, strings built outside sink lines, multiline expressions or variable-bound literal may evade; a literal for non-display purpose on same sink line may fail. Braces in string contents or comments can corrupt preview-depth state, and an annotation beginning with @Preview need not be a single simple preview body. Exemption at file granularity (97:122–133,98:86–104,143) suppresses additional unrelated future sites within those files; reason check ensures nonblank text, not semantic authorization or scope preservation. No actual Kotlin parser or runtime finding claimed. Links R44-D, R48-E, R53-A/B.

F55-03 (HIGH) — Meta-coverage inherits shared language blindness. FACT: 97:157–179,98:188–211,99:182–199 each uses same narrow include regex on settings text, then src/main or exact values/strings*.xml. No assertion of nonempty discovered module census; main scan skips missing roots (97:114–119,98:135–140,99:94–95). STATIC: legal include syntax with multiple arguments/whitespace or dynamically computed modules can be invisible to all three; Compose aliasing or alternative source sets can escape @Composable substring check; a non-UI comment with that token may be counted. The current settings file uses simple literal include declarations, not evidence of existing omission from such syntax. Independent copies detect independent editing only within shared observation language; correlated failures remain. Links R46-A/B, R53-A/C, R54-E.

F55-04 (HIGH) — Resource completeness is relative to enumerated filenames and types. FACT: 99:49–83 extracts string map and plural quantity sets from files beginning strings in exact values[-locale] dirs; 92–148 skips missing base files and checks namespace/collision only on base string keys, not plural ids; duplicate keys in map are overwritten; long-tail 150–162 filters length<=3 and warns only for missing string keys. STATIC: a valid Android resource declared in differently named XML or qualified directory can be outside scan; duplicate plural id across modules is invisible to this check; translated-only extra keys, duplicate definitions within a module, plural-item formatting and plural translatable policy are not asserted. Other build tools may reject some malformed resources, so guard false GREEN is not a demonstrated whole-build PASS. No complete resource census here. Links R44-A, R46-A, R49-A, R53-A.

F55-05 (HIGH) — Placeholder-set equality is weaker than format-language equivalence. FACT: 99:47,61,119–126 compares sets from regex %(optional positional index)(single letter), not parsed Java formatter argument signature; plural branch stores only quantities (65–74,136–147). STATIC: %1$s and %%1$s yield same regex match for %1$s, while latter represents escaped percent followed by literal 1$s under formatter grammar; repeated unindexed %s can demand extra arguments while set is unchanged. Width/precision/date suffixes and full format semantics not modeled. Presence of expected plural forms does not guarantee their placeholders or meanings. Conversely semantically compatible changes in formatting representation may alter lexical sets. No formatter run, no claim that such invalid translations currently ship. Links R43-E, R49-B, R50-D, R53-A.

F55-06 (HIGH; bounded positive) — Four synchronized locale lists do not certify reachable language behavior. FACT: current static tags agree (§3); 99:220–264 uses XML attributes, regex over switcher and first build locales list, all converted to sets; 100:35 hardcodes three folders independently. STATIC: comment/unreachable lexical tags may satisfy switcher scan; duplicated tags or wrong resource mapping not excluded by set equality. A coordinated new locale in four sources is not automatically included in state-distinctness test; removing en from both supported lists while keeping other equality constraints need not violate final set difference. Actual device configuration, application locale transition, fallback, and base-resource policy are separate. Links R49-A/C, R50-F, R54-C.

F55-07 (HIGH) — Raw lexical distinctness is not distinguishability of rendered semantic states. FACT: 100:22–49 regex extracts raw XML text and asserts eight distinct values in three directories; 806:569–578 partitions eight states into four markers, 588–597 maps each to separate key. STATIC: different raw XML entity encodings can yield equal decoded words; changing state-to-key mapping can collapse displayed labels while resource strings remain distinct. Swapping meanings preserves injectivity while corrupting semantics; a locale overlay can return same word for multiple keys. Even correct marker plus unique text does not alone prove accessible announcement or interpretation. Positive current static distinctness and branch-key alignment confirmed §3. Links R42-B, R43-C/E, R48-E, R53-A.

F55-08 (HIGH) — String seam's exactness claim is not supported by its lexical oracle or runtime scope. FACT: 101:19–39 only finds two fully spelled Compose resource strings on lines of src/main Kotlin outside seam suffix; 230:43–59 supplies direct fallback and overlay lookup; 69–70 deliberately bypasses overlay for plurals. STATIC: same-package unqualified calls, wildcard imports without fully spelled function names, other resource APIs or strings supplied through external data do not necessarily contain checked strings. Comment mentioning full name can fail even without call. No requirement that seam file itself exist in this test. Thus control of import/call spelling does not imply all user-facing content passes seam; even legitimate seam usage does not imply all content is dynamically translatable. Distinguish singular overlay extension point from complete presentation mediation. Links R44-D, R46-A, R54-D.

F55-09 (HIGH; conditional on future/non-None overlay) — Overlay lookup lacks an explicit contract for formatting, locale and authority. FACT: 230:21–35 lookup accepts only resource entry name and returns nullable String; 45–59 lookup nonnull wins, formatted path uses String.format(Locale.getDefault(),template,*formatArgs), no format validation/catch; 63–70 keeps plurals on resources. STATIC: invalid nonnull template can fail formatting; a template omitting argument can discard necessary intent or warning information even if syntactically valid. Blank or misleading overlay text replaces built-in resource. Process default locale may differ from resource configuration locale; key alone does not explicitly encode locale/revision/namespace, though an implementation may close over them. The default None branch falls directly to Compose resource API and is not evidence of active overlay defect; no supplied overlay, Compose run or runtime crash examined. Links R43-A/C, R44-C, R50-A/D, R54-F.

F55-10 (MEDIUM/HIGH; bounded positive) — Explicit build inputs cover the named lexical read-set, not all semantic dependencies. FACT: 7:501–526 declares repo-wide main resources and Kotlin plus settings and app build scripts. All explicit normal tracked paths read by 97–101 match these declarations. STATIC: this improves invalidation of ordinary lexical checks; it does not ensure discovered set completeness or evaluation against runtime locale, overlay, accessibility or merged resource state. No Gradle task/cache evaluation or empirical mutation repeated. Links R53-C, R54-E.

## 5. Research obligations (HYPOTHESIS; elementary deductions not mechanized)

R55-A — Semantic presentation mediation. Define domain facts x, provenance tags p, display contexts c, rendering events T and allowed representation relation L(x,p,c). A surface invariant requires emitted text/semantics to satisfy L, not merely avoid raw identifier spellings. Define typed channels for protocol ids, resource keys, user/app data, generated text and policy warnings; study transitive dataflow and exceptions scoped to semantic site. Links R43-C, R46-C, R53-A.

R55-B — Localized observation adequacy. For semantic states S and observer profile a, locale l, resource revision v, overlay o, define O_{a,l,v,o}:S→Y, where Y includes the channels actually available to observer. For desired distinction q:S→Q, exact recovery exists iff ker O⊆ker q. Full state recoverability requires injectivity on admitted S; different literal strings need not remain different under decoding/rendering/observation, and injectivity does not ensure meaning correctness. CP55 current lexical positive covers only one projection. LSM conceptual link: preservation of knowability across representation change; no LSM theorem imported. Links R42-B, R46-A, R53-A.

R55-C — Typed format and translation refinement. Model resource template grammar, argument signature sigma, quantity function P_l and semantic relation between source and target message. Require format defined for admitted arguments, preservation of required argument roles and constraints, and quantity-specific output correctness; distinguish lexical placeholder signatures from semantic content. No assumed universal computable translation correctness. Links R49-B, R50-D.

R55-D — Extension safety for presentation overlays. For base rendering B and overlay R, permitted transformations must preserve protected distinctions, authority/risk meaning, argument binding and fallback on invalid/unavailable translation. Explicitly model revision, locale, namespace, provenance and fault behavior; determine what is guaranteed in None case versus extension. Expansion of expression language is not necessarily conservative over user-visible evidence. Links R44-C, R51-E, R53-E, R54-C/F.

R55-E — Census completeness and compositional metaguards. Let actual artifact set U, discovered set D(O), required predicate P on U. Checking all D implies all U only with justified coverage or a proof of irrelevance of U\D for P. Independent guards sharing discovery projection can share blind fibers; study build graph/resource merge and runtime observations jointly, with bounded test/mutation coverage explicitly scoped. Links R53-A/C, R54-E.

R55-F — Semantic locale consistency. Distinguish offered locale set, resource coverage, runtime selection function and user observation; set equality alone is necessary only under stated support policy and insufficient for behavioral equivalence. Define fallback as a possibly partial relation and require explicit observability of degraded language support for critical messages. Links R49-C, R50-F, R54-C.

No originality verdict, formal proof, empirical device or language-model experiment claimed.

## 6. Accounting and handoff

| Category | CP54 | Delta | CP55 |
|---|---:|---:|---:|
| CODE_PASS | 676 | +7 | 683 |
| ARTIFACT_PASS | 12 | 0 | 12 |
| Primary total | 688 | +7 | 695 (74.33%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 247 | -7 | 240 (25.67%) |
| Total | 935 | 0 | 935 |

Residual = CP41 appendix minus CP50 §6's 95, CP51 eight, CP52 two, CP53 four, CP54 one and CP55 68,97,98,99,100,101,230 (117 unique exclusions). CP56: related core/ui guards and seam tests (265,284,285,286), then remaining UI/semantic tests and resources in bounded coherent batches. Reconcile residual before next pass. New chat recommended after CP55 if evidence context is near capacity.

## 7. Integrity and limitations

Only new CP55 document permitted. Exact parent/tree, candidate compare before expected-head nonforce update, verify live head, registry and diffs afterward. FACT literal pinned source; STATIC conditional deductions and literal comparisons; HYPOTHESIS proposed obligations. No EXPERIMENT or FORMAL status, no JUnit, Android build, actual UI/TalkBack, format-engine run, overlay deployment, external translation, full resource corpus review, literature priority review or repair. AR0.1 OPEN; AR0.2 prohibited until completion and owner approval.
