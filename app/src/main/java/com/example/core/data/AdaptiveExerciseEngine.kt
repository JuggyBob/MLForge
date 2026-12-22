package com.example.core.data

import com.example.core.persistence.ConceptMasteryEntity
import com.example.core.persistence.ExerciseAttemptEntity
import com.example.core.persistence.ExerciseAttemptLogEntity

enum class AdaptiveRecommendationReason {
    RECENT_MISTAKE,
    WEAK_CONCEPT,
    DIFFICULTY_STEP_UP,
    UNSEEN_CORE,
    MASTERY_CHECK
}

data class AdaptiveRecommendation(
    val exercise: RichExercise,
    val reason: AdaptiveRecommendationReason,
    val topicLabel: String,
    val priorityScore: Double
)

data class ConceptDiagnostic(
    val topicId: String,
    val label: String,
    val score: Float,
    val attempts: Int,
    val correct: Int,
    val recentMistakes: Int,
    val avgHintsUsed: Float,
    val recommendedDifficulty: Difficulty,
    val level: String
)

/**
 * Genuine local adaptive exercise engine driven by persisted attempt logs & concept mastery.
 * Never treats unanswered concepts as wrong, and never marks a concept mastered from 1 lucky answer.
 */
object AdaptiveExerciseEngine {

    fun difficultyRank(d: Difficulty): Int = when (d) {
        Difficulty.BEGINNER -> 0
        Difficulty.INTERMEDIATE -> 1
        Difficulty.ADVANCED -> 2
    }

    fun recommendDifficulty(
        attempts: Int,
        accuracy: Float,
        avgHintsUsed: Float,
        fallback: Difficulty = Difficulty.BEGINNER
    ): Difficulty {
        if (attempts < 2) return fallback
        return when {
            accuracy >= 0.85f && avgHintsUsed <= 0.6f && attempts >= 3 -> Difficulty.ADVANCED
            accuracy >= 0.68f && avgHintsUsed <= 1.2f -> Difficulty.INTERMEDIATE
            accuracy < 0.50f -> Difficulty.BEGINNER
            else -> fallback
        }
    }

    fun computeDiagnostics(
        mastery: List<ConceptMasteryEntity>,
        logs: List<ExerciseAttemptLogEntity>
    ): List<ConceptDiagnostic> {
        val groupedLogs = logs.groupBy { it.topicId }
        val allTopics = (mastery.map { it.topicId } + groupedLogs.keys).distinct()
        return allTopics.mapNotNull { topicId ->
            val m = mastery.firstOrNull { it.topicId == topicId }
            val topicLogs = groupedLogs[topicId].orEmpty().sortedByDescending { it.timestamp }
            val attempts = maxOf(m?.attemptsCount ?: 0, topicLogs.size)
            if (attempts == 0) return@mapNotNull null

            val correct = if (topicLogs.isNotEmpty()) topicLogs.count { it.correct } else (m?.correctCount ?: 0)
            val recentWindow = topicLogs.take(5)
            val recentCorrect = recentWindow.count { it.correct }
            val recentMistakes = recentWindow.count { !it.correct }
            val weightedAccuracy = if (recentWindow.isNotEmpty()) {
                val overallAcc = correct.toFloat() / attempts.coerceAtLeast(1)
                val recentAcc = recentCorrect.toFloat() / recentWindow.size
                (recentAcc * 0.65f + overallAcc * 0.35f).coerceIn(0f, 1f)
            } else {
                (m?.score ?: 0f).coerceIn(0f, 1f)
            }
            val avgHints = if (topicLogs.isNotEmpty()) {
                topicLogs.map { it.hintsUsed }.average().toFloat()
            } else 0f

            // Confidence damping prevents 1 lucky answer from looking "MASTERED"
            val confidence = (attempts.toFloat() / 4f).coerceIn(0.25f, 1f)
            val effectiveScore = (weightedAccuracy * confidence + (1f - confidence) * 0.5f).coerceIn(0f, 1f)
            val level = when {
                attempts < 2 -> "LEARNING"
                weightedAccuracy >= 0.85f && attempts >= 4 && avgHints <= 0.7f -> "MASTERED"
                weightedAccuracy >= 0.70f && attempts >= 3 -> "COMFORTABLE"
                else -> "PRACTICING"
            }
            val recDiff = recommendDifficulty(attempts, weightedAccuracy, avgHints)
            ConceptDiagnostic(
                topicId = topicId,
                label = m?.label ?: topicId.replace('_', ' ').replaceFirstChar { it.uppercase() },
                score = effectiveScore,
                attempts = attempts,
                correct = correct,
                recentMistakes = recentMistakes,
                avgHintsUsed = avgHints,
                recommendedDifficulty = recDiff,
                level = level
            )
        }.sortedBy { it.score }
    }

    fun buildAdaptiveSession(
        bank: List<RichExercise>,
        attempts: List<ExerciseAttemptEntity>,
        logs: List<ExerciseAttemptLogEntity>,
        mastery: List<ConceptMasteryEntity>,
        targetCount: Int,
        defaultDifficulty: Difficulty = Difficulty.BEGINNER,
        preferredCategory: ExerciseCategory? = null
    ): List<AdaptiveRecommendation> {
        if (bank.isEmpty()) return emptyList()
        val pool = if (preferredCategory != null) {
            bank.filter { it.category == preferredCategory }.ifEmpty { bank }
        } else bank

        val attemptMap = attempts.associateBy { it.exerciseId }
        val diagnostics = computeDiagnostics(mastery, logs).associateBy { it.topicId }
        val now = System.currentTimeMillis()
        val scored = pool.map { ex ->
            val topicId = ex.lessonId ?: ex.subject.en
            val topicLabel = ex.subject.en
            val att = attemptMap[ex.id]
            val diag = diagnostics[topicId]

            val lastAttemptAgeHours = if (att != null) ((now - att.updatedAt).coerceAtLeast(0L)) / 3_600_000.0 else 999.0
            val reason: AdaptiveRecommendationReason
            var score = 0.0

            when {
                att != null && !att.lastCorrect && att.attempts > 0 -> {
                    reason = AdaptiveRecommendationReason.RECENT_MISTAKE
                    score = 100.0 + minOf(att.attempts * 4.0, 20.0) + minOf(lastAttemptAgeHours, 24.0) * 0.4
                }
                diag != null && diag.score < 0.65f && att == null -> {
                    reason = AdaptiveRecommendationReason.WEAK_CONCEPT
                    score = 82.0 + (1.0 - diag.score) * 20.0
                }
                diag != null && diag.score >= 0.72f && att == null && difficultyRank(ex.difficulty) >= difficultyRank(diag.recommendedDifficulty) -> {
                    reason = AdaptiveRecommendationReason.DIFFICULTY_STEP_UP
                    score = 70.0 + difficultyRank(ex.difficulty) * 6.0
                }
                att == null -> {
                    reason = AdaptiveRecommendationReason.UNSEEN_CORE
                    val diffDelta = kotlin.math.abs(difficultyRank(ex.difficulty) - difficultyRank(defaultDifficulty))
                    score = 62.0 - diffDelta * 10.0
                }
                else -> {
                    reason = AdaptiveRecommendationReason.MASTERY_CHECK
                    score = 25.0 + minOf(lastAttemptAgeHours, 168.0) * 0.25
                }
            }

            if (ex.isAiGenerated) score += 2.0
            AdaptiveRecommendation(ex, reason, topicLabel, score)
        }.sortedByDescending { it.priorityScore }

        // Ensure topic diversity so one topic doesn't dominate a session unless bank is tiny
        val picked = mutableListOf<AdaptiveRecommendation>()
        val topicCounts = mutableMapOf<String, Int>()
        val maxPerTopic = (targetCount / 2).coerceAtLeast(2)
        for (item in scored) {
            if (picked.size >= targetCount) break
            val t = item.exercise.subject.en
            if ((topicCounts[t] ?: 0) < maxPerTopic) {
                picked.add(item)
                topicCounts[t] = (topicCounts[t] ?: 0) + 1
            }
        }
        if (picked.size < targetCount) {
            for (item in scored) {
                if (picked.size >= targetCount) break
                if (picked.none { it.exercise.id == item.exercise.id }) {
                    picked.add(item)
                }
            }
        }
        return picked
    }
}
