package com.sidr.launcher.domain.intent

/**
 * Why the model gave no usable answer: a wrong key, a wrong model,
 * a dead endpoint and "the model answered prose" must not fold into one silent "unknown command". Each
 * is said as what it is; the feature layer picks the sentence.
 */
enum class ModelUnavailableReason { CREDENTIALS, REQUEST_REJECTED, ENCLAVE_UNVERIFIED, PROVIDER_FAILING, TIMED_OUT, NETWORK, UNREADABLE }
