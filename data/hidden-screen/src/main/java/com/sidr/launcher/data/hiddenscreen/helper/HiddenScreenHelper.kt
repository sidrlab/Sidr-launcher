package com.sidr.launcher.data.hiddenscreen.helper

import android.annotation.SuppressLint
import android.content.AttributionSource
import android.content.Context
import android.content.ContextWrapper
import android.os.Binder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Parcel
import android.os.RemoteException
import android.util.Log
import com.sidr.launcher.data.hiddenscreen.HelperLinkProvider
import java.io.File
import java.lang.reflect.InvocationTargetException
import kotlin.system.exitProcess

/**
 * A separate small process with the rights of `adb`, started from Sidr's own APK. It gives its binder to Sidr and to
 * nobody else, and ends together with that APK: an updated or removed Sidr leaves no old helper behind.
 */
internal object HiddenScreenHelper {
    private const val TAG = "SidrHelper"
    private const val LOOK_MS = 1_000L

    /** [args]: Sidr's package and the path of its APK. */
    @JvmStatic
    fun main(args: Array<String>) {
        val (sidr, apk) = args
        Looper.prepareMainLooper()
        val shell = ShellContext(systemContext())
        val screen = ShellScreen(shell, sidr)
        val door = HelperDoor(HelperGate(shell.packageManager.getPackageUid(sidr, 0), screen))
        val main = Handler(Looper.getMainLooper())
        val sidrProcess = SidrProcess(shell, sidr)
        var met = false
        val look = object : Runnable {
            override fun run() {
                if (!File(apk).exists()) exitProcess(0)
                // Sidr's process comes and goes. It is never started from here: only met when it runs.
                if (!met) {
                    met = sidrProcess.meet(door) {
                        main.post {
                            screen.close()
                            met = false
                        }
                    }
                }
                main.postDelayed(this, LOOK_MS)
            }
        }
        main.post(look)
        Looper.loop()
    }

    @SuppressLint("PrivateApi", "DiscouragedPrivateApi")
    private fun systemContext(): Context {
        val thread = Class.forName("android.app.ActivityThread")
        return thread.getMethod("getSystemContext").invoke(thread.getMethod("systemMain").invoke(null)) as Context
    }

    private class HelperDoor(private val gate: HelperGate) : Binder() {
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            val answer = try {
                gate.handle(getCallingUid(), code - IBinder.FIRST_CALL_TRANSACTION, data.readString())
            } catch (e: Exception) {
                Log.w(TAG, "a command failed: ${e.javaClass.simpleName}")
                HelperAnswer.NOT_OPENED
            }
            reply?.writeInt(answer.ordinal)
            return true
        }
    }
}

/** The system checks that a caller names its own package, and this process is the shell, not Android itself. */
internal class ShellContext(system: Context) : ContextWrapper(system) {
    override fun getPackageName(): String = PACKAGE
    override fun getOpPackageName(): String = PACKAGE
    override fun getApplicationContext(): Context = this

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.S)
    override fun getAttributionSource(): AttributionSource = AttributionSource.Builder(UID).setPackageName(PACKAGE).build()

    companion object {
        const val PACKAGE = "com.android.shell"
        const val UID = 2000
    }
}

/** Sidr's own process, seen from the helper. */
@SuppressLint("PrivateApi")
private class SidrProcess(private val shell: ShellContext, private val sidr: String) {
    private val manager: Any = Class.forName("android.app.ActivityManager").getDeclaredMethod("getService").invoke(null)!!

    /** Kept only to stay alive: the notice of Sidr's death is lost with it at the first garbage collection. */
    private var token: IBinder? = null

    /** Hands [door] over to a running Sidr. `false`: it does not run, or went away meanwhile. */
    fun meet(door: IBinder, whenGone: () -> Unit): Boolean = try {
        token = if (running()) handOver(door) else null
        token?.linkToDeath({ whenGone() }, 0)
        token != null
    } catch (_: InvocationTargetException) {
        false
    } catch (_: RemoteException) {
        false
    }

    private fun running(): Boolean {
        val state = manager.javaClass.getMethod("getPackageProcessState", String::class.java, String::class.java)
            .invoke(manager, sidr, ShellContext.PACKAGE) as Int
        return state < PROCESS_STATE_NONEXISTENT
    }

    /** Through Sidr's provider; the answer is a token that dies with Sidr's process. */
    private fun handOver(door: IBinder): IBinder? {
        val authority = HelperLinkProvider.authority(sidr)
        val hold = Binder()
        val holder = manager.javaClass.getMethod(
            "getContentProviderExternal", String::class.java, Int::class.java, IBinder::class.java, String::class.java,
        ).invoke(manager, authority, 0, hold, null) ?: return null
        try {
            val provider = holder.javaClass.getField("provider").get(holder) ?: return null
            val extras = Bundle().apply { putBinder(HelperLinkProvider.HELPER, door) }
            val call = provider.javaClass.methods.filter { it.name == "call" }.maxBy { it.parameterCount }
            val from: Array<Any?> =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) arrayOf(shell.attributionSource) else arrayOf(ShellContext.PACKAGE, null)
            val answer = call.invoke(provider, *from, authority, HelperLinkProvider.MEET, null, extras) as Bundle?
            return answer?.getBinder(HelperLinkProvider.SIDR)
        } finally {
            manager.javaClass.getMethod("removeContentProviderExternal", String::class.java, IBinder::class.java)
                .invoke(manager, authority, hold)
        }
    }

    private companion object {
        const val PROCESS_STATE_NONEXISTENT = 20
    }
}
