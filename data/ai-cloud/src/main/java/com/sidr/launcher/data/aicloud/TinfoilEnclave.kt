package com.sidr.launcher.data.aicloud

import com.sidr.launcher.domain.ai.EnclaveProviders
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import sh.tinfoil.go.mobile.Mobile
import java.time.Instant

/**
 * Tinfoil: its router runs in an enclave and checks the model's enclave itself before handing a request on. The proof is
 * judged by Tinfoil's own verifier (`TinfoilGo.aar`): roots of trust inside, no network. Loaded on the first request to
 * this host, never at startup.
 */
internal object TinfoilEnclave : Enclave {
    /** Who must have built the server. Repository and project are the old and the new form of one signature; either counts. */
    private const val ROUTER = "tinfoilsh/confidential-model-router"

    private val verifier by lazy { Mobile.newVerifier("") }

    override val host: String = EnclaveProviders.TINFOIL
    override fun newNonce(): ByteArray = Mobile.newNonce()
    override fun proofUrl(nonce: ByteArray): String = Mobile.attestationURL(host, "", nonce)
    override fun judge(proof: ByteArray, nonce: ByteArray): AttestedKey =
        readTinfoilVerdict(verifier.verify(proof, nonce, ROUTER, ROUTER))
}

private const val VERDICT_SCHEMA = "3"
private const val REPORT_SCHEMA = "1"
private const val TLS_KEY = "https://tinfoil.sh/key/spki-fp-sha256/v1"
private const val HYBRID_KEY = "https://tinfoil.sh/key/mlkem768-x25519-hpke/v1"
private val SHA256_HEX = Regex("[0-9a-f]{64}")

/** The keys an accepted document may carry and their formats; the verifier leaves this check to its caller. */
private val KEY_FORMATS = mapOf(
    "tls" to setOf(TLS_KEY),
    "hpke" to setOf("https://tinfoil.sh/key/x25519-hpke/v1", HYBRID_KEY),
    "hpke-pq" to setOf(HYBRID_KEY),
)

/** The verifier answers a rejection as JSON too, not only by throwing: everything not recognised here is a refusal. */
internal fun readTinfoilVerdict(verdict: String): AttestedKey {
    val root = Json.parseToJsonElement(verdict).jsonObject
    val report = root.getValue("report").jsonObject
    demand(root.schema() == VERDICT_SCHEMA && report.schema() == REPORT_SCHEMA, "unknown schema")
    demand(root["error"].isAbsent(), "rejected")
    val facts = report.getValue("verified_facts").jsonObject
    val keys = facts.getValue("crypto_material").jsonArray.map { it.jsonObject }
    keys.forEach { key ->
        val formats = KEY_FORMATS[key.text("id")]
        demand(formats == null || key.text("format") in formats, "unknown key format")
    }
    val tls = keys.single { it.text("id") == "tls" }.text("data")
    demand(SHA256_HEX.matches(tls), "not a key fingerprint")
    return AttestedKey(tls, Instant.parse(facts.text("freshness_expires_at")))
}

private fun JsonObject.schema(): String = getValue("schema_version").jsonPrimitive.content
private fun JsonObject.text(name: String): String = getValue(name).jsonPrimitive.content
private fun JsonElement?.isAbsent(): Boolean = this == null || this == JsonNull
private fun demand(holds: Boolean, otherwise: String) {
    if (!holds) throw EnclaveUnverifiedException(otherwise)
}
