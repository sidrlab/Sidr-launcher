# AR0.1 — checkpoint 56: compositional presentation assurance and observational fidelity

## 1. Provenance and scope

OPEN. Source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; exact research parent 3a1da6aaa484f369214d425eeb1bcdd3b500933b, tree 09661ee00bc3a9d3767ab66533f0ce44aa06be5d; live SidrOS matched at entry. Source-to-parent comparison: 54 ahead, zero behind, exactly CP02–55 added. Immutable SOURCE_REGISTER.tsv 708151990a65855e8093094fe9f07be4ed46020f at both refs. README, CP41 reconciliation and appendix, CP50 scientific sections and exclusion list, CP51–55 provenance/handoff and relevant findings consulted; not an independent full reread of all historical evidence. All 357 CP41 tuples checked against 935 registry rows; no path/blob mismatch. CP50 §6 plus CP51–55 gives 117 unique exclusions, all present, leaving exactly 240 pending. Package covers all remaining core/ui Kotlin test sources, Robolectric properties and five closely related production files. Screenshot binaries deferred to artifact review.

### Entry corpus classification

FACT: size/type metadata; HYPOTHESIS: provisional complexity and architectural priority, subject to reading. Exact disjoint index groups:
- Configuration (20, 29,565 bytes): 0,1,2,3,5,8,106,108,300,339,769,785,881,902,904,910,912,915,922,928. Mixed complexity, high priority for build/security.
- Other text (6, 1,911,975 bytes): 4,13,200,201,929,933. Large generated profile, license and vocabulary have distinct evidence roles.
- XML (33, 125,616 bytes): 6,56–65,248–250,259–262,774–779,816–821,858,860,862. Repetitive structure, high semantic importance for localization, permission and authority.
- Production Kotlin / baseline generator (33, 108,631 bytes): 107,206,207,210,213–215,217–219,224,226–229,231–247,888. Medium/high complexity; presentation, theme, semantics. 107 grouped by extension, not asserted to run in production.
- Test doubles (23, 35,310 bytes): 165,167,169–173,176,178–181,187,189–197,199. Medium/high priority, fault-model and refinement adequacy.
- Binary artifacts (42, 3,395,546 bytes): 251–258,301–321,327–338,906. Artifact-specific review, identity/format/provenance, not source semantics.
- Test source (65, 595,219 bytes): Exact indices: 263,264,265,266,271,272,273,274,281,282,283,284,285,286,287,288,289,290,291,292,293,294,295,296,297,298,299,342,457,460,461,462,463,465,467,470,471,472,473,474,475,476,477,478,479,480,481,508,509,510,511,715,726,763,780,781,782,783,822,826,828,829,830,831,834. Medium/high; guards/integration prioritized, screenshot harness bounded.
- Tooling (14, 146,419 bytes): 908,909,913,914,916,917,918,919,920,926,927,930,931,932. High for gates, host tooling and training pipeline.
- Datasets (4, 1,472,274 bytes): 921,923,924,925. High evidence volume: provenance, schema, label semantics, partition leakage.

Size bands <=4096 bytes: 135; 4097–16384: 56; 16385–65536: 25; >65536: 24. These are triage, not semantic dispositions. No count inferred from filename alone.

## 2. Full primary reads (FACT)

All 33 full pinned UTF-8 contents fetched, SHA and UTF-8 byte count individually matched immutable registry; output truncation for 266 repaired by rereading positions 80–98. 2222 newline-split positions (including terminal empty positions), 93281 bytes, 91 annotated methods read, zero executed.

| Index | Path | Blob SHA | Positions | @Test | Status |
|---:|---|---|---|---:|---|
| 234 | core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrProvenanceLine.kt | 842c2fd2908807adc41b3ae7d2defccb281e57e1 | 1–60 | 0 | CODE_PASS |
| 235 | core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrStatusMarker.kt | 228ad5702cf8bc29f5326e3584664c4013f4655c | 1–45 | 0 | CODE_PASS |
| 236 | core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrSurface.kt | 9fbef6881bea78ff12d64b068914aed56d0c7a0b | 1–47 | 0 | CODE_PASS |
| 238 | core/ui/src/main/java/com/sidr/launcher/core/ui/primitive/SidrText.kt | 97afbcba01f0357a081145a7af34fef3a1c35e21 | 1–62 | 0 | CODE_PASS |
| 242 | core/ui/src/main/java/com/sidr/launcher/core/ui/theme/SidrColors.kt | a910ce510668a121560427781d7c6fc8f64a96da | 1–110 | 0 | CODE_PASS |
| 263 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/AssistantGallery.kt | 27aa6899936e6be0eee1fad545a1b9c3de64e00c | 1–111 | 0 | CODE_PASS |
| 264 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/ControlGallery.kt | b4cd02da8fc12a9438476291db435bf313bd0a86 | 1–183 | 0 | CODE_PASS |
| 265 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/ControlsDependencyGuardTest.kt | 52dd0e18c6dc6a4f80ffb05997d993dfeeefdc99 | 1–38 | 1 | CODE_PASS |
| 266 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/ControlsScreenshotTest.kt | 83aebe39a883d93ab93e59973a12abfaec0bb419 | 1–189 | 12 | CODE_PASS |
| 271 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrAssistantScreenshotTest.kt | bd9873c12551aee81f4e25c31beb5c4894a1ff51 | 1–75 | 5 | CODE_PASS |
| 272 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrAssistantSemanticsTest.kt | ba9e6bf6c2f519cfde9e625b0755cb93b7c51788 | 1–135 | 5 | CODE_PASS |
| 273 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrButtonTest.kt | c56472c790857061f8ef3f872a89e1def81df636 | 1–84 | 5 | CODE_PASS |
| 274 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrChipTest.kt | bca06c42612b568949b08654a7f4b5ca58a1de70 | 1–67 | 4 | CODE_PASS |
| 281 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrResultSurfaceScreenshotTest.kt | d5326a32fea182d3eff7698852866f383c8195ea | 1–46 | 1 | CODE_PASS |
| 282 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrRowSemanticsTest.kt | 87ba28072175dda7004b56cfcb56976a5104e7f6 | 1–110 | 6 | CODE_PASS |
| 283 | core/ui/src/test/java/com/sidr/launcher/core/ui/component/SidrUniversalInputTest.kt | e01a3392c3f3b6cd7f97b16fe7ee71e8f4213ff7 | 1–173 | 9 | CODE_PASS |
| 284 | core/ui/src/test/java/com/sidr/launcher/core/ui/i18n/PseudolocaleBarrierGuardTest.kt | 1e546823a6c62b00de653fa46e9539fb0a513f3e | 1–44 | 1 | CODE_PASS |
| 285 | core/ui/src/test/java/com/sidr/launcher/core/ui/i18n/SidrStringsTest.kt | e5f4e40aa40417b4bf3c16d6992bab9dc3055098 | 1–59 | 4 | CODE_PASS |
| 286 | core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/PrimitiveDependencyGuardTest.kt | d18108358a85bc94b71caa87346dea88e1628eeb | 1–31 | 1 | CODE_PASS |
| 287 | core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/PrimitiveGallery.kt | 9c60b348fecb6959c4fd03afa2bbb77680ca6e81 | 1–48 | 0 | CODE_PASS |
| 288 | core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/PrimitiveSemanticsTest.kt | 18d6bb1f4838a5bad4f371fb6f5753c6be1914aa | 1–37 | 2 | CODE_PASS |
| 289 | core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/PrimitivesScreenshotTest.kt | ac486d16b9faf18cb617d1eeb76779fc146808e6 | 1–52 | 4 | CODE_PASS |
| 290 | core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/ProvenanceFormatTest.kt | 1af412e0a8bbf403fd9d2d2e961714f57da40908 | 1–33 | 3 | CODE_PASS |
| 291 | core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/SidrStatusTest.kt | 24d5d9bcc12688313f0c0f31185e91a5e5fc09b0 | 1–21 | 2 | CODE_PASS |
| 292 | core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/SidrSurfaceToneTest.kt | bcde93de2c950db5c8c7f23346b625300fc636cb | 1–23 | 2 | CODE_PASS |
| 293 | core/ui/src/test/java/com/sidr/launcher/core/ui/primitive/SidrTextRoleTest.kt | 27b5f28610084d3b879cf4eba6d8191b41bf070a | 1–27 | 2 | CODE_PASS |
| 294 | core/ui/src/test/java/com/sidr/launcher/core/ui/theme/SidrThemePreviews.kt | cbe54f9b8d48f221234c0e204ef734a5371fa7dc | 1–12 | 0 | CODE_PASS |
| 295 | core/ui/src/test/java/com/sidr/launcher/core/ui/theme/SidrThemeTest.kt | 005c3c722a02b1e052957965bc33a40cd7420ba4 | 1–110 | 5 | CODE_PASS |
| 296 | core/ui/src/test/java/com/sidr/launcher/core/ui/theme/StrokesTest.kt | 3010926b413078a676ba08b97fdf4a714e6e8ea5 | 1–13 | 1 | CODE_PASS |
| 297 | core/ui/src/test/java/com/sidr/launcher/core/ui/theme/ThemeScreenshotTest.kt | b88d99b2557cfe9549d47bdd7680d469c280673e | 1–70 | 7 | CODE_PASS |
| 298 | core/ui/src/test/java/com/sidr/launcher/core/ui/theme/ThemeTokensTest.kt | 2c9378984dee15622ff4c4b91d8e0190670121dc | 1–45 | 5 | CODE_PASS |
| 299 | core/ui/src/test/java/com/sidr/launcher/core/ui/theme/TypographyRoleTest.kt | 4baa024b6020247686f37763260bd990667394e8 | 1–59 | 4 | CODE_PASS |
| 300 | core/ui/src/test/resources/robolectric.properties | dba8216580882fa91d5e3ba471c2a3d293a9bf80 | 1–3 | 0 | CODE_PASS |

Dependency 230 (CP55, c7a8354a6169517cf068385e66cb0dcaeb26f83f, 1–71) reread, no increment. Other production dependencies not certified by test-source reading. Gallery/preview sources and test configuration count as executable/operational source under existing convention.

## 3. Findings

F56-01 (HIGH) — Lexical isolation is not transitive authority isolation. FACT: 265:16–35 requires directory, scans Sidr*.kt and import lines containing domain/data/feature package substrings; 286:13–28 scans all primitive .kt but forbids only domain/feature. STATIC: fully qualified calls outside imports, other source roots, neutral adapters with transitive dependencies and caller-supplied callbacks may cross a boundary without either predicate detecting it. Differing forbidden sets preclude deriving a common no-data theorem for both subtrees. No actual forbidden dependency demonstrated. Links R53-A/C, R54-A/D/E, R55-E.

F56-02 (HIGH) — Named behavioral oracles can fail to observe named behavior. FACT: 283:42–57 checks clear callback using Kotlin assert (assertion enablement not established), never asserts placeholder absence; 107–122 declares submitted flag but neither invokes IME nor reads flag; 124–139 checks only prompt display, not disabled semantics or prevented input. 59–105 checks mic visibility/descriptions without invocation or permission evidence; 141–170 checks slot/text presence. STATIC: deleting submit wiring or input prevention while retaining visible text can leave these specific observations unchanged. A separate integration oracle might catch it, not verified here. Contrast 272:96–124 actually drives IME and counts sends under blank/typed/streaming with caller-controlled state. Links R53-A/B, R54-E.

F56-03 (HIGH) — Local callback exclusion is not exactly-once effect. FACT: 272:49–94 exercises blank, streaming, ready button; 96–124 sets streaming=true in callback then attempts second IME; 127–133 checks streaming text, not quiet announcement. 273:25–82 tests primary disabled/enabled/loading and terminal action disabled/enabled with one click each; 282:43–57 counts toggle event but discards new Boolean. STATIC: same observations allow a callback that repeats a remote effect later, or wrong Boolean with identical count. Reentrant dispatch, retry, restart and concurrency before busy state update are untested here. Need request identity and effect trace; no observed implementation defect. Links R51-F, R52-A/B/F, R54-D.

F56-04 (HIGH) — Presentation strings are not semantic certificates. FACT: 234:26–40 filters blanks, trims, uppercases Locale.ROOT and joins with middot/comma; 49–58 replaces semantics with composed description. 290:7–30 tests sample strings; 288:19–35 checks description/label. STATIC counterexample to unrestricted joint text injectivity: (source="a",details=["b"]) and (source="A",details=["B"," "]) both produce "A · B" and "A, B". Distinct case/whitespace identities intentionally merged, acceptable only relative to declared canonical equivalence. Visible-only collision: source="a · b", details=[] versus source="a", details=["b"]. No authenticity, freshness or confidentiality check at primitive, caller supplies strings. 235:19–43 accepts independent status and label: same label with SUCCESS vs DANGER gives same textual content, so noncolor distinction requires caller consistency. 236:17–43 maps SURFACE/SACRED to same background and null border given other inputs equal; type distinction need not survive render. 238:17–60 maps role to style/color, permits color override and maxLines; style not integrity enforcement. No observed leak. Links R43-E, R50-D, R55-C/D.

F56-05 (HIGH) — Pseudolocale witness and overlay tests have limited strength. FACT: 284:24–41 asserts value differs from literal "Cancel"; 285:18–57 tests default/hit/miss/one positional template. 230:38–70 gives overlay precedence, Locale.getDefault formatting and plural bypass. STATIC: any changed Cancel value can satisfy inequality without establishing intended expansion or node coverage. Overlay mapping different critical keys to one label can collapse state distinctions; malformed templates may fail; plural grammar and locale mismatch not tested. No shipped overlay use or runtime failure asserted. Links R55-A/D/E/F.

F56-06 (HIGH; bounded positive evidence design) — Screenshot census is not visible coverage. FACT: 266:33–51 reports historical inert pseudolocale capture due to literals and below-fold sections, and removal; 300 sets SDK34/w360dp-h800dp-xhdpi. 264:29–174 static gallery; 266:59–116,145–187 isolated preview/input captures and scale/direction. 266:118–143 substitutes plain Surface for menu popup, excluding popup placement/focus/lifecycle. 263:34–107 fixed copy and empty callbacks juxtapose states, not reachable feature trace; privacy claims are fixture text, not network proof. 271:25–73 captures dark/light/scale2/RTL/pseudolocale; comments explicitly limit ru/tr conclusions. 281:30–44 captures one two-action card, not numeric width oracle over all cards. 287:16–40 samples primitives; 289:25–49 four variants; 294:9–11 two previews; 297:27–67 smoke and six theme samples. STATIC: identical viewport pixels need not imply unchanged below-fold controls, semantics, interaction, locale or popup. Actual golden verification depends on baseline provenance and runner mode. Historical byte-identical report not independently reproduced. No PNG reads or screenshot comparison. Links R46-A/F, R53-A/C, R55-E/F.

F56-07 (MEDIUM/HIGH) — Token equality is weaker than perceptual and semantic accessibility. FACT: 291:9–19 five status mappings/nonaccent in grey dark; 295:19–108 samples theme properties; 298:10–43 subset of colors/shapes/scheme; 296:8–11 two stroke widths; 293:10–25 omits role cases; 292:9–20 maps tones, checks only three borders. 299:18–56 font declarations/nondefault identities/two tracking values, not glyph coverage/fallback/legibility. 274:27–64 four risk tones, two accent inequalities, selected route label without selection assertion, one enabled filter click and no disabled callback test despite comment. 282:28–108 sample label visibility, not radio role or uniqueness of toggle owner over all gesture targets. STATIC: different color tokens may be indistinguishable or unreadable; readable label may convey wrong status. Font identity is not glyph availability. No contrast/accessibility experiment. Links R49-C, R54-C/E, R55-C.

F56-08 (MEDIUM; positive bounded result) — Fixed semantic color roles preserved across brand choice in literal definitions. FACT: 242:19–108 pins five status roles and sacred to mode-specific grey values across three palettes; resolver exhausts three named accents and two modes. STATIC: status-role color is invariant under brand change at fixed mode, not necessarily across light/dark transition. Not proof of caller usage or perceptual distinguishability. Tests do not exhaust role × mode × theme × usage. Links R50-F, R54-E.

## 4. Research obligations (HYPOTHESIS; elementary deductions, no FORMAL assignment)

R56-A — Transitive composition. Module graph G=(V,E), interfaces I and trace semantics Tr(C): local guarantee G_i under A_i implies global Q only with justified composition rule, satisfied assumptions, mediated effects and trace closure. Lexical observation D is not authority boundary. Include callbacks and host delegation. Links R54-A/D, R55-E.

R56-B — Oracle adequacy. For admitted implementations X and finite observation O_T, target property Q is exactly decidable from O_T iff Q constant on fibers: necessity follows from equal input to decision, sufficiency by defining Q on realized fibers. Label-only tests cannot certify unobserved submit dispatch when mutation preserves label. Require stimulus, effect observation, negative controls, fault traces and declared mutation scope. Conceptual continuity with LSM/SURK-VII, not a new theorem claim. Links R53-A/B, R54-E.

R56-C — Quotient semantics and multi-channel fidelity. Let S carry source identity, outcome, risk, evidence and O_e=(visual, accessibility, interaction) in environment e. Exact reconstruction of required query q from O_e iff ker(O_e) ⊆ ker(q), by the same elementary factorization argument. F56-04 is a concrete counterexample for joint text projection. Require canonical quotient and trusted label/source binding; robust inclusion for every admitted e, not only concatenated observations from unavailable environments. Conceptual link with LSM observational equivalence and expressivity preservation, no imported theorem or originality claim. Links R50-D, R55-C.

R56-D — Causal dispatch. Distinguish enabledness, accepted request, callback, committed effect, acknowledgement. At-most-once callback in finite fixture is not at-most-once effect across retries. Define causal id and trace invariants; separate liveness, safety and caller assumptions. Links R51-F, R52-A/F.

R56-E — Viewport/localization adequacy. Image observation P_{e,v}(render(s)) vs semantics A_e(s); v viewport and e host/locale/scale. Pixel change neither necessary nor sufficient for intended semantic change. Define coverage of reachable states, visible regions, critical predicates; preserve baseline provenance and complementary semantic/behavioral oracles. Shared clipping correlates blind spots. Links R53-C, R55-E/F.

R56-F — Theme/host invariants. For palette P(b,m,r), brand b, mode m, role r, distinguish token invariance under b at fixed m, perceptual distinction under E_e and correct caller binding. Require role-specific contrast, glyph coverage under host/font/fallback and noncolor channel. Define permissible aesthetic transforms preserving critical answers. Links R54-C, R55-C/F.

## 5. Accounting and handoff

| Category | CP55 | Delta | CP56 |
|---|---:|---:|---:|
| CODE_PASS | 683 | +33 | 716 |
| ARTIFACT_PASS | 12 | 0 | 12 |
| Primary total | 695 | +33 | 728 (77.86%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 240 | -33 | 207 (22.14%) |
| Total | 935 | 0 | 935 |

New exclusions (33): 234,235,236,238,242,263,264,265,266,271,272,273,274,281,282,283,284,285,286,287,288,289,290,291,292,293,294,295,296,297,298,299,300. CP41 minus CP50–55's 117 and these 33 = 150 unique exclusions, 207 pending. CP57: remaining core/ui production controls/theme/primitives (206,207,210,213,214,215,217,218,219,224,226,227,228,229,231,232,233,237,239,240,241,243,244,245,246,247); split only as required by output/complexity. Then XML, fonts, screenshot artifacts, feature/repository tests, fakes, build/tooling, datasets/profile. AR0.1 OPEN; AR0.2 prohibited.

## 6. Integrity and limitations

Only new document, exact parent tree, compare candidate before nonforce expected-head update and verify live branch/registry/diffs after publication. FACT = pinned content and literal static checks; STATIC = conditional deductions; HYPOTHESIS = research proposals. No product test, build, image comparison, screenshot generation, actual assistive technology run, network/effect or mutation execution, font binary inspection, mechanized proof, literature review or code change. This is not an audit of all historical evidence or final architecture.
