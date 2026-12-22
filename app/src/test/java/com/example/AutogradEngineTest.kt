package com.example

import com.example.core.autograd.AutogradEngine
import com.example.core.autograd.AutogradOp
import com.example.core.autograd.AutogradPresetId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class AutogradEngineTest {

    @Test
    fun `all 5 presets compute analytic gradients matching central finite differences within 1e-4`() {
        for (preset in AutogradPresetId.entries) {
            val spec = AutogradEngine.buildSpec(preset)
            val paramValues = spec.params.associate { it.nodeId to it.defaultValue }
            val snap = AutogradEngine.evaluate(spec, paramValues)

            assertTrue("$preset should complete forward", snap.isForwardDone)
            assertTrue("$preset should complete backward", snap.isBackwardDone)

            for (p in spec.params) {
                val analytic = snap.nodesById[p.nodeId]?.grad ?: error("Missing grad for ${p.nodeId} in $preset")
                val numeric = AutogradEngine.finiteDifferenceGrad(spec, paramValues, p.nodeId)
                assertEquals(
                    "Gradient mismatch for $preset.${p.nodeId}: analytic=$analytic numeric=$numeric",
                    numeric,
                    analytic,
                    1e-4
                )
            }
        }
    }

    @Test
    fun `arithmetic preset gates forward and backward steps cleanly`() {
        val spec = AutogradEngine.buildSpec(AutogradPresetId.ARITHMETIC)
        val params = mapOf("x" to 2.0, "y" to 3.0, "w" to 4.0)

        val step0 = AutogradEngine.evaluate(spec, params, forwardStep = 0, backwardStep = 0)
        assertFalse(step0.nodesById["z"]!!.forwardComputed)
        assertFalse(step0.nodesById["x"]!!.backwardComputed)

        val fwdOnly = AutogradEngine.evaluate(spec, params, forwardStep = spec.nodes.size, backwardStep = 0)
        assertEquals(20.0, fwdOnly.nodesById["z"]!!.value, 1e-6)
        assertFalse(fwdOnly.nodesById["z"]!!.backwardComputed)

        val full = AutogradEngine.evaluate(spec, params)
        // z = (x+y)*w => dz/dw = x+y = 5, dz/dx = w = 4, dz/dy = w = 4
        assertEquals(5.0, full.nodesById["w"]!!.grad, 1e-6)
        assertEquals(4.0, full.nodesById["x"]!!.grad, 1e-6)
        assertEquals(4.0, full.nodesById["y"]!!.grad, 1e-6)
    }

    @Test
    fun `two-branch merge accumulates gradients across both fan-out paths`() {
        val spec = AutogradEngine.buildSpec(AutogradPresetId.TWO_BRANCH_MERGE)
        val params = spec.params.associate { it.nodeId to it.defaultValue }
        val snap = AutogradEngine.evaluate(spec, params)

        // With x=2.0, w1=1.5, w2=-0.5, target=3.0:
        // u1 = 3.0 -> h1 = 3.0, h2 = -1.0 -> yhat = 2.0 -> err = -1.0
        // branch1 contributes err * w1 = -1.5; branch2 contributes err * w2 = +0.5 => dx = -1.0
        assertEquals(-1.0, snap.nodesById["x"]!!.grad, 1e-5)
        assertEquals(AutogradEngine.finiteDifferenceGrad(spec, params, "x"), snap.nodesById["x"]!!.grad, 1e-5)
    }

    @Test
    fun `deep chain demonstrates vanishing sigmoid gradients vs healthy relu gradients`() {
        val sigSpec = AutogradEngine.buildSpec(AutogradPresetId.VANISHING_CHAIN, chainDepth = 6, chainActivation = AutogradOp.SIGMOID)
        val sigSnap = AutogradEngine.evaluate(sigSpec, sigSpec.params.associate { it.nodeId to it.defaultValue })
        val sigEarlyGrad = abs(sigSnap.nodesById["w1"]!!.grad)

        val reluSpec = AutogradEngine.buildSpec(AutogradPresetId.VANISHING_CHAIN, chainDepth = 6, chainActivation = AutogradOp.RELU)
        val reluSnap = AutogradEngine.evaluate(reluSpec, reluSpec.params.associate { it.nodeId to it.defaultValue })
        val reluEarlyGrad = abs(reluSnap.nodesById["w1"]!!.grad)

        assertTrue("Expected deep sigmoid w1 grad ($sigEarlyGrad) < 1e-3", sigEarlyGrad < 1e-3)
        assertTrue("Expected ReLU w1 grad ($reluEarlyGrad) > 10 * sigmoid grad", reluEarlyGrad > sigEarlyGrad * 10.0)
    }

    @Test
    fun `dead relu yields zero parameter gradients until bias shifts pre-activation positive`() {
        val spec = AutogradEngine.buildSpec(AutogradPresetId.DEAD_RELU)
        val deadParams = spec.params.associate { it.nodeId to it.defaultValue }
        val deadSnap = AutogradEngine.evaluate(spec, deadParams)
        assertEquals(0.0, deadSnap.nodesById["a"]!!.value, 1e-6)
        assertEquals(0.0, deadSnap.nodesById["w"]!!.grad, 1e-6)
        assertEquals(0.0, deadSnap.nodesById["b"]!!.grad, 1e-6)

        val revivedParams = deadParams.toMutableMap().apply { put("b", 3.5) }
        val revivedSnap = AutogradEngine.evaluate(spec, revivedParams)
        assertTrue(revivedSnap.nodesById["a"]!!.value > 0.0)
        assertTrue(abs(revivedSnap.nodesById["w"]!!.grad) > 0.1)
        assertEquals(AutogradEngine.finiteDifferenceGrad(spec, revivedParams, "w"), revivedSnap.nodesById["w"]!!.grad, 1e-4)
    }
}
