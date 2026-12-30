#!/usr/bin/env bash
# tools/comment-only-diff.sh <base> — is every Kotlin change since <base> a comment/whitespace change?
#
# Exit 0 only if, between <base> and the WORKING TREE (commits since <base>, staged and unstaged edits, and untracked
# files git does not ignore), every changed `.kt` / `.kts` file differs only in comments and whitespace. Otherwise
# exit 1 and print each offending file as `CODE CHANGE :: <path> — …` with the first differing code token. A usage
# error, a base that is not a commit, or not being inside a git repository: exit 2. Non-Kotlin files are not judged;
# each is listed as `NOT CHECKED :: <path>` so the caller sees them.
#
# It is the class-В tool behind comment-only cleanups, so it is built to FAIL SAFE: whatever it cannot classify with
# certainty is reported as a code change, never passed.
#
# How. Both versions of a file are reduced to a CODE TOKEN STREAM by a small Kotlin lexer, and the streams must be
# equal. The lexer:
#   * drops comments — `//` to the end of the line, `/* … */` with NESTING (Kotlin nests block comments), KDoc;
#   * keeps every string literal WHOLE and verbatim as one token — `"…"` with escapes, raw `"""…"""` (closed by a run
#     of three or more quotes, the extra quotes being content), and their `${…}` templates, lexed recursively
#     (nested strings, braces, comments) only to find where the literal ends; the template's text stays inside the
#     token, so any edit inside a string, a comment inside a template included, is a code change. Char literals
#     `'…'` and backtick names are kept whole the same way;
#   * collapses each run of whitespace and comments into ONE separator, never into nothing: `NL` if the run holds a
#     newline outside any comment (blank lines and indentation therefore collapse — newlines matter to Kotlin's
#     statement separation, their number does not), `SP` if it holds none at all. A run whose only line break is
#     INSIDE a block comment, or is a lone `\r`, gets its own `AMB…` separator equal to nothing else: whether such a
#     break separates statements is not something this script decides, so any change that turns it into, or out
#     of, a plain space or newline is reported (fail safe). Removing the space between two tokens (`x + 1` →
#     `x+1`) is reported too: a run collapses, it never vanishes;
#   * raises on an unterminated comment, string, char literal or template, on a newline inside a one-line literal,
#     and on text that is not UTF-8 — each reported as a code change.
# A file added or deleted since <base> is compared against an empty stream, so it passes only when it is wholly
# comments/whitespace. A rename git detects (`-M`, i.e. one that is staged — `git mv`, or `git add` of both sides) is
# compared by content; an unstaged `mv` is a deletion plus an untracked addition, compared as such. A symlink, a
# type change, an unmerged path, or a rename between a Kotlin and a non-Kotlin name is a code change.
#
# Not modelled: multi-dollar strings (`$$"…"`, Kotlin 2.2+) — a file holding one in code, on either side, is reported
# as a code change. One nested inside another string's `${…}` template is NOT caught and can yield a false
# COMMENT-ONLY; the repository holds no `$$"` string (check: `git grep -n '\$\$"' -- '*.kt' '*.kts'`).
#
# What it does not claim: that a comment-only change is behaviour-neutral. Some guard tests in this repo read Kotlin
# source TEXT (comments included); the gate, not this script, says whether they still hold.
#
# `tools/comment-only-diff-test.sh` checks it in both directions.
set -uo pipefail

usage() { echo "usage: tools/comment-only-diff.sh <base-commit>" >&2; exit 2; }
[ "$#" -eq 1 ] || usage
case "$1" in ''|-*) usage ;; esac

TOP="$(git rev-parse --show-toplevel 2>/dev/null)" || { echo "FATAL: not inside a git repository" >&2; exit 2; }
BASE="$(git -C "$TOP" rev-parse --verify --quiet --end-of-options "$1^{commit}" 2>/dev/null)" \
  || { echo "FATAL: '$1' is not a commit" >&2; exit 2; }

python3 - "$TOP" "$BASE" "$1" <<'PY'
import os, subprocess, sys

top, base, base_name = sys.argv[1], sys.argv[2], sys.argv[3]
os.chdir(top)


def git(*args):
    r = subprocess.run(["git", "-c", "core.quotepath=off", *args],
                       stdout=subprocess.PIPE, stderr=subprocess.PIPE, stdin=subprocess.DEVNULL)
    if r.returncode != 0:
        msg = r.stderr.decode("utf-8", "replace").strip()
        print(f"FATAL: git {' '.join(args)} failed: {msg}", file=sys.stderr)
        sys.exit(2)
    return r.stdout


class LexError(Exception):
    pass


WS = " \t\f\r\n"


def skip_block(s, i):
    """i at '/*'; returns the index after the matching '*/' (nesting counted)."""
    n, depth, j = len(s), 0, i
    while j < n:
        if s.startswith("/*", j):
            depth += 1
            j += 2
        elif s.startswith("*/", j):
            depth -= 1
            j += 2
            if depth == 0:
                return j
        else:
            j += 1
    raise LexError(f"unterminated block comment at offset {i}")


def skip_line_comment(s, i):
    n, j = len(s), i + 2
    while j < n and s[j] not in "\r\n":
        j += 1
    return j


def scan_char(s, i):
    n, j = len(s), i + 1
    while j < n:
        c = s[j]
        if c == "\\":
            j += 2
            continue
        if c == "'":
            if j - i > 12:  # longest legal one is '\uXXXX' — anything longer is not understood
                raise LexError(f"implausible char literal at offset {i}")
            return j + 1
        if c in "\r\n":
            break
        j += 1
    raise LexError(f"unterminated char literal at offset {i}")


def scan_backtick(s, i):
    n, j = len(s), i + 1
    while j < n:
        if s[j] == "`":
            return j + 1
        if s[j] in "\r\n":
            break
        j += 1
    raise LexError(f"unterminated backtick name at offset {i}")


def scan_template(s, i):
    """i just after '${'; returns the index after its closing '}'."""
    n, j, depth = len(s), i, 0
    while j < n:
        c = s[j]
        if s.startswith("//", j):
            j = skip_line_comment(s, j)
        elif s.startswith("/*", j):
            j = skip_block(s, j)
        elif c == '"':
            j = scan_string(s, j)
        elif c == "'":
            j = scan_char(s, j)
        elif c == "`":
            j = scan_backtick(s, j)
        elif c == "{":
            depth += 1
            j += 1
        elif c == "}":
            if depth == 0:
                return j + 1
            depth -= 1
            j += 1
        else:
            j += 1
    raise LexError(f"unterminated string template at offset {i - 2}")


def scan_string(s, i):
    """i at the opening quote; returns the index after the literal."""
    n = len(s)
    if s.startswith('"""', i):
        j = i + 3
        while j < n:
            if s.startswith('"""', j):
                while j < n and s[j] == '"':
                    j += 1
                return j
            if s.startswith("${", j):
                j = scan_template(s, j + 2)
            else:
                j += 1
        raise LexError(f"unterminated raw string at offset {i}")
    j = i + 1
    while j < n:
        c = s[j]
        if c == "\\":
            j += 2
        elif c == '"':
            return j + 1
        elif c in "\r\n":
            break
        elif s.startswith("${", j):
            j = scan_template(s, j + 2)
        else:
            j += 1
    raise LexError(f"unterminated string literal at offset {i}")


def lex(s):
    """The code token stream: a list of (kind, text, offset). Kinds: 'c' a code chunk (a maximal run of code
    characters), 'q' a quoted literal kept verbatim, 'w' a separator (NL / SP / AMB…) between two tokens.
    Leading and trailing whitespace/comments produce no separator."""
    out = []
    n, i = len(s), 0
    chunk = -1
    sep = None  # [saw '\n' outside comments, saw a break inside a comment, saw a lone '\r', saw anything]

    def emit(kind, text, off):
        nonlocal sep
        if out and sep is not None:
            nl, cmt, cr = sep[0], sep[1], sep[2]
            if nl:
                mark = "NL"
            elif cmt or cr:
                mark = "AMB" + ("-comment-break" if cmt else "") + ("-lone-cr" if cr else "")
            else:
                mark = "SP"
            out.append(("w", mark, off))
        sep = None
        out.append((kind, text, off))

    def flush(end):
        nonlocal chunk
        if chunk >= 0:
            emit("c", s[chunk:end], chunk)
            chunk = -1

    def mark(nl=False, cmt=False, cr=False):
        nonlocal sep
        if sep is None:
            sep = [False, False, False]
        sep[0] |= nl
        sep[1] |= cmt
        sep[2] |= cr

    while i < n:
        c = s[i]
        if c in WS:
            flush(i)
            if c == "\n":
                mark(nl=True)
            elif c == "\r":
                mark(nl=(i + 1 < n and s[i + 1] == "\n"), cr=not (i + 1 < n and s[i + 1] == "\n"))
            else:
                mark()
            i += 1
        elif s.startswith("//", i):
            flush(i)
            mark()
            i = skip_line_comment(s, i)
        elif s.startswith("/*", i):
            flush(i)
            j = skip_block(s, i)
            body = s[i:j]
            mark(cmt=("\n" in body or "\r" in body))
            i = j
        elif c == '"':
            if i > 0 and s[i - 1] == "$":
                # A multi-dollar string (`$$"…"`, Kotlin 2.2+): its `${` is literal text and only `$$…{` opens a
                # template. Not modelled — scanning it as a plain string misplaces its end, so fail safe.
                raise LexError(f"multi-dollar string literal at offset {i - 1} (not modelled)")
            flush(i)
            j = scan_string(s, i)
            emit("q", s[i:j], i)
            i = j
        elif c == "'":
            flush(i)
            j = scan_char(s, i)
            emit("q", s[i:j], i)
            i = j
        elif c == "`":
            flush(i)
            j = scan_backtick(s, i)
            emit("q", s[i:j], i)
            i = j
        else:
            if chunk < 0:
                chunk = i
            i += 1
    flush(n)
    return out


def line_of(s, off):
    return s.count("\n", 0, off) + 1


def show(tok):
    if tok is None:
        return "<end of file>"
    text = tok[1]
    return repr(text if len(text) <= 60 else text[:57] + "...")


def compare(old_text, new_text):
    """None if the two are equal as code; otherwise a one-line description of the first difference."""
    try:
        a = lex(old_text)
    except LexError as e:
        return f"base version cannot be classified ({e}) — fail safe"
    try:
        b = lex(new_text)
    except LexError as e:
        return f"working-tree version cannot be classified ({e}) — fail safe"
    ka = [(k, t) for k, t, _ in a]
    kb = [(k, t) for k, t, _ in b]
    if ka == kb:
        return None
    k = 0
    while k < len(ka) and k < len(kb) and ka[k] == kb[k]:
        k += 1
    ta = a[k] if k < len(a) else None
    tb = b[k] if k < len(b) else None
    la = f"line {line_of(old_text, ta[2])}" if ta else "end"
    lb = f"line {line_of(new_text, tb[2])}" if tb else "end"
    return f"first code difference: base {la} {show(ta)} → now {lb} {show(tb)}"


def decode(raw, where):
    try:
        return raw.decode("utf-8")
    except UnicodeDecodeError:
        raise LexError(f"{where} is not UTF-8")


def base_text(path):
    return decode(git("cat-file", "blob", f"{base}:{path}"), "base version")


def tree_text(path):
    if os.path.islink(path) or not os.path.isfile(path):
        raise LexError("working-tree path is not a regular file")
    with open(path, "rb") as f:
        return decode(f.read(), "working-tree version")


def is_kotlin(p):
    return p is not None and (p.endswith(".kt") or p.endswith(".kts"))


# (status letter, old path or None, new path or None)
entries = []
raw = git("diff", "--no-ext-diff", "--no-textconv", "-M", "--name-status", "-z", base, "--").split(b"\0")
k = 0
while k < len(raw) and raw[k]:
    status = raw[k].decode("utf-8", "surrogateescape")
    letter = status[0]
    if letter in "RC":
        old, new = raw[k + 1].decode("utf-8", "surrogateescape"), raw[k + 2].decode("utf-8", "surrogateescape")
        k += 3
    else:
        old = new = raw[k + 1].decode("utf-8", "surrogateescape")
        k += 2
    if letter == "A":
        old = None
    elif letter == "D":
        new = None
    entries.append((letter, old, new))
for p in git("ls-files", "-z", "--others", "--exclude-standard").split(b"\0"):
    if p:
        entries.append(("A", None, p.decode("utf-8", "surrogateescape")))

offending, checked, not_checked = [], 0, []
for letter, old, new in entries:
    shown = new if new is not None else old
    if old is not None and new is not None and old != new:
        shown = f"{old} → {new}"
    if not is_kotlin(old) and not is_kotlin(new):
        not_checked.append(shown)
        continue
    checked += 1
    if letter not in "MADR":
        offending.append((shown, f"git status {letter} (type change / unmerged / unknown) — fail safe"))
        continue
    if old is not None and new is not None and is_kotlin(old) != is_kotlin(new):
        offending.append((shown, "renamed between a Kotlin and a non-Kotlin name"))
        continue
    try:
        a = base_text(old) if old is not None else ""
        b = tree_text(new) if new is not None else ""
    except LexError as e:
        offending.append((shown, f"{e} — fail safe"))
        continue
    why = compare(a, b)
    if why is not None:
        if old is None:
            why = "added, and not only comments/whitespace: " + why
        elif new is None:
            why = "deleted, and not only comments/whitespace: " + why
        offending.append((shown, why))

for p in not_checked:
    print(f"NOT CHECKED :: {p} (not Kotlin)")
for p, why in offending:
    print(f"CODE CHANGE :: {p} — {why}")
if offending:
    print(f"NOT COMMENT-ONLY :: {len(offending)} of {checked} changed Kotlin file(s) since {base_name} change code")
    sys.exit(1)
print(f"COMMENT-ONLY :: {checked} changed Kotlin file(s) since {base_name}, comments/whitespace only")
sys.exit(0)
PY
