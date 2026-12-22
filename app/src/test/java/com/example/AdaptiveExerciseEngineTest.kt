package com.example

import com.example.core.data.AdaptiveExerciseEngine
import com.example.core.data.AdaptiveRecommendationReason
import com.example.core.data.Difficulty
import com.example.core.data.allRichExercises
import com.example.core.persistence.ConceptMasteryEntity
import com.example.core.persistence.ExerciseAttemptEntity
import com.example.core.persistence.ExerciseAttemptLogEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveExerciseEngineTest {

    @Test
    fun `confidence damping prevents single lucky answer from marking mastered`() {
        val log = ExerciseAttemptLogEntity(
            exerciseId = "ex1",
            topicId = "topic_vectors",
            difficulty = "BEGINNER",
            correct = true,
            hintsUsed = 0
        )
        val diag = AdaptiveExerciseEngine.computeDiagnostics(emptyList(), listOf(log))
        assertEquals(1, diag.size)
        assertTrue("Single answer should NOT be MASTERED", diag[0].level != "MASTERED")
        assertTrue("Score should be damped below 0.85", diag[0].score < 0.85f)
    }

    @Test
    fun `repeated mistakes lower score and promote retry priority`() {
        val bank = allRichExercises(emptyList())
        val target = bank.first()
        val now = System.currentTimeMillis()
        val attempts = listOf(
            ExerciseAttemptEntity(
                exerciseId = target.id,
                attempts = 3,
                solved = false,
                lastCorrect = false,
                updatedAt = now - 3600_000L
            )
        )
        val logs = (1..3).map {
            ExerciseAttemptLogEntity(
                exerciseId = target.id,
                topicId = target.lessonId ?: target.subject.en,
                difficulty = target.difficulty.name,
                correct = false,
                hintsUsed = 2,
                timestamp = now - it * 60_000L
            )
        }
        val session = AdaptiveExerciseEngine.buildAdaptiveSession(
            bank = bank,
            attempts = attempts,
            logs = logs,
            mastery = emptyList(),
            targetCount = 6,
            defaultDifficulty = Difficulty.BEGINNER
        )
        assertEquals(6, session.size)
        assertEquals(target.id, session.first().exercise.id)
        assertEquals(AdaptiveRecommendationReason.RECENT_MISTAKE, session.first().reason)
    }

    @Test
    fun `consistent high accuracy recommends difficulty step up`() {
        val rec = AdaptiveExerciseEngine.recommendDifficulty(
            attempts = 5,
            accuracy = 0.92f,
            avgHintsUsed = 0.2f,
            fallback = Difficulty.BEGINNER
        )
        assertEquals(Difficulty.ADVANCED, rec)

        val struggling = AdaptiveExerciseEngine.recommendDifficulty(
            attempts = 4,
            accuracy = 0.30f,
            avgHintsUsed = 2.0f,
            fallback = Difficulty.INTERMEDIATE
        )
        assertEquals(Difficulty.BEGINNER, struggling)
    }

    @Test
    fun `session respects topic diversity and handles empty attempts gracefully`() {
        val bank = allRichExercises(emptyList())
        val mastery = listOf(
            ConceptMasteryEntity(topicId = "weak_topic", label = "Weak", level = "PRACTICING", score = 0.3f, attemptsCount = 4, correctCount = 1)
        )
        val session = AdaptiveExerciseEngine.buildAdaptiveSession(
            bank = bank,
            attempts = emptyList(),
            logs = emptyList(),
            mastery = mastery,
            targetCount = 8,
            defaultDifficulty = Difficulty.BEGINNER
        )
        assertEquals(8, session.size)
        assertEquals(8, session.map { it.exercise.id }.distinct().size)
        assertTrue("Expected at least 2 distinct subjects in session", session.map { it.exercise.subject.en }.distinct().size >= 2)
    }
}
