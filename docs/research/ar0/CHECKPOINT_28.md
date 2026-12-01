# AR0.1 — checkpoint 28: command supersession, presentation causality and evidence boundaries

## 1. Status and provenance

OPEN. Source pinned to 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6. Research parent bde556cf06bd77a55df035f0b998f21783c991e8, tree aa2d318febd68d79154473c412b68f56043519ab. Branch SidrOS matched at entry and before writing. Immutable SOURCE_REGISTER.tsv blob 708151990a65855e8093094fe9f07be4ed46020f. Candidate ledger rows checked across CP01–27 (smaller connector batches after per-script limit); CP15 partial LauncherScreen, CP16 partial LauncherViewModelTest, no prior ledger entries for two surface tests. Three complete source passes (one promotion, two new), one extended partial (not promoted). LauncherScreen.kt complete 1–969; AgentSessionSurfaceProvenanceTest.kt complete 1–432; AgentSessionSurfaceUndoTest.kt complete 1–356. LauncherViewModelTest.kt (4189 returned lines, ~194k characters) declaration scan and selected bodies; detailed ranges below. Existing LauncherCommandSession.kt revisited at 184–330 and 370–708. Other prior source evidence CP15/16/27 referenced, no recount. FACT = pinned source observation; STATIC = conditional consequence; HYPOTHESIS = research obligation. Historical test/mutation/device claims in comments are not independently confirmed. No application execution or formal proof.

## 2. Architecture

Home collects multiple lifecycle-aware flows individually: buffer, feedback, interpretation, target pick, wait, session, confirming, undo review, origin marks. Screen retains command entry and route controls while session/wait/interpretation components are composed as separate conditions. Input edits and ordinary command supersession cancel a pending command Job; the model-wait collector is a child of that Job and its flag writes are guarded by job identity. Confirmed interpretation/target starts use separate scope.launch jobs not assigned to pending. Agent attachment is yet another coroutine (CP27). The screen reads tool provenance and dynamic labels via remember(session) and current getters, while the independently changing catalog does not participate in the key. UI test fixtures directly pass provenance/undo data, distinguishing representation from execution. The architecture has multiple meaningful local safeguards but no demonstrated global operation-ownership invariant.

## 3. Findings

### F28-01 — Session and command controls are not mutually exclusive at the screen boundary

FACT: LauncherScreen.kt:104–128 independently collects all state channels; 196–240 supplies input, voice, WEB/SITE/ASK handlers without session/thinking-based disable condition at this caller; 247–338 uses separate thinking/interpretation/targetPick/agentSession conditions. The home/search body follows at 340–395. LauncherCommandSession.kt:184–205 clears pending interpretation and waiting command but not the shown agent session; 411–496 clears interpretation before each new outcome, not previous agent card. LauncherViewModelTest.kt:3768–3832 seeds a paused session, then opens a fresh interpretation while the paused session remains actionable (later continues it into remainder).
STATIC: a session card can coexist with other command pathways; the source comment on mutual exclusion is not a general enforced invariant. New commands and existing session controls can originate overlapping operations, so CP27 races are not ruled out by top-level composition. Actual hit testing of all child controls and particular concurrent execution schedules still require device/Compose tests. No claim that every overlap is reachable.

### F28-02 — Command Job ownership correctly protects the wait indicator, not all outcomes

FACT: LauncherCommandSession.kt:217–288 cancels old pending Job, assigns new lazy Job before starting, subscribes as child with UNDISTPATCHED start; pending === self guards wait flag and finally reset. The resolve outcome and AutoLaunch callback paths do not use the same generation check immediately before applying state/effects. LauncherViewModelTest.kt:3313–3367 uses cancellable delay; 3473–3579 tests explicit user-route supersession; 4111–4186 tests in-flight signals and late NonCancellable cleanup preserving newer wait. These fixtures test cooperative cancellation and one late-finally schedule.
STATIC: the guarded indicator mechanism is reusable as a local ownership protocol. It does not imply that a dependency returning after suppressing cancellation, or a detached callback, cannot publish a stale outcome or perform an external effect. Establish cancellation contracts and generation checks separately at all state/effect boundaries. No late-result failure observed.

### F28-03 — Confirmed-plan start leaves the pending-command ownership boundary

FACT: LauncherCommandSession.kt:561–605 consumes interpretation/targetPick before asynchronous scope.launch startPlanned; these jobs are not assigned to pending. On success applies AgentSessionStarted; on failure applies Failed. onChanged and supersedeWaitingCommand at 184–205,392–396 cancel only pending. Test 2906–2915 invokes Run twice consecutively and checks exactly one distinct saved ID, but no edit/new command while the start is held.
STATIC: removal of a card prevents duplicate use of that exact card under serialized calls, not a stale start completing after later input or another session. If start A suspends then command B presents a card, A can later applyOutcome and clear B's interpretation/target state (411–418). Whether already explicitly authorized work should survive edits is a design decision; if it should, its completion must still remain associated with A rather than mutate unrelated B. No runtime race reproduced.

### F28-04 — Navigation routes have different command-abandonment semantics

FACT: LauncherScreen.kt:151–165 sends missing microphone permission via navigateTo; 192–195 prayer details via navigateByUser; 224–235 ASK via navigateByUser; 239–244 provider setup via navigateTo. LauncherCommandSession.kt:370–396 explicitly notes bottom-tab, permission education and provider setup paths do not supersede pending wait, unlike several other user paths. VM tests 3473–3579 exercise WEB, app tap and suggestion navigation; these inspected bodies do not cover all navigation variants.
STATIC: navigation context is not uniformly an ownership/cancellation boundary. A delayed outcome may be applied after departure depending on VM lifetime and event collector behavior. This is not necessarily undesirable for persistent agent tasks; distinguish foreground view intent, background task lifetime and navigation effects. Need AppNavHost/VM lifecycle and exact event delivery study. Named existing limitation, not independent reproduced navigation fault.

### F28-05 — Cached dynamic descriptions have an incomplete dependency key

FACT: LauncherScreen.kt:272–318 explicitly documents independent ShortcutCatalog refresh and uses remember(session) for provenance and dynamic labels. VM getters read live maps (CP27). InterpretationArea receives uncached getter results at 247–256. Provenance test 140–165 intentionally supplies empty dynamic labels and controlled provenance map; its cases are authored tools, not live catalog changes.
STATIC: for fixed session S, changing catalog C0→C1 without key invalidation can leave cached projection P(S,C0). This can omit a newly available label/provenance while a restored card remains unchanged. Source comment claims fail-closed restoration behavior for a named startup window; no independent execution validation here. Separate historical execution descriptor snapshot from current availability metadata and make dependency revisions explicit. Refines CP15/27 rather than a new startup defect claim.

### F28-06 — User-choice learning and plan-learning have distinct commit boundaries

FACT: LauncherCommandSession.kt:571–587 dispatches recorded pick tokens before startPlanned; learned plan shape is recorded only after successful start. 657–675 launches learned-plan record on applicationScope and catches noncancellation errors. Test 2876–2890 confirms no choice learned until Run, then one learned preference; 3745–3759 checks plan shape and one streak increment; 3768–3832 verifies no learned plan on dismiss, failed start or remainder.
STATIC: a failed session start can coexist with a previously dispatched resolution-choice write, whereas learned-plan shape is withheld. This may be valid if an explicit selection is evidence independent of execution success, but must not conflate choice confirmation, plan authorization, actual effect and achieved goal. The inspected failure test asserts the learned-plan store, not all resolution preferences. No observed failed-start choice write.

### F28-07 — Provenance evidence includes an actual-rendering oracle, but can share its assumptions

FACT: AgentSessionSurfaceProvenanceTest.kt:220–238 builds expected count and displayed metadata from the same fake registry, with non-vacuity expected>0. 242–287 tests external presence/local absence and consent surface. 375–431 checks alias label/phrase, uninstall label/package, pinned launch exact sentence. Render helper supplies controlled maps/no-op callbacks.
STATIC: strong evidence for selected projection call sites if tests run, not evidence that registry classification itself is correct or that every operation's effect is disclosed. Both oracle and input moving together can preserve pass on a misclassified descriptor, even with the non-vacuity guard. Some checks are substring existence, not equality of the complete decision referent. Need independent classification oracle, historical descriptor identity, and causal user-event tests.

### F28-08 — An earlier stated coverage gap is closed in later source, not in comments

FACT: ProvenanceTest.kt:60–70 describes missing Cancelled-after-act provenance assertions. UndoTest.kt:281–317 actually supplies both external descriptors and asserts both content descriptions on a stopped HandedOff+refused plan, plus no Undo and exact step text. Earlier UndoTest 222–265 tests look-only cancellation versus effected partial cancellation with callback. 
STATIC: the specific missing stopped-card provenance coverage in the old comment is no longer wholly accurate. The actual later test covers the handed-off case; it does not establish every cancelled-plan variant or real-world disclosure. Prefer executable assertions to historical reports; do not repeat stale gap as universal. No test execution.

### F28-09 — Undo visibility and compensation correctness are separate obligations

FACT: UndoTest.kt:93–130 accepts a supplied review list and checks a boolean callback; 136–161 checks equal button bounds in one Russian/fontscale configuration; 165–195 covers no Undo, mixed review and failed partial plan; 321–354 tests blocked callback and names nonundoable step. CP27 separately inspected engine invocation and fake inverse fixtures.
STATIC: exact callback evidence is meaningful for wiring, not proof that a real inverse restores world state or that its preconditions still hold. Need review tied to effect version and current world, explicit partial/unknown compensation outcome, and separate cross-host conformance. UI notion of undo is not rollback atomicity.

### F28-10 — Host observations and their presentation require explicit freshness and uncertainty

FACT: LauncherScreen.kt:130–145 captures default launcher role with unkeyed remember; result callback is no-op, and 372–384 dismisses setup hint before launching role request. 529–545 reads Gregorian and Hijri clocks separately directly in composition; 931–946 treats role-query exceptions as false. 501–520 APP route chip has no-op onClick; named source limitation.
STATIC: default-role result may remain cached for lifetime of composition; not-held and unknown observation collapse; dismissed hint is preference, not evidence role was granted. Date pair may use differing clock observations at boundary and lacks independent clock-driven refresh in these functions. No real role/date fault reproduced. Platform-specific observations should expose source, validity, refresh policy and unknown state. APP control is a known no-op affordance, not an OS action.

## 4. Engineering candidates

- Job-identity guarded status publication, structured child collectors, lazy registration before execution.
- Consume interpretation before starting asynchronous work to prevent repeated submissions from the same card.
- Separate explicit choice learning from plan-origin confirmation and effect observation.
- Positive and negative rendering assertions, distinct test fixture arguments, non-vacuity and exact-text checks.
- Explicit partial/unknown result and non-compensable effect presentation.
- Host role/permission/navigation adapters and localized resource boundaries, subject to freshness refinement.

No architecture acceptance, implementation change or platform choice.

## 5. Scientific research obligations

R28-A — Intent-generation ownership. Let each user gesture create or reference operation identity g, independently of equal text. Candidate invariant: Publish(g,delta,view) implies g owns the affected view at publication, or delta is stored as g-specific background evidence. Distinguish cancellation of presentation, revocation of effect rights, durable work lifetime. Extend R27-A and test late callbacks, noncooperative routes, starts and navigation.

R28-B — Dependency-complete observations. For projection P(s,c) cached by k, adequacy requires k(s,c)=k(s',c') => P(s,c)=P(s',c') for the declared semantic projection. Session-only key is insufficient when catalog state affects output. Research historical metadata versus current capability discovery, revisions and invalidation. No performance architecture chosen.

R28-C — Evidence-indexed learning. Define ChoiceConfirmed, PlanAuthorized, Started, EffectObserved, GoalSatisfied as separate propositions. A learning rule L(e) may use a subset only when its intended claim follows from that evidence under stated assumptions. Model partial order of evidence, not one undifferentiated success flag. Study persistence failures, provenance and correction without erasing history.

R28-D — Cross-layer assurance composition. For descriptor claim D, rendering function V and user-visible proposition q, separate correctness of D, projection correctness V(D), observation by user, and causal binding of action to q. Tests that share registry input and oracle can establish projection relative to D but not D itself. Relate to R26-B/D and R27-B/D.

R28-E — Compensating actions under changing world. For effect f and proposed inverse h, h(f(w))=w is meaningful only under a specified equivalence, admissible domain and no incompatible intervening changes. Study precondition-sensitive compensation, uncertainty, partial effects and evidence-preserving recovery, not universal reversibility. All five are research candidates, not originality claims or formally checked theorems.

## 6. Immutable per-file overlay

| Path | Blob SHA | Status | Observation |
|---|---|---|---|
| `feature/launcher/src/main/java/com/sidr/launcher/feature/launcher/LauncherScreen.kt` | `0a47322292156de48529293d5f43236845ee8757` | CODE_PASS (promotion from CP15 PARTIAL) | Complete 1–969: controls, independent flows, catalog projection, host role/date, home and feedback rendering. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/agent/AgentSessionSurfaceProvenanceTest.kt` | `e6e0694ac823cfa13c6212cee652a059d95276e9` | CODE_PASS | Complete 1–432: controlled provenance map, non-vacuity, argument disclosure. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/agent/AgentSessionSurfaceUndoTest.kt` | `aeffb142d6962d4204f841a272465df201f6b25a` | CODE_PASS | Complete 1–356: compensation affordance, callbacks, cancelled/handed-off provenance. |
| `feature/launcher/src/test/java/com/sidr/launcher/feature/launcher/LauncherViewModelTest.kt` | `ed72aa5a7e025fa430cae451fc373b888e0ec6a7` | PARTIAL (extended CP16; no increment) | Full declaration outline; read 2330–2755; executable body lines 2810–2947,3310–3439,3470–3585,3740–3857,4030–4189 with comment-only lines filtered. Remaining full body coverage pending. |

All four blob IDs match immutable inventory. Consulted LauncherCommandSession.kt and CP27 coordinator/runner/surface evidence without recounting. No claim of complete reading of the 4189-line VM test; it remains partial even though retrieved once for outline.

## 7. Cumulative accounting

| Category | CP27 | Delta | CP28 | Percent |
|---|---:|---:|---:|---:|
| Primary inspected (CODE_PASS + ARTIFACT_PASS) | 506 | +3 | 509 | 54.44% |
| Partial only | 26 | -1 | 25 | 2.67% |
| Unexamined | 403 | -2 | 401 | 42.89% |
| Total | 935 | 0 | 935 | 100.00% |

503 source passes + 6 artifact passes. 10 findings, 5 research directions. No new dynamic/formal evidence. Inherited totals not independently reconciled exhaustively across all 935 paths. Register immutable.

## 8. Limits and handoff

No builds, test runs, runtime interleavings, real device checks, mutation experiments, formal verification or novelty survey. Conditional scenarios are not observed failures. CP28 completes the screen and two surface tests but not full LauncherViewModelTest body; this is an explicit deviation from CP27's intended complete VM-test scope due to size and accumulated context. Prioritize it in CP29, read remaining bounded ranges and track exact coverage before promotion; existing CP16 declaration scan and CP28 inspected ranges do not alone justify CODE_PASS. Then AppNavHost, other partials and host adapters/build inventory. Research the actual execution/permission/navigation boundaries; avoid repeatedly recounting previously inspected source. No AR0.2 before owner approval. Recommend new conversation now, anchored to actual published CP28 SHA and all immutable overlays, as requested by owner. Source remains research material only.

## 9. Integrity

Only add CHECKPOINT_28.md. Verify parent/diff before conditional branch update and verify branch and register afterwards. No source, tests, build, resources, prior documents or SOURCE_REGISTER.tsv changed. Published SHA belongs in external report.
