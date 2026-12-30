package com.sidr.launcher.data.repository.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sidr.launcher.data.repository.db.converter.IntentMatchTypeConverter
import com.sidr.launcher.data.repository.db.dao.AgentSessionDao
import com.sidr.launcher.data.repository.db.dao.AliasDao
import com.sidr.launcher.data.repository.db.dao.AppUsageDao
import com.sidr.launcher.data.repository.db.dao.ChatDao
import com.sidr.launcher.data.repository.db.dao.ChatMemoryDao
import com.sidr.launcher.data.repository.db.dao.IntentMatchDao
import com.sidr.launcher.data.repository.db.dao.LearnedPlanDao
import com.sidr.launcher.data.repository.db.dao.ResolutionPreferenceDao
import com.sidr.launcher.data.repository.db.dao.SuggestionRankingDao
import com.sidr.launcher.data.repository.db.entity.AgentPlanStepEntity
import com.sidr.launcher.data.repository.db.entity.AgentSessionEntity
import com.sidr.launcher.data.repository.db.entity.AgentTraceEventEntity
import com.sidr.launcher.data.repository.db.entity.AliasEntity
import com.sidr.launcher.data.repository.db.entity.AppUsageEntity
import com.sidr.launcher.data.repository.db.entity.ChatEntity
import com.sidr.launcher.data.repository.db.entity.ChatFactEntity
import com.sidr.launcher.data.repository.db.entity.ChatSetupEntity
import com.sidr.launcher.data.repository.db.entity.ChatTurnEntity
import com.sidr.launcher.data.repository.db.entity.IntentMatchEntity
import com.sidr.launcher.data.repository.db.entity.LearnedPlanEntity
import com.sidr.launcher.data.repository.db.entity.ResolutionPreferenceEntity
import com.sidr.launcher.data.repository.db.entity.SuggestionRankingEntity

/**
 * Room database for the history tables (Fork 2), the `resolution_preferences`
 * table, the `aliases` table, the agentic-track A0 session tables, the
 * `learned_plans` table, the assistant's chats, and what it knows in every chat.
 *
 * - `version = 7`, `exportSchema = true` → schema JSON committed under `data/repository/schemas/`.
 *   `1.json` is the frozen historical 3-entity shape; `2.json` adds `resolution_preferences`
 *   via `Migration1To2`; `3.json` adds `aliases` via `Migration2To3`; `4.json` adds the
 *   three `agent_*` tables via `Migration3To4`; `5.json` adds `learned_plans` via
 *   `Migration4To5`, which is also proved inside the JVM gate (`Migration4To5Test`, Robolectric); `6.json` adds
 *   `chat` and `chat_turn` via `Migration5To6` (`Migration5To6Test`); `7.json` adds `chat_fact` and `chat_setup` via
 *   `Migration6To7` (`Migration6To7Test`).
 * - Recreatable learning/cache tables: `app_usage`, `suggestion_ranking`, `intent_match`. **User state, not
 *   recreatable:** `resolution_preferences`, `aliases`, `learned_plans`, the chats and `chat_fact` / `chat_setup` (visible
 *   and deletable); the three `agent_*` tables are an in-flight recovery record, empty at rest. `fallbackToDestructiveMigration`
 *   may be enabled by the DI builder (F7) **only for debug builds**; release builds get no destructive
 *   fallback, so a missing migration fails loudly instead of silently wiping data.
 * - When an entity changes: bump `version`, add a `Migration` under `db/migrations/`, commit the new
 *   golden schema, and cover it in the instrumented `MigrationTest` (and in a Robolectric
 *   `MigrationTestHelper` test the JVM gate runs — the schemas are unit-test assets too).
 */
@Database(
    entities = [
        AppUsageEntity::class,
        SuggestionRankingEntity::class,
        IntentMatchEntity::class,
        // Learned resolutions, added in schema v2 via `Migration1To2` (schemas/2.json) —
        // schemas/1.json stays frozen as the historical 3-entity v1 shape.
        ResolutionPreferenceEntity::class,
        // Explicit user-authored aliases, added in schema v3 via Migration2To3.
        AliasEntity::class,
        // Agentic track A0: the one in-flight agent session, added in schema v4 via
        // Migration3To4. Not a journal — any terminal state deletes the session and the two child
        // tables follow by cascade, so at rest all three are empty (A0 spec §7).
        AgentSessionEntity::class,
        AgentPlanStepEntity::class,
        AgentTraceEventEntity::class,
        // The learned-plan cache (spec §8), added in schema v5 via Migration4To5. User-taught
        // state kept at rest (visible and deletable, DOC-AML-5) — like `resolution_preferences` and `aliases`,
        // not a recreatable cache — so it gets a real migration, never the debug-only destructive path.
        LearnedPlanEntity::class,
        // The assistant's chats, added in schema v6 via Migration5To6. Conversation text, kept until the user deletes it.
        ChatEntity::class,
        ChatTurnEntity::class,
        // The facts the assistant has saved about the user and their instructions, added in schema v7 via Migration6To7.
        ChatFactEntity::class,
        ChatSetupEntity::class,
    ],
    version = 7,
    exportSchema = true,
)
@TypeConverters(IntentMatchTypeConverter::class)
abstract class SidrDatabase : RoomDatabase() {
    abstract fun appUsageDao(): AppUsageDao
    abstract fun suggestionRankingDao(): SuggestionRankingDao
    abstract fun intentMatchDao(): IntentMatchDao
    abstract fun resolutionPreferenceDao(): ResolutionPreferenceDao
    abstract fun aliasDao(): AliasDao
    abstract fun agentSessionDao(): AgentSessionDao
    abstract fun learnedPlanDao(): LearnedPlanDao
    abstract fun chatDao(): ChatDao
    abstract fun chatMemoryDao(): ChatMemoryDao

    companion object {
        const val DATABASE_NAME = "sidr_history.db"
    }
}
