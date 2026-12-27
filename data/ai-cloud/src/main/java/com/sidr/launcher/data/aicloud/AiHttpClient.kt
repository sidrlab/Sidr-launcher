package com.sidr.launcher.data.aicloud

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout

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
