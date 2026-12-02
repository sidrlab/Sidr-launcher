# CHECKPOINT 62 — Agent execution and instrumental semantics

## Status and provenance

AR0.1 OPEN. This is a source-disposition checkpoint, not a test execution, architecture acceptance, security certification, or proof of product correctness.

- Repository sidrlab/Sidr-launcher; branch SidrOS.
- Immutable source commit: 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; source tree ca0458ba95715779b98728eb9c06a22cd4acc1f1.
- Expected parent: e1b47d6fce2becd8804d71d636410ef7f61e4eca; tree 702eb392ad555c73a22f9241b2ab0ce6e4f6386c.
- SOURCE_REGISTER.tsv: 708151990a65855e8093094fe9f07be4ed46020f at source and parent.
- CP41 blob ba8bb4c471ced2e96e5f3a173180ac31e9346934; CP60 blob 6f978ad7ae72055fc94141e2931a3477e7fc7f88; CP61 blob ca679db7163ce4a9f8b670b1aab81227e119b5a1.
- FACT: initial HEAD matched parent. Recursive source tree nontruncated; 1097 blob paths including out-of-scope files. All 935 in-scope rows matched paths, modes, sizes and blob identifiers. Source-to-parent comparison: 60 ahead, zero behind, 60 added checkpoint documents only.
- FACT: CP41 appendix 357 distinct indexed paths matched register. Exclusions CP50 95; CP51–55 8+2+4+1+7=22; CP56 33; CP57 26; CP58 33; CP59 10; CP60 33; CP61 1. Total 253 distinct, all members of appendix; residual 104. Selected 17 are distinct members of residual.
- README and relevant CP41, CP50–61 sections consulted. Previous source results are dependencies, not newly counted dispositions.

## Primary ledger

FACT: each selected file was retrieved at immutable source, full line range read (large files in bounded chunks), returned blob identifier matched register; independent UTF-8 byte count matched registered size. No independent Git-object SHA recomputation; identity checked against connector's Git metadata and pinned tree. Counts are literal @Test declarations, not parameterized cases or executed tests.

| Index | Path | Blob SHA | Bytes | Mode | Full lines | Tests | Disposition |
|---:|---|---|---:|---|---|---:|---|
| 342 | data/ai-cloud/src/test/java/com/sidr/launcher/data/aicloud/OpenAiCompatibleBridgeTransportTest.kt | 8da99f0e3bf03b913442e53fd7c2bb08a6645068 | 22508 | 100644 | 1–482 | 28 | CODE_PASS |
| 457 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AgentActingSeamTest.kt | 87cb1cbb9f4e7a546552d5a2f7e37828752ab0fb | 42259 | 100644 | 1–771 | 16 | CODE_PASS |
| 460 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AppSortResolverTest.kt | a66bd176e792be1fd716fd8ce49b1d94496549d1 | 2976 | 100644 | 1–65 | 1 | CODE_PASS |
| 461 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AppTargetResolverTest.kt | 9ba49db13ce174c98490d8cceaeed462dbb7aa11 | 15687 | 100644 | 1–303 | 21 | CODE_PASS |
| 463 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/AuthoredToolDescriptionsTest.kt | 6e5c566972fb7de7296536556968fbd7db6c2709 | 6824 | 100644 | 1–133 | 8 | CODE_PASS |
| 465 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/DeviceMentionBinderTest.kt | fc509c811dd638e73cd381088745f92f1c616e16 | 59855 | 100644 | 1–1070 | 39 | CODE_PASS |
| 467 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/FreeTextGoalEndToEndTest.kt | 22582aa49f32c5c9a1faa48f6a9d52c0e91b4ad2 | 11403 | 100644 | 1–221 | 2 | CODE_PASS |
| 471 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ShortcutStalenessEndToEndTest.kt | 9c78d0f5d9262d1dbf276652a23d9d7aedaad497 | 8756 | 100644 | 1–167 | 2 | CODE_PASS |
| 473 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/SystemIntentToolContractTest.kt | dc699878e428ae035c23bb485808b8e40695203a | 6577 | 100644 | 1–134 | 3 | CODE_PASS |
| 474 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/SystemIntentToolSourceTest.kt | 3ba42d75e8ced4b2fee2afbadd57a83cdfa29b81 | 4218 | 100644 | 1–90 | 7 | CODE_PASS |
| 475 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/SystemIntentToolWorkerTest.kt | 2a660c0f1d132fe255359ff9215286b7ce295836 | 9449 | 100644 | 1–200 | 13 | CODE_PASS |
| 476 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/Tier0IntentToolSourceTest.kt | ee43d8dd9060c4602bde8ce97bef722367b1b83e | 18077 | 100644 | 1–315 | 9 | CODE_PASS |
| 477 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/Tier0IntentToolWorkerTest.kt | 9cc6619f5080bcf978582b47902f0832f44ef8a0 | 26740 | 100644 | 1–545 | 26 | CODE_PASS |
| 478 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/Tier0ToolExecutionEndToEndTest.kt | 966f36c006a7dc2ba4dbe306fcec02ac5cfefbc9 | 13128 | 100644 | 1–253 | 2 | CODE_PASS |
| 479 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ToolArgumentSortGuardTest.kt | 8d765c2db3026bdf301c87751f757e011bac773c | 5700 | 100644 | 1–117 | 4 | CODE_PASS |
| 480 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ToolInverseCatalogTest.kt | a425cb07d1b6fa7391301c9ea15e82967d991b5e | 3896 | 100644 | 1–90 | 5 | CODE_PASS |
| 481 | data/repository/src/test/java/com/sidr/launcher/data/repository/agent/ToolMatchPlannerTest.kt | 41d6e9c9b585e0eba455623840a4836d1fd9a848 | 36715 | 100644 | 1–694 | 26 | CODE_PASS |

Total: 17 files; 294768 bytes; 212 test declarations. CODE_PASS denotes completed static source investigation, including negative findings.

## Evidence convention and boundaries

FACT = literal code, metadata or assertions at immutable source. STATIC = deduction from code or explicitly stated premises; not an executed counterexample. HYPOTHESIS = proposed research obligation or model. No new EXPERIMENT or mechanized FORMAL claim. Historical test comments about measurements, mutations or host behavior remain attributed historical assertions. Test assertions are specifications of finite fixture observations, not evidence that tests passed in this session. Indices below are zero-based SOURCE_REGISTER indices. Related tests grouped by identical oracle boundary, with cases and controls identified. All full primary files include imports, fixture construction, helper functions and comments; dependency reads are not dispositions.

## 1. Test oracle and implementation analysis

### 342 — transport, serialization and observation boundary

FACT: HTTPS config, sentinel credential, captured headers and request bodies through MockEngine, fake provider config and secret store. Cases:
- 102–141: JSON plan, literal/null args and ordered two-step golden reference; exact RawArg/step structure. Establishes one successful parse shape, not validation of referenced step or tool authority. JVM golden alignment is finite fixture agreement, not parser equivalence.
- 148–178: strings, fractional values, booleans and null as reference index rejected; extra reference keys, numeric key and nonobject step rejected. Oracle distinguishes these malformed reference shapes, not all malformed tool-call envelopes.
- 180–200: fenced decline accepted; prose and HTTP 200 error body unreadable. Decline kind is the observed field, not user-intent correctness.
- 202–247: no config/key and HTTP scheme cause no requests; 401, 429 (7000 ms hint), 500 mapped to typed outcomes. Does not prove destination authentication or real server behavior.
- 249–291: planted IOException, malformed schema, connect timeout and CancellationException; exact failure categories or propagated cancellation. Not actual network fault injection; no assertion of remote operation cancellation.
- 293–339: prompt body keys/roles/model/budget/stream; strict schema mode; forced-tool offered name/choice and parse carrier. Does not authenticate returned tool-call name.
- 341–362: retry static note; sentinel in header, absent body/failure text. Limited secret-flow observation, not all logging, redirects, proxies or telemetry.
- 368–411: reasoning cap only for selected OpenRouter host; absent cap and host lookalike/userinfo cases excluded. 418–458: cap predicate and sent body agree on five static hosts (including case variation), absent/throwing config gives false. Config is not mutated between predicate and request.
- 460–467: provider usage metadata copied. Provider reporting is not independent token measurement.

Production 340:100–160,162–207,208–277,279–310. STATIC: decode in forced mode selects first function.arguments without checking returned name/type; stepOf defaults nonobject args to empty; argValue maps non-string primitives to text; reference parser checks integer syntax but not prior-step validity. This is a permissive parsing layer; downstream validator must reject semantically invalid invocations. No demonstrated bypass. Separate config reads permit predicate/body mismatch under concurrent config change. Actual TLS, redirects, endpoint ownership, host telemetry and remote interpretation not exercised.

### 457 — acting seam, consent, route and undo

FACT: real four-adapter federation, engine and in-memory Room session store; fake FastPath, model planner, provider config, connectivity, alias/preference storage, intent launcher. Resolver alias store distinct from worker alias store; shortcut catalog empty/unrefreshed. Nonoverlapping fixture names/packages reduce accidental literal matches. Production DI 18:123–139,266–305; real worldContext and real host dependencies not reproduced.
- 324–347: destructive goal resolves package and label; both risk/durability reasons; no launch/model before consent.
- 357–393: grant; exact filtered trace order request, resolve, invoke, observation; exact DELETE URI; HandedOff rather than uninstall-completed. Host seam recorder never removes package.
- 396–409: deny; Cancelled and zero intents. Does not exercise revocation after consent or descriptor replacement.
- 426–449: alias write, returned key/previous target, no consent, fake store state. 458–473: alarm hour/minute, Completed and no consent. Alarm creation unobserved.
- 486–495: exactly one step on three fixture goals; not universal one-step guarantee. 515–531: own-package refusal after consent, no dispatch. Consent does not ensure executability.
- 546–575: local-only/offline route for three goals and alias run; zero model calls. 582–589: unmatched positive call control. These observe the injected planner only, not network noninterference.
- 611–625: recognized unknown app in local-only: no model/session; 634–643: online variant calls model once then device decline; 654–672: unreadable duration asks model once, readable local control does not. No actual model output/remote transport observed.
- 683–692: denied permission makes alarm NoPlan versus granted control. 704–729: new alias undone to absence; previous target restored on replacement. No concurrent edit, original timestamp or full history restoration.

Production 375,383 planner/binder; 381:165–214,216–239,277–295; 539:101–289,328–359; 548:21–43; 550:24–77; 553:35–45; 577:307–483. STATIC: trace ToolInvoked is persisted before external dispatch; plan exhaustion can yield Completed despite earlier failed observation. Boolean consent keyed by step index, not independently established immutable capability. Test positives establish simulated seam behavior only.

### 460 — adapter semantic projection

FACT: 38–64 exact five outcomes None, Unavailable, One, Several, Confirm mapped to sort results. Production 371:31–43 maps One to Resolved package, losing foldedOnly/byPackage provenance. STATIC: same package string can result from exact or approximate naming, and irreversible policy may distinguish these. Fixture cannot detect loss of unused provenance or actual identity replacement. No host invocation.

### 461 — name and object resolution

FACT: fake installed list, alias repository, PlainTextFolding. 
- 57–109: exact label, duplicate, empty list, blank query, normalized alias, stale alias with no installed app, list failure.
- 113–148: Several, alias One, two repository failures -> Unavailable and nullable refusal. Distinguishes ambiguity from absence only at richer API.
- 159–198: edge alias Confirm, exact/folded stress mark, fold-only Lumora+, irreversible transformation.
- 201–224: edge label confirmation; windows alias precedence over colliding label; form yields both.
- 237–303: model-only exact package last segment/multiword vendor; duplicate tail choice; no middle-segment match; user not package; vendor/order rejection.
Production 372:108–235. STATIC: stale alias can fall through to label resolution when matching label exists; fixture with empty installed list does not distinguish. exactly may read installed apps again on Confirm/None; no coherent snapshot premise tested. Package-name tail is heuristic, not authentication. No signer, profile, generation, uninstall/reinstall, real package manager or cross-host text-folding oracle.

### 463 — authored tool descriptions

FACT: 23–79 coverage of 19 tools/rows, mention iff app sort, three APP tags, exact description string; 81–112 nonmention requiredness matches and required names offered or device-bound; 121–132 no model outputs/reference declarations. Real two authored sources with grant-all fixture; memory and dynamic sources outside scope. Production 373:32–86,374:42–91,378 and 380. Detects descriptor/description drift on enumerated names and flags; shared incorrect semantics, duplicate identifiers, misleading prose, semantic type mismatch and omitted hidden tools can survive. Model conformance and source authority unobserved.

### 465 — mention binding, provenance and rebind

FACT: fake repositories and preferences; controlled ProposedStep values, frequently fixed goal "fixture command"; no model inference or external launch.
- 160–219: raw query/rationale, uninstall package plus label origins, alias launch pin, info package-only; user folded-only irreversible pick versus reversible binding.
- 222–323: ambiguity; learned streak 3 auto-choice vs streak 1 ranking; uninstall excludes learned choice; word-form confirmation versus unknown; learning token uses launch mention fingerprint. Learned selection is not removal authorization.
- 350–380: real FastPath and bridge share recorder, fake catalog/store; exact write/read keys. Not concurrent learning, persistence or security isolation.
- 383–426: unavailable and all enumerated model mention rows bind one/multiple with choice; 439–465: duration unreadable vs accepted raw, URL uppercase scheme normalized vs space refusal.
- 479–562: exact three-step Interpretation incl origins/effects, ordered pending choices, tokens and artificial LOCAL launch; 571–597: whole reading refused and first refusal wins. Does not prove no repository side effects.
- 622–703: model exact label/alias vs edge, ambiguity, corrected uninstall binds without pick but risk CONFIRM, appWords/needsCard false.
- 709–795: user fold-only asks pick; model folded label binds, model package-only requires pick for uninstall; model Maps launch binds. Two Maps fixtures overlap; fixed goal does not demonstrate actual Russian-to-English model correction.
- 806–839: appWords per-step scope; later model search requires card; app info no mark.
- 857–915: readOnDevice duration/time; URL/search model outgoing; jointly no card when exemption applies. Origin classification not a whole-system data flow proof.
- 940–1003: remainder label can resolve to new package or ambiguity; origins reconstructed.
- 1011–1021: missing label/pure package refused; 1029–1069: same kept package tail accepted, different or missing refused.

Production 375:130–361; 572:91–135. STATIC: rebindStep reconstructs origins as ModelGenerated then rebinds mention with modelWritten=false and labels words SaidBy(USER), explicitly expected by test at 1040; original origin evidence is not preserved. Rebind path for non-app does not repeat valuesOf. bind first-refusal policy does not imply transactional no-effects: earlier stale preference pruning is possible (375:308–310). Choice checks membership in old list, not current environment. Ordinary label rebind can retarget (asserted); package fallback more restrictive. Need distinguish a new interpretation from identity-preserving resume and require separate authorization where needed. No claim that tested binder directly dispatches an unauthorized action.

### 467 — session persistence seam

FACT: 185–203 Free goal planned and restored through real Room in-memory store: id, state Running, duration, rationale; 212–220 route no model and DAO row. Only two adapters, empty dynamic names, grant-all, fake FastPath/model/provider inputs. Worker is intentionally never invoked. Production session store/planner, 383,577. Oracle detects loss of fixture state, not crash durability, actual disk recovery, scheduler liveness or effects.

### 471 — shortcut staleness seam

FACT: 61–89 first federation contains shortcut, distinct second federation/catalog empty; invocation failure and lookup null. Not in-place refresh or event timing. 108–130 planted throwing launcher through real federation/engine: Failed result and observation trace. Does not distinguish worker catch from engine catch; no terminal-state assertion. Production 682:85–119 snapshots registry; 397:69–86 runCatching around launch; 539:248–289 catches exceptions; 393 observes changes. STATIC: neither test observes concurrent mutation or ID reuse between validation and dispatch. Worker runCatching also catches cancellation exceptions thrown from launcher; parent-cancellation semantics not isolated here. No assertion of successful host start.

### 473 — descriptor/worker contract

FACT: 60–90 six cases, launch three branches and store/web/url Effected; exact returned key set against descriptor and branch type. 92–95 nonempty schema floor; 110–119 fake registry matches production four descriptors in list order/all data-class fields. Fake installed apps and ActionExecutor; success is injected. Production 378:44–115,379:32–95. resolved_query is trimmed query, not object ID. Key equality cannot establish value meanings, runtime type, authenticity, completeness of branches, actual effects or authority.

### 474 — four-tool source projection

FACT: 26–39 ordered IDs match action IDs; 41–57 risk, arg names, optional app; 59–71 transient durability and output names; 73–89 navigation absent and all tools external. Real ActionCatalog, production 378. No host calls. Fixed projection assertions detect renamed/removed or wrong declared fields, but not universal dynamic catalog conformance, duplicate behavior under other adapters or truth of durability label.

### 475 — system worker

FACT: 44–85 missing/installed/ambiguous launch produces exact result and resolved_query; store Effected. 94–110 invalid id with valid query and blank query no executor call. 117–134 trim and planted failure. 141–168 web query and URL executable action, blank URL refused. 176–184 nonHTTP/schemeless refusal. 186–199 package pin selects com.b. Fake ActionExecutor records arguments and returns configured success; several positive result-only tests do not assert executor call or identity. Production 379:32–95 and AndroidActionExecutor 435:40–115, returns Success after startActivity. STATIC: even exact dispatch arguments do not prove target app visibly launched, browser result received or user goal satisfied. HTTP(S) check not a destination trust guarantee.

### 476 — Tier-0 source permission and descriptor declarations

FACT: 52–109 15 ordered IDs, external/system-intent, only uninstall CONFIRM. 111–124 timer/alarm argument names only (title suggests requiredness, but no required-flag oracle). 142–157 uninstall confirm/durable, required app and optional label. 189–216 info required app. 246–273 all 15 with grant-all; 275–314 no-grants timer withheld, settings available, find/all consistency for fixed IDs. Production 380,381:165–214. Fake presence, no host grants. Explicit limitation: descriptor omitted both from expected list and permission catalog can remain invisible under grant-all. No coverage of all subsets of grants, changes between check and effect, or human consent.

### 477 — Tier-0 execution arguments and handoff

FACT: 67–205 invalid duration strings (soon, compound, prefix, zero, 12345, no number, unknown/trailing); en/ru/tr 10m -> 600; skip flag for en. 12345 without unit does not isolate numeric digit bound. 220–259 planted ActivityNotFound/Security exceptions timer/settings; 272–284 NEW_TASK in Robolectric shadow. 298–332 denied no launch vs named permission count. 342–378 alarm H/M, exact action and skip vs invalid forms. 391–410 exact DELETE URI and HandedOff; 421–458 self/blank no dispatch; 466–521 handoff vs 14 other Effected outcomes and thrown failure. Fourteen-tool test discards recorder and checks return variant, not intended intent, call count or actual effect. Production 381:165–214 permission,216–239 sorts and extras,277–295 uninstall,323–350 info/launch. STATIC: timer, alarm and navigation Effected returned after launcher returns normally. No observation of timer/alarm database or UI state. Historical hardware claims in comments not independently verified.

### 478 — timer execution seam

FACT: 195–213 route -> agent, zero model calls, one exact timer intent/action/600/skip=true, Completed and Effected. 227–236 exception -> Failed observation and terminal state (not specifically Completed). Real Room in-memory, two adapters, grant-all fake launcher; no host effect. KDoc describes un-skipped UI whereas oracle asserts skip=true. Production 381,539,550,577. Oracle establishes fixture dispatch data, not countdown creation. Failed step may coexist with plan exhaustion Completed.

### 479 — argument-sort consistency

FACT: 26–39 app argument implies sort across three authored sources incl memory; 41–57 sort and label rows not orphaned; 68–82 nonAPP map exact duration/time/URL and no label; 89–104 two APP rows rejected. Production 374:47–51,69–89. No dynamic tool coverage; requiredness of label, unit/domain compatibility and worker interpretation not established. Two catalogs can agree syntactically while action semantics diverge.

### 480 — compensation catalog

FACT: 22–31 new alias inverse uses stored normalized key; 34–48 replacement restores prior package; 50–64 removed alias recovered; 66–75 nonexistent no undo; 77–89 learned choice/timer/uninstall/shortcut not undoable, settings no action. Pure catalog with fabricated Effected outputs; no store/executor. Production 382:37–71 and 389:82–115, 553:35–45. CP62:457 adds fake-store integrated observation. STATIC: previous key/package sufficient only for restricted alias-target projection under isolation; no evidence of original metadata, concurrency control or rollback of intervening writes. Inverse is a new execution, not erasure of past trace.

### 481 — matching planner

FACT: 93–127 timer one step SAFE, settings zero args, unmatched/missing registry NoPlan. 136–152 incomplete trigger/empty suffix refusal. 159–199 required rename declined; undeclared arg dropped in synthetic descriptor (can yield argless plan for timer intent). 206–211 separate AppNotInstalled shape. 296–348 app/label binding, unresolved with positive control, omission of undeclared label. 357–417 duration preserved, optional absent plans, untyped synthetic app raw. 465–601 unavailable/none/choice/window, irreversible fold-only vs typed/reversible, second goal refusal with politeness control. 632–693 unreadable duration NoPlan and no save, Turkish literal accepted, half hour three languages literal, second goal in duration/time refused, bare time plans. Production 383:142–223,244–276; fake registry, synthetic vocabulary and store for specific cases, real resolver on fixture list. No worker/host invocation. STATIC: well-formed plan may discard meaning; recognition is not semantic completeness. Test of one trigger does not establish universal semantic preservation.

## 2. Cross-layer findings

F62-01 — FACT/STATIC: dispatch acknowledgement and world effect differ. 381:343–350 maps normal launcher return to Effected, 381:291–294 changes uninstall to HandedOff; 435 returns Success on startActivity. 477 and 478 observe calls or result variants, not world. Countermodel: normal return with responder ignoring request versus creating timer; same recorder/trace, different postcondition. The latter is a model of oracle inadequacy, not an observed production failure.

F62-02 — FACT/STATIC: trace and terminal status are weaker than accomplishment. 539:101–161 records ToolInvoked during preparation, 550 persists before perform, 539:248–289 records result, advances cursor even on nonterminal failure, prepare exhausts to Completed. Timeout gives HandedOff and Blocked. Countermodel: crash after persisted invocation marker, before dispatch. An invocation log is not proof of invocation, and plan exhaustion is not goal satisfaction.

F62-03 — STATIC, conditional: authority check and dispatch operate on distinct snapshots. 539 validates and computes risk/durability before perform, consents indexed by step; 682 resolves worker again at invoke. If registry identity changes under same ToolId between checks, a different descriptor/worker can be selected. No evidence current Android registry enables arbitrary replacement; this is an interface-level countermodel. Direct federation invocation also omits engine consent; permission check is separate. Need snapshot/lease or effect-bound validation.

F62-04 — FACT/STATIC: name equality, lexical folding, package heuristic, and identity are different relations. 372:108–235; 371 projection drops provenance; 461 distinguishes specific forms but no package generation/profile/signer. Stale alias fallback and multiple repository reads create further semantic ambiguity; not an observed host incident.

F62-05 — FACT/STATIC: rebind changes provenance and may retarget. 375:185–225 reconstructs origins, labels model-origin words as user words under fallback, does not re-run nonAPP valuesOf; 465:940–1069 observes allowed retarget and origin reconstruction. No theorem that original consent covers new object. Revalidation and reinterpretation require different specifications.

F62-06 — FACT/STATIC: alias compensation captures target but not all state. 389 reads previous target then saves, 382 constructs inverse, 457 observes fake store result. Concurrent write between read/write or forward/inverse violates restoration; even sequential restoration may differ in metadata. Countermodel alias A->B, concurrent B->C, inverse writes A over C. Need isolation, versioned precondition and explicit projection.

F62-07 — FACT/STATIC: transport parses more than strict semantic answer envelope. 340:208–277 first forced carrier lacks response name/type check; nonobject args empty, primitive values text. 342 checks strict reference subshape not all envelope fields. Validation downstream required; no demonstrated security exploit.

F62-08 — FACT/STATIC: cap predicate and request read config separately (340:125–160); five static host cases do not test interleaving. Credentials checked by sentinel/body/failure oracle, not whole transport confidentiality. Host equality is not endpoint authenticity.

F62-09 — FACT/STATIC: declared schema validity is weaker than intent preservation. 481:159–199 synthetic descriptor yields argless plan for duration goal; no test of effect. 463/479 prove finite declaration alignment, not semantic alignment.

F62-10 — FACT/STATIC: integrated tests are bounded by fixture graph. 457 manually wires four adapters; resolver/worker alias stores distinct, shortcut catalog empty, host launcher fake; 467/478 two adapters, Room in memory. These exclude real DI lifecycle, persistent crash recovery, registry collision and actual platform effects. CP56 callback cardinality and CP57 local interaction boundaries are related, not identical.

F62-11 — FACT/STATIC: shortcut disappearance checked with separate federations (471:61–89), not event-driven mutation of one. Throwing seam establishes result observation only. Same ToolId reuse or remove/reappear and stale snapshot are untested. 397 catch may absorb launcher-thrown cancellation; separate parent cancellation behavior unestablished.

F62-12 — FACT: three narrow guard gaps: 476 timer/alarm test checks names not required flags; expected-list + permission-catalog omission can hide a descriptor; 477 five-digit refusal lacks unit and 14-tool result-only oracle does not observe dispatch. These are oracle coverage defects, not verified implementation faults.

F62-13 — FACT/STATIC: 679:58–151 checks declared reference source type/name/index and nonblank resolved value; HandedOff outputs may participate. Type equality and string nonblankness do not entail truth, freshness, authority or completed prerequisite. Dependent action must require the semantic postcondition rather than mere output availability.

F62-14 — FACT/STATIC: binder first-refusal output is not atomic side-effect guarantee. 375:308–310 may prune stale preference before later step refuses; choice selects from historical candidates (572:91–103). 465 verifies ordered choices and first error, not coherent snapshot, isolation or all-or-nothing writes.

## 3. Mathematical research obligations

These are proposed abstract models (HYPOTHESIS) and elementary conditional arguments (STATIC), not mechanized FORMAL results. No novelty claim.

### M62-01 — semantic refinement of intention into action

Let W be environment states, Q commands, I(q,w) a relation of admissible interpretations, P plans, E execution traces including external effects, and G(q,w0,w1,e) the user-goal postcondition. Separate interpretation i, planning p, authorization A, dispatch D and world transition T. Define semantic soundness relative to an explicit intent specification:

forall q,w0,i,p,w1,e: i in I(q,w0) and Plan(i,w0)=p and Authorized(p,e) and ActualRun(p,w0,w1,e) and ClaimsGoalSuccess(e) imply G(q,w0,w1,e).

The interpretation relation may be non-singleton; user clarification constrains it, not arbitrary selection. This implication requires meaningful success claims, adequate environmental assumptions and explicit scope of G. Countermodel: argless timer plan is schema-valid, but cannot ensure 600-second goal. A normal launcher return is compatible with missing timer. Required research: relation between natural-language interpretations and observable postconditions; distinguish dispatch success, accepted handoff, actual effect and goal satisfaction. A complete system may need honest Unknown/Unverified states rather than total Boolean success.

### M62-02 — compositional execution

For step i define precondition Pre_i(w,a), transition relation T_i(w,a,w',r), and result-indexed Post_i(w,w',r). Sequential refinement from local Hoare-style obligations requires each actual transition satisfy Post_i, each predecessor outcome and frame invariant imply the successor Pre_j, and final postcondition imply G. Failure and handoff branches require distinct continuations. If two operations interfere, order matters; independent operations commute only under stated disjointness/commutation premises.

Induction over the plan length yields the final postcondition only when all inter-step entailments and actual step postconditions hold. Counterexample: cursor advances past a failed step; Completed is reached but missing predecessor effect invalidates a dependent step. Schema/reference validity supplies none of those world-state entailments. Research: result-dependent contracts, trace semantics, interference, partial completion and termination under runtime budget. Relate CP52 execution and CP56 exactly-once distinctions.

### M62-03 — partial reversibility

Let pi: W -> V be the intended restored projection, f a forward transition and g compensation computed from authenticated forward evidence. Partial inverse requires for each permitted w and actual w'=f(w), pi(g(w', evidence))=pi(w), provided a version/causal precondition holds. Define domain of g explicitly; it need not exist for arbitrary effects. If all component inverses exist on compatible domains with no interference, reverse-order compensation restores the declared projection by induction. It does not erase history, time, disclosure or external consequences.

Alias case: pi records mapping key->optional package, not full timestamps, preferences or provenance. Intervening write C defeats unconditional restoration: forward A->B, later B->C, inverse B->A clobbers C. Compare-and-set on expected version, conflict/decline and retained evidence are candidate premises, not architectural selections. Research: define reversible projection and partial compensation algebra; distinguish NothingToUndo from actual identity transition.

### M62-04 — environment-indexed binding and stable identity

Let R(q,o,w) return a typed sum (Unavailable, None, Unique, Several, Confirm) with origin o and evidence. A lexical resolution x at state w is not stable under evolution w->w'. For an approved target x, require the same intended object under an explicit identity relation J(w,x,w',x') and current authorization; otherwise decline or obtain new interpretation and consent. Package text alone cannot entail J when object namespace, profile, generation or ownership may change. Exact label rebind may intentionally choose x' != x; that is new binding, not proof of persistence.

Countermodel: two environments share package string but correspond to different installation generations. Snapshot consistency is sufficient only together with a faithful identity relation, freshness until dispatch and trust in observations. Research: versioned observation, alias consistency, rebind provenance and distinction between retargeting and resume. Related CP61 separation of identity and provenance.

### M62-05 — oracle adequacy (principal mathematical result)

Let X be a space of possible complete executions, O:X->Y the observations available to a test (captured intents, return values, traces, fixture store), and S subset X a semantic property. There exists a decision function d:Y->{0,1} with d(O(x))=1 iff x in S for every x in X exactly when S is saturated under the kernel equivalence x~x' iff O(x)=O(x').

Proof: necessity follows by substituting equal observations into d. Sufficiency: define d on each nonempty fiber by its common property value, arbitrary elsewhere; saturation makes this well-defined. This is a set-theoretic existence claim, not computability, finite-test completeness or mechanized proof. Even a saturated property may not have a computable d. Finite fixtures only sample the induced equivalence classes.

Apply to timer: same captured ACTION_SET_TIMER, duration, normal fake return and resulting Effected/Completed trace, but one possible responder creates timer and another does not. For X containing both, actual creation is not saturated under the tested oracle. No decision rule of those observations alone can establish actual creation. Need additional trusted observation or narrower independently justified world model. Similarly, HandedOff cannot decide uninstall completion. This connects directly with CP60 incomplete visual oracles and CP61 identity/provenance/security separation. LSM Research relative knowability is a conceptual relation: observable equivalence constrains expressible distinctions; exact formal correspondence not established here.

### M62-06 — authority preservation across agent/tool composition

Let capability context C represent allowed effects with principal, object, scope, parameters, time/environment conditions; delegation C' <= C means every effect allowed by C' is allowed by C under same context. For each actual effect event e at each child/tool, require e in Allowed(C_child,w), each delegation is attenuating, and immutable consent/authority evidence matches canonical resolved invocation plus relevant descriptor/identity/epoch. Then transitive inclusion implies every descendant effect is allowed by the root context, by induction on delegation depth. Premises must include no ambient authority path, mediation of every effect, and binding between checked and dispatched object/worker. Permission possession and user authorization are independent predicates; argument sorts and typed references do not themselves attenuate authority.

Countermodels: registry maps same ID to a different worker after authorization; an output string names a different principal's object while satisfying schema; launch preference reused for removal; model-origin exemption mistaken for consent. Current tests distinguish some of these categories (465 learning/risk, 457 consent order, 476/477 permissions) but do not establish universal capability safety. Research: temporal mediation, consent identity, authority-aware references and compositional non-amplification.

## 4. Cross-checkpoint synthesis and limitations

CP60 and M62-05 share the observation-kernel question: visual, transport and effect observations may be insufficient for semantic distinctions. CP61 adds independent identity/provenance/trust predicates, applicable to endpoint, tool descriptors and package bindings. CP50 preference evidence, CP51 finite JVM differential fixtures, CP52 execution behavior, CP56 callback count and CP57 local interaction/authority boundaries provide complementary evidence, not formal equivalence. CP58 declarations can constrain syntactic interfaces without proving real-world semantics. LSM linkage is a research direction, not a claim of theorem transfer or scientific priority. No external literature review or independent LSM proof audit performed in CP62.

Connector-only static analysis. No build, Gradle, test execution, Android device, live provider, experimental mutation, network capture, independent SHA computation, or Rocq proof. Production dependencies inspected at pinned source for relevant paths/branches, not newly dispositioned. Tests sharing fakes can agree with the same false world model. No defect repaired, no source/test/config change, no final architecture decision.

## 5. Accounting and continuation

New dispositions: 342,457,460,461,463,465,467,471,473,474,475,476,477,478,479,480,481.
CP61 831 +17 = 848 / 935 (90.70%); CODE_PASS 794; ARTIFACT_PASS 54; partial 0; pending 87 (9.30%). Appendix exclusions now 270 distinct. Binary corpus remains complete. By inherited category partition: tests 21, doubles 23, configurations 19, tools 14, datasets 4, other texts 4, Kotlin 2. Reconcile category labels against actual paths before CP63; fixture names alone are not reliable taxonomy.

CP63 candidate package: remaining domain/repository/feature tests and associated fixtures, indices 462,470,472,508,509,510,511,715,726,763,780,781,782,783,822,826,828,829,830,831,834. Reconstruct exact residual membership and check semantic grouping/size before disposition. Prior dependency reads of fixtures do not count as completion. Then remaining doubles, configuration/Kotlin, tooling and datasets/text. Continue only AR0.1; independent acceptance required before AR0.2.

Publication invariant: add CHECKPOINT_62.md only; exact parent, compare before ref move, non-force expected-head update; compare and verify immutable registry afterward. Any failure blocks publication claim.
