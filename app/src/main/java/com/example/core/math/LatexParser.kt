package com.example.core.math

/**
 * Pure Kotlin, 100% offline LaTeX AST parser supporting:
 * - Inline & display equations, multi-line \begin{aligned}...\end{aligned}
 * - Fractions (\frac{a}{b}), roots (\sqrt{x}), powers (^), subscripts (_)
 * - Matrices (\begin{bmatrix}, \begin{pmatrix}, \begin{vmatrix})
 * - Big operators with upper/lower limits (\sum, \prod, \int, \lim)
 * - Accents (\hat, \bar, \vec, \tilde), \text{...}, \mathbf{...}, \mathbb{...}
 * - Greek letters, relations, arrows, norms (\|), brackets (\left, \right)
 */
sealed class MathNode {
    data class Row(val children: List<MathNode>) : MathNode()
    data class Text(val value: String, val italic: Boolean = false, val bold: Boolean = false) : MathNode()
    data class Symbol(val value: String, val italic: Boolean = false) : MathNode()
    data class Frac(val numerator: MathNode, val denominator: MathNode) : MathNode()
    data class Sqrt(val radicand: MathNode, val degree: MathNode? = null) : MathNode()
    data class Script(
        val base: MathNode,
        val sub: MathNode? = null,
        val sup: MathNode? = null
    ) : MathNode()
    data class BigOp(
        val op: String,
        val lower: MathNode? = null,
        val upper: MathNode? = null
    ) : MathNode()
    data class MatrixNode(
        val rows: List<List<MathNode>>,
        val leftDelim: String,
        val rightDelim: String
    ) : MathNode()
    data class Aligned(val rows: List<List<MathNode>>) : MathNode()
    data class Accent(val accent: String, val base: MathNode) : MathNode()
    data class Delimited(val left: String, val right: String, val content: MathNode) : MathNode()
    data object Space : MathNode()
}

sealed class RichMathSegment {
    data class Prose(val text: String) : RichMathSegment()
    data class InlineMath(val latex: String) : RichMathSegment()
    data class DisplayMath(val latex: String) : RichMathSegment()
}

/** Splits mixed prose containing \( ... \) inline math and \[ ... \] display math. */
fun parseRichMathSegments(input: String): List<RichMathSegment> {
    if (!input.contains("\\(") && !input.contains("\\[") && !input.contains("$$")) {
        return listOf(RichMathSegment.Prose(input))
    }
    val out = mutableListOf<RichMathSegment>()
    var i = 0
    val n = input.length
    val buf = StringBuilder()

    fun flushProse() {
        if (buf.isNotEmpty()) {
            out.add(RichMathSegment.Prose(buf.toString()))
            buf.clear()
        }
    }

    while (i < n) {
        when {
            i + 1 < n && input[i] == '\\' && input[i + 1] == '[' -> {
                val end = input.indexOf("\\]", i + 2)
                if (end != -1) {
                    flushProse()
                    out.add(RichMathSegment.DisplayMath(input.substring(i + 2, end).trim()))
                    i = end + 2
                } else {
                    buf.append(input[i]); i++
                }
            }
            i + 1 < n && input[i] == '\\' && input[i + 1] == '(' -> {
                val end = input.indexOf("\\)", i + 2)
                if (end != -1) {
                    flushProse()
                    out.add(RichMathSegment.InlineMath(input.substring(i + 2, end).trim()))
                    i = end + 2
                } else {
                    buf.append(input[i]); i++
                }
            }
            i + 1 < n && input[i] == '$' && input[i + 1] == '$' -> {
                val end = input.indexOf("$$", i + 2)
                if (end != -1) {
                    flushProse()
                    out.add(RichMathSegment.DisplayMath(input.substring(i + 2, end).trim()))
                    i = end + 2
                } else {
                    buf.append(input[i]); i++
                }
            }
            else -> {
                buf.append(input[i]); i++
            }
        }
    }
    flushProse()
    return out
}

object LatexSymbols {
    val map: Map<String, String> = mapOf(
        // Lowercase Greek
        "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ",
        "epsilon" to "ε", "varepsilon" to "ε", "zeta" to "ζ", "eta" to "η",
        "theta" to "θ", "vartheta" to "ϑ", "iota" to "ι", "kappa" to "κ",
        "lambda" to "λ", "mu" to "μ", "nu" to "ν", "xi" to "ξ",
        "pi" to "π", "rho" to "ρ", "sigma" to "σ", "tau" to "τ",
        "upsilon" to "υ", "phi" to "φ", "varphi" to "φ", "chi" to "χ",
        "psi" to "ψ", "omega" to "ω",
        // Uppercase Greek
        "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ", "Lambda" to "Λ",
        "Xi" to "Ξ", "Pi" to "Π", "Sigma" to "Σ", "Phi" to "Φ", "Psi" to "Ψ", "Omega" to "Ω",
        // Calculus & operators
        "partial" to "∂", "nabla" to "∇", "infty" to "∞",
        "cdot" to "·", "times" to "×", "div" to "÷", "pm" to "±", "mp" to "∓",
        "circ" to "∘", "odot" to "⊙", "otimes" to "⊗", "ast" to "∗",
        // Relations
        "leq" to "≤", "le" to "≤", "geq" to "≥", "ge" to "≥",
        "neq" to "≠", "ne" to "≠", "approx" to "≈", "equiv" to "≡",
        "sim" to "∼", "propto" to "∝", "ll" to "≪", "gg" to "≫",
        // Logic & Sets
        "in" to "∈", "notin" to "∉", "subset" to "⊂", "subseteq" to "⊆",
        "cup" to "∪", "cap" to "∩", "emptyset" to "∅", "forall" to "∀", "exists" to "∃",
        "neg" to "¬", "land" to "∧", "lor" to "∨",
        // Arrows
        "to" to "→", "rightarrow" to "→", "leftarrow" to "←", "gets" to "←",
        "leftrightarrow" to "↔", "Rightarrow" to "⇒", "Leftarrow" to "⇐",
        "Leftrightarrow" to "⇔", "iff" to "⟺", "mapsto" to "↦",
        // Misc
        "ldots" to "…", "dots" to "…", "cdots" to "⋯", "vdots" to "⋮", "ddots" to "⋱",
        "|" to "‖", "Vert" to "‖", "vert" to "|", "lVert" to "‖", "rVert" to "‖",
        "langle" to "⟨", "rangle" to "⟩", "lceil" to "⌈", "rceil" to "⌉",
        "lfloor" to "⌊", "rfloor" to "⌋", "mid" to "|", "backslash" to "\\",
        "prime" to "′", "quad" to "  ", "qquad" to "    ", "," to " ", ";" to " ", ":" to " ",
        "%" to "%", "{" to "{", "}" to "}", "&" to "&", "_" to "_"
    )

    val bigOps: Map<String, String> = mapOf(
        "sum" to "∑",
        "prod" to "∏",
        "int" to "∫",
        "iint" to "∬",
        "lim" to "lim",
        "max" to "max",
        "min" to "min",
        "argmax" to "arg max",
        "argmin" to "arg min"
    )

    val knownFuncs: Set<String> = setOf(
        "sin", "cos", "tan", "cot", "sec", "csc",
        "sinh", "cosh", "tanh", "exp", "log", "ln", "det", "dim", "tr", "rank",
        "relu", "ReLU", "softmax", "Softmax", "sigmoid", "Var", "Cov", "E", "P",
        "MAE", "MSE", "RMSE", "BCE", "Attention", "MultiHead", "LayerNorm", "FFN", "PE"
    )
}

class LatexParser(private val src: String) {
    private var pos = 0

    fun parse(): MathNode = parseSequence(stopAt = emptySet())

    private fun peek(): Char? = if (pos < src.length) src[pos] else null
    private fun next(): Char = src[pos++]

    private fun skipSpaces() {
        while (pos < src.length && src[pos].isWhitespace()) pos++
    }

    private fun parseGroup(): MathNode {
        skipSpaces()
        val ch = peek() ?: return MathNode.Text("")
        return if (ch == '{') {
            next()
            val inner = parseSequence(stopAt = setOf("}"))
            if (peek() == '}') next()
            inner
        } else {
            parseAtom() ?: MathNode.Text("")
        }
    }

    private fun readCommandName(): String {
        val sb = StringBuilder()
        if (pos < src.length && !src[pos].isLetter()) {
            sb.append(next())
            return sb.toString()
        }
        while (pos < src.length && src[pos].isLetter()) {
            sb.append(next())
        }
        return sb.toString()
    }

    private fun readRawBrace(): String {
        skipSpaces()
        if (peek() != '{') return ""
        next()
        val sb = StringBuilder()
        var depth = 1
        while (pos < src.length && depth > 0) {
            val c = next()
            when (c) {
                '{' -> { depth++; sb.append(c) }
                '}' -> { depth--; if (depth > 0) sb.append(c) }
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun parseSequence(stopAt: Set<String>): MathNode {
        val nodes = mutableListOf<MathNode>()
        while (pos < src.length) {
            skipSpaces()
            if (pos >= src.length) break
            // Check stop markers
            if (stopAt.any { marker -> src.startsWith(marker, pos) }) break
            val atom = parseAtom() ?: break
            var node = atom
            // Attach subscripts & superscripts
            var sub: MathNode? = null
            var sup: MathNode? = null
            var changed = true
            while (changed) {
                skipSpaces()
                changed = false
                when (peek()) {
                    '_' -> {
                        next()
                        sub = parseGroup()
                        changed = true
                    }
                    '^' -> {
                        next()
                        sup = parseGroup()
                        changed = true
                    }
                }
            }
            if (sub != null || sup != null) {
                node = if (node is MathNode.BigOp) {
                    node.copy(lower = sub ?: node.lower, upper = sup ?: node.upper)
                } else {
                    MathNode.Script(node, sub, sup)
                }
            }
            nodes.add(node)
        }
        return if (nodes.size == 1) nodes[0] else MathNode.Row(nodes)
    }

    private fun parseAtom(): MathNode? {
        skipSpaces()
        val ch = peek() ?: return null
        return when {
            ch == '{' -> {
                next()
                val inner = parseSequence(setOf("}"))
                if (peek() == '}') next()
                inner
            }
            ch == '\\' -> {
                next()
                val cmd = readCommandName()
                parseCommand(cmd)
            }
            ch.isDigit() || ch == '.' -> {
                val sb = StringBuilder()
                while (pos < src.length && (src[pos].isDigit() || src[pos] == '.')) sb.append(next())
                MathNode.Text(sb.toString())
            }
            ch.isLetter() -> {
                next()
                MathNode.Text(ch.toString(), italic = true)
            }
            ch == '-' -> { next(); MathNode.Symbol("−") }
            ch == '+' || ch == '=' || ch == '/' || ch == '*' || ch == ',' || ch == ';' || ch == ':' ||
                ch == '(' || ch == ')' || ch == '[' || ch == ']' || ch == '<' || ch == '>' ||
                ch == '|' || ch == '!' || ch == '\'' -> {
                next()
                MathNode.Symbol(ch.toString())
            }
            else -> {
                next()
                MathNode.Text(ch.toString())
            }
        }
    }

    private fun parseCommand(cmd: String): MathNode {
        if (cmd == "frac" || cmd == "dfrac" || cmd == "tfrac") {
            val num = parseGroup()
            val den = parseGroup()
            return MathNode.Frac(num, den)
        }
        if (cmd == "sqrt") {
            skipSpaces()
            val degree = if (peek() == '[') {
                next()
                val d = parseSequence(setOf("]"))
                if (peek() == ']') next()
                d
            } else null
            return MathNode.Sqrt(parseGroup(), degree)
        }
        if (cmd == "text" || cmd == "textrm" || cmd == "mathrm" || cmd == "operatorname") {
            return MathNode.Text(readRawBrace(), italic = false)
        }
        if (cmd == "mathbf" || cmd == "boldsymbol" || cmd == "bm") {
            val raw = readRawBrace()
            val inner = if (raw.contains("\\")) LatexParser(raw).parse() else MathNode.Text(raw, bold = true)
            return if (inner is MathNode.Text) inner.copy(bold = true, italic = false) else inner
        }
        if (cmd == "mathbb") {
            val raw = readRawBrace()
            val mapped = raw.map {
                when (it) {
                    'R' -> "ℝ"; 'N' -> "ℕ"; 'Z' -> "ℤ"; 'Q' -> "ℚ"; 'C' -> "ℂ"; 'E' -> "𝔼"; 'P' -> "ℙ"
                    else -> it.toString()
                }
            }.joinToString("")
            return MathNode.Text(mapped)
        }
        if (cmd == "mathcal") {
            val raw = readRawBrace()
            val mapped = raw.map {
                when (it) {
                    'D' -> "𝒟"; 'L' -> "ℒ"; 'N' -> "𝒩"; 'X' -> "𝒳"; 'Y' -> "𝒴"; 'O' -> "𝒪"; 'S' -> "𝒮"; 'P' -> "𝒫"; 'R' -> "ℛ"; 'H' -> "ℋ"
                    else -> it.toString()
                }
            }.joinToString("")
            return MathNode.Text(mapped, italic = true)
        }
        if (cmd in listOf("big", "Big", "bigg", "Bigg", "bigl", "bigr", "Bigl", "Bigr")) {
            skipSpaces()
            return MathNode.Symbol(readDelim())
        }
        if (cmd in listOf("hat", "bar", "vec", "tilde", "dot")) {
            val accentChar = when (cmd) {
                "hat" -> "ˆ"; "bar" -> "¯"; "vec" -> "→"; "tilde" -> "˜"; else -> "˙"
            }
            return MathNode.Accent(accentChar, parseGroup())
        }
        if (cmd == "left") {
            skipSpaces()
            val leftDelim = readDelim()
            val content = parseSequence(setOf("\\right"))
            if (src.startsWith("\\right", pos)) {
                pos += 6
                skipSpaces()
                val rightDelim = readDelim()
                return MathNode.Delimited(leftDelim, rightDelim, content)
            }
            return MathNode.Delimited(leftDelim, "", content)
        }
        if (cmd == "right") {
            skipSpaces()
            val d = readDelim()
            return MathNode.Symbol(if (d == ".") "" else d)
        }
        if (cmd == "begin") {
            val env = readRawBrace()
            return parseEnvironment(env)
        }
        if (cmd in LatexSymbols.bigOps) {
            return MathNode.BigOp(LatexSymbols.bigOps[cmd]!!)
        }
        if (cmd in LatexSymbols.knownFuncs) {
            return MathNode.Text(cmd, italic = false)
        }
        if (cmd == "not") {
            skipSpaces()
            if (src.startsWith("\\in", pos)) { pos += 3; return MathNode.Symbol("∉") }
            return MathNode.Symbol("≠")
        }
        if (cmd == "\\") {
            return MathNode.Text("\n")
        }
        if (cmd in LatexSymbols.map) {
            return MathNode.Symbol(LatexSymbols.map[cmd]!!)
        }
        return MathNode.Text(cmd)
    }

    private fun readDelim(): String {
        skipSpaces()
        if (pos >= src.length) return ""
        return if (src[pos] == '\\') {
            next()
            val c = readCommandName()
            LatexSymbols.map[c] ?: c
        } else {
            val c = next().toString()
            if (c == ".") "" else c
        }
    }

    private fun parseEnvironment(env: String): MathNode {
        val endTag = "\\end{$env}"
        val endIdx = src.indexOf(endTag, pos)
        val body = if (endIdx != -1) src.substring(pos, endIdx) else src.substring(pos)
        pos = if (endIdx != -1) endIdx + endTag.length else src.length

        val rawRows = body.split("\\\\").map { it.trim() }.filter { it.isNotEmpty() }
        val parsedRows = rawRows.map { rowStr ->
            rowStr.split("&").map { cell -> LatexParser(cell.trim()).parse() }
        }
        return when (env) {
            "bmatrix" -> MathNode.MatrixNode(parsedRows, "[", "]")
            "pmatrix" -> MathNode.MatrixNode(parsedRows, "(", ")")
            "vmatrix" -> MathNode.MatrixNode(parsedRows, "|", "|")
            "matrix" -> MathNode.MatrixNode(parsedRows, "", "")
            "aligned", "align", "align*", "cases" -> {
                if (env == "cases") MathNode.MatrixNode(parsedRows, "{", "")
                else MathNode.Aligned(parsedRows)
            }
            else -> MathNode.Aligned(parsedRows)
        }
    }
}

fun parseLatex(latex: String): MathNode = runCatching {
    LatexParser(latex.trim()).parse()
}.getOrElse {
    MathNode.Text(latex)
}
