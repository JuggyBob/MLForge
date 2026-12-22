package com.example

import com.example.core.numpy.NumPyRuntime
import com.example.core.numpy.PyVal
import com.example.core.numpy.allNumPyExercises
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NumPyRuntimeAndCatalogTest {

    @Test
    fun `catalog contains at least 50 unique structured exercises across 8 categories`() {
        assertTrue("Expected >= 50 exercises, got ${allNumPyExercises.size}", allNumPyExercises.size >= 50)
        assertEquals(allNumPyExercises.size, allNumPyExercises.map { it.id }.distinct().size)
        assertEquals(8, allNumPyExercises.map { it.category }.distinct().size)
        assertTrue(allNumPyExercises.all { it.testCases.isNotEmpty() && it.solutionCode.isNotBlank() && it.starterCode.isNotBlank() })
    }

    @Test
    fun `every single catalog exercise solution passes evaluateSync`() {
        val failures = mutableListOf<String>()
        for (ex in allNumPyExercises) {
            val res = NumPyRuntime.evaluateSync(ex.solutionCode, ex.testCases)
            if (!res.allPassed) {
                val detail = res.testResults.filter { !it.passed }
                    .joinToString("; ") { "${it.label}: exp=${it.expectedText} act=${it.actualText} err=${it.errorMessage}" }
                failures.add("${ex.id} (${ex.title}) -> err=${res.runResult.errorMessage ?: "none"} | $detail")
            }
        }
        assertTrue(
            "Failed ${failures.size}/${allNumPyExercises.size} NumPy solutions:\n" + failures.joinToString("\n"),
            failures.isEmpty()
        )
    }

    @Test
    fun `runtime executes broadcasting matmul and slicing accurately`() {
        val code = """
            import numpy as np
            A = np.array([[1, 2], [3, 4]])
            b = np.array([10, 20])
            C = A + b
            D = A @ A
            s = A[:, 1]
            print(C.shape)
        """.trimIndent()
        val r = NumPyRuntime.runSync(code)
        assertNull("Unexpected error: ${r.errorMessage}", r.errorMessage)
        val cArr = (r.envVars["C"] as? PyVal.ArrayVal)?.arr
        val dArr = (r.envVars["D"] as? PyVal.ArrayVal)?.arr
        val sArr = (r.envVars["s"] as? PyVal.ArrayVal)?.arr
        assertEquals(listOf(2, 2), cArr?.shape?.toList())
        assertEquals(listOf(11.0, 22.0, 13.0, 24.0), cArr?.data?.toList())
        assertEquals(listOf(2), sArr?.shape?.toList())
        assertEquals(listOf(2.0, 4.0), sArr?.data?.toList())
        assertEquals(listOf(2, 2), dArr?.shape?.toList())
        assertEquals(listOf(7.0, 10.0, 15.0, 22.0), dArr?.data?.toList())
        assertTrue("Expected stdout shape (2, 2), got '${r.stdout}'", r.stdout.contains("2, 2"))
    }

    @Test
    fun `runtime enforces step guard on infinite loops`() {
        val code = """
            x = 0
            while x >= 0:
                x += 1
        """.trimIndent()
        val r = NumPyRuntime.runSync(code, maxSteps = 500)
        assertFalse(r.ok)
        assertFalse(r.errorMessage.isNullOrBlank())
    }

    @Test
    fun `reduceAxis handles zero-length axis without crashing`() {
        val empty = com.example.core.numpy.NDArray(doubleArrayOf(), intArrayOf(2, 0))
        val sumRes = empty.reduceAxis(1, "sum")
        assertEquals(listOf(2), sumRes.shape.toList())
        assertEquals(listOf(0.0, 0.0), sumRes.data.toList())

        val minRes = empty.reduceAxis(1, "min")
        assertTrue(minRes.data.all { it.isNaN() })

        val argmaxRes = empty.reduceAxis(1, "argmax")
        assertTrue(argmaxRes.data.all { it.isNaN() })

        val medianRes = empty.reduceAxis(1, "median")
        assertTrue(medianRes.data.all { it.isNaN() })
    }
}
