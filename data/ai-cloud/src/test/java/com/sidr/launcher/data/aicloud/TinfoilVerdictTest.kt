package com.sidr.launcher.data.aicloud

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.Instant

/** The verdict as the verifier wrote it on the phone on 2026-12-30 (server release v0.0.198), and every way to be less than that. */
class TinfoilVerdictTest {
    private val key = "676b081758ffa14d14f3776ed6168b30686be3280fc9ac6d371af3f4701b7e94"
    private val tls = """{"id":"tls","format":"https://tinfoil.sh/key/spki-fp-sha256/v1","data":"$key"}"""
    private val hpke = """{"id":"hpke","format":"https://tinfoil.sh/key/x25519-hpke/v1","data":"3fa6"}"""
    private val hybrid = """{"id":"hpke-pq","format":"https://tinfoil.sh/key/mlkem768-x25519-hpke/v1","data":"4b00"}"""

    private fun verdict(schema: Int = 3, report: Int = 1, facts: String = "verified_facts", error: String = "", vararg keys: String = arrayOf(tls, hpke, hybrid)) =
        """{"schema_version":$schema,"report":{"schema_version":$report,"$facts":{"config_repo":"tinfoilsh/confidential-model-router",
            "code_tag":"v0.0.198","crypto_material":[${keys.joinToString()}],"freshness_expires_at":"2027-01-04T11:58:27Z"}}$error}"""

    @Test fun `an accepted document gives the proven key and its last moment`() {
        assertEquals(AttestedKey(key, Instant.parse("2027-01-04T11:58:27Z")), readTinfoilVerdict(verdict()))
        assertEquals(key, readTinfoilVerdict(verdict(keys = arrayOf(tls))).spkiSha256)
    }

    @Test fun `anything less is a refusal`() {
        val refused = mapOf(
            "another verdict schema" to verdict(schema = 4),
            "another report schema" to verdict(report = 2),
            "a rejection" to verdict(facts = "partial_facts", error = ""","error":{"layer":"quote","message":"verification error: quote"}"""),
            "facts beside an error" to verdict(error = ""","error":{"layer":"quote","message":"verification error: quote"}"""),
            "facts not verified" to verdict(facts = "partial_facts"),
            "no TLS key" to verdict(keys = arrayOf(hpke, hybrid)),
            "two TLS keys" to verdict(keys = arrayOf(tls, tls)),
            "a TLS key in another format" to verdict(keys = arrayOf(tls.replace("spki-fp-sha256", "spki"))),
            "a key of another length" to verdict(keys = arrayOf(tls.replace(key, key.drop(2)))),
            "a hybrid key in another format" to verdict(keys = arrayOf(tls, hybrid.replace("mlkem768-x25519-hpke", "x25519-hpke"))),
            "no expiry" to verdict().replace("freshness_expires_at", "fresh"),
            "nothing" to "",
        )
        refused.forEach { (what, json) -> assertThrows(what, Exception::class.java) { readTinfoilVerdict(json) } }
    }
}
