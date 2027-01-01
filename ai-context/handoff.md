# Передача дел

> Следующий шаг, с чего его начать, открытые вопросы. Переписывает закрывающая сессия; не длиннее экрана. Что принято и каким
> гейтом — [`current-status.md`](current-status.md). Прежние передачи — история git этого файла и `docs-archive-2026-12-30`.

## Дальше (на 2027-01-01): код среза 1 темы A2 / A3 — прочитать в чате

Ветка `a2-a3-context`, класс В. Обе пробы сделаны, ADR до кода написан. Кода Sidr нет.

1. **Список поведения принят 2027-01-01** — [спека](../docs/specs/2026-12-31-agent-context-memory-design.md), §6, срез 1. Переспрашивать не нужно. Отправка по просьбе —
   срез 2, сразу следом.
2. **Начать с кода.** Решения — [ADR](../docs/adr/2027-01-01-app-screen-by-written-path.md), слова — [`GLOSSARY.md`](../GLOSSARY.md). Схема базы станет 8: до установки — копия базы.
   Не влезает в сессию — делить: сначала заход и карточка, потом люди и настройки.

**С чего начать читать:** `ToolLevel.kt`, `ToolDescriptor.kt`, `AgentSession.kt` (`RuntimeBudget`), `BridgeOffering.kt` в `:domain`; `Tier0IntentToolSource.kt` и
`Tier0IntentToolWorker.kt` как образец источника, `AuthoredToolDescriptions.kt`, `CatalogArgumentSorts.kt`, `AppSortResolver.kt`, `SidrDatabase.kt` в `:data:repository`;
`BridgeProvidesModule.kt` в `:app`.

**Приложение-проба экрана** — `~/.cache/sidr-notif-probe`, на телефоне `com.sidr.notifprobe` («Sidr: проба»); код пути — `ProbeScreen.kt`. Сборка — `./gradlew -p` с JDK 17,
журнал без имён и текстов — `adb shell run-as com.sidr.notifprobe cat files/probe.log`. Что она узнала для кода:

- WhatsApp: `entry`, `send`, `message_text`, `fab` (новый чат), `conversation_contact_name`, `conversation_contact_status`; `status` есть только у своих сообщений;
  подсказка пустого поля приходит как текст, без `isShowingHintText`. Строка списка бывает номером, а заголовок именем; «(Вы)» — в строке под заголовком.
- Плюс: id нет; строка чата не `isClickable`, нужен `dispatchGesture`, а «Отправить» отвечает на `ACTION_CLICK`; сразу после открытия список сообщений
  бывает пуст — ждать.
- Шаг движка живёт 10 с, вся проба шла до 26 — путь делится на шаги.

**К срезу 5:** проба модели — `~/.cache/sidr-lm-probe` (`com.sidr.lmprobe`), файлы моделей и проверка русского `quality.py` — `~/.cache/sidr-local-model`. Итог — спека, §3 и §5.
Gemma 4 E2B владелец оставил на телефоне: `/data/local/tmp/llm`, не удалять. Приложения-пробы с телефона удаляет он.

## За владельцем на GitHub

Удалить две последние слитые или ненужные ветки: `add-claude-github-actions-1789244688246`, `fix-coarse-location`. `SidrOS` остаётся.

## Спросить владельца

- **CodeGraph:** индекса нет (`.codegraph/` пуст). Из `CLAUDE.md` проекта поиск через него убран; владелец хочет сперва обсудить пользу.
- **Тринадцать вопросов хвоста A4′** — журнал, ADR «2026-12-28 — Хвост приёмки A4′…», раздел «Вопросы владельцу».
- **Старые:** вопрос 2 ADR чистки (2026-12-24); N3 (откат поверх ручной правки алиаса); обезличивание текста запуска в
  `intent_match`; `secure_delete`; R14-38 (отказ удалить себя — после согласия; решено перенести, не построено); E6-R2, E6-R3; решения
  фазы 4 B-5, B-7, B-11 (журнал, ADR «2026-11-21 — Этап 6 (A4′)…», «Остаточные ограничения»).

## На этой машине

**Компьютеров два.** Sidr на телефоне собран и подписан на том, где шла тема чата; продолжаем там. На втором (`/srv/projects/Sidr-launcher`) нет
JDK 17, папок `~/.cache/sidr-*`, а ключ подписи другой: его сборка поверх не встанет.

Телефон, база и копии — [`docs/agents/phone.md`](../docs/agents/phone.md). Исходники верификатора анклава —
`~/.cache/sidr-tinfoil-go-src-0.18.1`, приложение-проба — `~/.cache/sidr-tinfoil-probe`.
