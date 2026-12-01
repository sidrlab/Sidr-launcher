# AC0 — Архитектурный аудит, редакция 0.2

Статус: предварительный; основания и гипотезы разделены. Все адреса относятся к базовому SHA из README. Ссылки относительные к корню репозитория, если не указано иное.

## 1. Источники и иерархия
- docs/governing/README.md: distinguishes governing docs, drafts and archived design inputs.
- docs/governing/sidr-agentic-master-plan-v1.0.md §2, §3.4–3.6, §5, §7: A0–A6, два потребителя, обязанность ответить на backlog, change-control.
- docs/governing/sidr-doctrine-matrix-v1.0.md §1–3: 31 правило DOC-*, приоритет Human Authority/Amanah, тест или явно обозначенный долг.
- docs/governing/sidr-ontology-v0.1.md: черновик, не решение; субъект, агент, слой, мембрана, видимость, проницаемость, способность, наблюдение, действие, след.
- docs/manifest-sidros.md §1–20: черновик принципов; §§3–10,16–18 особо важны.
- docs/improvements-ru.md часть 3 D–G и docs/improvements-review-ru.md соответствующие рецензии; docs/a4-runtime-inputs.md §1–2, §5–8.
- docs/superpowers/specs/2026-09-21-a4-runtime-design.md §7.11, §10.1, §11; docs/superpowers/specs/2026-10-03-agent-architecture-discussion-design.md §13.
- ai-context/decisions-orientation.md — карта действующих ADR; полный журнал ai-context/decisions.md не проверен целиком.
- docs/adr/ADR-001-hybrid-ai.md: частично superseded; ONNX void; LiteRT/LiteRT-LM назначены, не значит реализованы.
- CLAUDE.md Current goal, Known debt, Hard rules, Contract → Owner module.
- Спеки A2/A3/A5/A6 от 2026-07-11, статус PROPOSED.

## 2. Установленные факты
A0/A0.5/A1′/A1″/A4′ закрыты по управляющим документам. A4′ принят 2026-11-21; хвост после приёмки 2026-11-28 не подписан, исправления 2026-11-29 CODE-GREEN, порог 2110 тестов заявлен в CLAUDE.md. Не приравнивать к самостоятельно запущенным тестам. До A2 требуется подтвердить текущий статус приёмки.

Код (путь domain/src/commonMain/kotlin/com/sidr/launcher/domain/):
- tool/ToolDescriptor.kt: id, level, эффект LOCAL/EXTERNAL, аргументы и выходы, risk, durability, permissionGate. Не содержит общей логической модели перехода состояния. Схема выхода и флаг эффекта не равны постусловию.
- agent/ExecutionPlan.kt: упорядоченный список, index == position, предусловия None и PreviousStepObserved. Не произвольный граф или программа. Сохранить инвариант при компиляции.
- agent/TemplatePlanner.kt: детерминированный Android-специфичный сценарий AppNotInstalled с LAUNCH_APP и PLAY_STORE_SEARCH. Он напоминает частный HTN-метод, но не является общим HTN.
- agent/CompositePlanner.kt: first non-NoPlan, Unresolved прекращает поиск; превращение Unresolved в NoPlan может привести к ненужному внешнему раскрытию. Не допускать такого при интеграции нового планировщика.
- agent/AgentExecutor.kt: prepare проверяет план/согласие/разрешение аргументов, формирует checkpoint; perform сопоставляет trace/step, вызывает ToolExecutor; вызов в отдельном scope; timeout возвращает HandedOff и блокирует продолжение, но не прекращает гарантированно уже начатый внешний эффект.
- ai/bridge/BridgeModelPlanner.kt и BridgeValidator.kt: мост предложений; в A4′ модельный путь единственный, отдельный от CompositePlanner. Не создавать второй обходной модельный путь.
- domain/build.gradle.kts: commonMain, stdlib + coroutines, androidTarget и jvm. consumer/jvm/build.gradle.kts: единственная проектная зависимость domain; консольный harness, не полноценный ПК-продукт.
- CLAUDE.md: 22 авторских инструмента, 19 предлагаемых модели ToolId (заморожены значения, не число); выученная форма+шаблон с повторной валидацией.

## 3. Реестр AC (предварительный)
| ID | Наблюдение / основание | Риск | Предложение / адрес |
|---|---|---|---|
| AC-01 | Master Plan §6: Agentic Shell v1 является milestone, не целевой ОС | ошибочное завершение программы | ROADMAP_DELTA |
| AC-02 | B12; Android TemplatePlanner и JVM FilePlanner различны | общий механизм без общей семантики | SEMANTIC_CORE |
| AC-03 | manifest §§5–9 vs BridgeModelPlanner | модель предлагает шаги вместо поиска программы | отдельный семантический срез; мост сохраняется |
| AC-04 | A4′ spec §10.1: B11 отклонён из-за отсутствия HTN, B12 из-за ручной разметки | взаимная отсрочка | объединить в AC1, ограниченный каталог |
| AC-05 | ontology v0.1: A1/A6 не имеют проверок, A2/A7 частично | онтология не контракт | формальная модель, не автоматически новый DOC-* |
| AC-06 | ToolDescriptor, ExecutionPlan | семантика эффекта недостаточна для синтеза | отдельный versioned semantic contract |
| AC-07 | A2 spec §§4–8 требует reduced-only, Master Plan §3.4 локальную широкую проекцию | скрытое расширение доступа | локальный vault, минимальная политика, проекции |
| AC-08 | A3 spec 2026-07 не учитывает поздний learned-plan cache | раздробленное знание | A3 facade + процедурная память |
| AC-09 | CLAUDE.md Known debt, AgentExecutor.perform | timeout ≠ прекращение действия; TOCTOU; эффект неизвестен | разрешение на dispatch, lease/epoch, состояние uncertain, reconciliation |
| AC-10 | CLAUDE.md: D1/D3/D8 и source-set guard, JVM symlink/TOCTOU, RoomColumnNames handwritten | неполное покрытие границы | threat model, независимые проверяемые тесты |
| AC-11 | CLAUDE.md: orphan Running, забытые строки SQLite, trace gap, backup/retention | ложная история/утечка/возобновление | A3/A5/A6; отдельно оценить удаление физическое/логическое |
| AC-12 | A6 spec §4 допускает отдельную override policy для DANGEROUS; manifest §13 и DOC-HMA-5 требуют неотменяемый gate | конфликт будущих полномочий | явный запрет override обязательных gates |
| AC-13 | manifest §15 vs DS §§9/14/18, прямо отмечено в improvements-review | динамическая поверхность может нарушить дизайн/доступность | отдельное решение DS, после безопасного engine |
| AC-14 | B13 модельная запись исключена из выдачи; A3 новый потребитель | обучение может стать скрытым повышением прав | отдельный write gate; предложение ≠ утверждённый факт |
| AC-15 | B16 local inference и Master Plan §3.4 | без локальной интерпретации ограничена персонализация | отдельный ADR, benchmark, без второго исполнительного пути |

AC-01 — интерпретация стратегического разрыва, не дефект Master Plan. A4′ не должен ретроспективно считаться незакрытым лишь из-за новых требований. AC-09–11 — часть известных долгов, не новые доказанные уязвимости. Нужны минимальные воспроизводимые контрпримеры для каждого блокирующего утверждения.

## 4. Реестр отложенного
B11: логика как данные, закрытые формы, EDN/авторство вне сборки. B12: capability indirection; способность не выводима из одной сигнатуры. Вместе назначены A4′, затем обоснованно отклонены. Их исходные причины не снимаются декларацией о новой цели: AC1 обязан предъявить потребителя.
B13: исключение launcher_memory из model offering; триггер пересмотра A3.
B16: локальный inference, отдельный блок; не заимствовать целиком агентный цикл ADK.
HTN/synthesis: A4′ §11 «ниже моста»; рецензия E/G признаёт нехватку эффектов; ArgSort отдельно введён в фазе 3b, что не решает семантику эффектов.
Clojure: не в commonMain; отказ от runtime не эквивалентен невозможности на ART/JVM; возможен инструмент авторства вне сборки.
S-expressions: отсутствие потребителя; не строить язык без вертикального среза.
Остальные B1–B17, предложения A–G и исторические ADR требуют полного mapping в следующем аудите; не объявлять их закрытыми автоматически.
