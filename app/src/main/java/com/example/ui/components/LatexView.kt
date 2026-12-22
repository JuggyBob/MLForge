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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.math.MathNode
import com.example.core.math.RichMathSegment
import com.example.core.math.parseLatex
import com.example.core.math.parseRichMathSegments

/**
 * 100% Offline native Jetpack Compose LaTeX renderer.
 * Automatically adapts to Light, neutral Dark, true-black AMOLED, accent color, and font scale.
 */
@Composable
fun LatexFormulaBox(
    latex: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    accentBorder: Boolean = true,
    centered: Boolean = true
) {
    val node = remember(latex) { parseLatex(latex) }
    val fg = MaterialTheme.colorScheme.onSurface
    val border = if (accentBorder) MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
    else MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Formula: $latex" },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, border)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart
        ) {
            MathNodeView(node = node, color = fg, fontSize = fontSize)
        }
    }
}

@Composable
fun InlineLatex(
    latex: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontSize: TextUnit = 14.5.sp
) {
    val node = remember(latex) { parseLatex(latex) }
    Box(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .semantics { contentDescription = latex }
    ) {
        MathNodeView(node = node, color = color, fontSize = fontSize)
    }
}

/**
 * Renders prose (with inline **bold**, *italic*, and `code`) mixed with inline \( ... \) and display \[ ... \] LaTeX equations.
 */
@Composable
fun RichMathText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val segments = remember(text) { parseRichMathSegments(text) }
    val codeBg = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    if (segments.size == 1 && segments[0] is RichMathSegment.Prose) {
        val formatted = remember(text, color, codeBg, primaryColor) {
            formatInlineMarkdown(text, color, codeBg, primaryColor)
        }
        Text(text = formatted, modifier = modifier, style = style, color = color)
        return
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        var inlineBuffer = mutableListOf<RichMathSegment>()
        @Composable
        fun flushInline(buffer: List<RichMathSegment>) {
            if (buffer.isEmpty()) return
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalArrangement = Arrangement.Center
            ) {
                buffer.forEach { seg ->
                    when (seg) {
                        is RichMathSegment.Prose -> {
                            val words = seg.text.split(" ")
                            words.forEachIndexed { idx, word ->
                                if (word.isNotEmpty() || idx > 0) {
                                    val chunk = if (idx < words.lastIndex) "$word " else word
                                    val styled = formatInlineMarkdown(chunk, color, codeBg, primaryColor)
                                    Text(
                                        text = styled,
                                        style = style,
                                        color = color
                                    )
                                }
                            }
                        }
                        is RichMathSegment.InlineMath -> {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 1.dp)
                            ) {
                                InlineLatex(
                                    latex = seg.latex,
                                    color = color,
                                    fontSize = (style.fontSize.value * 0.96f).sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        is RichMathSegment.DisplayMath -> Unit
                    }
                }
            }
        }
        segments.forEach { seg ->
            if (seg is RichMathSegment.DisplayMath) {
                flushInline(inlineBuffer)
                inlineBuffer = mutableListOf()
                LatexFormulaBox(latex = seg.latex, fontSize = (style.fontSize.value * 1.08f).sp)
            } else {
                inlineBuffer.add(seg)
            }
        }
        flushInline(inlineBuffer)
    }
}

private fun formatInlineMarkdown(
    input: String,
    baseColor: Color,
    codeBg: Color,
    primary: Color
): androidx.compose.ui.text.AnnotatedString {
    if (!input.contains('*') && !input.contains('`')) {
        return androidx.compose.ui.text.AnnotatedString(input)
    }
    return androidx.compose.ui.text.buildAnnotatedString {
        var i = 0
        while (i < input.length) {
            when {
                input.startsWith("**", i) -> {
                    val end = input.indexOf("**", i + 2)
                    if (end > i + 2) {
                        val inner = input.substring(i + 2, end)
                        pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold, color = baseColor))
                        append(inner)
                        pop()
                        i = end + 2
                    } else {
                        append("**")
                        i += 2
                    }
                }
                input[i] == '`' -> {
                    val end = input.indexOf('`', i + 1)
                    if (end > i + 1) {
                        val inner = input.substring(i + 1, end)
                        pushStyle(
                            androidx.compose.ui.text.SpanStyle(
                                fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily,
                                background = codeBg.copy(alpha = 0.75f),
                                color = primary
                            )
                        )
                        append(" $inner ")
                        pop()
                        i = end + 1
                    } else {
                        append('`')
                        i++
                    }
                }
                input[i] == '*' && (i + 1 < input.length && input[i + 1] != ' ') -> {
                    val end = input.indexOf('*', i + 1)
                    if (end > i + 1) {
                        val inner = input.substring(i + 1, end)
                        pushStyle(androidx.compose.ui.text.SpanStyle(fontStyle = FontStyle.Italic, color = baseColor))
                        append(inner)
                        pop()
                        i = end + 1
                    } else {
                        append('*')
                        i++
                    }
                }
                else -> {
                    append(input[i])
                    i++
                }
            }
        }
    }
}

@Composable
private fun MathNodeView(
    node: MathNode,
    color: Color,
    fontSize: TextUnit,
    isScript: Boolean = false
) {
    val actualSize = fontSize
    when (node) {
        is MathNode.Text -> {
            Text(
                text = node.value,
                color = color,
                fontSize = actualSize,
                fontStyle = if (node.italic) FontStyle.Italic else FontStyle.Normal,
                fontWeight = if (node.bold) FontWeight.Bold else FontWeight.Normal,
                lineHeight = (actualSize.value * 1.2f).sp,
                softWrap = false
            )
        }
        is MathNode.Symbol -> {
            val pad = if (node.value in listOf("=", "+", "−", "≈", "≠", "≤", "≥", "→", "⟺", "∈", "·", "×")) 4.dp else 1.dp
            Text(
                text = node.value,
                color = color,
                fontSize = actualSize,
                lineHeight = (actualSize.value * 1.2f).sp,
                softWrap = false,
                modifier = Modifier.padding(horizontal = pad)
            )
        }
        is MathNode.Space -> Spacer(Modifier.width(6.dp))
        is MathNode.Row -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                node.children.forEach { MathNodeView(it, color, actualSize, isScript) }
            }
        }
        is MathNode.Frac -> {
            val fracSize = (actualSize.value * 0.84f).sp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .padding(horizontal = 3.dp)
            ) {
                Box(modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)) {
                    MathNodeView(node.numerator, color, fracSize, true)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(min = 20.dp)
                        .height(1.4.dp)
                        .background(color)
                )
                Box(modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)) {
                    MathNodeView(node.denominator, color, fracSize, true)
                }
            }
        }
        is MathNode.Sqrt -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                if (node.degree != null) {
                    Box(modifier = Modifier.offset(y = (-6).dp)) {
                        MathNodeView(node.degree, color, (actualSize.value * 0.6f).sp, true)
                    }
                }
                Box(
                    modifier = Modifier
                        .drawBehind {
                            val w = size.width
                            val h = size.height
                            val strokeW = 1.4.dp.toPx()
                            val radW = 9.dp.toPx()
                            val path = Path().apply {
                                moveTo(0f, h * 0.58f)
                                lineTo(radW * 0.35f, h * 0.52f)
                                lineTo(radW * 0.62f, h - strokeW)
                                lineTo(radW, strokeW)
                                lineTo(w, strokeW)
                            }
                            drawPath(path, color, style = Stroke(width = strokeW))
                        }
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 2.dp)
                ) {
                    MathNodeView(node.radicand, color, (actualSize.value * 0.94f).sp, isScript)
                }
            }
        }
        is MathNode.Script -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MathNodeView(node.base, color, actualSize, isScript)
                val scriptSize = (actualSize.value * 0.68f).sp
                when {
                    node.sub != null && node.sup != null -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy((-3).dp),
                            modifier = Modifier.padding(start = 1.dp)
                        ) {
                            MathNodeView(node.sup, color, scriptSize, true)
                            MathNodeView(node.sub, color, scriptSize, true)
                        }
                    }
                    node.sup != null -> {
                        Box(modifier = Modifier.offset(y = (-6).dp).padding(start = 1.dp)) {
                            MathNodeView(node.sup, color, scriptSize, true)
                        }
                    }
                    node.sub != null -> {
                        Box(modifier = Modifier.offset(y = 5.dp).padding(start = 1.dp)) {
                            MathNodeView(node.sub, color, scriptSize, true)
                        }
                    }
                }
            }
        }
        is MathNode.BigOp -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                if (node.upper != null) {
                    MathNodeView(node.upper, color, (actualSize.value * 0.64f).sp, true)
                }
                Text(
                    text = node.op,
                    color = color,
                    fontSize = (actualSize.value * (if (node.op.length == 1) 1.45f else 0.95f)).sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = (actualSize.value * 1.15f).sp
                )
                if (node.lower != null) {
                    MathNodeView(node.lower, color, (actualSize.value * 0.64f).sp, true)
                }
            }
        }
        is MathNode.Accent -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = node.accent,
                    color = color,
                    fontSize = (actualSize.value * 0.7f).sp,
                    lineHeight = 6.sp,
                    modifier = Modifier.offset(y = 4.dp)
                )
                MathNodeView(node.base, color, actualSize, isScript)
            }
        }
        is MathNode.MatrixNode -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(IntrinsicSize.Min).padding(horizontal = 2.dp)
            ) {
                if (node.leftDelim.isNotEmpty()) {
                    BracketWall(delim = node.leftDelim, isLeft = true, color = color)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    node.rows.forEach { row ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            row.forEach { cell ->
                                MathNodeView(cell, color, (actualSize.value * 0.92f).sp, true)
                            }
                        }
                    }
                }
                if (node.rightDelim.isNotEmpty()) {
                    BracketWall(delim = node.rightDelim, isLeft = false, color = color)
                }
            }
        }
        is MathNode.Aligned -> {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.Start
            ) {
                node.rows.forEach { row ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        row.forEachIndexed { idx, cell ->
                            Box(
                                modifier = if (idx == 0 && row.size > 1) Modifier.widthIn(min = 38.dp) else Modifier,
                                contentAlignment = if (idx == 0 && row.size > 1) Alignment.CenterEnd else Alignment.CenterStart
                            ) {
                                MathNodeView(cell, color, actualSize, isScript)
                            }
                        }
                    }
                }
            }
        }
        is MathNode.Delimited -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {
                if (node.left.isNotEmpty()) BracketWall(node.left, true, color)
                Box(modifier = Modifier.padding(horizontal = 3.dp)) {
                    MathNodeView(node.content, color, actualSize, isScript)
                }
                if (node.right.isNotEmpty()) BracketWall(node.right, false, color)
            }
        }
    }
}

@Composable
private fun BracketWall(delim: String, isLeft: Boolean, color: Color) {
    val width = when (delim) {
        "[", "]", "(", ")", "{" -> 8.dp
        else -> 4.dp
    }
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(width)
            .drawBehind {
                val sw = 1.6.dp.toPx()
                when (delim) {
                    "[" -> {
                        drawLine(color, Offset(sw, 0f), Offset(sw, size.height), sw)
                        drawLine(color, Offset(sw, sw / 2), Offset(size.width, sw / 2), sw)
                        drawLine(color, Offset(sw, size.height - sw / 2), Offset(size.width, size.height - sw / 2), sw)
                    }
                    "]" -> {
                        val x = size.width - sw
                        drawLine(color, Offset(x, 0f), Offset(x, size.height), sw)
                        drawLine(color, Offset(0f, sw / 2), Offset(x, sw / 2), sw)
                        drawLine(color, Offset(0f, size.height - sw / 2), Offset(x, size.height - sw / 2), sw)
                    }
                    "(" -> {
                        val path = Path().apply {
                            moveTo(size.width, 0f)
                            quadraticTo(0f, size.height / 2, size.width, size.height)
                        }
                        drawPath(path, color, style = Stroke(sw))
                    }
                    ")" -> {
                        val path = Path().apply {
                            moveTo(0f, 0f)
                            quadraticTo(size.width, size.height / 2, 0f, size.height)
                        }
                        drawPath(path, color, style = Stroke(sw))
                    }
                    "{" -> {
                        val path = Path().apply {
                            moveTo(size.width, 0f)
                            quadraticTo(size.width * 0.4f, size.height * 0.2f, size.width * 0.4f, size.height * 0.35f)
                            lineTo(size.width * 0.4f, size.height * 0.44f)
                            lineTo(0f, size.height * 0.5f)
                            lineTo(size.width * 0.4f, size.height * 0.56f)
                            lineTo(size.width * 0.4f, size.height * 0.65f)
                            quadraticTo(size.width * 0.4f, size.height * 0.8f, size.width, size.height)
                        }
                        drawPath(path, color, style = Stroke(sw))
                    }
                    "|" -> drawLine(color, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), sw)
                    "‖" -> {
                        drawLine(color, Offset(1.dp.toPx(), 0f), Offset(1.dp.toPx(), size.height), sw)
                        drawLine(color, Offset(size.width - 1.dp.toPx(), 0f), Offset(size.width - 1.dp.toPx(), size.height), sw)
                    }
                    else -> if (isLeft) drawLine(color, Offset(sw, 0f), Offset(sw, size.height), sw)
                    else drawLine(color, Offset(size.width - sw, 0f), Offset(size.width - sw, size.height), sw)
                }
            }
    )
}
