package com.sidr.launcher.data.repository.db

/**
 * All Room column **and table** names across every entity in [SidrDatabase].
 *
 * Used exclusively by the privacy guard test to assert that no persisted identifier carries a
 * forbidden term (table names included) — mirroring the
 * DataStore key guard in [PreferencesKeys.ALL_KEY_NAMES]. Structural table-metadata
 * names (e.g. "id") are included so the guard covers the full persisted schema surface.
 *
 * Table names are part of the persisted surface, not "structural identifiers" (a careless table like
 * `voice_history` is just as much a leak signal as a column), so [TABLE_NAMES] is guarded alongside [ALL].
 *
 * [RESOLUTION_PREFERENCES] + [BY_TABLE] + [APPROVED_SENSITIVE_COLUMNS]:
 * `resolution_preferences.query` collides with the forbidden term `"query"`, but per the S2-1
 * spec (§7) that column stores **normalized slot metadata only** (e.g. `"telegram"`, not the raw
 * user command), is local-only, user-visible & deletable, and is never sent to cloud AI/LLM. The
 * column name is kept and a narrow, table+column-scoped exemption is granted (by the owner)
 * rather than relaxing the guard globally (see [APPROVED_SENSITIVE_COLUMNS]).
 *
 * [ALIASES]: alias phrases and target packages are local-sensitive explicit
 * memory, but their column names do not collide with the forbidden term inventory, so no scoped
 * exemption is needed.
 *
 * [AGENT_SESSION], [AGENT_PLAN_STEP] and [AGENT_TRACE_EVENT] carry the most command-shaped data in the database — `agent_session.goal_text` is the raw command —
 * but they are a **recovery record, not a journal**: any terminal state deletes the session and the
 * two child tables follow by cascade, so at rest all three are empty (A0 spec §7). The shape's argument
 * is `goal_shape_arg`: `query` is a forbidden term below, so a column named `goal_query` would
 * have needed a second entry in [APPROVED_SENSITIVE_COLUMNS]. The agent tables therefore need **no** entry —
 * the S2-1 exemption is the only one in the database, and it is owner-granted.
 *
 * [LEARNED_PLANS] (schema v5), unlike the agent tables, is **kept at
 * rest** — it is the learned-plan cache, local-only, user-visible and deletable (spec §8, `DOC-AML-5`). It holds
 * no package, but it **does hold command text**: `form` is the command's folded words with each value the user
 * said replaced by `…`, so a form with no slot is the whole folded command, and `template_json` keeps the
 * model's own constants — a search query among them. Unlike `agent_session.goal_text`, those rows stay after
 * the session ends (until forgotten or evicted, cap 200). Its columns collide with no forbidden term — `form`
 * passes the column-name scan — so this block adds **no** entry to [APPROVED_SENSITIVE_COLUMNS]; the honesty
 * is here, beside the `resolution_preferences.query` precedent, not in the scan.
 *
 * [CHAT] and [CHAT_TURN] (schema v6) **are the text of conversations**: every question the user asked the assistant and every
 * reply, whole, kept until the user deletes the chat (owner, 2026-12-27, ADR). No name here says «conversation» or «message»,
 * so the scan passes them — the scan does not know what they hold; this line does. One chat's turns go to the AI provider
 * when that chat is continued, and never another's.
 *
 * [CHAT_FACT] and [CHAT_SETUP] (schema v7) are the user's own words too: the facts they asked the assistant to remember, and their
 * instructions for every chat, kept until the user deletes them. The instructions go to the AI provider with **every** question
 * asked in a chat, and so do the facts while `memory_on`.
 */
internal object RoomColumnNames {

    /** [com.sidr.launcher.data.repository.db.entity.AppUsageEntity] — table: app_usage */
    val APP_USAGE: Set<String> = setOf(
        "package_name",
        "last_used_epoch_ms",
        "launch_count",
    )

    /** [com.sidr.launcher.data.repository.db.entity.SuggestionRankingEntity] — table: suggestion_ranking */
    val SUGGESTION_RANKING: Set<String> = setOf(
        "action_id",
        "label",
        "score",
        "last_updated_epoch_ms",
    )

    /** [com.sidr.launcher.data.repository.db.entity.IntentMatchEntity] — table: intent_match */
    val INTENT_MATCH: Set<String> = setOf(
        "id",
        "normalized_text",
        "match_type",
        "confidence",
        "timestamp_epoch_ms",
    )

    /**
     * [com.sidr.launcher.data.repository.db.entity.ResolutionPreferenceEntity] — table:
     * resolution_preferences.
     *
     * `query` here is normalized slot text extracted from a command (e.g. `"telegram"`), never
     * the raw user command string; see [APPROVED_SENSITIVE_COLUMNS] for the scoped guard
     * exemption this requires.
     */
    val RESOLUTION_PREFERENCES: Set<String> = setOf(
        "action_id",
        "query",
        "context_key",
        "preferred_target_type",
        "preferred_target_value",
        "streak",
        "total_choices",
        "last_chosen_at",
        "learned_in_fingerprint",
    )

    /** [com.sidr.launcher.data.repository.db.entity.AliasEntity] — table: aliases. */
    val ALIASES: Set<String> = setOf(
        "phrase",
        "target_type",
        "target_package",
        "created_at",
    )

    /**
     * [com.sidr.launcher.data.repository.db.entity.AgentSessionEntity] — table: agent_session
     * (agentic track A0).
     *
     * `goal_shape_arg` holds the single argument of `goal_shape` — for `AppNotInstalled`, the app name
     * the command named; for `Free`, the raw command text itself, so this column and
     * `goal_text` hold the same string on a free-text session. Named that way so no scoped exemption is
     * needed; do not rename it to anything containing a forbidden term. Both columns hold raw command
     * text and both are deleted with the session on any terminal state — the duplication widens no
     * retention surface, and `AgentAtRestGuardTest` covers the row, not one column of it.
     */
    val AGENT_SESSION: Set<String> = setOf(
        "id",
        "goal_text",
        "goal_shape",
        "goal_shape_arg",
        "state",
        "cursor",
        "created_at",
    )

    /** [com.sidr.launcher.data.repository.db.entity.AgentPlanStepEntity] — table: agent_plan_step. */
    val AGENT_PLAN_STEP: Set<String> = setOf(
        "session_id",
        "step_index",
        "tool_id",
        "args_json",
        "risk",
        "precondition_fact",
        "rationale",
        "observation_type",
        "observation_fact",
        "observation_output_json",
        "consent",
    )

    /** [com.sidr.launcher.data.repository.db.entity.AgentTraceEventEntity] — table: agent_trace_event. */
    val AGENT_TRACE_EVENT: Set<String> = setOf(
        "session_id",
        "seq",
        "type",
        "step_index",
        "detail",
        "at",
    )

    /**
     * [com.sidr.launcher.data.repository.db.entity.LearnedPlanEntity] — table: learned_plans (schema v5). The form is `form`, never a `query`: the name keeps the scan's full denylist on this table.
     */
    val LEARNED_PLANS: Set<String> = setOf(
        "form",
        "template_json",
        "streak",
        "confirmations",
        "confirmed_at",
    )

    /** [com.sidr.launcher.data.repository.db.entity.ChatEntity] — table: chat (schema v6); `title` begins the first question. */
    val CHAT: Set<String> = setOf("id", "title", "updated_at")

    /** [com.sidr.launcher.data.repository.db.entity.ChatTurnEntity] — table: chat_turn (schema v6); `text` is the turn, whole. */
    val CHAT_TURN: Set<String> = setOf("id", "chat_id", "role", "text", "state")

    /** [com.sidr.launcher.data.repository.db.entity.ChatFactEntity] — table: chat_fact (schema v7); `text` is the fact, whole. */
    val CHAT_FACT: Set<String> = setOf("id", "text")

    /** [com.sidr.launcher.data.repository.db.entity.ChatSetupEntity] — table: chat_setup (schema v7), one row. */
    val CHAT_SETUP: Set<String> = setOf("id", "memory_on", "instructions")

    val ALL: Set<String> = APP_USAGE + SUGGESTION_RANKING + INTENT_MATCH + RESOLUTION_PREFERENCES +
        ALIASES + AGENT_SESSION + AGENT_PLAN_STEP + AGENT_TRACE_EVENT + LEARNED_PLANS + CHAT + CHAT_TURN +
        CHAT_FACT + CHAT_SETUP

    /**
     * Every `@Entity(tableName = ...)` in [SidrDatabase]. Kept in sync by hand with the entity
     * annotations; the migration golden-schema check (androidTest) is the structural backstop.
     */
    val TABLE_NAMES: Set<String> = setOf(
        "app_usage",              // AppUsageEntity
        "suggestion_ranking",     // SuggestionRankingEntity
        "intent_match",           // IntentMatchEntity
        "resolution_preferences", // ResolutionPreferenceEntity
        "aliases",                // AliasEntity
        "agent_session",          // AgentSessionEntity
        "agent_plan_step",        // AgentPlanStepEntity
        "agent_trace_event",      // AgentTraceEventEntity
        "learned_plans",          // LearnedPlanEntity
        "chat",                   // ChatEntity
        "chat_turn",              // ChatTurnEntity
        "chat_fact",              // ChatFactEntity
        "chat_setup",             // ChatSetupEntity
    )

    /**
     * Table -> its column set, for the guard's table-aware scan. Lets the guard resolve
     * each column's fully-qualified `table.column` name so [APPROVED_SENSITIVE_COLUMNS] can be
     * scoped to a specific table's column rather than a bare column-name allow-list (which would
     * silently exempt e.g. a hypothetical `other_table.query` too).
     */
    val BY_TABLE: Map<String, Set<String>> = mapOf(
        "app_usage" to APP_USAGE,
        "suggestion_ranking" to SUGGESTION_RANKING,
        "intent_match" to INTENT_MATCH,
        "resolution_preferences" to RESOLUTION_PREFERENCES,
        "aliases" to ALIASES,
        "agent_session" to AGENT_SESSION,
        "agent_plan_step" to AGENT_PLAN_STEP,
        "agent_trace_event" to AGENT_TRACE_EVENT,
        "learned_plans" to LEARNED_PLANS,
        "chat" to CHAT,
        "chat_turn" to CHAT_TURN,
        "chat_fact" to CHAT_FACT,
        "chat_setup" to CHAT_SETUP,
    )

    /**
     * Narrow, documented exemptions from the forbidden-term scan, keyed by fully-qualified
     * `table.column`. **Not** a bare column-name allow-list — a column is only skipped if its
     * exact `table.column` string is present here, so an unrelated table's same-named column
     * (e.g. `other_table.query`) is still flagged.
     *
     * `resolution_preferences.query`: stores **normalized slot metadata only** (not the raw user
     * command), is local-only, user-visible & deletable via the store, and is never sent
     * to cloud AI/LLM (S2-1 spec §7). The column name is kept as-is (matches the domain model);
     * the guard is narrowed instead of relaxed globally.
     */
    val APPROVED_SENSITIVE_COLUMNS: Set<String> = setOf(
        "resolution_preferences.query",
    )
}
