package com.example.core.ai

import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pure helper utilities for AI Tutor conversation naming, summarization,
 * and relative timestamp formatting.
 */
object ConversationHelpers {

    private const val MAX_TITLE_LENGTH = 48

    fun heuristicTitle(userText: String, hasImages: Boolean, imageFallback: String): String {
        val cleaned = userText
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isEmpty()) {
            return if (hasImages) imageFallback else "New chat"
        }
        return if (cleaned.length <= MAX_TITLE_LENGTH) cleaned
        else cleaned.take(MAX_TITLE_LENGTH - 1).substringBeforeLast(' ', cleaned.take(MAX_TITLE_LENGTH - 1)).trimEnd() + "…"
    }

    fun buildAutoTitlePrompt(
        userText: String,
        assistantText: String,
        language: AppLanguage
    ): Pair<String, String> {
        val system = """
            You generate concise, descriptive chat titles.
            Output ONLY a 3 to 5 word title in ${language.englishName} (${language.nativeName}).
            Do not use quotation marks, markdown, emojis, prefixes like "Title:", or trailing punctuation.
        """.trimIndent()
        val user = buildString {
            appendLine("Create a short study-topic title for this conversation:")
            appendLine("User: ${userText.take(360)}")
            appendLine("Assistant: ${assistantText.take(420)}")
        }.trim()
        return system to user
    }

    fun cleanGeneratedTitle(raw: String, fallback: String): String {
        val firstLine = raw.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() }
            .orEmpty()
        var cleaned = firstLine
            .removePrefix("Title:")
            .removePrefix("title:")
            .removePrefix("Titolo:")
            .trim()
            .replace(Regex("^#+\\s*"), "")
            .replace(Regex("\\*\\*|__|`"), "")
            .replace(Regex("^[\\-*•\"'“”‘’«»]+"), "")
            .replace(Regex("[\"'“”‘’«»]+$"), "")
            .replace(Regex("[.!?:;。！？：；]+$"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.length < 2) return fallback
        if (cleaned.length > MAX_TITLE_LENGTH) {
            cleaned = cleaned.take(MAX_TITLE_LENGTH - 1)
                .substringBeforeLast(' ', cleaned.take(MAX_TITLE_LENGTH - 1))
                .trimEnd() + "…"
        }
        return cleaned
    }

    fun buildSummaryPrompt(
        title: String,
        messages: List<Pair<String, String>>,
        language: AppLanguage
    ): Pair<String, String> {
        val system = """
            You are the ML Forge AI Tutor summarizing a past study conversation so the learner can continue seamlessly in a new chat.
            Respond strictly in ${language.englishName} (${language.nativeName}).
            Use clean, concise Markdown with LaTeX math (\( ... \), \[ ... \]) where helpful.
            Include three short sections:
            1. **Core Concepts** — bullet points of what was covered.
            2. **Key Takeaways** — equations, intuitions, or rules learned.
            3. **Continue Exploring** — 2 short next questions to ask.
        """.trimIndent()
        val transcript = messages.takeLast(18).joinToString("\n\n") { (role, content) ->
            val label = if (role == "USER") "Learner" else "Tutor"
            "$label: ${content.take(700)}"
        }
        val user = "Summarize this conversation titled \"$title\":\n\n$transcript"
        return system to user
    }

    fun buildOfflineSummary(
        title: String,
        messages: List<Pair<String, String>>,
        language: AppLanguage
    ): String {
        val userQuestions = messages
            .filter { it.first == "USER" && it.second.isNotBlank() }
            .map { it.second.replace(Regex("\\s+"), " ").trim().take(120) }
            .distinct()
            .take(5)
        val assistantPoints = messages
            .filter { it.first != "USER" && it.second.isNotBlank() }
            .mapNotNull { (_, body) ->
                body.lineSequence()
                    .map { it.trim().removePrefix("-").removePrefix("*").removePrefix("•").trim() }
                    .firstOrNull { it.length in 18..180 && !it.startsWith("#") }
            }
            .distinct()
            .take(4)

        val sb = StringBuilder()
        sb.appendLine("### ${trFmt(language, "Summary: {0}", "Riepilogo: {0}", title)}")
        sb.appendLine()
        sb.appendLine("**${tr(language, "Topics discussed", "Argomenti trattati")}**")
        if (userQuestions.isEmpty()) {
            sb.appendLine("- ${tr(language, "No user prompts recorded in this conversation.", "Nessuna domanda salvata in questa conversazione.")}")
        } else {
            userQuestions.forEach { sb.appendLine("- $it") }
        }
        if (assistantPoints.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("**${tr(language, "Key highlights", "Punti chiave")}**")
            assistantPoints.forEach { sb.appendLine("- $it") }
        }
        sb.appendLine()
        sb.appendLine("*${tr(language, "Generated offline from saved messages. Connect an AI provider for a deeper synthesis.", "Generato offline dai messaggi salvati. Collega un provider IA per una sintesi più approfondita.")}*")
        return sb.toString().trim()
    }

    fun formatRelativeTime(timestampMs: Long, nowMs: Long, language: AppLanguage): String {
        val diff = (nowMs - timestampMs).coerceAtLeast(0L)
        val minute = 60_000L
        val hour = 60 * minute
        val day = 24 * hour
        return when {
            diff < minute -> tr(language, "Just now", "Adesso")
            diff < hour -> trFmt(language, "{0}m ago", "{0} min fa", (diff / minute).toInt())
            diff < day -> trFmt(language, "{0}h ago", "{0} h fa", (diff / hour).toInt())
            diff < 2 * day -> tr(language, "Yesterday", "Ieri")
            diff < 7 * day -> trFmt(language, "{0}d ago", "{0} g fa", (diff / day).toInt())
            else -> {
                val locale = when (language) {
                    AppLanguage.IT -> Locale.ITALIAN
                    AppLanguage.ES -> Locale.forLanguageTag("es")
                    AppLanguage.FR -> Locale.FRENCH
                    AppLanguage.DE -> Locale.GERMAN
                    AppLanguage.RU -> Locale.forLanguageTag("ru")
                    AppLanguage.ZH -> Locale.SIMPLIFIED_CHINESE
                    AppLanguage.JA -> Locale.JAPANESE
                    AppLanguage.EN -> Locale.ENGLISH
                }
                SimpleDateFormat("MMM d", locale).format(Date(timestampMs))
            }
        }
    }
}
