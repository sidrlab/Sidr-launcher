package com.sidr.launcher.data.aicloud

import com.sidr.launcher.domain.ai.AiError
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import java.io.EOFException
import java.io.IOException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException

/**
 * The one way to build an HTTP client for the AI provider — the chat's and the bridge's alike: every connection goes
 * through [PostQuantumTls] or is not made (`PostQuantumEgressGuardTest`). The factory is read per connection, so building
 * the client loads nothing native. No whole-request timeout: it would abort a long but legitimate stream.
 */
fun aiHttpClient(socketTimeoutMs: Long): HttpClient = HttpClient(Android) {
    engine { sslManager = { it.sslSocketFactory = PostQuantumTls.socketFactory } }
    install(HttpTimeout) {
        connectTimeoutMillis = 15_000
        socketTimeoutMillis = socketTimeoutMs
    }
}

/**
 * A connection that failed: refused as insecure (no post-quantum key exchange, or a certificate not accepted), or simply
 * broken — a peer that vanishes during the handshake is reported as an [SSLHandshakeException] caused by an [EOFException].
 */
internal fun IOException.toAiError(): AiError = when {
    this is SSLPeerUnverifiedException || (this is SSLHandshakeException && cause !is EOFException) -> AiError.InsecureTransport
    else -> AiError.Network(detail = this::class.simpleName)
}
