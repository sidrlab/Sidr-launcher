package com.sidr.launcher.data.hiddenscreen

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Binder
import android.os.Bundle
import android.os.DeadObjectException
import android.os.IBinder
import android.os.Parcel
import android.os.RemoteException
import com.sidr.launcher.data.hiddenscreen.helper.HelperAnswer
import com.sidr.launcher.data.hiddenscreen.helper.HelperCommand
import com.sidr.launcher.data.hiddenscreen.helper.ShellContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/** The helper as Sidr sees it. `null`: it is no longer there. */
internal fun interface Helper {
    suspend fun ask(command: HelperCommand, app: String?): HelperAnswer?
}

/** The living helper of this process, or `null`. An object: the provider that fills it is made before the graph. */
internal object HelperLink {
    private val current = MutableStateFlow<Helper?>(null)
    val helper: StateFlow<Helper?> = current.asStateFlow()

    fun meet(binder: IBinder) {
        val met = BinderHelper(binder)
        current.value = met
        try {
            binder.linkToDeath({ current.compareAndSet(met, null) }, 0)
        } catch (_: RemoteException) {
            current.compareAndSet(met, null)
        }
    }
}

private class BinderHelper(private val binder: IBinder) : Helper {
    override suspend fun ask(command: HelperCommand, app: String?): HelperAnswer? = withContext(Dispatchers.IO) {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeString(app)
            binder.transact(IBinder.FIRST_CALL_TRANSACTION + command.ordinal, data, reply, 0)
            HelperAnswer.entries.getOrNull(reply.readInt())
        } catch (_: DeadObjectException) {
            null
        } finally {
            data.recycle()
            reply.recycle()
        }
    }
}

/**
 * Where the helper comes to meet Sidr. Exported, because it is another uid; only the `adb` shell is heard, and a process
 * that already has those rights gains nothing here. It holds no data.
 */
class HelperLinkProvider : ContentProvider() {
    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        if (Binder.getCallingUid() != ShellContext.UID || method != MEET) return null
        HelperLink.meet(extras?.getBinder(HELPER) ?: return null)
        return Bundle().apply { putBinder(SIDR, token) }
    }

    override fun onCreate(): Boolean = true
    override fun query(uri: Uri, projection: Array<String>?, selection: String?, selectionArgs: Array<String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?): Int = 0

    internal companion object {
        const val MEET = "meet"
        const val HELPER = "helper"
        const val SIDR = "sidr"
        private val token = Binder()

        fun authority(sidr: String) = "$sidr.hiddenscreen"
    }
}
