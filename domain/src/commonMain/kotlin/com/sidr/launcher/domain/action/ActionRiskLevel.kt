package com.sidr.launcher.domain.action

/**
 * How much friction a registered action needs before it runs (drives the confirmation gate).
 *
 * - [SAFE] — execute directly (e.g. launch an installed app, show the app grid).
 * - [CONFIRM] — ask first (e.g. open an arbitrary URL, open the Play Store, or **any** model-proposed
 *   action: a model proposal never auto-executes).
 * - [DANGEROUS] — reserved for Stage 3 (irreversible / automation). Not producible in the MVP.
 *
 * The shipped catalog uses only [SAFE] and [CONFIRM]; [DANGEROUS] is defined so the risk model is
 * complete and the confirmation `when` is total.
 */
enum class ActionRiskLevel {
    SAFE,
    CONFIRM,
    DANGEROUS,
}
