package com.sidr.launcher.feature.assistant

import com.sidr.launcher.domain.chat.ChatId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The chat the user was in when they left the assistant, so that coming back goes on with it: a new chat is kept nowhere until
 * its first question. Lives as long as the process; after that the latest chat opens.
 */
@Singleton
class OpenedChat @Inject constructor() {
    /** `null` until the assistant was opened. */
    internal var last: Opened? = null

    /** [id] is `null` for a new chat. */
    internal data class Opened(val id: ChatId?)
}
