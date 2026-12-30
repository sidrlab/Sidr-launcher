package com.sidr.launcher.feature.launcher

import com.sidr.launcher.domain.intent.CommandMessage

/** The model's [question] about [command] — the user's own words so far, to which the answer is appended. */
data class Clarification(val command: String, val question: CommandMessage.Verbatim)
