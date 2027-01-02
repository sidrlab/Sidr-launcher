---
name: sidr-gate
description: Gate procedure for this repo — which run `tools/gate.sh` owes (scoped or full), reading its verdict, raising or lowering the floor. Use before any Gradle test run here and whenever a gate result has to be judged.
---

# Sidr gate

Tests run through `tools/gate.sh`, whose header is the reference for its modes. `tools/gate.sh --owed` reads what changed since the last
green full gate and prints the scoped command to run and whether the full gate is owed; every `SCOPED GREEN` ends with the same lines.

## Which run is owed

| Moment | Run |
|---|---|
| Only the wording of `strings*.xml` changed (owner, 2027-01-01) | none: the slice's full gate covers it |
| Code written, a review wave fixed, a phone finding fixed; documents changed | the scoped command `--owed` prints |
| The owner has accepted the slice, and `--owed` says `FULL GATE OWED` | the full gate, once |
| A theme's branch is about to be merged into `master` | the full gate, whatever `--owed` says, and `:app:assembleRelease` |
| `core/ui` touched | also `:core:ui:verifyRoborazziDebug` |
| The full gate is red on a chance failure, no code changed | that module alone, scoped; the record names both runs |

The full gate comes after the review's fixes and the phone, on a committed tree: a run started with uncommitted changes is not recorded,
and `--owed` keeps asking for it.

## Running and reading

1. One build at a time, in the foreground or as one background task, the whole output in a file:
   `tools/gate.sh > "$LOG" 2>&1; echo "exit=$?"`. After a long series of builds run `./gradlew --stop` first and once more when the
   session's last build is done: two old daemons hold a third of this machine's memory, and in swap the 60-second tests time out.
2. Read the verdict line. `GATE GREEN` is no failure and a total at or above the floor. `SCOPED GREEN` is never quoted as the gate.
   `SCOPED NOT RUN :: <task>` means that nothing was proved about that task, beside a red verdict too.
3. Explain every `<<< DROP` in the `DELTA ::` lines, even on green: a sum hides «two added and two lost».
4. **The floor** is the sum of `tools/gate-baseline.tsv`. After a green full gate that counted more tests:
   `cp build/gate-last-full.tsv tools/gate-baseline.tsv`, committed with «from → to». Tests deleted on purpose lower their module's row
   in the commit that deletes them.

5. **Android Lint** is a part of the full gate (`:app:lintDebug`, one report over all Android modules): a new error is `GATE RED` with every
   test green, and the log names it. Fix it; a false positive gets `@SuppressLint` with its reason. `app/lint-baseline.xml` holds only what
   is older than the check: it shrinks when a slice touches such a file, and is never regenerated to turn a red gate green.
   A slice with new Android code runs `:app:lintDebug` alone first: 4 minutes against a red full gate of 20.

## Known traps

- Other programs hold the memory (`free -m` under 6 GB available): `GRADLE_OPTS="-Dorg.gradle.workers.max=3" tools/gate.sh`. With four workers the
  system ran out of memory on 2027-01-01, and two untouched tests timed out before that.
- `--rerun` is not `--rerun-tasks`: Gradle returns everything `UP-TO-DATE` and still prints `BUILD SUCCESSFUL`.
- `gradle/gradle-daemon-jvm.properties` appearing in the tree is Android Studio's, with the wrong toolchain: delete it before a build.
- `:domain:jvmTest` and `:app:testDebugUnitTest` read the sources of other modules, so a change in a feature can redden either.
- After an edit of `tools/gate.sh` run `tools/gate-test.sh`: it checks every verdict against a fake gradlew.
