package com.sidr.launcher.data.aicloud

import org.conscrypt.Conscrypt
import java.net.InetAddress
import java.net.Socket
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory

/**
 * TLS for everything that goes to the AI provider (owner, 2026-12-27: replies travel under post-quantum encryption).
 *
 * **Fail-closed.** A socket offers one key exchange, [KEY_EXCHANGE] (ML-KEM-768 with X25519), and one protocol, TLS 1.3 —
 * so a server without it cannot be talked to at all: the handshake fails before a byte of the request is sent. There is no
 * fallback to classical key exchange, and none may be added silently.
 *
 * **What it protects:** the text on its way, a recording of the traffic kept for a future quantum computer included. The
 * provider itself reads the text — it has to, to answer. The server's certificate is still a classical signature: that
 * matters to an attacker acting during the connection, not to a recording.
 *
 * Certificates are judged by the platform's own trust manager, so `network_security_config` stays in force.
 */
object PostQuantumTls {
    const val KEY_EXCHANGE = "X25519MLKEM768"
    private const val PROTOCOL = "TLSv1.3"

    /** Built on the first connection: the native library is not loaded at startup. */
    val socketFactory: SSLSocketFactory by lazy { create(platformTrust()) }

    internal fun platformTrust(): Array<TrustManager> =
        TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
            .apply { init(null as java.security.KeyStore?) }
            .trustManagers

    internal fun create(trust: Array<TrustManager>): SSLSocketFactory {
        val provider = Conscrypt.newProviderBuilder().provideTrustManager(false).build()
        val context = SSLContext.getInstance(PROTOCOL, provider).apply { init(null, trust, null) }
        val factory = context.socketFactory.also { Conscrypt.setNamedGroups(it, arrayOf(KEY_EXCHANGE)) }
        return OnlyTls13(factory)
    }

    /** TLS 1.2 has key exchanges that ignore the group list, so every socket is held to 1.3. */
    private class OnlyTls13(private val inner: SSLSocketFactory) : SSLSocketFactory() {
        private fun Socket.held(): Socket = apply { (this as SSLSocket).enabledProtocols = arrayOf(PROTOCOL) }

        override fun getDefaultCipherSuites(): Array<String> = inner.defaultCipherSuites
        override fun getSupportedCipherSuites(): Array<String> = inner.supportedCipherSuites
        override fun createSocket(): Socket = inner.createSocket().held()
        override fun createSocket(s: Socket, host: String, port: Int, autoClose: Boolean): Socket =
            inner.createSocket(s, host, port, autoClose).held()
        override fun createSocket(host: String, port: Int): Socket = inner.createSocket(host, port).held()
        override fun createSocket(host: String, port: Int, localHost: InetAddress, localPort: Int): Socket =
            inner.createSocket(host, port, localHost, localPort).held()
        override fun createSocket(host: InetAddress, port: Int): Socket = inner.createSocket(host, port).held()
        override fun createSocket(address: InetAddress, port: Int, localAddress: InetAddress, localPort: Int): Socket =
            inner.createSocket(address, port, localAddress, localPort).held()
    }
}
