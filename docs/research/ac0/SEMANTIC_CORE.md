# AC0 — B11/B12 и гибридный интеллект

DRAFT. Цель — переносимость поведения выше механизма без разметки всего каталога и без второго пути исполнения.

## 1. Декларативная семантика
CapabilitySpec = (id, version, input sorts, output sorts, pre, outcomes, resource footprint, risk floor, durability, privacy class, compensation contract).
ToolBinding = (capability id/version, existing ToolId, argument/result mapping, host preconditions, evidence level). Grant — отдельно; capability в смысле абстрактной функции не равна unforgeable authority token. Не выводить capability из совпадения типов. Не доверять самодекларации стороннего MCP/shortcut: неизвестная семантика = opaque, не участник доказательного синтеза.
Реализация должна уточнять контракт способности: при выполненных предусловиях и допустимом хостовом состоянии наблюдаемый результат — один из объявленных outcomes, реальные эффекты не выходят за declared footprint. Это предположение к адаптеру, проверяемое conformance tests/ревью, не следствие типизации.

KnowledgeClaim = (predicate, subject, value, source, observedAt, expiresAt, visibility, evidence). Использовать два независимых признака поддержки true/false: (0,0) unknown, (1,0) supported true, (0,1) supported false, (1,1) conflict. Stale — ортогональный временной признак, а не пятое истинностное значение. Gate требует достаточного актуального положительного свидетельства без конфликта; отрицание по отсутствию факта запрещено на границе открытого мира. Closed-world negation допустимо лишь в явно закрытом конечном домене (например, снимок авторизованного каталога).

## 2. B11
AST ограниченного DSL, условное имя SIL; S-выражения или EDN — surface notation, canonical typed AST — семантика. Grammar v0: goal, typed literal, ref, sequence, bounded if, invoke capability, verify; HTN methods с typed task parameters и bounded decomposition. Нет eval, host interop, I/O, динамической загрузки кода, произвольной рекурсии, reflection. Ограничить размер входа/глубину парсера и evaluation fuel; typed error для exhaustion. Интерпретатор возвращает предложение/план/unknown/error, а не выполняет эффекты. Canonical serialization + version/hash, но hash не является авторизацией.
Поскольку ExecutionPlan сейчас только последовательность и PreviousStepObserved, в AC1 выбирать ветви на этапе планирования либо компилировать только поддерживаемые условия. Не эмулировать произвольный if через скрытые worker side effects. Более богатый IR и runtime branches — отдельная спецификация и доказательство симуляции.

## 3. HTN / synthesis / inference
Первый HTN — конечные методы с ограничением глубины, typed unification, deterministic tie-break; logic inference — ограниченный конечный фрагмент с явной неизвестностью. Затем bounded enumeration/grammar-guided synthesis по контрактам, спецификации результата и бюджетам. HTN даёт структурное пространство поиска, синтез выбирает композицию; независимый checker проверяет результат. Выходы: ValidatedCandidate, Clarify, NoPlanWithinBounds, Unknown/Unavailable, Rejected. NoPlanWithinBounds не означает доказанную невозможность в открытом мире.
LLM формирует кандидата IntentSpec, может предложить план через существующий bridge под прежними gates; переход к преимущественно spec-first по отдельному ADR. Не изменять consent/egress semantics. Нейросеть может ранжировать решения, но не считать unknown true и не изменять grant.

## 4. Lisp / Clojure
Рекомендация: Kotlin commonMain — runtime первой редакции; EDN/S-expressions — кандидат на authoring; Clojure REPL и test.check — возможный внешний research workbench с воспроизводимой генерацией AST/fixtures. EDN не исполняемый Clojure. Не запускать полноценный Clojure reader/eval в продукте. Альтернатива — typed JSON с тем же AST. Сравнить readability, parser attack surface, determinism, startup, portability и round-trip; не выбирать формат за пользователя заранее.

## 5. AC1 — один настоящий потребитель
Кандидат сценария: открыть разрешённый ресурс исследования (локальный или явно разрешённый внешний), подтвердить доступный наблюдаемый результат. Семантические способности resolve-resource и open-resource, опционально observe-resource-state. Android: существующий безопасный tool/Intent adapter или честный HandedOff; JVM: sandbox/desktop adapter с сопоставимым наблюдаемым контрактом. Не выдавать условное открытие за подтверждённый просмотр; если существующие инструменты не дают общий контракт, сначала выбрать другой реальный сценарий по инвентаризации обоих реестров.
Один canonical program, два набора binding, no platform ToolId в AST, одинаковый нормализованный observable trace или допустимые различия, отсутствие прав → отказ. Новый adapter с совместимым контрактом не требует правки ядра/планировщика. Добавление инструмента не создаёт grant.
Отрицательные cases: одна сигнатура — разные эффекты; unknown/stale context; отсутствующий adapter; отзыв grant; malformed AST; budget exhaustion; несовместимая версия; HandedOff; cache replay после удаления capability. Mutation: удалить precondition, изменить footprint, заменить binding на несовместимый, пропустить gate. Checker/trace test должен ловить дефект.
Никакого runtime Clojure, полного SMT, общего HTN, массовой разметки, нового UI или DAG до прохождения этого среза. Сначала определить точный сценарий и базовый benchmark, только затем построить после approval.
