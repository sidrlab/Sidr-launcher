package com.sidr.launcher.data.repository.agent

import com.sidr.launcher.domain.action.ActionArg
import com.sidr.launcher.domain.action.ActionRiskLevel
import com.sidr.launcher.domain.tool.ToolDescriptor
import com.sidr.launcher.domain.tool.ToolDurability
import com.sidr.launcher.domain.tool.ToolEffect
import com.sidr.launcher.domain.tool.ToolId
import com.sidr.launcher.domain.tool.ToolLevels
import com.sidr.launcher.domain.tool.ToolRegistry
import javax.inject.Inject

/**
 * The Tier-0 ids. Not projections of `ActionIds` — those seven are frozen and contain none of them.
 *
 * **Deliberately not counted here.** A count in prose beside a list
 * that grows is a claim nobody re-reads; the authoritative count is the list below, and the equality
 * assertions in `Tier0IntentToolSourceTest` are what hold it (R14-41: the numbers in this
 * family have moved every session, and no comment has ever kept up).
 */
object Tier0ToolIds {
    val SET_TIMER = ToolId("set_timer")
    val OPEN_SYSTEM_SETTINGS = ToolId("open_system_settings")

    /** See [Tier0IntentToolSource]'s KDoc for what `SAFE` rests on here. */
    val SET_ALARM = ToolId("set_alarm")

    /** The track's first `CONFIRM` tool. See its descriptor for the conditions. */
    val UNINSTALL_APP = ToolId("uninstall_app")

    /** Opens the clock's alarm list; state unchanged. */
    val SHOW_ALARMS = ToolId("show_alarms")

    /**
     * Opens the viewfinder; the sensor goes live with no user tap.
     * See its descriptor for why `SAFE` still holds.
     */
    val OPEN_CAMERA = ToolId("open_camera")

    /**
     * Opened with a state-changing modal already raised.
     * See its descriptor for the full reasoning.
     */
    val OPEN_WIFI_SETTINGS = ToolId("open_wifi_settings")

    /** Opens the screen; state unchanged. */
    val OPEN_BLUETOOTH_SETTINGS = ToolId("open_bluetooth_settings")

    /**
     * Resolves to Samsung Device Care
     * (`com.samsung.android.lool/…PowerUsageSummary`), not `com.android.settings`. See
     * its descriptor for why that is a named, ROM-dependent premise rather than a fixed one.
     */
    val OPEN_BATTERY_SETTINGS = ToolId("open_battery_settings")

    /** Opens the screen; the landed screen carries a mobile-data toggle. */
    val OPEN_DATA_USAGE_SETTINGS = ToolId("open_data_usage_settings")

    /** Opens the screen; state unchanged. */
    val OPEN_DISPLAY_SETTINGS = ToolId("open_display_settings")

    /** Opens the screen; state unchanged. */
    val OPEN_SOUND_SETTINGS = ToolId("open_sound_settings")

    /**
     * Opens the screen; state unchanged. Its catalog
     * row claims no permission, and **that claim is sufficiency, never proved necessity** — see the
     * descriptor and `ToolPermissionCatalog`'s row for what was and was not excluded.
     */
    val OPEN_LOCATION_SETTINGS = ToolId("open_location_settings")

    /**
     * Opens the screen; state unchanged. The platform has
     * **no** public constant for this action — see [Tier0IntentToolWorker]'s own file-level constant
     * and the comment on it.
     */
    val OPEN_NOTIFICATION_SETTINGS = ToolId("open_notification_settings")

    /**
     * The only argument-carrying tool of the eleven navigating ones.
     * The landed screen is **one tap from «Удалить»**, and a target package with no launcher
     * activity was **not** filtered out. See its descriptor for why `SAFE` still holds and for the
     * `required = true` pin its single argument carries.
     */
    val OPEN_APP_INFO = ToolId("open_app_info")
}

/**
 * The second source: Android system intents that are **not** among the frozen seven `ActionIds`, so
 * they mint their own ids (spec §5.1 — identity C binds projections only).
 *
 * What is called «measured» in this file is a row of `docs-archive-2026-12-30:docs/superpowers/plans/2026-09-12-a1-device-measurements.md`.
 *
 * Every tool here is `EXTERNAL`. **Most, but not all, are `SAFE`** — and that combination is the one
 * `DOC-ILM-2` is actually about: a `CONFIRM` tool is already stopped by the consent gate, so
 * provenance is the only mechanism telling the user where a `SAFE` effect went. The
 * source also holds the other kind — `uninstall_app`, the track's first `CONFIRM` and first `DURABLE`
 * tool — so "all Tier-0 tools are safe" is not true of this file and must not be asserted
 * anywhere as a property of the level. The proportion is deliberately not written as a ratio: a ratio
 * in prose beside a growing list goes stale silently.
 * `DoctrineGuardTest.declaredRisk` is where each tool's risk is actually pinned.
 *
 * **Permissions.** `ACTION_SETTINGS` needs none. `ACTION_SET_TIMER` and `ACTION_SET_ALARM` need
 * `com.android.alarm.permission.SET_ALARM` and `ACTION_DELETE` needs
 * `android.permission.REQUEST_DELETE_PACKAGES`, all declared in `app/src/main/AndroidManifest.xml` —
 * install-time (`protectionLevel: normal`) permissions, so they are granted without a prompt and need
 * no runtime request or education flow.
 *
 * **What `SET_TIMER`'s `SAFE` actually rests on.** Not *"neither skips the OS's own UI — the
 * 'prefilled but not sent' shape leaves the final act with the user"*: **that reason was measured
 * false** (evidence below). `SAFE` rests on four properties that were observed rather than assumed —
 * the effect is **trivially
 * reversible** (one tap: `Удалить` on the timer that just started), **immediately visible** (the
 * clock opens in front of the user — nothing happens silently or in the background), **disclosed**
 * (`EXTERNAL` draws a provenance line under the step, which is the only such mechanism a `SAFE` tool
 * gets, since the consent gate never fires for one), and **local** (the invocation and its argument
 * never leave the device). `open_system_settings` is a *different* case and must not be folded into
 * this one: opening a settings screen performs no act at all, so it has nothing to reverse and "the
 * final act is the user's" is literally true of it.
 *
 * **The measurement.** `EXTRA_SKIP_UI = false` is not Master Plan §3.6 `B4`'s "prefilled but not
 * sent" form. Driven on the SM-A325F, the Samsung clock opened *with the timer already
 * counting down* — `Пауза`/`Удалить`, not a start button. The flag governs whether the responding
 * app shows its UI, not whether it performs the act. So `B4`'s shape does not describe `set_timer`;
 * whether it describes other Tier-0 intents (`SENDTO`, calendar `INSERT`, `DIAL`) is a
 * thing to **measure on a device**, not to inherit from this one.
 *
 * **The manifest declares what the intents need.** `ACTION_SET_TIMER` needs
 * `com.android.alarm.permission.SET_ALARM`; without it every `set_timer` invocation dies at
 * `ActivityTaskManager`'s `Permission Denial … requires com.android.alarm.permission.SET_ALARM`,
 * so a registered, reachable, `SAFE` tool could never once run. No unit test can see that —
 * `Tier0IntentToolWorkerTest` injects a fake `IntentLauncher`, so the real `startActivity` is never
 * reached, and a manifest omission has no unit-test signature. It is held by
 * `ToolPermissionManifestGuardTest` (`:app`), which fails when any intent a registered tool issues
 * needs a permission the manifest does not declare.
 */
class Tier0IntentToolSource @Inject constructor(
    private val catalog: ToolPermissionCatalog,
    private val presence: PermissionPresence,
) : ToolRegistry {

    private val descriptors = listOf(
        ToolDescriptor(
            id = Tier0ToolIds.SET_TIMER,
            argSchema = listOf(
                ActionArg("duration", description = "How long the timer should run, e.g. 10 minutes"),
            ),
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_SYSTEM_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // Same permission family as SET_TIMER (com.android.alarm.permission.SET_ALARM), a different
        // intent and a different argument shape (a clock time, not a duration).
        //
        // **What SAFE rests on here, stated so it cannot later be "simplified" away.** `ACTION_SET_ALARM`
        // measured on the SM-A325F creates the alarm **already enabled** — there
        // is no prefilled form, and the OS interposed no consent step. Both values of
        // `EXTRA_SKIP_UI` are measured; this tool sends `true`: the alarm is created
        // enabled, the clock draws nothing. So
        // this is NOT the "prefilled but not sent" shape (Master Plan §3.6 B4) — that reading was
        // measured false for set_timer's own ACTION_SET_TIMER and the same measurement applies here.
        // SAFE rests on the same four properties as for set_timer instead: the effect
        // is reversible (one tap deletes the alarm that was just created), immediately visible (Sidr's
        // finished card names the step; with `false` it was the clock app opening over it, which
        // stayed open over a plan's next step), disclosed (EXTERNAL provenance, this tool's only consent-gate
        // substitute since a SAFE tool never reaches the gate), and local (the invocation and its
        // argument never leave the device).
        ToolDescriptor(
            id = Tier0ToolIds.SET_ALARM,
            argSchema = listOf(
                ActionArg("time", description = "Clock time for the alarm, e.g. 7:30"),
            ),
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // **The first CONFIRM tool of the whole track, and the first DURABLE one.** Every
        // other tool here is SAFE.
        //
        // **Why CONFIRM rather than the four properties that carried SAFE for the alarm family.** Not
        // one of them holds here. The effect is not reversible — a removed app and its data do not
        // come back with one tap. It is not merely visible-after-the-fact: it has to be stopped
        // *before* it happens, which is what a gate is. And the target is the product of a **fuzzy**
        // resolution (`AppTargetResolver`), so the one thing the user must be able to check is which
        // package this will actually remove — which is why the descriptor declares two arguments and
        // resolution happens above the gate rather than inside the worker.
        //
        // **`app_label` is `required = false`, and that is not tidiness.** `ToolMatchPlanner` runs its
        // required-argument check BEFORE the resolution block that binds `app_label`; the vocabulary
        // never supplies that argument, the planner adds it one step later. A descriptor declaring it
        // required would answer `NoPlan` for every goal forever, and this tool would ship registered,
        // reachable, matching its trigger and dead on every invocation with the whole suite green.
        // `ActionArg.required` defaults to `true`, so this has to be — and stays — written out.
        //
        // **What the six conditions rest on, per condition:** (1) explicit user
        // command only — there is no suggestion path into the planner; (2) the card names label AND
        // package — for the user's words; for a model-written exact name see (d) below, where the card
        // shows the model's word and the package — **held**: the two arguments above are bound by `ToolMatchPlanner`
        // above the checkpoint, and `AgentSessionPresentation.line()` reads `app` and `app_label` BY
        // NAME for this tool id (a dedicated branch, not the `singleOrNull()` single-literal path, which
        // cannot render two values), so the consent card reads e.g. "Remove telegram
        // (org.telegram.messenger)" — both what the user said and what will actually be removed;
        // (3) exact resolution or decline — no consent card is ever drawn for a name that did not
        // resolve: the planner answers `PlanningResult.Unresolved` (`NoPlan` would fall through to the
        // cloud model — R14-39), and step 2b answers that on the device
        // with no plan. **Three ways lead into this tool, each before the consent card**, and a fourth for a name
        // the MODEL wrote, (d) below:
        //   (a) the whole words naming ONE app exactly AS TYPED — a label or an alias, in the
        //       `CommandNormalizer` form — bind with no pick, the USER's words at 2b
        //       («снеси disney» → «Disney+»). A name the USER typed that is exact only AFTER the text folding
        //       (`TextFolding`, B-1: punctuation, symbols, an apostrophe between letters, the two dropped mark
        //       ranges) is NOT bound by the device: because this tool is `DURABLE`, `AppCandidates.forIrreversible`
        //       turns it into a one-app confirmation, so «удали приложение lumora» asks «Lumora+»
        //       (`ToolMatchPlannerTest > a label that differs from the words only by a symbol asks the
        //       uninstall's pick`; the bridge's half for the user's own words — `DeviceMentionBinderTest > uninstall
        //       by a name the user typed exact only after folding is still confirmed`) and enters only by (b) or (c);
        //   (b) a candidate step 2b OFFERED — a word form, a name exact only after folding, a name found
        //       inside extra words (`confirm = true`), or one of two exact matches — that the user bound by
        //       a tap (`UnresolvedTarget.bind`);
        //   (c) a candidate the bridge's interpretation card offered (`DeviceMentionBinder` → `AppChoice`):
        //       several apps for the model's name, or one app the model's name matched only by its package's tail
        //       (`AppCandidates.One.byPackage`, `forIrreversible` keeps it a confirmation), bound by the user's
        //       pick on that card (`Interpretation.Act.choose`);
        //   (d) a name the MODEL wrote that is exactly one installed label or one alias after the folding — NOT a
        //       pick, bound once by `DeviceMentionBinder` (`DeviceMentionBinderTest > uninstall by a name the model
        //       corrected binds once and leaves the asking to consent`). The consent card is the one card, asked
        //       every time (`requiresConsent(risk)`); it shows the MODEL's word — equal to the label only after folding,
        //       «Lumora» for «Lumora+» — and the package, and only Android's own ACTION_DELETE dialog shows the
        //       real installed label.
        // An offered candidate (b, c) is never bound by the device alone;
        // (4) our own package is refused — `Tier0IntentToolWorker.uninstallApp`; (5) the wording says
        // the precondition is CHECKED BEFORE THE CALL and never that a refusal is DETECTED
        // (`startActivity` returns normally and throws nothing whether the uninstaller
        // refuses or draws its dialog) — and the limit that belongs with it (spec §7.7): the
        // precondition closes exactly ONE cause of refusal, a missing permission; device policy, a
        // work profile or an unremovable package still refuse invisibly; (6) the manifest line is
        // held by `ToolPermissionManifestGuardTest`.
        ToolDescriptor(
            id = Tier0ToolIds.UNINSTALL_APP,
            argSchema = listOf(
                ActionArg("app", description = "Package of the app to remove"),
                ActionArg("app_label", required = false, description = "What the user called it"),
            ),
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.CONFIRM,
            durability = ToolDurability.DURABLE,
        ),
        // The first four of the eleven navigating tools (spec §7.6).
        // All four are SAFE, and the justification is positive rather than "it is only a
        // settings screen": each performs no act at all, so there is nothing to reverse, and "the
        // final act is the user's" is literally true of them — the same reasoning this file's KDoc
        // already isolates for `open_system_settings`, deliberately not folded into `set_timer`'s
        // four-property argument (that argument is for a tool that DOES perform an act).
        //
        // `AlarmClock.ACTION_SHOW_ALARMS` opens the clock's own alarm list; state
        // unchanged.
        ToolDescriptor(
            id = Tier0ToolIds.SHOW_ALARMS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // `MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA` opens the viewfinder. The app holds
        // NO `CAMERA` permission, so the negative ("this needs none") is readable here, unlike
        // `open_location_settings` (P2). It also has a side effect worth stating
        // plainly rather than softening: **the camera sensor goes live with no user tap.** SAFE still
        // holds on the same positive ground as the rest of this slice — opening the app performs no
        // act the tool itself is responsible for; whatever the camera app then does with its own UI
        // is that app's act, not this one's.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_CAMERA,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // `Settings.ACTION_WIFI_SETTINGS` measured on the SM-A325F opened WITH A
        // MODAL ALREADY RAISED — «Отключить мобильную точку доступа? … Отмена / OK» — because that
        // phone's mobile hotspot was on, and that phone is the owner's own tether (the laptop reaches
        // the internet through it). This tool stays SAFE because IT performed no act: it opened a
        // screen, and the modal belongs to the responder, the tap belongs to the user. Both halves of
        // that must be said and neither softened: this is also the ONE navigating tool of the eleven
        // whose landed screen can change device state on a single tap once it is on screen — a
        // property of what the screen offers, not of anything this tool did.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_WIFI_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // Row 19: `Settings.ACTION_BLUETOOTH_SETTINGS` opens the screen; state unchanged. The app
        // holds no `BLUETOOTH*` permission at all.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_BLUETOOTH_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // The next four of the eleven navigating tools. Same positive
        // SAFE reasoning as the first four: each performs no act at all, so there is nothing to reverse, and
        // "the final act is the user's" is literally true of them.
        //
        // `Intent.ACTION_POWER_USAGE_SUMMARY` measured on the SM-A325F resolved to
        // **Samsung Device Care** (`com.samsung.android.lool/com.samsung.android.sm.battery.ui.graph.
        // PowerUsageSummary`), NOT `com.android.settings`. That it resolves at all is a **ROM-dependent
        // premise measured on one device** — named, not fixed. `launch()` already returns `Failed` on
        // `ActivityNotFoundException` if a ROM does not answer this action.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_BATTERY_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // Row 21: `Settings.ACTION_DATA_USAGE_SETTINGS` opens the screen. The landed screen carries a
        // mobile-data toggle — the same "what the landed screen offers is not an act this tool
        // performed" reasoning as `open_wifi_settings` (P3), but without P3's already-raised modal; not
        // overstated here because none was measured.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_DATA_USAGE_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // Row 22: `Settings.ACTION_DISPLAY_SETTINGS` opens the screen; state unchanged.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_DISPLAY_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // Row 23: `Settings.ACTION_SOUND_SETTINGS` opens the screen; state unchanged.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_SOUND_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // The last three navigating tools. Same positive SAFE
        // reasoning as the earlier eight, and it is worth restating rather than referring to, because two
        // of these three have a landed screen that offers the user something: each of these tools
        // performs no act at all, so there is nothing to reverse, and "the final act is the user's" is
        // literally true of them. What the LANDED SCREEN offers is not an act this tool performed.
        //
        // `Settings.ACTION_LOCATION_SOURCE_SETTINGS` opens the screen; state unchanged.
        //
        // **Its permission requirement is measured SUFFICIENT and never proved NECESSARY** (P2), and
        // the catalog row says `emptyList()` for a reason that is decisive rather than a
        // preference. The requirement is unmeasured. The measurements remove the *grant* from the
        // explanations — `ACCESS_FINE_LOCATION: granted=false` at the very moment the screen opened —
        // confirmed from inside the process and re-run on a fresh build.
        // What remains unexcluded is this app's *declaration* of `ACCESS_FINE_LOCATION`, present for
        // the prayer feature. A row NAMING that permission would be worse than an unproven
        // `emptyList()`: `available()` below filters on `presence::isGranted`, and that permission
        // measured `PERMISSION_DENIED (raw=-1)` in-process, so the source would withhold this
        // tool **on the owner's own phone** — registered nowhere, reachable never, and every equality
        // assertion green. That is the "shipped invisible" failure.
        //
        // So `emptyList()` here means **"no permission we must add"**, and the necessity question is
        // OPEN. `ToolRegistryPermissionGuardTest` can only verify the permissions a row *claims*, never
        // the ones the platform will actually demand — the boundary that guard's own KDoc states. This
        // is a **named limit, not a closed question**: if the screen fails to open on a build where the
        // prayer feature's declaration is
        // absent, this row is wrong.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_LOCATION_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // The notification-settings screen opens; state unchanged. **The platform has no public
        // constant for this action**: `javap` over `platforms/android-37.0/android.jar`
        // finds `ACTION_APP_NOTIFICATION_SETTINGS` and `ACTION_NOTIFICATION_LISTENER_SETTINGS`, but no
        // bare `Settings.ACTION_NOTIFICATION_SETTINGS`. The action string this tool sends is therefore
        // OURS, not the platform's — see the file-level constant in `Tier0IntentToolWorker`, which
        // carries the same warning at the site where it is spelled.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_NOTIFICATION_SETTINGS,
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
        // `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` with a package `Uri` opens that app's
        // info screen. Two things measured, both named rather than softened: the landed screen
        // is **one tap from «Удалить»**, and a target package with **no launcher
        // activity was NOT filtered out** — the platform opened the screen for it just the same.
        // Neither changes `SAFE`, on the reasoning above: this tool opened a screen and performed
        // nothing; the uninstall on that screen is an act the user performs, and it is the same act
        // `uninstall_app` exists to put behind a `CONFIRM` gate when WE perform it.
        //
        // **`app` is `required = true`, written out although that is the default, and the reason is not
        // tidiness.** `ToolMatchPlanner` resolves only a tool with an app row in `CatalogArgumentSorts`
        // (this one has one — `"app"`, no label), and it reads `required`, leaving a declared, OPTIONAL,
        // unsupplied argument absent instead of resolving it (R14-37: resolving by the argument's NAME
        // regardless of `required` gave `raw = ""`, `AppTargetResolver.resolve("")` → `null`, and
        // `NoPlan` for EVERY goal, forever, with the suite green).
        // `ToolArgumentSortGuardTest` holds the rows to the descriptors; `ToolMatchPlannerTest` holds
        // the `required` read. What the pin guards is the other side of that: with
        // `required = false`, a trigger that supplied no `app` would PLAN — a `SAFE` step with no
        // target and no consent card — and the worker would then return `Failed` on the blank package
        // (`openAppInfo`'s `isBlank()` check), where `required = true` makes the planner's
        // required-argument check decline before any plan exists. Today's vocabulary entry declares
        // `argName = "app"` and refuses a bare trigger, so no current input reaches that path; the pin
        // stands against the next vocabulary edit, one step away.
        //
        // **This is the second per-descriptor pin.** `uninstall_app` above pins `app_label` OPTIONAL
        // (R14-35); this one pins `app` REQUIRED. The R14-37 direction — an optional `app` killing every
        // plan — is closed in the planner for every tool rather than per descriptor. The label
        // direction is not generalised: no guard checks that
        // a row's `labelArg` is declared optional (`ToolArgumentSortGuardTest` checks only that it is
        // DECLARED), a required label would still make every goal `NoPlan`, and that direction is
        // held per descriptor (`uninstall_app` in `Tier0IntentToolSourceTest`, `set_app_alias` in
        // `MemoryToolSourceTest`). `F6` (spec §7.8): `ArgType` stays
        // `STRING` permanently and an argument's meaning is its sort, declared beside the descriptor.
        //
        // **`app_label` is deliberately NOT declared**, unlike `uninstall_app`. That tool needs both
        // because its `CONFIRM` card must name what the user said AND what will be removed. This tool
        // is `SAFE`, draws no card, and a second argument would route it down `uninstall_app`'s
        // by-name branch in `AgentSessionPresentation.line()` for no gain, while hitting the
        // argument-**count** step-line limit (A1′ residual (5) / A1″ residual (7)).
        //
        // **The legibility limit that follows, named rather than worked around:** resolution happens
        // above the consent gate, so the plan carries the RESOLVED package and the step line reads
        // e.g. "App info for com.example.app" rather than the word the user typed. For a `SAFE` tool
        // that is a legibility limit, not a safety one — nothing is gated on that line — and it is
        // not to be softened by adding `app_label`.
        ToolDescriptor(
            id = Tier0ToolIds.OPEN_APP_INFO,
            argSchema = listOf(
                ActionArg("app", required = true, description = "Package of the app to show info for"),
            ),
            level = ToolLevels.SYSTEM_INTENT,
            effect = ToolEffect.EXTERNAL,
            risk = ActionRiskLevel.SAFE,
            durability = ToolDurability.TRANSIENT,
        ),
    )

    /**
     * **A source does not advertise a tool it cannot run**, and the shape is not new: this is what
     * `AndroidShortcutQuery` already does for the `HOME` role — `if (!hasShortcutHostPermission())
     * return emptyList()`. Measured on the device. A missing catalog row fails closed
     * (`?: return@filter false`), because "nobody stated an answer" must never read as "needs nothing".
     */
    private fun available(): List<ToolDescriptor> = descriptors.filter { descriptor ->
        val needed = catalog.permissionsFor(descriptor.id) ?: return@filter false
        needed.all(presence::isGranted)
    }

    override fun all(): List<ToolDescriptor> = available()

    /**
     * Answers from [available], never from [descriptors]. Reading the unfiltered list here would make
     * the whole filter cosmetic: `ToolFederation.registry.find` is what the executor routes by, so a
     * `find` that still answered would hand the dispatcher a tool `all()` had just withheld.
     */
    override fun find(id: ToolId): ToolDescriptor? = available().firstOrNull { it.id == id }
}
