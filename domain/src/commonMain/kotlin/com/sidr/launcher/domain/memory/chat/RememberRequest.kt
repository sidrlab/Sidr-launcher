package com.sidr.launcher.domain.memory.chat

/**
 * «Запомни, что…» — the user's request to keep a fact, recognized on the device from their own message and never from a reply.
 * It is the beginning of the message; in Turkish, whose verb comes last, its end as well. All languages are tried whatever the
 * app's is. A question is not a fact: those that end the message are left out. Pure text: whether the fact is kept is
 * [ChatMemory]'s answer.
 */
object RememberRequest {
    private const val END = "(?!\\p{L})"

    /** «Remember when we met» is not a request: English needs one of these words. */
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
    private val TURKISH_KEEP_LAST = Regex("[\\s,.;:]+(?:[şb]unu\\s+)?aklında\\s+tut[\\s.!]*$", RegexOption.IGNORE_CASE)
    private val TURKISH_FORGET_LAST = Regex("\\s+unutma[\\s.!]*$", RegexOption.IGNORE_CASE)

    /** «…olduğunu unutma» is a fact; «…eklemeyi unutma» is «do not forget to», a task. */
    private val TURKISH_FACT = Regex("[dt][ıiuü](?:ğ[ıiuü](?:[mn][ıiuü]z|[mn])|kl[ae]r[ıi]n)[ıiuü]$", RegexOption.IGNORE_CASE)
    private val SENTENCE_END = Regex("[.!?…]\\s|\\n")

    /** The fact [message] asks to remember, on one line; `null` when it asks for none. */
    fun factIn(message: String): String? {
        val text = message.withoutLastQuestions()
        val request = ENGLISH.find(text) ?: RUSSIAN.find(text) ?: TURKISH.find(text)
        val fact = if (request != null) text.substring(request.range.last + 1) else beforeLastVerb(text)
        return fact?.onOneLine()?.takeIf { line -> line.any { it.isLetterOrDigit() } }
    }

    private fun String.withoutLastQuestions(): String {
        var text = trim()
        while (text.endsWith("?")) {
            val before = SENTENCE_END.findAll(text).lastOrNull() ?: return ""
            text = text.substring(0, before.range.first + 1).trim()
        }
        return text
    }

    private fun beforeLastVerb(text: String): String? {
        TURKISH_KEEP_LAST.find(text)?.let { return text.substring(0, it.range.first) }
        return TURKISH_FORGET_LAST.find(text)?.let { text.substring(0, it.range.first) }?.takeIf { TURKISH_FACT.containsMatchIn(it) }
    }
}

/** A fact is one line of the list that is shown and sent. */
fun String.onOneLine(): String = trim().replace(Regex("\\s+"), " ")
