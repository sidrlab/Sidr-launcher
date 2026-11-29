#!/usr/bin/env bash
# Checks the verdicts of tools/gate.sh without Gradle: one harmless command, `tools/gate-test.sh`, runs every case and
# prints `ok` / `FAIL` per case and a summary; exit 1 on any FAIL.
#
# How: each case builds a throw-away sandbox repo in `mktemp -d` — a copy of tools/gate.sh, a fake `./gradlew` that
# follows a scenario file (which `> Task …` lines to print, which JUnit XML to write, which exit code to return) and
# records its own argv, module directories, a fake JDK directory passed as SIDR_JDK17, and a tools/gate-baseline.tsv.
# tools/gate.sh itself carries no test-only hook: it runs `./gradlew` from the directory it lives in, and in the
# sandbox that is the fake.
#
# A scenario line is `task <:module:task> <executed|failed|up-to-date|absent> [tests] [failures]` or `exit <code>`.
# An executed/failed task writes <module>/build/test-results/<task>/TEST-Fake.xml with that many testcases.
#
# The green cases matter as much as the red ones: a gate that says RED to everything also passes every red case.

set -uo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
gate_src="$here/gate.sh"
[ -r "$gate_src" ] || { echo "no gate script at $gate_src" >&2; exit 1; }

work="$(mktemp -d -t sidr-gate-test-XXXXXX)"
trap 'rm -rf "$work"' EXIT

TAB="$(printf '\t')"
total=0
failed=0
seq=0

write_fake_gradlew() {
  cat > "$1/gradlew" <<'FAKE'
#!/usr/bin/env bash
printf '%s\n' "$@" > "$FAKE_ARGV"
code=0
n=0
while read -r kind a b c d; do
  case "$kind" in
    task)
      t="$a"; st="$b"; tests="${c:-0}"; fails="${d:-0}"
      m="${t#:}"; m="${m%:*}"; m="${m//://}"
      case "$st" in
        executed|failed)
          dir="$m/build/test-results/${t##*:}"
          mkdir -p "$dir"
          {
            echo '<?xml version="1.0" encoding="UTF-8"?>'
            echo "<testsuite name=\"Fake\" tests=\"$tests\" failures=\"$fails\" errors=\"0\" skipped=\"0\">"
            i=0
            while [ "$i" -lt "$tests" ]; do
              if [ "$i" -lt "$fails" ]; then
                echo "<testcase classname=\"Fake\" name=\"t$i\"><failure message=\"planted\"/></testcase>"
              else
                echo "<testcase classname=\"Fake\" name=\"t$i\"/>"
              fi
              i=$((i + 1))
            done
            echo '</testsuite>'
          } > "$dir/TEST-Fake.xml"
          n=$((n + 1))
          if [ "$st" = failed ]; then echo "> Task $t FAILED"; else echo "> Task $t"; fi
          ;;
        up-to-date) echo "> Task $t UP-TO-DATE" ;;
        absent) ;;
      esac
      ;;
    exit) code="$a" ;;
  esac
done < "$FAKE_SCENARIO"
echo "$n actionable tasks: $n executed"
exit "$code"
FAKE
  chmod +x "$1/gradlew"
}

# run_gate <scenario> <baseline-text|NONE> [gate args…] — sets OUT, RC, ARGV, SB
run_gate() {
  local scen="$1" base="$2"
  shift 2
  seq=$((seq + 1))
  SB="$work/sb$seq"
  mkdir -p "$SB/tools" "$SB/jdk" "$SB/a" "$SB/b" "$SB/c" "$SB/app"
  cp "$gate_src" "$SB/tools/gate.sh"
  write_fake_gradlew "$SB"
  printf '%s\n' "$scen" > "$SB/scenario"
  [ "$base" = NONE ] || printf '%s' "$base" > "$SB/tools/gate-baseline.tsv"
  OUT="$(cd "$SB" && SIDR_JDK17="$SB/jdk" FAKE_SCENARIO="$SB/scenario" FAKE_ARGV="$SB/argv" \
    bash tools/gate.sh "$@" 2>&1)"
  RC=$?
  ARGV="$(cat "$SB/argv" 2>/dev/null || true)"
}

begin() { name="$1"; problems=""; }
want_rc() { [ "$RC" -eq "$1" ] || problems+=$'\n'"         exit=$RC, wanted $1"; }
want() { grep -qF -- "$1" <<<"$OUT" || problems+=$'\n'"         missing from output: «$1»"; }
want_not() { if grep -qF -- "$1" <<<"$OUT"; then problems+=$'\n'"         unexpected in output: «$1»"; fi; }
want_argv() { grep -qxF -- "$1" <<<"$ARGV" || problems+=$'\n'"         gradlew argv lacks: «$1»"; }
want_no_gradle() { [ -z "$ARGV" ] || problems+=$'\n'"         gradlew was invoked, wanted it not to be"; }
want_file() { # <path> <expected content>
  if [ ! -f "$1" ]; then problems+=$'\n'"         file not written: $1"
  elif [ "$(cat "$1")" != "$2" ]; then problems+=$'\n'"         file $1 has:"$'\n'"$(cat "$1")"; fi
}
end() {
  total=$((total + 1))
  if [ -z "$problems" ]; then
    printf '  ok    %s\n' "$name"
  else
    failed=$((failed + 1))
    printf '  FAIL  %s%s\n' "$name" "$problems"
    if [ -n "${GATE_TEST_VERBOSE:-}" ]; then printf '%s\n' "$OUT" | sed 's/^/           | /'; fi
  fi
}

BASE5="module${TAB}tests
a${TAB}3
b${TAB}2
"

# (a) the defect of 2026-11-29 (mutation P6): :a red, :b never executed — the verdict must name :b.
begin "a: scoped, first module red, second not executed -> SCOPED RED and SCOPED NOT RUN :: :b"
run_gate "task :a:testDebugUnitTest failed 3 1
task :b:testDebugUnitTest absent
exit 1" NONE --scoped :a:testDebugUnitTest :b:testDebugUnitTest
want_rc 1
want "SCOPED RED"
want "SCOPED NOT RUN :: :b:testDebugUnitTest — did not execute"
want_not "SCOPED NOT RUN :: :a:testDebugUnitTest"
want_not "SCOPED GREEN"
want_not "GATE GREEN"
end

begin "a2: scoped red, every named task executed -> SCOPED RED, no NOT RUN line"
run_gate "task :a:testDebugUnitTest failed 3 1
task :b:testDebugUnitTest executed 2
exit 1" NONE --scoped :a:testDebugUnitTest :b:testDebugUnitTest
want_rc 1
want "SCOPED RED"
want "FAILED :: a :: Fake > t0"
want_not "SCOPED NOT RUN"
end

# (b) a green run whose named test task was UP-TO-DATE proved nothing about it.
begin "b: scoped green, a named test task UP-TO-DATE -> SCOPED NOT RUN, exit 1"
run_gate "task :a:testDebugUnitTest up-to-date
task :b:testDebugUnitTest executed 2
exit 0" NONE --scoped :a:testDebugUnitTest :b:testDebugUnitTest
want_rc 1
want "SCOPED NOT RUN (:a:testDebugUnitTest :b:testDebugUnitTest)"
want "SCOPED NOT RUN :: :a:testDebugUnitTest — did not execute"
want_not "SCOPED NOT RUN :: :b:testDebugUnitTest"
want_not "SCOPED GREEN"
end

begin "c: scoped green, both executed -> SCOPED GREEN … — NOT a boundary gate, exit 0"
run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 2
exit 0" NONE --scoped :a:testDebugUnitTest :b:testDebugUnitTest
want_rc 0
want "SCOPED GREEN (:a:testDebugUnitTest :b:testDebugUnitTest) — NOT a boundary gate"
want_not "NOT RUN"
want_not "BASELINE"
end

begin "d: scoped passes --continue (and keeps --no-build-cache --no-watch-fs, no --rerun-tasks)"
run_gate "task :a:testDebugUnitTest executed 1
exit 0" NONE --scoped :a:testDebugUnitTest
want_argv "--continue"
want_argv "--no-build-cache"
want_argv "--no-watch-fs"
if grep -qxF -- "--rerun-tasks" <<<"$ARGV"; then problems+=$'\n'"         scoped argv has --rerun-tasks"; fi
end

begin "d2: boundary passes --continue and --rerun-tasks"
run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 2
exit 0" "$BASE5"
want_argv "--continue"
want_argv "--rerun-tasks"
end

begin "e: boundary green at the floor -> GATE GREEN, per-module deltas, build/gate-last-boundary.tsv written"
run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 2
exit 0" "$BASE5"
want_rc 0
want "GATE GREEN"
want "DELTA :: a now=3 baseline=3 delta=+0"
want "DELTA :: b now=2 baseline=2 delta=+0"
want "DELTA :: TOTAL now=5 baseline=5 delta=+0"
want "BASELINE (sum of tools/gate-baseline.tsv, 2 modules): tests=5 failures=0 errors=0"
want_not "DROP"
want_not "BELOW BASELINE"
want_file "$SB/build/gate-last-boundary.tsv" "module${TAB}tests
a${TAB}3
b${TAB}2"
end

begin "f: boundary below the floor -> GATE RED + BELOW BASELINE, exit 1"
run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 1
exit 0" "$BASE5"
want_rc 1
want "GATE RED"
want "BELOW BASELINE :: tests=4 < 5"
want "DELTA :: b now=1 baseline=2 delta=-1  <<< DROP"
want_not "GATE GREEN"
want_file "$SB/build/gate-last-boundary.tsv" "module${TAB}tests
a${TAB}3
b${TAB}1"
end

begin "g: boundary per-module drop, total >= floor -> GATE GREEN with the drop marked"
run_gate "task :a:testDebugUnitTest executed 2
task :b:testDebugUnitTest executed 2
task :c:testDebugUnitTest executed 2
exit 0" "$BASE5"
want_rc 0
want "GATE GREEN"
want "DELTA :: a now=2 baseline=3 delta=-1  <<< DROP"
want "DELTA :: c now=2 baseline=- delta=+2  (new — not in the baseline)"
want "DELTA :: TOTAL now=6 baseline=5 delta=+1"
end

begin "g2: boundary, a baseline module wrote no XML, total >= floor -> green, the missing module marked"
run_gate "task :a:testDebugUnitTest executed 3
task :c:testDebugUnitTest executed 4
exit 0" "$BASE5"
want_rc 0
want "GATE GREEN"
want "DELTA :: b now=- baseline=2 delta=-2  <<< DROP (in the baseline, no XML in this run)"
end

begin "g3: boundary with a failing test at/above the floor -> GATE RED"
run_gate "task :a:testDebugUnitTest failed 3 1
task :b:testDebugUnitTest executed 2
exit 1" "$BASE5"
want_rc 1
want "GATE RED"
want_not "GATE GREEN"
end

begin "h: boundary with no baseline file -> FATAL, exit 2, Gradle never started"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" NONE
want_rc 2
want "FATAL"
want_not "GATE GREEN"
want_no_gradle
end

begin "h2: boundary with a non-numeric baseline row -> FATAL, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" "module${TAB}tests
a${TAB}three
"
want_rc 2
want "FATAL"
want_no_gradle
end

begin "h3: boundary with a wrong baseline header -> FATAL, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" "name${TAB}count
a${TAB}3
"
want_rc 2
want "FATAL"
want_no_gradle
end

begin "h4: boundary with a header-only baseline (floor would be 0) -> FATAL, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" "module${TAB}tests
"
want_rc 2
want "FATAL"
want_no_gradle
end

begin "h5: boundary with a duplicated baseline module -> FATAL, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" "module${TAB}tests
a${TAB}3
a${TAB}2
"
want_rc 2
want "FATAL"
want_no_gradle
end

begin "i: boundary given a positional task list -> FATAL, exit 2"
run_gate "exit 0" "$BASE5" :a:testDebugUnitTest
want_rc 2
want "FATAL: a boundary run takes no task list"
want_no_gradle
end

begin "i2: scoped given an unqualified task -> FATAL, exit 2"
run_gate "exit 0" "$BASE5" --scoped testDebugUnitTest
want_rc 2
want "FATAL: --scoped takes only fully-qualified :module:task"
want_no_gradle
end

begin "i3: scoped needs no baseline file (it prints no baseline comparison)"
run_gate "task :a:testDebugUnitTest executed 1
exit 0" NONE --scoped :a:testDebugUnitTest
want_rc 0
want "SCOPED GREEN"
end

printf '\n%d cases, %d FAIL\n' "$total" "$failed"
[ "$failed" -eq 0 ]
