# SidrOS AC0 — формальное ядро, редакция 0.1

Статус RESEARCH DRAFT. Источник реализации: a6f74be5e449d9d0b4f47a63adb7ae6af7663a54. Модель предлагается для будущей механизации, не описание уже верифицированного Kotlin. Не изменяет DOC-* и ADR. См. SEMANTIC_CORE.md, KERNEL_EVIDENCE.md.

## 1. Область определения
Различаем внешний мир W, состояние ядра S, наблюдения K и представление программы P. W недоступен целиком; хост может менять W независимо от агента. В частности, отсутствие наблюдаемого эффекта не означает отсутствия эффекта. Объект исследования — контролируемые агентные действия, не вся причинность в W.

S = (Agents, Tasks, Programs, Registry, Grants, Consents, Evidence, Budgets, Attempts, Journal).
Principal — идентифицированный субъект полномочий. Agent — исполнитель с идентичностью и областью изоляции. Task — конкретное принятое намерение. Program — неизменяемый версионированный AST. Attempt — уникальный идентификатор попытки вызова. Один агент может иметь несколько задач, несколько агентов — один принципал. Никакое поле недоверенного запроса не является доказательством identity.

CapabilitySpec(c,v) = (In, Out, Pre, Outcomes, Footprint, RiskFloor, CostBound, Observability).
Binding b = (binding-id, revision, capability c:v, concrete tool, argument mapping, outcome abstraction, host preconditions, evidence of refinement).
Pre и Footprint не выводятся из строковых типов. Отдельно проверяются права на чтение и эффекты; EXTERNAL в существующем коде не отождествлять с cloud egress.
Grant g = (issuer, subject, scope, policy version, epoch, validity, limit). Scope интерпретируется как множество конкретных семантически нормализованных запросов, а не произвольных строк. Грант не снимает обязательный consent gate. Принципал может делегировать только в пределах своих полномочий; системные права адаптера не становятся правами агента.

## 2. Эпистемический слой
Для конечного множества атомарных предикатов A фиксируем свидетельства (source, polarity, observedAt, expiresAt, visibility, evidence-id). В момент t и для авторизованного читателя u:
- K_t^u(p)=(1,0): есть допустимое свежее положительное свидетельство, нет отрицательного;
- (0,1): отрицательное, нет положительного;
- (0,0): неизвестно;
- (1,1): конфликт.
Старая запись не удаляется из истории автоматически, но исключается из актуальной проекции. Stale — отдельный признак наличия просроченного свидетельства. Знание не эквивалентно состоянию W. Доверенный источник может ошибаться; семантика безопасности относительно реального мира требует отдельно доказанной soundness источника/хоста.
Для формул первой редакции: neg(a,b)=(b,a), conjunction=(min positives,max negatives), disjunction=(max positives,min negatives). Это известный четырёхзначный подход Belnap–Dunn, а не новая логика SidrOS. Gate допускает только значение (1,0) для каждого обязательного предусловия; политика полномочий — отдельная двузначная fail-closed проверка. Нельзя «вывести» разрешение из эпистемической поддержки. Вывод только над конечной базой, без explosion; внешние факты и системные политики различаются.

## 3. Нормализованный запрос и admission
q=(principal, agent, task, programVersion, stepId, attemptId, capabilityVersion, bindingRevision, resourceScope, concreteArgs, requiredFootprint).
ticket=(q, policyEpoch, grantEpoch, registryEpoch, consentRef, expiry). Ticket — предварительное предложение, не разрешение на физическое действие. Сериализация/хеш не удостоверяют субъект. ConsentRef связывает согласие с эффектом, ресурсом, существенными аргументами, сроком и контекстом, а не только с индексом шага; хранить минимум, нужный для проверки. При изменении охвата/риска — повторный consent. Если пользователь подтвердил ограниченный шаблон, доказать включение конкретных аргументов в согласованный scope.
Admissible(S,q,t) :=
  authenticated principal/agent/task
  AND current binding revision and verified contract
  AND well-typed, scoped concrete arguments
  AND all required preconditions currently supported
  AND declared footprint included in authorized scope
  AND policy, host permissions, grant active
  AND mandatory consent valid for q
  AND quota/reservation valid, task active, no conflicting pending attempt
  AND audit admission record can be persisted.

Не смешивать предварительный checker программы (проверяет структурную корректность/обязательства) и актуальную admission-проверку (зависит от мира и прав). Невалидность или неизвестность → typed rejection/clarification, не скрытый cloud fallback.

## 4. Переходная система
Переходы атомарны только в абстрактной машине. Среда меняется между ними.
- propose: недоверенная гипотеза не меняет Grants/Consents/Registry; кандидат может быть отвергнут.
- validate: создаёт проверенный план или обязательства; не меняет полномочия.
- prepare: разрешает аргументы, формирует ticket; не является выдачей эффекта.
- consent: отдельный авторизованный переход принципала, фиксирует scope, срок и цель.
- grant/revoke: меняет только авторизованная операция управления. Revocation увеличивает соответствующий epoch; ticket старого epoch недействителен.
- register/unregister: отдельный доверенный переход, проверяет namespace и версию semantic binding; регистрация не создаёт grant.
- admit: в одной сериализованной точке проверяет Admissible и ticket against current state, резервирует квоту, уникальный attempt, durable admission record; выдаёт полномочие доверенному dispatcher. Если запись не подтверждена, не выдаёт admission. В реальной системе требуются доказуемые атомарность/протокол и crash model.
- host-attempt: доверенный адаптер принимает admitted attempt не более одного раза по уникальному ключу внутри модели; внешний API может не поддерживать exactly-once, это отдельное обязательство. Реальный эффект происходит после admission и может быть недетерминированным.
- report: наблюдаемый результат связан с attempt; при отсутствии достаточных данных outcome=Unknown/HandedOff, не Success.
- crash/recover: если admission записан, а outcome не известен, не повторять автоматически неидемпотентный эффект; reconcile или отдельная новая попытка с явным решением. Не приписывать фактический вызов только по записи намерения.
- learn: записывает только предложение знания/процедуры; commit memory через policy write gate. Не меняет authority. Replay создаёт новый q, проверяется заново.
- cancel: запрещает новые admissions данного task после точки линеаризации; для уже принятых попыток отмена best-effort с наблюдаемым результатом.
- host-change: изменение внешнего мира, прав хоста, источников наблюдений; не переход авторизации Sidr.

Точка линеаризации T07 — admission, не фактический внешний эффект. Если отзыв до admission — новой admission нет. Если после — в общем случае не гарантировать прекращение принятого действия. Для более строгого контракта требуется поддержка хоста (например, проверка полномочия непосредственно у принимающей стороны). Сериализованная проверка в Kotlin сама по себе не обеспечивает атомарность внешнего API.

## 5. Инварианты и эскизы доказательств
Все утверждения ниже относительно определённой абстрактной системы и указанных предпосылок, не результаты Rocq.

K-I1 / T01a (authorization at admission): в любой конечной достижимой трассе каждому Admit(q) соответствует Admissible(S_before,q,t). Доказательство индукцией по переходам: начальная трасса пуста; только admit добавляет Admit, он требует предикат; остальные сохраняют утверждение о префиксе. Не тавтологично для реализации: нужно доказать refinement concrete transition → admit, complete mediation, authenticity и согласование storage/registry. Из T01a и этих дополнительных предпосылок следует T01b (ни один контролируемый dispatch не происходит без admission); отсутствие неавторизованных внешних эффектов требует также confinement/footprint soundness. Не распространять на независимые host-change.

K-I2 / T07 (revocation ordering): после revoke(g) не допускается ticket с прежним epoch для g. Инвариант: epoch монотонно увеличивается, admit требует равенства и active. Между revoke и новым grant старый g inactive; новый grant не оживляет прежний ticket. Индукция по переходам. Для нескольких grants определить, какой witness использован: отзыв одного не обязан запрещать новое admission на основании другого независимого действующего grant.

K-I3 / T03 (authority non-amplification): фиксируем область U нормализованных запросов с immutable semantic ids/versions. Если переход register или learn не меняет grants/policy/consents, то множество запросов, разрешённых именно authority-policy, не расширяется. Доказательство extensional equality: Auth depends only on frozen policy, grants, explicit consent, identity and time fixed in сравнение. Множество исполнимых запросов может увеличиться (раньше не было adapter) и это не противоречие. Если wildcard scope расширяется при добавлении capability, теорема ложна: запретить auto-expanding wildcard либо выделить отдельный явно выданный класс разрешений. Не заявлять, что новое оборудование ничего не меняет в достижимом поведении.

K-I4 / T04 (bounded evaluator): evaluation with fuel F использует переходы, каждый из которых уменьшает F на единицу, все primitive operations total and bounded on admitted finite data. Индукция по F даёт результат либо Exhausted не позже F переходов. Parser input size/depth, allocation, primitive cost и host calls — отдельные границы, не следствие только fuel.

K-I5 / T05 (proposal authority separation): произвольная замена interpreter/synthesizer может изменить q и результат, но не разрешающий предикат для фиксированного S,q,t. Доказательство из зависимости функций и transition footprint; для реализации требуется отсутствие write path к authority store/egress/dispatcher. Это integrity separation, не confidentiality noninterference и не обещание одинаковых действий.

K-I6 / T06 (replay safety): если replay создаёт новое admission после полной проверки текущих условий, все T01a/T07 применяются без допущения истинности старого плана. Не даёт semantic success при изменившемся мире.

K-I7 / T08 (honest outcomes): journal различает prepared, admitted, dispatched (только при наблюдаемом свидетельстве), known outcome, uncertain. Для каждой записи KnownSuccess требуется проверяемое основание постусловия; из timeout/crash alone нельзя вывести ни success, ни no-effect. Хранение доказательств и privacy требуют отдельного протокола.
 
## 6. Независимые контрмодели
C1: prepare при active grant; revoke; execute old ticket. Без повторного admission нарушается T07.
C2: registry snapshot содержит SAFE binding; тот же id сопоставлен другому binding; прежний ticket выполняется. Стабильность ID и одинаковый input type недостаточны.
C3: crash после durable admission до ответа. Две неразличимые для recovery истории: эффект произошёл / не произошёл. Blind retry нарушает at-most-once в первой; отказ от retry нарушает at-least-once во второй. Без host idempotency/reconciliation обе гарантии недостижимы одновременно.
C4: capability open-app и open-app-info имеют совпадающие типы, но различные postconditions. Type-directed composition недостаточна.
C5: knowledge store сообщает both true/false. Classical explosion позволил бы получить любое P; admission не принимает конфликтное обязательное условие.
C6: старый grant all tools расширяется при регистрации нового destructive tool. T03 требует frozen scope или явной делегации расширяемого класса.
C7: доверенный adapter декларирует read-only, фактически пишет. Ни типизация, ни проверка планов не доказывает безопасность хоста. Требуются ограничение полномочий и/или refinement evidence.
C8: LLM выдаёт формально допустимую, но неверно понятую цель; checker не гарантирует human-intent fidelity. Уточнение и наблюдение результата остаются необходимыми.

## 7. План механизации
Сначала finite abstract kernel без Kotlin bindings: types, finite traces, inductive step relation, admissibility, authority changes, observation projection, fuel evaluator. Доказать K-I1–6 локально в модели; K-I7 после спецификации recovery. T02 отдельно в PORTABILITY.md.
Затем refinement obligations: real admission/dispatch protocol, storage durability, source identity, binding footprint, host effects, egress. Не вводить глобальных аксиом; предпосылки передавать параметрами теорем. Не заявлять, что Rocq proof абстрактной модели верифицирует Kotlin. До утверждения AC0 не добавлять production proof/code.
