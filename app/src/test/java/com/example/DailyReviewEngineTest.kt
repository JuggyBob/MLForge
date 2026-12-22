package com.example

import com.example.core.data.DailyReviewAvailability
import com.example.core.data.DailyReviewEngine
import com.example.core.data.DailyReviewItem
import com.example.core.data.DailyReviewItemType
import com.example.core.data.allLessons
import com.example.core.data.curatedRichExercises
import com.example.core.data.richFlashcardsCatalog
import com.example.core.localization.LText
import com.example.core.persistence.ConceptReinforcementEntity
import com.example.core.persistence.DailyReviewStateEntity
import com.example.core.persistence.ExerciseAttemptEntity
import com.example.core.persistence.FlashcardReviewEntity
import com.example.core.persistence.LessonProgressEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyReviewEngineTest {

    @Test
    fun `empty learning history returns honest NO_HISTORY_YET state`() {
        val plan = DailyReviewEngine.buildPlan(
            nowMs = 1_700_000_000_000L,
            lessonProgress = emptyList(),
            flashcardReviews = emptyList(),
            conceptReinforcements = emptyList(),
            exerciseAttempts = emptyList(),
            conceptMastery = emptyList(),
            numPyProgress = emptyList(),
            derivationProgress = emptyList(),
            shapeDrillProgress = emptyList(),
            feynmanAttempts = emptyList(),
            savedState = null
        )
        assertEquals(DailyReviewAvailability.NO_HISTORY_YET, plan.availability)
        assertTrue(plan.items.isEmpty())
    }

    @Test
    fun `decaying completed lessons, due flashcards, and wrong exercises form balanced daily queue`() {
        val now = 1_700_000_000_000L
        val lessons = allLessons.take(3)
        val completed = lessons.map {
            LessonProgressEntity(lessonId = it.id, completed = true, checkPassed = true, lastVisitedAt = now - 5L * DailyReviewEngine.DAY_MS, completedAt = now - 5L * DailyReviewEngine.DAY_MS)
        }
        val overdueCards = richFlashcardsCatalog.take(6).map {
            FlashcardReviewEntity(cardId = it.id, box = 1, nextReviewAt = now - DailyReviewEngine.DAY_MS)
        }
        val wrongEx = curatedRichExercises.first()
        val plan = DailyReviewEngine.buildPlan(
            nowMs = now,
            targetCount = 8,
            lessonProgress = completed,
            flashcardReviews = overdueCards,
            conceptReinforcements = listOf(ConceptReinforcementEntity(lessonId = lessons.first().id, stageDay = 3, nextDueAt = now - 1000L)),
            exerciseAttempts = listOf(ExerciseAttemptEntity(exerciseId = wrongEx.id, solved = false, attempts = 1, lastCorrect = false, updatedAt = now - 1000L)),
            conceptMastery = emptyList(),
            numPyProgress = emptyList(),
            derivationProgress = emptyList(),
            shapeDrillProgress = emptyList(),
            feynmanAttempts = emptyList(),
            savedState = null
        )

        assertEquals(DailyReviewAvailability.DUE_NOW, plan.availability)
        assertTrue(plan.items.isNotEmpty())
        val cardCount = plan.items.count { it.type == DailyReviewItemType.FLASHCARD }
        assertTrue("Flashcards ($cardCount) should be capped <= 50% of mixed session (${plan.items.size})", cardCount <= plan.items.size / 2)
        assertTrue("Should surface concept check for decaying lessons", plan.items.any { it.type == DailyReviewItemType.CONCEPT_CHECK })
        assertTrue("Should surface exercise check", plan.items.any { it.type == DailyReviewItemType.EXERCISE })
    }

    @Test
    fun `rotating lesson concept questions handle variants and serialize round-trip cleanly`() {
        val sampleLesson = allLessons.first { it.objectives.isNotEmpty() }
        val q0 = DailyReviewEngine.buildLessonConceptQuestion(sampleLesson, 0)
        val q1 = DailyReviewEngine.buildLessonConceptQuestion(sampleLesson, 1)
        val q2 = DailyReviewEngine.buildLessonConceptQuestion(sampleLesson, 2)
        assertTrue(q0.options.size >= 3)
        assertEquals(3, q1.options.size)
        assertEquals(3, q2.options.size)
        assertNotEquals("Variant 0 and Variant 1 prompts should rotate", q0.prompt.en, q1.prompt.en)

        // Ensure lessons with nullable check also produce valid questions
        for (l in allLessons) {
            val q = DailyReviewEngine.buildLessonConceptQuestion(l, 1)
            assertTrue("Lesson ${l.id} question invalid", q.correctIndex in q.options.indices)
        }

        val sampleItems = listOf(
            DailyReviewItem("cr_l1", DailyReviewItemType.CONCEPT_CHECK, "m1", sampleLesson.id, LText("Title", "Titolo"), LText("Reason", "Motivo"), 95.0, variantIndex = 2),
            DailyReviewItem("ts_01", DailyReviewItemType.SHAPE_DRILL, "tensors", "ts01", LText("Reshape", "Reshape"), LText("Shape", "Shape"), 70.0)
        )
        val serialized = DailyReviewEngine.serializeItems(sampleItems)
        val restored = DailyReviewEngine.deserializeItems(serialized)
        assertEquals(2, restored.size)
        assertEquals(DailyReviewItemType.CONCEPT_CHECK, restored[0].type)
        assertEquals(2, restored[0].variantIndex)

        val dateKey = DailyReviewEngine.todayDateKey(1_700_000_000_000L)
        val resumed = DailyReviewEngine.buildPlan(
            nowMs = 1_700_000_000_000L,
            lessonProgress = emptyList(),
            flashcardReviews = emptyList(),
            conceptReinforcements = emptyList(),
            exerciseAttempts = emptyList(),
            conceptMastery = emptyList(),
            numPyProgress = emptyList(),
            derivationProgress = emptyList(),
            shapeDrillProgress = emptyList(),
            feynmanAttempts = emptyList(),
            savedState = DailyReviewStateEntity(
                stateId = "today",
                dateKey = dateKey,
                queueJson = serialized,
                completedIdsJson = "[0]",
                correctIdsJson = "1",
                currentIndex = 1,
                completedAt = 0L
            )
        )
        assertEquals(DailyReviewAvailability.IN_PROGRESS, resumed.availability)
        assertEquals(1, resumed.currentIndex)
    }
}
