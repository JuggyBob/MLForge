package com.example.ui.components

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Token categories produced by the single-pass Python lexer. */
enum class PythonTokenType {
    WHITESPACE,
    COMMENT,
    STRING,
    NUMBER,
    KEYWORD,
    CONSTANT,
    BUILTIN,
    DECORATOR,
    IMPORT_MODULE,
    FUNCTION_DEF,
    CLASS_NAME,
    NUMPY_NAMESPACE,
    NUMPY_ATTR,
    FUNCTION_CALL,
    OPERATOR,
    PUNCTUATION,
    IDENTIFIER
}

@Immutable
data class PythonToken(
    val type: PythonTokenType,
    val start: Int,
    val end: Int
) {
    fun textIn(source: String): String = source.substring(start, end)
}

@Immutable
data class PythonSyntaxPalette(
    val background: Color,
    val gutterBackground: Color,
    val gutterText: Color,
    val activeLineBackground: Color,
    val base: Color,
    val keyword: Color,
    val constant: Color,
    val builtin: Color,
    val functionDef: Color,
    val functionCall: Color,
    val numpyNamespace: Color,
    val numpyAttr: Color,
    val className: Color,
    val importModule: Color,
    val decorator: Color,
    val string: Color,
    val number: Color,
    val comment: Color,
    val operator: Color,
    val punctuation: Color,
    val cursor: Color,
    val borderFocused: Color,
    val borderUnfocused: Color
)

/**
 * Returns a high-contrast, theme-aware Python syntax palette for Light, Dark, and AMOLED
 * surfaces while weaving in the user's dynamic accent color cleanly.
 */
fun buildPythonSyntaxPalette(colorScheme: ColorScheme): PythonSyntaxPalette {
    val isDark = colorScheme.surface.luminance() < 0.45f
    val isAmoled = isDark && colorScheme.background.luminance() < 0.002f
    val accent = colorScheme.primary

    return if (isDark) {
        PythonSyntaxPalette(
            background = if (isAmoled) Color(0xFF06080A) else Color(0xFF14181F),
            gutterBackground = if (isAmoled) Color(0xFF0D1116) else Color(0xFF1B2029),
            gutterText = Color(0xFF6B7789),
            activeLineBackground = accent.copy(alpha = 0.09f),
            base = Color(0xFFE2E8F0),
            keyword = Color(0xFFC792EA),
            constant = Color(0xFFFFA657),
            builtin = Color(0xFF7DD3FC),
            functionDef = Color(0xFF82AAFF),
            functionCall = Color(0xFF93C5FD),
            numpyNamespace = Color(0xFF4FD1C5),
            numpyAttr = Color(0xFF2DD4BF),
            className = Color(0xFFFDE68A),
            importModule = Color(0xFF67E8F9),
            decorator = Color(0xFFF9A8D4),
            string = Color(0xFF86EFAC),
            number = Color(0xFFFDBA74),
            comment = Color(0xFF7A8699),
            operator = Color(0xFFFCA5A5),
            punctuation = Color(0xFF94A3B8),
            cursor = accent,
            borderFocused = accent,
            borderUnfocused = colorScheme.outlineVariant
        )
    } else {
        PythonSyntaxPalette(
            background = Color(0xFFF8FAFC),
            gutterBackground = Color(0xFFEEF2F6),
            gutterText = Color(0xFF64748B),
            activeLineBackground = accent.copy(alpha = 0.08f),
            base = Color(0xFF1E293B),
            keyword = Color(0xFF7C3AED),
            constant = Color(0xFFC2410C),
            builtin = Color(0xFF0369A1),
            functionDef = Color(0xFF1D4ED8),
            functionCall = Color(0xFF2563EB),
            numpyNamespace = Color(0xFF0F766E),
            numpyAttr = Color(0xFF0D9488),
            className = Color(0xFFB45309),
            importModule = Color(0xFF0E7490),
            decorator = Color(0xFFBE185D),
            string = Color(0xFF15803D),
            number = Color(0xFFD97706),
            comment = Color(0xFF64748B),
            operator = Color(0xFFDC2626),
            punctuation = Color(0xFF475569),
            cursor = accent,
            borderFocused = accent,
            borderUnfocused = colorScheme.outlineVariant
        )
    }
}

/**
 * Single-pass, token-aware Python lexer.
 * Strings, triple-quoted strings, escaped quotes, raw/f-strings, and comments are
 * tokenized atomically so keywords/numbers inside them are never mis-highlighted.
 */
object PythonLexer {
    private val KEYWORDS = setOf(
        "and", "as", "assert", "async", "await", "break", "class", "continue",
        "def", "del", "elif", "else", "except", "finally", "for", "from",
        "global", "if", "import", "in", "is", "lambda", "nonlocal", "not",
        "or", "pass", "raise", "return", "try", "while", "with", "yield",
        "match", "case"
    )

    private val CONSTANTS = setOf("True", "False", "None", "NotImplemented", "Ellipsis")

    private val BUILTINS = setOf(
        "abs", "all", "any", "bool", "dict", "divmod", "enumerate", "filter",
        "float", "frozenset", "getattr", "hasattr", "int", "isinstance", "len",
        "list", "map", "max", "min", "pow", "print", "range", "repr", "reversed",
        "round", "set", "setattr", "slice", "sorted", "str", "sum", "super",
        "tuple", "type", "zip",
        "Exception", "ValueError", "TypeError", "IndexError", "KeyError", "RuntimeError", "ZeroDivisionError"
    )

    private val MULTI_CHAR_OPS = listOf(
        "//=", "**=", "<<=", ">>=",
        "==", "!=", "<=", ">=", "//", "**", "->", ":=", "+=", "-=", "*=", "/=", "%=", "@=", "&=", "|=", "^=", "<<", ">>"
    )

    private val SINGLE_CHAR_OPS = setOf('+', '-', '*', '/', '%', '@', '=', '<', '>', '&', '|', '^', '~', '!')
    private val PUNCT_CHARS = setOf('(', ')', '[', ']', '{', '}', ',', '.', ':', ';')

    fun tokenize(source: String): List<PythonToken> {
        val len = source.length
        if (len == 0) return emptyList()
        val tokens = ArrayList<PythonToken>(len / 3 + 4)

        var i = 0
        var atLineStart = true
        var expectDefName = false
        var expectClassName = false
        var expectImportName = false
        var importingNumpy = false
        var afterDot = false
        var afterNumPyDot = false
        var numpyAlias = "np"
        var prevNonWsWord = ""
        var prevNonWsType: PythonTokenType? = null

        fun isIdentStart(c: Char): Boolean = c == '_' || c.isLetter()
        fun isIdentPart(c: Char): Boolean = c == '_' || c.isLetterOrDigit()

        fun nextNonWsChar(from: Int): Char? {
            var k = from
            while (k < len && (source[k] == ' ' || source[k] == '\t')) k++
            return if (k < len) source[k] else null
        }

        while (i < len) {
            val c = source[i]

            // Whitespace / Newline
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                val start = i
                var sawNewline = false
                while (i < len && (source[i] == ' ' || source[i] == '\t' || source[i] == '\r' || source[i] == '\n')) {
                    if (source[i] == '\n' || source[i] == '\r') sawNewline = true
                    i++
                }
                tokens.add(PythonToken(PythonTokenType.WHITESPACE, start, i))
                if (sawNewline) {
                    atLineStart = true
                    expectDefName = false
                    expectClassName = false
                    expectImportName = false
                    importingNumpy = false
                    afterDot = false
                    afterNumPyDot = false
                }
                continue
            }

            // Comment (# to end of line)
            if (c == '#') {
                val start = i
                while (i < len && source[i] != '\n' && source[i] != '\r') i++
                tokens.add(PythonToken(PythonTokenType.COMMENT, start, i))
                continue
            }

            // Decorator at line start
            if (c == '@' && atLineStart) {
                val start = i
                i++
                while (i < len && (isIdentPart(source[i]) || source[i] == '.')) i++
                tokens.add(PythonToken(PythonTokenType.DECORATOR, start, i))
                atLineStart = false
                prevNonWsType = PythonTokenType.DECORATOR
                continue
            }

            // String prefixes: r/f/b/u/R/F/B/U (up to 2 chars) followed by quote
            if (c in "rRbBuUfF") {
                val prefixLen = when {
                    i + 2 < len && source[i + 1] in "rRbBuUfF" && (source[i + 2] == '\'' || source[i + 2] == '"') -> 2
                    i + 1 < len && (source[i + 1] == '\'' || source[i + 1] == '"') -> 1
                    else -> 0
                }
                if (prefixLen > 0) {
                    val start = i
                    i = scanString(source, i + prefixLen)
                    tokens.add(PythonToken(PythonTokenType.STRING, start, i))
                    atLineStart = false
                    afterDot = false
                    afterNumPyDot = false
                    prevNonWsType = PythonTokenType.STRING
                    continue
                }
            }

            // Plain string literal ('...', "...", '''...''', """...""")
            if (c == '\'' || c == '"') {
                val start = i
                i = scanString(source, i)
                tokens.add(PythonToken(PythonTokenType.STRING, start, i))
                atLineStart = false
                afterDot = false
                afterNumPyDot = false
                prevNonWsType = PythonTokenType.STRING
                continue
            }

            // Number literal (hex/bin/oct/int/float/sci/complex)
            if (c.isDigit() || (c == '.' && i + 1 < len && source[i + 1].isDigit())) {
                val start = i
                i = scanNumber(source, i)
                tokens.add(PythonToken(PythonTokenType.NUMBER, start, i))
                atLineStart = false
                afterDot = false
                afterNumPyDot = false
                prevNonWsType = PythonTokenType.NUMBER
                continue
            }

            // Identifiers, keywords, builtins, NumPy namespace/attributes, defs, calls
            if (isIdentStart(c)) {
                val start = i
                i++
                while (i < len && isIdentPart(source[i])) i++
                val word = source.substring(start, i)
                val nextChar = nextNonWsChar(i)

                val type = when {
                    expectDefName -> {
                        expectDefName = false
                        PythonTokenType.FUNCTION_DEF
                    }
                    expectClassName -> {
                        expectClassName = false
                        PythonTokenType.CLASS_NAME
                    }
                    expectImportName -> {
                        if (prevNonWsWord == "as") {
                            if (word != "import" && importingNumpy) numpyAlias = word
                            importingNumpy = false
                            if (nextChar != ',') expectImportName = false
                        } else if (word == "numpy") {
                            importingNumpy = true
                        }
                        when (word) {
                            "import", "as" -> PythonTokenType.KEYWORD
                            else -> PythonTokenType.IMPORT_MODULE
                        }
                    }
                    word in KEYWORDS -> {
                        when (word) {
                            "def" -> expectDefName = true
                            "class" -> expectClassName = true
                            "import", "from" -> {
                                expectImportName = true
                                importingNumpy = false
                            }
                        }
                        afterNumPyDot = false
                        PythonTokenType.KEYWORD
                    }
                    word in CONSTANTS -> PythonTokenType.CONSTANT
                    afterNumPyDot -> {
                        // Keep chain alive for np.linalg.norm(), np.random.randn(), etc.
                        afterNumPyDot = (nextChar == '.')
                        PythonTokenType.NUMPY_ATTR
                    }
                    !afterDot && (word == numpyAlias || word == "numpy" || word == "np") -> {
                        if (nextChar == '.') afterNumPyDot = true
                        PythonTokenType.NUMPY_NAMESPACE
                    }
                    afterDot && nextChar == '(' -> PythonTokenType.FUNCTION_CALL
                    afterDot -> PythonTokenType.IDENTIFIER
                    nextChar == '(' && word in BUILTINS -> PythonTokenType.BUILTIN
                    nextChar == '(' -> PythonTokenType.FUNCTION_CALL
                    word in BUILTINS -> PythonTokenType.BUILTIN
                    word.length >= 2 && word[0].isUpperCase() && word.any { it.isLowerCase() } -> PythonTokenType.CLASS_NAME
                    word.length >= 2 && word.all { it.isUpperCase() || it.isDigit() || it == '_' } -> PythonTokenType.CONSTANT
                    else -> PythonTokenType.IDENTIFIER
                }

                if (type != PythonTokenType.NUMPY_ATTR && type != PythonTokenType.NUMPY_NAMESPACE) {
                    afterNumPyDot = false
                }
                afterDot = false
                atLineStart = false
                prevNonWsWord = word
                prevNonWsType = type
                tokens.add(PythonToken(type, start, i))
                continue
            }

            // Multi-char operators
            val matchedMulti = MULTI_CHAR_OPS.firstOrNull { op ->
                source.startsWith(op, startIndex = i)
            }
            if (matchedMulti != null) {
                tokens.add(PythonToken(PythonTokenType.OPERATOR, i, i + matchedMulti.length))
                i += matchedMulti.length
                atLineStart = false
                afterDot = false
                afterNumPyDot = false
                prevNonWsType = PythonTokenType.OPERATOR
                continue
            }

            // Single-char operators
            if (c in SINGLE_CHAR_OPS) {
                tokens.add(PythonToken(PythonTokenType.OPERATOR, i, i + 1))
                i++
                atLineStart = false
                afterDot = false
                afterNumPyDot = false
                prevNonWsType = PythonTokenType.OPERATOR
                continue
            }

            // Punctuation
            if (c in PUNCT_CHARS) {
                tokens.add(PythonToken(PythonTokenType.PUNCTUATION, i, i + 1))
                if (c == '.') {
                    afterDot = true
                    if (prevNonWsType == PythonTokenType.NUMPY_NAMESPACE || prevNonWsType == PythonTokenType.NUMPY_ATTR) {
                        afterNumPyDot = true
                    }
                } else {
                    afterDot = false
                    afterNumPyDot = false
                }
                if (c == ',' && expectImportName) {
                    // continue expecting module imports after comma
                } else if (c == ';' || c == ')') {
                    expectImportName = false
                }
                i++
                atLineStart = false
                prevNonWsType = PythonTokenType.PUNCTUATION
                continue
            }

            // Fallback single character
            tokens.add(PythonToken(PythonTokenType.IDENTIFIER, i, i + 1))
            i++
            atLineStart = false
            afterDot = false
            afterNumPyDot = false
        }

        return tokens
    }

    private fun scanString(source: String, quoteStart: Int): Int {
        val len = source.length
        val quote = source[quoteStart]
        val isTriple = quoteStart + 2 < len &&
            source[quoteStart + 1] == quote &&
            source[quoteStart + 2] == quote
        var i = if (isTriple) quoteStart + 3 else quoteStart + 1

        while (i < len) {
            val ch = source[i]
            if (ch == '\\' && i + 1 < len) {
                i += 2
                continue
            }
            if (isTriple) {
                if (ch == quote && i + 2 < len && source[i + 1] == quote && source[i + 2] == quote) {
                    return i + 3
                }
            } else {
                if (ch == quote) return i + 1
                if (ch == '\n' || ch == '\r') return i // unterminated single-line string stops at newline
            }
            i++
        }
        return len
    }

    private fun scanNumber(source: String, start: Int): Int {
        val len = source.length
        var i = start
        if (source[i] == '0' && i + 1 < len) {
            val next = source[i + 1]
            if (next == 'x' || next == 'X') {
                i += 2
                while (i < len && (source[i].isDigit() || source[i] in 'a'..'f' || source[i] in 'A'..'F' || source[i] == '_')) i++
                return i
            }
            if (next == 'b' || next == 'B') {
                i += 2
                while (i < len && (source[i] == '0' || source[i] == '1' || source[i] == '_')) i++
                return i
            }
            if (next == 'o' || next == 'O') {
                i += 2
                while (i < len && (source[i] in '0'..'7' || source[i] == '_')) i++
                return i
            }
        }
        while (i < len && (source[i].isDigit() || source[i] == '_')) i++
        if (i < len && source[i] == '.' && !(i + 1 < len && source[i + 1] == '.')) {
            i++
            while (i < len && (source[i].isDigit() || source[i] == '_')) i++
        }
        if (i < len && (source[i] == 'e' || source[i] == 'E')) {
            var e = i + 1
            if (e < len && (source[e] == '+' || source[e] == '-')) e++
            if (e < len && source[e].isDigit()) {
                i = e
                while (i < len && (source[i].isDigit() || source[i] == '_')) i++
            }
        }
        if (i < len && (source[i] == 'j' || source[i] == 'J')) i++
        return i
    }
}

/** Formats Python source text into a syntax-highlighted [AnnotatedString] with zero text changes. */
fun highlightPythonAnnotatedString(
    code: String,
    palette: PythonSyntaxPalette
): AnnotatedString = buildAnnotatedString {
    append(code)
    if (code.isEmpty()) return@buildAnnotatedString
    addStyle(SpanStyle(color = palette.base), 0, code.length)
    val tokens = PythonLexer.tokenize(code)
    for (tok in tokens) {
        val style = when (tok.type) {
            PythonTokenType.WHITESPACE -> continue
            PythonTokenType.COMMENT -> SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic)
            PythonTokenType.STRING -> SpanStyle(color = palette.string)
            PythonTokenType.NUMBER -> SpanStyle(color = palette.number)
            PythonTokenType.KEYWORD -> SpanStyle(color = palette.keyword, fontWeight = FontWeight.SemiBold)
            PythonTokenType.CONSTANT -> SpanStyle(color = palette.constant, fontWeight = FontWeight.Medium)
            PythonTokenType.BUILTIN -> SpanStyle(color = palette.builtin)
            PythonTokenType.DECORATOR -> SpanStyle(color = palette.decorator, fontStyle = FontStyle.Italic)
            PythonTokenType.IMPORT_MODULE -> SpanStyle(color = palette.importModule)
            PythonTokenType.FUNCTION_DEF -> SpanStyle(color = palette.functionDef, fontWeight = FontWeight.SemiBold)
            PythonTokenType.CLASS_NAME -> SpanStyle(color = palette.className, fontWeight = FontWeight.SemiBold)
            PythonTokenType.NUMPY_NAMESPACE -> SpanStyle(color = palette.numpyNamespace, fontWeight = FontWeight.SemiBold)
            PythonTokenType.NUMPY_ATTR -> SpanStyle(color = palette.numpyAttr, fontWeight = FontWeight.Medium)
            PythonTokenType.FUNCTION_CALL -> SpanStyle(color = palette.functionCall)
            PythonTokenType.OPERATOR -> SpanStyle(color = palette.operator)
            PythonTokenType.PUNCTUATION -> SpanStyle(color = palette.punctuation)
            PythonTokenType.IDENTIFIER -> SpanStyle(color = palette.base)
        }
        addStyle(style, tok.start, tok.end)
    }
}

/**
 * Identity-mapped [VisualTransformation] that applies token-aware Python syntax highlighting
 * inside `BasicTextField` while keeping cursor position, selection, copy/paste, and IME intact.
 */
class PythonSyntaxVisualTransformation(
    private val palette: PythonSyntaxPalette
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            highlightPythonAnnotatedString(text.text, palette),
            OffsetMapping.Identity
        )
    }
}

@Composable
fun rememberPythonSyntaxPalette(): PythonSyntaxPalette {
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    return remember(cs.surface, cs.background, cs.primary, cs.outlineVariant) {
        buildPythonSyntaxPalette(cs)
    }
}
