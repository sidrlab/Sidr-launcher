package com.sidr.launcher.data.aicloud

import com.sidr.launcher.domain.ai.AiError
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.conscrypt.Conscrypt
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException
import java.net.UnknownHostException
import java.security.KeyStore
import java.security.cert.X509Certificate
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManagerFactory

/** The real client against a real TLS server in this process; only the judge of the proof is a fake. */
class EnclaveChannelTest {
    private val password = "testonly".toCharArray()
    private val store = KeyStore.getInstance("PKCS12").apply {
        load(checkNotNull(EnclaveChannelTest::class.java.getResourceAsStream("/localhost-test-only.p12")), password)
    }
    private val trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(store) }.trustManagers
    private val serverKey = spkiSha256(store.getCertificate(store.aliases().nextElement()) as X509Certificate)
    private val otherKey = "0".repeat(64)

    private val received = CopyOnWriteArrayList<String>()
    @Volatile private var answers = true
    private val server = listen()
    private val url = "https://localhost:${server.localPort}/v1/chat/completions"

    private var clock = Instant.parse("2026-12-30T00:00:00Z")
    private val fetched = CopyOnWriteArrayList<String>()

    @After fun close() = server.close()

    /** Records the body of every request that gets through the handshake; drops the connection instead of answering unless [answers]. */
    private fun listen(): SSLServerSocket {
        val keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(store, password) }.keyManagers
        val context = SSLContext.getInstance("TLSv1.3", Conscrypt.newProvider()).apply { init(keys, null, null) }
        val listening = context.serverSocketFactory.createServerSocket(0) as SSLServerSocket
        Thread {
            while (!listening.isClosed) runCatching {
                (listening.accept() as SSLSocket).use { socket ->
                    Conscrypt.setNamedGroups(socket, arrayOf(PostQuantumTls.KEY_EXCHANGE))
                    val input = socket.inputStream.bufferedReader()
                    val length = generateSequence { input.readLine()?.takeIf { it.isNotEmpty() } }.toList()
                        .first { it.startsWith("Content-Length:", ignoreCase = true) }.substringAfter(':').trim().toInt()
                    received += CharArray(length).also { input.read(it) }.concatToString()
                    if (answers) socket.outputStream.write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok".toByteArray())
                }
            }
        }.apply { isDaemon = true }.start()
        return listening
    }

    /** Proves [keys] one after another, the last one from then on. */
    private fun channel(
        vararg keys: String,
        host: String = "localhost",
        judge: (String) -> AttestedKey = { AttestedKey(it, clock.plusSeconds(60)) },
        fetch: (String) -> Unit = {},
    ) = EnclaveChannel(
        enclave = object : Enclave {
            override val host = host
            override fun newNonce() = byteArrayOf(fetched.size.toByte())
            override fun proofUrl(nonce: ByteArray) = "proof/${nonce[0]}"
            override fun judge(proof: ByteArray, nonce: ByteArray): AttestedKey {
                assertEquals("the proof answers the number it was asked with", "proof/${nonce[0]}", proof.decodeToString())
                return judge(keys[minOf(nonce[0].toInt(), keys.lastIndex)])
            }
        },
        platformTrust = { trust },
        now = { clock },
        fetchProof = { fetch(it); fetched += it; it.toByteArray() },
    )

    private fun send(channel: EnclaveChannel, text: String = "secret"): String =
        aiHttpClient(5_000, channel).use { client -> runBlocking { client.post(url) { setBody(text) }.bodyAsText() } }

    private fun refusal(channel: EnclaveChannel): AiError = assertThrows(IOException::class.java) { send(channel) }.toAiError()

    @Test fun `the text reaches the server whose key was proven, on one proof for many requests`() {
        val channel = channel(serverKey)

        assertEquals("ok", send(channel, "one"))
        assertEquals("ok", send(channel, "two"))

        assertEquals(listOf("one", "two"), received)
        assertEquals(listOf("proof/0"), fetched)
    }

    @Test fun `a server with another key gets nothing, after one more proof and one more try`() {
        assertEquals(AiError.EnclaveUnverified, refusal(channel(otherKey)))

        assertEquals(emptyList<String>(), received)
        assertEquals(listOf("proof/0", "proof/1"), fetched)
    }

    @Test fun `a replaced server is proven anew and gets the text once`() {
        assertEquals("ok", send(channel(otherKey, serverKey)))

        assertEquals(listOf("secret"), received)
        assertEquals(listOf("proof/0", "proof/1"), fetched)
    }

    @Test fun `a connection lost after the text was sent is an error, not a second sending`() {
        answers = false
        val channel = channel(serverKey)

        assertThrows(IOException::class.java) { send(channel) }
        assertEquals(listOf("secret"), received)
        assertEquals(listOf("proof/0"), fetched)
    }

    @Test fun `a proof that is rejected, or a verifier that cannot be loaded, sends nothing`() {
        listOf(IllegalStateException("verification error"), UnsatisfiedLinkError("libgojni.so")).forEach { failure ->
            assertEquals("$failure", AiError.EnclaveUnverified, refusal(channel(serverKey, judge = { throw failure })))
        }
        assertEquals(emptyList<String>(), received)
    }

    @Test fun `no network while asking for the proof is said as the network, and sends nothing`() {
        val offline = channel(serverKey, fetch = { throw UnknownHostException() })

        assertThrows(UnknownHostException::class.java) { send(offline) }
        assertEquals(emptyList<String>(), received)
    }

    @Test fun `an expired proof is asked for again, and one expired on arrival opens nothing`() {
        val channel = channel(serverKey)
        send(channel)
        clock = clock.plusSeconds(60)
        send(channel)
        assertEquals(listOf("proof/0", "proof/1"), fetched)

        assertEquals(AiError.EnclaveUnverified, refusal(channel(serverKey, judge = { AttestedKey(it, clock) })))
        assertEquals(2, received.size)
    }

    @Test fun `requests in parallel share one proof`() {
        aiHttpClient(5_000, channel(serverKey)).use { client ->
            runBlocking { List(4) { async { client.post(url) { setBody("$it") }.bodyAsText() } }.awaitAll() }
        }
        assertEquals(setOf("0", "1", "2", "3"), received.toSet())
        assertEquals(listOf("proof/0"), fetched)
    }

    /**
     * Android decodes and normalises the host before it connects (`HttpUrl.canonicalizeHost`), so these all reach the
     * enclave. Asked of [EnclaveChannel.covers]: the desktop's client connects to the name as typed.
     */
    @Test fun `a host that Android reads as the enclave's needs the proof, however it is written`() {
        val channel = channel(serverKey, host = "inference.tinfoil.sh")

        listOf(
            "inference.tinfoil.sh\u200B", "inference.\u00ADtinfoil.sh", "\uFEFFinference.tinfoil.sh", "inference\u3002tinfoil\u3002sh",
            "\uFF49nference.tinfoil.sh", "inference.tinfoil%2Esh", "inference.tinfoil.sh%E2%80%8B",
        ).forEach { assertEquals(it, true, channel.covers(it)) }
        listOf("inference.tinfoil.sh%", "\u0440\u0444.example", "[::1]", "").forEach { assertEquals(it, false, channel.covers(it)) }
    }

    @Test fun `without a proof there is no way to open a connection at all`() {
        assertThrows(EnclaveUnverifiedException::class.java) { channel(serverKey).socketFactory }
    }

    @Test fun `another provider is not asked for a proof`() {
        val channel = channel(serverKey, host = "inference.tinfoil.sh")

        assertEquals(false, channel.covers("localhost"))
        listOf("inference.tinfoil.sh", "Inference.Tinfoil.SH", "inference.tinfoil.sh.").forEach { assertEquals(it, true, channel.covers(it)) }
        listOf("inference.tinfoil.sh.example.com", "tinfoil.sh", "xinference.tinfoil.sh").forEach { assertEquals(it, false, channel.covers(it)) }
        // localhost's certificate is unknown to the platform: the ordinary channel, with the ordinary refusal.
        assertEquals(AiError.InsecureTransport, refusal(channel))
        assertEquals(emptyList<String>(), fetched)
    }
}
