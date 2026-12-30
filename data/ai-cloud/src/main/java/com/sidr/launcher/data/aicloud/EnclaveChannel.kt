package com.sidr.launcher.data.aicloud

import com.sidr.launcher.domain.ai.EnclaveProviders
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.net.IDN
import java.net.Socket
import java.net.URLDecoder
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.time.Instant
import javax.net.ssl.SSLEngine
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509ExtendedTrustManager

/**
 * A provider whose TLS ends inside an enclave, and how its proof is judged. An interface because a JVM cannot load the
 * Android verifier, and because a second provider is one more implementation.
 */
internal interface Enclave {
    val host: String

    /** A one-time number: the proof must answer it, so an old proof cannot be replayed. */
    fun newNonce(): ByteArray

    fun proofUrl(nonce: ByteArray): String

    /** The key the enclave proved it holds. Anything but a complete proof throws. */
    fun judge(proof: ByteArray, nonce: ByteArray): AttestedKey
}

/** [spkiSha256]: lower-case hex SHA-256 of the certificate's public key (SPKI), good until [expiresAt]. */
internal data class AttestedKey(val spkiSha256: String, val expiresAt: Instant)

/** The enclave did not prove itself; nothing was sent to it. */
internal class EnclaveUnverifiedException(message: String, cause: Throwable? = null) : IOException(message, cause)

/** The server showed another key than the proven one. Raised inside the handshake, before a byte of the request. */
internal class EnclaveKeyMismatch : CertificateException("the server's key is not the one its enclave proved")

/**
 * The connection to one enclave: first the proof, then a [PostQuantumTls] connection that accepts only the proven key.
 *
 * **Fail-closed.** [socketFactory] exists only while a proof is valid, so no request — whatever path brought it — reaches
 * the host without one. There is no fallback to an ordinary connection, and none may be added.
 *
 * The proof is kept in memory until it expires. The provider replaces its server almost daily, and the key with it: a
 * mismatch asks for one new proof and tries once more. That repeats nothing — the first try ended before the request.
 */
internal class EnclaveChannel(
    private val enclave: Enclave,
    private val platformTrust: () -> Array<TrustManager> = PostQuantumTls::platformTrust,
    private val now: () -> Instant = Instant::now,
    private val fetchProof: suspend (url: String) -> ByteArray,
) {
    private class Proven(val key: AttestedKey, val socketFactory: SSLSocketFactory)

    private val proving = Mutex()

    @Volatile private var proven: Proven? = null

    /**
     * Judged by the name Android will connect to, not by the one typed: it decodes and normalises the host first, so an
     * address pasted with an invisible character would otherwise reach the enclave as an ordinary, unproven one.
     */
    fun covers(host: String): Boolean = EnclaveProviders.isEnclave(asAndroidReads(host), enclave.host)

    /** One factory per proof: a session or a pooled connection made under another key is never reused. */
    val socketFactory: SSLSocketFactory
        get() = valid()?.socketFactory ?: throw EnclaveUnverifiedException("no valid proof")

    suspend fun <T> withProof(send: suspend () -> T): T {
        val used = prove(notThis = null)
        return try {
            send()
        } catch (e: IOException) {
            if (!e.isCausedBy<EnclaveKeyMismatch>()) throw e
            prove(notThis = used)
            send()
        }
    }

    private fun valid(): Proven? = proven?.takeIf { now() < it.key.expiresAt }

    /** The valid proof, or a new one; [notThis] has just been refused by the server. Requests in parallel share one. */
    private suspend fun prove(notThis: Proven?): Proven = proving.withLock {
        valid()?.takeIf { it !== notThis }?.let { return it }
        val nonce = refusingAnyFailure { enclave.newNonce() }
        val proof = fetchProof(refusingAnyFailure { enclave.proofUrl(nonce) })
        refusingAnyFailure {
            val key = enclave.judge(proof, nonce)
            Proven(key, PostQuantumTls.create(arrayOf(PinnedTrust(platformTrust(), key.spkiSha256))))
        }.also { proven = it }
    }

    /** A verifier that rejects, breaks or cannot be loaded ([LinkageError]) is one and the same answer: no. */
    private fun <T> refusingAnyFailure(step: () -> T): T = try {
        step()
    } catch (e: Exception) {
        refuse(e)
    } catch (e: LinkageError) {
        refuse(e)
    }

    private fun refuse(cause: Throwable): Nothing {
        proven = null
        throw cause as? EnclaveUnverifiedException ?: EnclaveUnverifiedException("the proof was not accepted", cause)
    }
}

/** The platform's judgement of the certificate first, then the proven key; both inside the handshake. */
private class PinnedTrust(platform: Array<TrustManager>, private val spkiSha256: String) : X509ExtendedTrustManager() {
    private val platform = platform.filterIsInstance<X509ExtendedTrustManager>().single()

    private fun requireProvenKey(chain: Array<X509Certificate>) {
        if (spkiSha256(chain[0]) != spkiSha256) throw EnclaveKeyMismatch()
    }

    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String, socket: Socket) {
        platform.checkServerTrusted(chain, authType, socket)
        requireProvenKey(chain)
    }

    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String, engine: SSLEngine) {
        platform.checkServerTrusted(chain, authType, engine)
        requireProvenKey(chain)
    }

    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
        platform.checkServerTrusted(chain, authType)
        requireProvenKey(chain)
    }

    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String, socket: Socket) = refuseClient()
    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String, engine: SSLEngine) = refuseClient()
    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = refuseClient()
    override fun getAcceptedIssuers(): Array<X509Certificate> = platform.acceptedIssuers

    private fun refuseClient(): Nothing = throw CertificateException("this side is the client")
}

/** As `HttpUrl.canonicalizeHost` does. A name it cannot read stays as typed: Android refuses to connect to it. */
private fun asAndroidReads(host: String): String = try {
    IDN.toASCII(URLDecoder.decode(host, "UTF-8"))
} catch (_: IllegalArgumentException) {
    host
}

internal fun spkiSha256(certificate: X509Certificate): String =
    MessageDigest.getInstance("SHA-256").digest(certificate.publicKey.encoded).joinToString("") { "%02x".format(it) }

internal inline fun <reified T : Throwable> Throwable.isCausedBy(): Boolean =
    generateSequence(this) { it.cause }.take(8).any { it is T }
