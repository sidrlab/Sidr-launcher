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
# A scenario line is `task <:module:task> <executed|failed|up-to-date|absent> [tests] [failures]`, `sh <command>` for what
# happens in the tree while Gradle runs, or `exit <code>`.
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
    sh) eval "$a $b $c $d" ;;
    exit) code="$a" ;;
  esac
done < "$FAKE_SCENARIO"
echo "$n actionable tasks: $n executed"
exit "$code"
FAKE
  chmod +x "$1/gradlew"
}

# run_gate <scenario> <baseline-text|NONE> [gate args…] — sets OUT, RC, ARGV, SB
# With EDIT set, the sandbox is a git repository with one commit (its hash in BASE), and EDIT is evaluated on top of it.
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
  if [ -n "${EDIT:-}" ]; then
    mkdir -p "$SB/domain" "$SB/feature/x/src/test" "$SB/feature/bare" "$SB/build" "$SB/data/y/src/test" \
      "$SB/consumer/jvm" "$SB/core/ui/src/test" "$SB/gradle"
    printf 'build/\nargv\n' > "$SB/.gitignore"
    touch "$SB/domain/A.kt" "$SB/feature/x/X.kt" "$SB/feature/bare/B.kt"
    git -C "$SB" init -q
    git -C "$SB" add -A
    git -C "$SB" -c user.name=t -c user.email=t@t commit -q -m base
    BASE="$(git -C "$SB" rev-parse HEAD)"
    (cd "$SB" && eval "$EDIT")
  fi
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

begin "c: scoped green, both executed -> SCOPED GREEN … — NOT the full gate, exit 0"
run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 2
exit 0" NONE --scoped :a:testDebugUnitTest :b:testDebugUnitTest
want_rc 0
want "SCOPED GREEN (:a:testDebugUnitTest :b:testDebugUnitTest) — NOT the full gate"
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

begin "d2: full gate passes --continue and --rerun-tasks"
run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 2
exit 0" "$BASE5"
want_argv "--continue"
want_argv "--rerun-tasks"
for t in :domain:jvmTest testDebugUnitTest assembleDebug :consumer:jvm:test :app:lintDebug; do want_argv "$t"; done
end

begin "e: full gate green at the floor -> GATE GREEN, per-module deltas, build/gate-last-full.tsv written"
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
want_file "$SB/build/gate-last-full.tsv" "module${TAB}tests
a${TAB}3
b${TAB}2"
end

begin "f: full gate below the floor -> GATE RED + BELOW BASELINE, exit 1"
run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 1
exit 0" "$BASE5"
want_rc 1
want "GATE RED"
want "BELOW BASELINE :: tests=4 < 5"
want "DELTA :: b now=1 baseline=2 delta=-1  <<< DROP"
want_not "GATE GREEN"
want_file "$SB/build/gate-last-full.tsv" "module${TAB}tests
a${TAB}3
b${TAB}1"
end

begin "g: full gate per-module drop, total >= floor -> GATE GREEN with the drop marked"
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

begin "g2: full gate, a baseline module wrote no XML, total >= floor -> green, the missing module marked"
run_gate "task :a:testDebugUnitTest executed 3
task :c:testDebugUnitTest executed 4
exit 0" "$BASE5"
want_rc 0
want "GATE GREEN"
want "DELTA :: b now=- baseline=2 delta=-2  <<< DROP (in the baseline, no XML in this run)"
end

begin "g3: full gate with a failing test at/above the floor -> GATE RED"
run_gate "task :a:testDebugUnitTest failed 3 1
task :b:testDebugUnitTest executed 2
exit 1" "$BASE5"
want_rc 1
want "GATE RED"
want_not "GATE GREEN"
end

begin "g4: full gate, every test green but Gradle red (lint, a compile error) -> GATE RED"
run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 2
exit 1" "$BASE5"
want_rc 1
want "GATE RED (gradle=1 counts=0)"
want_not "GATE GREEN"
end

begin "g5: scoped, every test green but Gradle red -> SCOPED RED"
run_gate "task :a:testDebugUnitTest executed 3
exit 1" NONE --scoped :a:testDebugUnitTest
want_rc 1
want "SCOPED RED"
want_not "SCOPED GREEN"
end

STALE='for m in a c; do mkdir -p $m/build/test-results/old; echo "<testsuite tests=\"7\" failures=\"1\"><testcase name=\"old\"><failure/></testcase></testsuite>" > $m/build/test-results/old/TEST-Old.xml; done'

begin "g6: full gate, red XML left by an earlier run -> deleted, not counted"
EDIT="$STALE" run_gate "task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 2
exit 0" "$BASE5"
want "GATE GREEN"
want "DELTA :: TOTAL now=5"
want_not "FAILED ::"
end

begin "g7: scoped, red XML left in the named module and in another -> neither is counted"
EDIT="$STALE" run_gate "task :a:testDebugUnitTest executed 3
exit 0" NONE --scoped :a:testDebugUnitTest
want "SCOPED GREEN"
want_not "FAILED ::"
want_not "NO RESULTS"
end

begin "h: full gate with no baseline file -> FATAL, exit 2, Gradle never started"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" NONE
want_rc 2
want "FATAL"
want_not "GATE GREEN"
want_no_gradle
end

begin "h2: full gate with a non-numeric baseline row -> FATAL, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" "module${TAB}tests
a${TAB}three
"
want_rc 2
want "FATAL"
want_no_gradle
end

begin "h3: full gate with a wrong baseline header -> FATAL, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" "name${TAB}count
a${TAB}3
"
want_rc 2
want "FATAL"
want_no_gradle
end

begin "h4: full gate with a header-only baseline (floor would be 0) -> FATAL, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" "module${TAB}tests
"
want_rc 2
want "FATAL"
want_no_gradle
end

begin "h5: full gate with a duplicated baseline module -> FATAL, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
exit 0" "module${TAB}tests
a${TAB}3
a${TAB}2
"
want_rc 2
want "FATAL"
want_no_gradle
end

begin "i: full gate given a positional task list -> FATAL, exit 2"
run_gate "exit 0" "$BASE5" :a:testDebugUnitTest
want_rc 2
want "FATAL: the full gate takes no task list"
want_no_gradle
end

begin "i2: scoped given an unqualified task -> FATAL, exit 2"
run_gate "exit 0" "$BASE5" --scoped testDebugUnitTest
want_rc 2
want "FATAL: --scoped takes only fully-qualified :module:task"
want_no_gradle
end

begin "h6: the baseline file vanishes while Gradle runs -> no verdict, exit 2"
run_gate "task :a:testDebugUnitTest executed 3
sh rm tools/gate-baseline.tsv
exit 0" "$BASE5"
want_rc 2
want "FATAL: no readable floor"
want_not "GATE GREEN"
end

begin "i4: --scoped without a task -> FATAL, exit 2"
run_gate "exit 0" "$BASE5" --scoped
want_rc 2
want "FATAL: --scoped needs at least one"
want_no_gradle
end

begin "i5: scoped with a module that does not exist -> FATAL, exit 2"
run_gate "exit 0" "$BASE5" --scoped :nowhere:testDebugUnitTest
want_rc 2
want "FATAL: no module directory 'nowhere'"
want_no_gradle
end

begin "i6: no JDK 17 -> FATAL, exit 2"
EDIT="rmdir jdk" run_gate "exit 0" "$BASE5"
want_rc 2
want "FATAL: JDK 17 not found"
want_no_gradle
end

begin "i3: scoped needs no baseline file (it prints no baseline comparison)"
run_gate "task :a:testDebugUnitTest executed 1
exit 0" NONE --scoped :a:testDebugUnitTest
want_rc 0
want "SCOPED GREEN"
end

# What the changes since the last green full gate need. An unknown answer is «owed».
RECORD='git rev-parse HEAD > build/gate-last-green'

begin "j: owed, a feature module changed -> its scoped run with :domain and :app, no full gate"
EDIT="$RECORD; echo x > feature/x/X.kt" run_gate "exit 0" NONE --owed
want_rc 0
want "SCOPED RUN :: tools/gate.sh --scoped :domain:jvmTest :feature:x:testDebugUnitTest :app:testDebugUnitTest"
want "FULL GATE NOT OWED"
want_no_gradle
end

begin "j2: owed, an untracked file in domain -> the full gate"
EDIT="$RECORD; echo x > domain/New.kt" run_gate "exit 0" NONE --owed
want "FULL GATE OWED :: shared code or the build changed (1 files, first domain/New.kt)"
want_not "NOT OWED"
end

begin "j3: owed, a file moved out of domain and committed -> the full gate"
EDIT="$RECORD; git mv domain/A.kt feature/x/A.kt; git -c user.name=t -c user.email=t@t commit -qm m" run_gate "exit 0" NONE --owed
want "FULL GATE OWED"
want_not "NOT OWED"
end

begin "j4: owed, a build file of a feature module -> the full gate"
EDIT="$RECORD; echo x > feature/x/build.gradle.kts" run_gate "exit 0" NONE --owed
want "FULL GATE OWED"
want_not "NOT OWED"
end

begin "j5: owed, only a document changed -> scoped :app alone"
EDIT="$RECORD; echo x > README.md" run_gate "exit 0" NONE --owed
want "SCOPED RUN :: tools/gate.sh --scoped :app:testDebugUnitTest"
want "FULL GATE NOT OWED"
end

begin "j6: owed, a module without tests is not named, its change still takes :domain and :app"
EDIT="$RECORD; echo x > feature/bare/B.kt" run_gate "exit 0" NONE --owed
want "SCOPED RUN :: tools/gate.sh --scoped :domain:jvmTest :app:testDebugUnitTest"
end

begin "j7: owed, nothing recorded -> the full gate"
EDIT=":" run_gate "exit 0" NONE --owed
want "FULL GATE OWED :: no green full gate is recorded"
want_not "NOT OWED"
end

begin "j8: owed, the recorded commit is unknown here -> the full gate"
EDIT="echo 0123456789012345678901234567890123456789 > build/gate-last-green" run_gate "exit 0" NONE --owed
want "FULL GATE OWED"
want_not "NOT OWED"
end

begin "j9: owed, any path of shared code, the build, the gate or an unknown one -> the full gate"
for f in core/ui/X.kt gradle/libs.versions.toml gradle.properties gradlew tools/gate.sh app/lint-baseline.xml \
  newmodule/X.kt domain/Цель.kt feature/Цель.kt; do
  EDIT="$RECORD; mkdir -p newmodule; echo '# x' >> $f" run_gate "exit 0" NONE --owed
  want "FULL GATE OWED :: shared code or the build changed (1 files"
  want_not "NOT OWED"
done
end

begin "j10: owed, data and consumer modules are named with their own tasks"
EDIT="$RECORD; echo x > data/y/Y.kt; echo x > consumer/jvm/J.kt" run_gate "exit 0" NONE --owed
want "SCOPED RUN :: tools/gate.sh --scoped :consumer:jvm:test :data:y:testDebugUnitTest :domain:jvmTest :app:testDebugUnitTest"
want "FULL GATE NOT OWED"
end

begin "j11: owed, only :app changed -> :domain goes with it"
EDIT="$RECORD; echo x > app/A.kt" run_gate "exit 0" NONE --owed
want "SCOPED RUN :: tools/gate.sh --scoped :domain:jvmTest :app:testDebugUnitTest"
want "FULL GATE NOT OWED"
end

begin "j12: owed, nothing changed or only the floor was raised -> no full gate"
EDIT="$RECORD" run_gate "exit 0" NONE --owed
want "FULL GATE NOT OWED :: nothing changed"
want_not "SCOPED RUN"
EDIT="$RECORD; echo x > tools/gate-baseline.tsv" run_gate "exit 0" NONE --owed
want "FULL GATE NOT OWED"
end

GREEN5="task :a:testDebugUnitTest executed 3
task :b:testDebugUnitTest executed 2
exit 0"

begin "k: a green full gate on a clean tree records its commit"
EDIT=":" run_gate "$GREEN5" "$BASE5"
want "GATE GREEN"
want_file "$SB/build/gate-last-green" "$BASE"
end

begin "k2: a green full gate on uncommitted changes records nothing"
EDIT="echo x > domain/A.kt" run_gate "$GREEN5" "$BASE5"
want "GATE GREEN"
want "NOT RECORDED"
[ ! -e "$SB/build/gate-last-green" ] || problems+=$'\n'"         recorded a commit that was not what ran"
end

begin "k5: a commit made while the gate runs is not recorded as tested"
EDIT=":" run_gate "sh echo x > domain/A.kt; git -c user.name=t -c user.email=t@t commit -qam later
$GREEN5" "$BASE5"
want "GATE GREEN"
want_file "$SB/build/gate-last-green" "$BASE"
end

begin "k3: a red full gate leaves the previous record alone"
EDIT="echo previous > build/gate-last-green" run_gate "task :a:testDebugUnitTest failed 3 1
task :b:testDebugUnitTest executed 2
exit 1" "$BASE5"
want "GATE RED"
want_file "$SB/build/gate-last-green" "previous"
end

begin "k4: a scoped green run says whether the full gate is owed"
EDIT="$RECORD; echo x > domain/A.kt" run_gate "task :a:testDebugUnitTest executed 1
exit 0" NONE --scoped :a:testDebugUnitTest
want "SCOPED GREEN"
want "FULL GATE OWED"
end

printf '\n%d cases, %d FAIL\n' "$total" "$failed"
[ "$failed" -eq 0 ]
