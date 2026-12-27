---
name: sidr-gate
description: Gate procedure for this repo — running or reading `tools/gate.sh` (boundary or scoped), the test floor, the per-module breakdown, a red or suspicious result. Use before any Gradle test run here and whenever a gate result has to be judged.
---

# Sidr gate

The gate is `./gradlew :domain:jvmTest testDebugUnitTest assembleDebug :consumer:jvm:test` under JDK 17, always run by
`tools/gate.sh` (its header and `--help` are the source of truth for its flags). `:domain:jvmTest` and
`:consumer:jvm:test` are listed explicitly: `testDebugUnitTest` has not reached `:domain` since it went KMP and never
reaches `:consumer:jvm`. Add `:core:ui:verifyRoborazziDebug` when `core/ui` is touched; when `:app:assembleRelease` is
owed — `CLAUDE.md` § «The slice».

## Which run is owed

| Moment | Run |
|---|---|
| Code written, a review wave fixed, a phone finding fixed | scoped: every changed module **and** `:app:testDebugUnitTest` |
| The owner has accepted the slice on the phone; a phase or a block closes on code no boundary run has seen | boundary, once |
| Documents only since the last green boundary run | scoped `:app:testDebugUnitTest`; quote the last green run with its sha |
| A boundary run red only on a known environmental test, code unchanged | that test's module alone, scoped; name the red run in the record |

Start the boundary run after the review's fixes and the phone, never beside a review: on 2026-12-27 chat slice 2 started
four — one was stopped for the review's fixes, one went red on an `:app` guard that a scoped run finds in a minute or two, one
was repeated after the phone's findings.

## Boundary run

1. **After a mutation batch or a long series of builds, `./gradlew --stop` first**, and again when the session's last
   build is done: the two daemons hold about 2.5 GB of this machine's 7.6. Done when no daemon is left busy.
   Why: after about twenty mutation runs a two-hour-old Gradle daemon (2.7 GB) plus the Kotlin daemon (2.1 GB) drove
   the machine into swap and a boundary run went red on 60-s timeouts.
2. **Write the prediction down before the run:** the expected count per module, from the active plan's chain and the
   last boundary counts in `tools/gate-baseline.tsv` — never from a number quoted in an older ADR. Done when every module has a number. A sum alone cannot tell
   «two added» from «two added and two lost».
3. **Run in the foreground, whole log to a file, real exit code:**
   `SIDR_JDK17=/usr/lib/jvm/java-17-openjdk tools/gate.sh > "$LOG" 2>&1; echo "exit=$?"`.
   The boundary mode refuses a task list, refuses to start (exit 2) without a readable `tools/gate-baseline.tsv`,
   clears every module's `build/test-results`, passes `--rerun-tasks --continue` and counts from the JUnit XML.
4. **Read the result.** Green means `GATE GREEN`: zero failures and errors **and** a total at or above the floor —
   the sum of `tools/gate-baseline.tsv`. A genuine run prints `N actionable tasks: N executed` (575 at the 2110
   floor). The run prints every module as `DELTA :: <module> now=… baseline=… delta=…`; a per-module drop is marked
   `<<< DROP` but does not change the verdict. Compare each module with the prediction; a difference is a finding to
   explain, even when the gate is green.
5. **Raise the floor only after a green boundary run that added tests:** every boundary run writes its own counts to
   `build/gate-last-boundary.tsv`; after a `GATE GREEN` run, `cp build/gate-last-boundary.tsv tools/gate-baseline.tsv`
   and commit it with the tests, the message saying from → to. Never copy it from a red run.

## Scoped run — a TDD step or a mutation

`tools/gate.sh --scoped :module:task …` clears and counts the named modules only, passes
`--no-build-cache --no-watch-fs --continue`, reads from Gradle's log how each named task ran, prints every named test
task that did not execute as `SCOPED NOT RUN :: <task> — did not execute` (on a red run too), fails as
`SCOPED NOT RUN` when a green run has such a task, prints each failing test as a `FAILED ::` line, and labels itself
`SCOPED GREEN … — NOT a boundary gate`. A scoped result is never quoted as the gate.

It is enough on its own for a small edit made **after** a green boundary run: one module, not class В, not
`domain` — run `tools/gate.sh --scoped :<module>:testDebugUnitTest :app:testDebugUnitTest` (rule: `CLAUDE.md` § «How we work»).

`tools/gate-test.sh` checks these verdicts against a fake gradlew (no Gradle) — run it after any edit of `tools/gate.sh`.

## Gotchas (each one produced a false result here once)

- **Never pipe `gradlew` through `tail`** — it masked a red gate as exit 0 on 2026-07-13.
  `tools/claude/guard-bash.sh` refuses it, a destructive push, and Gradle-driven instrumented tests on the owner's phone.
- **`--rerun-tasks`, never the plan-text `--rerun`**: the latter is not a valid Gradle 9.5.0 build-level flag, returns
  everything `UP-TO-DATE` and still prints `BUILD SUCCESSFUL` (a false green inside A1′, Ruling R9).
- **Stale XML** left by a mutation run is indistinguishable from a red gate and misleads both ways (R14-44): the
  boundary mode clears every module's `build/test-results`, a scoped run those of the modules it names; a
  mutation-proving task ends with a clean run of the mutated modules (skill `sidr-mutation-batch`, step 7).
- **Environmental reds unrelated to the diff:** the swap timeouts of step 1. `:data:ai-cloud`'s `first token arriving
  just under the deadline still completes normally` was one until 2026-12-28, when its deadline went from 1 s to 10 s —
  red again, it is a finding.
- **The daemon is on** (owner decision 2026-09-25). `org.gradle.caching=true` plus the daemon's watched file-system
  state could serve a test task's pre-change XML `FROM-CACHE`; the flags `tools/gate.sh` passes in each mode are what
  make that safe.
- If `gradle/gradle-daemon-jvm.properties` appears, delete it before building (Android Studio regenerates it with the
  wrong toolchain).
- A multi-module red set: until 2026-11-29 a scoped run had no `--continue`, so Gradle stopped at the first red module
  and the red verdict hid the modules that never ran (mutation P6). `tools/gate.sh` now passes `--continue` in both
  modes and names each named test task that did not execute (`SCOPED NOT RUN :: …`) even beside `SCOPED RED` — still
  read those lines: a task can also be absent because a dependency of it failed to compile.
