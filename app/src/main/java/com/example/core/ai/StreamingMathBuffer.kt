package com.example.core.ai

/**
 * Splits streaming AI output into:
 * - `stable`: completed prose / math / code blocks safe to render with RichMathText
 * - `pendingRaw`: trailing incomplete math delimiter (`\[`, `\(`, `$$`) or code fence (` ``` `)
 *   so broken LaTeX never flashes on screen while tokens stream in.
 */
data class SafeStreamSplit(
    val stable: String,
    val pendingRaw: String
)

object StreamingMathBuffer {
    fun splitForSafeRender(text: String, isStreaming: Boolean): SafeStreamSplit {
        if (!isStreaming || text.isEmpty()) return SafeStreamSplit(text, "")

        // Check unclosed fenced code block
        val fenceCount = Regex("```").findAll(text).count()
        if (fenceCount % 2 == 1) {
            val lastFence = text.lastIndexOf("```")
            return SafeStreamSplit(text.substring(0, lastFence), text.substring(lastFence))
        }

        // Check unclosed display \[ ... \]
        val openDisplay = text.lastIndexOf("\\[")
        val closeDisplay = text.lastIndexOf("\\]")
        if (openDisplay > closeDisplay) {
            return SafeStreamSplit(text.substring(0, openDisplay), text.substring(openDisplay))
        }

        // Check unclosed inline \( ... \)
        val openInline = text.lastIndexOf("\\(")
        val closeInline = text.lastIndexOf("\\)")
        if (openInline > closeInline) {
            return SafeStreamSplit(text.substring(0, openInline), text.substring(openInline))
        }

        // Check unclosed $$ ... $$
        val ddCount = Regex("\\$\\$").findAll(text).count()
        if (ddCount % 2 == 1) {
            val lastDd = text.lastIndexOf("$$")
            return SafeStreamSplit(text.substring(0, lastDd), text.substring(lastDd))
        }

        // Trailing single backslash or incomplete delimiter
        if (text.endsWith("\\") || text.endsWith("$")) {
            return SafeStreamSplit(text.dropLast(1), text.takeLast(1))
        }

        return SafeStreamSplit(text, "")
    }
}
