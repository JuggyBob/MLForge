package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ai.StreamingMathBuffer
import com.example.ui.theme.JetBrainsMonoFontFamily

sealed interface MessageBlock {
    data class Heading(val text: String, val level: Int) : MessageBlock
    data class Code(val content: String, val language: String = "python") : MessageBlock
    data class MathDisplay(val latex: String) : MessageBlock
    data class Quote(val text: String) : MessageBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MessageBlock
    data class RichParagraph(val text: String) : MessageBlock
}

/**
 * Renders AI Tutor responses using the app's native Compose LaTeX renderer
 * (LatexFormulaBox & RichMathText), syntax-highlighted CodeBlock, Markdown tables,
 * headings, quotes, and lists. Buffers incomplete streaming math/code delimiters.
 */
@Composable
fun AIMessageBody(
    text: String,
    isStreaming: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val split = remember(text, isStreaming) { StreamingMathBuffer.splitForSafeRender(text, isStreaming) }
    val blocks = remember(split.stable) { parseMessageBlocks(split.stable) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MessageBlock.Heading -> {
                    val style = if (block.level <= 2) MaterialTheme.typography.titleMedium
                    else MaterialTheme.typography.titleSmall
                    Text(
                        text = block.text,
                        style = style.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                is MessageBlock.Code -> CodeBlock(
                    code = block.content,
                    languageTag = block.language.ifBlank { "python" }
                )
                is MessageBlock.MathDisplay -> LatexFormulaBox(latex = block.latex)
                is MessageBlock.Quote -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        RichMathText(
                            text = block.text,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = color,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is MessageBlock.Table -> MarkdownTableView(block.headers, block.rows, color)
                is MessageBlock.RichParagraph -> RichMathText(
                    text = block.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color
                )
            }
        }
        if (split.pendingRaw.isNotEmpty()) {
            Text(
                text = split.pendingRaw,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = color.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun MarkdownTableView(
    headers: List<String>,
    rows: List<List<String>>,
    textColor: Color
) {
    val scroll = rememberScrollState()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.horizontalScroll(scroll)) {
            Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(vertical = 8.dp, horizontal = 6.dp)
                ) {
                    headers.forEach { h ->
                        Text(
                            text = h,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .widthIn(min = 90.dp, max = 180.dp)
                                .padding(horizontal = 8.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                rows.forEachIndexed { rIdx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp, horizontal = 6.dp)
                    ) {
                        headers.indices.forEach { cIdx ->
                            val cell = row.getOrElse(cIdx) { "" }
                            RichMathText(
                                text = cell,
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor,
                                modifier = Modifier
                                    .widthIn(min = 90.dp, max = 180.dp)
                                    .padding(horizontal = 8.dp)
                            )
                        }
                    }
                    if (rIdx < rows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    }
                }
            }
        }
    }
}

fun parseMessageBlocks(raw: String): List<MessageBlock> {
    if (raw.isBlank()) return emptyList()
    // Normalize $$ ... $$ into \[ ... \] for unified handling
    val normalized = raw.replace(Regex("\\$\\$([\\s\\S]*?)\\$\\$")) { "\\[" + it.groupValues[1] + "\\]" }
    val blocks = mutableListOf<MessageBlock>()
    val lines = normalized.lines()
    var i = 0
    val paraBuf = StringBuilder()

    fun flushPara() {
        val text = paraBuf.toString().trim()
        paraBuf.clear()
        if (text.isNotEmpty()) {
            blocks.add(MessageBlock.RichParagraph(text))
        }
    }

    fun isTableSeparator(line: String): Boolean {
        val t = line.trim()
        if (!t.contains('|') || !t.contains('-')) return false
        return t.removePrefix("|").removeSuffix("|")
            .split('|')
            .all { cell -> cell.trim().matches(Regex(":?-{2,}:?")) }
    }

    fun splitTableCells(line: String): List<String> {
        return line.trim()
            .removePrefix("|")
            .removeSuffix("|")
            .split('|')
            .map { it.trim() }
    }

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()

        // Fenced code block (with optional language tag)
        if (trimmed.startsWith("```")) {
            flushPara()
            val langTag = trimmed.removePrefix("```").trim().lowercase()
            val codeBuf = StringBuilder()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                codeBuf.appendLine(lines[i])
                i++
            }
            blocks.add(MessageBlock.Code(codeBuf.toString().trimEnd(), langTag.ifBlank { "python" }))
            i++
            continue
        }

        // Single-line display math \[ ... \]
        if (trimmed.startsWith("\\[") && trimmed.endsWith("\\]") && trimmed.length >= 4) {
            flushPara()
            val latex = trimmed.removePrefix("\\[").removeSuffix("\\]").trim()
            if (latex.isNotEmpty()) blocks.add(MessageBlock.MathDisplay(latex))
            i++
            continue
        }

        // Multi-line display math \[ ... \]
        if (trimmed.startsWith("\\[")) {
            flushPara()
            val mathBuf = StringBuilder(trimmed.removePrefix("\\[").trim())
            i++
            while (i < lines.size) {
                val ml = lines[i].trim()
                if (ml.endsWith("\\]")) {
                    mathBuf.append(" ").append(ml.removeSuffix("\\]").trim())
                    i++
                    break
                } else {
                    mathBuf.append(" ").append(ml)
                    i++
                }
            }
            val latex = mathBuf.toString().trim()
            if (latex.isNotEmpty()) blocks.add(MessageBlock.MathDisplay(latex))
            continue
        }

        // Markdown Table (header row + separator row)
        if (trimmed.contains('|') && i + 1 < lines.size && isTableSeparator(lines[i + 1])) {
            flushPara()
            val headers = splitTableCells(trimmed)
            i += 2
            val tableRows = mutableListOf<List<String>>()
            while (i < lines.size && lines[i].trim().contains('|') && !lines[i].trim().startsWith("```")) {
                tableRows.add(splitTableCells(lines[i]))
                i++
            }
            blocks.add(MessageBlock.Table(headers, tableRows))
            continue
        }

        // Blockquote
        if (trimmed.startsWith("> ")) {
            flushPara()
            val quoteBuf = StringBuilder()
            while (i < lines.size && lines[i].trim().startsWith("> ")) {
                if (quoteBuf.isNotEmpty()) quoteBuf.append('\n')
                quoteBuf.append(lines[i].trim().removePrefix("> ").trim())
                i++
            }
            blocks.add(MessageBlock.Quote(quoteBuf.toString()))
            continue
        }

        // Heading
        if (trimmed.startsWith("### ")) {
            flushPara()
            blocks.add(MessageBlock.Heading(trimmed.removePrefix("### ").trim(), 3))
            i++
            continue
        }
        if (trimmed.startsWith("## ")) {
            flushPara()
            blocks.add(MessageBlock.Heading(trimmed.removePrefix("## ").trim(), 2))
            i++
            continue
        }
        if (trimmed.startsWith("# ")) {
            flushPara()
            blocks.add(MessageBlock.Heading(trimmed.removePrefix("# ").trim(), 1))
            i++
            continue
        }

        if (trimmed.isEmpty()) {
            flushPara()
            i++
            continue
        }

        if (paraBuf.isNotEmpty()) paraBuf.append('\n')
        paraBuf.append(line.replace(Regex("^\\s*[-*]\\s+"), "• "))
        i++
    }
    flushPara()
    return blocks
}
