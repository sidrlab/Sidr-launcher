---
name: sidr-mutation-batch
description: Mutation batch for this repo — proving that tests hold a property by planting faults and watching them go red. Use for a class-В change before its review is closed, and for a new guard.
---

# Mutation batch

A green run of a new test proves nothing; a planted fault that turns it red does. One batch per class-В slice, usually up to five plants:
one per refusal path that only one test holds. The deep reviewer names the plants it doubts.

1. **Commit the change first.** Restoring a file restores all of it, so nothing uncommitted may live in a file a plant touches. Done when
   `git status --porcelain` is empty.
2. **Write the table before running anything:** plant (file and exact edit) · property · the test that must go red · module. Done when
   every row names its test.
   - A test of an **absence** (nothing sent, nothing written, refused) is proved against the working positive path with the refusal
     removed; a stub returns nothing anyway.
   - A change that joins layers has one test across the seam: four layers green in isolation once shipped a dead feature.
   - A plant behind a conditional write is checked first: one that the implementation silently ignores proves nothing.
3. **Run each plant in one shell call,** so that the revert fires even if the call dies:

   ```bash
   F=path/to/File.kt; LOG=$(mktemp)
   trap 'git checkout -- "$F"' EXIT
   python3 -I - "$F" <<'PY'
   import sys
   p = sys.argv[1]; s = open(p, encoding="utf-8").read()
   old, new = "if (refused) return", "if (false) return"
   assert s.count(old) == 1, s.count(old)
   open(p, "w", encoding="utf-8").write(s.replace(old, new))
   PY
   [ $? -eq 0 ] || exit 1
   tools/gate.sh --scoped :module:testDebugUnitTest > "$LOG" 2>&1; echo "exit=$?"
   grep -E 'FAILED ::|SCOPED|^e: ' "$LOG"
   ```

   The assertion is the proof that the plant landed: one that did not looks exactly like one that no test caught. A session restart kills
   the call without the trap, so after a restart look at the tree first.
4. **Judge the row** by the failure message, not the colour. Red on the named test — proved. Green — a finding about the test: fix the
   test, never the plant's verdict. A compile error — nothing proved: design another plant. The test itself is never edited to make a plant
   red. «I could not build this plant» is an honest row.
5. **After every plant** `git status --porcelain` is empty again.
6. **Finish** with a scoped run of every mutated module and `:app` from the clean tree: XML of a planted run reads like a real red one.
   Done at `SCOPED GREEN`. The table with its observed column goes into the slice's section of the spec.

**A declared Gradle input** (`inputs.dir` for a test that reads files) is proved by a pair with the same plant in place: declaration
removed → the task comes back `UP-TO-DATE` or `FROM-CACHE`, a stale green; declaration restored → red. First check that no wider
`fileTree` in the build file already covers the path; then the first half cannot happen, and that is the finding.
