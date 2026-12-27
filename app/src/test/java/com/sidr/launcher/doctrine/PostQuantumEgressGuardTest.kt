package com.sidr.launcher.doctrine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Text goes to the AI provider only through `aiHttpClient`, which connects with post-quantum key exchange or not at all
 * (`PostQuantumTlsTest` holds the handshake). This holds the other half: no Android source builds a second way out.
 * Not covered: `:consumer:jvm`, whose JDK client has no ML-KEM — a desktop harness, not the phone.
 */
class PostQuantumEgressGuardTest {
    private val root = File("..").canonicalFile
    private val waysOut = listOf("HttpClient(", "HttpClient {", "openStream(", "openConnection(", "OkHttpClient", "SSLSocketFactory.getDefault", "createSocket(")

    @Test
    fun `the only network client is built in aiHttpClient, over PostQuantumTls`() {
        val hits = root.walkTopDown()
            .onEnter { it.name != "build" && !it.name.startsWith(".") && it != File(root, "consumer") }
            .filter { it.extension == "kt" && ("/src/main/" in it.path || "/src/commonMain/" in it.path) }
            .filter { it.name != "PostQuantumTls.kt" }
            .flatMap { file ->
                file.readLines().map { it.trim() }
                    .filterNot { it.startsWith("*") || it.startsWith("//") || it.startsWith("/*") }
                    .filter { line -> waysOut.any { Regex("(?<![A-Za-z])" + Regex.escape(it)).containsMatchIn(line) } }
                    .map { "${file.name}: $it" }
            }.toList()
        assertEquals(listOf("AiHttpClient.kt: fun aiHttpClient(socketTimeoutMs: Long): HttpClient = HttpClient(Android) {"), hits)

        val client = File(root, "data/ai-cloud/src/main/java/com/sidr/launcher/data/aicloud/AiHttpClient.kt").readText()
        assertTrue("engine { sslManager = { it.sslSocketFactory = PostQuantumTls.socketFactory } }" in client)
    }
}
