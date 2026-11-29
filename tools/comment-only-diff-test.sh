#!/usr/bin/env bash
# Checks tools/comment-only-diff.sh in both directions: one harmless command, `tools/comment-only-diff-test.sh`, runs
# every case in a throw-away git repo and prints `ok` / `FAIL` per case and a summary; exit 1 on any FAIL.
#
# The exit-1 cases matter most: the next tasks pass comment-only edits of many Kotlin files through this tool, and a
# tool that passes a code change is worse than none. The exit-0 cases keep it honest the other way: a tool that
# refuses everything also passes every exit-1 case.

set -uo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
tool="$here/comment-only-diff.sh"
[ -r "$tool" ] || { echo "no tool at $tool" >&2; exit 1; }

work="$(mktemp -d -t sidr-cod-test-XXXXXX)"
trap 'rm -rf "$work"' EXIT
repo="$work/repo"

total=0
failed=0

g() { git -C "$repo" -c user.name=t -c user.email=t@example.invalid -c commit.gpgsign=false "$@"; }

mkdir -p "$repo/src"
git init -q "$repo"
cat > "$repo/src/Foo.kt" <<'KT'
/**
 * KDoc for Foo.
 */
package demo

// a line comment
/* outer /* nested */ still outer */
class Foo {
    val url = "https://a" // trailing
    val raw = """
        raw // content
    """
    val c = '"'
    val t = "${if (x0) "a" else "b"} // inside"
    fun go(x: Int): Int = x + 1
}
KT
cat > "$repo/src/Bar.kt" <<'KT'
package demo

fun bar() = 42
KT
cat > "$repo/build.gradle.kts" <<'KT'
// build script
plugins { id("demo") }
KT
printf 'readme\n' > "$repo/README.md"
g add -A
g commit -qm base
BASE="$(g rev-parse HEAD)"

reset_tree() {
  g reset -q --hard "$BASE"
  g clean -qfdx
}

# py_replace <file> <old> <new> — the old text must occur exactly once, so a case cannot silently edit nothing.
py_replace() {
  python3 - "$repo/$1" "$2" "$3" <<'PY' || { echo "py_replace: '$2' not found exactly once in $1" >&2; exit 3; }
import sys
p, old, new = sys.argv[1], sys.argv[2], sys.argv[3]
s = open(p, encoding="utf-8").read()
if s.count(old) != 1:
    sys.exit(1)
open(p, "w", encoding="utf-8").write(s.replace(old, new))
PY
}

# check <name> <expected exit> [base] — runs the tool from inside the repo
check() {
  local name="$1" want="$2" base="${3:-$BASE}"
  local out rc
  out="$(cd "$repo" && bash "$tool" "$base" 2>&1)"
  rc=$?
  total=$((total + 1))
  if [ "$rc" -eq "$want" ]; then
    printf '  ok    exit=%s  %s\n' "$rc" "$name"
  else
    failed=$((failed + 1))
    printf '  FAIL  exit=%s, wanted %s  %s\n' "$rc" "$want" "$name"
    printf '%s\n' "$out" | sed 's/^/           | /'
  fi
  LAST_OUT="$out"
}

reset_tree; check "unchanged tree" 0

reset_tree; py_replace src/Foo.kt "KDoc for Foo." $'KDoc for Foo, reworded\n * over two lines.'
check "KDoc edited" 0

reset_tree; py_replace src/Foo.kt $'// a line comment\n' ""
check "a // comment line removed" 0

reset_tree; py_replace src/Foo.kt " // trailing" ""
check "a trailing // comment removed" 0

reset_tree; py_replace src/Foo.kt "/* outer /* nested */ still outer */" "/* outer /* nested, edited */ still outer, edited */"
check "nested /* /* */ */ comment edited" 0

reset_tree; py_replace src/Foo.kt "    fun go" $'\n\n        fun go'
check "indentation and blank lines only" 0

reset_tree; py_replace src/Foo.kt "class Foo {" "class Fob {"
check "an identifier changed" 1

reset_tree; py_replace src/Foo.kt "x + 1" "x + 2"
check "a number changed" 1

reset_tree; py_replace src/Foo.kt '"https://a"' '"https://b"'
check "a string literal changed after the // inside it" 1

reset_tree; py_replace src/Foo.kt "raw // content" "raw // CONTENT"
check "a raw string's content changed" 1

reset_tree; py_replace src/Foo.kt '"https://a" // trailing' '"https://a" + q // trailing'
check "// inside a string, then a real code change on the same line" 1

reset_tree; py_replace src/Foo.kt 'else "b"} // inside' 'else "B"} // inside'
check "a string inside a \${…} template changed" 1

reset_tree; py_replace src/Foo.kt "val c = '\"'" "val c = '\\''"
check "a char literal changed" 1

reset_tree; printf 'package demo\nval y = 1\n' > "$repo/src/New.kt"
check "a new (untracked) file with code" 1

reset_tree; printf 'package demo\nval y = 1\n' > "$repo/src/New.kt"; g add src/New.kt
check "a new (staged) file with code" 1

reset_tree; printf '/** only */\n// comments\n\n' > "$repo/src/Notes.kt"
check "a new file with only comments" 0

reset_tree; rm "$repo/src/Bar.kt"
check "a deleted file with code" 1

reset_tree; g mv src/Bar.kt src/Baz.kt; py_replace src/Baz.kt "fun bar" $'// moved\nfun bar'
check "a staged rename with a comment-only edit (compared by content)" 0

reset_tree; g mv src/Bar.kt src/Baz.kt; py_replace src/Baz.kt "42" "43"
check "a staged rename with a code edit" 1

reset_tree; py_replace build.gradle.kts "// build script" "// build script, reworded"
check "a .kts comment edited" 0

reset_tree; py_replace build.gradle.kts 'id("demo")' 'id("other")'
check "a .kts code change" 1

reset_tree; printf 'changed\n' > "$repo/README.md"
check "a non-Kotlin file changed (not checked, listed)" 0
case "$LAST_OUT" in
  *"NOT CHECKED :: README.md"*) ;;
  *) total=$((total + 1)); failed=$((failed + 1)); echo "  FAIL  non-Kotlin file not listed as NOT CHECKED" ;;
esac

reset_tree; py_replace src/Foo.kt "KDoc for Foo." "KDoc, committed."; g commit -qam "comment only"
check "a committed comment-only change" 0

reset_tree; py_replace src/Foo.kt "KDoc for Foo." "KDoc, committed."; g commit -qam "comment only"
py_replace src/Bar.kt "42" "41"
check "a committed comment change plus an uncommitted code change" 1

reset_tree; py_replace src/Foo.kt $'    fun go(x: Int): Int = x + 1\n}' $'    fun go(x: Int): Int = x + 1 }'
check "a newline between tokens removed (newlines are significant in Kotlin)" 1

reset_tree; py_replace src/Foo.kt "Int = x + 1" $'Int = x /*\n*/ + 1'
check "a multi-line comment inserted mid-line (newline inside a comment: ambiguous, fail safe)" 1

reset_tree; py_replace src/Foo.kt "/* outer /* nested */ still outer */" "/* outer /* nested */ still outer"
check "an unterminated block comment (cannot classify: fail safe)" 1

reset_tree; py_replace src/Foo.kt "x + 1" "x/* stands for a space */+ 1"
check "a comment standing where a space was" 0

reset_tree; py_replace src/Foo.kt "x + 1" "x+1"
check "spaces between tokens removed (conservative: whitespace runs collapse, never vanish)" 1

reset_tree; check "a bad base" 2 "no-such-ref-anywhere"
reset_tree; check "an option-looking base" 2 "--help"
reset_tree
out="$(cd "$repo" && bash "$tool" 2>&1)"; rc=$?
total=$((total + 1))
if [ "$rc" -eq 2 ]; then printf '  ok    exit=2  no argument\n'; else failed=$((failed + 1)); printf '  FAIL  exit=%s, wanted 2  no argument\n' "$rc"; fi
out="$(cd "$work" && bash "$tool" HEAD 2>&1)"; rc=$?
total=$((total + 1))
if [ "$rc" -eq 2 ]; then printf '  ok    exit=2  outside a git repository\n'; else failed=$((failed + 1)); printf '  FAIL  exit=%s, wanted 2  outside a git repository\n' "$rc"; fi

printf '\n%d cases, %d FAIL\n' "$total" "$failed"
[ "$failed" -eq 0 ]
