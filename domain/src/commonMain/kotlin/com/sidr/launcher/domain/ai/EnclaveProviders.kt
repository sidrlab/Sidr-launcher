package com.sidr.launcher.domain.ai

/**
 * The providers whose connection ends inside an enclave (TEE), so that neither a middleman nor the company behind the
 * model reads the text. For these hosts the proof is mandatory: no proof, no request ([AiError.EnclaveUnverified]).
 * One list for the channel that checks and the screen that names it — they must not disagree.
 */
object EnclaveProviders {
    const val TINFOIL = "inference.tinfoil.sh"

    /** The host compared whole; its case and a trailing dot name the same server. */
    fun isEnclave(host: String?, enclave: String = TINFOIL): Boolean = host?.removeSuffix(".").equals(enclave, ignoreCase = true)
}
