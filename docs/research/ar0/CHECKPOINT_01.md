# AR0.1 — source-first checkpoint 01

Baseline 7afb441fa9c639243bb73154d8ca52972ea2bbfb. Inventory: 935 files (excluding Markdown and docs/ai-context trees); 12 code-only passes, 923 pending. No compilation, device run or tests executed. All statuses preliminary.

| Evidence | Observed in code | Reuse question (not decision) |
|---|---|---|
| agent/AgentGoal.kt | AgentSessionId is an inline string ID; goal is text + sealed AppNotInstalled/Free shape. | A session identifier is not durable agent identity. Can goal interpretation be separated from launcher-specific shape? |
| agent/AgentSession.kt | Explicit states and terminal predicate, cursor, observations/consents keyed by step index, trace; default 8 steps / 2 consecutive failures / 10s step timeout; replan only if paused, not undo, no in-flight call, no Effected/HandedOff. | Valuable bounded state machine; no evidence here of scheduler, multiple concurrent agents or durable authority identity. |
| tool/ToolInvocation.kt | Literal and earlier-step refs; concrete arguments and outputs are string maps; observed facts APP_NOT_INSTALLED/APP_AMBIGUOUS; outcomes Effected/Observed/HandedOff/Failed. | Useful separation of proposed and resolved calls and outcomes. Expressiveness and domain-neutral semantics require independent assessment. |
| tool/ToolRegistry.kt; ToolExecutor.kt | Small enumeration/lookup and suspend invocation ports. | Candidate host adapter boundary; alone not proof of authorization or mediation. |
| trace/TraceEvent.kt | Typed events for plan, step, consent, invocation, observation, session; event list. | Candidate operational evidence; event type does not establish durable or physically accurate history. |
| action/ConsentPolicy.kt | requiresConsent compares risk against first enum entry. | Central risk predicate; verify ordering and complete call coverage; not full rights model. |
| ai/GenerativeAiEngine.kt; ai/bridge/ModelPlanning.kt | Streaming generation port separate from model planning. PrincipalId.USER constant; proposed step carries tool, args, origins, risk/effect, references. | Provider seam and provenance valuable; principal label is not authentication. Model output is step proposal rather than formal intent specification. |
| ai/OutboundContextPolicy.kt | Four allowed categories plus lexical guard terms and field-name sets. | Useful explicit egress policy declaration; actual network and guard paths must be traced. |
| memory/plan/LearnedPlanStore.kt | CRUD and observable learned plan interface indexed by CommandForm. | Candidate procedural memory, not general knowledge representation or learning proof. |
| sort/ArgSort.kt | Named APP/DURATION/CLOCK_TIME/URL/FILE sorts; only time/duration in READ_ON_DEVICE. | Semantic resolution seam, not general type/effect calculus. |

Initial principle of investigation: distinguish implemented process, interpretation, tool transport, policy, memory and host from claims of intelligence, isolation or portability. Do not design replacement now. Next: complete domain agent/tool/action/sort/trace packages; then AI routing/bridge, memory, rest of domain and tests; trace Android/JVM implementations and their composition roots. Source register pins all candidate files. Read comments and tests before dispositions; prior-session partial source observations may be reused with explicit revalidation.
