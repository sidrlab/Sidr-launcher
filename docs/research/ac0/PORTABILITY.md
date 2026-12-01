# SidrOS AC0 — семантическая переносимость и композиция

RESEARCH DRAFT 0.1. Предлагаемая теория; не утверждение, что существующие Android/JVM инструменты эквивалентны.

## 1. Три разных свойства
P1 — механизм: одинаковый runner/validator/API на разных хостах (состояние A0.5).
P2 — семантика: один abstract program имеет единый контракт и допустимые наблюдаемые результаты при разных implementations.
P3 — операционная переносимость: P2 плюс реально доступные/авторизованные способности, приемлемая производительность и пользовательский результат. Ни P1, ни P2 не гарантируют P3 автоматически.

Capability c:v задаёт типы X,Y, отношение переходов R_c ⊆ W × X × Outcome × W и footprint F_c. Outcome включает Success(y), Rejected(reason), Failed(reason), Unknown; HandedOff — наблюдаемое принятие хостом без подтверждения конечной цели. Preconditions: R_c применимо при допустимых начальных условиях. Frame: вне F_c контролируемый эффект не изменяет abstract state (если среда действует независимо, отдельно помечать Env event).
P — типизированная последовательность calls (первый фрагмент, без произвольной рекурсии), references только к ранее полученным значениям. Общие задачи допустимо расширять HTN/условиями после proof compilation. При unknown/outcome failure зависимое продолжение не получает недоказанное предусловие.

## 2. Refinement
Для хоста h:
- concrete states W_h, relation simulation S_h(w_h,w), mapping concrete observations π_h, resource map ρ_h (идентичности ресурсов, не raw paths);
- binding β_h(c:v) реализует abstract call, авторизуется по локальной политике; результат trace projection не скрывает существенный эффект, нарушение прав или unknown.
- Для каждого concrete step из S_h-related состояния, admitted normalized q и admissible pre, существует конечный abstract path того же projected observable label и новое related state. Internal steps may stutter only if they have no abstract effect; external/unknown events retain labels.
- Footprint refinement: каждое контролируемое concrete действие отображается в F_c и в разрешённую область; дополнительные host effects учитываются в контракте, а не выкидываются проекцией.
- При composition необходимо сохранять значения, передаваемые по references, и связность identity/attempt events. Preconditions и gate проверяются на каждой границе.
- Если ресурсы, версии или полномочия не совместимы, возвращается typed NotSupported/Denied, а не ложный success. Переносится программа, не grant.

## 3. T02a — sound portability (предлагаемая формулировка)
При initial simulation, step refinement всех вызываемых bindings, корректной компиляции, полных gates и сохранении simulation при environmental steps:
π_h(Traces_h(compile_h(P))) ⊆ Traces_abs(P)
для конечных трасс. Индукция по concrete trace: начальное состояние связано; каждый шаг симулируется abstract path с совпадающей projected label; конкатенация сохраняет связь и projection. Для двух хостов следствия — обе проекции допустимы в общей abstract semantics. Если invariant I prefix-closed на abstract traces, он сохраняется в обеих проекциях при faithful projection.
Это классический simulation/refinement аргумент, не новая математическая теорема в общей форме. Исследовательская работа SidrOS — построить конкретную абстракцию, честные projection и composition/authority contracts для недоверенных программ и неполного мира. Ни равенство трасс, ни завершение из T02a не следуют.

## 4. T02b — более сильное свойство
При одинаковых abstract initial states, compatible grant policies, одинаковых релевантных environmental observations и deterministic abstract semantics modulo allowed errors, а также при доказанном progress/no-divergence и успешном conformance bindings, успешные конечные результаты обеих платформ совпадают в наблюдаемой семантике. Для nondeterministic outcomes для равенства множеств требуется двустороннее покрытие возможностей (например, симуляция в обе стороны для выбранной наблюдаемой модели), а не только soundness.
Контрпример: binding A always succeeds, B always returns Failed, abstract contract permits both. Оба sound, но программы не одинаково полезны. Следовательно, тест P2 обязан отдельно содержать positive success witness на обеих платформах. Не вырожденный «всё блокируем» верификатор.
Для каждого заявленного supported capability: измерять availability, positive success and failure semantics. Не заявлять полную семантическую эквивалентность при одностороннем trace inclusion.

## 5. Композиционная безопасность
Для последовательности c1;c2, если:
1. каждый binding реализует declared footprint и pre/outcome;
2. outputs c1 сохраняют ресурсную идентичность и типы входа c2;
3. каждый новый вызов проходит admission для своих фактических аргументов, не наследует чужие права;
4. side effects обеих способностей учтены в W/Env и pre c2 переоценивается;
тогда объединённый контролируемый footprint успешного префикса входит в объединение авторизованных footprints его calls. Доказательство индукцией по длине префикса. Не гарантирует отсутствие нежелательных составных эффектов, когда каждый call допустим отдельно: дополнительно проверять cross-step policy, cumulative budgets, data flow and purpose constraints. Например, read secret + send message нельзя разрешить только потому, что оба tools отдельно доступны. Информационная метка результата должна сопровождать данные через композицию.
 
## 6. Проверка
Proof obligations: initial relation, projection correctness, preservation of abstract resource identity, per-binding simulation, frame/effect confinement, typed reference preservation, completeness/progress for claimed successful domain, admission fidelity, environment assumptions, compiler soundness. Полностью отделить от доверия к LLM.
Измерять trace refinement and result equivalence separately; record unknowns, errors and mismatches; не отбрасывать failed attempts из знаменателя. Для AC1 только один finite sequential program, конкретные fixtures и actual observations.

Related work anchors: Lynch & Vaandrager, Forward and Backward Simulations I (1995), https://ir.cwi.nl/pub/1393 ; Herlihy & Wing, Linearizability (1990), https://doi.org/10.1145/78969.78972 ; Saltzer & Schroeder (1975), https://www.cs.virginia.edu/~evans/cs551/saltzer/ ; HDDL, https://ojs.aaai.org/index.php/AAAI/article/view/6542 ; SyGuS, https://dspace.mit.edu/entities/publication/bf74e326-5c4c-4a29-867a-cb0bd67fcc9f ; Belnap–Dunn four-valued logic, https://plato.stanford.edu/entries/truth-values/ . Bibliographic search, not full literature review.
