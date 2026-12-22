package com.example.core.numpy

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.random.Random

/**
 * Sandboxed in-app Kotlin interpreter supporting a practical Python/NumPy subset for
 * ML Forge's offline NumPy Coding Lab.
 *
 * NOTE: This is NOT CPython — it executes a deterministic, safe subset with async timeout
 * and instruction-count guards, supporting variables, functions, loops, conditionals,
 * slicing, broadcasting, boolean masking, list comprehensions, and core NumPy/linalg/stats ops.
 */
sealed class PyVal {
    data object NoneVal : PyVal()
    data class BoolVal(val v: Boolean) : PyVal()
    data class NumVal(val v: Double, val isInt: Boolean = false) : PyVal()
    data class StrVal(val v: String) : PyVal()
    data class ListVal(val items: MutableList<PyVal>) : PyVal()
    data class TupleVal(val items: List<PyVal>) : PyVal()
    data class DictVal(val entries: LinkedHashMap<String, PyVal>) : PyVal()
    data class ArrayVal(val arr: NDArray) : PyVal()
    data class FuncVal(
        val name: String,
        val params: List<Pair<String, Expr?>>,
        val body: List<Stmt>,
        val closure: Env
    ) : PyVal()
    data class NativeFn(val name: String, val fn: (List<PyVal>, Map<String, PyVal>) -> PyVal) : PyVal()
    data class ModuleVal(val name: String, val attrs: Map<String, PyVal>) : PyVal()
}

data class NumPyRunResult(
    val ok: Boolean,
    val stdout: String,
    val errorMessage: String? = null,
    val errorLine: Int? = null,
    val errorType: String? = null,
    val envVars: Map<String, PyVal> = emptyMap(),
    val variableSummaries: List<VariableSummary> = emptyList(),
    val durationMs: Long = 0L
)

data class VariableSummary(
    val name: String,
    val typeLabel: String,
    val shapeLabel: String,
    val preview: String
)

data class NumPyTestCase(
    val label: String,
    val setupCode: String = "",
    val assertionCode: String = "",
    val targetVar: String? = null,
    val expectedArray: NDArray? = null,
    val expectedScalar: Double? = null,
    val expectedStdout: String? = null,
    val rtol: Double = 1e-4,
    val atol: Double = 1e-5
)

data class NumPyTestResult(
    val label: String,
    val passed: Boolean,
    val expectedText: String = "",
    val actualText: String = "",
    val errorMessage: String? = null
)

data class NumPyEvalResult(
    val runResult: NumPyRunResult,
    val testResults: List<NumPyTestResult>,
    val allPassed: Boolean
)

class PyRuntimeError(val type: String, override val message: String, val line: Int? = null) : RuntimeException(message)

class Env(val parent: Env? = null) {
    val vars = LinkedHashMap<String, PyVal>()
    fun get(name: String): PyVal = vars[name] ?: parent?.get(name) ?: throw PyRuntimeError("NameError", "name '$name' is not defined")
    fun setLocal(name: String, v: PyVal) { vars[name] = v }
    fun assign(name: String, v: PyVal) {
        if (vars.containsKey(name) || parent == null) vars[name] = v
        else vars[name] = v // Python function assignment creates local unless global
    }
}

sealed interface Expr { val line: Int }
data class LitExpr(val v: PyVal, override val line: Int) : Expr
data class VarExpr(val name: String, override val line: Int) : Expr
data class ListExpr(val elems: List<Expr>, override val line: Int) : Expr
data class TupleExpr(val elems: List<Expr>, override val line: Int) : Expr
data class DictExpr(val pairs: List<Pair<Expr, Expr>>, override val line: Int) : Expr
data class ListCompExpr(val elem: Expr, val target: String, val iter: Expr, val cond: Expr?, val extraTarget: String?, override val line: Int) : Expr
data class UnaryExpr(val op: String, val expr: Expr, override val line: Int) : Expr
data class BinaryExpr(val op: String, val left: Expr, val right: Expr, override val line: Int) : Expr
data class CompareExpr(val left: Expr, val ops: List<Pair<String, Expr>>, override val line: Int) : Expr
data class TernaryExpr(val cond: Expr, val thenE: Expr, val elseE: Expr, override val line: Int) : Expr
data class AttrExpr(val target: Expr, val attr: String, override val line: Int) : Expr
data class CallExpr(val callee: Expr, val args: List<Expr>, val kwargs: List<Pair<String, Expr>>, override val line: Int) : Expr
data class IndexExpr(val target: Expr, val indices: List<IndexSpec>, override val line: Int) : Expr
data class FStringExpr(val parts: List<Either<String, Expr>>, override val line: Int) : Expr
sealed interface Either<out A, out B> {
    data class L<A>(val v: A) : Either<A, Nothing>
    data class R<B>(val v: B) : Either<Nothing, B>
}
sealed interface IndexSpec {
    data class Single(val e: Expr) : IndexSpec
    data class Slice(val start: Expr?, val stop: Expr?, val step: Expr?) : IndexSpec
}

sealed interface Stmt { val line: Int }
data class ExprStmt(val e: Expr, override val line: Int) : Stmt
data class ImportStmt(val module: String, val alias: String, override val line: Int) : Stmt
data class AssignStmt(val targets: List<Expr>, val value: Expr, override val line: Int) : Stmt
data class AugAssignStmt(val target: Expr, val op: String, val value: Expr, override val line: Int) : Stmt
data class IfStmt(val branches: List<Pair<Expr, List<Stmt>>>, val elseBody: List<Stmt>, override val line: Int) : Stmt
data class ForStmt(val targets: List<String>, val iter: Expr, val body: List<Stmt>, override val line: Int) : Stmt
data class WhileStmt(val cond: Expr, val body: List<Stmt>, override val line: Int) : Stmt
data class DefStmt(val name: String, val params: List<Pair<String, Expr?>>, val body: List<Stmt>, override val line: Int) : Stmt
data class ReturnStmt(val value: Expr?, override val line: Int) : Stmt
data class AssertStmt(val cond: Expr, val msg: Expr?, override val line: Int) : Stmt
data class PassStmt(override val line: Int) : Stmt
data class BreakStmt(override val line: Int) : Stmt
data class ContinueStmt(override val line: Int) : Stmt

private class ReturnSignal(val v: PyVal) : Throwable()
private class BreakSignal : Throwable()
private class ContinueSignal : Throwable()

private enum class TokType {
    NEWLINE, INDENT, DEDENT, EOF,
    IDENT, NUM, STR, FSTR,
    LPAREN, RPAREN, LBRACK, RBRACK, LBRACE, RBRACE,
    COMMA, COLON, SEMI, DOT, AT,
    PLUS, MINUS, STAR, SLASH, DSLASH, PERCENT, DSTAR,
    EQ, PEQ, MEQ, SEQ, DEqOp,
    EQEQ, NEQ, LT, LTE, GT, GTE,
    AMP, PIPE, CARET, TILDE,
    KEYWORD
}

private data class Token(val type: TokType, val text: String, val line: Int)

private val KEYWORDS = setOf(
    "import", "from", "as", "def", "return", "if", "elif", "else",
    "for", "in", "while", "break", "continue", "pass",
    "and", "or", "not", "is", "True", "False", "None", "assert"
)

private fun tokenize(source: String): List<Token> {
    val tokens = mutableListOf<Token>()
    val indentStack = mutableListOf(0)
    val lines = source.replace("\r\n", "\n").replace('\r', '\n').split('\n')
    var bracketDepth = 0

    for (lineIdx in lines.indices) {
        val lineNo = lineIdx + 1
        val raw = lines[lineIdx]
        var i = 0
        while (i < raw.length && (raw[i] == ' ' || raw[i] == '\t')) i++
        if (i >= raw.length || raw[i] == '#') continue

        if (bracketDepth == 0) {
            val indent = raw.substring(0, i).sumOf { if (it == '\t') 4 else 1 }
            val top = indentStack.last()
            if (indent > top) {
                indentStack.add(indent)
                tokens.add(Token(TokType.INDENT, "", lineNo))
            } else {
                while (indent < indentStack.last()) {
                    indentStack.removeAt(indentStack.lastIndex)
                    tokens.add(Token(TokType.DEDENT, "", lineNo))
                }
                if (indent != indentStack.last()) {
                    throw PyRuntimeError("IndentationError", "unexpected indent", lineNo)
                }
            }
        }

        while (i < raw.length) {
            val c = raw[i]
            when {
                c == ' ' || c == '\t' -> i++
                c == '#' -> break
                c == 'f' && i + 1 < raw.length && (raw[i + 1] == '"' || raw[i + 1] == '\'') -> {
                    val q = raw[i + 1]; i += 2
                    val sb = StringBuilder()
                    while (i < raw.length && raw[i] != q) {
                        if (raw[i] == '\\' && i + 1 < raw.length) {
                            sb.append(unescape(raw[i + 1])); i += 2
                        } else sb.append(raw[i++])
                    }
                    if (i >= raw.length) throw PyRuntimeError("SyntaxError", "unterminated f-string", lineNo)
                    i++
                    tokens.add(Token(TokType.FSTR, sb.toString(), lineNo))
                }
                c == '"' || c == '\'' -> {
                    val q = c; i++
                    val sb = StringBuilder()
                    while (i < raw.length && raw[i] != q) {
                        if (raw[i] == '\\' && i + 1 < raw.length) {
                            sb.append(unescape(raw[i + 1])); i += 2
                        } else sb.append(raw[i++])
                    }
                    if (i >= raw.length) throw PyRuntimeError("SyntaxError", "unterminated string literal", lineNo)
                    i++
                    tokens.add(Token(TokType.STR, sb.toString(), lineNo))
                }
                c.isDigit() || (c == '.' && i + 1 < raw.length && raw[i + 1].isDigit()) -> {
                    val start = i
                    while (i < raw.length && (raw[i].isDigit() || raw[i] == '.')) i++
                    if (i < raw.length && (raw[i] == 'e' || raw[i] == 'E')) {
                        i++
                        if (i < raw.length && (raw[i] == '+' || raw[i] == '-')) i++
                        while (i < raw.length && raw[i].isDigit()) i++
                    }
                    tokens.add(Token(TokType.NUM, raw.substring(start, i), lineNo))
                }
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < raw.length && (raw[i].isLetterOrDigit() || raw[i] == '_')) i++
                    val word = raw.substring(start, i)
                    tokens.add(Token(if (word in KEYWORDS) TokType.KEYWORD else TokType.IDENT, word, lineNo))
                }
                c == '(' -> { bracketDepth++; tokens.add(Token(TokType.LPAREN, "(", lineNo)); i++ }
                c == ')' -> { bracketDepth = (bracketDepth - 1).coerceAtLeast(0); tokens.add(Token(TokType.RPAREN, ")", lineNo)); i++ }
                c == '[' -> { bracketDepth++; tokens.add(Token(TokType.LBRACK, "[", lineNo)); i++ }
                c == ']' -> { bracketDepth = (bracketDepth - 1).coerceAtLeast(0); tokens.add(Token(TokType.RBRACK, "]", lineNo)); i++ }
                c == '{' -> { bracketDepth++; tokens.add(Token(TokType.LBRACE, "{", lineNo)); i++ }
                c == '}' -> { bracketDepth = (bracketDepth - 1).coerceAtLeast(0); tokens.add(Token(TokType.RBRACE, "}", lineNo)); i++ }
                c == ',' -> { tokens.add(Token(TokType.COMMA, ",", lineNo)); i++ }
                c == ':' -> { tokens.add(Token(TokType.COLON, ":", lineNo)); i++ }
                c == ';' -> { tokens.add(Token(TokType.SEMI, ";", lineNo)); i++ }
                c == '.' -> { tokens.add(Token(TokType.DOT, ".", lineNo)); i++ }
                c == '@' -> { tokens.add(Token(TokType.AT, "@", lineNo)); i++ }
                c == '&' -> { tokens.add(Token(TokType.AMP, "&", lineNo)); i++ }
                c == '|' -> { tokens.add(Token(TokType.PIPE, "|", lineNo)); i++ }
                c == '^' -> { tokens.add(Token(TokType.CARET, "^", lineNo)); i++ }
                c == '~' -> { tokens.add(Token(TokType.TILDE, "~", lineNo)); i++ }
                c == '+' -> if (peekEq(raw, i)) { tokens.add(Token(TokType.PEQ, "+=", lineNo)); i += 2 } else { tokens.add(Token(TokType.PLUS, "+", lineNo)); i++ }
                c == '-' -> if (peekEq(raw, i)) { tokens.add(Token(TokType.MEQ, "-=", lineNo)); i += 2 } else { tokens.add(Token(TokType.MINUS, "-", lineNo)); i++ }
                c == '*' -> when {
                    i + 1 < raw.length && raw[i + 1] == '*' -> { tokens.add(Token(TokType.DSTAR, "**", lineNo)); i += 2 }
                    peekEq(raw, i) -> { tokens.add(Token(TokType.SEQ, "*=", lineNo)); i += 2 }
                    else -> { tokens.add(Token(TokType.STAR, "*", lineNo)); i++ }
                }
                c == '/' -> when {
                    i + 1 < raw.length && raw[i + 1] == '/' -> { tokens.add(Token(TokType.DSLASH, "//", lineNo)); i += 2 }
                    peekEq(raw, i) -> { tokens.add(Token(TokType.DEqOp, "/=", lineNo)); i += 2 }
                    else -> { tokens.add(Token(TokType.SLASH, "/", lineNo)); i++ }
                }
                c == '%' -> { tokens.add(Token(TokType.PERCENT, "%", lineNo)); i++ }
                c == '=' -> if (peekEq(raw, i)) { tokens.add(Token(TokType.EQEQ, "==", lineNo)); i += 2 } else { tokens.add(Token(TokType.EQ, "=", lineNo)); i++ }
                c == '!' -> if (peekEq(raw, i)) { tokens.add(Token(TokType.NEQ, "!=", lineNo)); i += 2 } else throw PyRuntimeError("SyntaxError", "unexpected '!'", lineNo)
                c == '<' -> if (peekEq(raw, i)) { tokens.add(Token(TokType.LTE, "<=", lineNo)); i += 2 } else { tokens.add(Token(TokType.LT, "<", lineNo)); i++ }
                c == '>' -> if (peekEq(raw, i)) { tokens.add(Token(TokType.GTE, ">=", lineNo)); i += 2 } else { tokens.add(Token(TokType.GT, ">", lineNo)); i++ }
                else -> throw PyRuntimeError("SyntaxError", "unexpected character '$c'", lineNo)
            }
        }
        if (bracketDepth == 0) tokens.add(Token(TokType.NEWLINE, "", lineNo))
    }

    while (indentStack.size > 1) {
        indentStack.removeAt(indentStack.lastIndex)
        tokens.add(Token(TokType.DEDENT, "", lines.size))
    }
    tokens.add(Token(TokType.EOF, "", lines.size))
    return tokens
}

private fun peekEq(s: String, i: Int) = i + 1 < s.length && s[i + 1] == '='
private fun unescape(c: Char): Char = when (c) {
    'n' -> '\n'; 't' -> '\t'; 'r' -> '\r'; '\\' -> '\\'; '\'' -> '\''; '"' -> '"'; else -> c
}

private class Parser(val tokens: List<Token>) {
    var pos = 0
    fun cur() = tokens[pos]
    fun peek(off: Int = 1) = tokens.getOrElse(pos + off) { tokens.last() }
    fun match(type: TokType, text: String? = null): Boolean {
        val t = cur()
        if (t.type == type && (text == null || t.text == text)) { pos++; return true }
        return false
    }
    fun expect(type: TokType, text: String? = null): Token {
        val t = cur()
        if (t.type == type && (text == null || t.text == text)) { pos++; return t }
        throw PyRuntimeError("SyntaxError", "expected ${text ?: type.name}, got '${t.text}'", t.line)
    }
    fun skipNewlines() { while (match(TokType.NEWLINE) || match(TokType.SEMI)) {} }

    fun parseProgram(): List<Stmt> {
        val stmts = mutableListOf<Stmt>()
        skipNewlines()
        while (cur().type != TokType.EOF) {
            stmts.add(parseStmt())
            skipNewlines()
        }
        return stmts
    }

    fun parseBlock(): List<Stmt> {
        if (cur().type != TokType.NEWLINE) {
            val single = parseSimpleStmt()
            skipNewlines()
            return listOf(single)
        }
        expect(TokType.NEWLINE)
        expect(TokType.INDENT)
        val body = mutableListOf<Stmt>()
        skipNewlines()
        while (cur().type != TokType.DEDENT && cur().type != TokType.EOF) {
            body.add(parseStmt())
            skipNewlines()
        }
        match(TokType.DEDENT)
        return body
    }

    fun parseStmt(): Stmt = when {
        cur().type == TokType.KEYWORD && cur().text == "def" -> parseDef()
        cur().type == TokType.KEYWORD && cur().text == "if" -> parseIf()
        cur().type == TokType.KEYWORD && cur().text == "for" -> parseFor()
        cur().type == TokType.KEYWORD && cur().text == "while" -> parseWhile()
        else -> parseSimpleStmt().also { while (match(TokType.NEWLINE) || match(TokType.SEMI)) {} }
    }

    fun parseSimpleStmt(): Stmt {
        val line = cur().line
        return when {
            cur().type == TokType.KEYWORD && cur().text == "import" -> {
                pos++
                val mod = expect(TokType.IDENT).text
                val full = buildString {
                    append(mod)
                    while (match(TokType.DOT)) { append('.'); append(expect(TokType.IDENT).text) }
                }
                val alias = if (match(TokType.KEYWORD, "as")) expect(TokType.IDENT).text else full.substringBefore('.')
                ImportStmt(full, alias, line)
            }
            cur().type == TokType.KEYWORD && cur().text == "from" -> {
                pos++
                val mod = expect(TokType.IDENT).text
                expect(TokType.KEYWORD, "import")
                val what = expect(TokType.IDENT).text
                val alias = if (match(TokType.KEYWORD, "as")) expect(TokType.IDENT).text else what
                ImportStmt("$mod.$what", alias, line)
            }
            match(TokType.KEYWORD, "return") -> {
                val v = if (cur().type == TokType.NEWLINE || cur().type == TokType.SEMI || cur().type == TokType.EOF) null else parseTupleOrExpr()
                ReturnStmt(v, line)
            }
            match(TokType.KEYWORD, "assert") -> {
                val cond = parseExpr()
                val msg = if (match(TokType.COMMA)) parseExpr() else null
                AssertStmt(cond, msg, line)
            }
            match(TokType.KEYWORD, "pass") -> PassStmt(line)
            match(TokType.KEYWORD, "break") -> BreakStmt(line)
            match(TokType.KEYWORD, "continue") -> ContinueStmt(line)
            else -> {
                val lhs = parseTupleOrExpr()
                when {
                    match(TokType.EQ) -> {
                        val targets = if (lhs is TupleExpr) lhs.elems else listOf(lhs)
                        val rhs = parseTupleOrExpr()
                        AssignStmt(targets, rhs, line)
                    }
                    match(TokType.PEQ) -> AugAssignStmt(lhs, "+", parseExpr(), line)
                    match(TokType.MEQ) -> AugAssignStmt(lhs, "-", parseExpr(), line)
                    match(TokType.SEQ) -> AugAssignStmt(lhs, "*", parseExpr(), line)
                    match(TokType.DEqOp) -> AugAssignStmt(lhs, "/", parseExpr(), line)
                    else -> ExprStmt(lhs, line)
                }
            }
        }
    }

    fun parseDef(): Stmt {
        val line = expect(TokType.KEYWORD, "def").line
        val name = expect(TokType.IDENT).text
        expect(TokType.LPAREN)
        val params = mutableListOf<Pair<String, Expr?>>()
        while (!match(TokType.RPAREN)) {
            val pn = expect(TokType.IDENT).text
            val def = if (match(TokType.EQ)) parseExpr() else null
            params.add(pn to def)
            if (!match(TokType.COMMA)) { expect(TokType.RPAREN); break }
        }
        expect(TokType.COLON)
        val body = parseBlock()
        return DefStmt(name, params, body, line)
    }

    fun parseIf(): Stmt {
        val line = expect(TokType.KEYWORD, "if").line
        val branches = mutableListOf<Pair<Expr, List<Stmt>>>()
        val c0 = parseExpr(); expect(TokType.COLON)
        branches.add(c0 to parseBlock())
        while (match(TokType.KEYWORD, "elif")) {
            val ci = parseExpr(); expect(TokType.COLON)
            branches.add(ci to parseBlock())
        }
        val elseBody = if (match(TokType.KEYWORD, "else")) {
            expect(TokType.COLON); parseBlock()
        } else emptyList()
        return IfStmt(branches, elseBody, line)
    }

    fun parseFor(): Stmt {
        val line = expect(TokType.KEYWORD, "for").line
        val targets = mutableListOf(expect(TokType.IDENT).text)
        while (match(TokType.COMMA)) targets.add(expect(TokType.IDENT).text)
        expect(TokType.KEYWORD, "in")
        val iter = parseExpr()
        expect(TokType.COLON)
        return ForStmt(targets, iter, parseBlock(), line)
    }

    fun parseWhile(): Stmt {
        val line = expect(TokType.KEYWORD, "while").line
        val cond = parseExpr(); expect(TokType.COLON)
        return WhileStmt(cond, parseBlock(), line)
    }

    fun parseTupleOrExpr(): Expr {
        val line = cur().line
        val first = parseExpr()
        if (!match(TokType.COMMA)) return first
        val elems = mutableListOf(first)
        if (cur().type != TokType.NEWLINE && cur().type != TokType.EQ && cur().type != TokType.RPAREN && cur().type != TokType.EOF) {
            elems.add(parseExpr())
            while (match(TokType.COMMA)) {
                if (cur().type == TokType.NEWLINE || cur().type == TokType.EQ || cur().type == TokType.RPAREN || cur().type == TokType.EOF) break
                elems.add(parseExpr())
            }
        }
        return TupleExpr(elems, line)
    }

    fun parseExpr(): Expr {
        val e = parseOr()
        if (match(TokType.KEYWORD, "if")) {
            val cond = parseOr()
            expect(TokType.KEYWORD, "else")
            val alt = parseExpr()
            return TernaryExpr(cond, e, alt, e.line)
        }
        return e
    }

    fun parseOr(): Expr {
        var l = parseAnd()
        while (match(TokType.KEYWORD, "or")) l = BinaryExpr("or", l, parseAnd(), l.line)
        return l
    }

    fun parseAnd(): Expr {
        var l = parseNot()
        while (match(TokType.KEYWORD, "and")) l = BinaryExpr("and", l, parseNot(), l.line)
        return l
    }

    fun parseNot(): Expr {
        if (cur().type == TokType.KEYWORD && cur().text == "not") {
            val t = tokens[pos++]
            return UnaryExpr("not", parseNot(), t.line)
        }
        return parseCompare()
    }

    fun parseCompare(): Expr {
        val left = parseBitOr()
        val ops = mutableListOf<Pair<String, Expr>>()
        while (true) {
            val op = when {
                match(TokType.EQEQ) -> "=="
                match(TokType.NEQ) -> "!="
                match(TokType.LT) -> "<"
                match(TokType.LTE) -> "<="
                match(TokType.GT) -> ">"
                match(TokType.GTE) -> ">="
                match(TokType.KEYWORD, "in") -> "in"
                cur().type == TokType.KEYWORD && cur().text == "not" && peek().type == TokType.KEYWORD && peek().text == "in" -> {
                    pos += 2; "not in"
                }
                match(TokType.KEYWORD, "is") -> {
                    if (match(TokType.KEYWORD, "not")) "is not" else "is"
                }
                else -> null
            } ?: break
            ops.add(op to parseBitOr())
        }
        return if (ops.isEmpty()) left else CompareExpr(left, ops, left.line)
    }

    fun parseBitOr(): Expr {
        var l = parseBitAnd()
        while (match(TokType.PIPE)) l = BinaryExpr("|", l, parseBitAnd(), l.line)
        return l
    }

    fun parseBitAnd(): Expr {
        var l = parseAdd()
        while (match(TokType.AMP)) l = BinaryExpr("&", l, parseAdd(), l.line)
        return l
    }

    fun parseAdd(): Expr {
        var l = parseMul()
        while (true) {
            l = when {
                match(TokType.PLUS) -> BinaryExpr("+", l, parseMul(), l.line)
                match(TokType.MINUS) -> BinaryExpr("-", l, parseMul(), l.line)
                else -> return l
            }
        }
    }

    fun parseMul(): Expr {
        var l = parseUnary()
        while (true) {
            l = when {
                match(TokType.STAR) -> BinaryExpr("*", l, parseUnary(), l.line)
                match(TokType.AT) -> BinaryExpr("@", l, parseUnary(), l.line)
                match(TokType.SLASH) -> BinaryExpr("/", l, parseUnary(), l.line)
                match(TokType.DSLASH) -> BinaryExpr("//", l, parseUnary(), l.line)
                match(TokType.PERCENT) -> BinaryExpr("%", l, parseUnary(), l.line)
                else -> return l
            }
        }
    }

    fun parseUnary(): Expr {
        val line = cur().line
        return when {
            match(TokType.MINUS) -> UnaryExpr("-", parseUnary(), line)
            match(TokType.PLUS) -> UnaryExpr("+", parseUnary(), line)
            match(TokType.TILDE) -> UnaryExpr("~", parseUnary(), line)
            else -> parsePow()
        }
    }

    fun parsePow(): Expr {
        val b = parsePostfix()
        return if (match(TokType.DSTAR)) BinaryExpr("**", b, parseUnary(), b.line) else b
    }

    fun parsePostfix(): Expr {
        var e = parsePrimary()
        while (true) {
            e = when {
                match(TokType.DOT) -> AttrExpr(e, expect(TokType.IDENT).text, e.line)
                match(TokType.LPAREN) -> {
                    val args = mutableListOf<Expr>()
                    val kwargs = mutableListOf<Pair<String, Expr>>()
                    while (!match(TokType.RPAREN)) {
                        if (cur().type == TokType.IDENT && peek().type == TokType.EQ) {
                            val k = tokens[pos++].text; pos++
                            kwargs.add(k to parseExpr())
                        } else {
                            args.add(parseExpr())
                        }
                        if (!match(TokType.COMMA)) { expect(TokType.RPAREN); break }
                    }
                    CallExpr(e, args, kwargs, e.line)
                }
                match(TokType.LBRACK) -> {
                    val specs = mutableListOf<IndexSpec>()
                    while (!match(TokType.RBRACK)) {
                        specs.add(parseIndexSpec())
                        if (!match(TokType.COMMA)) { expect(TokType.RBRACK); break }
                    }
                    IndexExpr(e, specs, e.line)
                }
                else -> return e
            }
        }
    }

    fun parseIndexSpec(): IndexSpec {
        val start = if (cur().type == TokType.COLON) null else parseExpr()
        if (!match(TokType.COLON)) return IndexSpec.Single(start ?: LitExpr(PyVal.NoneVal, cur().line))
        val stop = if (cur().type == TokType.COLON || cur().type == TokType.COMMA || cur().type == TokType.RBRACK) null else parseExpr()
        val step = if (match(TokType.COLON)) {
            if (cur().type == TokType.COMMA || cur().type == TokType.RBRACK) null else parseExpr()
        } else null
        return IndexSpec.Slice(start, stop, step)
    }

    fun parsePrimary(): Expr {
        val t = cur()
        return when (t.type) {
            TokType.NUM -> {
                pos++
                val isInt = !t.text.contains('.') && !t.text.contains('e', ignoreCase = true)
                LitExpr(PyVal.NumVal(t.text.toDouble(), isInt), t.line)
            }
            TokType.STR -> { pos++; LitExpr(PyVal.StrVal(t.text), t.line) }
            TokType.FSTR -> { pos++; parseFString(t.text, t.line) }
            TokType.KEYWORD -> when (t.text) {
                "True" -> { pos++; LitExpr(PyVal.BoolVal(true), t.line) }
                "False" -> { pos++; LitExpr(PyVal.BoolVal(false), t.line) }
                "None" -> { pos++; LitExpr(PyVal.NoneVal, t.line) }
                else -> throw PyRuntimeError("SyntaxError", "unexpected keyword '${t.text}'", t.line)
            }
            TokType.IDENT -> { pos++; VarExpr(t.text, t.line) }
            TokType.LPAREN -> {
                pos++
                if (match(TokType.RPAREN)) return TupleExpr(emptyList(), t.line)
                val first = parseExpr()
                if (match(TokType.COMMA)) {
                    val elems = mutableListOf(first)
                    if (!match(TokType.RPAREN)) {
                        elems.add(parseExpr())
                        while (match(TokType.COMMA)) {
                            if (cur().type == TokType.RPAREN) break
                            elems.add(parseExpr())
                        }
                        expect(TokType.RPAREN)
                    }
                    TupleExpr(elems, t.line)
                } else {
                    expect(TokType.RPAREN)
                    first
                }
            }
            TokType.LBRACK -> {
                pos++
                if (match(TokType.RBRACK)) return ListExpr(emptyList(), t.line)
                val first = parseExpr()
                if (match(TokType.KEYWORD, "for")) {
                    val target = expect(TokType.IDENT).text
                    val extra = if (match(TokType.COMMA)) expect(TokType.IDENT).text else null
                    expect(TokType.KEYWORD, "in")
                    val iter = parseOr()
                    val cond = if (match(TokType.KEYWORD, "if")) parseExpr() else null
                    expect(TokType.RBRACK)
                    ListCompExpr(first, target, iter, cond, extra, t.line)
                } else {
                    val elems = mutableListOf(first)
                    while (match(TokType.COMMA)) {
                        if (cur().type == TokType.RBRACK) break
                        elems.add(parseExpr())
                    }
                    expect(TokType.RBRACK)
                    ListExpr(elems, t.line)
                }
            }
            TokType.LBRACE -> {
                pos++
                val pairs = mutableListOf<Pair<Expr, Expr>>()
                while (!match(TokType.RBRACE)) {
                    val k = parseExpr(); expect(TokType.COLON); val v = parseExpr()
                    pairs.add(k to v)
                    if (!match(TokType.COMMA)) { expect(TokType.RBRACE); break }
                }
                DictExpr(pairs, t.line)
            }
            else -> throw PyRuntimeError("SyntaxError", "unexpected token '${t.text}'", t.line)
        }
    }

    private fun parseFString(raw: String, line: Int): Expr {
        val parts = mutableListOf<Either<String, Expr>>()
        var i = 0
        val lit = StringBuilder()
        while (i < raw.length) {
            if (raw[i] == '{') {
                if (lit.isNotEmpty()) { parts.add(Either.L(lit.toString())); lit.setLength(0) }
                val end = raw.indexOf('}', i + 1)
                if (end < 0) throw PyRuntimeError("SyntaxError", "unclosed '{' in f-string", line)
                val exprSrc = raw.substring(i + 1, end).substringBefore(':')
                val subTokens = tokenize(exprSrc)
                parts.add(Either.R(Parser(subTokens).parseExpr()))
                i = end + 1
            } else {
                lit.append(raw[i++])
            }
        }
        if (lit.isNotEmpty()) parts.add(Either.L(lit.toString()))
        return FStringExpr(parts, line)
    }
}

private class Interpreter(val maxSteps: Int = 60_000) {
    val stdout = StringBuilder()
    var steps = 0
    var rng = Random(42)
    val rootEnv = Env()

    init { registerBuiltins() }

    private fun tick(line: Int) {
        if (++steps > maxSteps) throw PyRuntimeError("TimeoutError", "Execution step limit reached ($maxSteps ops). Check for infinite loops.", line)
    }

    private fun num(v: PyVal): Double = when (v) {
        is PyVal.NumVal -> v.v
        is PyVal.BoolVal -> if (v.v) 1.0 else 0.0
        is PyVal.ArrayVal -> if (v.arr.ndim == 0) v.arr.data[0] else throw PyRuntimeError("TypeError", "only 0-D arrays can be converted to scalars")
        else -> throw PyRuntimeError("TypeError", "expected number, got ${typeOf(v)}")
    }

    private fun asBool(v: PyVal): Boolean = when (v) {
        is PyVal.BoolVal -> v.v
        is PyVal.NumVal -> v.v != 0.0
        is PyVal.StrVal -> v.v.isNotEmpty()
        is PyVal.ListVal -> v.items.isNotEmpty()
        is PyVal.TupleVal -> v.items.isNotEmpty()
        is PyVal.DictVal -> v.entries.isNotEmpty()
        is PyVal.ArrayVal -> if (v.arr.size == 1) v.arr.data[0] != 0.0 else throw PyRuntimeError("ValueError", "The truth value of an array with more than one element is ambiguous")
        PyVal.NoneVal -> false
        else -> true
    }

    private fun toNDArray(v: PyVal): NDArray = when (v) {
        is PyVal.ArrayVal -> v.arr
        is PyVal.NumVal -> NDArray.scalar(v.v, if (v.isInt) "int64" else "float64")
        is PyVal.BoolVal -> NDArray.scalar(if (v.v) 1.0 else 0.0, "bool")
        is PyVal.ListVal -> listToNDArray(v.items)
        is PyVal.TupleVal -> listToNDArray(v.items)
        else -> throw PyRuntimeError("TypeError", "cannot convert ${typeOf(v)} to ndarray")
    }

    private fun listToNDArray(items: List<PyVal>): NDArray {
        if (items.isEmpty()) return NDArray(doubleArrayOf(), intArrayOf(0))
        val first = items[0]
        return if (first is PyVal.ListVal || first is PyVal.TupleVal || first is PyVal.ArrayVal) {
            val subs = items.map { toNDArray(it) }
            val subShape = subs[0].shape
            if (subs.any { !it.shape.contentEquals(subShape) }) throw PyRuntimeError("ValueError", "inhomogeneous shape in array literal")
            val total = subs.sumOf { it.size }
            val data = DoubleArray(total)
            var off = 0
            for (s in subs) { s.data.copyInto(data, off); off += s.size }
            val dt = if (subs.all { it.isBoolArray() }) "bool" else if (subs.all { it.isIntArray() }) "int64" else "float64"
            NDArray(data, intArrayOf(items.size) + subShape, dt)
        } else {
            val isBool = items.all { it is PyVal.BoolVal }
            val isInt = !isBool && items.all { it is PyVal.NumVal && it.isInt }
            val dt = if (isBool) "bool" else if (isInt) "int64" else "float64"
            NDArray(DoubleArray(items.size) { num(items[it]) }, intArrayOf(items.size), dt)
        }
    }

    private fun shapeFromVal(v: PyVal): IntArray = when (v) {
        is PyVal.NumVal -> intArrayOf(v.v.toInt())
        is PyVal.TupleVal -> v.items.map { num(it).toInt() }.toIntArray()
        is PyVal.ListVal -> v.items.map { num(it).toInt() }.toIntArray()
        else -> throw PyRuntimeError("TypeError", "invalid shape specification")
    }

    private fun formatPy(v: PyVal): String = when (v) {
        PyVal.NoneVal -> "None"
        is PyVal.BoolVal -> if (v.v) "True" else "False"
        is PyVal.NumVal -> if (v.isInt) v.v.toLong().toString() else if (v.v.isNaN()) "nan" else "%.6g".format(Locale.US, v.v)
        is PyVal.StrVal -> v.v
        is PyVal.ListVal -> "[" + v.items.joinToString(", ") { formatPy(it) } + "]"
        is PyVal.TupleVal -> "(" + v.items.joinToString(", ") { formatPy(it) } + ")"
        is PyVal.DictVal -> "{" + v.entries.entries.joinToString(", ") { "'${it.key}': ${formatPy(it.value)}" } + "}"
        is PyVal.ArrayVal -> v.arr.format()
        is PyVal.FuncVal -> "<function ${v.name}>"
        is PyVal.NativeFn -> "<built-in ${v.name}>"
        is PyVal.ModuleVal -> "<module '${v.name}'>"
    }

    private fun typeOf(v: PyVal): String = when (v) {
        PyVal.NoneVal -> "NoneType"
        is PyVal.BoolVal -> "bool"
        is PyVal.NumVal -> if (v.isInt) "int" else "float"
        is PyVal.StrVal -> "str"
        is PyVal.ListVal -> "list"
        is PyVal.TupleVal -> "tuple"
        is PyVal.DictVal -> "dict"
        is PyVal.ArrayVal -> "ndarray(${v.arr.dtype})"
        is PyVal.FuncVal, is PyVal.NativeFn -> "function"
        is PyVal.ModuleVal -> "module"
    }

    private fun toSeq(v: PyVal): List<PyVal> = when (v) {
        is PyVal.ListVal -> v.items
        is PyVal.TupleVal -> v.items
        is PyVal.StrVal -> v.v.map { PyVal.StrVal(it.toString()) }
        is PyVal.ArrayVal -> {
            if (v.arr.ndim == 0) listOf(PyVal.NumVal(v.arr.data[0]))
            else if (v.arr.ndim == 1) v.arr.data.map { PyVal.NumVal(it, v.arr.isIntArray()) }
            else {
                val n = v.arr.shape[0]
                val chunk = v.arr.size / n
                val sub = v.arr.shape.copyOfRange(1, v.arr.ndim)
                (0 until n).map { i -> PyVal.ArrayVal(NDArray(v.arr.data.copyOfRange(i * chunk, (i + 1) * chunk), sub, v.arr.dtype)) }
            }
        }
        is PyVal.DictVal -> v.entries.keys.map { PyVal.StrVal(it) }
        else -> throw PyRuntimeError("TypeError", "${typeOf(v)} object is not iterable")
    }

    private fun registerBuiltins() {
        rootEnv.setLocal("print", PyVal.NativeFn("print") { args, kw ->
            val sep = (kw["sep"] as? PyVal.StrVal)?.v ?: " "
            val end = (kw["end"] as? PyVal.StrVal)?.v ?: "\n"
            stdout.append(args.joinToString(sep) { formatPy(it) }).append(end)
            PyVal.NoneVal
        })
        rootEnv.setLocal("len", PyVal.NativeFn("len") { args, _ ->
            val x = args[0]
            val n = when (x) {
                is PyVal.ListVal -> x.items.size
                is PyVal.TupleVal -> x.items.size
                is PyVal.StrVal -> x.v.length
                is PyVal.DictVal -> x.entries.size
                is PyVal.ArrayVal -> if (x.arr.ndim == 0) 1 else x.arr.shape[0]
                else -> throw PyRuntimeError("TypeError", "object of type '${typeOf(x)}' has no len()")
            }
            PyVal.NumVal(n.toDouble(), true)
        })
        rootEnv.setLocal("range", PyVal.NativeFn("range") { args, _ ->
            val (start, stop, step) = when (args.size) {
                1 -> Triple(0, num(args[0]).toInt(), 1)
                2 -> Triple(num(args[0]).toInt(), num(args[1]).toInt(), 1)
                else -> Triple(num(args[0]).toInt(), num(args[1]).toInt(), num(args[2]).toInt())
            }
            if (step == 0) throw PyRuntimeError("ValueError", "range() arg 3 must not be zero")
            val out = mutableListOf<PyVal>()
            var cur = start
            var guard = 0
            while ((step > 0 && cur < stop) || (step < 0 && cur > stop)) {
                out.add(PyVal.NumVal(cur.toDouble(), true))
                cur += step
                if (++guard > 10_000) throw PyRuntimeError("ValueError", "range() too large")
            }
            PyVal.ListVal(out)
        })
        rootEnv.setLocal("sum", PyVal.NativeFn("sum") { args, _ ->
            val seq = toSeq(args[0])
            val start = args.getOrNull(1)?.let { num(it) } ?: 0.0
            PyVal.NumVal(seq.sumOf { num(it) } + start)
        })
        rootEnv.setLocal("min", PyVal.NativeFn("min") { args, _ ->
            if (args.size == 1) {
                val x = args[0]
                if (x is PyVal.ArrayVal) PyVal.NumVal(x.arr.reduceAll("min"))
                else PyVal.NumVal(toSeq(x).minOf { num(it) })
            } else PyVal.NumVal(args.minOf { num(it) })
        })
        rootEnv.setLocal("max", PyVal.NativeFn("max") { args, _ ->
            if (args.size == 1) {
                val x = args[0]
                if (x is PyVal.ArrayVal) PyVal.NumVal(x.arr.reduceAll("max"))
                else PyVal.NumVal(toSeq(x).maxOf { num(it) })
            } else PyVal.NumVal(args.maxOf { num(it) })
        })
        rootEnv.setLocal("abs", PyVal.NativeFn("abs") { args, _ ->
            when (val x = args[0]) {
                is PyVal.ArrayVal -> PyVal.ArrayVal(NDArray.applyUnary(x.arr, "abs"))
                else -> PyVal.NumVal(abs(num(x)))
            }
        })
        rootEnv.setLocal("round", PyVal.NativeFn("round") { args, _ ->
            val v = num(args[0])
            val d = args.getOrNull(1)?.let { num(it).toInt() } ?: 0
            val p = 10.0.pow(d)
            PyVal.NumVal(round(v * p) / p, d == 0)
        })
        rootEnv.setLocal("sorted", PyVal.NativeFn("sorted") { args, kw ->
            val rev = kw["reverse"]?.let { asBool(it) } ?: false
            val s = toSeq(args[0]).sortedBy { num(it) }
            PyVal.ListVal((if (rev) s.reversed() else s).toMutableList())
        })
        rootEnv.setLocal("enumerate", PyVal.NativeFn("enumerate") { args, _ ->
            val start = args.getOrNull(1)?.let { num(it).toInt() } ?: 0
            PyVal.ListVal(toSeq(args[0]).mapIndexed { idx, v -> PyVal.TupleVal(listOf(PyVal.NumVal((start + idx).toDouble(), true), v)) }.toMutableList())
        })
        rootEnv.setLocal("zip", PyVal.NativeFn("zip") { args, _ ->
            val seqs = args.map { toSeq(it) }
            val n = seqs.minOfOrNull { it.size } ?: 0
            PyVal.ListVal((0 until n).map { i -> PyVal.TupleVal(seqs.map { it[i] }) }.toMutableList())
        })
        rootEnv.setLocal("list", PyVal.NativeFn("list") { args, _ ->
            if (args.isEmpty()) PyVal.ListVal(mutableListOf())
            else PyVal.ListVal(toSeq(args[0]).toMutableList())
        })
        rootEnv.setLocal("tuple", PyVal.NativeFn("tuple") { args, _ -> PyVal.TupleVal(toSeq(args[0])) })
        rootEnv.setLocal("int", PyVal.NativeFn("int") { args, _ ->
            val v = args[0]
            PyVal.NumVal((if (v is PyVal.StrVal) v.v.toDouble() else num(v)).toLong().toDouble(), true)
        })
        rootEnv.setLocal("float", PyVal.NativeFn("float") { args, _ ->
            val v = args[0]
            PyVal.NumVal(if (v is PyVal.StrVal) v.v.toDouble() else num(v), false)
        })
        rootEnv.setLocal("str", PyVal.NativeFn("str") { args, _ -> PyVal.StrVal(formatPy(args[0])) })
        rootEnv.setLocal("bool", PyVal.NativeFn("bool") { args, _ -> PyVal.BoolVal(asBool(args[0])) })
        rootEnv.setLocal("all", PyVal.NativeFn("all") { args, _ ->
            if (args[0] is PyVal.ArrayVal) PyVal.BoolVal((args[0] as PyVal.ArrayVal).arr.reduceAll("all") != 0.0)
            else PyVal.BoolVal(toSeq(args[0]).all { asBool(it) })
        })
        rootEnv.setLocal("any", PyVal.NativeFn("any") { args, _ ->
            if (args[0] is PyVal.ArrayVal) PyVal.BoolVal((args[0] as PyVal.ArrayVal).arr.reduceAll("any") != 0.0)
            else PyVal.BoolVal(toSeq(args[0]).any { asBool(it) })
        })
        rootEnv.setLocal("reversed", PyVal.NativeFn("reversed") { args, _ -> PyVal.ListVal(toSeq(args[0]).reversed().toMutableList()) })
    }

    private fun buildNumPyModule(): PyVal.ModuleVal {
        val attrs = mutableMapOf<String, PyVal>()
        attrs["pi"] = PyVal.NumVal(Math.PI)
        attrs["e"] = PyVal.NumVal(Math.E)
        attrs["inf"] = PyVal.NumVal(Double.POSITIVE_INFINITY)
        attrs["nan"] = PyVal.NumVal(Double.NaN)
        attrs["float64"] = PyVal.StrVal("float64")
        attrs["float32"] = PyVal.StrVal("float64")
        attrs["int64"] = PyVal.StrVal("int64")
        attrs["int32"] = PyVal.StrVal("int64")
        attrs["bool_"] = PyVal.StrVal("bool")

        attrs["array"] = PyVal.NativeFn("np.array") { args, kw ->
            val arr = toNDArray(args[0])
            val dt = kw["dtype"]?.let { formatPy(it) }
            PyVal.ArrayVal(if (dt != null) arr.astype(dt) else arr.copy())
        }
        attrs["zeros"] = PyVal.NativeFn("np.zeros") { args, kw ->
            val sh = shapeFromVal(args[0])
            val size = sh.fold(1) { a, b -> a * b }
            val dt = kw["dtype"]?.let { formatPy(it) } ?: "float64"
            PyVal.ArrayVal(NDArray(DoubleArray(size), sh, dt))
        }
        attrs["ones"] = PyVal.NativeFn("np.ones") { args, kw ->
            val sh = shapeFromVal(args[0])
            val size = sh.fold(1) { a, b -> a * b }
            val dt = kw["dtype"]?.let { formatPy(it) } ?: "float64"
            PyVal.ArrayVal(NDArray(DoubleArray(size) { 1.0 }, sh, dt))
        }
        attrs["full"] = PyVal.NativeFn("np.full") { args, _ ->
            val sh = shapeFromVal(args[0]); val v = num(args[1])
            PyVal.ArrayVal(NDArray(DoubleArray(sh.fold(1) { a, b -> a * b }) { v }, sh))
        }
        attrs["zeros_like"] = PyVal.NativeFn("np.zeros_like") { args, _ ->
            val a = toNDArray(args[0]); PyVal.ArrayVal(NDArray(DoubleArray(a.size), a.shape.copyOf(), a.dtype))
        }
        attrs["ones_like"] = PyVal.NativeFn("np.ones_like") { args, _ ->
            val a = toNDArray(args[0]); PyVal.ArrayVal(NDArray(DoubleArray(a.size) { 1.0 }, a.shape.copyOf(), a.dtype))
        }
        attrs["arange"] = PyVal.NativeFn("np.arange") { args, _ ->
            val (start, stop, step) = when (args.size) {
                1 -> Triple(0.0, num(args[0]), 1.0)
                2 -> Triple(num(args[0]), num(args[1]), 1.0)
                else -> Triple(num(args[0]), num(args[1]), num(args[2]))
            }
            if (step == 0.0) throw PyRuntimeError("ValueError", "step cannot be 0")
            val isInt = args.all { it is PyVal.NumVal && it.isInt }
            val vals = mutableListOf<Double>()
            var cur = start
            while ((step > 0 && cur < stop - 1e-12) || (step < 0 && cur > stop + 1e-12)) {
                vals.add(cur); cur += step
                if (vals.size > 10_000) throw PyRuntimeError("ValueError", "arange too large")
            }
            PyVal.ArrayVal(NDArray(vals.toDoubleArray(), intArrayOf(vals.size), if (isInt) "int64" else "float64"))
        }
        attrs["linspace"] = PyVal.NativeFn("np.linspace") { args, _ ->
            val start = num(args[0]); val stop = num(args[1])
            val n = args.getOrNull(2)?.let { num(it).toInt() } ?: 50
            val out = if (n <= 1) doubleArrayOf(start) else DoubleArray(n) { i -> start + (stop - start) * i / (n - 1) }
            PyVal.ArrayVal(NDArray(out, intArrayOf(out.size)))
        }
        attrs["eye"] = PyVal.NativeFn("np.eye") { args, _ ->
            val n = num(args[0]).toInt()
            val m = args.getOrNull(1)?.let { num(it).toInt() } ?: n
            val d = DoubleArray(n * m)
            for (i in 0 until min(n, m)) d[i * m + i] = 1.0
            PyVal.ArrayVal(NDArray(d, intArrayOf(n, m)))
        }
        attrs["identity"] = attrs["eye"]!!
        attrs["diag"] = PyVal.NativeFn("np.diag") { args, _ ->
            val a = toNDArray(args[0])
            if (a.ndim == 1) {
                val n = a.size; val out = DoubleArray(n * n)
                for (i in 0 until n) out[i * n + i] = a.data[i]
                PyVal.ArrayVal(NDArray(out, intArrayOf(n, n), a.dtype))
            } else {
                val n = min(a.shape[0], a.shape[1])
                PyVal.ArrayVal(NDArray(DoubleArray(n) { i -> a.data[i * a.shape[1] + i] }, intArrayOf(n), a.dtype))
            }
        }
        attrs["reshape"] = PyVal.NativeFn("np.reshape") { args, _ ->
            PyVal.ArrayVal(toNDArray(args[0]).reshape(shapeFromVal(args[1])))
        }
        attrs["transpose"] = PyVal.NativeFn("np.transpose") { args, _ -> PyVal.ArrayVal(toNDArray(args[0]).transpose()) }
        attrs["copy"] = PyVal.NativeFn("np.copy") { args, _ -> PyVal.ArrayVal(toNDArray(args[0]).copy()) }
        attrs["dot"] = PyVal.NativeFn("np.dot") { args, _ ->
            val a = toNDArray(args[0]); val b = toNDArray(args[1])
            val r = NDArray.matmul(a, b)
            if (r.ndim == 0) PyVal.NumVal(r.data[0], r.isIntArray()) else PyVal.ArrayVal(r)
        }
        attrs["matmul"] = attrs["dot"]!!
        attrs["outer"] = PyVal.NativeFn("np.outer") { args, _ ->
            val a = toNDArray(args[0]).flatten(); val b = toNDArray(args[1]).flatten()
            val out = DoubleArray(a.size * b.size)
            for (i in 0 until a.size) for (j in 0 until b.size) out[i * b.size + j] = a.data[i] * b.data[j]
            PyVal.ArrayVal(NDArray(out, intArrayOf(a.size, b.size)))
        }
        attrs["trace"] = PyVal.NativeFn("np.trace") { args, _ ->
            val a = toNDArray(args[0]); val n = min(a.shape[0], a.shape[1])
            var s = 0.0; for (i in 0 until n) s += a.data[i * a.shape[1] + i]
            PyVal.NumVal(s)
        }

        // Unary math functions
        listOf("sqrt", "exp", "expm1", "log", "log1p", "log2", "log10", "sin", "cos", "tan", "tanh",
            "arcsin", "arccos", "arctan", "abs", "fabs", "floor", "ceil", "round", "sign", "square",
            "isnan", "isinf", "isfinite", "nan_to_num"
        ).forEach { op ->
            attrs[op] = PyVal.NativeFn("np.$op") { args, _ ->
                val x = args[0]
                if (x is PyVal.ArrayVal) PyVal.ArrayVal(NDArray.applyUnary(x.arr, op))
                else {
                    val r = NDArray.applyUnary(NDArray.scalar(num(x)), op)
                    if (r.isBoolArray()) PyVal.BoolVal(r.data[0] != 0.0) else PyVal.NumVal(r.data[0])
                }
            }
        }

        attrs["clip"] = PyVal.NativeFn("np.clip") { args, _ ->
            val a = toNDArray(args[0])
            val lo = if (args[1] == PyVal.NoneVal) Double.NEGATIVE_INFINITY else num(args[1])
            val hi = if (args[2] == PyVal.NoneVal) Double.POSITIVE_INFINITY else num(args[2])
            PyVal.ArrayVal(a.mapElement { it.coerceIn(lo, hi) })
        }
        attrs["maximum"] = PyVal.NativeFn("np.maximum") { args, _ ->
            PyVal.ArrayVal(NDArray.max(toNDArray(args[0]), toNDArray(args[1])))
        }
        attrs["minimum"] = PyVal.NativeFn("np.minimum") { args, _ ->
            PyVal.ArrayVal(NDArray.min(toNDArray(args[0]), toNDArray(args[1])))
        }
        attrs["add"] = PyVal.NativeFn("np.add") { args, _ -> PyVal.ArrayVal(NDArray.broadcastOp(toNDArray(args[0]), toNDArray(args[1])) { x, y -> x + y }) }
        attrs["subtract"] = PyVal.NativeFn("np.subtract") { args, _ -> PyVal.ArrayVal(NDArray.broadcastOp(toNDArray(args[0]), toNDArray(args[1])) { x, y -> x - y }) }
        attrs["multiply"] = PyVal.NativeFn("np.multiply") { args, _ -> PyVal.ArrayVal(NDArray.broadcastOp(toNDArray(args[0]), toNDArray(args[1])) { x, y -> x * y }) }
        attrs["divide"] = PyVal.NativeFn("np.divide") { args, _ -> PyVal.ArrayVal(NDArray.broadcastOp(toNDArray(args[0]), toNDArray(args[1]), "float64") { x, y -> x / y }) }
        attrs["power"] = PyVal.NativeFn("np.power") { args, _ -> PyVal.ArrayVal(NDArray.broadcastOp(toNDArray(args[0]), toNDArray(args[1]), "float64") { x, y -> x.pow(y) }) }

        // Reductions
        listOf("sum", "prod", "mean", "std", "var", "min", "max", "argmin", "argmax", "all", "any", "nansum", "nanmean", "median").forEach { op ->
            attrs[op] = PyVal.NativeFn("np.$op") { args, kw ->
                val a = toNDArray(args[0])
                val axis = kw["axis"] ?: args.getOrNull(1)?.takeIf { op != "all" && op != "any" }
                val keepdims = kw["keepdims"]?.let { asBool(it) } ?: false
                val ddof = kw["ddof"]?.let { num(it).toInt() } ?: 0
                if (axis == null || axis == PyVal.NoneVal) {
                    if (op == "median") {
                        val s = a.data.sortedArray()
                        PyVal.NumVal(NDArray.quantile(s, 0.5))
                    } else {
                        val v = a.reduceAll(op)
                        when (op) {
                            "all", "any" -> PyVal.BoolVal(v != 0.0)
                            "argmin", "argmax" -> PyVal.NumVal(v, true)
                            else -> PyVal.NumVal(v)
                        }
                    }
                } else {
                    val res = a.reduceAxis(num(axis).toInt(), op, ddof, keepdims)
                    if (res.ndim == 0) PyVal.NumVal(res.data[0], res.isIntArray()) else PyVal.ArrayVal(res)
                }
            }
        }

        attrs["percentile"] = PyVal.NativeFn("np.percentile") { args, _ ->
            val sorted = toNDArray(args[0]).data.sortedArray()
            val q = num(args[1]) / 100.0
            PyVal.NumVal(NDArray.quantile(sorted, q))
        }
        attrs["quantile"] = PyVal.NativeFn("np.quantile") { args, _ ->
            val sorted = toNDArray(args[0]).data.sortedArray()
            PyVal.NumVal(NDArray.quantile(sorted, num(args[1])))
        }
        attrs["cumsum"] = PyVal.NativeFn("np.cumsum") { args, _ ->
            val a = toNDArray(args[0]).flatten()
            val out = DoubleArray(a.size); var acc = 0.0
            for (i in 0 until a.size) { acc += a.data[i]; out[i] = acc }
            PyVal.ArrayVal(NDArray(out, intArrayOf(a.size), a.dtype))
        }
        attrs["diff"] = PyVal.NativeFn("np.diff") { args, _ ->
            val a = toNDArray(args[0]).flatten()
            val out = DoubleArray((a.size - 1).coerceAtLeast(0)) { i -> a.data[i + 1] - a.data[i] }
            PyVal.ArrayVal(NDArray(out, intArrayOf(out.size), a.dtype))
        }
        attrs["sort"] = PyVal.NativeFn("np.sort") { args, kw ->
            val a = toNDArray(args[0])
            val axis = kw["axis"]
            if (a.ndim == 2 && axis != null && axis != PyVal.NoneVal) {
                val ax = num(axis).toInt()
                val r = a.shape[0]; val c = a.shape[1]
                val out = a.data.copyOf()
                if (ax == 1 || ax == -1) {
                    for (i in 0 until r) {
                        val row = DoubleArray(c) { j -> out[i * c + j] }.sortedArray()
                        for (j in 0 until c) out[i * c + j] = row[j]
                    }
                } else {
                    for (j in 0 until c) {
                        val col = DoubleArray(r) { i -> out[i * c + j] }.sortedArray()
                        for (i in 0 until r) out[i * c + j] = col[i]
                    }
                }
                PyVal.ArrayVal(NDArray(out, a.shape.copyOf(), a.dtype))
            } else {
                PyVal.ArrayVal(NDArray(a.data.sortedArray(), intArrayOf(a.size), a.dtype))
            }
        }
        attrs["argsort"] = PyVal.NativeFn("np.argsort") { args, _ ->
            val a = toNDArray(args[0]).flatten()
            val idx = a.data.indices.sortedBy { a.data[it] }.map { it.toDouble() }.toDoubleArray()
            PyVal.ArrayVal(NDArray(idx, intArrayOf(idx.size), "int64"))
        }
        attrs["unique"] = PyVal.NativeFn("np.unique") { args, _ ->
            val a = toNDArray(args[0])
            val uniq = a.data.toSortedSet().toDoubleArray()
            PyVal.ArrayVal(NDArray(uniq, intArrayOf(uniq.size), a.dtype))
        }
        attrs["where"] = PyVal.NativeFn("np.where") { args, _ ->
            val cond = toNDArray(args[0])
            if (args.size == 1) {
                val idxs = cond.data.indices.filter { cond.data[it] != 0.0 }.map { it.toDouble() }.toDoubleArray()
                PyVal.TupleVal(listOf(PyVal.ArrayVal(NDArray(idxs, intArrayOf(idxs.size), "int64"))))
            } else {
                val x = toNDArray(args[1]); val y = toNDArray(args[2])
                val outShape = NDArray.broadcastShape(cond.shape, NDArray.broadcastShape(x.shape, y.shape))
                val outSize = outShape.fold(1) { a, b -> a * b }
                val cB = NDArray.broadcastOp(cond, NDArray(DoubleArray(outSize), outShape)) { a, _ -> a }
                val xB = NDArray.broadcastOp(x, NDArray(DoubleArray(outSize), outShape)) { a, _ -> a }
                val yB = NDArray.broadcastOp(y, NDArray(DoubleArray(outSize), outShape)) { a, _ -> a }
                val out = DoubleArray(outSize) { i -> if (cB.data[i] != 0.0) xB.data[i] else yB.data[i] }
                PyVal.ArrayVal(NDArray(out, outShape))
            }
        }
        attrs["concatenate"] = PyVal.NativeFn("np.concatenate") { args, kw ->
            val arrs = toSeq(args[0]).map { toNDArray(it) }
            val axis = kw["axis"]?.let { num(it).toInt() } ?: 0
            if (arrs.all { it.ndim == 1 }) {
                val out = DoubleArray(arrs.sumOf { it.size })
                var off = 0; for (a in arrs) { a.data.copyInto(out, off); off += a.size }
                PyVal.ArrayVal(NDArray(out, intArrayOf(out.size)))
            } else if (axis == 0) {
                val cols = arrs[0].shape[1]; val rows = arrs.sumOf { it.shape[0] }
                val out = DoubleArray(rows * cols)
                var off = 0; for (a in arrs) { a.data.copyInto(out, off); off += a.size }
                PyVal.ArrayVal(NDArray(out, intArrayOf(rows, cols)))
            } else {
                val rows = arrs[0].shape[0]; val cols = arrs.sumOf { it.shape[1] }
                val out = DoubleArray(rows * cols)
                for (r in 0 until rows) {
                    var cOff = 0
                    for (a in arrs) {
                        val ac = a.shape[1]
                        for (c in 0 until ac) out[r * cols + cOff + c] = a.data[r * ac + c]
                        cOff += ac
                    }
                }
                PyVal.ArrayVal(NDArray(out, intArrayOf(rows, cols)))
            }
        }
        attrs["vstack"] = PyVal.NativeFn("np.vstack") { args, _ ->
            val arrs = toSeq(args[0]).map { val a = toNDArray(it); if (a.ndim == 1) a.reshape(intArrayOf(1, a.size)) else a }
            val cols = arrs[0].shape[1]; val rows = arrs.sumOf { it.shape[0] }
            val out = DoubleArray(rows * cols)
            var off = 0; for (a in arrs) { a.data.copyInto(out, off); off += a.size }
            PyVal.ArrayVal(NDArray(out, intArrayOf(rows, cols)))
        }
        attrs["hstack"] = PyVal.NativeFn("np.hstack") { args, _ ->
            val arrs = toSeq(args[0]).map { toNDArray(it) }
            if (arrs.all { it.ndim == 1 }) {
                val out = DoubleArray(arrs.sumOf { it.size })
                var off = 0; for (a in arrs) { a.data.copyInto(out, off); off += a.size }
                PyVal.ArrayVal(NDArray(out, intArrayOf(out.size)))
            } else {
                val rows = arrs[0].shape[0]; val cols = arrs.sumOf { it.shape[1] }
                val out = DoubleArray(rows * cols)
                for (r in 0 until rows) {
                    var cOff = 0
                    for (a in arrs) {
                        val ac = a.shape[1]
                        for (c in 0 until ac) out[r * cols + cOff + c] = a.data[r * ac + c]
                        cOff += ac
                    }
                }
                PyVal.ArrayVal(NDArray(out, intArrayOf(rows, cols)))
            }
        }
        attrs["stack"] = PyVal.NativeFn("np.stack") { args, kw ->
            val arrs = toSeq(args[0]).map { toNDArray(it) }
            val axis = kw["axis"]?.let { num(it).toInt() } ?: 0
            if (arrs[0].ndim == 1) {
                val n = arrs[0].size
                if (axis == 0) {
                    val out = DoubleArray(arrs.size * n)
                    arrs.forEachIndexed { r, a -> a.data.copyInto(out, r * n) }
                    PyVal.ArrayVal(NDArray(out, intArrayOf(arrs.size, n)))
                } else {
                    val out = DoubleArray(n * arrs.size)
                    for (i in 0 until n) arrs.forEachIndexed { c, a -> out[i * arrs.size + c] = a.data[i] }
                    PyVal.ArrayVal(NDArray(out, intArrayOf(n, arrs.size)))
                }
            } else throw PyRuntimeError("NotImplementedError", "np.stack supports 1D arrays in this subset")
        }
        attrs["allclose"] = PyVal.NativeFn("np.allclose") { args, kw ->
            val rtol = kw["rtol"]?.let { num(it) } ?: 1e-5
            val atol = kw["atol"]?.let { num(it) } ?: 1e-8
            PyVal.BoolVal(NDArray.allClose(toNDArray(args[0]), toNDArray(args[1]), rtol, atol))
        }
        attrs["array_equal"] = PyVal.NativeFn("np.array_equal") { args, _ ->
            val a = toNDArray(args[0]); val b = toNDArray(args[1])
            PyVal.BoolVal(a.shape.contentEquals(b.shape) && a.data.contentEquals(b.data))
        }
        attrs["cov"] = PyVal.NativeFn("np.cov") { args, _ ->
            val x = toNDArray(args[0])
            if (args.size >= 2) {
                val y = toNDArray(args[1])
                val n = x.size; val mx = x.data.average(); val my = y.data.average()
                val cxx = x.data.sumOf { (it - mx) * (it - mx) } / (n - 1).coerceAtLeast(1)
                val cyy = y.data.sumOf { (it - my) * (it - my) } / (n - 1).coerceAtLeast(1)
                val cxy = x.data.indices.sumOf { (x.data[it] - mx) * (y.data[it] - my) } / (n - 1).coerceAtLeast(1)
                PyVal.ArrayVal(NDArray(doubleArrayOf(cxx, cxy, cxy, cyy), intArrayOf(2, 2)))
            } else if (x.ndim == 2) {
                val rows = x.shape[0]; val cols = x.shape[1]
                val means = DoubleArray(rows) { r -> (0 until cols).sumOf { c -> x.data[r * cols + c] } / cols }
                val out = DoubleArray(rows * rows)
                val denom = (cols - 1).coerceAtLeast(1)
                for (i in 0 until rows) for (j in 0 until rows) {
                    var s = 0.0
                    for (c in 0 until cols) s += (x.data[i * cols + c] - means[i]) * (x.data[j * cols + c] - means[j])
                    out[i * rows + j] = s / denom
                }
                PyVal.ArrayVal(NDArray(out, intArrayOf(rows, rows)))
            } else {
                val m = x.data.average()
                PyVal.NumVal(x.data.sumOf { (it - m) * (it - m) } / (x.size - 1).coerceAtLeast(1))
            }
        }
        attrs["corrcoef"] = PyVal.NativeFn("np.corrcoef") { args, _ ->
            val covVal = (attrs["cov"] as PyVal.NativeFn).fn(args, emptyMap()) as PyVal.ArrayVal
            val c = covVal.arr; val n = c.shape[0]
            val out = DoubleArray(n * n)
            for (i in 0 until n) for (j in 0 until n) {
                val denom = sqrt(c.data[i * n + i] * c.data[j * n + j])
                out[i * n + j] = if (denom == 0.0) 0.0 else c.data[i * n + j] / denom
            }
            PyVal.ArrayVal(NDArray(out, intArrayOf(n, n)))
        }
        attrs["flip"] = PyVal.NativeFn("np.flip") { args, _ ->
            val a = toNDArray(args[0])
            PyVal.ArrayVal(NDArray(a.data.reversedArray(), a.shape.copyOf(), a.dtype))
        }
        attrs["roll"] = PyVal.NativeFn("np.roll") { args, _ ->
            val a = toNDArray(args[0]); val shift = num(args[1]).toInt()
            val n = a.size; val out = DoubleArray(n)
            for (i in 0 until n) out[((i + shift) % n + n) % n] = a.data[i]
            PyVal.ArrayVal(NDArray(out, a.shape.copyOf(), a.dtype))
        }
        attrs["tile"] = PyVal.NativeFn("np.tile") { args, _ ->
            val a = toNDArray(args[0]).flatten(); val reps = num(args[1]).toInt()
            val out = DoubleArray(a.size * reps) { i -> a.data[i % a.size] }
            PyVal.ArrayVal(NDArray(out, intArrayOf(out.size), a.dtype))
        }
        attrs["repeat"] = PyVal.NativeFn("np.repeat") { args, _ ->
            val a = toNDArray(args[0]).flatten(); val reps = num(args[1]).toInt()
            val out = DoubleArray(a.size * reps) { i -> a.data[i / reps] }
            PyVal.ArrayVal(NDArray(out, intArrayOf(out.size), a.dtype))
        }
        attrs["tril"] = PyVal.NativeFn("np.tril") { args, _ ->
            val a = toNDArray(args[0]); val r = a.shape[0]; val c = a.shape[1]
            val k = args.getOrNull(1)?.let { num(it).toInt() } ?: 0
            val out = DoubleArray(r * c) { idx -> val i = idx / c; val j = idx % c; if (j <= i + k) a.data[idx] else 0.0 }
            PyVal.ArrayVal(NDArray(out, intArrayOf(r, c)))
        }
        attrs["triu"] = PyVal.NativeFn("np.triu") { args, _ ->
            val a = toNDArray(args[0]); val r = a.shape[0]; val c = a.shape[1]
            val k = args.getOrNull(1)?.let { num(it).toInt() } ?: 0
            val out = DoubleArray(r * c) { idx -> val i = idx / c; val j = idx % c; if (j >= i + k) a.data[idx] else 0.0 }
            PyVal.ArrayVal(NDArray(out, intArrayOf(r, c)))
        }
        attrs["bincount"] = PyVal.NativeFn("np.bincount") { args, _ ->
            val a = toNDArray(args[0])
            val mx = (a.data.maxOrNull() ?: -1.0).toInt()
            val out = DoubleArray((mx + 1).coerceAtLeast(0))
            for (v in a.data) out[v.toInt()] += 1.0
            PyVal.ArrayVal(NDArray(out, intArrayOf(out.size), "int64"))
        }
        attrs["squeeze"] = PyVal.NativeFn("np.squeeze") { args, _ ->
            val a = toNDArray(args[0])
            val ns = a.shape.filter { it != 1 }.toIntArray()
            PyVal.ArrayVal(NDArray(a.data.copyOf(), ns, a.dtype))
        }
        attrs["expand_dims"] = PyVal.NativeFn("np.expand_dims") { args, kw ->
            val a = toNDArray(args[0])
            val axRaw = (kw["axis"] ?: args[1]).let { num(it).toInt() }
            val ax = if (axRaw < 0) axRaw + a.ndim + 1 else axRaw
            val ns = a.shape.toMutableList().apply { add(ax.coerceIn(0, size), 1) }.toIntArray()
            PyVal.ArrayVal(NDArray(a.data.copyOf(), ns, a.dtype))
        }
        attrs["convolve"] = PyVal.NativeFn("np.convolve") { args, kw ->
            val a = toNDArray(args[0]).flatten(); val v = toNDArray(args[1]).flatten()
            val mode = kw["mode"]?.let { formatPy(it) } ?: "full"
            val fullLen = a.size + v.size - 1
            val full = DoubleArray(fullLen)
            for (i in 0 until a.size) for (j in 0 until v.size) full[i + j] += a.data[i] * v.data[j]
            val out = when (mode) {
                "valid" -> {
                    val start = min(a.size, v.size) - 1
                    val len = abs(a.size - v.size) + 1
                    full.copyOfRange(start, start + len)
                }
                "same" -> {
                    val start = (v.size - 1) / 2
                    full.copyOfRange(start, start + a.size)
                }
                else -> full
            }
            PyVal.ArrayVal(NDArray(out, intArrayOf(out.size)))
        }

        // np.linalg submodule
        attrs["linalg"] = PyVal.ModuleVal("np.linalg", mapOf(
            "norm" to PyVal.NativeFn("np.linalg.norm") { args, kw ->
                val a = toNDArray(args[0])
                val ord = kw["ord"]?.let { num(it) } ?: 2.0
                val v = when (ord) {
                    1.0 -> a.data.sumOf { abs(it) }
                    else -> sqrt(a.data.sumOf { it * it })
                }
                PyVal.NumVal(v)
            },
            "det" to PyVal.NativeFn("np.linalg.det") { args, _ -> PyVal.NumVal(NDArray.determinant(toNDArray(args[0]))) },
            "inv" to PyVal.NativeFn("np.linalg.inv") { args, _ -> PyVal.ArrayVal(NDArray.inverse(toNDArray(args[0]))) },
            "solve" to PyVal.NativeFn("np.linalg.solve") { args, _ -> PyVal.ArrayVal(NDArray.solve(toNDArray(args[0]), toNDArray(args[1]))) },
            "trace" to attrs["trace"]!!
        ))

        // np.random submodule
        attrs["random"] = PyVal.ModuleVal("np.random", mapOf(
            "seed" to PyVal.NativeFn("np.random.seed") { args, _ ->
                rng = Random(num(args[0]).toLong()); PyVal.NoneVal
            },
            "rand" to PyVal.NativeFn("np.random.rand") { args, _ ->
                val sh = if (args.isEmpty()) intArrayOf() else args.map { num(it).toInt() }.toIntArray()
                val size = if (sh.isEmpty()) 1 else sh.fold(1) { a, b -> a * b }
                val out = DoubleArray(size) { rng.nextDouble() }
                if (sh.isEmpty()) PyVal.NumVal(out[0]) else PyVal.ArrayVal(NDArray(out, sh))
            },
            "randn" to PyVal.NativeFn("np.random.randn") { args, _ ->
                val sh = if (args.isEmpty()) intArrayOf() else args.map { num(it).toInt() }.toIntArray()
                val size = if (sh.isEmpty()) 1 else sh.fold(1) { a, b -> a * b }
                val out = DoubleArray(size) {
                    val u1 = rng.nextDouble().coerceAtLeast(1e-12)
                    val u2 = rng.nextDouble()
                    sqrt(-2.0 * ln(u1)) * cos(2.0 * Math.PI * u2)
                }
                if (sh.isEmpty()) PyVal.NumVal(out[0]) else PyVal.ArrayVal(NDArray(out, sh))
            },
            "randint" to PyVal.NativeFn("np.random.randint") { args, kw ->
                val lo = num(args[0]).toInt()
                val hi = if (args.size >= 2) num(args[1]).toInt() else lo
                val actualLo = if (args.size >= 2) lo else 0
                val sh = kw["size"]?.let { shapeFromVal(it) } ?: intArrayOf()
                if (sh.isEmpty()) PyVal.NumVal(rng.nextInt(actualLo, hi).toDouble(), true)
                else PyVal.ArrayVal(NDArray(DoubleArray(sh.fold(1) { a, b -> a * b }) { rng.nextInt(actualLo, hi).toDouble() }, sh, "int64"))
            }
        ))

        return PyVal.ModuleVal("numpy", attrs)
    }

    private fun buildMathModule(): PyVal.ModuleVal = PyVal.ModuleVal("math", mapOf(
        "pi" to PyVal.NumVal(Math.PI),
        "e" to PyVal.NumVal(Math.E),
        "sqrt" to PyVal.NativeFn("math.sqrt") { a, _ -> PyVal.NumVal(sqrt(num(a[0]))) },
        "exp" to PyVal.NativeFn("math.exp") { a, _ -> PyVal.NumVal(exp(num(a[0]))) },
        "log" to PyVal.NativeFn("math.log") { a, _ -> PyVal.NumVal(ln(num(a[0]))) },
        "log2" to PyVal.NativeFn("math.log2") { a, _ -> PyVal.NumVal(log2(num(a[0]))) },
        "log10" to PyVal.NativeFn("math.log10") { a, _ -> PyVal.NumVal(log10(num(a[0]))) },
        "sin" to PyVal.NativeFn("math.sin") { a, _ -> PyVal.NumVal(sin(num(a[0]))) },
        "cos" to PyVal.NativeFn("math.cos") { a, _ -> PyVal.NumVal(cos(num(a[0]))) },
        "tan" to PyVal.NativeFn("math.tan") { a, _ -> PyVal.NumVal(tan(num(a[0]))) },
        "floor" to PyVal.NativeFn("math.floor") { a, _ -> PyVal.NumVal(floor(num(a[0])), true) },
        "ceil" to PyVal.NativeFn("math.ceil") { a, _ -> PyVal.NumVal(ceil(num(a[0])), true) },
        "fabs" to PyVal.NativeFn("math.fabs") { a, _ -> PyVal.NumVal(abs(num(a[0]))) }
    ))

    fun exec(stmts: List<Stmt>, env: Env = rootEnv) {
        for (s in stmts) execStmt(s, env)
    }

    private fun execStmt(s: Stmt, env: Env) {
        tick(s.line)
        when (s) {
            is PassStmt -> Unit
            is BreakStmt -> throw BreakSignal()
            is ContinueStmt -> throw ContinueSignal()
            is ImportStmt -> {
                val mod = when {
                    s.module == "numpy" -> buildNumPyModule()
                    s.module == "math" -> buildMathModule()
                    else -> throw PyRuntimeError("ModuleNotFoundError", "Module '${s.module}' is not available in the offline sandbox (available: numpy, math)", s.line)
                }
                env.setLocal(s.alias, mod)
            }
            is ExprStmt -> evalExpr(s.e, env)
            is ReturnStmt -> throw ReturnSignal(s.value?.let { evalExpr(it, env) } ?: PyVal.NoneVal)
            is AssertStmt -> {
                if (!asBool(evalExpr(s.cond, env))) {
                    val m = s.msg?.let { formatPy(evalExpr(it, env)) } ?: "Assertion failed"
                    throw PyRuntimeError("AssertionError", m, s.line)
                }
            }
            is AssignStmt -> {
                val v = evalExpr(s.value, env)
                if (s.targets.size == 1) {
                    assignTarget(s.targets[0], v, env, s.line)
                } else {
                    val items = toSeq(v)
                    if (items.size != s.targets.size) throw PyRuntimeError("ValueError", "cannot unpack ${items.size} values into ${s.targets.size} variables", s.line)
                    s.targets.forEachIndexed { i, t -> assignTarget(t, items[i], env, s.line) }
                }
            }
            is AugAssignStmt -> {
                val cur = evalExpr(s.target, env)
                val rhs = evalExpr(s.value, env)
                assignTarget(s.target, evalBinary(s.op, cur, rhs, s.line), env, s.line)
            }
            is IfStmt -> {
                var executed = false
                for ((cond, body) in s.branches) {
                    if (asBool(evalExpr(cond, env))) {
                        exec(body, env); executed = true; break
                    }
                }
                if (!executed) exec(s.elseBody, env)
            }
            is ForStmt -> {
                val seq = toSeq(evalExpr(s.iter, env))
                for (item in seq) {
                    if (s.targets.size == 1) env.setLocal(s.targets[0], item)
                    else {
                        val sub = toSeq(item)
                        s.targets.forEachIndexed { i, n -> env.setLocal(n, sub[i]) }
                    }
                    try { exec(s.body, env) }
                    catch (_: ContinueSignal) { continue }
                    catch (_: BreakSignal) { break }
                }
            }
            is WhileStmt -> {
                while (asBool(evalExpr(s.cond, env))) {
                    tick(s.line)
                    try { exec(s.body, env) }
                    catch (_: ContinueSignal) { continue }
                    catch (_: BreakSignal) { break }
                }
            }
            is DefStmt -> env.setLocal(s.name, PyVal.FuncVal(s.name, s.params, s.body, env))
        }
    }

    private fun assignTarget(target: Expr, value: PyVal, env: Env, line: Int) {
        when (target) {
            is VarExpr -> env.assign(target.name, value)
            is IndexExpr -> {
                val container = evalExpr(target.target, env)
                val specs = target.indices
                when (container) {
                    is PyVal.ListVal -> {
                        val idx = adjIdx(num(evalExpr((specs[0] as IndexSpec.Single).e, env)).toInt(), container.items.size)
                        container.items[idx] = value
                    }
                    is PyVal.DictVal -> {
                        val k = formatPy(evalExpr((specs[0] as IndexSpec.Single).e, env))
                        container.entries[k] = value
                    }
                    is PyVal.ArrayVal -> assignArrayIndex(container.arr, specs, value, env, line)
                    else -> throw PyRuntimeError("TypeError", "'${typeOf(container)}' does not support item assignment", line)
                }
            }
            else -> throw PyRuntimeError("SyntaxError", "invalid assignment target", line)
        }
    }

    private fun assignArrayIndex(arr: NDArray, specs: List<IndexSpec>, value: PyVal, env: Env, line: Int) {
        if (specs.size == 1 && specs[0] is IndexSpec.Single) {
            val idxVal = evalExpr((specs[0] as IndexSpec.Single).e, env)
            if (idxVal is PyVal.ArrayVal && idxVal.arr.isBoolArray()) {
                val rhs = toNDArray(value)
                var ri = 0
                for (i in arr.data.indices) {
                    if (idxVal.arr.data[i] != 0.0) {
                        arr.data[i] = if (rhs.ndim == 0) rhs.data[0] else rhs.data[ri++ % rhs.size]
                    }
                }
                return
            }
            val i = adjIdx(num(idxVal).toInt(), arr.shape[0])
            if (arr.ndim == 1) arr.data[i] = num(value)
            else {
                val rhs = toNDArray(value)
                val chunk = arr.size / arr.shape[0]
                for (k in 0 until chunk) arr.data[i * chunk + k] = if (rhs.ndim == 0) rhs.data[0] else rhs.data[k % rhs.size]
            }
        } else if (specs.size == 2 && specs[0] is IndexSpec.Single && specs[1] is IndexSpec.Single) {
            val r = adjIdx(num(evalExpr((specs[0] as IndexSpec.Single).e, env)).toInt(), arr.shape[0])
            val c = adjIdx(num(evalExpr((specs[1] as IndexSpec.Single).e, env)).toInt(), arr.shape[1])
            arr.data[r * arr.shape[1] + c] = num(value)
        } else if (specs.size == 2) {
            val rows = resolveAxisSlice(specs[0], arr.shape[0], env)
            val cols = resolveAxisSlice(specs[1], arr.shape[1], env)
            val rhs = toNDArray(value)
            var ri = 0
            for (r in rows) for (c in cols) {
                arr.data[r * arr.shape[1] + c] = if (rhs.ndim == 0) rhs.data[0] else rhs.data[ri++ % rhs.size]
            }
        } else {
            throw PyRuntimeError("IndexError", "unsupported array index assignment", line)
        }
    }

    private fun evalExpr(e: Expr, env: Env): PyVal {
        tick(e.line)
        return when (e) {
            is LitExpr -> e.v
            is VarExpr -> env.get(e.name)
            is ListExpr -> PyVal.ListVal(e.elems.map { evalExpr(it, env) }.toMutableList())
            is TupleExpr -> PyVal.TupleVal(e.elems.map { evalExpr(it, env) })
            is DictExpr -> {
                val map = LinkedHashMap<String, PyVal>()
                for ((k, v) in e.pairs) map[formatPy(evalExpr(k, env))] = evalExpr(v, env)
                PyVal.DictVal(map)
            }
            is ListCompExpr -> {
                val out = mutableListOf<PyVal>()
                val seq = toSeq(evalExpr(e.iter, env))
                val compEnv = Env(env)
                for (item in seq) {
                    if (e.extraTarget != null) {
                        val sub = toSeq(item)
                        compEnv.setLocal(e.target, sub[0])
                        compEnv.setLocal(e.extraTarget, sub[1])
                    } else compEnv.setLocal(e.target, item)
                    if (e.cond == null || asBool(evalExpr(e.cond, compEnv))) {
                        out.add(evalExpr(e.elem, compEnv))
                    }
                }
                PyVal.ListVal(out)
            }
            is UnaryExpr -> {
                val v = evalExpr(e.expr, env)
                when (e.op) {
                    "-" -> if (v is PyVal.ArrayVal) PyVal.ArrayVal(v.arr.mapElement { -it }) else PyVal.NumVal(-num(v), v is PyVal.NumVal && v.isInt)
                    "+" -> v
                    "not" -> PyVal.BoolVal(!asBool(v))
                    "~" -> if (v is PyVal.ArrayVal && v.arr.isBoolArray()) PyVal.ArrayVal(NDArray(DoubleArray(v.arr.size) { if (v.arr.data[it] == 0.0) 1.0 else 0.0 }, v.arr.shape.copyOf(), "bool")) else PyVal.BoolVal(!asBool(v))
                    else -> throw PyRuntimeError("SyntaxError", "unknown unary op ${e.op}", e.line)
                }
            }
            is BinaryExpr -> when (e.op) {
                "and" -> { val l = evalExpr(e.left, env); if (!asBool(l)) l else evalExpr(e.right, env) }
                "or" -> { val l = evalExpr(e.left, env); if (asBool(l)) l else evalExpr(e.right, env) }
                else -> evalBinary(e.op, evalExpr(e.left, env), evalExpr(e.right, env), e.line)
            }
            is CompareExpr -> {
                var cur = evalExpr(e.left, env)
                if (e.ops.size == 1 && (cur is PyVal.ArrayVal || e.ops[0].second is VarExpr)) {
                    val (op, rExpr) = e.ops[0]
                    val rhs = evalExpr(rExpr, env)
                    if (cur is PyVal.ArrayVal || rhs is PyVal.ArrayVal) {
                        if (op == "is" || op == "is not") return PyVal.BoolVal(if (op == "is") cur === rhs else cur !== rhs)
                        return PyVal.ArrayVal(NDArray.broadcastOp(toNDArray(cur), toNDArray(rhs), "bool") { a, b ->
                            val bRes = compareNums(op, a, b)
                            if (bRes) 1.0 else 0.0
                        })
                    }
                    return PyVal.BoolVal(evalCompareSingle(op, cur, rhs))
                }
                for ((op, rExpr) in e.ops) {
                    val rhs = evalExpr(rExpr, env)
                    if (!evalCompareSingle(op, cur, rhs)) return PyVal.BoolVal(false)
                    cur = rhs
                }
                PyVal.BoolVal(true)
            }
            is TernaryExpr -> if (asBool(evalExpr(e.cond, env))) evalExpr(e.thenE, env) else evalExpr(e.elseE, env)
            is FStringExpr -> PyVal.StrVal(e.parts.joinToString("") {
                when (it) {
                    is Either.L -> it.v
                    is Either.R -> formatPy(evalExpr(it.v, env))
                }
            })
            is AttrExpr -> evalAttr(evalExpr(e.target, env), e.attr, e.line)
            is CallExpr -> {
                val callee = evalExpr(e.callee, env)
                val args = e.args.map { evalExpr(it, env) }
                val kw = e.kwargs.associate { (k, ve) -> k to evalExpr(ve, env) }
                invoke(callee, args, kw, e.line)
            }
            is IndexExpr -> evalIndex(evalExpr(e.target, env), e.indices, env, e.line)
        }
    }

    private fun evalBinary(op: String, l: PyVal, r: PyVal, line: Int): PyVal {
        if (op == "@") {
            val res = NDArray.matmul(toNDArray(l), toNDArray(r))
            return if (res.ndim == 0) PyVal.NumVal(res.data[0], res.isIntArray()) else PyVal.ArrayVal(res)
        }
        if (op == "+" && l is PyVal.StrVal && r is PyVal.StrVal) return PyVal.StrVal(l.v + r.v)
        if (op == "+" && l is PyVal.ListVal && r is PyVal.ListVal) return PyVal.ListVal((l.items + r.items).toMutableList())
        if (op == "*" && l is PyVal.ListVal && r is PyVal.NumVal) {
            val n = r.v.toInt().coerceAtLeast(0)
            return PyVal.ListVal((0 until n).flatMap { l.items }.toMutableList())
        }
        if (l is PyVal.ArrayVal || r is PyVal.ArrayVal) {
            val la = toNDArray(l); val ra = toNDArray(r)
            if (op == "&" || op == "|") {
                return PyVal.ArrayVal(NDArray.broadcastOp(la, ra, "bool") { a, b ->
                    val res = if (op == "&") (a != 0.0 && b != 0.0) else (a != 0.0 || b != 0.0)
                    if (res) 1.0 else 0.0
                })
            }
            val dt = if (op == "/") "float64" else null
            return PyVal.ArrayVal(NDArray.broadcastOp(la, ra, dt) { a, b -> arith(op, a, b, line) })
        }
        val a = num(l); val b = num(r)
        val bothInt = (l is PyVal.NumVal && l.isInt) && (r is PyVal.NumVal && r.isInt) && op != "/"
        return PyVal.NumVal(arith(op, a, b, line), bothInt)
    }

    private fun arith(op: String, a: Double, b: Double, line: Int): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> if (b == 0.0) Double.NaN else a / b
        "//" -> if (b == 0.0) Double.NaN else floor(a / b)
        "%" -> if (b == 0.0) Double.NaN else ((a % b) + b) % b
        "**" -> a.pow(b)
        else -> throw PyRuntimeError("SyntaxError", "unsupported operator '$op'", line)
    }

    private fun compareNums(op: String, a: Double, b: Double): Boolean = when (op) {
        "==" -> a == b; "!=" -> a != b; "<" -> a < b; "<=" -> a <= b; ">" -> a > b; ">=" -> a >= b
        else -> false
    }

    private fun evalCompareSingle(op: String, l: PyVal, r: PyVal): Boolean = when (op) {
        "is" -> l == r
        "is not" -> l != r
        "in" -> toSeq(r).any { evalCompareSingle("==", l, it) }
        "not in" -> toSeq(r).none { evalCompareSingle("==", l, it) }
        "==" -> when {
            l is PyVal.StrVal && r is PyVal.StrVal -> l.v == r.v
            l is PyVal.BoolVal && r is PyVal.BoolVal -> l.v == r.v
            l == PyVal.NoneVal || r == PyVal.NoneVal -> l == r
            else -> runCatching { num(l) == num(r) }.getOrDefault(l == r)
        }
        "!=" -> !evalCompareSingle("==", l, r)
        else -> compareNums(op, num(l), num(r))
    }

    private fun evalAttr(target: PyVal, attr: String, line: Int): PyVal = when (target) {
        is PyVal.ModuleVal -> target.attrs[attr] ?: throw PyRuntimeError("AttributeError", "module '${target.name}' has no attribute '$attr'", line)
        is PyVal.ArrayVal -> when (attr) {
            "shape" -> PyVal.TupleVal(target.arr.shape.map { PyVal.NumVal(it.toDouble(), true) })
            "ndim" -> PyVal.NumVal(target.arr.ndim.toDouble(), true)
            "size" -> PyVal.NumVal(target.arr.size.toDouble(), true)
            "T" -> PyVal.ArrayVal(target.arr.transpose())
            "dtype" -> PyVal.StrVal(target.arr.dtype)
            "reshape" -> PyVal.NativeFn("reshape") { args, _ ->
                val sh = if (args.size == 1 && (args[0] is PyVal.TupleVal || args[0] is PyVal.ListVal)) shapeFromVal(args[0])
                else args.map { num(it).toInt() }.toIntArray()
                PyVal.ArrayVal(target.arr.reshape(sh))
            }
            "flatten", "ravel" -> PyVal.NativeFn(attr) { _, _ -> PyVal.ArrayVal(target.arr.flatten()) }
            "copy" -> PyVal.NativeFn("copy") { _, _ -> PyVal.ArrayVal(target.arr.copy()) }
            "transpose" -> PyVal.NativeFn("transpose") { _, _ -> PyVal.ArrayVal(target.arr.transpose()) }
            "dot" -> PyVal.NativeFn("dot") { args, _ ->
                val r = NDArray.matmul(target.arr, toNDArray(args[0]))
                if (r.ndim == 0) PyVal.NumVal(r.data[0], r.isIntArray()) else PyVal.ArrayVal(r)
            }
            "tolist" -> PyVal.NativeFn("tolist") { _, _ -> toNestedList(target.arr) }
            "astype" -> PyVal.NativeFn("astype") { args, _ -> PyVal.ArrayVal(target.arr.astype(formatPy(args[0]))) }
            "sum", "prod", "mean", "std", "var", "min", "max", "argmin", "argmax", "all", "any" -> PyVal.NativeFn(attr) { args, kw ->
                val axis = kw["axis"] ?: args.getOrNull(0)
                val keepdims = kw["keepdims"]?.let { asBool(it) } ?: false
                val ddof = kw["ddof"]?.let { num(it).toInt() } ?: 0
                if (axis == null || axis == PyVal.NoneVal) {
                    val v = target.arr.reduceAll(attr)
                    when (attr) {
                        "all", "any" -> PyVal.BoolVal(v != 0.0)
                        "argmin", "argmax" -> PyVal.NumVal(v, true)
                        else -> PyVal.NumVal(v)
                    }
                } else {
                    val res = target.arr.reduceAxis(num(axis).toInt(), attr, ddof, keepdims)
                    if (res.ndim == 0) PyVal.NumVal(res.data[0], res.isIntArray()) else PyVal.ArrayVal(res)
                }
            }
            "clip" -> PyVal.NativeFn("clip") { args, _ ->
                val lo = if (args[0] == PyVal.NoneVal) Double.NEGATIVE_INFINITY else num(args[0])
                val hi = if (args[1] == PyVal.NoneVal) Double.POSITIVE_INFINITY else num(args[1])
                PyVal.ArrayVal(target.arr.mapElement { it.coerceIn(lo, hi) })
            }
            else -> throw PyRuntimeError("AttributeError", "'ndarray' has no attribute '$attr'", line)
        }
        is PyVal.ListVal -> when (attr) {
            "append" -> PyVal.NativeFn("append") { args, _ -> target.items.add(args[0]); PyVal.NoneVal }
            "extend" -> PyVal.NativeFn("extend") { args, _ -> target.items.addAll(toSeq(args[0])); PyVal.NoneVal }
            "pop" -> PyVal.NativeFn("pop") { args, _ ->
                val idx = args.getOrNull(0)?.let { adjIdx(num(it).toInt(), target.items.size) } ?: target.items.lastIndex
                target.items.removeAt(idx)
            }
            "copy" -> PyVal.NativeFn("copy") { _, _ -> PyVal.ListVal(target.items.toMutableList()) }
            else -> throw PyRuntimeError("AttributeError", "'list' has no attribute '$attr'", line)
        }
        is PyVal.StrVal -> when (attr) {
            "strip" -> PyVal.NativeFn("strip") { _, _ -> PyVal.StrVal(target.v.trim()) }
            "lower" -> PyVal.NativeFn("lower") { _, _ -> PyVal.StrVal(target.v.lowercase()) }
            "upper" -> PyVal.NativeFn("upper") { _, _ -> PyVal.StrVal(target.v.uppercase()) }
            "split" -> PyVal.NativeFn("split") { args, _ ->
                val sep = args.getOrNull(0)?.let { formatPy(it) }
                val parts = if (sep == null) target.v.trim().split(Regex("\\s+")) else target.v.split(sep)
                PyVal.ListVal(parts.map { PyVal.StrVal(it) }.toMutableList())
            }
            "join" -> PyVal.NativeFn("join") { args, _ -> PyVal.StrVal(toSeq(args[0]).joinToString(target.v) { formatPy(it) }) }
            else -> throw PyRuntimeError("AttributeError", "'str' has no attribute '$attr'", line)
        }
        is PyVal.DictVal -> when (attr) {
            "keys" -> PyVal.NativeFn("keys") { _, _ -> PyVal.ListVal(target.entries.keys.map { PyVal.StrVal(it) }.toMutableList()) }
            "values" -> PyVal.NativeFn("values") { _, _ -> PyVal.ListVal(target.entries.values.toMutableList()) }
            "items" -> PyVal.NativeFn("items") { _, _ ->
                PyVal.ListVal(target.entries.entries.map { PyVal.TupleVal(listOf(PyVal.StrVal(it.key), it.value)) }.toMutableList())
            }
            "get" -> PyVal.NativeFn("get") { args, _ -> target.entries[formatPy(args[0])] ?: args.getOrNull(1) ?: PyVal.NoneVal }
            else -> throw PyRuntimeError("AttributeError", "'dict' has no attribute '$attr'", line)
        }
        else -> throw PyRuntimeError("AttributeError", "'${typeOf(target)}' has no attribute '$attr'", line)
    }

    private fun toNestedList(arr: NDArray): PyVal {
        if (arr.ndim == 0) return PyVal.NumVal(arr.data[0], arr.isIntArray())
        if (arr.ndim == 1) return PyVal.ListVal(arr.data.map { PyVal.NumVal(it, arr.isIntArray()) }.toMutableList())
        val n = arr.shape[0]; val chunk = arr.size / n
        val sub = arr.shape.copyOfRange(1, arr.ndim)
        return PyVal.ListVal((0 until n).map { i ->
            toNestedList(NDArray(arr.data.copyOfRange(i * chunk, (i + 1) * chunk), sub, arr.dtype))
        }.toMutableList())
    }

    private fun adjIdx(raw: Int, len: Int): Int {
        val adj = if (raw < 0) raw + len else raw
        if (adj !in 0 until len) throw PyRuntimeError("IndexError", "index $raw is out of bounds for size $len")
        return adj
    }

    private fun resolveAxisSlice(spec: IndexSpec, dimLen: Int, env: Env): List<Int> = when (spec) {
        is IndexSpec.Single -> listOf(adjIdx(num(evalExpr(spec.e, env)).toInt(), dimLen))
        is IndexSpec.Slice -> {
            val step = spec.step?.let { num(evalExpr(it, env)).toInt() } ?: 1
            if (step == 0) throw PyRuntimeError("ValueError", "slice step cannot be zero")
            val start = spec.start?.let { num(evalExpr(it, env)).toInt().let { r -> if (r < 0) (r + dimLen).coerceAtLeast(0) else r.coerceAtMost(dimLen) } }
                ?: if (step > 0) 0 else dimLen - 1
            val stop = spec.stop?.let { num(evalExpr(it, env)).toInt().let { r -> if (r < 0) (r + dimLen).coerceAtLeast(-1) else r.coerceAtMost(dimLen) } }
                ?: if (step > 0) dimLen else -1
            val out = mutableListOf<Int>()
            var i = start
            while ((step > 0 && i < stop) || (step < 0 && i > stop)) {
                if (i in 0 until dimLen) out.add(i)
                i += step
            }
            out
        }
    }

    private fun evalIndex(target: PyVal, specs: List<IndexSpec>, env: Env, line: Int): PyVal = when (target) {
        is PyVal.ListVal -> when (val s = specs[0]) {
            is IndexSpec.Single -> target.items[adjIdx(num(evalExpr(s.e, env)).toInt(), target.items.size)]
            is IndexSpec.Slice -> PyVal.ListVal(resolveAxisSlice(s, target.items.size, env).map { target.items[it] }.toMutableList())
        }
        is PyVal.TupleVal -> when (val s = specs[0]) {
            is IndexSpec.Single -> target.items[adjIdx(num(evalExpr(s.e, env)).toInt(), target.items.size)]
            is IndexSpec.Slice -> PyVal.TupleVal(resolveAxisSlice(s, target.items.size, env).map { target.items[it] })
        }
        is PyVal.StrVal -> when (val s = specs[0]) {
            is IndexSpec.Single -> PyVal.StrVal(target.v[adjIdx(num(evalExpr(s.e, env)).toInt(), target.v.length)].toString())
            is IndexSpec.Slice -> PyVal.StrVal(resolveAxisSlice(s, target.v.length, env).map { target.v[it] }.joinToString(""))
        }
        is PyVal.DictVal -> {
            val k = formatPy(evalExpr((specs[0] as IndexSpec.Single).e, env))
            target.entries[k] ?: throw PyRuntimeError("KeyError", "'$k'", line)
        }
        is PyVal.ArrayVal -> evalArrayIndex(target.arr, specs, env, line)
        else -> throw PyRuntimeError("TypeError", "'${typeOf(target)}' is not subscriptable", line)
    }

    private fun evalArrayIndex(arr: NDArray, specs: List<IndexSpec>, env: Env, line: Int): PyVal {
        if (specs.size == 1) {
            when (val s = specs[0]) {
                is IndexSpec.Single -> {
                    val idxVal = evalExpr(s.e, env)
                    if (idxVal is PyVal.ArrayVal && idxVal.arr.isBoolArray()) {
                        val out = arr.data.filterIndexed { i, _ -> i < idxVal.arr.size && idxVal.arr.data[i] != 0.0 }.toDoubleArray()
                        return PyVal.ArrayVal(NDArray(out, intArrayOf(out.size), arr.dtype))
                    }
                    if (idxVal is PyVal.ArrayVal && idxVal.arr.isIntArray()) {
                        if (arr.ndim == 1) {
                            val out = DoubleArray(idxVal.arr.size) { i -> arr.data[adjIdx(idxVal.arr.data[i].toInt(), arr.size)] }
                            return PyVal.ArrayVal(NDArray(out, idxVal.arr.shape.copyOf(), arr.dtype))
                        } else {
                            val cols = arr.shape[1]; val n = idxVal.arr.size
                            val out = DoubleArray(n * cols)
                            for (i in 0 until n) {
                                val r = adjIdx(idxVal.arr.data[i].toInt(), arr.shape[0])
                                for (c in 0 until cols) out[i * cols + c] = arr.data[r * cols + c]
                            }
                            return PyVal.ArrayVal(NDArray(out, intArrayOf(n, cols), arr.dtype))
                        }
                    }
                    if (idxVal is PyVal.ListVal) {
                        val n = idxVal.items.size
                        if (arr.ndim == 1) {
                            return PyVal.ArrayVal(NDArray(DoubleArray(n) { i -> arr.data[adjIdx(num(idxVal.items[i]).toInt(), arr.size)] }, intArrayOf(n), arr.dtype))
                        }
                    }
                    val r = adjIdx(num(idxVal).toInt(), arr.shape[0])
                    if (arr.ndim == 1) return PyVal.NumVal(arr.data[r], arr.isIntArray())
                    val chunk = arr.size / arr.shape[0]
                    val subShape = arr.shape.copyOfRange(1, arr.ndim)
                    return PyVal.ArrayVal(NDArray(arr.data.copyOfRange(r * chunk, (r + 1) * chunk), subShape, arr.dtype))
                }
                is IndexSpec.Slice -> {
                    val rows = resolveAxisSlice(s, arr.shape[0], env)
                    if (arr.ndim == 1) {
                        return PyVal.ArrayVal(NDArray(DoubleArray(rows.size) { arr.data[rows[it]] }, intArrayOf(rows.size), arr.dtype))
                    }
                    val chunk = arr.size / arr.shape[0]
                    val out = DoubleArray(rows.size * chunk)
                    rows.forEachIndexed { oi, r -> arr.data.copyInto(out, oi * chunk, r * chunk, (r + 1) * chunk) }
                    return PyVal.ArrayVal(NDArray(out, intArrayOf(rows.size) + arr.shape.copyOfRange(1, arr.ndim), arr.dtype))
                }
            }
        }
        if (specs.size == 2 && arr.ndim == 2) {
            val s0 = specs[0]; val s1 = specs[1]
            if (s0 is IndexSpec.Single && s1 is IndexSpec.Single) {
                val r = adjIdx(num(evalExpr(s0.e, env)).toInt(), arr.shape[0])
                val c = adjIdx(num(evalExpr(s1.e, env)).toInt(), arr.shape[1])
                return PyVal.NumVal(arr.data[r * arr.shape[1] + c], arr.isIntArray())
            }
            val rows = resolveAxisSlice(s0, arr.shape[0], env)
            val cols = resolveAxisSlice(s1, arr.shape[1], env)
            return when {
                s0 is IndexSpec.Single -> PyVal.ArrayVal(NDArray(DoubleArray(cols.size) { arr.data[rows[0] * arr.shape[1] + cols[it]] }, intArrayOf(cols.size), arr.dtype))
                s1 is IndexSpec.Single -> PyVal.ArrayVal(NDArray(DoubleArray(rows.size) { arr.data[rows[it] * arr.shape[1] + cols[0]] }, intArrayOf(rows.size), arr.dtype))
                else -> {
                    val out = DoubleArray(rows.size * cols.size)
                    rows.forEachIndexed { ri, r -> cols.forEachIndexed { ci, c -> out[ri * cols.size + ci] = arr.data[r * arr.shape[1] + c] } }
                    PyVal.ArrayVal(NDArray(out, intArrayOf(rows.size, cols.size), arr.dtype))
                }
            }
        }
        throw PyRuntimeError("IndexError", "unsupported indexing dimensions", line)
    }

    private fun invoke(callee: PyVal, args: List<PyVal>, kwargs: Map<String, PyVal>, line: Int): PyVal = when (callee) {
        is PyVal.NativeFn -> try {
            callee.fn(args, kwargs)
        } catch (e: PyRuntimeError) {
            throw e
        } catch (e: Exception) {
            throw PyRuntimeError(e.javaClass.simpleName, e.message ?: "error in ${callee.name}", line)
        }
        is PyVal.FuncVal -> {
            val local = Env(callee.closure)
            callee.params.forEachIndexed { i, (pn, defExpr) ->
                val v = when {
                    kwargs.containsKey(pn) -> kwargs[pn]!!
                    i < args.size -> args[i]
                    defExpr != null -> evalExpr(defExpr, callee.closure)
                    else -> throw PyRuntimeError("TypeError", "${callee.name}() missing required argument '$pn'", line)
                }
                local.setLocal(pn, v)
            }
            try { exec(callee.body, local); PyVal.NoneVal }
            catch (r: ReturnSignal) { r.v }
        }
        else -> throw PyRuntimeError("TypeError", "'${typeOf(callee)}' object is not callable", line)
    }

    fun summaries(): List<VariableSummary> = rootEnv.vars
        .filterNot { (_, v) -> v is PyVal.ModuleVal || v is PyVal.NativeFn || v is PyVal.FuncVal }
        .map { (k, v) ->
            val shape = if (v is PyVal.ArrayVal) "(${v.arr.shape.joinToString(",")})" else "—"
            val prev = formatPy(v).let { if (it.length > 60) it.take(57) + "…" else it }
            VariableSummary(k, typeOf(v), shape, prev)
        }
}

object NumPyRuntime {
    fun runSync(code: String, maxSteps: Int = 60_000): NumPyRunResult {
        val start = System.currentTimeMillis()
        val interp = Interpreter(maxSteps = maxSteps)
        return try {
            val tokens = tokenize(code)
            val stmts = Parser(tokens).parseProgram()
            interp.exec(stmts)
            NumPyRunResult(
                ok = true,
                stdout = interp.stdout.toString().trimEnd(),
                envVars = interp.rootEnv.vars.toMap(),
                variableSummaries = interp.summaries(),
                durationMs = System.currentTimeMillis() - start
            )
        } catch (e: PyRuntimeError) {
            NumPyRunResult(
                ok = false,
                stdout = interp.stdout.toString().trimEnd(),
                errorMessage = e.message,
                errorLine = e.line,
                errorType = e.type,
                envVars = interp.rootEnv.vars.toMap(),
                variableSummaries = interp.summaries(),
                durationMs = System.currentTimeMillis() - start
            )
        } catch (e: Exception) {
            NumPyRunResult(
                ok = false,
                stdout = interp.stdout.toString().trimEnd(),
                errorMessage = e.message ?: "Unexpected error",
                errorType = e.javaClass.simpleName,
                durationMs = System.currentTimeMillis() - start
            )
        }
    }

    suspend fun runAsync(code: String, timeoutMs: Long = 2_500L, maxSteps: Int = 60_000): NumPyRunResult =
        withContext(Dispatchers.Default) {
            try {
                withTimeout(timeoutMs) { runSync(code, maxSteps) }
            } catch (_: kotlinx.coroutines.TimeoutCancellationException) {
                NumPyRunResult(
                    ok = false,
                    stdout = "",
                    errorMessage = "Execution timed out after ${timeoutMs}ms.",
                    errorType = "TimeoutError",
                    durationMs = timeoutMs
                )
            }
        }

    fun evaluateSync(code: String, tests: List<NumPyTestCase>): NumPyEvalResult {
        val mainRun = runSync(code)
        if (!mainRun.ok) {
            return NumPyEvalResult(
                runResult = mainRun,
                testResults = tests.map { NumPyTestResult(it.label, false, errorMessage = "${mainRun.errorType}: ${mainRun.errorMessage}") },
                allPassed = false
            )
        }
        val results = tests.map { tc ->
            val combined = buildString {
                append(code)
                if (tc.setupCode.isNotBlank()) { append("\n"); append(tc.setupCode) }
                if (tc.assertionCode.isNotBlank()) { append("\n"); append(tc.assertionCode) }
            }
            val r = if (tc.setupCode.isBlank() && tc.assertionCode.isBlank()) mainRun else runSync(combined)
            when {
                !r.ok -> NumPyTestResult(tc.label, false, errorMessage = "${r.errorType}: ${r.errorMessage}")
                tc.expectedArray != null && tc.targetVar != null -> {
                    val actualVal = r.envVars[tc.targetVar]
                    if (actualVal == null) {
                        NumPyTestResult(tc.label, false, tc.expectedArray.format(), "<missing ${tc.targetVar}>", "Variable '${tc.targetVar}' not found.")
                    } else {
                        val actualArr = when (actualVal) {
                            is PyVal.ArrayVal -> actualVal.arr
                            is PyVal.NumVal -> NDArray.scalar(actualVal.v)
                            is PyVal.ListVal -> NDArray(DoubleArray(actualVal.items.size) { i -> (actualVal.items[i] as? PyVal.NumVal)?.v ?: Double.NaN }, intArrayOf(actualVal.items.size))
                            else -> null
                        }
                        if (actualArr == null) {
                            NumPyTestResult(tc.label, false, tc.expectedArray.format(), actualVal.toString(), "Expected ndarray.")
                        } else {
                            val ok = actualArr.shape.contentEquals(tc.expectedArray.shape) &&
                                NDArray.allClose(actualArr, tc.expectedArray, tc.rtol, tc.atol)
                            NumPyTestResult(tc.label, ok, tc.expectedArray.format(), actualArr.format())
                        }
                    }
                }
                tc.expectedScalar != null && tc.targetVar != null -> {
                    val actualVal = r.envVars[tc.targetVar]
                    val num = when (actualVal) {
                        is PyVal.NumVal -> actualVal.v
                        is PyVal.ArrayVal -> if (actualVal.arr.size == 1) actualVal.arr.data[0] else null
                        else -> null
                    }
                    if (num == null) {
                        NumPyTestResult(tc.label, false, tc.expectedScalar.toString(), "<missing ${tc.targetVar}>")
                    } else {
                        val ok = abs(num - tc.expectedScalar) <= tc.atol + tc.rtol * abs(tc.expectedScalar)
                        NumPyTestResult(tc.label, ok, tc.expectedScalar.toString(), "%.6g".format(Locale.US, num))
                    }
                }
                tc.expectedStdout != null -> {
                    val actual = r.stdout.trim()
                    val exp = tc.expectedStdout.trim()
                    NumPyTestResult(tc.label, actual == exp, exp, actual)
                }
                else -> NumPyTestResult(tc.label, true, "pass", "pass")
            }
        }
        return NumPyEvalResult(mainRun, results, results.all { it.passed })
    }

    suspend fun evaluateAsync(code: String, tests: List<NumPyTestCase>, timeoutMs: Long = 3_000L): NumPyEvalResult =
        withContext(Dispatchers.Default) {
            try {
                withTimeout(timeoutMs) { evaluateSync(code, tests) }
            } catch (_: kotlinx.coroutines.TimeoutCancellationException) {
                val failRun = NumPyRunResult(false, "", "Evaluation timed out.", null, "TimeoutError", durationMs = timeoutMs)
                NumPyEvalResult(failRun, tests.map { NumPyTestResult(it.label, false, errorMessage = "Timeout") }, false)
            }
        }
}
