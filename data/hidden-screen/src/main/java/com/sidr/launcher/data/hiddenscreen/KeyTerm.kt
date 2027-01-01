package com.sidr.launcher.data.hiddenscreen

import android.content.ContentResolver
import android.provider.Settings
import com.sidr.launcher.domain.result.OperationResult
import com.sidr.launcher.domain.security.SecretKey
import com.sidr.launcher.domain.security.SecureSecretStore

/**
 * The phone forgets a paired key seven days after its code, and an entry over Wi-Fi does not prolong that: a later restart
 * would ask for the code again. While Sidr has the rights the term is off, for the keys of computers too; then the
 * person's own value comes back. It is kept beside the key, because the two live and go together.
 */
internal class KeyTerm(private val settings: ContentResolver, private val secrets: SecureSecretStore) {

    /** What is saved first is what can be given back, so without it the term stays as it is. */
    suspend fun lift() {
        val theirs = Settings.Global.getString(settings, TERM)
        if (theirs == NO_TERM) return
        if (secrets.put(THEIRS, theirs.orEmpty()) is OperationResult.Success) Settings.Global.putString(settings, TERM, NO_TERM)
    }

    /** A value the person has set meanwhile is newer than the saved one and stays. */
    suspend fun giveBack() {
        val theirs = (secrets.get(THEIRS) as? OperationResult.Success)?.value ?: return
        if (Settings.Global.getString(settings, TERM) == NO_TERM) Settings.Global.putString(settings, TERM, theirs.ifEmpty { null })
        secrets.remove(THEIRS)
    }

    internal companion object {
        const val TERM = "adb_allowed_connection_time"
        const val NO_TERM = "0"
        private val THEIRS = SecretKey("adb_key_term")
    }
}
