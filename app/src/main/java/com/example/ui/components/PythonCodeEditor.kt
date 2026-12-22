package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardTab
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess

/** Utility helpers for cursor-preserving editing inside Python code editors. */
object PythonEditorEditing {
    const val INDENT_UNIT = "    "

    fun insertAtCursor(value: TextFieldValue, snippet: String): TextFieldValue {
        val start = value.selection.min.coerceIn(0, value.text.length)
        val end = value.selection.max.coerceIn(0, value.text.length)
        val nextText = value.text.substring(0, start) + snippet + value.text.substring(end)
        val cursor = start + snippet.length
        return TextFieldValue(text = nextText, selection = TextRange(cursor))
    }

    /** Inserts 4 spaces at cursor (or indents every selected line when multi-line selected). */
    fun indent(value: TextFieldValue): TextFieldValue {
        val selStart = value.selection.min.coerceIn(0, value.text.length)
        val selEnd = value.selection.max.coerceIn(0, value.text.length)
        val selected = value.text.substring(selStart, selEnd)
        if (!selected.contains('\n')) {
            return insertAtCursor(value, INDENT_UNIT)
        }
        val lineStart = value.text.lastIndexOf('\n', (selStart - 1).coerceAtLeast(0)).let {
            if (selStart == 0 || it < 0) 0 else it + 1
        }
        val before = value.text.substring(0, lineStart)
        val block = value.text.substring(lineStart, selEnd)
        val after = value.text.substring(selEnd)
        val indented = block.split('\n').joinToString("\n") { "$INDENT_UNIT$it" }
        val delta = indented.length - block.length
        return TextFieldValue(
            text = before + indented + after,
            selection = TextRange(selStart + INDENT_UNIT.length, selEnd + delta)
        )
    }

    /** Removes up to 4 leading spaces from the current line or every selected line. */
    fun dedent(value: TextFieldValue): TextFieldValue {
        val selStart = value.selection.min.coerceIn(0, value.text.length)
        val selEnd = value.selection.max.coerceIn(0, value.text.length)
        val lineStart = if (selStart == 0) 0 else value.text.lastIndexOf('\n', selStart - 1) + 1
        val before = value.text.substring(0, lineStart)
        val block = value.text.substring(lineStart, selEnd)
        val after = value.text.substring(selEnd)
        val lines = block.split('\n')
        var firstRemoved = 0
        var totalRemoved = 0
        val newLines = lines.mapIndexed { idx, line ->
            val rem = line.take(4).takeWhile { it == ' ' }.length
            if (idx == 0) firstRemoved = rem
            totalRemoved += rem
            line.drop(rem)
        }
        val newSelStart = (selStart - firstRemoved).coerceAtLeast(lineStart)
        val newSelEnd = (selEnd - totalRemoved).coerceAtLeast(newSelStart)
        return TextFieldValue(
            text = before + newLines.joinToString("\n") + after,
            selection = TextRange(newSelStart, newSelEnd)
        )
    }

    /**
     * When the user types a newline via IME, preserve the previous line's leading indentation
     * (and add one extra indent level after a trailing colon `:`).
     */
    fun applyAutoIndent(previous: TextFieldValue, incoming: TextFieldValue): TextFieldValue {
        if (incoming.text.length != previous.text.length + 1) return incoming
        val insertPos = incoming.selection.start - 1
        if (insertPos < 0 || insertPos >= incoming.text.length) return incoming
        if (incoming.text[insertPos] != '\n') return incoming
        val prevLineStart = if (insertPos == 0) 0 else incoming.text.lastIndexOf('\n', insertPos - 1) + 1
        val prevLine = incoming.text.substring(prevLineStart, insertPos)
        val baseIndent = prevLine.takeWhile { it == ' ' || it == '\t' }
        val extra = if (prevLine.trimEnd().endsWith(':')) INDENT_UNIT else ""
        val indentStr = baseIndent + extra
        if (indentStr.isEmpty()) return incoming
        val updated = incoming.text.substring(0, insertPos + 1) + indentStr + incoming.text.substring(insertPos + 1)
        return TextFieldValue(
            text = updated,
            selection = TextRange(insertPos + 1 + indentStr.length)
        )
    }

    fun activeLineNumber(value: TextFieldValue): Int {
        val pos = value.selection.start.coerceIn(0, value.text.length)
        var line = 1
        for (i in 0 until pos) {
            if (value.text[i] == '\n') line++
        }
        return line
    }

    fun lineColumn(value: TextFieldValue): Pair<Int, Int> {
        val pos = value.selection.start.coerceIn(0, value.text.length)
        val line = activeLineNumber(value)
        val lastNl = if (pos == 0) -1 else value.text.lastIndexOf('\n', pos - 1)
        return line to (pos - lastNl)
    }
}

/**
 * Full-featured mobile Python code editor built on `BasicTextField` with:
 * - Real single-pass token-aware Python syntax highlighting (`OffsetMapping.Identity`)
 * - Synchronized line-number gutter + active-line highlight
 * - Horizontal scroll (no Python-breaking soft wrap)
 * - Auto-indent on newline, Tab/Indent/Dedent controls, quick NumPy snippet bar
 * - Preserved cursor, selection, copy/paste, IME composition, and focus feedback
 */
@Composable
fun PythonCodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    language: AppLanguage,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    minHeightDp: Int = 210,
    maxHeightDp: Int = 380,
    errorLine: Int? = null,
    quickSnippets: List<String> = DEFAULT_NUMPY_SNIPPETS,
    testTag: String = "numpy_code_editor"
) {
    val palette = rememberPythonSyntaxPalette()
    val visualTransformation = remember(palette) { PythonSyntaxVisualTransformation(palette) }
    val clipboard = LocalClipboardManager.current
    var focused by remember { mutableStateOf(false) }
    var copied by remember(value.text) { mutableStateOf(false) }
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()

    val lines = remember(value.text) { value.text.split('\n').ifEmpty { listOf("") } }
    val activeLine = remember(value.text, value.selection) { PythonEditorEditing.activeLineNumber(value) }
    val (cursorLine, cursorCol) = remember(value.text, value.selection) { PythonEditorEditing.lineColumn(value) }
    val lineHeightSp = 21.sp
    val lineHeightDp = 21.dp
    val fontSizeSp = 13.5.sp
    val gutterWidthDp = remember(lines.size) {
        when {
            lines.size >= 100 -> 44.dp
            lines.size >= 10 -> 36.dp
            else -> 30.dp
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.background,
        border = BorderStroke(
            width = if (focused) 1.6.dp else 1.dp,
            color = if (focused) palette.borderFocused else palette.borderUnfocused
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Editor header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.gutterBackground)
                    .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = palette.numpyNamespace.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "PYTHON · NUMPY",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.numpyNamespace,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = trFmt(language, "Ln {0}, Col {1}", "Riga {0}, Col {1}", cursorLine, cursorCol),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.gutterText
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(value.text))
                            copied = true
                        },
                        modifier = Modifier.testTag("${testTag}_copy")
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = tr(language, "Copy code", "Copia codice"),
                            tint = if (copied) SemanticSuccess else palette.gutterText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("${testTag}_reset")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = tr(language, "Reset starter code", "Ripristina codice iniziale"),
                            tint = palette.gutterText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = palette.borderUnfocused.copy(alpha = 0.7f))

            // Code canvas: line number gutter + horizontally scrollable editor field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeightDp.dp, max = maxHeightDp.dp)
                    .verticalScroll(vScroll)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    // Gutter
                    Column(
                        modifier = Modifier
                            .width(gutterWidthDp)
                            .fillMaxHeight()
                            .background(palette.gutterBackground)
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        lines.indices.forEach { idx ->
                            val lineNum = idx + 1
                            val isActive = lineNum == activeLine
                            val isErr = errorLine != null && lineNum == errorLine
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(lineHeightDp)
                                    .background(
                                        when {
                                            isErr -> MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                                            isActive -> palette.activeLineBackground
                                            else -> androidx.compose.ui.graphics.Color.Transparent
                                        }
                                    )
                                    .padding(end = 7.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = lineNum.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = lineHeightSp,
                                    color = when {
                                        isErr -> MaterialTheme.colorScheme.error
                                        isActive -> palette.numpyNamespace
                                        else -> palette.gutterText
                                    },
                                    textAlign = TextAlign.End,
                                    fontWeight = if (isActive || isErr) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    // Hairline divider between gutter and editor
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height((lines.size * 21 + 20).dp)
                            .background(palette.borderUnfocused.copy(alpha = 0.55f))
                    )

                    // Scrollable code area (no wrap so Python indentation stays accurate)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(hScroll)
                    ) {
                        // Subtle active/error line highlight strips behind the text
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        ) {
                            lines.indices.forEach { idx ->
                                val lineNum = idx + 1
                                val isActive = focused && lineNum == activeLine
                                val isErr = errorLine != null && lineNum == errorLine
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(lineHeightDp)
                                        .background(
                                            when {
                                                isErr -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                                isActive -> palette.activeLineBackground
                                                else -> androidx.compose.ui.graphics.Color.Transparent
                                            }
                                        )
                                )
                            }
                        }

                        BasicTextField(
                            value = value,
                            onValueChange = { incoming ->
                                onValueChange(PythonEditorEditing.applyAutoIndent(value, incoming))
                            },
                            textStyle = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = fontSizeSp,
                                lineHeight = lineHeightSp,
                                color = palette.base
                            ),
                            cursorBrush = SolidColor(palette.cursor),
                            visualTransformation = visualTransformation,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .heightIn(min = (minHeightDp - 20).dp)
                                .widthIn(min = 640.dp)
                                .onFocusChanged { focused = it.isFocused }
                                .testTag(testTag)
                        )
                    }
                }
            }

            HorizontalDivider(color = palette.borderUnfocused.copy(alpha = 0.7f))

            // Compact mobile coding toolbar: Indent / Dedent / Symbols / NumPy snippets
            HorizontalOptionRow(
                modifier = Modifier.background(palette.gutterBackground),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                spacing = 6
            ) {
                EditorToolbarChip(
                    label = "⇥",
                    contentDescription = tr(language, "Indent", "Rientra"),
                    palette = palette,
                    testTag = "${testTag}_tab",
                    onClick = { onValueChange(PythonEditorEditing.indent(value)) }
                )
                EditorToolbarChip(
                    label = "⇤",
                    contentDescription = tr(language, "Dedent", "Riduci rientro"),
                    palette = palette,
                    testTag = "${testTag}_dedent",
                    onClick = { onValueChange(PythonEditorEditing.dedent(value)) }
                )
                quickSnippets.forEach { snip ->
                    EditorToolbarChip(
                        label = snip,
                        palette = palette,
                        onClick = { onValueChange(PythonEditorEditing.insertAtCursor(value, snip)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorToolbarChip(
    label: String,
    palette: PythonSyntaxPalette,
    onClick: () -> Unit,
    contentDescription: String? = null,
    testTag: String? = null
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = palette.background,
            border = BorderStroke(1.dp, palette.borderUnfocused.copy(alpha = 0.85f)),
            modifier = Modifier
                .heightIn(min = 34.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (label == "⇥") {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardTab,
                        contentDescription = contentDescription,
                        tint = palette.numpyNamespace,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (label.startsWith("np.") || label == "⇤") palette.numpyNamespace else palette.base,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

val DEFAULT_NUMPY_SNIPPETS: List<String> = listOf(
    "np.", "[:, ]", "()", "[]", "@", ".T", "axis=0", "axis=1",
    "keepdims=True", ".reshape(-1, 1)", "np.array(", "np.zeros(",
    "np.mean(", "np.dot(", "np.linalg.norm(", "np.where(", "np.clip("
)
