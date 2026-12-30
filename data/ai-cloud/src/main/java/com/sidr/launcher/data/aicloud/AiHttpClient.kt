package com.sidr.launcher.data.aicloud

import com.sidr.launcher.domain.ai.AiError
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.plugin
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.readRawBytes
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import java.io.EOFException
import java.io.IOException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import javax.net.ssl.SSLSocketFactory

/**
 * The one way to build an HTTP client for the AI provider — the chat's and the bridge's alike: every connection goes
 * through [PostQuantumTls] or is not made (`PostQuantumEgressGuardTest`), and to a provider's enclave only through its
 * [EnclaveChannel]. The factory is read per connection, so building the client loads nothing native.
 */
fun aiHttpClient(socketTimeoutMs: Long): HttpClient = aiHttpClient(socketTimeoutMs, tinfoil)

internal fun aiHttpClient(socketTimeoutMs: Long, enclave: EnclaveChannel): HttpClient =
    postQuantumClient(socketTimeoutMs) { host -> if (enclave.covers(host)) enclave.socketFactory else PostQuantumTls.socketFactory }
        .apply {
            plugin(HttpSend).intercept { request ->
                if (enclave.covers(request.url.host)) enclave.withProof { execute(request) } else execute(request)
            }
        }

/** No whole-request timeout: it would abort a long but legitimate stream. */
private fun postQuantumClient(socketTimeoutMs: Long, channel: (host: String) -> SSLSocketFactory): HttpClient = HttpClient(Android) {
    engine { sslManager = { it.sslSocketFactory = channel(it.url.host) } }
    install(HttpTimeout) {
        connectTimeoutMillis = 15_000
        socketTimeoutMillis = socketTimeoutMs
    }
}

/** One for the process: the chat and the bridge share the proof. */
private val tinfoil = EnclaveChannel(TinfoilEnclave, fetchProof = ::fetchProof)

/** Asks for the proof and nothing else: the only client that reaches an enclave's host before it is proven. */
private val proofClient by lazy { postQuantumClient(PROOF_SOCKET_TIMEOUT_MS) { PostQuantumTls.socketFactory } }
private const val PROOF_SOCKET_TIMEOUT_MS = 15_000L

private suspend fun fetchProof(url: String): ByteArray {
    // Not kept alive: a kept connection may still end at the server that has just been replaced.
    val response = proofClient.get(url) { header(HttpHeaders.Connection, "close") }
    if (!response.status.isSuccess()) throw EnclaveUnverifiedException("no proof: http_${response.status.value}")
    return response.readRawBytes()
}

/**
 * A connection that failed: the enclave not proven, refused as insecure (no post-quantum key exchange, or a certificate
 * not accepted), or simply broken — a peer that vanishes during the handshake is reported as an [SSLHandshakeException] caused by an [EOFException].
 */
internal fun IOException.toAiError(): AiError = when {
    isCausedBy<EnclaveUnverifiedException>() || isCausedBy<EnclaveKeyMismatch>() -> AiError.EnclaveUnverified
    this is SSLPeerUnverifiedException || (this is SSLHandshakeException && cause !is EOFException) -> AiError.InsecureTransport
    else -> AiError.Network(detail = this::class.simpleName)
}
