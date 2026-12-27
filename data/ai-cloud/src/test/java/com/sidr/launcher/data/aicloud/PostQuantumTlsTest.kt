package com.sidr.launcher.data.aicloud

import com.sidr.launcher.domain.ai.AiError
import org.conscrypt.Conscrypt
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.EOFException
import java.security.KeyStore
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManagerFactory

/** Real handshakes against a server in this process: the post-quantum key exchange, or no connection at all. */
class PostQuantumTlsTest {
    private val password = "testonly".toCharArray()
    private val store = KeyStore.getInstance("PKCS12").apply {
        load(checkNotNull(PostQuantumTlsTest::class.java.getResourceAsStream("/localhost-test-only.p12")), password)
    }
    private val trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(store) }.trustManagers
    private val servers = mutableListOf<SSLServerSocket>()

    @After fun close() = servers.forEach { it.close() }

    /** A server that speaks only [groups] and [protocol]; completes with the first byte a client sends it. */
    private fun server(groups: String, protocol: String = "TLSv1.3"): Pair<Int, CompletableFuture<Int>> {
        val keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(store, password) }.keyManagers
        val context = SSLContext.getInstance("TLSv1.3", Conscrypt.newProvider()).apply { init(keys, null, null) }
        val listening = context.serverSocketFactory.createServerSocket(0) as SSLServerSocket
        servers += listening
        val received = CompletableFuture<Int>()
        Thread {
            try {
                (listening.accept() as SSLSocket).use { socket ->
                    socket.enabledProtocols = arrayOf(protocol)
                    socket.sslParameters = socket.sslParameters.also { Conscrypt.setNamedGroups(socket, arrayOf(groups)) }
                    received.complete(socket.inputStream.read())
                }
            } catch (e: Exception) {
                received.completeExceptionally(e)
            }
        }.apply { isDaemon = true }.start()
        return listening.localPort to received
    }

    private fun connect(port: Int): SSLSocket =
        (PostQuantumTls.create(trust).createSocket("localhost", port) as SSLSocket).apply { soTimeout = 10_000 }

    @Test fun `a server with ML-KEM is reached over TLS 1_3 and that key exchange`() {
        val (port, received) = server(PostQuantumTls.KEY_EXCHANGE)
        connect(port).use { socket ->
            socket.startHandshake()
            assertEquals("X25519MLKEM768", Conscrypt.getGroupName(socket))
            assertEquals("TLSv1.3", socket.session.protocol)
            socket.outputStream.write(7)
            assertEquals(7, received.get(10, TimeUnit.SECONDS))
        }
    }

    @Test fun `a server with only a classical key exchange gets no connection and not one byte`() {
        val (port, received) = server("X25519")
        connect(port).use { socket -> assertThrows(SSLHandshakeException::class.java) { socket.startHandshake() } }
        assertFalse(runCatching { received.get(10, TimeUnit.SECONDS) }.isSuccess)
    }

    @Test fun `a server stuck on TLS 1_2 gets no connection`() {
        val (port, received) = server("X25519", protocol = "TLSv1.2")
        connect(port).use { socket -> assertThrows(SSLHandshakeException::class.java) { socket.startHandshake() } }
        assertFalse(runCatching { received.get(10, TimeUnit.SECONDS) }.isSuccess)
    }

    @Test fun `a refused connection is insecure, a broken one is the network`() {
        val broken = SSLHandshakeException("Connection closed by peer").apply { initCause(EOFException()) }
        assertEquals(AiError.InsecureTransport, SSLHandshakeException("HANDSHAKE_FAILURE").toAiError())
        assertEquals(AiError.InsecureTransport, SSLPeerUnverifiedException("Hostname not verified").toAiError())
        assertEquals(AiError.Network("SSLHandshakeException"), broken.toAiError())
    }
}
