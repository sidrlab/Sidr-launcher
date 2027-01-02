package com.sidr.launcher.data.hiddenscreen.helper

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.Display
import java.lang.reflect.Method

/**
 * A display that is drawn nowhere, made with the rights of `adb`. The platform has no public way to open another app on
 * one, hence the reflection: measured on Android 13 (SM-A325F), and a phone where a call is missing answers «not opened».
 * `NewApi`: the helper is never started below Android 12. `WrongConstant`: [FLAGS] are hidden ones.
 */
@SuppressLint("PrivateApi", "DiscouragedPrivateApi", "BlockedPrivateApi", "NewApi", "WrongConstant")
internal class ShellScreen(private val shell: Context, private val sidr: String) : Screen {

    private class Open(val display: VirtualDisplay, val frames: ImageReader, var app: String? = null) {
        @Volatile var drawn = false
    }

    private val main = Handler(Looper.getMainLooper())
    @Volatile private var screen: Open? = null

    override fun keyboardOpen(): Boolean = "mInputShown=true" in run("dumpsys", "input_method")

    override fun open(app: String): Boolean {
        val entry = shell.packageManager.getLaunchIntentForPackage(app)?.component ?: return false
        val open = screen ?: create()
        open.app = app
        open.drawn = false
        run(
            "cmd", "activity", "start-activity", "--display", "${open.display.display.displayId}",
            "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-n", entry.flattenToString(),
        )
        return within(OPEN_MS) { open.drawn && taskOf(app, open.display.display.displayId) != null }
    }

    override fun show(): Boolean {
        val open = screen ?: return false
        val app = open.app ?: return false
        val task = taskOf(app, open.display.display.displayId) ?: return false
        run("cmd", "activity", "display", "move-stack", "$task", "${Display.DEFAULT_DISPLAY}")
        val moved = within(SHOW_MS) { taskOf(app, Display.DEFAULT_DISPLAY) == task }
        // «Show» is tapped in the shade, which would stay open over the app.
        if (moved) run("cmd", "statusbar", "collapse")
        close()
        return moved
    }

    override fun close() {
        val open = screen ?: return
        screen = null
        open.display.release()
        open.frames.close()
    }

    override fun giveUpRights() {
        run("pm", "revoke", sidr, "android.permission.WRITE_SECURE_SETTINGS")
        main.postDelayed({ Runtime.getRuntime().exit(0) }, ANSWER_MS)
    }

    private fun create(): Open {
        val size = DisplayMetrics()
        @Suppress("DEPRECATION")
        shell.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(size)
        val frames = ImageReader.newInstance(size.widthPixels, size.heightPixels, PixelFormat.RGBA_8888, 3)
        val manager = DisplayManager::class.java.getDeclaredConstructor(Context::class.java)
            .apply { isAccessible = true }.newInstance(shell)
        val display = manager.createVirtualDisplay(NAME, size.widthPixels, size.heightPixels, size.densityDpi, frames.surface, FLAGS)
        val open = Open(display, frames)
        // A frame nobody takes stops the app that draws the next one.
        frames.setOnImageAvailableListener({ reader ->
            try {
                reader.acquireLatestImage()?.close()
                open.drawn = true
            } catch (_: IllegalStateException) {
                // Closed between the frame and this call.
            }
        }, main)
        screen = open
        noKeyboardOn(display.display.displayId)
        main.post { holdFocus(open) }
        return open
    }

    private fun noKeyboardOn(display: Int) {
        val windows = Class.forName("android.view.WindowManagerGlobal").getMethod("getWindowManagerService").invoke(null)!!
        windows.javaClass.getMethod("setDisplayImePolicy", Int::class.java, Int::class.java).invoke(windows, display, IME_HIDE)
    }

    /** The system gives focus to a window that has just opened, on whatever display; the person's keys must stay theirs. */
    private fun holdFocus(open: Open) {
        if (screen !== open) return
        val focused = tasks.javaClass.getMethod("getFocusedRootTaskInfo").invoke(tasks)
        if (focused != null && focused.displayId() == open.display.display.displayId) {
            running().firstOrNull { it.displayId() == Display.DEFAULT_DISPLAY }
                ?.let { tasks.javaClass.getMethod("setFocusedTask", Int::class.java).invoke(tasks, it.taskId) }
        }
        main.postDelayed({ holdFocus(open) }, FOCUS_MS)
    }

    private val tasks: Any by lazy { Class.forName("android.app.ActivityTaskManager").getMethod("getService").invoke(null)!! }
    private val getTasks: Method by lazy { tasks.javaClass.methods.first { it.name == "getTasks" } }

    /** The front task first. The call has grown parameters over the versions; the first is always the limit. */
    @Suppress("UNCHECKED_CAST")
    private fun running(): List<ActivityManager.RunningTaskInfo> {
        val arguments = getTasks.parameterTypes.mapIndexed<Class<*>, Any> { i, type ->
            when {
                i == 0 -> MAX_TASKS
                type == Boolean::class.java -> false
                else -> Display.INVALID_DISPLAY
            }
        }
        return getTasks.invoke(tasks, *arguments.toTypedArray()) as List<ActivityManager.RunningTaskInfo>
    }

    private fun taskOf(app: String, display: Int): Int? =
        running().firstOrNull { it.baseActivity?.packageName == app && it.displayId() == display }?.taskId

    private fun Any.displayId(): Int = javaClass.getField("displayId").getInt(this)

    /** The phone's own tools, called by name with separate arguments: there is no shell in between to read them. */
    private fun run(vararg command: String): String {
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        return process.inputStream.bufferedReader().use { it.readText() }.also { process.waitFor() }
    }

    private fun within(ms: Long, met: () -> Boolean): Boolean {
        val end = SystemClock.elapsedRealtime() + ms
        while (!met()) {
            if (SystemClock.elapsedRealtime() > end) return false
            Thread.sleep(POLL_MS)
        }
        return true
    }

    private companion object {
        const val NAME = "sidr-hidden"

        /**
         * Hidden constants of `DisplayManager`, found by trial on the phone: public, presentation, own content only, touch,
         * rotates with content, content dies with the display, trusted, own display group, always unlocked, no touch feedback.
         * Without «trusted» the app opens on the person's screen.
         */
        const val FLAGS = 0x3DCB
        const val IME_HIDE = 2
        const val MAX_TASKS = 50
        const val OPEN_MS = 5_000L
        const val SHOW_MS = 2_000L
        const val POLL_MS = 100L
        const val FOCUS_MS = 50L
        const val ANSWER_MS = 300L
    }
}
