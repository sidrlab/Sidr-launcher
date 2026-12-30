#!/usr/bin/env bash
# The gate (skill `sidr-gate`; when each run is owed — docs/adr/2026-12-30-development-process.md).
#
#   tools/gate.sh                          the full gate: every module, nothing reused, `GATE GREEN` only with no failure
#                                          and a total at or above the floor, the sum of tools/gate-baseline.tsv
#   tools/gate.sh --scoped :module:task …  the named modules only: `SCOPED GREEN`, which is not the gate
#   tools/gate.sh --owed                   builds nothing: which of the two the changes since the last green full gate need
#
# Every refusal below stands for a run that once lied. Counts come from the JUnit XML, because a console cut by `tail`
# showed a red gate as exit 0; old XML is deleted first, because it lies both ways; the two modes carry different
# labels, because a forgotten `--scoped` once printed `GATE GREEN` over one module. `tools/gate-test.sh` checks every
# verdict against a fake gradlew, without Gradle.
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_ROOT"

JDK17="${SIDR_JDK17:-/usr/lib/jvm/java-17-openjdk}"

MODE=full
case "${1:-}" in
  --scoped)  MODE=scoped; shift ;;
  --owed)    MODE=owed;   shift ;;
  -h|--help) echo "usage: tools/gate.sh | --scoped :module:task … | --owed"; exit 0 ;;
esac

# The commit of the last green full gate on this machine. No record means «owed», never «not owed».
LAST_GREEN=build/gate-last-green

# What the changes since that commit need: the scoped command, then whether the full gate is owed. Only `:app` depends on
# a feature or data module, so there a scoped run sees every break that a test can show. `:domain:jvmTest` goes with any
# code: its privacy guards read the sources of every module. A path this list does not know is «owed».
owed() {
  local base changed f m t shared=() modules=() tasks=()
  base="$(cat "$LAST_GREEN" 2>/dev/null || true)"
  # An empty or unknown commit fails here. `--no-renames`: a file moved out of shared code must show its old path.
  changed="$(git diff --name-only --no-renames "$base" -- 2>/dev/null && git ls-files --others --exclude-standard)" || {
    echo "FULL GATE OWED :: no green full gate is recorded in $LAST_GREEN on this machine"
    return 0
  }
  if [ -z "$changed" ]; then
    echo "FULL GATE NOT OWED :: nothing changed since the last green one, ${base:0:8}"
    return 0
  fi
  while IFS= read -r f; do
    case "$f" in
      *.gradle.kts|tools/gate.sh|app/lint-baseline.xml) shared+=("$f") ;;
      docs/*|ai-context/*|.claude/*|tools/*|*.md) continue ;;
      app/*|data/*|feature/*|consumer/*) ;;
      *) shared+=("$f") ;;
    esac
    modules+=(domain)
    case "$f" in
      core/*/*|data/*/*|feature/*/*|consumer/*/*) m="${f#*/}"; modules+=("${f%%/*}/${m%%/*}") ;;
    esac
  done <<< "$changed"
  if [ "${#modules[@]}" -gt 0 ]; then
    while IFS= read -r m; do
      case "$m" in
        domain)     t=":domain:jvmTest" ;;
        consumer/*) t=":${m//\//:}:test" ;;
        *)          t=":${m//\//:}:testDebugUnitTest"; [ -d "$m/src/test" ] || continue ;;
      esac
      tasks+=("$t")
    done < <(printf '%s\n' "${modules[@]}" | sort -u)
  fi
  echo "== changed since the last green full gate, ${base:0:8} =="
  echo "SCOPED RUN :: tools/gate.sh --scoped ${tasks[*]:+${tasks[*]} }:app:testDebugUnitTest"
  if [ "${#shared[@]}" -gt 0 ]; then
    echo "FULL GATE OWED :: shared code or the build changed (${#shared[@]} files, first ${shared[0]}) — once, after the owner's acceptance"
  else
    echo "FULL GATE NOT OWED :: no shared code and no build file changed — the scoped run is enough until the merge into master, where Android Lint runs too"
  fi
}
if [ "$MODE" = owed ]; then
  owed
  exit 0
fi

[ -d "$JDK17" ] || { echo "FATAL: JDK 17 not found at $JDK17 (set SIDR_JDK17)" >&2; exit 2; }

DEFAULT_TASKS=(:domain:jvmTest testDebugUnitTest assembleDebug :consumer:jvm:test :app:lintDebug)
TASKS=("$@")

if [ "$MODE" = full ] && [ "${#TASKS[@]}" -gt 0 ]; then
  echo "FATAL: the full gate takes no task list. For a subset use --scoped :module:task …" >&2
  exit 2
fi
if [ "$MODE" = full ]; then
  TASKS=("${DEFAULT_TASKS[@]}")
fi

# The task path answers which results a scoped run may clear and count, so every task names its module.
if [ "$MODE" = scoped ]; then
  [ "$#" -gt 0 ] || { echo "FATAL: --scoped needs at least one :module:task" >&2; exit 2; }
  for t in "${TASKS[@]}"; do
    case "$t" in
      :*:*) ;;
      *) echo "FATAL: --scoped takes only fully-qualified :module:task (got '$t'). An unqualified task runs every module." >&2; exit 2 ;;
    esac
  done
fi

# One Python program, run twice: `check-baseline` before Gradle starts, so that a missing floor costs no build, then the count.
IFS= read -r -d '' COUNTER_PY <<'PY' || true
import sys, glob, os, re
from xml.etree import ElementTree as ET

root, mode = sys.argv[1], sys.argv[2]
named = list(dict.fromkeys(sys.argv[3:]))
BASELINE_REL = os.path.join("tools", "gate-baseline.tsv")
LAST_REL = os.path.join("build", "gate-last-full.tsv")
HEADER = "module\ttests"


def read_baseline():
    """A header, then `module<TAB>count` rows; the floor is their sum. Every doubt is FATAL, exit 2."""
    def fatal(why):
        print(f"FATAL: {BASELINE_REL} {why} — the full gate has no floor without it", file=sys.stderr)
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
below_baseline = False
if mode == "full":
    # Written whatever the verdict, and before the baseline is read again, so the counts survive a vanished baseline.
    os.makedirs(os.path.join(root, "build"), exist_ok=True)
    with open(os.path.join(root, LAST_REL), "w", encoding="utf-8") as out:
        out.write(HEADER + "\n")
        for module in sorted(per_module):
            out.write(f"{module}\t{per_module[module][0]}\n")
    baseline = read_baseline()
    floor = sum(baseline.values())
    # A drop is marked, not judged: a sum cannot tell «two added» from «two added and two lost», the reader can.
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
    print(f"== this run's counts written to {LAST_REL} (to raise the floor, copy it to {BASELINE_REL} — only from a green run) ==")
    if total[0] < floor:
        below_baseline = True
        print(f"BELOW BASELINE :: tests={total[0]} < {floor} — a full gate that counts "
              f"fewer tests than the floor is not green")
else:
    print(f"SCOPED: this table counts the named modules only — NOT comparable with the floor "
          f"({BASELINE_REL})")
sys.exit(1 if (total[1] or total[2] or below_baseline) else 0)
PY

if [ "$MODE" = full ]; then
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
if [ "$MODE" = full ]; then
  echo "== full: clearing build/test-results everywhere =="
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

# The daemon and the build cache are on, and together they can hand a test task its old green XML instead of running it.
# So the full gate reruns every task, and a scoped run turns the cache and the remembered file state off, keeping only
# the up-to-date checks of compilation. `--continue`: a red run names every red module, not the first one.
GRADLE_ARGS=("-Porg.gradle.java.installations.paths=$JDK17" --console=plain --continue)
if [ "$MODE" = full ]; then
  GRADLE_ARGS+=(--rerun-tasks)
else
  GRADLE_ARGS+=(--no-build-cache --no-watch-fs)
fi

# Taken before the build: whatever is edited while it runs then shows up as a change since this commit.
TESTED=""
[ -n "$(git status --porcelain 2>&1)" ] || TESTED="$(git rev-parse HEAD)"

LOG="$(mktemp -t sidr-gate-XXXXXX.log)"
echo "== log: $LOG =="
echo "== $MODE: ${TASKS[*]} ${GRADLE_ARGS[*]} =="
# `set +e`: the run this script exists to report is the one that fails.
set +e
./gradlew "${GRADLE_ARGS[@]}" "${TASKS[@]}" > "$LOG" 2>&1
GRADLE_EXIT=$?
set -e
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
    # Its results were cleared and the cache is off: a test task that did not execute proved nothing.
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
if [ "$MODE" = full ]; then
  CENSUS_IN_RUN=yes
else
  for t in "${TASKS[@]}"; do case "$t" in :app:*) CENSUS_IN_RUN=yes ;; esac; done
fi
if [ "$CENSUS_IN_RUN" = yes ]; then
  CENSUS="$(grep -rhoE --include='*.xml' 'REGISTRY :: .*' app/build/test-results/ 2>/dev/null || true)"
  if [ -n "$CENSUS" ]; then
    printf '%s\n' "${CENSUS%%$'\n'*}"
  else
    echo "REGISTRY :: not captured — :app ran but printed no census"
  fi
else
  echo "REGISTRY :: not in this run (no :app task named)"
fi

echo "== log kept at: $LOG =="
if [ "$MODE" = full ] && [ "$COUNT_EXIT" -eq 2 ]; then
  echo "FATAL: no readable floor at the end of the run — no verdict (gradle=$GRADLE_EXIT)" >&2
  exit 2
fi
# Named before either verdict: a red run must not hide a module Gradle never reached.
for t in ${NOT_RUN_TASKS[@]+"${NOT_RUN_TASKS[@]}"}; do
  echo "SCOPED NOT RUN :: $t — did not execute"
done
if [ "$GRADLE_EXIT" -ne 0 ] || [ "$COUNT_EXIT" -ne 0 ]; then
  if [ "$MODE" = full ]; then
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
if [ "$MODE" = full ]; then
  if [ -n "$TESTED" ]; then
    printf '%s\n' "$TESTED" > "$LAST_GREEN"
  else
    echo "NOT RECORDED :: the run started with uncommitted changes, so $LAST_GREEN is left as it was"
  fi
  echo "GATE GREEN"
else
  echo "SCOPED GREEN (${TASKS[*]}) — NOT the full gate"
  owed
fi
