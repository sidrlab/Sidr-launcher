package com.sidr.launcher.domain.device

/**
 * Observed hardware capability snapshot. Produced by [DeviceProfileProvider].
 *
 * Field rationale:
 *   [ramBytes]        — physical RAM; drives profile classification.
 *   [cpuCores]        — logical core count; drives profile classification.
 *   [nnapiAvailable]  — whether the NNAPI EP can be attempted (API 29+, non-deprecated SoC).
 *                       Kept as a capability signal for a future
 *                       local-inference accelerator. NNAPI deprecated in Android 15 (see Fork P6-5).
 *   [thermalOk]       — device is not thermally throttled; re-checked before capability-sensitive work.
 *   [batteryOk]       — device is not in battery-saver / critically low; re-checked likewise.
 *
 * `online` is intentionally absent — network reachability is owned by [ConnectivityChecker].
 * Adding it here would create a second source of truth with no reader.
 */
data class DeviceCapability(
    val ramBytes: Long,
    val cpuCores: Int,
    val nnapiAvailable: Boolean,
    val thermalOk: Boolean,
    val batteryOk: Boolean,
)
