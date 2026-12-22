package com.example.core.ai

import com.example.core.data.allGlossaryTerms
import com.example.core.data.allLessons
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.persistence.ConceptMasteryEntity

data class ContextSectionDetail(
    val id: String,
    val title: String,
    val summary: String,
    val included: Boolean,
    val payloadExcerpt: String = ""
)

data class ContextPreview(
    val includedSections: List<String>,
    val excludedSections: List<String>,
    val systemPrompt: String,
    val approxChars: Int,
    val sectionDetails: List<ContextSectionDetail> = emptyList()
)

/**
 * Assembles minimal, permission-checked context snapshots for the AI Tutor.
 * CRITICAL PRIVACY INVARIANT:
 * If any permission toggle is FALSE, that category of data is STRICTLY omitted from the prompt.
 */
object AIContextEngine {
    private const val MAX_HISTORY_TURNS = 10
    private const val MAX_HISTORY_CHARS = 8_000

    fun buildContext(
        language: AppLanguage,
        mode: TutorMode?,
        screenContext: ActiveScreenContext,
        permissions: AIPermissions,
        profile: LearningProfile,
        mastery: List<ConceptMasteryEntity>,
        completedLessonsCount: Int,
        totalLessonsCount: Int,
        userQuery: String = ""
    ): ContextPreview {
        val included = mutableListOf<String>()
        val excluded = mutableListOf<String>()
        val details = mutableListOf<ContextSectionDetail>()

        val sb = StringBuilder()
        if (language == AppLanguage.IT) {
            sb.appendLine("Sei il Tutor IA di ML Forge: un insegnante paziente, chiaro e rigoroso di matematica, statistica, Python/NumPy, machine learning e IA moderna.")
            sb.appendLine("Rispondi in italiano. Usa sempre la notazione LaTeX standard: \\( ... \\) per le formule inline e \\[ ... \\] per le formule in blocco.")
            sb.appendLine("Spiega sempre l'intuizione prima della formula, definisci ogni simbolo nuovo e usa esempi numerici piccoli quando utile. Non fingere mai di aver eseguito codice Python.")
        } else {
            sb.appendLine("You are the ML Forge AI Tutor: a patient, clear, mathematically rigorous teacher for mathematics, statistics, Python/NumPy, machine learning, and modern AI.")
            sb.appendLine("Respond strictly in ${language.englishName} (${language.nativeName}). Always use standard LaTeX delimiters: \\( ... \\) for inline math and \\[ ... \\] for display equations.")
            sb.appendLine("Lead with intuition before formulas, define every new symbol clearly, and use small verifiable numerical examples.")
        }

        if (mode != null) {
            val modeText = mode.instruction(language)
            sb.appendLine()
            sb.appendLine("TEACHING MODE (${mode.id}): $modeText")
            details.add(
                ContextSectionDetail(
                    id = "mode",
                    title = tr(language, "Teaching mode", "Modalità didattica"),
                    summary = mode.label.get(language),
                    included = true,
                    payloadExcerpt = modeText
                )
            )
        }

        if (permissions.customSystemHint.isNotBlank()) {
            val hint = permissions.customSystemHint.trim().take(300)
            sb.appendLine("USER STYLE PREFERENCE: $hint")
            details.add(
                ContextSectionDetail(
                    id = "style_hint",
                    title = tr(language, "Custom tutor hint", "Istruzione personale"),
                    summary = tr(language, "Active preference", "Preferenza attiva"),
                    included = true,
                    payloadExcerpt = hint
                )
            )
        }

        // Personalization / Learning Profile
        if (permissions.allowPersonalization) {
            val snippet = personalizationSnippet(profile)
            included.add(tr(language, "Learning profile", "Profilo di apprendimento"))
            sb.appendLine()
            sb.appendLine(snippet)
            details.add(
                ContextSectionDetail(
                    id = "profile",
                    title = tr(language, "Learning profile", "Profilo di apprendimento"),
                    summary = listOfNotNull(profile.displayName.takeIf { it.isNotBlank() }, profile.preferredStyle).joinToString(" · "),
                    included = true,
                    payloadExcerpt = snippet
                )
            )
        } else {
            excluded.add(tr(language, "Learning profile", "Profilo di apprendimento"))
            details.add(
                ContextSectionDetail(
                    id = "profile",
                    title = tr(language, "Learning profile", "Profilo di apprendimento"),
                    summary = tr(language, "Disabled in AI Privacy", "Disattivato in Privacy IA"),
                    included = false
                )
            )
        }

        // Screen Context strictly gated by granular toggles
        when (screenContext) {
            ActiveScreenContext.General -> {
                details.add(
                    ContextSectionDetail(
                        id = "screen",
                        title = tr(language, "Current screen", "Schermata corrente"),
                        summary = tr(language, "General tutor (no lesson or lab attached)", "Tutor generale"),
                        included = true
                    )
                )
            }
            is ActiveScreenContext.LessonContext -> {
                if (permissions.includeLessonContext) {
                    val excerpt = buildString {
                        appendLine("Title: ${screenContext.title} (${screenContext.subject})")
                        if (screenContext.summary.isNotBlank()) appendLine("Summary: ${screenContext.summary.take(360)}")
                        if (!screenContext.formula.isNullOrBlank()) appendLine("Formula: ${screenContext.formula.take(300)}")
                    }.trim()
                    included.add(trFmt(language, "Active lesson: {0}", "Lezione attiva: {0}", screenContext.title))
                    sb.appendLine()
                    sb.appendLine("CURRENT LESSON CONTEXT:")
                    sb.appendLine("- Title: ${screenContext.title} (${screenContext.subject}${if (screenContext.difficulty.isNotBlank()) " · ${screenContext.difficulty}" else ""})")
                    if (screenContext.summary.isNotBlank()) sb.appendLine("- Summary: ${screenContext.summary.take(360)}")
                    if (screenContext.objectives.isNotEmpty()) sb.appendLine("- Objectives: ${screenContext.objectives.take(3).joinToString("; ")}")
                    if (screenContext.prerequisites.isNotEmpty()) sb.appendLine("- Prerequisites: ${screenContext.prerequisites.joinToString(", ")}")
                    if (screenContext.intuitionExcerpt.isNotBlank()) sb.appendLine("- Intuition excerpt: ${screenContext.intuitionExcerpt.take(380)}")
                    if (!screenContext.formula.isNullOrBlank()) sb.appendLine("- Key formula: ${screenContext.formula.take(300)}")
                    details.add(
                        ContextSectionDetail(
                            id = "lesson",
                            title = tr(language, "Active lesson", "Lezione attiva"),
                            summary = screenContext.title,
                            included = true,
                            payloadExcerpt = excerpt
                        )
                    )
                } else {
                    excluded.add(tr(language, "Active lesson", "Lezione attiva"))
                    details.add(ContextSectionDetail("lesson", tr(language, "Active lesson", "Lezione attiva"), tr(language, "Omitted by privacy toggle", "Escluso dalla privacy"), false))
                }
            }
            is ActiveScreenContext.LabContext -> {
                if (permissions.includeExperimentContext) {
                    val excerpt = buildString {
                        appendLine("Lab: ${screenContext.title}")
                        if (screenContext.parametersSummary.isNotBlank()) appendLine("Parameters: ${screenContext.parametersSummary.take(450)}")
                        if (screenContext.outputsSummary.isNotBlank()) appendLine("Outputs: ${screenContext.outputsSummary.take(450)}")
                    }.trim()
                    included.add(trFmt(language, "Active lab: {0}", "Laboratorio: {0}", screenContext.title))
                    sb.appendLine()
                    sb.appendLine("CURRENT INTERACTIVE LAB:")
                    sb.appendLine("- Lab: ${screenContext.title}")
                    if (screenContext.parametersSummary.isNotBlank()) sb.appendLine("- Live parameters: ${screenContext.parametersSummary.take(450)}")
                    if (screenContext.outputsSummary.isNotBlank()) sb.appendLine("- Live outputs: ${screenContext.outputsSummary.take(450)}")
                    details.add(ContextSectionDetail("lab", tr(language, "Active lab", "Laboratorio attivo"), screenContext.title, true, excerpt))
                } else {
                    excluded.add(tr(language, "Lab context", "Contesto laboratorio"))
                    details.add(ContextSectionDetail("lab", tr(language, "Active lab", "Laboratorio attivo"), tr(language, "Omitted by privacy toggle", "Escluso dalla privacy"), false))
                }
            }
            is ActiveScreenContext.ExerciseContext -> {
                if (permissions.includeExerciseAttempts) {
                    val excerpt = buildString {
                        appendLine("Exercise: ${screenContext.title}")
                        appendLine("Prompt: ${screenContext.question.take(300)}")
                        if (screenContext.userAnswer.isNotBlank()) appendLine("Attempt: ${screenContext.userAnswer.take(200)}")
                    }.trim()
                    included.add(trFmt(language, "Active exercise: {0}", "Esercizio: {0}", screenContext.title))
                    sb.appendLine()
                    sb.appendLine("CURRENT EXERCISE CONTEXT:")
                    sb.appendLine("- Title: ${screenContext.title}${if (screenContext.difficulty.isNotBlank()) " (${screenContext.difficulty})" else ""}")
                    if (screenContext.objective.isNotBlank()) sb.appendLine("- Learning goal: ${screenContext.objective.take(260)}")
                    sb.appendLine("- Prompt: ${screenContext.question.take(450)}")
                    if (screenContext.userAnswer.isNotBlank()) sb.appendLine("- Learner's attempt: ${screenContext.userAnswer.take(320)}")
                    if (screenContext.lastCorrect != null) sb.appendLine("- Graded correct: ${screenContext.lastCorrect}")
                    if (screenContext.previousAttempts > 0) sb.appendLine("- Previous attempts: ${screenContext.previousAttempts}")
                    sb.appendLine("- Hints revealed: ${screenContext.hintsShown}")
                    details.add(ContextSectionDetail("exercise", tr(language, "Active exercise", "Esercizio attivo"), screenContext.title, true, excerpt))
                } else {
                    excluded.add(tr(language, "Exercise attempts", "Esercizio e tentativi"))
                    details.add(ContextSectionDetail("exercise", tr(language, "Active exercise", "Esercizio attivo"), tr(language, "Omitted by privacy toggle", "Escluso dalla privacy"), false))
                }
            }
            is ActiveScreenContext.GlossaryContext -> {
                if (permissions.includeLessonContext) {
                    included.add(trFmt(language, "Glossary term: {0}", "Termine glossario: {0}", screenContext.term))
                    sb.appendLine()
                    sb.appendLine("GLOSSARY TERM: ${screenContext.term}")
                    sb.appendLine("- Definition: ${screenContext.definition.take(300)}")
                    if (!screenContext.formula.isNullOrBlank()) sb.appendLine("- Formula: ${screenContext.formula}")
                    details.add(
                        ContextSectionDetail(
                            id = "glossary",
                            title = tr(language, "Glossary term", "Termine glossario"),
                            summary = screenContext.term,
                            included = true,
                            payloadExcerpt = screenContext.definition.take(240)
                        )
                    )
                } else {
                    excluded.add(tr(language, "Glossary term", "Termine glossario"))
                    details.add(ContextSectionDetail("glossary", tr(language, "Glossary term", "Termine glossario"), tr(language, "Omitted by privacy toggle", "Escluso dalla privacy"), false))
                }
            }
            is ActiveScreenContext.MasteryContext -> {
                if (permissions.includeLessonContext || permissions.includeExerciseAttempts) {
                    val summary = buildString {
                        appendLine("${screenContext.featureLabel}: ${screenContext.itemTitle}")
                        if (screenContext.currentStateSummary.isNotBlank()) {
                            appendLine(screenContext.currentStateSummary.take(400))
                        }
                    }.trim()
                    included.add("${screenContext.featureLabel}: ${screenContext.itemTitle}")
                    sb.appendLine()
                    sb.appendLine("CURRENT MASTERY ACTIVITY:")
                    sb.appendLine("- Activity: ${screenContext.featureLabel}")
                    sb.appendLine("- Item: ${screenContext.itemTitle}")
                    if (screenContext.currentStateSummary.isNotBlank()) {
                        sb.appendLine("- Current state: ${screenContext.currentStateSummary.take(450)}")
                    }
                    details.add(
                        ContextSectionDetail(
                            id = "mastery",
                            title = screenContext.featureLabel,
                            summary = screenContext.itemTitle,
                            included = true,
                            payloadExcerpt = summary
                        )
                    )
                } else {
                    excluded.add(screenContext.featureLabel)
                    details.add(ContextSectionDetail("mastery", screenContext.featureLabel, tr(language, "Omitted by privacy toggle", "Escluso dalla privacy"), false))
                }
            }
        }

        // Progress & Mastery
        if (permissions.includeProgress) {
            val weak = mastery.filter { it.score < 0.7f && it.attemptsCount >= 2 }.take(4)
            val excerpt = buildString {
                appendLine("Lessons completed: $completedLessonsCount / $totalLessonsCount")
                if (weak.isNotEmpty()) appendLine("Focus areas: ${weak.joinToString { "${it.label} (${(it.score * 100).toInt()}%)" }}")
            }.trim()
            included.add(tr(language, "Progress & mastery", "Avanzamento e padronanza"))
            sb.appendLine()
            sb.appendLine("PROGRESS SUMMARY:")
            sb.appendLine("- Official lessons completed: $completedLessonsCount / $totalLessonsCount")
            if (weak.isNotEmpty()) {
                sb.appendLine("- Topics needing practice: ${weak.joinToString { "${it.label} (${(it.score * 100).toInt()}%)" }}")
            }
            details.add(
                ContextSectionDetail(
                    id = "progress",
                    title = tr(language, "Progress & mastery", "Avanzamento e padronanza"),
                    summary = "$completedLessonsCount / $totalLessonsCount ${tr(language, "lessons", "lezioni")}",
                    included = true,
                    payloadExcerpt = excerpt
                )
            )
        } else {
            excluded.add(tr(language, "Progress & mastery", "Avanzamento e padronanza"))
            details.add(
                ContextSectionDetail(
                    id = "progress",
                    title = tr(language, "Progress & mastery", "Avanzamento e padronanza"),
                    summary = tr(language, "Disabled in AI Privacy", "Disattivato in Privacy IA"),
                    included = false
                )
            )
        }

        // Local retrieval (only when user query matches local glossary/lessons and lesson context allowed)
        if (permissions.includeLessonContext && userQuery.length >= 2) {
            val hits = localRetrieve(userQuery, language)
            if (hits.isNotEmpty()) {
                included.add(trFmt(language, "Local references ({0})", "Riferimenti locali ({0})", hits.size))
                sb.appendLine()
                sb.appendLine("RELEVANT ML FORGE REFERENCES:")
                hits.forEach { sb.appendLine("- $it") }
                details.add(
                    ContextSectionDetail(
                        id = "retrieval",
                        title = tr(language, "Matched local references", "Riferimenti locali"),
                        summary = "${hits.size} ${tr(language, "matches", "risultati")}",
                        included = true,
                        payloadExcerpt = hits.joinToString("\n")
                    )
                )
            }
        }

        // Conversation history status note
        if (permissions.includeHistory) {
            included.add(tr(language, "Recent chat history", "Cronologia recente"))
            details.add(
                ContextSectionDetail(
                    id = "history",
                    title = tr(language, "Recent chat history", "Cronologia recente"),
                    summary = trFmt(language, "Up to {0} turns", "Fino a {0} messaggi", MAX_HISTORY_TURNS),
                    included = true
                )
            )
        } else {
            excluded.add(tr(language, "Recent chat history", "Cronologia recente"))
            details.add(
                ContextSectionDetail(
                    id = "history",
                    title = tr(language, "Recent chat history", "Cronologia recente"),
                    summary = tr(language, "Only current message sent", "Solo il messaggio corrente"),
                    included = false
                )
            )
        }

        val prompt = sb.toString().trim()
        return ContextPreview(
            includedSections = included,
            excludedSections = excluded,
            systemPrompt = prompt,
            approxChars = prompt.length,
            sectionDetails = details
        )
    }

    /** Trim history cleanly to stay inside token budgets. */
    fun trimHistory(turns: List<AIChatTurn>, includeHistory: Boolean): List<AIChatTurn> {
        if (turns.isEmpty()) return emptyList()
        if (!includeHistory) return listOf(turns.last())
        val recent = turns.takeLast(MAX_HISTORY_TURNS)
        val out = mutableListOf<AIChatTurn>()
        var total = 0
        for (t in recent.reversed()) {
            val cost = t.text.length + if (t.images.isNotEmpty()) 500 else 0
            if (out.isNotEmpty() && total + cost > MAX_HISTORY_CHARS) break
            out.add(t)
            total += cost
        }
        return out.reversed()
    }

    /** Lightweight offline keyword lookup over official lessons & glossary. */
    fun localRetrieve(query: String, language: AppLanguage): List<String> {
        val minLen = if (language == AppLanguage.ZH || language == AppLanguage.JA) 1 else 3
        val tokens = query.lowercase()
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length >= minLen }
            .toSet()
        if (tokens.isEmpty()) return emptyList()

        val lessonHits = allLessons.mapNotNull { lesson ->
            val title = lesson.title.get(language)
            val hay = (title + " " + lesson.summary.get(language)).lowercase()
            val score = tokens.count { hay.contains(it) }
            if (score > 0) score to "Lesson \"$title\": ${lesson.summary.get(language).take(110)}" else null
        }.sortedByDescending { it.first }.take(2).map { it.second }

        val glossaryHits = allGlossaryTerms.mapNotNull { term ->
            val name = term.term.get(language)
            val hay = (name + " " + term.shortDef.get(language)).lowercase()
            val score = tokens.count { hay.contains(it) }
            if (score > 0) score to "Glossary \"$name\": ${term.shortDef.get(language).take(100)}" else null
        }.sortedByDescending { it.first }.take(2).map { it.second }

        return (lessonHits + glossaryHits).take(3)
    }

    fun suggestedPrompts(ctx: ActiveScreenContext, lang: AppLanguage): List<String> = when (ctx) {
        is ActiveScreenContext.LessonContext -> listOf(
            trFmt(lang, "Explain \"{0}\" simply", "Spiega \"{0}\" in parole semplici", ctx.title),
            tr(lang, "Break down every symbol in the formula", "Mostrami ogni simbolo della formula"),
            tr(lang, "Give me another example with small numbers", "Fammi un altro esempio con numeri piccoli"),
            tr(lang, "Connect this lesson to machine learning", "Come si collega al machine learning?"),
            tr(lang, "Generate 2 practice problems on this", "Crea 2 esercizi su questa lezione")
        )
        is ActiveScreenContext.LabContext -> listOf(
            trFmt(lang, "Explain what I'm seeing in {0}", "Cosa sto osservando in {0}?", ctx.title),
            tr(lang, "Why do the outputs change this way?", "Perché cambiando i parametri succede questo?"),
            tr(lang, "What experiment should I try next?", "Che esperimento dovrei provare adesso?"),
            tr(lang, "Connect this visualization to its equation", "Collega questo grafico alla formula")
        )
        is ActiveScreenContext.ExerciseContext -> listOf(
            tr(lang, "Give me a small hint without spoiling it", "Dammi un piccolo suggerimento senza la soluzione"),
            tr(lang, "Find the mistake in my reasoning", "Trova l'errore nel mio ragionamento"),
            tr(lang, "Walk through this step by step", "Mostrami la soluzione passo passo"),
            if (ctx.isCodingWorkbook) tr(lang, "Review my NumPy approach", "Revisiona la logica NumPy della mia risposta")
            else tr(lang, "Give me a similar practice problem", "Genera un esercizio simile")
        )
        is ActiveScreenContext.GlossaryContext -> listOf(
            trFmt(lang, "Explain \"{0}\" with an analogy", "Spiega \"{0}\" con un'analogia", ctx.term),
            trFmt(lang, "Show a small numerical example of \"{0}\"", "Mostrami un esempio numerico di \"{0}\"", ctx.term),
            trFmt(lang, "Where does \"{0}\" appear in neural networks?", "Dove compare \"{0}\" nelle reti neurali?", ctx.term)
        )
        is ActiveScreenContext.MasteryContext -> listOf(
            trFmt(lang, "Give me a small nudge on \"{0}\"", "Dammi un suggerimento su \"{0}\"", ctx.itemTitle),
            tr(lang, "Check my reasoning for hidden misconceptions", "Controlla se nel mio ragionamento ci sono errori"),
            tr(lang, "Walk through the underlying intuition step by step", "Spiega l'intuizione alla base passo dopo passo")
        )
        ActiveScreenContext.General -> listOf(
            tr(lang, "Explain dot products with a concrete example", "Spiegami il prodotto scalare con un esempio"),
            tr(lang, "What is a gradient and why do we descend it?", "Cos'è un gradiente e perché scendiamo?"),
            tr(lang, "How is a matrix a linear transformation?", "Differenza tra matrice e trasformazione lineare"),
            tr(lang, "Help me plan what to study next", "Creiamo un piano di studio personalizzato")
        )
    }

    fun personalizationSnippet(profile: LearningProfile): String = buildString {
        appendLine("LEARNER PROFILE:")
        if (profile.displayName.isNotBlank()) appendLine("- Name: ${profile.displayName}")
        appendLine("- Math background: ${profile.mathBackground}")
        appendLine("- Linear algebra: ${profile.linearAlgebraLevel}")
        appendLine("- Calculus: ${profile.calculusLevel}")
        appendLine("- Statistics: ${profile.statsLevel}")
        appendLine("- Python/NumPy: ${profile.pythonLevel}")
        appendLine("- Goal: ${profile.mlGoals}")
        appendLine("- Preferred style: ${profile.preferredStyle}")
        if (profile.struggleTopics.isNotBlank()) appendLine("- Needs extra care on: ${profile.struggleTopics}")
        if (profile.strongestTopics.isNotBlank()) appendLine("- Strongest areas: ${profile.strongestTopics}")
    }.trim()
}
