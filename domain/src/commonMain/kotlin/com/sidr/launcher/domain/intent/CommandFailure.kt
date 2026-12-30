package com.sidr.launcher.domain.intent

/**
 * A technical failure named, not worded (I18N-1). Display-safe by construction: a failure
 * carries no message, so no stack trace or PII can ride along in one.
 */
sealed interface CommandFailure {
    /** "Something went wrong. Please try again." */
    data object Generic : CommandFailure
    /** The app could not be opened. */
    data object CantOpenApp : CommandFailure
    /** No app to handle the search. */
    data object NoSearchApp : CommandFailure
    /** The URL could not be opened. */
    data object CantOpenUrl : CommandFailure
    /** No app store to handle the request. */
    data object NoStoreApp : CommandFailure
}
