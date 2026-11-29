package com.sidr.launcher.data.repository.agent.shortcut

import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.Handler
import android.os.HandlerThread
import android.os.UserHandle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The seam onto `LauncherApps.registerCallback`: "tell me when the shortcut set may have changed".
 *
 * It exists for the same reason [ShortcutQuery] and [ShortcutLauncher] do — every Android touch in this
 * adapter sits behind a port so the behaviour around it is testable without a device. Keeping
 * `getSystemService` out of `ShortcutRefreshTrigger` is what makes the trigger testable.
 *
 * **An implementation may throw**, and containment is [ShortcutRefreshTrigger]'s — the same division
 * [ShortcutQuery] documents against [ShortcutCatalog]. A seam that swallowed would make "registered" and
 * "silently not registered" indistinguishable, and the trigger's degradation depends on telling them
 * apart.
 */
fun interface ShortcutChangeObserver {

    /**
     * Register [onChange], to be invoked whenever Android reports a package or shortcut change.
     *
     * [onChange] must be cheap and must not block: it is invoked on whatever thread the implementation
     * chose for delivery. [AndroidShortcutChangeObserver] registers over a [Handler] built on a private
     * [HandlerThread] rather than on the main looper, **intending** delivery off the main thread — see
     * that class's KDoc for why that is an intent rather than a measured fact. The trigger's own
     * handler does nothing on it but launch a coroutine, so the cost is the same either way.
     */
    fun observe(onChange: () -> Unit)
}

/**
 * `registerCallback`, delivered on a thread this class owns.
 *
 * **Registration goes through a [Handler] on a private [HandlerThread], and that is a correctness
 * decision rather than a preference.** `Handler(Looper.getMainLooper())` would deliver every package
 * and shortcut change onto the main looper of a launcher whose home screen is the thing being
 * recomposed there. Choosing the looper ourselves avoids that.
 *
 * It also avoids one **unmeasured premise**: what `registerCallback`'s no-handler overload does with the
 * calling thread's looper would come from documentation, and the rule (spec §3.1) forbids an Android
 * premise sourced that way. Supplying the handler explicitly means nothing has to be claimed about an
 * overload that is not used.
 *
 * **It does not remove the premise entirely.** That a callback registered with this `Handler` is
 * *delivered* on that `HandlerThread` — and therefore never on the main looper — is the
 * `Handler`/`Looper` contract: documentation and recall. There is **no measurement** for it, and §3.1's
 * preamble forbids filling a premise from documentation *including when the documented answer seems
 * obvious*. So the honest statement is: this class **asks** for off-main delivery by the only mechanism
 * the API offers, and every "nothing on this path touches the main thread" sentence downstream
 * ([ShortcutRefreshTrigger], `SidrLauncherApp`) rests on that ask being honoured, not on a measurement.
 * The practical risk is near zero and the rule is the point. Open for a device round, beside
 * `registerCallback`'s own missing measurement below.
 *
 * **What is still unmeasured, contained rather than assumed.** The device measurements cover
 * `hasShortcutHostPermission`, `getShortcuts` and `startShortcut` and have **no entry for
 * `registerCallback`**. The family is role-sensitive — `getShortcuts` throws
 * `SecurityException` when Sidr does not hold `android.app.role.HOME` — so a throw here is a real
 * possibility of unknown shape. This class therefore does not catch: it lets the call fail and
 * [ShortcutRefreshTrigger] degrade to refresh-at-start-only, which is safe because a failed refresh
 * leaves the snapshot **empty** rather than stale. Open for a device round.
 */
@Singleton
class AndroidShortcutChangeObserver @Inject constructor(
    @ApplicationContext private val context: Context,
) : ShortcutChangeObserver {

    override fun observe(onChange: () -> Unit) {
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            ?: error("LAUNCHER_APPS_SERVICE unavailable")

        // Started before the registration and stopped again if it fails, so a refused registration
        // does not leave a live thread behind for the life of the process.
        //
        // One thread per observe() call, and nothing here refuses a second one: calling observe()
        // twice would start a second HandlerThread and register a second callback, so every change
        // would cost two refreshes and one thread would live forever. Not reachable today — this is a
        // @Singleton with exactly one caller, ShortcutRefreshTrigger.start, which is guarded by an
        // AtomicBoolean and tested for it. Said here rather than left to be rediscovered by whoever
        // gives this observer a second caller: that is the commit that must either make observe()
        // idempotent or hand back something cancellable.
        val thread = HandlerThread(THREAD_NAME).apply { start() }
        val registration = runCatching {
            launcherApps.registerCallback(ShortcutChangeCallback(onChange), Handler(thread.looper))
        }
        if (registration.isFailure) thread.quitSafely()
        registration.getOrThrow()
    }

    private companion object {
        const val THREAD_NAME = "sidr-shortcut-observer"
    }
}

/**
 * Six arms, one answer — "look again".
 *
 * [ShortcutCatalog] replaces its snapshot wholesale and keeps no per-package state, so there is nothing
 * for an individual arm to do differently. Overriding all six rather than only `onShortcutsChanged` is
 * deliberate: an app that is removed, disabled or made unavailable takes its shortcuts with it without
 * ever reporting a shortcut change.
 *
 * It is a named class rather than an anonymous object so the fan-in is reachable from a test —
 * `AndroidShortcutChangeObserverTest` invokes all six and counts one action each. The registration
 * around it stays untestable off-device and is measured there instead.
 */
internal class ShortcutChangeCallback(
    private val onChange: () -> Unit,
) : LauncherApps.Callback() {

    override fun onPackageRemoved(packageName: String, user: UserHandle) = onChange()

    override fun onPackageAdded(packageName: String, user: UserHandle) = onChange()

    override fun onPackageChanged(packageName: String, user: UserHandle) = onChange()

    override fun onPackagesAvailable(
        packageNames: Array<out String>,
        user: UserHandle,
        replacing: Boolean,
    ) = onChange()

    override fun onPackagesUnavailable(
        packageNames: Array<out String>,
        user: UserHandle,
        replacing: Boolean,
    ) = onChange()

    override fun onShortcutsChanged(
        packageName: String,
        shortcuts: MutableList<ShortcutInfo>,
        user: UserHandle,
    ) = onChange()
}
