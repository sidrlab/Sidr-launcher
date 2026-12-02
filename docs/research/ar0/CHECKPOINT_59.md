# AR0.1 — checkpoint 59: binary semantics, glyph coverage and portability

## 1. Provenance and scope

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; exact parent 53f5595c9324e5638ea9abb81b8144821e4bfb48, tree 59fda354d7f1404b75ed4b89a790cd7ace1b837f. Source tree ca0458ba95715779b98728eb9c06a22cd4acc1f1. Live SidrOS matched parent. Source-to-parent: 57 ahead, zero behind, 57 additions exclusively CP02–58. Registry 708151990a65855e8093094fe9f07be4ed46020f at both refs, identical contents. Independently compared all 935 distinct registry paths, blob hashes, sizes and modes with the nontruncated recursive pinned source tree: zero mismatches. CP41 appendix 357 tuples matched registry; CP50 95, CP51–55 8+2+4+1+7, CP56 33, CP57 26, CP58 33; all 209 exclusions distinct and in appendix, leaving exactly 148. README and CP41,50–58 retrieved; relevant provenance, ledger and handoff consulted, not full historical re-review. No architecture decision.

## 2. Primary dispositions (FACT)

Complete raw bytes of eight TTF files decoded from Base64, independent SHA-1 of Git blob framing (ASCII "blob "+decimal length+NUL followed by exact bytes) matched returned and registry SHA, lengths matched. Both license texts fully read, exact Base64-decoded lengths and returned hashes match pinned registry. All byte intervals below are one-based inclusive. CODE_PASS denotes full textual inspection, ARTIFACT_PASS substantive bounded binary structural and semantic inspection, not proof of safety, rendering correctness or legal compliance.

| Index | Path relative to core/ui/ | Blob SHA | Bytes | Range | Status |
|---:|---|---|---:|---|---|
| 200 | OFL-IBMPlexSans.txt | c35c4c618fab33da8695177b3a6cefe0810b7b28 | 4456 | 1–4456 | CODE_PASS |
| 201 | OFL-JetBrainsMono.txt | 39f39512196a1e3421c6cc66894a1546c4510381 | 522 | 1–522 | CODE_PASS |
| 251 | src/main/res/font/ibm_plex_sans_bold.ttf | 1d66b1a2e96d5e33d6f5fa8e81e76b4e5621d240 | 200872 | 1–200872 | ARTIFACT_PASS |
| 252 | src/main/res/font/ibm_plex_sans_medium.ttf | a3826c4e9ab3f2d6e64e0c9aea7122ea3431e174 | 202460 | 1–202460 | ARTIFACT_PASS |
| 253 | src/main/res/font/ibm_plex_sans_regular.ttf | bd6817d5202895da5ac4fad88de3da71e652881a | 200500 | 1–200500 | ARTIFACT_PASS |
| 254 | src/main/res/font/ibm_plex_sans_semibold.ttf | 09ec8cdae8208c26165db0c87da409cda8c26ae4 | 202632 | 1–202632 | ARTIFACT_PASS |
| 255 | src/main/res/font/jetbrains_mono_bold.ttf | 8c93043de6454ad2d5575f0751150c6551d9c588 | 277828 | 1–277828 | ARTIFACT_PASS |
| 256 | src/main/res/font/jetbrains_mono_medium.ttf | 97671156df256e850498054fdebcd41d74a65d6b | 273860 | 1–273860 | ARTIFACT_PASS |
| 257 | src/main/res/font/jetbrains_mono_regular.ttf | dff66cc50702c75abd025dcf49f62a4dcc2d72de | 273900 | 1–273900 | ARTIFACT_PASS |
| 258 | src/main/res/font/jetbrains_mono_semibold.ttf | a70e69bd21aa901f93ffa280f691cf513d13859d | 277092 | 1–277092 | ARTIFACT_PASS |

Dependencies reread, not counted anew: 202 b19b37fbb0dad7a46bd8a7558373182ff69405c6 (build, complete); 247 e6ee0da6068a597e91f10c01129fca5a6c1d45a2 (Type.kt complete); 299 4baa024b6020247686f37763260bd990667394e8 (TypographyRoleTest.kt complete, four @Test declarations, zero executed). Prior CP58 observations remain unchanged.

## 3. Reproducible artifact method and performed binary census

Method B0 (new research procedure, not normative architecture): (a) acquire exact pinned bytes, reject truncation/LFS pointer or mismatched length and hash; (b) parse declared container independently of extension with bounded offsets, sizes and decompression; (c) decode relevant semantic payload and compare against its consumers; (d) identify provenance/rights evidence independently of integrity; (e) report unsupported subformats, assumptions and actual experiment coverage. An artifact disposition cannot be earned from file metadata alone. Distinguish byte identity, format validity, payload interpretation, semantic claim and actual host behavior. Record negative findings even for fully inspected artifacts.

Performed in JS isolation using Uint8Array/DataView, big-endian reads; no font VM, product code or external binary executed. Reproduction algorithm:
1. Base64 decode ignoring whitespace; verify exact Git blob framing SHA-1 and byte count. Read sfnt 32-bit magic 0x00010000; directory count at offset 4, records at 12+16i. Check unique tags, 4-byte-aligned offsets, directory/file bounds and no intersecting table intervals. For each table sum big-endian u32 words modulo 2^32, zero-pad final word, treat head.checkSumAdjustment bytes 8–11 as zero for head table check. Entire file checksum must be 0xB1B0AFBA. All eight passed these checks.
2. Check head magic 0x5F0F3CF5, loca format at head+50, maxp.numGlyphs at +4. Decode loca as u16*2 or u32; require exact (numGlyphs+1)*entrySize, monotonic offsets bounded by glyf length. For each nonempty interval read 10-byte glyph header; simple glyph contour end points increasing, instruction length bounded, repeat-expanded flags exactly point count, coordinate stream length derived from short/same flags and bounded. Composite: traverse component records, arguments, transform and instruction lengths, references < numGlyphs; DFS cycle detection. No structural failures in tested conditions. Coordinates/hint programs not interpreted; no full OpenType conformance certification.
3. Enumerate cmap subtables: format 4 segment arrays and idDelta/idRangeOffset arithmetic; format 12 groups and sequential GIDs; format 6 firstCode/entryCount/glyphIdArray (IBM legacy Macintosh, separately checked after first pass flagged unsupported format). Exclude GID0 from mapped set, validate nonzero GIDs within maxp; union Unicode platform 0 and Windows platform 3 encoding 1/10; compare common mappings. All observed formats 4,6,12 decoded. Legacy format 6 is not Unicode coverage. Format 4 sentinel yields GID0. Verify exact Unicode (codepoint,GID) sorted map equality across four weights per family. Counts are codepoints, not grapheme clusters. Block intervals below inclusive.
4. Read name directory and UTF-16BE Windows English/Unicode metadata IDs 0,1,2,5,6,13,14,16,17, OS/2 weight/fsType, head unitsPerEm, post.isFixedPitch, hhea.numberOfHMetrics and hmtx advance widths. Verify hmtx size = 4*numberOfHMetrics + 2*(numGlyphs-numberOfHMetrics). Extract GSUB/GPOS ScriptList tags, not lookup interpretation. All eight passed bounded metric/length checks. Names/versions are self-asserted metadata, not signatures of release identity.

| Family (all four weights) | IBM Plex Sans | JetBrains Mono |
|---|---:|---:|
| sfnt tables | 19 | 17 |
| Glyph records | 1019 | 1743 |
| Empty / simple / composite glyph intervals | 21 / 515 / 483 | 9 / 1164 / 570 |
| Composite component references | 919 | 1015 |
| Unicode cmap nonzero entries | 895 | 1363 |
| Supplementary codepoints | 0 | 46 |
| Mapped entries referring to empty intervals | 21 | 7 |
| ASCII U+0020–007E | 95 | 95 |
| Latin-1 U+00A0–00FF | 96 | 96 |
| Cyrillic U+0400–04FF | 192 | 122 |
| Combining marks U+0300–036F | 19 | 23 |
| Arabic U+0600–06FF | 0 | 0 |
| Hebrew U+0590–05FF | 0 | 0 |
| CJK U+4E00–9FFF | 0 | 0 |
| Emoticons U+1F600–1F64F | 0 | 0 |
| Units per em | 1000 | 1000 |
| OS/2 fsType | 0 | 0 |
| post.isFixedPitch | 0 | 1 |

IBM tables DSIG,GDEF,GPOS,GSUB,OS/2,cmap,cvt ,fpgm,gasp,glyf,head,hhea,hmtx,loca,maxp,meta,name,post,prep. Mono same minus DSIG and meta. IBM cmap (platform,encoding,format,nonzero count): (0,3,4,895),(1,0,6,224; firstCode 9, entryCount 247),(3,1,4,895). Mono: (0,3,4,1317),(0,4,12,1363),(3,1,4,1317),(3,10,12,1363). Zero conflicting GIDs on shared Unicode entries. Exact Unicode map identical within each family across weights. Common family repertoire 741, only Plex 153, only Mono 622 (union 1517). No implied subset relation. GSUB and GPOS script tags for Plex: DFLT,cyrl,grek,latn; Mono: DFLT,latn. No Arabic script tag. These tags do not prove shaping completeness or lack of default-script behavior.

| Index | Weight metadata | Distinct advances | Minimum / maximum (font units) |
|---:|---:|---:|---:|
| 251 | 700 | 267 | 0 / 1382 |
| 252 | 500 | 267 | 0 / 1339 |
| 253 | 400 | 257 | 0 / 1306 |
| 254 | 600 | 257 | 0 / 1359 |
| 255 | 700 | 2 | 0 / 600 |
| 256 | 500 | 2 | 0 / 600 |
| 257 | 400 | 2 | 0 / 600 |
| 258 | 600 | 2 | 0 / 600 |

Each glyph has explicit horizontal metric (1019/1743). Sample GIDs across all weights:

| Codepoint | Plex | Mono |
|---|---:|---:|
| U+0020 SPACE | 3 | 958 |
| U+0041 A | 33 | 1 |
| U+0130 | 453 | 72 |
| U+0131 | 283 | 256 |
| U+011F | 273 | 247 |
| U+015F | 343 | 327 |
| U+0301 combining acute | 940 | 1643 |
| U+0430 | 627 | 524 |
| U+0451 | 728 | 532 |
| U+0627 / U+0644 / U+0651 | 0 / 0 / 0 | 0 / 0 / 0 |
| U+200D ZWJ | 1014 | 0 |
| U+FFFD | 1018 | 1526 |
| U+1F600 | 0 | 0 |

Zero denotes no nonzero Unicode cmap mapping, not necessarily no rendered symbol in a fallback chain.

Metadata: Plex all Version 3.005, IBM 2018 copyright; bold/regular legacy family IBM Plex Sans, medium legacy IBM Plex Sans Medm, semibold IBM Plex Sans SmBld, latter two typographic family IBM Plex Sans with Medium/SemiBold. PostScript IBMPlexSans-Bold/-Medm/(no suffix)/-SmBld respectively. Mono all Version 2.304; ttfautohint (v1.8.4.7-5d5b), 2020 JetBrains Mono Project Authors; legacy medium/semibold distinct families, typographic family JetBrains Mono. PostScript JetBrainsMono-Bold/-Medium/-Regular/-SemiBold. All eight name ID13 declare OFL 1.1 and link/ID14 URL, not full license text. No upstream artifact comparison, trusted release hash or cryptographic signature verification.

## 4. Findings

F59-01 (HIGH; positive bounded structural evidence). FACT: all eight hashes, table checksums, glyph interval structures and references pass the specified independent parser; every weight matches intended 400/500/600/700 metadata and exact intra-family Unicode cmap. STATIC: equal map does not establish outline or metric equivalence across weights (Plex maxima differ). Offset-safe parser is not safety proof for downstream font VM. DSIG presence does not authenticate source. Links R58-F, R56-F.

F59-02 (HIGH). FACT: both families have zero mapped codepoints in Arabic block and no arab GSUB/GPOS script tag. Type.kt 247 explicitly routes sacred role to system serif and defers Arabic face selection; command/provenance mono and ordinary interface sans. This absence is consistent with the documented separation, not a demonstrated Arabic render defect. STATIC: a user entering Arabic into the command role necessarily depends on some route other than direct mapping by its bundled primary font (fallback, replacement, transformation or failure). Host-dependent choice can alter metrics and visibility. Cyrillic/Turkish probes succeed, not universal linguistic support; no Arabic shaping or bidi run. Links R58-B/F, R55-D.

F59-03 (HIGH). FACT: glyph count > Unicode repertoire count in both; some mapped entries have empty glyph intervals. A valid space may legitimately produce no outline. Nonzero GID is neither visible-ink guarantee nor completeness of text interpretation; zero map is not evidence of absence under fallback. Same-looking glyphs can encode distinct inputs. STATIC: cmap equality is insufficient for semantic injectivity of observations. Links R58-A/D, R57-E, LSM observational-equivalence conceptual thread; no formal integration or novelty claim.

F59-04 (HIGH). FACT: mono advances are 0 or 600, fixedPitch metadata 1; Plex proportional. Type.kt asserts column-alignment motivation. STATIC: even for mono, codepoint count does not determine rendered width (zero-advance marks, ligature substitution, fallback, bidi, font scale, tracking). Terminal column model must distinguish codepoints, clusters and positioned glyphs. GPOS/GSUB script presence alone is not sufficient. No rendering measurement. Links R56-C, R58-F.

F59-05 (HIGH; licensing documentation gap). FACT: index 200 includes full OFL 1.1 and IBM 2017 copyright with reserved name Plex, while font metadata reports 2018 copyright. Index 201 is only a 522-byte notice linking full license and asserting unmodified redistribution; embedded names also only refer to OFL, not full terms. Condition 2 of the OFL text in 200 requires each copy to include copyright notice and license, either stand-alone or readily viewable metadata; condition 3 restricts reserved names for modified versions, condition 5 requires font software under OFL. STATIC: URL notice alone is insufficient evidence that each redistributed copy contains the license. No actual package inspected; no legal conclusion of violation, no upstream comparison to validate unmodified claim, no rights provenance from self-asserted version or fsType=0. 202 does not establish packaging of these root text notices. Need distribution-level evidence. Distinguish font license compatibility with application bundling (per text, permitted subject to terms), actual obligations, name/provenance and package composition. Links R58-C/F.

F59-06 (HIGH). FACT: 299 four tests assert role FontFamily identity and some tracking bounds, not Unicode coverage or glyph rendering; 202 enables debug pseudolocales and screenshot harness. STATIC: test pass (not executed here) would not imply fallback independence, correct shaping, complete display of all protected facts or font license packaging. Fixture observation and host behavior must remain separate. Links R58-A/B/F, R57-E.

## 5. Mathematical obligations (HYPOTHESIS; elementary STATIC deductions explicitly noted)

R59-A — Layered partial interpretation. Define C_f: Unicode scalar ⇀ GID (nonzero mapping), G_f: GID → outline/metric/empty, shaping S_e: text × role × ordered font set → positioned glyph sequence or failure, raster R_e: sequence → pixels. STATIC: dom(C_f) is neither sufficient nor necessary for correct end-to-end display of a text under an arbitrary fallback environment. Countermodels: mapped empty interval for visible-required symbol, missing primary mapping with correct fallback. Empty spaces not failures. Define a semantic correctness predicate on clusters/roles and admissible renderer states; prove no silent replacement for protected distinctions, not merely coverage. R58-A factorization applied to final observation, not raw cmap.

R59-B — Portability as environment-indexed refinement. For admissible environments e,e', define observable equivalence ~_q by preservation of protected semantic predicate q and independent layout tolerances. Need q(O_e(x))=q(O_e'(x)) for input domain X and explicit unknown/failure handling. Equal bundled font bytes only bind one input of S_e and R_e, not fallback, bidi, shaper, density, or accessibility. Arabic absence gives a concrete dependency witness, not an observed cross-host failure. Compare R58-F and LSM relative observation model; no new formal theorem claim.

R59-C — Repertoire algebra and substitution. Let A,B be observed Unicode domains; |A|=895, |B|=1363, |A∩B|=741, |A∪B|=1517; both differences nonempty, so neither inclusion holds (STATIC elementary set result). Choosing a larger-cardinality repertoire does not preserve smaller repertoire; a substitution must satisfy specified coverage on required domain plus shape/metric/role constraints. Equal maps across weights establish only C equality on observed domain, not G or O equality.

R59-D — Typed column contract. A monoid homomorphism w from text concatenation to integer columns would satisfy w(xy)=w(x)+w(y); context-dependent ligature/mark attachment/fallback can defeat this equation for pixel advance or visible clusters. Define logical cells independently from renderer metrics and prove a bounded placement refinement for the required alphabet and font/shaper configuration. Mono metadata/advance census is a premise, not theorem of terminal alignment. Link R56-C.

R59-E — Provenance and rights predicates. Model artifact bytes b, claimed origin o, source release r, license L, distributed package P. Hash equality establishes byte identity under assumptions, not Auth(o,r,b) nor Complies(P,L). Require independently authenticated release binding, license conditions per actual distribution and explicit unresolved obligations. Countermodel: same bytes copied into package with and without required license notice, identical font hash, different compliance predicate. Link R58-C.

R59-F — General binary observation and negative evidence. Let parser p:B⇀M; validator V on M; interpreter I_e and protected observation q. Neither definedness of p nor V(M) proves q(I_e(M)). Artifact coverage must record these as different claims and separate unknown from false. For image goldens, equality to an expected raster can certify only an observation under declared test harness and tolerance; q must be constant on all accepted observation fibers for semantic soundness. For JAR, valid ZIP/class format cannot establish code trust or distribution provenance. Link R58-A/F. No mechanized proof, external literature review or claimed original theorem.

## 6. Accounting and next

| Category | CP58 | Delta | CP59 |
|---|---:|---:|---:|
| CODE_PASS | 775 | +2 | 777 |
| ARTIFACT_PASS | 12 | +8 | 20 |
| Primary total | 787 | +10 | 797 (85.24%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 148 | -10 | 138 (14.76%) |
| Total | 935 | 0 | 935 |

New exclusions: 200,201,251,252,253,254,255,256,257,258. Cumulative 219 unique exclusions from CP41 appendix. Remaining: 34 binary (33 screenshots + wrapper JAR), 38 tests, 23 doubles, 19 configurations, 14 tools, 4 datasets, 4 other text, 2 Kotlin. Next CP60: 301–321,327–338 PNG screenshots. Method: exact blob hash and length; PNG signature/chunk sequence/CRC, IHDR dimensions/bit depth/color, bounded IDAT zlib inflation with checksum and scanline reconstruction including filter/alpha semantics, pixel census and meaningful content review, compare fixture to named consumer and test harness; no test execution inferred. Compare semantic distinctions and environment tolerances. Next CP61: 906 JAR, ZIP central/local records, decompressed CRC and entry bounds, manifest, class magic/version and constant-pool/method metadata, provenance versus wrapper properties, no code execution. If decode blocked, record no PASS and continue remaining text corpus. PNG/JAR not read or counted in CP59; split chosen to retain depth and bounded audit evidence.

## 7. Integrity and limitations

Local clone unavailable (DNS failure); GitHub connector provided exact Base64 data, parsed in JS. No native FontTools, HarfBuzz, FreeType, platform screenshot, font VM, full layout lookup or hint semantics, external release verification, installed-package audit, product test, legal assessment, mechanized proof or novelty investigation. Bounded structural checks are substantive, not exhaustive conformance validation. First parser did not support format 6; separately decoded all four such subtables and validated bounds/GIDs before disposition. No new product EXPERIMENT or FORMAL result; performed binary census is FACT about actual parsed bytes. Only this new document permitted; exact parent and nonforce update with expected SHA, compare candidate and verify branch/registry. AR0.1 OPEN.
