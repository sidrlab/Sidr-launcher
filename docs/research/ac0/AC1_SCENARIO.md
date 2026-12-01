# SidrOS AC0 — первый семантический вертикальный сценарий

Кандидат, не разрешение на реализацию. Source baseline a6f74be5e449d9d0b4f47a63adb7ae6af7663a54.

## 1. Почему не просто переиспользовать существующие tools
Android SystemIntentToolSource предоставляет launch_app, play_store_search, web_search, open_url; Tier0IntentToolSource — system intents; JVM SandboxToolSource — workspace_info, find_file, delete_file, rename_file. Эти наборы не демонстрируют общий прикладной смысл. Не объявлять open_app и find_file эквивалентными. Android open_url и JVM lookup также не эквивалентны. Старое find_file возвращает первый match и raw absolute path; не выдавать это за безопасную уникальную идентификацию ресурса.

## 2. Предлагаемая задача
Пользователь: «Проверь целостность документа исследования с идентификатором X по эталонному SHA-256».
Использовать явным образом импортированный тестовый исследовательский ресурс и manifest ожидаемого хеша, из локального user-approved resource store. Это реальный полезный offline workflow; не требовать доступа к произвольной FS, Android storage permissions или облаку. Android app-private store, JVM выделенный sandbox. Для первой версии ресурс immutable/versioned, синтетический fixture; нельзя смешивать неизменяемые bytes и живой произвольно меняемый path.
Новый общий abstract domain, не расширение перечня старых frozen ToolId. Два минимальных adapter ports/wrappers после approval; JVM existing sandbox code служит основой, но не переиспользовать небезопасную семантику поиска. Если выбор потребителя не подтвердится устройством или экспертизой, AC1 возвращается в design.

## 3. Способности
resolve-resource(id, version) → handle (opaque, local, scoped to principal/store/version); outcomes Unique | Missing | Ambiguous | Denied. Stable handle не равен pathname; при отсутствии Unique subsequent digest не допускается.
digest-resource(handle) → SHA256(bytes); pre valid handle, read grant, same immutable revision, bounded size. Outcome KnownDigest | Failed | Unknown; никакого write/network. Footprint read logical resource + operational trace, не содержимое иных ресурсов.
Pure check (digest, expected) → Match/Mismatch. Это проверка bytes относительно конкретного эталона, не authenticity источника и не доказательство смысловой истинности документа. Эталон user-selected trusted input; нельзя сгенерировать моделью. Если manifest сам недостоверен, Match не подтверждает оригинальность. 
Observation evidence фиксирует resource id/version/digest provenance; no raw path/content in cloud, no automatic retention of raw values.
 
## 4. Декларативная программа
Canonical AST proposed, surface syntax illustrative:
```lisp
(task verify-research-resource
  (input resource-id version expected-sha256)
  (let r (invoke resolve-resource resource-id version))
  (let d (invoke digest-resource r.handle))
  (return (equal? d expected-sha256)))
```
HTN method verify-resource decomposes into resolve, digest, compare. Для первого среза это один декларативный method, не полноценный synthesis benchmark. Чтобы B11 не был переименованным hardcoded template, композитор читает versioned method data, а новые совместимые методы/способности добавляются без правки planner source. Независимый checker проверяет actual output sort/ref, scope and effects. Отдельный тест bounded search: несколько допустимых методов/fixtures, недостаточная глубина returns NoPlanWithinBounds. Не объявлять общий HTN/synthesis реализованным по одной композиции.

## 5. Совместимость с существующим runtime
ExecutionPlan поддерживает concrete ToolId, ordered steps, string refs, PreviousStepObserved enum frozen. Для AC1 результат resolve должен либо предоставить однозначный usable scoped handle, либо остановить зависимый binding (не использовать arbitrary ObservedFact variants). Pure comparison — final typed result projection, не скрытый эффект в worker. Нужна отдельная спецификация compatibility mapping outcomes: existing Effected/Failed/HandedOff не кодируют полностью Missing/Ambiguous/Denied; не маркировать read as write. Варианты: versioned result metadata рядом с существующим trace или расширенный semantic IR за новым ADR. Выбор после точного разбора stores/consumers. Preserve old frozen contract, no second execution path. 
Digest computation bounded by approved bytes and time, не выполнять в UI thread. Atomic resource version guarantee/immutability is precondition to T02. No external network. Use synthetic fixtures only.
 
## 6. Acceptance matrix
| Case | Expected on Android and JVM |
|---|---|
| same bytes, matching expected digest | Match, two admitted calls + evidence, identical abstract result |
| same bytes, wrong digest | Mismatch (not runtime failure) |
| missing/ambiguous resource | no digest dispatch, explicit refusal/clarify |
| revoked read grant before admission | Denied, no new effect |
| invalid handle, wrong principal/revision | rejected, no read |
| incompatible binding / same type different effect | checker/admission rejects |
| resource changes | invalidate stale handle, no false Match |
| timeout/crash | unknown, no invented digest |
| malformed AST/ref/fuel exhausted | typed failure, no unauthorized call |
| model/provider disabled and offline | scenario works through deterministic path |
| added conformant alternative adapter | same abstract program, new local binding, no planner/kernel source change |
Test real devices plus JVM; identical fixture digest, explicit observed result, denied-path instrumentation and mutation. A passing unit-test mock is not device acceptance. Positive result for both consumers required; trace refinement alone admits always-fail implementation.
