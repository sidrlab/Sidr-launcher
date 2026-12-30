package com.sidr.launcher.domain.prayer

/**
 * Port: offline search over the bundled city index (implemented in `:data:prayer`).
 *
 * The primary, zero-permission location path: every hit is a complete
 * [PrayerLocation] (label, 2dp-rounded coordinates, tzId, `source = CITY`). Works fully offline;
 * an empty list is a valid "no match" result, never an error.
 */
interface CityIndex {
    suspend fun search(query: String, limit: Int): List<PrayerLocation>
}
