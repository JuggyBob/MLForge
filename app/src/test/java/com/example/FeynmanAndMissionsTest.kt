package com.example

import com.example.core.data.DiagnosticMissionsEngine
import com.example.core.data.FeynmanCatalog
import com.example.core.data.FeynmanEvaluationBand
import com.example.core.data.FeynmanEvaluator
import com.example.core.data.allLessons
import com.example.core.localization.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeynmanAndMissionsTest {

    @Test
    fun `feynman evaluator rejects shallow answers and flags explicit misconceptions`() {
        val prompt = FeynmanCatalog.allPrompts.first { it.id == "fy01" }

        // 1. Too short / keyword dump fails substance gate
        val shallow = FeynmanEvaluator.evaluateOffline(prompt, "gradient descent learning rate", AppLanguage.EN)
        assertEquals(FeynmanEvaluationBand.INCOMPLETE, shallow.band)
        assertEquals("TOO_SHORT", shallow.substanceRejectedReason)

        // 2. Repetitive spam fails uniqueRatio gate
        val spam = FeynmanEvaluator.evaluateOffline(
            prompt,
            "gradient descent gradient descent gradient descent gradient descent gradient descent",
            AppLanguage.EN
        )
        assertEquals(FeynmanEvaluationBand.INCOMPLETE, spam.band)
        assertEquals("REPETITIVE", spam.substanceRejectedReason)

        // 3. Explicit misconception ("gradient points downhill") triggers warning & blocks SOLID
        val misconceived = FeynmanEvaluator.evaluateOffline(
            prompt,
            "We subtract it because the gradient points downhill toward minimizing error, and huge eta step overshoots.",
            AppLanguage.EN
        )
        assertTrue(misconceived.detectedMisconceptions.isNotEmpty())
        assertFalse(misconceived.band == FeynmanEvaluationBand.SOLID)

        // 4. Genuine accurate 2-sentence explanation reaches SOLID
        val solid = FeynmanEvaluator.evaluateOffline(
            prompt,
            "The gradient points uphill in the direction of steepest ascent, so subtracting it moves opposite and downhill to minimize loss. If learning rate eta is huge, steps overshoot and bounce past the minimum.",
            AppLanguage.EN
        )
        assertEquals(FeynmanEvaluationBand.SOLID, solid.band)
        assertEquals(prompt.checkpoints.size, solid.checkpointsMetCount)
        assertTrue(solid.detectedMisconceptions.isEmpty())
    }

    @Test
    fun `feynman catalog and misconception traps cover curriculum cleanly`() {
        assertEquals(12, FeynmanCatalog.allPrompts.size)
        assertEquals(14, FeynmanCatalog.allMisconceptions.size)
        val lessonIds = allLessons.map { it.id }.toSet()

        for (p in FeynmanCatalog.allPrompts) {
            assertTrue("${p.id} missing checkpoints", p.checkpoints.size >= 2)
            assertTrue("${p.id} unknown lesson ${p.relatedLessonId}", p.relatedLessonId in lessonIds)
            assertTrue("${p.id} modelExplanation blank", p.modelExplanation.en.isNotBlank())
        }
        for (m in FeynmanCatalog.allMisconceptions) {
            assertTrue("${m.id} invalid correctIndex", m.correctIndex in m.options.indices)
            assertTrue("${m.id} missing counterExample", m.counterExample.en.isNotBlank())
            assertTrue("${m.id} unknown lesson ${m.relatedLessonId}", m.relatedLessonId in lessonIds)
        }
    }

    @Test
    fun `diagnostic missions catalog and scoring engine handle probes fixes and trade-offs accurately`() {
        val missions = DiagnosticMissionsEngine.allMissions
        assertEquals(11, missions.size)
        assertEquals(11, missions.map { it.id }.distinct().size)
        val lessonIds = allLessons.map { it.id }.toSet()

        for (m in missions) {
            assertNotNull(DiagnosticMissionsEngine.byId(m.id))
            assertTrue("${m.id} unknown lesson ${m.relatedLessonId}", m.relatedLessonId in lessonIds)
            assertTrue("${m.id} must have >=1 valid fix", m.interventions.any { it.isValidFix && it.isOptimal })
            assertTrue("${m.id} must have >=1 invalid distractor", m.interventions.any { !it.isValidFix })
            assertTrue("${m.id} invalid rootCauseIndex", m.correctRootCauseIndex in m.rootCauseOptions.indices)

            val bestFix = m.interventions.first { it.isOptimal }
            val badFix = m.interventions.first { !it.isValidFix }
            val highScore = DiagnosticMissionsEngine.computeMissionScore(
                mission = m,
                probesRun = m.probes.count { it.isInformative },
                informativeProbesRun = m.probes.count { it.isInformative },
                selectedIntervention = bestFix,
                rootCauseCorrect = true
            )
            val lowScore = DiagnosticMissionsEngine.computeMissionScore(
                mission = m,
                probesRun = 0,
                informativeProbesRun = 0,
                selectedIntervention = badFix,
                rootCauseCorrect = false
            )
            assertTrue("${m.id} optimal path ($highScore) must score >= 85 and beat invalid fix ($lowScore)", highScore >= 85 && highScore > lowScore)
        }
    }
}
