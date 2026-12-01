# SidrOS — исследовательская программа (draft)

Название направления (рабочее): Intent-Oriented Operating Systems. Новизна не установлена. Не отождествлять инженерное объединение известных методов с новым научным результатом.

## 1. Математическая модель
S = (U,A,I,K,C,P,G,E,T) с принципалами, агентами, намерениями, знаниями, способностями, программами, грантами, состояниями мира, трассами. Абстрактный переход dispatch(a,c,x,t) разрешён тогда и только тогда, когда policy/G разрешают конкретный вызов, вход типизирован, актуальные pre выполнены, budget достаточен и обязательный consent имеется. Host effect моделируется недетерминированным отношением, включая failure/uncertain/handed-off. Различать trusted checker semantics, observed traces и неполный внешний мир.
 
## 2. Обязательства доказательства (не доказанные теоремы)
| ID | Цель | Предпосылки и ограничения |
|---|---|---|
| T01 | каждый dispatch имеет действующую авторизацию | complete mediation, identity correctness, atomic check+dispatch boundary; не все эффекты мира |
| T02 | переносимость программы с compatible binding | refinement к общему абстрактному LTS, сопоставимые начальные состояния и observations; не тождество внутренних OS events |
| T03 | добавление capability не расширяет автоматически authority | grants explicit, registry namespace integrity, не связывать grant wildcard с непроверенными расширениями |
| T04 | checker/evaluator завершается либо bounded error | finite AST, total primitives, fuel, bounded parser; не обещает завершение host API |
| T05 | изменение proposal model не может отменить gate | одинаковые effective state/policy/validated request; не утверждать, что выбор разрешённых действий одинаков |
| T06 | replay сохраняет safety при повторной проверке | current registry/spec/version, fresh facts, grant, arguments; не обещает прежний результат |
| T07 | revocation до dispatch запрещает вызов | linearization point, monotone epoch, race proof; in-flight effects исключены |
| T08 | trace отражает протокольный dispatch и известные outcomes | persistence/crash assumptions, honest unknown, no universal exactly-once |
Контрмодели до доказательств: adapter лжёт о footprint; revocation между prepare и dispatch; unknown используется как false; cache после смены версии; timeout при внешнем эффекте; ambiguous intent с одинаковыми типами. Уточнять теоремы, не скрывать контрпример добавлением произвольных аксиом.

## 3. Rocq
Предлагаемая последовательность: спецификация types/state/observations; inductive transitions; soundness checker; authorization safety; refinement/trace projection; fuel totality; revocation и replay. Вести register assumptions, proof obligations, validation map «текст → theorem → runtime conformance». Никаких глобальных аксиом ради закрытия proof. Отдельно доказательства модели и связь с реальным Kotlin/host; не объявлять код верифицированным только по доказательству модели. До approval — никаких .v production файлов.

## 4. Экспериментальная программа
E1: identical abstract goal/program across Android/JVM; normalized observation trace, required capability coverage, denied/missing adapter rates.
E2: current bridge vs HTN/synthesis vs hybrid on preregistered corpus of independently written tasks (not author prompts). Success assessed from observed outcome, not model self-report. Stratify by novel/learned, single/multi-step, unknown/ambiguous, offline/online, reversible/irreversible. Freeze version and policy. Report exact denominators, paired differences, failure categories, latency/token cost median/p95; no claims until data.
E3: mutation tests on checker, grants, binding, freshness, replay and egress. Count killed/survived and explain equivalent mutants.
E4: fault injection: crash before/after dispatch, timeout, grant revocation, adapter unavailable, stale observations. Measure unauthorized dispatch (target 0 in tested corpus, not proof), uncertain outcome reporting, duplicate side effects, recovery.
E5: learning: cache reuse, revalidation failure, false binding, user correction and deletion, reduced model calls at equal task success. Separate procedural memory from capability/rights changes.
E6: local inference vs cloud with the same consent/privacy policy, measure task success, latency, memory, energy and disclosure. Never upload private evaluation fixtures.
Reproducibility: frozen SHA, model identifier and settings, OS/device, corpus version, seed when applicable, run ID, raw counts, public synthetic fixtures, privacy-filtered telemetry. No raw personal traces by default; separate opt-in.

## 5. Initial related work (scoped search, not exhaustive)
- Höller et al., HDDL (AAAI 2020), https://ojs.aaai.org/index.php/AAAI/article/view/6542 — hierarchical task planning language, known field.
- Alur et al., Syntax-guided synthesis (FMCAD 2013), https://dspace.mit.edu/entities/publication/bf74e326-5c4c-4a29-867a-cb0bd67fcc9f — grammar and semantic specification, known method.
Next literature tracks: capability security/object capabilities, reference monitor, refinement and simulation, HTN/contingent planning, Datalog and paraconsistent knowledge, typed effects, cognitive architectures (BDI/Soar/ACT-R), proof-carrying code, agent OS runtimes, workflow engines and crash consistency. Need compare claim-by-claim, not merely titles. Candidate contribution: compositional semantic portability of verified intent programs under non-bypassable authority gates, with explicit unknown observations and refinement. Could be established by known results; falsify originality claim before publication.
LSM Research, Agentica and SRES may share mathematical definitions/experimental protocol; no source-code coupling or theorem import until independently validated.
