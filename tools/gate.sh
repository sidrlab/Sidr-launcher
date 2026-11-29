#!/usr/bin/env bash
# The gate, as a machine instead of a memory (spec §9.2; §4 proposal 4+9).
#
# It replaces three of the seven rules of §9.1 — each paid for by a concrete false green — with
# something that cannot forget them:
#   * `build/test-results` is cleared before the run            (R14-44: stale XML lies both ways)
#   * `--rerun-tasks` is passed on a boundary run, `--rerun` never (R9: a false green inside A1′)
#   * counts come from the JUnit XML, never from the console     (2026-07-13: `tail` hid a red gate)
#
# It does NOT replace the other four: predicting the decomposition before the run, proving a new
# guard by mutation, fixture substrings, and re-running from a cleared tree after a mutation are
# judgements, and a script that pretended to make them would be one more instance of "evidence that
# does not describe the thing it is believed to describe".
#
# TWO MODES, AND THEIR LABELS DIFFER ON PURPOSE.
#   boundary (default) — the run that closes a task, and takes NO task list of its own (it is the
#                        full gate by definition — see the two refusals below). Clears every module's
#                        results, passes `--rerun-tasks --continue`, and REQUIRES the total to reach the
#                        baseline floor before it will say `GATE GREEN`; short of the floor, or any
#                        failure/error, it says `GATE RED`. The floor is the sum of `tools/gate-baseline.tsv`
#                        (one row per module, the counts of the last green boundary run; the history of
#                        floor values lives in git and the ADRs). A missing or unparseable baseline file is
#                        `FATAL`, exit 2, before Gradle starts — never green. It prints every module as
#                        `DELTA :: <module> now=… baseline=… delta=…`, a per-module drop marked `<<< DROP`
#                        (a marker only: the verdict is still the total against the floor), and writes its
#                        own counts, in the same format, to `build/gate-last-boundary.tsv` — whatever the
#                        verdict. Raising the floor after a GREEN boundary run that added tests is
#                        `cp build/gate-last-boundary.tsv tools/gate-baseline.tsv`, committed with the tests.
#   --scoped           — a run inside a task: a TDD step or a mutation. Keeps its OWN task list
#                        untouched (boundary's default list is assigned only in boundary mode — fix
#                        round 2 below). Clears, COUNTS and reports the named modules only, passes
#                        `--no-build-cache --no-watch-fs --continue` instead of `--rerun-tasks`, prints NO
#                        baseline comparison (and needs no baseline file), and says `SCOPED GREEN … — NOT
#                        a boundary gate`.
#
# TWO REFUSALS ADDED BY THE TASK 1 REVIEW (fix round 1, controller ruling R9 — diverges from the
# plan's "run verbatim" instruction because the finding is Important and the plan's own §9.2 already
# promised both properties this closes):
#   * a boundary run given a positional task list refuses (`FATAL … exit 2`) instead of silently
#     running that subset under the boundary label. Reproduced with a fake gradlew: a forgotten
#     `--scoped` — `tools/gate.sh :app:testDebugUnitTest` — printed `TOTAL tests=60`, the
#     `BASELINE … tests=1440` line, and `GATE GREEN`, exit 0.
#   * a boundary run whose total falls below the baseline floor (then `BASELINE_TESTS`; since fix
#     round 3 the sum of `tools/gate-baseline.tsv`) is `GATE RED`
#     (`BELOW BASELINE :: …`), never `GATE GREEN` — the same reproduction shows this: failures=0 and
#     errors=0 on a 60-test partial run used to read as green regardless of the baseline line sitting
#     right above it.
#
# FIX ROUND 2 (Critical, scoped re-review of round 1's own commit b3e1cc8). Round 1's boundary-only
# refusal above was followed by an unconditional `TASKS=("${DEFAULT_TASKS[@]}")`, which overwrote a
# SCOPED call's own task list before the scoped validation loop ever saw it — every `--scoped
# :module:task` then died on the unqualified `testDebugUnitTest` from `DEFAULT_TASKS`
# ("FATAL: --scoped takes only fully-qualified :module:task (got 'testDebugUnitTest')"), exit 2.
# Round 1's own proofs only exercised boundary paths, which is how a regression that kills every
# scoped call passed review. The default list is now assigned only inside `if [ "$MODE" = boundary
# ]`, so scoped keeps exactly the task list the caller gave it.
# The phase runs a dozen mutations; as one mode they were a dozen full `--rerun-tasks` sweeps. But
# the saving is not why the labels differ: a cheap run that printed `GATE GREEN` would be a
# false-green generator of exactly the kind this file exists to remove, and a scoped table compared
# against the whole-tree baseline would be a number describing five missing modules.
#
# THREE THINGS A SCOPED RUN MUST NOT DO, each found by the second plan review (§0.6) and each
# demonstrated by running the first version of this file rather than by reading it:
#   * count another module's leftover XML. The first version cleared the named modules and then
#     summed `**/test-results` across the whole tree — so a red XML left by the previous mutation in
#     module A turned a scoped run of module B red with `gradle=0`, and B's mutation "proved" itself.
#   * let a named test task be served instead of run. `org.gradle.caching=true` is on in this repo
#     and the daemon keeps a watched file-system state between builds; together they can restore a
#     test task's pre-mutation green XML FROM-CACHE. The first version tried to catch that with
#     `grep ': 0 executed'`, a line Gradle 9.5.0 never prints: its statistics reporter omits every
#     zero count (`TaskExecutionStatisticsReporter.formatDetail`, read with `javap`).
#   * leave "RED on <named test>" unverifiable. A mutation is proved by WHICH test went red, so every
#     failing testcase is printed as a `FAILED ::` line.
#
# FIX ROUND 3 (2026-11-29, context-cleanup task 5; seen in mutation P6). A red multi-module scoped run
# hid a module that never ran: the RED verdict exited before the NOT_RUN check, and without
# `--continue` Gradle stopped at the first failing module, so `--scoped :a:test :b:test` with `:a` red
# read as a plain `SCOPED RED` — that `:b` never executed showed only as an `ABSENT from the log` line
# higher up. Now:
#   * both modes pass `--continue`, so one red module does not stop the other named (or, in a boundary
#     run, all the other) test tasks. It cannot turn a red run green — any failed task still makes
#     Gradle exit non-zero, which is RED in both modes — and a green run executes every task with or
#     without it, so what counts as green is unchanged; it only makes a red run report every red module.
#   * every named test task that did not execute is printed as `SCOPED NOT RUN :: <task> — did not
#     execute`, on a red run as well (beside `SCOPED RED`, still exit 1) as on a green one (where the
#     verdict stays `SCOPED NOT RUN (…)`, exit 1).
#   * the floor moved from the `BASELINE_TESTS` constant to `tools/gate-baseline.tsv` (above).
# `tools/gate-test.sh` checks every verdict of this file against a fake gradlew, without Gradle.
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_ROOT"

JDK17="${SIDR_JDK17:-/home/Suleiman/jdks/jdk-17.0.19+10}"
[ -d "$JDK17" ] || { echo "FATAL: JDK 17 not found at $JDK17 (set SIDR_JDK17)" >&2; exit 2; }

MODE=boundary
case "${1:-}" in
  --boundary) MODE=boundary; shift ;;
  --scoped)   MODE=scoped;   shift ;;
  -h|--help)  echo "usage: tools/gate.sh [--boundary] | --scoped :module:task…"; exit 0 ;;
esac

DEFAULT_TASKS=(:domain:jvmTest testDebugUnitTest assembleDebug :consumer:jvm:test)
TASKS=("$@")

# Task 1 review finding (Important): a boundary run used to accept a positional task list, so a
# forgotten `--scoped` silently ran a SUBSET of the gate while still printing `GATE GREEN` and the
# 1440 baseline line — reproduced with a fake gradlew: `tools/gate.sh :app:testDebugUnitTest`
# printed `TOTAL tests=60`, `BASELINE … tests=1440`, `GATE GREEN`, exit 0. Boundary is the full gate
# by definition, so it takes no task list at all — a subset must say `--scoped` and accept its
# narrower verdict (`SCOPED GREEN … — NOT a boundary gate`), never the boundary label.
if [ "$MODE" = boundary ] && [ "${#TASKS[@]}" -gt 0 ]; then
  echo "FATAL: a boundary run takes no task list — it is the full gate by definition. For a subset use --scoped :module:task …" >&2
  exit 2
fi
# Fix round 2 (Critical, scoped re-review of b3e1cc8): this used to run unconditionally, so a
# scoped call's own task list was overwritten with DEFAULT_TASKS before the validation loop below
# ever saw it — every `--scoped :module:task` then died on the unqualified `testDebugUnitTest` from
# DEFAULT_TASKS with "FATAL: --scoped takes only fully-qualified :module:task (got
# 'testDebugUnitTest')", exit 2. Scoped mode keeps its own task list untouched; only boundary mode
# (which just proved above that no list was given) falls back to the default one.
if [ "$MODE" = boundary ]; then
  TASKS=("${DEFAULT_TASKS[@]}")
fi

# A scoped run must name modules, because "which results may I clear", "which results may I count"
# and "what may I leave up-to-date" are all answered from the task path. An unqualified task
# (`testDebugUnitTest`) runs in every module, which IS a boundary run — so it is refused here rather
# than silently mislabelled.
if [ "$MODE" = scoped ]; then
  [ "$#" -gt 0 ] || { echo "FATAL: --scoped needs at least one :module:task" >&2; exit 2; }
  for t in "${TASKS[@]}"; do
    case "$t" in
      :*:*) ;;
      *) echo "FATAL: --scoped takes only fully-qualified :module:task (got '$t'). An unqualified task runs every module — that is a boundary run." >&2; exit 2 ;;
    esac
  done
fi

# The counter: one Python program, run twice. `check-baseline` (boundary only, BEFORE Gradle starts)
# proves `tools/gate-baseline.tsv` is readable, so a missing floor costs no build and can never fall
# through to a verdict; the second run counts the JUnit XML. Both read the file through the same
# `read_baseline`, so there is one parser and one source of truth for the floor.
IFS= read -r -d '' COUNTER_PY <<'PY' || true
import sys, glob, os, re
from xml.etree import ElementTree as ET

root, mode = sys.argv[1], sys.argv[2]
named = list(dict.fromkeys(sys.argv[3:]))
BASELINE_REL = os.path.join("tools", "gate-baseline.tsv")
LAST_REL = os.path.join("build", "gate-last-boundary.tsv")
HEADER = "module\ttests"


def read_baseline():
    """The floor's one source of truth: a header, then `module<TAB>count` rows; the floor is their sum.
    Every doubt is FATAL (exit 2) — never a guessed floor, and never a floor of 0, which would make any
    run green."""
    def fatal(why):
        print(f"FATAL: {BASELINE_REL} {why} — a boundary run has no floor without it", file=sys.stderr)
        sys.exit(2)
    try:
        with open(os.path.join(root, BASELINE_REL), encoding="utf-8") as f:
            text = f.read()
    except (OSError, UnicodeDecodeError) as e:
        fatal(f"cannot be read ({e})")
    lines = text.split("\n")
    if lines and lines[-1] == "":
        lines.pop()
    if not lines or lines[0] != HEADER:
        fatal("must start with the header line 'module<TAB>tests'")
    rows = {}
    for no, line in enumerate(lines[1:], start=2):
        parts = line.split("\t")
        if len(parts) != 2 or not parts[0] or parts[0] != parts[0].strip() \
                or not re.fullmatch(r"[0-9]+", parts[1]):
            fatal(f"line {no} is not 'module<TAB>count': {line!r}")
        if parts[0] in rows:
            fatal(f"line {no} repeats module {parts[0]!r}")
        rows[parts[0]] = int(parts[1])
    if not rows:
        fatal("has no module rows (a floor of 0 would make any run green)")
    return rows


if mode == "check-baseline":
    rows = read_baseline()
    print(f"== baseline: {BASELINE_REL}, {len(rows)} modules, floor tests={sum(rows.values())} ==")
    sys.exit(0)

per_module, failed = {}, []
for path in glob.glob(os.path.join(root, "**", "build", "test-results", "**", "*.xml"),
                      recursive=True):
    rel = os.path.relpath(path, root)
    module = rel.split(os.sep + "build" + os.sep)[0]
    if mode == "scoped" and module not in named:
        continue  # another module's leftover XML is not this run's evidence
    try:
        suite = ET.parse(path).getroot()
    except ET.ParseError:
        print(f"UNPARSEABLE :: {rel}")
        continue
    if suite.tag != "testsuite":
        continue
    acc = per_module.setdefault(module, [0, 0, 0, 0])
    acc[0] += int(suite.get("tests", 0))
    acc[1] += int(suite.get("failures", 0))
    acc[2] += int(suite.get("errors", 0))
    acc[3] += int(suite.get("skipped", 0))
    for case in suite.iter("testcase"):
        if case.find("failure") is not None or case.find("error") is not None:
            failed.append(f"{module} :: {case.get('classname')} > {case.get('name')}")

total = [0, 0, 0, 0]
for module in sorted(per_module):
    t, f, e, s = per_module[module]
    total = [a + b for a, b in zip(total, [t, f, e, s])]
    print(f"{module:<28} tests={t:<5} failures={f:<3} errors={e:<3} skipped={s}")
for module in named:
    if module not in per_module:
        print(f"{module:<28} NO RESULTS — this named module wrote no XML in this run")
print("-" * 64)
print(f"{'TOTAL':<28} tests={total[0]:<5} failures={total[1]:<3} errors={total[2]:<3} "
      f"skipped={total[3]}")
for line in failed:
    print(f"FAILED :: {line}")
# The baseline belongs to a boundary run ONLY. Printing it under a scoped run would invite comparing
# one module's count with a whole-tree number — a table describing five absent modules.
below_baseline = False
if mode == "boundary":
    # This run's own counts, in the baseline's format, whatever the verdict: raising the floor after a
    # GREEN run is `cp build/gate-last-boundary.tsv tools/gate-baseline.tsv`. Written before the
    # baseline is re-read, so the counts survive even a baseline that vanished mid-run.
    os.makedirs(os.path.join(root, "build"), exist_ok=True)
    with open(os.path.join(root, LAST_REL), "w", encoding="utf-8") as out:
        out.write(HEADER + "\n")
        for module in sorted(per_module):
            out.write(f"{module}\t{per_module[module][0]}\n")
    baseline = read_baseline()
    floor = sum(baseline.values())
    # Per module, so a sum cannot hide «two added and two lost». A drop is MARKED, not judged: the
    # verdict below is still the total against the floor (owner rules unchanged by fix round 3).
    print("== per module: now / baseline / delta ==")
    for module in sorted(set(per_module) | set(baseline)):
        base = baseline.get(module)
        if module in per_module and base is not None:
            now = per_module[module][0]
            mark = "  <<< DROP" if now < base else ""
            print(f"DELTA :: {module} now={now} baseline={base} delta={now - base:+d}{mark}")
        elif base is None:
            now = per_module[module][0]
            print(f"DELTA :: {module} now={now} baseline=- delta={now:+d}  (new — not in the baseline)")
        else:
            print(f"DELTA :: {module} now=- baseline={base} delta={-base:+d}  <<< DROP "
                  f"(in the baseline, no XML in this run)")
    print(f"DELTA :: TOTAL now={total[0]} baseline={floor} delta={total[0] - floor:+d}")
    print(f"BASELINE (sum of {BASELINE_REL}, {len(baseline)} modules): tests={floor} failures=0 errors=0")
    print(f"== this run's counts written to {LAST_REL} (to raise the floor, copy it to {BASELINE_REL} — only from a green boundary run) ==")
    # Task 1 review finding (Important): a partial run — a module whose test task silently stopped
    # producing XML, as well as the forgotten-`--scoped` case fix 1 above refuses outright — must not
    # read as GATE GREEN just because failures=0 and errors=0. Reproduced: with only :app's 60 tests
    # counted, the old script printed `GATE GREEN`. A total below the baseline floor is exactly the
    # false green the header already claimed this script removes; now it actually does.
    if total[0] < floor:
        below_baseline = True
        print(f"BELOW BASELINE :: tests={total[0]} < {floor} — a boundary run that counts "
              f"fewer tests than the baseline is not green")
else:
    print(f"SCOPED: this table counts the named modules only — NOT comparable with the boundary floor "
          f"({BASELINE_REL})")
sys.exit(1 if (total[1] or total[2] or below_baseline) else 0)
PY

# Boundary only, before anything is cleared or built: no readable floor, no run (exit 2, never green).
if [ "$MODE" = boundary ]; then
  set +e
  python3 -c "$COUNTER_PY" "$REPO_ROOT" check-baseline
  BASELINE_CHECK=$?
  set -e
  if [ "$BASELINE_CHECK" -ne 0 ]; then
    [ "$BASELINE_CHECK" -eq 2 ] || echo "FATAL: the baseline check itself failed (exit $BASELINE_CHECK)" >&2
    exit 2
  fi
fi

# :data:repository:testDebugUnitTest -> data/repository ; :consumer:jvm:test -> consumer/jvm
module_of() { local m="${1#:}"; m="${m%:*}"; printf '%s' "${m//://}"; }

MODULES=()
if [ "$MODE" = boundary ]; then
  echo "== boundary: clearing build/test-results EVERYWHERE (R14-44) =="
  find . -path ./build -prune -o -type d -name test-results -print0 2>/dev/null \
    | xargs -0 -r rm -rf
else
  echo "== scoped: clearing build/test-results for the named modules only =="
  for t in "${TASKS[@]}"; do
    m="$(module_of "$t")"
    [ -d "$m" ] || { echo "FATAL: no module directory '$m' for task '$t'" >&2; exit 2; }
    rm -rf "$m/build/test-results"
    MODULES+=("$m")
  done
fi

# The daemon is ON in both modes (owner decision, 2026-09-25: the former --no-daemon rule is no
# longer current). Gradle uses it by default and `gradle.properties` sets no `org.gradle.daemon`
# line, so nothing is passed and the first invocation's JVM startup is amortised over the rest.
#
# Why that is safe in each mode, said rather than assumed. A boundary run passes `--rerun-tasks`, so
# every task executes and nothing is taken from a remembered up-to-date verdict or from the cache. A
# scoped run keeps up-to-date checks for compilation (that is its whole saving) but passes
# `--no-watch-fs`, so no file-system state survives from the previous build and every input is
# re-read, and `--no-build-cache`, so a test task whose results were just cleared has to EXECUTE —
# it cannot be restored from the cache. The named-task check below then says so from Gradle's own
# log, per task, and a named test task that did not execute fails the run as `SCOPED NOT RUN`.
#
# `--continue` in both modes (fix round 3): a red task no longer stops the rest of the run, so a red
# run names every red module and every named test task that never executed. It does not change what
# is green — a failed task still makes Gradle exit non-zero.
GRADLE_ARGS=("-Porg.gradle.java.installations.paths=$JDK17" --console=plain --continue)
if [ "$MODE" = boundary ]; then
  GRADLE_ARGS+=(--rerun-tasks)
else
  GRADLE_ARGS+=(--no-build-cache --no-watch-fs)
fi

LOG="$(mktemp -t sidr-gate-XXXXXX.log)"
echo "== log: $LOG =="
echo "== $MODE: ${TASKS[*]} ${GRADLE_ARGS[*]} =="
# `set +e` around BOTH long-running steps. Without it `set -e` aborts the script the moment the
# counter exits non-zero — which is exactly the run this script exists to report — and the RED
# summary, the census line and the log path are never printed.
set +e
./gradlew "${GRADLE_ARGS[@]}" "${TASKS[@]}" > "$LOG" 2>&1
GRADLE_EXIT=$?
set -e
# Never piped through `tail`: the whole log is kept and the exit code is the exit code.
ACTIONABLE="$(grep -E "actionable tasks?:" "$LOG" || true)"
echo "${ACTIONABLE:-WARNING: no 'actionable tasks' line — was anything executed?}"

NOT_RUN=0
NOT_RUN_TASKS=()
if [ "$MODE" = scoped ]; then
  echo "== named tasks, as Gradle's plain console reported them =="
  for t in "${TASKS[@]}"; do
    line="$(grep -E "^> Task ${t}( |$)" "$LOG" | tail -n 1 || true)"
    case "$line" in
      "> Task $t")        status="executed" ;;
      "> Task $t FAILED") status="executed, FAILED" ;;
      "")                 status="ABSENT from the log" ;;
      *)                  status="${line#"> Task $t "}" ;;
    esac
    echo "  $t: $status"
    # A test task in a scoped run must EXECUTE: its results were cleared and the cache is off, so
    # UP-TO-DATE, FROM-CACHE, NO-SOURCE or absence means this run proved nothing about it.
    case "$t" in
      *[Tt]est) case "$status" in executed*) ;; *) NOT_RUN=1; NOT_RUN_TASKS+=("$t") ;; esac ;;
    esac
  done
fi

echo "== counts, from the JUnit XML =="
set +e
python3 -c "$COUNTER_PY" "$REPO_ROOT" "$MODE" ${MODULES[@]+"${MODULES[@]}"}
COUNT_EXIT=$?
set -e
echo "== registry census, from the federation =="
CENSUS_IN_RUN=no
if [ "$MODE" = boundary ]; then
  CENSUS_IN_RUN=yes
else
  for t in "${TASKS[@]}"; do case "$t" in :app:*) CENSUS_IN_RUN=yes ;; esac; done
fi
if [ "$CENSUS_IN_RUN" = yes ]; then
  CENSUS="$(grep -rhoE --include='*.xml' 'REGISTRY :: .*' app/build/test-results/ 2>/dev/null || true)"
  if [ -n "$CENSUS" ]; then
    printf '%s\n' "${CENSUS%%$'\n'*}"
  else
    echo "REGISTRY :: not captured — :app ran but printed no census (Task 1 step 2)"
  fi
else
  echo "REGISTRY :: not in this run (no :app task named)"
fi

echo "== log kept at: $LOG =="
# The counter exits 2 only when the baseline file went bad between the pre-flight check and now.
if [ "$MODE" = boundary ] && [ "$COUNT_EXIT" -eq 2 ]; then
  echo "FATAL: no readable floor at the end of the run — no verdict (gradle=$GRADLE_EXIT)" >&2
  exit 2
fi
# Fix round 3: every named test task that did not execute is named HERE, before either verdict — a red
# run used to exit on `SCOPED RED` before this check, hiding a module Gradle never reached.
for t in ${NOT_RUN_TASKS[@]+"${NOT_RUN_TASKS[@]}"}; do
  echo "SCOPED NOT RUN :: $t — did not execute"
done
if [ "$GRADLE_EXIT" -ne 0 ] || [ "$COUNT_EXIT" -ne 0 ]; then
  if [ "$MODE" = boundary ]; then
    echo "GATE RED (gradle=$GRADLE_EXIT counts=$COUNT_EXIT)"
  else
    echo "SCOPED RED (${TASKS[*]}) (gradle=$GRADLE_EXIT counts=$COUNT_EXIT)"
  fi
  exit 1
fi
if [ "$NOT_RUN" -ne 0 ]; then
  echo "SCOPED NOT RUN (${TASKS[*]}) — a named test task did not execute; this run proved nothing about it"
  exit 1
fi
if [ "$MODE" = boundary ]; then
  echo "GATE GREEN"
else
  echo "SCOPED GREEN (${TASKS[*]}) — NOT a boundary gate"
fi
