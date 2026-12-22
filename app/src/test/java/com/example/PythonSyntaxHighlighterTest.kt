package com.example

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.example.ui.components.PythonEditorEditing
import com.example.ui.components.PythonLexer
import com.example.ui.components.PythonSyntaxVisualTransformation
import com.example.ui.components.PythonTokenType
import com.example.ui.components.buildPythonSyntaxPalette
import com.example.ui.components.highlightPythonAnnotatedString
import com.example.core.persistence.ThemeMode
import com.example.ui.theme.buildColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PythonSyntaxHighlighterTest {

    @Test
    fun lexerRecognizesKeywordsBuiltinsImportsNumPyAndDefs() {
        val src = """
            @staticmethod
            import numpy as np
            from numpy.linalg import norm

            class LayerNorm:
                def forward(self, x):
                    # def fake_kw = "not a string"
                    s = "def class return"
                    raw = r'\n\t'
                    multi = '''triple def 123'''
                    val = np.linalg.norm(x, axis=1) + len(s) + 0xFF + 1e-3j
                    return None if False else val
        """.trimIndent()

        val tokens = PythonLexer.tokenize(src)
        fun tokensOf(type: PythonTokenType) = tokens.filter { it.type == type }.map { it.textIn(src) }

        assertTrue("@staticmethod" in tokensOf(PythonTokenType.DECORATOR))
        assertTrue("numpy" in tokensOf(PythonTokenType.IMPORT_MODULE))
        assertTrue("LayerNorm" in tokensOf(PythonTokenType.CLASS_NAME))
        assertTrue("forward" in tokensOf(PythonTokenType.FUNCTION_DEF))
        assertTrue("np" in tokensOf(PythonTokenType.NUMPY_NAMESPACE))
        assertTrue("linalg" in tokensOf(PythonTokenType.NUMPY_ATTR))
        assertTrue("norm" in tokensOf(PythonTokenType.NUMPY_ATTR) || "norm" in tokensOf(PythonTokenType.IMPORT_MODULE))
        assertTrue("len" in tokensOf(PythonTokenType.BUILTIN))
        assertTrue("\"def class return\"" in tokensOf(PythonTokenType.STRING))
        assertTrue("r'\\n\\t'" in tokensOf(PythonTokenType.STRING))
        assertTrue("'''triple def 123'''" in tokensOf(PythonTokenType.STRING))
        assertTrue("# def fake_kw = \"not a string\"" in tokensOf(PythonTokenType.COMMENT))
        assertTrue("0xFF" in tokensOf(PythonTokenType.NUMBER))
        assertTrue("1e-3j" in tokensOf(PythonTokenType.NUMBER))
        assertTrue("None" in tokensOf(PythonTokenType.CONSTANT))
        assertTrue("False" in tokensOf(PythonTokenType.CONSTANT))
        assertTrue("return" in tokensOf(PythonTokenType.KEYWORD))
        // Comments & strings must NOT leak keyword tokens
        assertEquals(0, tokens.count { it.type == PythonTokenType.KEYWORD && it.start in src.indexOf("# def")..src.indexOf("raw =") })
    }

    @Test
    fun lexerSupportsCustomNumPyAliasAndIdentityTransformation() {
        val code = "import numpy as num\nresult = num.matmul(a, b)\n"
        val tokens = PythonLexer.tokenize(code)
        assertTrue(tokens.any { it.type == PythonTokenType.NUMPY_NAMESPACE && it.textIn(code) == "num" })
        assertTrue(tokens.any { it.type == PythonTokenType.NUMPY_ATTR && it.textIn(code) == "matmul" })

        val light = buildPythonSyntaxPalette(buildColorScheme(ThemeMode.LIGHT, "#10B981"))
        val dark = buildPythonSyntaxPalette(buildColorScheme(ThemeMode.DARK, "#10B981"))
        val amoled = buildPythonSyntaxPalette(buildColorScheme(ThemeMode.AMOLED, "#10B981"))

        assertNotEquals(light.background, dark.background)
        assertNotEquals(dark.background, amoled.background)
        assertTrue(highlightPythonAnnotatedString(code, dark).text == code)

        val vt = PythonSyntaxVisualTransformation(light)
        val transformed = vt.filter(androidx.compose.ui.text.AnnotatedString(code))
        assertEquals(code, transformed.text.text)
        assertEquals(5, transformed.offsetMapping.originalToTransformed(5))
        assertEquals(5, transformed.offsetMapping.transformedToOriginal(5))
    }

    @Test
    fun editorEditingHelpersHandleIndentDedentAutoIndentAndCursorCoords() {
        val base = TextFieldValue("def f(x):\nreturn x", TextRange("def f(x):\nreturn x".length))
        val indented = PythonEditorEditing.indent(
            TextFieldValue("line1\nline2", TextRange(0, "line1\nline2".length))
        )
        assertEquals("    line1\n    line2", indented.text)

        val dedented = PythonEditorEditing.dedent(indented)
        assertEquals("line1\nline2", dedented.text)

        // Pressing enter right after ':' should auto-indent 4 spaces
        val prev = TextFieldValue("def g():", TextRange(8))
        val incoming = TextFieldValue("def g():\n", TextRange(9))
        val auto = PythonEditorEditing.applyAutoIndent(prev, incoming)
        assertEquals("def g():\n    ", auto.text)
        assertEquals(13, auto.selection.start)

        val (ln, col) = PythonEditorEditing.lineColumn(base)
        assertEquals(2, ln)
        assertEquals(9, col)
    }
}
