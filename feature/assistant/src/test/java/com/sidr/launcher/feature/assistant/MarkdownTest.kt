package com.sidr.launcher.feature.assistant

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.sidr.launcher.core.ui.theme.SidrTheme
import org.commonmark.ext.autolink.AutolinkExtension
import org.commonmark.parser.Parser
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MarkdownTest {
    @get:Rule val compose = createComposeRule()

    private fun inline(markdown: String) = buildAnnotatedString {
        val parser = Parser.builder().extensions(listOf(AutolinkExtension.create())).build()
        appendInline(parser.parse(markdown).firstChild, SpanStyle(), SpanStyle())
    }

    private fun links(markdown: String) =
        inline(markdown).run { getLinkAnnotations(0, length) }.map { (it.item as LinkAnnotation.Url).url }

    @Test fun `every kind of block is shown without its marks`() {
        val reply = """
            # Title
            Some **bold** and `code`

            - bullet
              1. nested

            > quote

            ```kotlin
            val x = 1
            ```

            | Head | Other |
            |---|---|
            | cell | ~~gone~~ |

            <b>html</b>
        """.trimIndent()
        compose.setContent { SidrTheme(darkTheme = true) { Markdown(reply) } }

        listOf(
            "Title", "Some bold and code", "•", "bullet", "1.", "nested", "quote", "kotlin", "val x = 1", "Head", "cell", "gone",
            "<b>html</b>",
        ).forEach { compose.onNodeWithText(it).assertExists(it) }
    }

    @Test fun `only web addresses are links, and an image is one too`() {
        assertEquals(listOf("https://a.b/c"), links("[text](https://a.b/c)"))
        assertEquals(listOf("https://a.b"), links("see https://a.b now"))
        assertEquals(listOf("https://a.b/i.png"), links("![picture](https://a.b/i.png)"))
        assertEquals("https://a.b/i.png", inline("![](https://a.b/i.png)").text)
        listOf("intent://x#Intent;end", "tel:123", "file:///sdcard/x", "javascript:alert(1)", "sidr://x").forEach {
            assertEquals(it, emptyList<String>(), links("[text]($it)"))
            assertEquals("text", inline("[text]($it)").text)
        }
    }

    /** A reply is drawn at every step of its arrival, and it may be anything. */
    @Test fun `an unfinished or a hostile reply is drawn`() {
        val whole = "1. **a [b](https://c\n\n```\ncode\n\n| a | b |\n|---|---|\n| c |"
        val replies = (0..whole.length).map(whole::take) + listOf("> ".repeat(5_000) + "x", "- ".repeat(5_000) + "x", "*a **b ".repeat(2_000),
            "|a".repeat(1_000) + "|\n" + "|-".repeat(1_000) + "|\n|x|")
        var reply by mutableStateOf("")
        compose.setContent { SidrTheme(darkTheme = true) { Markdown(reply) } }
        replies.forEach {
            reply = it
            compose.waitForIdle()
        }
    }
}
