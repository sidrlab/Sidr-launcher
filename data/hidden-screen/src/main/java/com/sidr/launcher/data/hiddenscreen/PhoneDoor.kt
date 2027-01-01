package com.sidr.launcher.data.hiddenscreen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.flyfishxu.kadb.Kadb
import com.flyfishxu.kadb.cert.KadbCert
import com.flyfishxu.kadb.cert.KadbPrivateKeyStore
import com.flyfishxu.kadb.exception.AdbPairAuthException
import com.sidr.launcher.data.hiddenscreen.helper.HiddenScreenHelper
import com.sidr.launcher.domain.result.OperationResult
import com.sidr.launcher.domain.security.SecretKey
import com.sidr.launcher.domain.security.SecureSecretStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.NetworkInterface
import javax.net.ssl.SSLProtocolException

/** [AdbDoor] over Android's settings, its service discovery and Kadb. Neither the code nor the key is ever logged. */
internal class PhoneDoor(private val context: Context, private val secrets: SecureSecretStore) : AdbDoor {

    /** Lazy: Kadb and Bouncy Castle are not loaded for a launcher that never uses them. */
    private val keys: KadbCert by lazy { KadbCert.also { it.configure(SecretKeyStore(secrets)) } }

    private val term = KeyTerm(context.contentResolver, secrets)

    override val supported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    override val debuggingOn: Boolean get() = Settings.Global.getInt(context.contentResolver, WIRELESS_DEBUGGING, 0) == 1

    override val usbDebuggingOn: Boolean get() = Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1

    override fun turnDebugging(on: Boolean): Boolean =
        maySwitch() && Settings.Global.putInt(context.contentResolver, WIRELESS_DEBUGGING, if (on) 1 else 0)

    override fun maySwitch(): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    override fun onWifi(): Boolean {
        val networks = context.getSystemService(ConnectivityManager::class.java)
        // All of them: a Wi-Fi without internet is not the active one, and the phone's own `adb` needs no internet.
        @Suppress("DEPRECATION")
        return networks.allNetworks.any { networks.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true }
    }

    override suspend fun hasKey(): Boolean = (secrets.get(KEY) as? OperationResult.Success)?.value != null

    override suspend fun forgetKey() {
        if (maySwitch()) term.giveBack()
        withContext(Dispatchers.IO) { runCatching { keys.clear() } }
    }

    override suspend fun pairingPort(): Int? = port("_adb-tls-pairing._tcp", PAIRING_MS)

    override suspend fun entryPort(): Int? = port("_adb-tls-connect._tcp", ENTRY_MS)

    override suspend fun pair(port: Int, code: String): Boolean = withContext(Dispatchers.IO) {
        try {
            keys.ensureReady()
            Kadb.pair(LOCALHOST, port, code, NAME)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "pairing failed: ${e.javaClass.simpleName}")
            false
        }
    }

    override suspend fun startHelper(port: Int): AdbDoor.Entry = withContext(Dispatchers.IO) {
        try {
            keys.ensureReady()
            Kadb.create(LOCALHOST, port, CONNECT_MS, ANSWER_MS).use { adb ->
                adb.shell("pm grant ${context.packageName} ${Manifest.permission.WRITE_SECURE_SETTINGS}")
                // Some phones keep this permission from `adb` as well; without it debugging could never be turned off again.
                if (!maySwitch()) return@withContext AdbDoor.Entry.NO_PERMISSION
                term.lift()
                adb.shell(helperCommand(context.packageName, context.applicationInfo.sourceDir))
            }
            AdbDoor.Entry.STARTED
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "the entry failed: ${e.javaClass.simpleName}")
            if (keyRefused(e)) AdbDoor.Entry.KEY_REFUSED else AdbDoor.Entry.FAILED
        }
    }

    private suspend fun port(type: String, ms: Long): Int? = withTimeoutOrNull(ms) { ownServices(type).firstOrNull() }?.port

    /** Only what this phone announces about itself: another phone in the same Wi-Fi is not ours. */
    private fun ownServices(type: String): Flow<NsdServiceInfo> = callbackFlow {
        val discovery = context.getSystemService(NsdManager::class.java)
        val own = NetworkInterface.getNetworkInterfaces().toList().flatMap { it.inetAddresses.toList() }.toSet()
        val listener = object : NsdManager.DiscoveryListener {
            override fun onServiceFound(service: NsdServiceInfo) {
                @Suppress("DEPRECATION")
                discovery.resolveService(service, object : NsdManager.ResolveListener {
                    override fun onServiceResolved(resolved: NsdServiceInfo) {
                        if (resolved.host in own) trySend(resolved)
                    }

                    override fun onResolveFailed(failed: NsdServiceInfo, error: Int) = Unit
                })
            }

            override fun onServiceLost(service: NsdServiceInfo) = Unit
            override fun onDiscoveryStarted(type: String) = Unit
            override fun onDiscoveryStopped(type: String) = Unit
            override fun onStartDiscoveryFailed(type: String, error: Int) {
                close()
            }

            override fun onStopDiscoveryFailed(type: String, error: Int) = Unit
        }
        discovery.discoverServices(type, NsdManager.PROTOCOL_DNS_SD, listener)
        awaitClose { runCatching { discovery.stopServiceDiscovery(listener) } }
    }

    /** Kadb asks for its key on a worker thread, where waiting for the store is allowed. */
    private class SecretKeyStore(private val secrets: SecureSecretStore) : KadbPrivateKeyStore {
        override fun readPrivateKeyPem(): ByteArray? =
            runBlocking { (secrets.get(KEY) as? OperationResult.Success)?.value?.encodeToByteArray() }

        override fun writePrivateKeyPemAtomic(privateKeyPem: ByteArray) =
            check(runBlocking { secrets.put(KEY, privateKeyPem.decodeToString()) } is OperationResult.Success)

        override fun clear() = check(runBlocking { secrets.remove(KEY) } is OperationResult.Success)
    }

    internal companion object {
        private const val TAG = "SidrHiddenScreen"
        private const val WIRELESS_DEBUGGING = "adb_wifi_enabled"
        private const val LOCALHOST = "127.0.0.1"

        /** How Sidr is called in the phone's list of paired devices. */
        private const val NAME = "Sidr"
        private const val PAIRING_MS = 180_000L
        private const val ENTRY_MS = 8_000L
        private const val CONNECT_MS = 3_000
        private const val ANSWER_MS = 10_000
        private val KEY = SecretKey("adb_private_key")
        private const val HELPER_NAME = "sidr_hidden"

        /**
         * One helper at a time: an old one left alive would keep its rights after they are revoked. `pkill` does not see it,
         * its name is only in the command line. `setsid` lets it outlive the connection that started it.
         */
        fun helperCommand(sidr: String, apk: String): String =
            "kill \$(pidof $HELPER_NAME) 2> /dev/null; CLASSPATH='$apk' setsid nohup app_process /system/bin --nice-name=$HELPER_NAME " +
                "${HiddenScreenHelper::class.java.name} $sidr '$apk' > /dev/null 2>&1 &"
    }
}

/**
 * The phone refuses an unknown key only after the handshake. There Kadb 2.2.0 passes on what Conscrypt throws;
 * its own exception covers the handshake alone.
 */
internal fun keyRefused(e: Throwable): Boolean =
    generateSequence(e) { it.cause }.any { it is AdbPairAuthException || it is SSLProtocolException }
