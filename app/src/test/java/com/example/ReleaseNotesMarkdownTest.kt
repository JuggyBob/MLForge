package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.components.ReleaseMdBlock
import com.example.ui.components.ReleaseNotesMarkdownParser
import com.example.ui.components.buildInlineMarkdown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesMarkdownTest {

    @Test
    fun parsesAllMarkdownStructuresAndStripsRawHtmlScripts() {
        val md = """
            # Release v3.3.0
            <!-- internal note -->
            <script>alert('xss')</script>
            Here is a paragraph with <b>bold html</b> stripped safely.

            > Important upgrade note

            - Unordered item 1
              - Nested bullet
            1. First step
            - [x] SHA-256 verified
            - [ ] Optional theme tweak

            | Feature | Status |
            | --- | --- |
            | Python Editor | Shipped |

            ```kotlin
            val items: List<String> = emptyList()
            ```

            ---
        """.trimIndent()

        val blocks = ReleaseNotesMarkdownParser.parse(md)
        assertTrue(blocks.any { it is ReleaseMdBlock.Heading && it.level == 1 && it.text == "Release v3.3.0" })
        val para = blocks.filterIsInstance<ReleaseMdBlock.Paragraph>().first()
        assertFalse(para.text.contains("<script>", ignoreCase = true))
        assertFalse(para.text.contains("<b>", ignoreCase = true))
        assertTrue(para.text.contains("bold html"))

        assertTrue(blocks.any { it is ReleaseMdBlock.Blockquote && it.text == "Important upgrade note" })
        assertTrue(blocks.any { it is ReleaseMdBlock.BulletItem && it.indentLevel == 1 && it.text == "Nested bullet" })
        assertTrue(blocks.any { it is ReleaseMdBlock.OrderedItem && it.number == "1" })
        assertTrue(blocks.any { it is ReleaseMdBlock.TaskItem && it.checked && it.text == "SHA-256 verified" })
        assertTrue(blocks.any { it is ReleaseMdBlock.TaskItem && !it.checked })
        val table = blocks.filterIsInstance<ReleaseMdBlock.Table>().single()
        assertEquals(listOf("Feature", "Status"), table.headers)
        assertEquals(listOf(listOf("Python Editor", "Shipped")), table.rows)
        val code = blocks.filterIsInstance<ReleaseMdBlock.CodeFence>().single()
        assertEquals("kotlin", code.language)
        assertTrue("Generics inside code fences must remain intact", code.content.contains("List<String>"))
        assertTrue(blocks.any { it is ReleaseMdBlock.HorizontalRule })
    }

    @Test
    fun inlineMarkdownOnlyAnnotatesSafeHttpsLinks() {
        val line = "See [Repo](https://github.com/JuggyBob/MLForge) and [Bad](javascript:alert(1)) and [Http](http://example.com)."
        val annotated = buildInlineMarkdown(line, Color.Blue, Color.LightGray, Color.Black)
        val links = annotated.getStringAnnotations("MD_LINK", 0, annotated.length).map { it.item }
        assertEquals(listOf("https://github.com/JuggyBob/MLForge"), links)
    }
}
