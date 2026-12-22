package com.example

import com.example.core.data.DerivationCatalog
import com.example.core.data.ShapeDrillTier
import com.example.core.data.TensorShapeDrillsCatalog
import com.example.core.data.allLessons
import com.example.core.numpy.NumPyCategory
import com.example.core.numpy.NumPyRuntime
import com.example.core.numpy.allNumPyExercises
import com.example.core.numpy.numPyBugHunts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NumPyBugHuntsAndShapesTest {

    @Test
    fun `bug hunt catalog contains 14 realistic bugs where starter fails and solution passes evaluateSync`() {
        assertEquals(14, numPyBugHunts.size)
        assertEquals(66, allNumPyExercises.size)
        assertTrue(numPyBugHunts.all { it.isBugHunt && it.category == NumPyCategory.BUG_HUNT })
        assertTrue(numPyBugHunts.all { !it.bugSymptom.isNullOrBlank() && !it.expectedBehavior.isNullOrBlank() })

        for (bh in numPyBugHunts) {
            val brokenEval = NumPyRuntime.evaluateSync(bh.starterCode, bh.testCases)
            assertFalse("Bug Hunt ${bh.id} starterCode unexpectedly passed all tests!", brokenEval.allPassed)

            val fixedEval = NumPyRuntime.evaluateSync(bh.solutionCode, bh.testCases)
            val detail = fixedEval.testResults.filter { !it.passed }.joinToString { "${it.label}: ${it.errorMessage}" }
            assertTrue("Bug Hunt ${bh.id} solution failed: ${fixedEval.runResult.errorMessage} | $detail", fixedEval.allPassed)
        }
    }

    @Test
    fun `tensor shape catalog exposes 24 valid drills across all 4 tiers referencing real lessons`() {
        val drills = TensorShapeDrillsCatalog.allDrills
        assertEquals(24, drills.size)
        assertEquals(24, drills.map { it.id }.distinct().size)
        assertEquals(4, ShapeDrillTier.entries.count { tier -> drills.any { it.tier == tier } })

        val lessonIds = allLessons.map { it.id }.toSet()
        for (d in drills) {
            assertEquals("Drill ${d.id} should have 4 options", 4, d.options.size)
            assertTrue("Drill ${d.id} invalid correctIndex", d.correctIndex in d.options.indices)
            assertTrue("Drill ${d.id} missing formulaHint", d.formulaHint.isNotBlank())
            assertTrue("Drill ${d.id} references unknown lesson ${d.relatedLessonId}", d.relatedLessonId in lessonIds)
        }
    }

    @Test
    fun `derivation catalog exposes 5 complete guided derivations with 5 progressive hints and single right option`() {
        val derivs = DerivationCatalog.allDerivations
        assertEquals(5, derivs.size)
        assertEquals(5, derivs.map { it.id }.distinct().size)

        val lessonIds = allLessons.map { it.id }.toSet()
        for (d in derivs) {
            assertTrue("${d.id} should have at least 2 steps", d.steps.size >= 2)
            assertTrue("${d.id} must reference real lessons", d.relatedLessonIds.any { it in lessonIds })
            for (s in d.steps) {
                assertEquals("Step ${d.id}#${s.stepIndex} must have 5 progressive hints", 5, s.hints.size)
                assertEquals("Step ${d.id}#${s.stepIndex} must have exactly 1 correct option", 1, s.options.count { it.isCorrect })
                assertTrue("Step ${d.id}#${s.stepIndex} distractors need diagnostic feedback", s.options.all { it.diagnosticFeedback.en.isNotBlank() })
            }
        }
    }
}
