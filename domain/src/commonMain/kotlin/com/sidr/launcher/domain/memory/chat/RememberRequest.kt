package com.sidr.launcher.domain.memory.chat

/**
 * «Запомни, что…» — the user's request to keep a fact, recognized on the device from their own message and never from a reply.
 * It is the beginning of the message; in Turkish, whose verb comes last, its end as well. All languages are tried whatever the
 * app's is. Pure text: whether the fact is kept is [ChatMemory]'s answer.
 */
object RememberRequest {
    private const val END = "(?!\\p{L})"

    /** «Remember when…» and «Remember that film?» are not requests: English needs one of these words and no question mark. */
    private val ENGLISH = Regex(
        "^(?:please,?\\s+)?remember(?:\\s+that$END|(?:\\s+this)?\\s*[:,]|(?=\\s+(?:my|our|i|we)$END))",
        RegexOption.IGNORE_CASE,
    )
    private val RUSSIAN = Regex(
        "^(?:пожалуйста,?\\s+)?запомни(?:те)?$END(?:,?\\s+пожалуйста$END)?(?:\\s+это$END)?\\s*[:,]?\\s*(?:что$END)?",
        RegexOption.IGNORE_CASE,
    )
    private val TURKISH = Regex(
        "^(?:lütfen,?\\s+)?(?:[şb]unu\\s+)?(?:unutma|hatırla|aklında\\s+tut)$END(?:\\s+ki$END|\\s*[:,])",
        RegexOption.IGNORE_CASE,
    )
    private val TURKISH_LAST = Regex("(?:(?:[şb]unu|onu)\\s+)?(?:unutma|aklında\\s+tut)[\\s.!]*$", RegexOption.IGNORE_CASE)

    /** The fact [message] asks to remember, on one line; `null` when it asks for none. */
    fun factIn(message: String): String? {
        val text = message.trim()
        val english = ENGLISH.find(text)
        val fact = when {
            english != null -> if (text.endsWith("?")) null else text.substring(english.range.last + 1)
            else -> (RUSSIAN.find(text) ?: TURKISH.find(text))?.let { text.substring(it.range.last + 1) } ?: beforeLastVerb(text)
        }
        return fact?.onOneLine()?.takeIf { line -> line.any { it.isLetterOrDigit() } }
    }

    private fun beforeLastVerb(text: String): String? {
        val before = TURKISH_LAST.find(text)?.let { text.substring(0, it.range.first) } ?: return null
        return before.takeUnless { it.lastOrNull()?.isLetterOrDigit() == true }?.trimEnd { it.isWhitespace() || it in ",.;:" }
    }
}

/** A fact is one line of the list that is shown and sent. */
fun String.onOneLine(): String = trim().replace(Regex("\\s+"), " ")
