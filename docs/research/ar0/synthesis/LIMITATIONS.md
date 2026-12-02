# Limitations and continuation — AR0.1 S1a

Status: PARTIAL. CP69 already existed at 3cfb031847987cdd9865dc58fcab9b3934eec5ad, direct child of the task's control HEAD bfc5c925250de103489ced4efc4d24adc6c893ad. It added only CHECKPOINT_69.md (1014 lines); its 958-record index is a navigation aid, not a normalized semantic evidence register. This increment is additive and does not overwrite it.

## Integrity checks

Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6 resolves to tree ca0458ba95715779b98728eb9c06a22cd4acc1f1. Recursive source tree was nontruncated, 1097 blobs; immutable register blob 708151990a65855e8093094fe9f07be4ed46020f, 935 rows, 935 unique paths, zero mismatches in path/SHA/size/mode. Register hash at source and current parent agrees; CP68 blob matches 07116eaeca8862778879656c3e490d7abc08dc86. Source coverage remains 935/935 as recorded by CP68; zero new dispositions. This does not independently replay all disposition transitions or validate all semantic findings.

## Scope and method

README, CP01–03 and CP68 read; CP69 synthesis sections and index excerpts inspected. CP01's twelve initially marked CODE_PASS files directly retrieved at pinned source; the ActionRiskLevel dependency also read. Evidence register covers 13 files, 14 local evidence records; findings register has 12 local deductions, including conditional countermodels. Source references join to the immutable register. Evidence ranges are inclusive and may be disjoint; CP01 has no original finding IDs, so use its table labels and cited later findings. Later checkpoint references here identify provenance, not completed independent revalidation of those checkpoints. Source comments are statements to check, not verified runtime facts. No FORMAL results, builds, device runs, external source audits, or binary execution.

## Corrections / qualifications (historical documents unchanged)

- COR01: ConsentPolicy KDoc L9–11 wording is not a general theorem for insertion below SAFE; CM01 distinguishes current predicate from hypothetical enum extension.
- COR02: sole-constructor/producer discipline asserted by ToolInvocation and ToolExecutor KDoc is not enforced by the public ResolvedInvocation data constructor alone; CM07. Actual source-wide call sites remain to be verified.
- COR03: append-only and 1:1 trace wording is not a universal type invariant; INV03 is local, CM08 demonstrates representational limitation. Global protocol remains open.
- COR04: pending invocation detection assumes an appropriate per-index trace lifecycle; CM03 is a representable countermodel without a reachability proof. No defect classification before checking executor/resumption and valid trace invariant.

## Next work

Continue S1 from CP02: read each full checkpoint through CP68, match substantive claims to exact source ranges, consolidate only equivalent statements with preserved provenance, expand dependency links and positive/negative evidence, and validate every register foreign key. Resolve the CP01 transitive obligations in the relevant later groups, especially constructor/call sites, trace well-formedness and persistence, registry/consent binding, and egress. CP69 index categories must not be counted as unique findings or proved results. S1 remains OPEN/PARTIAL; no S2, no AR0.2, no owner acceptance.
