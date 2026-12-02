# AR0.1 — checkpoint 61: bootstrap artifact, provenance and supply-chain trust

## 1. Provenance

OPEN. Source 2a71b2c8cd8eb026c0f3fbf6645a4772688ed4e6; parent 41b5f87d86d22cea5d288ed6c931b8e59c0bc33b, tree 80360fb9315a7d154dcfdf81b738d96442cad299. Live head matched; source-to-parent 59 ahead, zero behind, exactly CP02–60 added. Registry 708151990a65855e8093094fe9f07be4ed46020f unchanged; CP60 blob 6f978ad7ae72055fc94141e2931a3477e7fc7f88. CP41 357 entries minus 252 unique exclusions CP42–60 =105 pending, reconstructed from CP50 cumulative list and CP51–60 primary ledger rows; 906 pending, 907 already dispositioned. CP60 performed full source-tree reconciliation. Scope: final binary artifact only; properties re-read as dependency, not recounted. No architecture decision.

| Index | Path | Blob SHA | Bytes | Byte positions | Status |
|---:|---|---|---:|---|---|
| 906 | gradle/wrapper/gradle-wrapper.jar | a4b76b9530d66f5e68d973ea569d8e19de379189 | 43583 | 1–43583 | ARTIFACT_PASS |

ARTIFACT_PASS means complete investigation, not security approval or conformity to configured version.

## 2. Archive structure (FACT)

GitHub Base64 decoded to all 43583 bytes. Independently computed Git framed SHA-1 matches registry and returned SHA. SHA-256 = 2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046. Both hash implementations checked against abc vectors. ZIP EOCD at 43561 (zero-based), no comment, single disk, 33 entries; central directory [40215,43561), 3346 bytes. Local intervals cover [0,40215) exactly with no overlap/gap; all local signatures, central signatures, names, method, flag, sizes/CRC from signed data descriptors checked, archive paths distinct, no absolute path, backslash or parent segment; no encryption. All flags 0x0808, method 8, all 33 raw DEFLATE streams decoded with bounded output, exact length and stream consumption; 32 dynamic blocks, 1 fixed block (manifest). Each CRC independently recomputed and matched. 71685 total decompressed bytes. Bounded parser does not claim generalized ZIP conformance (e.g. all optional extra-field semantics or symlink interpretation). No entry written to disk or executed.

| Entry (org/gradle/ prefix and .class suffix implicit except META-INF) | Local start | End exclusive | Compressed | Raw | CRC32 |
|---|---:|---:|---:|---:|---|
| META-INF/LICENSE | 0 | 3632 | 3561 | 10174 | 1ea3b7b0 |
| META-INF/MANIFEST.MF | 3632 | 3771 | 64 | 63 | 3d3eb16d |
| cli/CommandLineArgumentException | 3771 | 4164 | 289 | 368 | 587a6093 |
| cli/CommandLineOption | 4164 | 4879 | 622 | 947 | 991297c3 |
| cli/CommandLineParser$AfterOptions | 4879 | 5587 | 602 | 1206 | 20bda264 |
| cli/CommandLineParser$BeforeFirstSubCommand | 5587 | 6514 | 812 | 1885 | 1731e38b |
| cli/CommandLineParser$KnownOptionParserState | 6514 | 8389 | 1759 | 3682 | b30fdae9 |
| cli/CommandLineParser$MissingOptionArgState | 8389 | 9092 | 588 | 1175 | a27c2743 |
| cli/CommandLineParser$OptionAwareParserState | 9092 | 9935 | 727 | 1354 | a35b94b4 |
| cli/CommandLineParser$OptionParserState | 9935 | 10464 | 418 | 637 | 3f7a5b75 |
| cli/CommandLineParser$OptionString | 10464 | 11095 | 525 | 835 | 1ce9d716 |
| cli/CommandLineParser$ParserState | 11095 | 11623 | 423 | 718 | 89c9c990 |
| cli/CommandLineParser$UnknownOptionParserState | 11623 | 12368 | 627 | 1223 | a096cf4b |
| cli/CommandLineParser | 12368 | 13660 | 1199 | 2147 | e9998c1d |
| cli/ParsedCommandLine | 13660 | 14835 | 1082 | 2017 | 8d7732eb |
| cli/ParsedCommandLineOption | 14835 | 15274 | 340 | 428 | 6d76dd5a |
| internal/file/PathTraversalChecker | 15274 | 16147 | 767 | 1180 | 144f24f9 |
| internal/file/locking/ExclusiveFileAccessManager | 16147 | 16658 | 391 | 515 | ca77b579 |
| util/internal/WrapperDistributionUrlConverter | 16658 | 17224 | 449 | 675 | 8a06a762 |
| wrapper/BootstrapMainStarter$1 | 17224 | 17724 | 398 | 542 | 9ad2459c |
| wrapper/Download$DefaultDownloadProgressListener | 17724 | 18653 | 809 | 1252 | 0625d380 |
| wrapper/Download$ProxyAuthenticator | 18653 | 19501 | 741 | 1297 | 26b6a377 |
| wrapper/Download | 19501 | 21994 | 2405 | 4650 | 0cb00418 |
| wrapper/GradleUserHomeLookup | 21994 | 22567 | 473 | 690 | 09177341 |
| wrapper/GradleWrapperMain | 22567 | 28071 | 5407 | 10704 | dafcac35 |
| wrapper/Install$1 | 28071 | 31204 | 3044 | 5631 | 0d83f337 |
| wrapper/Install$InstallCheck | 31204 | 31666 | 362 | 487 | 4a9304aa |
| wrapper/Install | 31666 | 35584 | 3831 | 7288 | cf75d019 |
| wrapper/Logger | 35584 | 36241 | 571 | 1054 | 6fb5f65d |
| wrapper/PathAssembler | 36241 | 36626 | 292 | 362 | 3e9329ea |
| wrapper/SystemPropertiesHandler | 36626 | 37651 | 922 | 1614 | ac25e3d6 |
| wrapper/WrapperConfiguration | 37651 | 38501 | 750 | 1616 | c90411e6 |
| wrapper/WrapperExecutor | 38501 | 40215 | 1619 | 3269 | e8615911 |

Manifest exactly Manifest-Version: 1.0, Implementation-Title: Gradle Wrapper, CRLF and terminal empty line; no Main-Class, Implementation-Version or Class-Path. META-INF/LICENSE Apache 2.0 (10174 bytes; decoded full, first 4000 displayed; no legal evaluation). No .SF/.RSA/.DSA signature entries, no embedded dependency JAR. Lack of embedded signature is not evidence of malicious alteration.

## 3. JVM structure (FACT)

31 classfiles, all CAFEBABE, major 50 minor 0 (Java 6 classfile target, NOT assertion of Java 6 runtime compatibility). Class names match entry paths; parse constant pool (including two-slot long/double rule), class/super/interfaces, fields, methods, attributes, Code length/max stack/max locals, exception table boundaries and nested attribute envelopes. Exact EOF each class. Constant pool tags observed 1 UTF8, 3 integer, 5 long, 6 double, 7 class, 8 string, 9 field, 10 method, 11 interface method, 12 name/type; checked referenced tags/indices. UTF8 entries read as byte strings for ASCII metadata; no general modified UTF-8 validator. No bytecode execution, opcode disassembly, verifier/dataflow or exhaustive descriptor grammar proof. 59 fields, 107 method declarations, 100 Code attributes, 7662 code bytes; pool counts include slot zero and reserved second slots. Seven method declarations lack Code; not inferred to be implemented. Attribute contents other than Code structural envelopes not fully semantically interpreted.

| Class (org/gradle/ prefix implicit) | cp_count | Fields | Methods | Code attrs | Code bytes |
|---|---:|---:|---:|---:|---:|
| cli/CommandLineArgumentException | 13 | 0 | 1 | 1 | 6 |
| cli/CommandLineOption | 59 | 4 | 2 | 2 | 76 |
| cli/CommandLineParser$AfterOptions | 42 | 1 | 4 | 4 | 42 |
| cli/CommandLineParser$BeforeFirstSubCommand | 72 | 1 | 2 | 2 | 106 |
| cli/CommandLineParser$KnownOptionParserState | 179 | 5 | 5 | 5 | 523 |
| cli/CommandLineParser$MissingOptionArgState | 45 | 1 | 5 | 5 | 49 |
| cli/CommandLineParser$OptionAwareParserState | 63 | 2 | 3 | 3 | 59 |
| cli/CommandLineParser$OptionParserState | 23 | 0 | 6 | 2 | 10 |
| cli/CommandLineParser$OptionString | 45 | 2 | 2 | 2 | 71 |
| cli/CommandLineParser$ParserState | 23 | 0 | 6 | 3 | 11 |
| cli/CommandLineParser$UnknownOptionParserState | 48 | 3 | 5 | 5 | 55 |
| cli/CommandLineParser | 117 | 4 | 3 | 3 | 220 |
| cli/ParsedCommandLine | 108 | 4 | 4 | 4 | 293 |
| cli/ParsedCommandLineOption | 20 | 1 | 1 | 1 | 18 |
| internal/file/PathTraversalChecker | 76 | 0 | 1 | 1 | 126 |
| internal/file/locking/ExclusiveFileAccessManager | 22 | 0 | 2 | 2 | 20 |
| util/internal/WrapperDistributionUrlConverter | 33 | 0 | 1 | 1 | 34 |
| wrapper/BootstrapMainStarter$1 | 25 | 0 | 2 | 2 | 12 |
| wrapper/Download$DefaultDownloadProgressListener | 66 | 3 | 2 | 2 | 150 |
| wrapper/Download$ProxyAuthenticator | 75 | 1 | 2 | 2 | 124 |
| wrapper/Download | 255 | 4 | 6 | 6 | 635 |
| wrapper/GradleUserHomeLookup | 38 | 1 | 1 | 1 | 27 |
| wrapper/GradleWrapperMain | 615 | 0 | 1 | 1 | 2070 |
| wrapper/Install$1 | 326 | 5 | 2 | 2 | 941 |
| wrapper/Install$InstallCheck | 22 | 2 | 1 | 1 | 15 |
| wrapper/Install | 364 | 3 | 7 | 7 | 1232 |
| wrapper/Logger | 47 | 1 | 5 | 5 | 78 |
| wrapper/PathAssembler | 14 | 0 | 1 | 1 | 5 |
| wrapper/SystemPropertiesHandler | 104 | 0 | 1 | 1 | 154 |
| wrapper/WrapperConfiguration | 67 | 8 | 16 | 16 | 122 |
| wrapper/WrapperExecutor | 189 | 3 | 7 | 7 | 378 |

Selected exact method signatures and structural references:
- GradleWrapperMain.main([Ljava/lang/String;)V, 2070 code bytes; CP 615. Bootstrap central orchestration.
- CommandLineParser.option([Ljava/lang/String;)Lorg/gradle/cli/CommandLineOption; and state hierarchy, ParsedCommandLine.option, argument exception. Distinguish parser declarations from accepted grammar.
- WrapperExecutor.loadProperties(Ljava/io/File;Ljava/util/Properties;)V, readDistroUrl()Ljava/lang/String;, getProperty overloads; WrapperConfiguration get/setDistributionSha256Sum, get/setValidateDistributionUrl, get/setNetworkTimeout, distribution/zip base/path and URI. Properties binding not proven by signatures alone.
- Download.safeUri(Ljava/net/URI;)Ljava/net/URI;, configureProxyAuthentication()V, addBasicAuthentication(Ljava/net/URI;Ljava/net/URLConnection;)V, calculateUserAgent()Ljava/lang/String;; proxy subclass extends java/net/Authenticator. CP references URL.openConnection, URLConnection getInputStream, timeouts, request property, user info, setDefault authenticator.
- Install.verifyDownloadChecksum(Ljava/lang/String;Ljava/io/File;Ljava/lang/String;)V, unzip/unzipLocal(Ljava/io/File;Ljava/io/File;)V, deleteDir, forceFetch; Install$1 implements Callable. CP references MessageDigest.getInstance/update/digest, ZipFile, File canonical path/delete/rename/mkdir, file streams. PathTraversalChecker.safePathName(Ljava/lang/String;)Ljava/lang/String; is present, not proof of extraction containment. ExclusiveFileAccessManager.maybeCloseQuietly(Ljava/io/Closeable;)V; file channel/lock references. PathAssembler constructor and system properties handler.
- ClassLoader.loadClass, URLClassLoader constructor/close, Class.getMethod, Method.invoke, Thread.setContextClassLoader, ProcessBuilder class reference. Establishes potential bootstrap effects, not a call graph or proof of execution.
- All external CONSTANT_Class references resolve syntactically to Java standard namespace java/* or array types [B/[Ljava/lang/String;; none outside Java and included org/gradle classes. No guarantee of runtime availability, reflective target set or dependency closure of downloaded distribution. No embedded native code entry. External class groups: java/io (streams, File, RandomAccessFile), java/lang (Class, reflection, System, Thread, ProcessBuilder, exceptions), java/math/BigInteger, java/net (URI/URL/URLConnection/Authenticator), java/nio (file paths and channels/locks), java/security (MessageDigest, CodeSource, ProtectionDomain), java/util (collections, Properties, regex, concurrent Callable, zip). All class method names/descriptors and access flags parsed; selected signatures above plus full per-class census retained, not a full disassembly or complete member-signature dump.

## 4. Provenance versus configured distribution (FACT/STATIC)

Read all seven properties lines at pinned SHA, registry index 907, blob 1a704683a00238cd4d05f55dd79bdc7614d90f4c, 252 bytes:
    distributionBase=GRADLE_USER_HOME
    distributionPath=wrapper/dists
    distributionUrl=https\://services.gradle.org/distributions/gradle-9.5.0-bin.zip
    networkTimeout=10000
    validateDistributionUrl=true
    zipStoreBase=GRADLE_USER_HOME
    zipStorePath=wrapper/dists
No distributionSha256Sum. Not a new primary disposition.

Independent official release checksum table, consulted 2026-12-02: https://gradle.org/release-checksums/ (9.5.0 and 8.10 through 8.12.1 sections).
- Actual JAR SHA256 2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046 matches listed wrapper JAR checksum for Gradle 8.10, 8.10.1, 8.10.2, 8.11, 8.11.1, 8.12, 8.12.1. Cannot distinguish these versions from hash. Strong evidence of correspondence to official published bytes conditional on authenticity of checksum reference and collision resistance, not independently signed provenance.
- 9.5.0 wrapper JAR expected 497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7; mismatch confirmed. 9.5.0 binary distribution expected 553c78f50dafcd54d65b9a444649057857469edf836431389695608536d6b746; not pinned in properties, not downloaded or checked.
- Official documentation https://docs.gradle.org/current/userguide/gradle_wrapper.html and https://docs.gradle.org/current/userguide/securing_build_tool.html distinguish external wrapper verification and optional distribution checksum. URL validation is not a cryptographic identity binding. Gradle release notes https://docs.gradle.org/9.5.0/release-notes.html describe wrapper update workflow; configuration and JAR may be updated at different times. No inference of malicious origin, exact history, actual incompatibility or exploit. No signature verification, release key validation, network download, cache inspection or runtime check.

## 5. Findings

F61-01 — confirmed version skew: wrapper bytes match published older family, not configured 9.5.0 wrapper. Separate bootstrap revision B from target distribution D. Old B may launch new D; compatibility and security posture unverified.

F61-02 — absent configured distribution digest. HTTPS and URL validation constrain transport/location but not expected bytes under a changing endpoint/cache/compromised upstream. SHA-256 support exists in metadata, cannot establish execution of verification without configuration/flow. Cache marker semantics and local cache authenticity not tested.

F61-03 — bootstrap authority surface: archive metadata identifies network, proxy/authentication, filesystem extraction/deletion/locking, properties/environment, classloading/reflection. These precede ordinary build logic. Source-level guards cannot retroactively authorize an already executed bootstrap; no specific vulnerability asserted. External verification needed at trust boundary. Archive path checks performed here apply only to stored wrapper entries, not arbitrary future distributions.

F61-04 — structural and provenance separation: full CRC and classfile envelope validity are satisfied but cannot establish JVM verification or safety. Official checksum match is evidence of published-byte identity, not a safety theorem, reproducible build proof or exact version identifier.

## 6. Mathematical formulation (STATIC/HYPOTHESIS, not mechanized)

R61-A — staged trust. Define bootstrap B, config C, resolver R(e,C), distribution D, execution Exec(B,D,e). Predicates WellFormed(B), Pinned(B,h), AuthRef(h,v), Pinned(D,h_D), Safe(Exec). None of first predicates alone entails Safe. A sufficient *identity* condition under authenticated digest and collision-resistance assumptions is hash(B)=h_B and hash(D)=h_D verified before execution in a trusted measurement boundary. Countermodel: change D behind same URL, preserve B and C; identity of B and structure remain, execution changes. No security guarantee inferred absent policy, implementation and environment premises.

R61-B — provenance as relation rather than scalar. Let official reference relation P⊂Version×Digest. For observed h, candidate set P^{-1}(h) may have cardinality >1; here seven explicitly listed releases share h. Thus inverse version function not defined uniquely, and requested distribution version 9.5.0 is a separate input. This is a concrete non-identifiability instance of CP60 observation kernels/LSM relative knowability. Add signed build metadata or history as independent observations; do not collapse byte identity, origin event and compatible version.

R61-C — compositional trust/noninterference. A dependency DAG edge A→B grants B execution or data authority before A can establish its own policy. For all executable nodes reachable from root, require pre-execution authenticated identity and permitted authority, including bootstrap, distribution, plugins, local cache and dynamically loaded nodes. If any predecessor has uncontrolled write authority over trusted successor or verifier, local verification does not compose without integrity isolation. Countermodel verifier V loaded after untrusted B can be replaced by B; V's nominal PASS says nothing about authentic verifier execution. HYPOTHESIS: host-independent measured bootstrap chain and authority-scoped effects, not final architecture. No literature priority or formal proof claim.

## 7. Accounting and handoff

| Category | CP60 | Delta | CP61 |
|---|---:|---:|---:|
| CODE_PASS | 777 | 0 | 777 |
| ARTIFACT_PASS | 53 | +1 | 54 |
| Primary total | 830 | +1 | 831 (88.88%) |
| Partial | 0 | 0 | 0 |
| Unexamined | 105 | -1 | 104 (11.12%) |
| Total | 935 | 0 | 935 |

New exclusion 906; cumulative 253 unique of CP41, 104 pending. Binary corpus exhausted. Remaining 38 tests, 23 doubles, 19 configurations, 14 tools, 4 datasets, 4 other text, 2 Kotlin. CP62 priority: agent/system intent/bridge tests and related guards (candidate indices 342,457,460,461,463,465,467,471,473–481; select coherent set and check full sizes), then intent/feature/repository tests and doubles. AR0.1 OPEN, no AR0.2.

## 8. Integrity and limitations

Only new document, exact parent and nonforce expected-head update. No execution of JAR or downloaded code, no build/test, no full JVM verification, signature verification, compatibility/vulnerability audit, literature-priority review or formal mechanization. Actual checksum comparisons and archive/class metadata are FACT; risk deductions conditional STATIC, future obligations HYPOTHESIS. Local environment unavailable; connector Base64 parser, no third-party decoder crosscheck. No repairs.
