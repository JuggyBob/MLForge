package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.update.AppLinks
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess

/** AST blocks for safe, native Jetpack Compose release-notes Markdown rendering. */
sealed interface ReleaseMdBlock {
    data class Heading(val level: Int, val text: String) : ReleaseMdBlock
    data class Paragraph(val text: String) : ReleaseMdBlock
    data class BulletItem(val indentLevel: Int, val text: String) : ReleaseMdBlock
    data class OrderedItem(val indentLevel: Int, val number: String, val text: String) : ReleaseMdBlock
    data class TaskItem(val indentLevel: Int, val checked: Boolean, val text: String) : ReleaseMdBlock
    data class Blockquote(val text: String) : ReleaseMdBlock
    data class CodeFence(val language: String, val content: String) : ReleaseMdBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : ReleaseMdBlock
    data object HorizontalRule : ReleaseMdBlock
}

/**
 * Strips raw HTML tags/comments safely so untrusted GitHub release notes never render
 * arbitrary HTML or scripts while preserving readable text content.
 */
object ReleaseNotesMarkdownParser {
    private val HTML_COMMENT_REGEX = Regex("<!--[\\s\\S]*?-->")
    private val HTML_TAG_REGEX = Regex("</?[A-Za-z][A-Za-z0-9-]*(?:\\s+[^>]*)?/?>")
    private val HR_REGEX = Regex("^\\s*(?:---+|\u2014+|\\*\\*\\*+|___+)\\s*$")
    private val TASK_REGEX = Regex("^(\\s*)[-*+]\\s+\\[([ xX])]\\s+(.*)$")
    private val BULLET_REGEX = Regex("^(\\s*)[-*+]\\s+(.*)$")
    private val ORDERED_REGEX = Regex("^(\\s*)(\\d+)\\.\\s+(.*)$")
    private val HEADING_REGEX = Regex("^(#{1,6})\\s+(.*)$")

    fun sanitizeHtml(raw: String): String = raw
        .replace("\r\n", "\n")
        .replace('\r', '\n')
        .replace(HTML_COMMENT_REGEX, "")
        .replace(Regex("<script[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), "")
        .replace(Regex("<style[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), "")
        .replace(HTML_TAG_REGEX, "")

    fun parse(rawMarkdown: String): List<ReleaseMdBlock> {
        if (rawMarkdown.isBlank()) return emptyList()
        val lines = rawMarkdown.replace("\r\n", "\n").replace('\r', '\n').lines()
        val blocks = mutableListOf<ReleaseMdBlock>()
        val paraBuf = StringBuilder()
        var i = 0

        fun flushParagraph() {
            val cleaned = sanitizeHtml(paraBuf.toString()).trim()
            paraBuf.clear()
            if (cleaned.isNotEmpty()) blocks.add(ReleaseMdBlock.Paragraph(cleaned))
        }

        fun isTableSep(line: String): Boolean {
            val t = line.trim()
            if (!t.contains('|') || !t.contains('-')) return false
            val cells = t.removePrefix("|").removeSuffix("|").split('|')
            return cells.isNotEmpty() && cells.all { it.trim().matches(Regex(":?-{2,}:?")) }
        }

        fun splitCells(line: String): List<String> =
            line.trim().removePrefix("|").removeSuffix("|").split('|').map { sanitizeHtml(it).trim() }

        while (i < lines.size) {
            val line = lines[i]
            val trimmed = line.trim()

            // Fenced code block (preserve raw characters inside code blocks without stripping tags like List<Int>)
            if (trimmed.startsWith("```") || trimmed.startsWith("~~~")) {
                flushParagraph()
                val fence = trimmed.take(3)
                val lang = trimmed.removePrefix(fence).trim().lowercase()
                val codeBuf = StringBuilder()
                i++
                while (i < lines.size && !lines[i].trim().startsWith(fence)) {
                    codeBuf.appendLine(lines[i])
                    i++
                }
                blocks.add(ReleaseMdBlock.CodeFence(lang.ifBlank { "text" }, codeBuf.toString().trimEnd()))
                i++
                continue
            }

            if (trimmed.isEmpty()) {
                flushParagraph()
                i++
                continue
            }

            if (HR_REGEX.matches(line)) {
                flushParagraph()
                blocks.add(ReleaseMdBlock.HorizontalRule)
                i++
                continue
            }

            // Skip standalone HTML comments outside code blocks
            if (trimmed.startsWith("<!--")) {
                flushParagraph()
                while (i < lines.size && !lines[i].contains("-->")) i++
                i++
                continue
            }

            // ATX Heading
            HEADING_REGEX.matchEntire(trimmed)?.let { m ->
                flushParagraph()
                val level = m.groupValues[1].length.coerceIn(1, 6)
                val text = sanitizeHtml(m.groupValues[2]).trim().trimEnd('#').trim()
                if (text.isNotEmpty()) blocks.add(ReleaseMdBlock.Heading(level, text))
                i++
                continue
            }

            // Table
            if (trimmed.contains('|') && i + 1 < lines.size && isTableSep(lines[i + 1])) {
                flushParagraph()
                val headers = splitCells(trimmed)
                i += 2
                val rows = mutableListOf<List<String>>()
                while (i < lines.size && lines[i].trim().contains('|') && !lines[i].trim().startsWith("```")) {
                    rows.add(splitCells(lines[i]))
                    i++
                }
                blocks.add(ReleaseMdBlock.Table(headers, rows))
                continue
            }

            // Blockquote
            if (trimmed.startsWith(">")) {
                flushParagraph()
                val qBuf = StringBuilder()
                while (i < lines.size && lines[i].trim().startsWith(">")) {
                    if (qBuf.isNotEmpty()) qBuf.append('\n')
                    qBuf.append(sanitizeHtml(lines[i].trim().removePrefix(">").trim()))
                    i++
                }
                blocks.add(ReleaseMdBlock.Blockquote(qBuf.toString().trim()))
                continue
            }

            // Task list item
            TASK_REGEX.matchEntire(line)?.let { m ->
                flushParagraph()
                val indent = (m.groupValues[1].replace("\t", "  ").length / 2).coerceIn(0, 4)
                val checked = m.groupValues[2].equals("x", ignoreCase = true)
                blocks.add(ReleaseMdBlock.TaskItem(indent, checked, sanitizeHtml(m.groupValues[3]).trim()))
                i++
                continue
            }

            // Unordered bullet item
            BULLET_REGEX.matchEntire(line)?.let { m ->
                flushParagraph()
                val indent = (m.groupValues[1].replace("\t", "  ").length / 2).coerceIn(0, 4)
                blocks.add(ReleaseMdBlock.BulletItem(indent, sanitizeHtml(m.groupValues[2]).trim()))
                i++
                continue
            }

            // Ordered list item
            ORDERED_REGEX.matchEntire(line)?.let { m ->
                flushParagraph()
                val indent = (m.groupValues[1].replace("\t", "  ").length / 2).coerceIn(0, 4)
                blocks.add(ReleaseMdBlock.OrderedItem(indent, m.groupValues[2], sanitizeHtml(m.groupValues[3]).trim()))
                i++
                continue
            }

            if (paraBuf.isNotEmpty()) paraBuf.append(' ')
            paraBuf.append(trimmed)
            i++
        }
        flushParagraph()
        return blocks
    }
}

private const val LINK_TAG = "MD_LINK"

/** Builds an [AnnotatedString] supporting bold, italic, bold-italic, strikethrough, inline code, and safe HTTPS links. */
fun buildInlineMarkdown(
    text: String,
    linkColor: Color,
    codeBgColor: Color,
    codeFgColor: Color
): AnnotatedString = buildAnnotatedString {
    var i = 0
    val len = text.length

    while (i < len) {
        // Inline code `...`
        if (text[i] == '`') {
            val end = text.indexOf('`', i + 1)
            if (end > i + 1) {
                val content = text.substring(i + 1, end)
                val startIdx = length
                append(content)
                addStyle(
                    SpanStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        background = codeBgColor,
                        color = codeFgColor,
                        fontSize = 12.5.sp
                    ),
                    startIdx,
                    length
                )
                i = end + 1
                continue
            }
        }

        // Markdown link [label](url) — strictly HTTPS-only clickable
        if (text[i] == '[') {
            val closeBracket = text.indexOf(']', i + 1)
            if (closeBracket > i + 1 && closeBracket + 1 < len && text[closeBracket + 1] == '(') {
                val closeParen = text.indexOf(')', closeBracket + 2)
                if (closeParen > closeBracket + 2) {
                    val label = text.substring(i + 1, closeBracket)
                    val url = text.substring(closeBracket + 2, closeParen).trim()
                    val startIdx = length
                    append(label)
                    if (AppLinks.isSafeExternalHttpsUrl(url)) {
                        addStyle(
                            SpanStyle(
                                color = linkColor,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.Medium
                            ),
                            startIdx,
                            length
                        )
                        addStringAnnotation(LINK_TAG, url, startIdx, length)
                    }
                    i = closeParen + 1
                    continue
                }
            }
        }

        // Bold + italic ***...***
        if (text.startsWith("***", i)) {
            val end = text.indexOf("***", i + 3)
            if (end > i + 3) {
                val startIdx = length
                append(text.substring(i + 3, end))
                addStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic), startIdx, length)
                i = end + 3
                continue
            }
        }

        // Bold **...** or __...__
        if (text.startsWith("**", i) || text.startsWith("__", i)) {
            val delim = text.substring(i, i + 2)
            val end = text.indexOf(delim, i + 2)
            if (end > i + 2) {
                val startIdx = length
                append(text.substring(i + 2, end))
                addStyle(SpanStyle(fontWeight = FontWeight.Bold), startIdx, length)
                i = end + 2
                continue
            }
        }

        // Strikethrough ~~...~~
        if (text.startsWith("~~", i)) {
            val end = text.indexOf("~~", i + 2)
            if (end > i + 2) {
                val startIdx = length
                append(text.substring(i + 2, end))
                addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), startIdx, length)
                i = end + 2
                continue
            }
        }

        // Italic *...* or _..._
        if ((text[i] == '*' || text[i] == '_') && i + 1 < len && text[i + 1] != ' ') {
            val delim = text[i]
            val end = text.indexOf(delim, i + 1)
            if (end > i + 1 && text[end - 1] != ' ') {
                val startIdx = length
                append(text.substring(i + 1, end))
                addStyle(SpanStyle(fontStyle = FontStyle.Italic), startIdx, length)
                i = end + 1
                continue
            }
        }

        // Bare HTTPS autolink
        if (text.startsWith("https://", i)) {
            var end = i
            while (end < len && !text[end].isWhitespace() && text[end] !in ">,)\"") end++
            val url = text.substring(i, end).trimEnd('.', ';', ':')
            if (AppLinks.isSafeExternalHttpsUrl(url)) {
                val startIdx = length
                append(url)
                addStyle(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline), startIdx, length)
                addStringAnnotation(LINK_TAG, url, startIdx, length)
                i += url.length
                continue
            }
        }

        append(text[i])
        i++
    }
}

/**
 * Full safe native Jetpack Compose Markdown renderer for GitHub release notes.
 * Supports headings, paragraphs, inline styles, HTTPS-only clickable links, nested/task/ordered
 * lists, blockquotes, scrollable code fences, narrow-screen scrollable tables, and horizontal rules.
 */
@Composable
fun ReleaseNotesMarkdownView(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val blocks = remember(markdown) { ReleaseNotesMarkdownParser.parse(markdown) }
    val context = LocalContext.current
    val linkColor = MaterialTheme.colorScheme.primary
    val codeBg = MaterialTheme.colorScheme.surfaceVariant
    val codeFg = MaterialTheme.colorScheme.onSurface

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        blocks.forEach { block ->
            when (block) {
                is ReleaseMdBlock.Heading -> {
                    val style = when (block.level) {
                        1 -> MaterialTheme.typography.titleLarge
                        2 -> MaterialTheme.typography.titleMedium
                        3 -> MaterialTheme.typography.titleSmall
                        else -> MaterialTheme.typography.labelLarge
                    }
                    MarkdownInlineText(
                        text = block.text,
                        style = style.copy(fontWeight = FontWeight.Bold),
                        color = if (block.level <= 2) MaterialTheme.colorScheme.primary else textColor,
                        linkColor = linkColor,
                        codeBg = codeBg,
                        codeFg = codeFg,
                        onOpenUrl = { AppLinks.openExternalUrl(context, it) }
                    )
                }
                is ReleaseMdBlock.Paragraph -> MarkdownInlineText(
                    text = block.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    linkColor = linkColor,
                    codeBg = codeBg,
                    codeFg = codeFg,
                    onOpenUrl = { AppLinks.openExternalUrl(context, it) }
                )
                is ReleaseMdBlock.BulletItem -> Row(
                    modifier = Modifier.padding(start = (block.indentLevel * 14).dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = if (block.indentLevel == 0) "•" else "◦",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    MarkdownInlineText(
                        text = block.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                        linkColor = linkColor,
                        codeBg = codeBg,
                        codeFg = codeFg,
                        onOpenUrl = { AppLinks.openExternalUrl(context, it) },
                        modifier = Modifier.weight(1f)
                    )
                }
                is ReleaseMdBlock.OrderedItem -> Row(
                    modifier = Modifier.padding(start = (block.indentLevel * 14).dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "${block.number}.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    MarkdownInlineText(
                        text = block.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                        linkColor = linkColor,
                        codeBg = codeBg,
                        codeFg = codeFg,
                        onOpenUrl = { AppLinks.openExternalUrl(context, it) },
                        modifier = Modifier.weight(1f)
                    )
                }
                is ReleaseMdBlock.TaskItem -> Row(
                    modifier = Modifier.padding(start = (block.indentLevel * 14).dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (block.checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                        contentDescription = if (block.checked) "Completed" else "Pending",
                        tint = if (block.checked) SemanticSuccess else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp).padding(top = 1.dp)
                    )
                    MarkdownInlineText(
                        text = block.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (block.checked) textColor.copy(alpha = 0.78f) else textColor,
                        linkColor = linkColor,
                        codeBg = codeBg,
                        codeFg = codeFg,
                        onOpenUrl = { AppLinks.openExternalUrl(context, it) },
                        modifier = Modifier.weight(1f)
                    )
                }
                is ReleaseMdBlock.Blockquote -> Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(modifier = Modifier.padding(10.dp)) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(20.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        MarkdownInlineText(
                            text = block.text,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = textColor,
                            linkColor = linkColor,
                            codeBg = codeBg,
                            codeFg = codeFg,
                            onOpenUrl = { AppLinks.openExternalUrl(context, it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                is ReleaseMdBlock.CodeFence -> CodeBlock(
                    code = block.content,
                    languageTag = block.language,
                    showCopy = true
                )
                is ReleaseMdBlock.Table -> ReleaseMarkdownTable(
                    headers = block.headers,
                    rows = block.rows,
                    textColor = textColor,
                    linkColor = linkColor,
                    codeBg = codeBg,
                    codeFg = codeFg,
                    onOpenUrl = { AppLinks.openExternalUrl(context, it) }
                )
                ReleaseMdBlock.HorizontalRule -> HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun MarkdownInlineText(
    text: String,
    style: TextStyle,
    color: Color,
    linkColor: Color,
    codeBg: Color,
    codeFg: Color,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val annotated = remember(text, linkColor, codeBg, codeFg) {
        buildInlineMarkdown(text, linkColor, codeBg, codeFg)
    }
    ClickableText(
        text = annotated,
        style = style.copy(color = color),
        modifier = modifier,
        onClick = { offset ->
            annotated.getStringAnnotations(LINK_TAG, offset, offset)
                .firstOrNull()?.let { onOpenUrl(it.item) }
        }
    )
}

@Composable
private fun ReleaseMarkdownTable(
    headers: List<String>,
    rows: List<List<String>>,
    textColor: Color,
    linkColor: Color,
    codeBg: Color,
    codeFg: Color,
    onOpenUrl: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
                        .padding(vertical = 7.dp, horizontal = 6.dp)
                ) {
                    headers.forEach { h ->
                        MarkdownInlineText(
                            text = h,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            linkColor = linkColor,
                            codeBg = codeBg,
                            codeFg = codeFg,
                            onOpenUrl = onOpenUrl,
                            modifier = Modifier.widthIn(min = 80.dp, max = 180.dp).padding(horizontal = 8.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                rows.forEachIndexed { rIdx, row ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 6.dp)) {
                        headers.indices.forEach { cIdx ->
                            MarkdownInlineText(
                                text = row.getOrElse(cIdx) { "" },
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor,
                                linkColor = linkColor,
                                codeBg = codeBg,
                                codeFg = codeFg,
                                onOpenUrl = onOpenUrl,
                                modifier = Modifier.widthIn(min = 80.dp, max = 180.dp).padding(horizontal = 8.dp)
                            )
                        }
                    }
                    if (rIdx < rows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}
