# SidrOS AC0 — граница исполнения: evidence ledger

Source baseline a6f74be5e449d9d0b4f47a63adb7ae6af7663a54. Статический анализ, не тестирование Kotlin. Путь D = domain/src/commonMain/kotlin/com/sidr/launcher/domain/. Путь J = consumer/jvm/src/main/kotlin/com/sidr/launcher/consumer/jvm/.

## 1. Сопоставление с моделью
| Evidence ID | Адрес | Что установлено | Что не следует |
|---|---|---|---|
| KE01 | D/agent/AgentSessionStore.kt | active() единственной сессии; conditional consent write; terminal deleted | multi-agent isolation, durable audit |
| KE02 | D/agent/RunAgentSessionUseCase.kt run/persist | save prepared до perform; save failure прекращает исполнение; terminal row удаляется | durability при power loss, exactly-once |
| KE03 | D/agent/AgentExecutor.kt prepare/perform | prepare валидирует, checkpoint, resolve; perform проверяет Running, matching step/id, resolve, затем invoke; нет явного повторного checkpointFor в perform | atomic admission при изменении authority/registry, полноценная актуализация pre |
| KE04 | D/agent/AgentExecutor.kt checkpointFor/effectiveRisk | max(plan.risk, current risk), четыре причины; consent записан bool по index | согласие связано с canonical concrete args и binding revision |
| KE05 | D/tool/ToolFederation.kt snapshot/registry/executor | registry.find и invoke получают отдельные snapshots; first adapter wins; отсутствие tool на dispatch даёт Failed | неизменность binding между prepare/perform при одинаковом id |
| KE06 | D/tool/InvocationValidator.kt validate/resolve | shape, declared args, previous references, required nonblank, all ArgType=STRING; resolve returns concrete strings | logical pre/post checking; sort/effect equivalence, authoritative output |
| KE07 | D/tool/ToolInvocation.kt ResolvedInvocation | публичный data class, комментарий «only constructor» описывает дисциплину вызова | type-level unforgeability; constructor private |
| KE08 | D/tool/ToolInvocation.kt ToolResult; D/agent/AgentExecutor.kt timeout | HandedOff честно отделяет неизвестное; timeout останавливает ожидание, не обязательно вызов | отсутствие эффекта, отмена, строгое завершение host call |
| KE09 | D/agent/ResumeAgentSessionUseCase.kt resume; AgentSession.kt replansOnResume | при in-flight continuation принято возобновление один раз (DOC-HMA-1), отдельные ветки remainder/card | no duplicate external effect без идемпотентности хоста; новые правила требуют owner ADR |
| KE10 | D/agent/CancelAgentSessionUseCase.kt | cancel(id)=store.delete(id) | сериализованный global cancellation всех конкурентных workers |
| KE11 | D/agent/ResolveConsentUseCase.kt resolve | conditional write then active() then run; read-after-write | атомарность всей цепочки при одновременной смене сессии; нужна проверка consumer serialization |
| KE12 | app/src/test/java/com/sidr/launcher/agent/ToolExecutorCallSiteGuardTest.kt и ToolWorkerCallSiteGuardTest.kt | текстовые проверки literal receiver + holder set + enumerated roots; сами KDoc описывают blind spots и отсутствие проверки позиции вызова относительно checkpoint | доказательство complete mediation всех compiled code paths |
| KE13 | J/tool/SandboxToolWorker.kt findFile/contained/renameFile | first filename match, raw path output, path-based check, явный TOCTOU limit; workspace_info/read-like lookup возвращают Effected | unique resource resolution, opaque handles, confinement hostile concurrent FS, строгая классификация эффекта |
| KE14 | data/repository/.../agent/SystemIntentToolSource.kt; Tier0IntentToolSource.kt | Android tools ориентированы на app/intent/навигацию; EXTERNAL не обязательно network; SET_TIMER на Samsung реально стартовал таймер при UI | семантика эффекта по одному флагу, parity с filesystem tools |
| KE15 | D/agent/AgentSession.kt staleness KDoc | часть resumed deterministic/undo/in-flight использует прежние observations; A0 case APP_NOT_INSTALLED | свежесть knowledge при каждом admission |

KE03–KE05, KE11 — потенциальные контрмодели будущей конкурентной архитектуры; достижимость в текущем production Android/JVM графе не доказана. Guard debt и TOCTOU явно документированы; не объявлять новые CVE. Сохранить текущие DoD до согласованного change-control.

## 2. Приоритет рисков для A6
R1 (P0): ticket after revoke/change binding; требует linearizable admission, не простой дополнительный if.
R2 (P0): crash/unknown outcome и повтор неидемпотентного действия; конфликт нового safety goal с действующим DOC-HMA-1, требуется адресованный ADR. 
R3 (P0): расширение среды открывает новые способы вызова и egress; text guards не являются security reference monitor.
R4 (P0): composition reads/writes over resources, confused deputy, data egress through tool arguments; необходимы scope and information flow labels.
R5 (P1): concurrent sessions/consent races, stale observations, scheduler fairness/quotas; сначала single-process semantics and proof, затем concurrency.
R6 (P1): memory write/cache replay and deletion; A3 cannot grant authority.
R7 (P1): retention conflicts with crash recovery/audit; distinguish active operational record from optional history.

## 3. Модельный эксперимент M0
Исполнено в JavaScript в исследовательской сессии (не production, не Rocq, не Android).
Начало: grant active, epoch 0, bindingRevision 0. Четыре события prepare, revoke, rebind, admit; все перестановки с prepare < admit (12). prepare выдаёт ticket только при active grant, сохраняя epoch и revision. revoke деактивирует и увеличивает epoch. rebind увеличивает revision.
Baseline admission: ticket exists. Guarded admission: ticket exists AND active AND epoch/revision match. Нарушение: admission при inactive или несовпадающем ticket.
| Model | Schedules | Admissions | Violations |
|---|---:|---:|---:|
| Baseline | 12 | 8 | 5 |
| Guarded | 12 | 3 | 0 |

Пять контрпорядков baseline:
- prepare → revoke → rebind → admit
- prepare → revoke → admit → rebind
- prepare → rebind → revoke → admit
- prepare → rebind → admit → revoke
- rebind → prepare → revoke → admit

Reproduction pseudocode: for each permutation with prepare before admit, simulate the four state updates above and increment counters for each admission. One initial state, one grant, one rebind, one attempt, no host delays. Здесь admit — атомарное событие абстрактной машины. Это не проверка достижимости в Kotlin, не статистика уязвимостей и не доказательство полной модели. Наличие 3 успешных admissions исключает тривиальное «отказать всем» в этой маленькой модели.
