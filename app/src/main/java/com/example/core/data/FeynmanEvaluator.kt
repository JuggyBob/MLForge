package com.example.core.data

import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt

enum class FeynmanEvaluationBand(val scoreValue: Int, val labelEn: String, val labelIt: String) {
    INCOMPLETE(1, "Needs More Substance", "Da Approfondire"),
    PARTIAL(2, "Partially Explained", "Spiegazione Parziale"),
    SOLID(3, "Clear & Accurate", "Chiara e Accurata")
}

data class FeynmanEvalResult(
    val band: FeynmanEvaluationBand,
    val metCheckpoints: List<ConceptualCheckpoint>,
    val missingCheckpoints: List<ConceptualCheckpoint>,
    val detectedMisconceptions: List<String>,
    val feedbackSummary: String,
    val substanceRejectedReason: String? = null
) {
    val checkpointsMetCount: Int get() = metCheckpoints.size
    val totalCheckpoints: Int get() = metCheckpoints.size + missingCheckpoints.size
}

/**
 * Conservative, transparent offline evaluator for Explain-It-Back (Feynman Mode).
 * Checks conceptual groups + common misconception triggers + minimum explanatory substance,
 * refusing to rubber-stamp keyword dumps or 2-word answers.
 */
object FeynmanEvaluator {

    private val stopWords = setOf(
        "the", "and", "for", "with", "that", "this", "because", "when", "into", "from", "are", "you", "your",
        "il", "lo", "la", "i", "gli", "le", "che", "per", "con", "una", "uno", "come", "sono", "del", "della"
    )

    fun evaluateOffline(
        prompt: FeynmanPrompt,
        userText: String,
        language: AppLanguage = AppLanguage.EN
    ): FeynmanEvalResult {
        val raw = userText.trim()
        val normalized = normalize(raw)
        val tokens = normalized.split(Regex("\\s+")).filter { it.length >= 2 }
        val meaningfulTokens = tokens.filterNot { it in stopWords }

        // Substance gate: prevent shallow 3-word guesses or bare keyword lists
        if (meaningfulTokens.size < 8) {
            return FeynmanEvalResult(
                band = FeynmanEvaluationBand.INCOMPLETE,
                metCheckpoints = emptyList(),
                missingCheckpoints = prompt.checkpoints,
                detectedMisconceptions = emptyList(),
                feedbackSummary = tr(
                    language,
                    "Write 2–3 complete sentences explaining both the 'why' and 'how' (at least ~8–12 meaningful words).",
                    "Scrivi 2–3 frasi complete spiegando il 'perché' e il 'come' (almeno ~8–12 parole significative)."
                ),
                substanceRejectedReason = "TOO_SHORT"
            )
        }

        // Detect obvious non-sentence keyword stuffing (lots of commas / zero verbs/connectors & high repetition)
        val uniqueRatio = meaningfulTokens.toSet().size.toFloat() / meaningfulTokens.size.coerceAtLeast(1)
        if (uniqueRatio < 0.35f) {
            return FeynmanEvalResult(
                band = FeynmanEvaluationBand.INCOMPLETE,
                metCheckpoints = emptyList(),
                missingCheckpoints = prompt.checkpoints,
                detectedMisconceptions = emptyList(),
                feedbackSummary = tr(
                    language,
                    "Your response repeats the same words without building an explanation. Try explaining it cleanly as if teaching a peer.",
                    "La risposta ripete le stesse parole senza spiegare il concetto. Prova a spiegarlo come a un compagno di studi."
                ),
                substanceRejectedReason = "REPETITIVE"
            )
        }

        val met = mutableListOf<ConceptualCheckpoint>()
        val missing = mutableListOf<ConceptualCheckpoint>()

        for (cp in prompt.checkpoints) {
            val allGroupsSatisfied = cp.requiredConceptGroups.all { synonymGroup ->
                synonymGroup.any { stem -> normalized.contains(normalize(stem)) }
            }
            if (allGroupsSatisfied) {
                met += cp
            } else {
                missing += cp
            }
        }

        val misconceptions = prompt.misconceptionTriggers.mapNotNull { rule ->
            val hit = rule.patternKeywords.any { kw -> normalized.contains(normalize(kw)) }
            if (hit) rule.warning.get(language) else null
        }

        val ratio = if (prompt.checkpoints.isEmpty()) 1f else met.size.toFloat() / prompt.checkpoints.size
        val band = when {
            misconceptions.isNotEmpty() && ratio < 1f -> FeynmanEvaluationBand.PARTIAL
            ratio >= 0.99f && misconceptions.isEmpty() -> FeynmanEvaluationBand.SOLID
            ratio >= 0.50f -> FeynmanEvaluationBand.PARTIAL
            else -> FeynmanEvaluationBand.INCOMPLETE
        }

        val summary = when (band) {
            FeynmanEvaluationBand.SOLID -> trFmt(
                language,
                "Strong explanation! You covered all {0}/{1} core ideas clearly in your own words.",
                "Ottima spiegazione! Hai coperto tutti i {0}/{1} concetti chiave con chiarezza.",
                met.size,
                prompt.checkpoints.size
            )
            FeynmanEvaluationBand.PARTIAL -> trFmt(
                language,
                "Good start ({0}/{1} checkpoints covered). Expand on the missing piece(s) highlighted below.",
                "Buon inizio ({0}/{1} punti coperti). Approfondisci gli aspetti mancanti indicati sotto.",
                met.size,
                prompt.checkpoints.size
            )
            FeynmanEvaluationBand.INCOMPLETE -> trFmt(
                language,
                "Only {0}/{1} core ideas detected so far. Check the missing concepts and hint, then try revising!",
                "Solo {0}/{1} concetti chiave rilevati finora. Controlla i punti mancanti e riprova!",
                met.size,
                prompt.checkpoints.size
            )
        }

        return FeynmanEvalResult(
            band = band,
            metCheckpoints = met,
            missingCheckpoints = missing,
            detectedMisconceptions = misconceptions,
            feedbackSummary = summary
        )
    }

    private fun normalize(s: String): String =
        s.lowercase()
            .replace("à", "a")
            .replace("è", "e")
            .replace("é", "e")
            .replace("ì", "i")
            .replace("ò", "o")
            .replace("ù", "u")
            .replace(Regex("[^a-z0-9\\s\\-_]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
