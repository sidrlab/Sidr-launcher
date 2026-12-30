package com.sidr.launcher.domain.prayer

import com.sidr.launcher.domain.result.OperationResult
import kotlinx.coroutines.flow.Flow

/**
 * The user's explicit prayer setup. [methodId] and [madhab] are mandatory first-run choices —
 * a `PrayerSetup` cannot exist without both, and neither is ever defaulted.
 * [location] is nullable: method/madhab may be chosen before a location is picked, which is the
 * `LOCATION_MISSING` state — not a guess.
 */
data class PrayerSetup(
    val methodId: CalculationMethodId,
    val madhab: Madhab,
    val location: PrayerLocation?,
)

/**
 * Port: persisted prayer setup (implemented over DataStore with
 * denylist-clean `prayer_*` keys). `null` in the flow = never configured.
 * Writes follow the repo convention: [OperationResult], never thrown to UI.
 */
interface PrayerPreferencesRepository {
    fun setup(): Flow<PrayerSetup?>

    suspend fun saveSetup(setup: PrayerSetup): OperationResult<Unit>

    /** Clears the whole setup (the location can be changed or cleared). */
    suspend fun clearSetup(): OperationResult<Unit>
}
