package com.sidr.launcher.feature.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.sidr.launcher.core.ui.component.SidrTerminalAction
import com.sidr.launcher.core.ui.i18n.sidrString
import com.sidr.launcher.core.ui.primitive.SidrDivider
import com.sidr.launcher.core.ui.primitive.SidrSurface
import com.sidr.launcher.core.ui.primitive.SidrSurfaceTone
import com.sidr.launcher.core.ui.primitive.SidrText
import com.sidr.launcher.core.ui.primitive.SidrTextRole
import com.sidr.launcher.core.ui.theme.SidrColors
import com.sidr.launcher.core.ui.theme.SidrShapes
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.core.ui.theme.Spacing
import org.commonmark.ext.autolink.AutolinkExtension
import org.commonmark.ext.gfm.strikethrough.Strikethrough
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension
import org.commonmark.ext.gfm.tables.TableBlock
import org.commonmark.ext.gfm.tables.TableCell
import org.commonmark.ext.gfm.tables.TableRow
import org.commonmark.ext.gfm.tables.TablesExtension
import org.commonmark.node.BlockQuote
import org.commonmark.node.BulletList
import org.commonmark.node.Code
import org.commonmark.node.Emphasis
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Heading
import org.commonmark.node.HtmlBlock
import org.commonmark.node.HtmlInline
import org.commonmark.node.Image
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.node.LinkReferenceDefinition
import org.commonmark.node.Link
import org.commonmark.node.ListBlock
import org.commonmark.node.ListItem
import org.commonmark.node.Node
import org.commonmark.node.OrderedList
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text
import org.commonmark.node.ThematicBreak
import org.commonmark.parser.Parser

/** Nesting is bounded: each level is a layout or a call inside another, and the text comes from outside. */
private val parser: Parser = Parser.builder()
    .extensions(listOf(TablesExtension.create(), StrikethroughExtension.create(), AutolinkExtension.create()))
    .maxOpenBlockParsers(16)
    .maxInlineNesting(16)
    .build()

/**
 * A model's reply (CommonMark, with tables, strikethrough and bare addresses as links). Nothing is loaded: an image is a link
 * named by its description, HTML is shown as text. Only `http` and `https` addresses are links, and only a tap opens one.
 */
@Composable
internal fun Markdown(text: String, modifier: Modifier = Modifier) {
    val document = remember(text) { parser.parse(text) }
    Blocks(document, modifier)
}

@Composable
private fun Blocks(parent: Node, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        parent.children().filterNot { it is LinkReferenceDefinition }.forEach { Block(it) }
    }
}

@Composable
private fun Block(node: Node) {
    val colors = SidrTheme.colors
    when (node) {
        is Paragraph -> SidrText(node.inline(colors), SidrTextRole.HUMAN_BODY)
        is Heading -> SidrText(
            text = node.inline(colors, SpanStyle(fontWeight = FontWeight.SemiBold)),
            role = if (node.level <= 2) SidrTextRole.HUMAN_TITLE else SidrTextRole.HUMAN_BODY,
            modifier = Modifier.semantics { heading() },
        )
        is FencedCodeBlock -> CodeBlock(node.literal, language = node.info.orEmpty().substringBefore(' '))
        is IndentedCodeBlock -> CodeBlock(node.literal, language = "")
        is ListBlock -> ListItems(node)
        is BlockQuote -> Blocks(
            node,
            Modifier
                .drawBehind {
                    val width = 2.dp.toPx()
                    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                    drawRect(colors.border, topLeft = Offset(x, 0f), size = Size(width, size.height))
                }
                .padding(start = Spacing.md),
        )
        is TableBlock -> Table(node)
        is ThematicBreak -> SidrDivider()
        is HtmlBlock -> SidrText(node.literal, SidrTextRole.HUMAN_BODY)
        else -> Unit
    }
}

@Composable
private fun ListItems(list: ListBlock) {
    val first = (list as? OrderedList)?.markerStartNumber ?: 1
    Column(verticalArrangement = Arrangement.spacedBy(if (list.isTight) Spacing.xs else Spacing.sm)) {
        list.children().filterIsInstance<ListItem>().forEachIndexed { index, item ->
            val marker = if (list is BulletList) "•" else "${first + index}."
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SidrText(marker, SidrTextRole.HUMAN_BODY)
                Blocks(item, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CodeBlock(code: String, language: String) {
    val clipboard = LocalClipboardManager.current
    val text = code.trimEnd('\n')
    SidrSurface(tone = SidrSurfaceTone.RAISED, shape = SidrShapes.small, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = Spacing.md)) {
            DisableSelection {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SidrText(language, SidrTextRole.SYSTEM, Modifier.weight(1f))
                    SidrTerminalAction(sidrString(R.string.assistant_copy), onClick = { clipboard.setText(AnnotatedString(text)) })
                }
            }
            SidrText(
                text = AnnotatedString(text, codeStyle()),
                role = SidrTextRole.HUMAN_BODY,
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(bottom = Spacing.md),
            )
        }
    }
}

/** Columns share the width equally, and scroll sideways once they would be too narrow to read. */
@Composable
private fun Table(table: TableBlock) {
    val rows = table.children().flatMap { part -> part.children().filterIsInstance<TableRow>() }
    val colors = SidrTheme.colors
    BoxWithConstraints {
        val columns = rows.maxOf { row -> row.children().size }.coerceAtLeast(1)
        val width = maxOf(maxWidth / columns, 112.dp)
        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            rows.forEach { row ->
                Row {
                    row.children().filterIsInstance<TableCell>().forEach { cell ->
                        val style = if (cell.isHeader) SpanStyle(fontWeight = FontWeight.SemiBold) else SpanStyle()
                        SidrText(
                            text = cell.inline(colors, style),
                            role = SidrTextRole.HUMAN_BODY,
                            modifier = Modifier.width(width).padding(end = Spacing.sm, top = Spacing.xs, bottom = Spacing.xs),
                        )
                    }
                }
                SidrDivider(Modifier.width(minOf(width * columns, MAX_TABLE_LINE)))
            }
        }
    }
}

/** A layout wider than 262 142 px throws, and the number of columns is the model's. */
private val MAX_TABLE_LINE = 4096.dp

@Composable
private fun codeStyle() = SpanStyle(fontFamily = SidrTheme.textStyles.command.fontFamily)

@Composable
private fun Node.inline(colors: SidrColors, style: SpanStyle = SpanStyle()): AnnotatedString {
    val code = codeStyle().copy(background = colors.raised)
    val link = SpanStyle(color = colors.accent, textDecoration = TextDecoration.Underline)
    return remember(this, colors, style) { buildAnnotatedString { withStyle(style) { appendInline(this@inline, code, link) } } }
}

internal fun AnnotatedString.Builder.appendInline(parent: Node, code: SpanStyle, link: SpanStyle) {
    parent.children().forEach { node ->
        fun inside() = appendInline(node, code, link)
        fun named(address: String) = if (node.firstChild == null) append(address) else inside()
        fun linked(address: String) =
            if (address.isWebAddress()) withLink(LinkAnnotation.Url(address, TextLinkStyles(link))) { named(address) } else named(address)
        when (node) {
            is Text -> append(node.literal)
            is Code -> withStyle(code) { append(node.literal) }
            // Models end a line where they mean a line to end.
            is SoftLineBreak, is HardLineBreak -> append('\n')
            is Emphasis -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { inside() }
            is StrongEmphasis -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { inside() }
            is Strikethrough -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) { inside() }
            is Link -> linked(node.destination)
            is Image -> linked(node.destination)
            is HtmlInline -> append(if (node.literal.startsWith("<br", ignoreCase = true)) "\n" else node.literal)
            else -> inside()
        }
    }
}

private fun String.isWebAddress() = startsWith("https://", ignoreCase = true) || startsWith("http://", ignoreCase = true)

private fun Node.children(): List<Node> = generateSequence(firstChild) { it.next }.toList()
