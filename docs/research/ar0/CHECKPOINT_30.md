# AR0.1 — checkpoint 30: mediation boundaries, experimental validity and build-time assurance

## 1. Status and provenance

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent 9549c45d709cec8e6a9af44e98dcb2425e536e59, tree ce07df388a471d7c46b817f2be25bb57de67cc99. Branch SidrOS and SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f confirmed at entry. Fourteen new first text/executable-code passes, no promotion. Checked candidate names against immutable ledger overlays CP01–29 in three batches; CP01 initial twelve domain passes do not contain candidates. Tier0IntentToolWorker already CODE_PASS at CP10; revisited without recount, as were selected AgentExecutor, ToolFederation, AgentProvidesModule and ModelAskedEvents bodies. FACT = pinned source, STATIC = inference under explicit assumptions, HYPOTHESIS = research task. No new runtime evidence, builds or formal proof.

## 2. Reconstructed boundaries

The agent engine dispatches resolved invocations through federation to workers. Its timed wait uses a detached coroutine with a new SupervisorJob and world context. Android Tier0 worker checks catalog membership and permissions before intent dispatch, then maps normal return to Effected except special uninstall handoff. The test architecture includes literal call-site guards, manually composed graphs with real factory methods and simulated effects, temporal fixtures, registry census and opt-in live provider measurement. Build configuration ties some policy documents, resources and sources to test inputs and guards selected release tasks. These are distinct assurance mechanisms, not a proof of complete mediation or universal host execution.

## 3. Findings

### F30-01 — Probe/production alarm parameter mismatch confirmed

FACT: Tier0IntentProbe.kt:100–111 constructs ACTION_SET_ALARM with EXTRA_SKIP_UI=false and a message, whereas pinned Tier0IntentToolWorker.kt:231–238 constructs it with EXTRA_SKIP_UI=true and hour/minute only. The actual ContextIntentLauncher adds FLAG_ACTIVITY_NEW_TASK (44–49). Worker 176–177 checks catalog permission row and current grants, 343–349 maps returned normally to Effected or specified exceptions to Failed. Uninstall converts Effected to HandedOff (291–294).
STATIC: prior measurements with a different intent payload cannot establish equivalence of present dispatch/foreground behavior, and normal return does not establish the requested alarm's existence. CP29's comment-derived mismatch is now directly established by both bodies; no real alarm or deletion run, and no conclusion about particular device behavior.

### F30-02 — Bounded waiting is not bounded world execution

FACT: AgentExecutor.kt:248–269 starts async toolExecutor.invoke in scope with caller Job removed and new SupervisorJob; awaits via withTimeout, maps timeout to HandedOff, rethrows parent cancellation. AgentExecutorWiringTest.kt:45–87 calls actual provider factory with FakeToolRegistry, a CountDownLatch-blocked ToolExecutor and Dispatchers.IO, asserts HandedOff and virtual elapsed budget, releases latch in finally. The fake returns Effected after release.
STATIC: the authored oracle separates wait completion from underlying call completion but does not observe a late real-world effect, its compensation, or a durable observation after timeout. A timeout/parent cancellation cannot imply effect absence or successful revocation. This refines CP27/29 lifecycle obligations. Test not run; no assertion that physical elapsed time equals virtual time or that all blocked calls terminate.

### F30-03 — Lexical call-site uniqueness is not semantic complete mediation

FACT: ToolExecutorCallSiteGuardTest.kt:68–109 walks selected domain-derived and explicit Kotlin roots; 113–138 counts lines containing exact toolExecutor.invoke( and checks file name; 155–173 matches explicit : ToolExecutor declarations and expected file list. ToolWorkerCallSiteGuardTest.kt:38–62 similarly scans selected roots; 65–119 checks exact worker.invoke( and six named files. ToolFederation.kt:114–116 calls snapshot-selected adapter.worker.invoke. These guards test literal patterns, not resolved call graphs.
STATIC: changing a receiver expression/name or line formatting can alter literal counts without changing semantics; an additional invocation via alias, inferred type or callable reference need not match either detector. This is a limitation of the oracle, not a demonstrated bypass in current code. Root existence is valuable but does not establish full build-variant or generated-code coverage. Prove effect mediation over actual typed execution paths and explicitly delimit legacy direct action paths.

### F30-04 — Shared text stripping is not a Kotlin lexer

FACT: GuardSourceText.kt:31–47 scans two-character sequences, handles nested block comments/newlines, starts line comment at any // outside block comment; no state for string/char/raw-string literals. 88–97 derives source roots from directory names not ending in test, under kotlin/java, existing roots only.
STATIC: for ordinary Kotlin string containing https://example.invalid, the algorithm treats // and subsequent text through newline as a comment. A source line containing an earlier such literal and a later executable expression can be truncated. Conversely literals can contribute to a guard's match. This concrete lexical counterexample follows from the algorithm, not an executed mutation experiment or current bypass. Derived directory names are a convention, not Gradle source-set resolution.

### F30-05 — Separation of compensation from consent is a useful rule with a limited oracle

FACT: CompensationOutsideTheEngineGuardTest.kt:24–37 reads only AgentExecutor.kt, strips comments, checks absence of five textual tokens ToolInverses, Undo, Compensation, COMPENSATION, StepUndo.
STATIC: absence of names in one file cannot establish independence of authorization from inverse availability through indirect dependencies, aliases or state-derived decisions. Conversely a string with one token can be rejected despite no semantic dependency. The architectural objective is valuable: authorization should not be weakened solely because a possible inverse exists. Need a typed dependency/data-flow or relational noninterference property, not assertion that current engine improperly consults compensation.

### F30-06 — Real factory invocation plus fake adapters is not full production assembly

FACT: ProductionGraph.kt:46–78 grants all permissions, creates simulated shortcut catalog, invokes actual provideToolFederation with real sources and workers, but no-op intent/shortcut launchers, no installed apps, fake memory stores (80–90). RegistryCensusMeasurement.kt:40–63 concatenates three authored descriptor sets under grantsEverything, reports levels, compares ID set against ToolPermissionCatalog rows.
STATIC: this is valuable shared-construction evidence, but not a Hilt/device graph execution or live capability census. Equality of sets alone does not exclude duplicate descriptors with identical IDs, nor establish descriptor field semantics, actual grants, dispatch behavior or complete host availability. Count, identity uniqueness, compatibility, permission and effect semantics need separate assertions.

### F30-07 — Shared source identity does not establish atomic observation

FACT: DynamicToolLabelWiringTest.kt:34–45 mutates fake backing list and refreshes synchronously; 51–68 checks qualifier/name preservation; 71–94 verifies same object and equal sets after one refresh; 97–115 verifies new label after graph construction. It reads source.all and labels.current sequentially.
STATIC: shared source eliminates one split-instance failure mode but if refresh intervenes between reads, a set comparison or rendered label can refer to different versions. The test uses no concurrent refresh or UI cache boundary. CP28 session-only remember key remains a separate issue. Explore revisioned immutable snapshots and historical descriptor identity.

### F30-08 — Model notification order is not request identity or reliable delivery

FACT: ModelAskedSignalBindingGuardTest.kt:48–52 asserts factory returns identical event object; 55–94 launches active UnconfinedTestDispatcher subscriber, logs signal and fake planner call, expects [signal,model]. ModelAskedEvents.kt:25–34 singleton exposes MutableSharedFlow<Unit> with extra capacity 1, DROP_OLDEST, default no replay, tryEmit ignored.
STATIC: an active controlled subscriber demonstrates an authored ordering oracle, not universal reliable delivery, per-request attribution, or proof of external transmission. Multiple operations cannot be distinguished by Unit payload. Missing/delayed subscribers and buffer overflow need explicit semantics. Link to CP28 wait-job identity and CP29 event ownership.

### F30-09 — Provider measurement separates transport observables, but does not measure semantic correctness

FACT: BridgeTransportMeasurement.kt:72–107 reads API key, selected models and corpus from local/env configuration, validates nonempty inputs (even dry-run) and reasoning-cap host; dry-run returns before client creation. 111–138 calls real transport through BridgeModelPlanner for each model/mode/reasoning/corpus row; writes report and closes client only on normal path. 150–185 reports command, tool arguments, attempt counts, times and token metadata; usable counts every result except Unavailable, including Declined. It has no per-command expected plan/goal oracle. 168 chooses upper middle for even sample count; 172 uses nearest-rank p90.
STATIC: usable is a non-unavailable rate, not task success, plan validity beyond filter, or semantic accuracy. Measurements across live models are environment/time-dependent; corpus contents and full provider versions are not embedded by this code. Raw command/args in logs need authorized data handling; model/provider access may cost money. Uncaught failure may interrupt reporting and skip explicit client close. No network call, credentials accessed, corpus opened or measured result produced in this review.

### F30-10 — Build-time assurance requires evidence-bound inputs and authenticated approval

FACT: app/build.gradle.kts:46–69 derives versionName from short Git HEAD plus dirty marker or unknown; 58–101 Android compileSdk 37, minSdk 28, targetSdk 36, Java/Kotlin 17, release shrink/minify. 214–327 checks RU/TR translated locked vocabulary, computes sorted key/NUL/value text SHA-256 truncated to 16 hex digits, matches OWNER-REVIEWED date/hash text in owning file. Missing locale/key skipped, selected first owning file. 332–334 attaches gate to assembleRelease/bundleRelease. 343–447 and 501–527 register policy/source/resource inputs for tests. 533–540 excludes BridgeTransportMeasurement unless opt-in flag present; sets selected model/dry-run props. The script's explicit domain source input is commonMain, while guard derives multiple production roots; repo-wide src/main scans do not explicitly include all KMP source sets. No explicit corpus input shown in measurement block.
STATIC: review hash is a change detector, not cryptographic owner authentication; presence of marker does not establish that owner reviewed it. Missing translation detection is delegated elsewhere. Test cache invalidation depends on effective Gradle task inputs (including implicit ones), so inspect actual task graph before claiming stale result. Measurement inputs/env/live endpoints require explicit non-cacheability or provenance rules if reproducibility is claimed. Short SHA/dirty flag is useful build identifier, not unique artifact identity. No build or cache experiment.

### F30-11 — Host independence has separate compile and execution obligations

FACT: core/android/build.gradle.kts:1–35 and core/ui/build.gradle.kts:1–69 declare Android libraries with SDK37/min28 and JVM17; UI adds Compose, pseudo-locales, Robolectric/resources, screenshot tests. Android core depends on common and domain; UI on common. gradle/libs.versions.toml:1–120 pins declared AGP/Kotlin, Android frameworks, Hilt, WorkManager, Ktor Android, Room, coroutine/test and other dependencies; app/build.gradle.kts:107–166 is Android composition root.
STATIC: domain and JVM seams are meaningful extraction candidates, but current application composition remains Android-specific. Version catalog pins declared coordinates, not proof of resolved dependency graph, supply-chain integrity, build reproducibility or host equivalence. No external version availability or compatibility claim.

## 4. Engineering candidates

- Explicit budgeted wait with epistemically honest HandedOff outcome; add causal effect evidence and late-completion tests before stronger guarantees.
- Registry/federation mediation seam, fail-closed permission catalog and testable host worker interfaces.
- Source guard root-existence checks and declared-holder inventories as lightweight regression checks; augment with typed analysis.
- Actual factory methods with controlled fake boundaries; independently verify full DI and device conformance.
- Dynamic label source sharing and model event binding checks.
- Explicit opt-in for real provider measurement, dry-run and metrics separated from execution; evidence provenance and data minimization need further work.
- Build-time policy linkage, review digest invalidation and explicit test input tracking.

## 5. Scientific research obligations

R30-A — Complete mediation as trace refinement (extends R27-A/C, R29-B). For every effect initiation x in a specified protected class E, require a unique admissible authority witness a and invocation identity g at a named linearization point: Begin(x,g) implies exists a: Valid(a,g,x,state). Separate direct legacy actions, delegated host effects and internal computations. A count of source tokens cannot establish this. Investigate typed call/effect graph, trusted computing base and boundaries of opaque host code.

R30-B — Temporal and epistemic execution bounds. Define D(g) dispatch, T(g) caller timeout, E(g) committed effect and O(g) durable observation. T does not imply not E; explore histories D<T<E and D<E<T<O with identical caller-visible prefix. Prove only explicit wait bound under scheduler assumptions, then characterize what a later observation can establish and when effect rights can be revoked. Develop trace-model tests with release latch, event queue, process disposal and persistent records (CP27–29).

R30-C — Oracle discrimination and lexical abstraction. Let L map source to guard features, Q semantic property. Sound certification for scope X needs L(s) accepted implies Q(s) for every s in X. Construct abstract alias/format/string cases to test whether L preserves distinctions; independent typed resolution and mutation suite are obligations. Compare coverage of compiled graph and source-set inclusion. No mutation execution here.

R30-D — Evidence-indexed experiment design. Measure availability, parse success, semantic plan adequacy, policy admissibility, latency, cost and actual effect separately. For any statistic define denominator, missingness, corpus provenance, provider identity, revision and time. Investigate equivalence of probe and production trace projections, paired conditions, repeated trials and confidence intervals; no claim of novelty or actual rates.

R30-E — Revision-consistent capabilities and authenticated governance. For registry snapshot C_r, name projection N_r and authority state A_r, require explicit common revision or declared compatibility relation before dispatch/presentation. For build b, distinguish content digest, review attestation bound to principal and artifact, dependency closure and executable verification evidence. Relates R25-D/E, R28-B, R29-E. Owner review policy itself not modified.

## 6. Immutable per-file overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `app/src/test/java/com/sidr/launcher/agent/GuardSourceText.kt` | `3ccde2026b71bcd51a9de2eb2f40ffebe92d34d1` | CODE_PASS | Comment stripper, nested block depth, directory-convention source roots; executable bodies through 97. |
| `app/src/test/java/com/sidr/launcher/agent/ProductionGraph.kt` | `054cc6d2db1f07a7b9652a74a7d8e81573a4d8eb` | CODE_PASS | 1–91, real factory, fake grants/store/launchers. |
| `app/src/test/java/com/sidr/launcher/agent/AgentExecutorWiringTest.kt` | `32ced4462fbba659d865193f05fa80e88534e318` | CODE_PASS | 1–89, blocked latch, timeout oracle, finally release. |
| `app/src/test/java/com/sidr/launcher/agent/CompensationOutsideTheEngineGuardTest.kt` | `2a9c38d8733e7f46bd320b52acd334bb90931159` | CODE_PASS | 1–39, token absence guard. |
| `app/src/test/java/com/sidr/launcher/agent/ModelAskedSignalBindingGuardTest.kt` | `d3228add9e8cb8e6decfbe1b4bc0cb3c3c7e8d5e` | CODE_PASS | 1–95, same instance and selected notification ordering. |
| `app/src/test/java/com/sidr/launcher/agent/DynamicToolLabelWiringTest.kt` | `58147c380faac0583275dcb0a37969df2d5a448e` | CODE_PASS | 1–117, live label lookup and sequential snapshot comparison. |
| `app/src/test/java/com/sidr/launcher/agent/ToolExecutorCallSiteGuardTest.kt` | `54c93a282836086c9bbcdcb15375773584e04582` | CODE_PASS | 1–175, exact receiver substring, holder and root checks. |
| `app/src/test/java/com/sidr/launcher/agent/ToolWorkerCallSiteGuardTest.kt` | `372efeadcd241d79fae930ee31af9f4030fbb6ab` | CODE_PASS | 1–121, exact receiver substring, holder and root checks. |
| `app/src/test/java/com/sidr/launcher/agent/RegistryCensusMeasurement.kt` | `35e52dad146a2003b7e46eff9eeb2bfd0d08ade7` | CODE_PASS | 1–65, authored set census, permission catalog comparison. |
| `app/src/test/java/com/sidr/launcher/bridge/BridgeTransportMeasurement.kt` | `f625f5cdf6b50bd49fe2c5ef156f48ec368a35fd` | CODE_PASS | 1–223, opt-in provider experiment, dry-run, observables and report. |
| `app/build.gradle.kts` | `f3f5870b9617f27ea8c1c712e85fb9e61623f86d` | CODE_PASS | 1–542 executable configuration, review gate, task inputs and measurement selection. |
| `core/android/build.gradle.kts` | `861874b79e3cef77bb548ad2306aa1286df0eb9a` | CODE_PASS | 1–36, host SDK and dependency seam. |
| `core/ui/build.gradle.kts` | `b19b37fbb0dad7a46bd8a7558373182ff69405c6` | CODE_PASS | 1–70, Compose, test resources and screenshot configuration. |
| `gradle/libs.versions.toml` | `078d365551cab6df2c141b869767945cc38e4e6a` | CODE_PASS | 1–121, declared dependency/plugin catalog. |

Comments filtered for executable passes except relevant selected rationale; no transitive exhaustive review. New blobs match register. Prior Tier0IntentToolWorker, AgentExecutor, AgentProvidesModule, ToolFederation, ModelAskedEvents, Tier0IntentProbe consulted only without ledger increment. LauncherViewModelTest remains PARTIAL without further pass.

## 7. Cumulative accounting

| Category | CP29 | Delta | CP30 | Percent |
|---|---:|---:|---:|---:|
| Primary (CODE_PASS + ARTIFACT_PASS) | 516 | +14 | 530 | 56.68% |
| Partial only | 25 | 0 | 25 | 2.67% |
| Unexamined | 394 | -14 | 380 | 40.64% |
| Total | 935 | 0 | 935 | 100.00% |

524 text/source passes + 6 artifact passes. Rounded percentages sum to 99.99%. 11 findings, 5 research directions. Prior totals inherited, not exhaustive fresh reconciliation.

## 8. Limits and next checkpoint

No test, build, provider, device, mutation or binary execution; no external literature/novelty validation. This checkpoint prioritizes test assurance and build configuration, not complete remaining production adapter closure or VM test bodies. CP31: inspect remaining protection tests (permission/manifest, registry, offered tool IDs, bridge payload and one-model path) and their semantic scopes; continue actual adapter and remaining partial source bodies with immutable overlay. Design lifecycle schedule harness as research plan only, no source edits. No AR0.2 until owner approval. No new normative language, platform or architecture selection. A new chat is advisable after another bounded checkpoint if context is saturated, not mandatory now.

## 9. Integrity

Add only CHECKPOINT_30.md to exact parent tree. Verify single parent, one added path and branch head before expected-SHA non-force update; verify branch and immutable register after publication. No old document or source edits. Actual published SHA reported externally.
