# AR0.1 — checkpoint 60: visual observation, clipping and semantic non-identifiability

## 1. Provenance and scope

OPEN. Pinned source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6, source tree ca0458ba95715779b98728eb9c06a22cd4acc1f1; exact parent c7aaca51893d97026a393ad20b1630754957b8c1, tree 0146e253c872e65ff059c358882f00bf75657696. Live branch matched. Source-to-parent 58 ahead, zero behind, 58 additions exclusively CP02–59. Registry 708151990a65855e8093094fe9f07be4ed46020f identical at source and parent. All 935 distinct registry paths compared with nontruncated recursive source tree (SHA, bytes, mode), zero mismatches. CP41 appendix 357 tuples match registry; CP50 95 + CP51–55 22 + CP56 33 + CP57 26 + CP58 33 + CP59 10 = 219 unique exclusions, all present, leaving exactly 138. README, CP41,50–59 retrieved; relevant provenance, ledgers, findings and handoff consulted, no full historical re-review. CP59 blob 59d76cae9d4cf66add6bd8473237cf277bb1cef6 confirmed. No architecture choice.

## 2. Primary reads (FACT)

All 33 remaining PNG fixtures fetched at source SHA as Base64, fully decoded; independently computed SHA-1 of ASCII "blob "+decimal length+NUL and exact bytes, matched pinned and returned SHA; exact lengths matched. 1442819 bytes, 20787177 pixels, 129 chunks, 74 DEFLATE blocks. All rendered images separately visually inspected, with all pixel samples reconstructed and counted. Status concerns the artifact, not test execution or acceptance.

| Index | Full path | Blob SHA | Bytes | Byte positions | Status |
|---:|---|---|---:|---|---|
| 301 | core/ui/src/test/screenshots/amber_sample_dark.png | 12967c16b2c669d8f8ba6f11083937205893a567 | 15971 | 1–15971 | ARTIFACT_PASS |
| 302 | core/ui/src/test/screenshots/amber_sample_light.png | 55db0cd688bcebe90cd67775c63ae4e32e2b5871 | 15933 | 1–15933 | ARTIFACT_PASS |
| 303 | core/ui/src/test/screenshots/assistant_dark.png | c3971bc0acba7653ec66d21b9176ee591d0115df | 97663 | 1–97663 | ARTIFACT_PASS |
| 304 | core/ui/src/test/screenshots/assistant_fontscale2.png | d311c6c3626054da0ac5cb16c59b56b25aa4f134 | 104681 | 1–104681 | ARTIFACT_PASS |
| 305 | core/ui/src/test/screenshots/assistant_light.png | 942444fe82a1243f611b50c216cacede88743ef1 | 98340 | 1–98340 | ARTIFACT_PASS |
| 306 | core/ui/src/test/screenshots/assistant_pseudolocale.png | ed3dfc5da5edb51994b28de71606fe9793406fdb | 100106 | 1–100106 | ARTIFACT_PASS |
| 307 | core/ui/src/test/screenshots/assistant_rtl.png | 8b1dd337bad03b0b8e246c8a69fcff4e3e15f268 | 98169 | 1–98169 | ARTIFACT_PASS |
| 308 | core/ui/src/test/screenshots/context_menu.png | b7391ccbde3392ce969c7ed02381329c3c73ca47 | 3918 | 1–3918 | ARTIFACT_PASS |
| 309 | core/ui/src/test/screenshots/controls_dark.png | 8f4beac7ea15e88b03e07a10689c3b3849446f07 | 47667 | 1–47667 | ARTIFACT_PASS |
| 310 | core/ui/src/test/screenshots/controls_fontscale2.png | 659c2b8c452463f8236262300efeabb35795933c | 68242 | 1–68242 | ARTIFACT_PASS |
| 311 | core/ui/src/test/screenshots/controls_light.png | 526cae1b7c033c8b19cbb5eb6f4d51124cc81f3b | 46927 | 1–46927 | ARTIFACT_PASS |
| 312 | core/ui/src/test/screenshots/controls_rtl.png | dc53595464e76f66e969f0d5592fe4cd68fb11de | 49379 | 1–49379 | ARTIFACT_PASS |
| 313 | core/ui/src/test/screenshots/green_sample_dark.png | 6fafb2d2a95ba2efe04ca1903a59812282411094 | 15985 | 1–15985 | ARTIFACT_PASS |
| 314 | core/ui/src/test/screenshots/green_sample_light.png | 809c4535f2dae5c7658fe2d896e2759581b23f76 | 15854 | 1–15854 | ARTIFACT_PASS |
| 315 | core/ui/src/test/screenshots/grey_sample_dark.png | 0cc93b6ed9adc0c7e9311e96d6f2dc6a6ecca28a | 15870 | 1–15870 | ARTIFACT_PASS |
| 316 | core/ui/src/test/screenshots/grey_sample_light.png | 8f57f09ff55cc0bac29a6233136dc1bb9a53ee78 | 15828 | 1–15828 | ARTIFACT_PASS |
| 317 | core/ui/src/test/screenshots/harness_smoke.png | 34040db0f63ca6154663d5992d5363cd4127f772 | 2071 | 1–2071 | ARTIFACT_PASS |
| 318 | core/ui/src/test/screenshots/memory_dark.png | e04a1bf65db2204434dca484898c4813f66b36da | 87341 | 1–87341 | ARTIFACT_PASS |
| 319 | core/ui/src/test/screenshots/memory_fontscale2.png | e7b723a1fa3b6a4d79c586bc3cde7ee06922f983 | 89053 | 1–89053 | ARTIFACT_PASS |
| 320 | core/ui/src/test/screenshots/memory_light.png | 71ce369c77f9f1d680c99c46939fd7a0ab0db2ff | 88475 | 1–88475 | ARTIFACT_PASS |
| 321 | core/ui/src/test/screenshots/memory_rtl.png | 8705324c75bbe82f0903a8b99963f2430292e711 | 85619 | 1–85619 | ARTIFACT_PASS |
| 327 | core/ui/src/test/screenshots/preview_controls.png | 5fe24cd76eb61623e3b39262f7b5fdf13fb5bee5 | 10919 | 1–10919 | ARTIFACT_PASS |
| 328 | core/ui/src/test/screenshots/preview_controls_fontscale2.png | 36bcd6ccda954a70e6638127b9f9d4e98f6d4d2a | 23428 | 1–23428 | ARTIFACT_PASS |
| 329 | core/ui/src/test/screenshots/preview_controls_light.png | 8914837416804f7671af48be9fbe6e54b9af9f9f | 10798 | 1–10798 | ARTIFACT_PASS |
| 330 | core/ui/src/test/screenshots/preview_controls_rtl.png | aabc27c51ea3c5384bf3b8826519a9ba89ccd388 | 10893 | 1–10893 | ARTIFACT_PASS |
| 331 | core/ui/src/test/screenshots/primitives_dark.png | d085a0202c6809d83e88bc0450646904a6d82aeb | 36482 | 1–36482 | ARTIFACT_PASS |
| 332 | core/ui/src/test/screenshots/primitives_fontscale2.png | 898032d0d76a20dda106a6c1b979759e0e2b58fd | 72408 | 1–72408 | ARTIFACT_PASS |
| 333 | core/ui/src/test/screenshots/primitives_light.png | 559554817d3d9e833c067b42a1a15233b35d4ae0 | 36671 | 1–36671 | ARTIFACT_PASS |
| 334 | core/ui/src/test/screenshots/primitives_rtl.png | 1eaab772c865fb4e6cbb5ec78018490c219ab7bd | 36781 | 1–36781 | ARTIFACT_PASS |
| 335 | core/ui/src/test/screenshots/result_surface_equal_actions.png | e6bbf88daa59752277564db0e5e85e6f367602bb | 12034 | 1–12034 | ARTIFACT_PASS |
| 336 | core/ui/src/test/screenshots/universal_input_idle.png | dfa44771b672f53841acdbfd456039f5316a2765 | 8431 | 1–8431 | ARTIFACT_PASS |
| 337 | core/ui/src/test/screenshots/universal_input_light.png | ec32afbc4d9b8355de61012cf965df2fe818c275 | 10629 | 1–10629 | ARTIFACT_PASS |
| 338 | core/ui/src/test/screenshots/universal_input_typing.png | 8c8ef7725470a4bf9750c729e95d9ee8357e4b43 | 10253 | 1–10253 | ARTIFACT_PASS |

### B0 parsing and pixel census (FACT)

Local clone failed DNS; bounded nonexecuting JavaScript parser via connector. SHA-1 implementation checked against known abc vector. CRC-32 computed over every chunk type+payload, big-endian length/CRC checked, signature and IHDR first, IDAT contiguous, IEND empty and exact EOF. Every image has only IHDR (13 bytes), one or more IDAT and IEND (0); each nonfinal IDAT is 32768 bytes, final IDAT length = total bytes − 45 − 12×IDAT count − 32768×(IDAT count−1). All IHDR are 8-bit RGBA type 6, compression/filter methods 0, noninterlaced. No color profile or ancillary chunks. Concatenated IDAT: zlib CM=8, CINFO bounds, FCHECK, no preset dictionary; canonical Huffman lengths and oversubscription checked, all dynamic blocks decoded, length/distance bounds and exact output size/stream exhaustion checked; Adler-32 verified. All row filters are 0 (None); parser supports Sub/Up/Average/Paeth, not exercised here. Exact output h×(1+4w), pixel array length 4wh. Every pixel has alpha 255 (zero transparent or intermediate alpha); lack of transparent pixels does not prove compositing correctness. Pixel SHA is SHA-1 of unfiltered row-major RGBA bytes (not Git framing, not an equality proof by itself). Census includes number of distinct RGBA tuples and modal tuple/count; all hashes distinct, establishing unequal byte arrays. Also calculated 16×8 spatial occupancy relative to modal pixel; compared pattern families. No independent third-party decoder crosscheck, malformed-PNG fuzzing or generalized conformance claim. Visual read is of stored bytes, not regenerated output.

| Index | w×h | IDAT count | Dynamic blocks | Distinct RGBA | Modal RGBA / count | Pixel SHA-1 |
|---:|---|---:|---:|---:|---|---|
| 301 | 487×303 | 1 | 1 | 503 | 08090aff / 137532 | a2b2d789df46147d28679f6e9b586c1386a00a7b |
| 302 | 487×303 | 1 | 1 | 490 | ece8dfff / 137532 | 9d5e9bc1d1485fb83cfb59399e07b3809623866d |
| 303 | 720×1600 | 3 | 4 | 1029 | 1b1c1eff / 535612 | 95811617f64ac67f4859cb58650061356d519834 |
| 304 | 720×1600 | 4 | 4 | 825 | 1b1c1eff / 711683 | eedeb7103ae4d0a453ac7b4eb6b173e22e6b2e8f |
| 305 | 720×1600 | 3 | 4 | 1082 | f5f6f7ff / 535461 | 1186d13b89c2687a01a1215b8195497bff7fdc18 |
| 306 | 720×1600 | 4 | 4 | 1034 | 1b1c1eff / 534543 | 8a11df741c0e90063c5a031bddb62236215843c1 |
| 307 | 720×1600 | 3 | 4 | 1026 | 1b1c1eff / 535615 | fc2b134f22e9e039172707d0332a0c54c1d9b1d2 |
| 308 | 400×192 | 1 | 1 | 206 | 211f26ff / 40644 | 073367beb59baf69a2d4e3713ccec831e7dcbc21 |
| 309 | 720×1600 | 2 | 3 | 1120 | 131415ff / 988597 | feeb5459b2a509c321023eaf4af46c27261ebd8a |
| 310 | 720×1600 | 3 | 3 | 1166 | 131415ff / 862296 | c34941093b87112c636b70057acb747817f52170 |
| 311 | 720×1600 | 2 | 3 | 1096 | ecededff / 989069 | 482d8830c5cbf36073933ff5eb2c73ef4513117d |
| 312 | 720×1600 | 2 | 3 | 1119 | 131415ff / 988597 | 3b2eeb2954893cbbbb8459bc5491a326f0b3b755 |
| 313 | 487×303 | 1 | 1 | 501 | 08090aff / 137532 | 99d2ed01557d83ee57afb9bf198ce65ee3c1b60b |
| 314 | 487×303 | 1 | 1 | 487 | e7eae6ff / 137532 | 3a5ab758128e679153d9425e4c92a05920204ba1 |
| 315 | 487×303 | 1 | 1 | 484 | 131415ff / 137535 | 02db8f53c1b22a6e4b2cd119e7fb59e6d639c7d2 |
| 316 | 487×303 | 1 | 1 | 481 | ecededff / 137532 | 8773d642d9bbf8f90aa365956983417b21a0ba68 |
| 317 | 171×121 | 1 | 1 | 149 | 131415ff / 18710 | 98c76ffd7953a4dca675050bcb5a22f1fd17db9d |
| 318 | 720×1600 | 3 | 4 | 1257 | 1b1c1eff / 744713 | f09c49650fa7048ff1e2ed2c7448beee1e5703a7 |
| 319 | 720×1600 | 3 | 4 | 1018 | 1b1c1eff / 861715 | ca3645ca95d58bebd3ab96795ba8f1490e071ac5 |
| 320 | 720×1600 | 3 | 4 | 1264 | f5f6f7ff / 744494 | 4f22c07fa3155a03f546c97ea8c3d3a1b258b827 |
| 321 | 720×1600 | 3 | 4 | 1242 | 1b1c1eff / 756521 | 384631ebcb84d97e839549a63389eb68dd29fc4d |
| 327 | 720×253 | 1 | 1 | 505 | fafafaff / 112620 | e8ca76c95213cec7c23c879480f822618949907d |
| 328 | 720×458 | 1 | 1 | 560 | 212325ff / 170104 | 183cc547cac534919b877dd2cc19d5fa07848f2d |
| 329 | 720×253 | 1 | 1 | 400 | fafafaff / 112656 | 0df9c9096721d94b36e281515f56770a4b023c60 |
| 330 | 720×253 | 1 | 1 | 505 | fafafaff / 112620 | 40852a8df0f5b1a3c7ce54ca7b88549808fd4899 |
| 331 | 720×947 | 2 | 2 | 1182 | 131415ff / 618930 | 7958780e54a385d374f1e41b1d448036035a0726 |
| 332 | 720×1546 | 3 | 4 | 1254 | 131415ff / 966885 | 23c81fa70e757a3595f76e7230f9114122e4e0ed |
| 333 | 720×947 | 2 | 2 | 1195 | ecededff / 618914 | 052cf01265d80f31beeeaed7640966d0c24ec86f |
| 334 | 720×947 | 2 | 2 | 1180 | 131415ff / 618930 | 25f31a30a9f40388233afa630263afb1076dd287 |
| 335 | 720×320 | 1 | 1 | 590 | 1b1c1eff / 147969 | 4891542bea66747d1e6252c8088d7e0ab0ded695 |
| 336 | 720×186 | 1 | 1 | 504 | 1b1c1eff / 87144 | fc812c16dd985e0e26131d4f2fb62ec89601701d |
| 337 | 720×298 | 1 | 1 | 619 | fafafaff / 118458 | ec33686075af58f35e6819cb0ca749cf81679100 |
| 338 | 720×298 | 1 | 1 | 625 | fafafaff / 118459 | 9018a42f3b042d2746012696b206ae855b7d5391 |

## 3. Source binding and observed semantics

All 33 names map one-to-one to capture calls/method arguments in six already dispositioned test sources: 266 ControlsScreenshotTest (12), 271 SidrAssistantScreenshotTest (5), 275 SidrMemoryScreenshotTest (4), 281 SidrResultSurfaceScreenshotTest (1), 289 PrimitivesScreenshotTest (4), 297 ThemeScreenshotTest (7). Counts sum 33. Read all six and four galleries 263,264,267,287 plus 300 Robolectric properties again as dependency evidence; none recounted. Native graphics, SDK34 and w360dp-h800dp-xhdpi specified; capture onRoot, not proof of physical screen behavior. No recorded Roborazzi comparator threshold inferred; no historical execution provenance inferred solely from file names.

- 301/302 amber dark/light, 313/314 green, 315/316 grey: same visible seven lines, distinct color roles; 487×303. Dark modal background 08090a in amber/green, 131415 grey; danger c2695c count 350 all three dark; light a24a3e count 354 all three light. Accent flat pixel ffB000 (134), 00ff66 (134), 9ba1ab (134) dark, 8a5a00 (134), 087a38 (136), 5f6773 (136) light. Sacred line visibly serif, varies foreground with theme; semantic role not inferred from color equality. 317 smoke: only SIDR title, 171×121.
- 303/305 assistant dark/light: no provider, cloud disclosure, composer, streaming text/indicator; both end after streaming composer; no completed, refusal or error surface visible. 304 fontscale2: full first notice/settings button, second cloud notice cropped mid-body; composer and streaming absent. 306 en-XA: composer placeholder and replying text visibly accented/padded; caller-supplied notice prose remains English; FAILED/WHAT/WHY/NEXT mentioned in test comment but below capture, not visible. 307 RTL: positions and arrow direction reverse; English text remains English, trailing periods rendered at left of lines, ellipsis before Replying. Not a natural Arabic/Hebrew test.
- 308 context menu: one "Remove from Home" item on synthetic Surface; test explicitly replaces Popup capture because it yielded empty rectangle; no real popup anchoring/dismissal/touch evidence.
- 309/311 controls dark/light: primary/secondary/tertiary/destructive/terminal, loading/disabled, long wrapping label, route/filter chips; bottom clipped. Gallery explicitly also composes selected terminal action, but visible gap after CONFIRM with no readable selected label; inspect source/pixel region separately before attributing cause (possible same-color or state/render artifact). Loading/disabled low visual distinction, especially light theme. 310 scale 2: long label wraps three lines, fewer chips visible. 312 RTL: positions/order mirrored, Loading ellipsis migrates. Exact same modal count 988597 and next three color counts as 309 but different pixel hash. No screenshot for controls en-XA; test reports previous identical capture, not independently reproduced. All four exclude rows, top bar, action gates and lower sections.
- 318/320 memory dark/light: active/learning/reconfirmation/unavailable cards, fourth provenance truncated; active/reconfirm Forget buttons visible; gallery's explicit alias, disclosure, forget gate and empty state absent. 319 fontscale2: active and part of learning only, second header splits PREFERENCE over lines, later states absent; 321 RTL: labels and buttons reorder, quotes in English alias text visually displaced and line wraps change. No memory pseudolocale fixture by explicit scope deferral in test, not evidence of inapplicability.
- 327/329 preview dark/light: PREVIEW badge and not-live banner; both outer background fafafa despite differing component theme; 328 at 2x height increases 253→458 and banner wraps, visible warning retained; 330 RTL same geometry and modal color census as 327, displaced badge and punctuation. Distinguish background of harness from theme ground.
- 331/333 primitives dark/light: command/sacred/body roles, provenance lines, four status labels+colored dots, divider, raised/risk surfaces and progress. 332 at 2x grows 947→1546, labels remain present; 334 RTL mirrors positions, progress direction, trailing period migrates. 331/334 first four color counts exactly same; pixel hashes differ. English sacred line does not test Arabic shaping/fallback from CP59.
- 335 result: completed marker and two equal-looking adjacent Undo all/Close buttons; source asks equal widths, visual observation supports this case only, not a measured geometry assertion across states/locales or callback correctness.
- 336 universal input idle: placeholder, microphone, local/offline support, no route chips/clear. 338 dark typing and 337 light typing: typed text differs ("open telegram" vs "search something"), clear/mic, WEB/ASK/SITE and support, same dimensions; theme comparison confounded with value. Dark inner field on fafafa outer harness. No typing event, submit, network or voice run.

## 4. Findings (FACT/STATIC, research not repair)

F60-01 — finite viewport blind suffix. Assistant, controls, memory fixtures exclude named critical states despite full gallery declarations. At 2x assistant disclosure text clipped and memory reconfirmation/forget gate absent. This is evidence of capture insufficiency, not necessarily production scroll failure. CP56/57 and CP58 disclosure and access constraints.

F60-02 — pseudo-localization activation and coverage differ. 306 differs from 303 and visibly exercises two resource-backed strings, not the named below-fold error copy. Controls no-op history is source claim; memory omitted by budget. No ru/tr expansion, Arabic shaping or mixed-script coverage inferred.

F60-03 — forced RTL is not full bidi validation. Actual goldens show periods/quotes/ellipses on unexpected sides in English strings (307/312/321/330/334), including quoted alias relation; test forces LocalLayoutDirection, does not establish Unicode isolation or logical reading order. CP58 localized semantics and CP59 script coverage distinct.

F60-04 — surrogate observation. 308 changes observed object from Popup to Surface, so an unchanged fixture is compatible with a broken popup. 335 equal-looking buttons compatible with swapped callbacks; callbacks in gallery are no-ops. Distinguish visual contract from authority/action contract CP56–58.

F60-05 — visual distinction requires role and channel. 309/311 selected terminal label not visibly readable despite declaration; disabled/loading text very low apparent contrast. This is an observed review concern, no quantified contrast/causal claim or accessibility compliance verdict. 331–334 text + color redundant for sampled status labels; neither pixel equality nor redundancy proves screen-reader tree, touch target, focus or speech. Theme census shows stable danger colors within mode but not role-binding correctness. CP59 glyph repertoire is necessary at most, not sufficient.

F60-06 — nonisolated environment. 337 vs 338 jointly change text and theme; cannot attribute all pixel differences to theme. 327–330 and 336–338 retain light outer harness background even in dark mode. Native Robolectric SDK34 and fixed qualifiers constrain inference; golden alone cannot attest font resolver, locale, GPU, platform compositor, animations or provenance. No environment fingerprint beyond source configuration.

F60-07 — observation of assertion is not assertion truth. Static literal cloud disclosure and local-only provenance/learned memory labels in 303/318 do not establish absence of history/location transfer, actual key lifecycle, genuine confirmation or deletion; CP58 truthfulness and CP50 memory constraints remain independent.

## 5. Mathematical research (STATIC deductions under explicit definitions; HYPOTHESIS obligations)

R60-A (observation factorization). Let S system states/traces, Q:S→A required semantic answer vector (authority, privacy, state, provenance, actual enabled action); environment e=(host, locale, script, bidi, fonts, density, viewport, scale, palette, clock, renderer), render R_e:S→I_e, capture C_e:I_e→J_e, observation O_e=C_e∘R_e. Fixed fixture equality induces equivalence ker O_e; Q equality induces ker Q. A decoder d_e with Q=d_e∘O_e exists on image O_e(S) iff ker O_e ⊆ ker Q. Proof: necessity by composition; sufficiency choose unique Q value on each fiber. No computability or constructivity of a decoder follows without effective representation. Countermodel S={s,t}, same visible label, different actual callbacks/effects; O_e(s)=O_e(t), Q(s)≠Q(t). Conversely theme variation e,e' or font scale changes image with same intended Q; 301/302 and 331/332 illustrate this distinction in declared inputs, not verified semantic equality. If treating e as state component, use Q(s,e)=Q(s).

R60-B (visual stability modulo intended equivalence). Define semantic relation ≡_Q and environment-indexed admissible transforms T(e,e') with role-preserving alignment. For matched semantic regions k, require decoder answers q_k preserved, visibility and contrast/readability predicates V_k; define stability as ∀s,e,e' in designated domain, V_k(s,e)∧V_k(s,e')∧q_k(O_e(s))=q_k(O_e'(s)). Do not demand geometric pixel reflection of glyphs under RTL or equality of RGB under palette changes. Distance threshold relation d≤ε generally nontransitive (0,ε,2ε), hence not equivalence; use kernel of canonical semantics or true equivalence with separate tolerance. Equal histogram is not spatial equality: 309/312 modal+next colors match while pixel SHA differs, and permutation of a two-pixel red/blue image has identical histogram but opposite position. HYPOTHESIS: role-aware decoder plus contrast/visibility and bidi-isolation constraints; CP58 resource mapping, CP59 glyph/layout separation.

R60-C (finite oracle completeness). For finite E, O_E=(O_e) and ker O_E=⋂ ker O_e. Q factors through O_E iff every pair with distinct Q differs in at least one observation. Necessary and sufficient separation condition; monotone refinement when adding observations. If all captures crop a critical region, two states differing only there are a countermodel for every E. A finite test subset T⊂S×E cannot establish universal contract absent a justified finite quotient or coverage theorem. Define coverage set V_e(s) of critical query indices visible/recoverable, with obligations ∀s,e,k critical, k∈V_e(s), or explicit alternate channel. Distinguish capture noncoverage from runtime nonreachability. Concrete witness: 304 cloud disclosure suffix absent; 319 reconfirmation not in image; 306 named error labels absent. Add nonvisual observations (semantic tree, focus order, effect trace, authenticated provenance) to refine kernel; they are separate channels, not outputs recoverable from PNG.

R60-D (robust discrimination). For fixed metric on observations and required semantic classes A, define class observation sets U_a={O_e(s):Q(s)=a,e∈E} after justified normalization. Under adversarial perturbation radius δ, robust unique decoding exists exactly when closed δ-neighborhoods of distinct U_a disjoint (on admissible measurement domain). Sufficient margin inf_{a≠b} d(U_a,U_b)>2δ by triangle inequality; converse requires geodesic/midpoint or intersection premise; do not equate nonstrict margin with robust decoding. For low contrast, localization/clipping, semantic classes may overlap. HYPOTHESIS: test per critical role, not aggregate pixel error. Single critical pixel altered on N-pixel canvas yields normalized Hamming 1/N; for any ε>0 choose N>1/ε, potentially hiding critical change. A difference threshold alone cannot guarantee safety.

R60-E (LSM Research bridge). Treat visual oracles as a family of observation maps and refinement of induced indistinguishability; Q factorization is relative knowability under chosen language/environment. CP58 localization may change representation without supplying new underlying facts; CP59 glyph coverage can enable a previously unreadable observation but not certify semantics. If O_n are successively added views, ker O_≤n decreases; equality of all observations characterizes intersection kernel, not necessarily equality of S. For countable query family q_k, per-query eventual stabilization ∀k ∃N_k ∀n≥N_k f(n,k)=q_k does not imply diagonal joint stabilization ∃N ∀n≥N ∀k≤n f(n,k)=q_k: f(n,k)=1 iff k=n, q_k=0. For fixed n, a finite conjunction is checkable with effective total f, but uniform stability requires separate bound or proof. Link to SURK-VII observation families and relative limits, conceptual only; no cross-repository theorem equivalence claimed, no LSM source or formal proof reread here.

R60-F (compositional fidelity and truthful affordance). For state s with label l(s), accessibility node a(s), action effect t(s) and permitted authority p(s), require typed consistency predicate P(l,a,t,p) on independently sourced values. Screenshot observes at most l and visible geometry. Projection may identify s,t with equal l but distinct p/effect; no predicate on that projection decides P in general. Separate display proof, input/interaction proof and effect/authority proof. Links CP56 compositional presentation assurance, CP57 interaction contracts, CP58 truthful disclosures, CP59 portability. All six R are unmechanized arguments/obligations, not novelty claims or final architecture.

## 6. Accounting and next

| Category | CP59 | Delta | CP60 |
|---|---:|---:|---:|
| CODE_PASS | 777 | 0 | 777 |
| ARTIFACT_PASS | 20 | +33 | 53 |
| Primary total | 797 | +33 | 830 (88.77%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 138 | -33 | 105 (11.23%) |
| Total | 935 | 0 | 935 |

New exclusions (33): 301,302,303,304,305,306,307,308,309,310,311,312,313,314,315,316,317,318,319,320,321,327,328,329,330,331,332,333,334,335,336,337,338. Cumulative 252 unique exclusions from CP41. Remaining 1 binary (906 JAR), 38 tests, 23 doubles, 19 configurations, 14 tools, 4 datasets, 4 other text, 2 Kotlin =105. CP61 wrapper JAR with properties relationship and official provenance; no execution. Then coherent test/double/config/tool/data batches. AR0.1 OPEN; no AR0.2 without owner.

## 7. Integrity and limitations

Only this new document. Exact parent, expected-head nonforce update and candidate/post comparisons. No product build/test, golden regeneration, physical device, accessibility service, actual network/memory action, dynamic mutation, quantitative contrast or comparator threshold verification, full bidi conformance, formal mechanization, external literature or novelty review. Binary parsing and pixel census are FACT about pinned fixtures, visual findings human/model inspection not automated OCR. First attempted 33-file script exceeded connector call cap and returned no evidence; rerun in batches 16/17 succeeded, and remaining 11 visual views separately obtained. No status based on failed batch. No code changes, no test repair. Independent parser and findings remain reviewable research rather than formal certification.
