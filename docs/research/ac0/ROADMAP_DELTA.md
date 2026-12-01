# AC0 — предложение изменения дорожной карты

DRAFT. Не изменяет Master Plan и не объявляет freeze.

## 1. Последовательность и гейты
0. Завершить независимую проверку хвоста A4′ и текущих ограничений. Отдельно AC0 source audit: все B1–B17, полный актуальный ADR mapping, module/port inventory, threat model. Не начинать production до решения владельца.
1. AC0 freeze кандидата целевой архитектуры: согласованы scope, семантические абстракции, неизменяемые инварианты, владельцы долгов, experimental design. Сначала независимая экспертиза.
2. AC1: B11+B12 в вертикальном срезе, минимальный checker, эффект-контракты, parity Android/JVM. Сохранить критерий 10; предложить дополнительно semantic parity criterion 11, не изменяя прежний.
3. A2: observations, freshness и policy projections. Реализовать только источники, которые читает реальный planner/сценарий; расширение по потребителю. Контекст и память — разные порты.
4. A3: memory facade над AliasStore, ResolutionPreferenceStore, LearnedPlanStore; facts/preferences/procedures отделить от нормативного grant store. Provenance, revocation/invalidation, write gate B13, delete-to-relearn; никаких скрытых фактов. Полноценный knowledge graph/logic store — только при доказанном потребителе.
5. A5: минимальный runtime trace для контроля, отдельно opt-in user Activity и отдельно opt-in telemetry. Согласовать политику восстановления, redaction, retention, unknown outcome; схема event versions и correlation IDs. Не обещать tamper-proof журнал или физическое удаление без модели угроз.
6. A6: identity, delegated scope, expiration, revocation epoch, bounded scheduler, quiet hours, cancellation/reconciliation; обязательный consent gate не отменяется grant. Один реальный автоматизированный сценарий; никакой скрытой accessibility. Отдельно измерить crash/race и полномочия хоста.
7. K1: выделение Agent Kernel и versioned protocol (не новая реализация всех модулей), демонстрация IPC и failure isolation. I1: расширение HTN/synthesis/logic/learning/local model по измеренным сценариям. B16 может идти параллельно с A2/A3 за ADR, сохраняя localOnlyMode semantics и один исполнитель.
8. OS1: системные службы на Linux и AOSP, без привилегий по умолчанию. OS2: собственный дистрибутив после acceptance matrix и security review. OS3: распределённые субъекты/агенты, только после формальной модели делегирования между доменами.
Нумерация AC1/K1/I1/OS1–3 предложена, не принята. A0–A6 остаются milestone Agentic Shell v1; не объявлять их конечной целью. Контракты ядра определяются до A2, а выделение сервиса не блокирует AC1.

## 2. Требования для принятия A2/A3/A5/A6
| Block | Контракт | Gate |
|---|---|---|
| A2 | typed observations + separate protected source, local projection, egress projection | sentinel на каждом поле/назначении, permission/failure isolation, unknown/stale distinction |
| A3 | unified semantic facade; provenance, write gates, cache validity | user inspect/delete, no privilege elevation, invalidation under version/permission change |
| A5 | events vs audit vs user history vs telemetry | trace/outcome correlation, privacy and retention, recovery not forged, no auto-upload |
| A6 | grant/lease/principal/agent/budget | revocation before dispatch blocks; irreversible action confirmation; restart/race tests; no hidden egress |
Каждый блок получает конкретный use case на двух потребителях там, где контракт portable; device tests для platform-specific effects. Отдельные профили, а не одинаковые тесты для разных API.

## 3. Платформенная стратегия
Android app остаётся первым продуктом. Linux (например, Fedora) — кандидат независимого desktop consumer: user daemon, ограниченный IPC, xdg-desktop-portal/D-Bus где применимо, sandboxed workers. Не предполагать, что все desktop environments предоставят одинаковые эффекты. AOSP: отдельно исследовать app/service, privileged app, system service; привилегии минимальные, SELinux enforcing, privapp permission allowlist, IPC caller verification. LineageOS — кандидат ROM на поддерживаемом устройстве, не обещание поддержки произвольного телефона. Ubuntu Touch — отдельный feasibility track; не заменять Android-путь без измерения compatibility. Windows/macOS — host adapter в будущем, не обязательные первые consumers.
Рекомендуемый порядок Linux user service прежде глубокого AOSP fork; параллельный AOSP feasibility только без production changes. Критерии выбора: поддержка устройства, права и модели безопасности, OTA/signing/update, стоимость сопровождения, recovery, доступность приложений, сеть, энергопотребление, portability evidence.
AOSP не гарантирует Google Play/GMS: отдельно лицензии/сертификация, device blobs, unlock/boot chain, OTA, совместимость и юридическая проверка. Никакой установки/прошивки на устройство в AC0.
Официальные источники: https://source.android.com/docs/security/features/selinux ; https://source.android.com/docs/core/permissions/perms-allowlist ; https://flatpak.github.io/xdg-desktop-portal/docs/system-integration.html . Это общая архитектурная опора; актуальные устройства и версии не проверялись.
