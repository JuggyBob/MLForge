package com.example.core.autograd

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.tanh

enum class AutogradOp(val symbol: String) {
    INPUT("x"),
    PARAM("θ"),
    ADD("+"),
    SUB("−"),
    MUL("×"),
    SQUARE("u²"),
    HALF_SQ("½u²"),
    RELU("ReLU"),
    SIGMOID("σ"),
    TANH("tanh")
}

enum class AutogradPresetId(val titleEn: String, val titleIt: String) {
    ARITHMETIC("Arithmetic: z = (x + y) · w", "Aritmetica: z = (x + y) · w"),
    SIGMOID_NEURON("2-Input Sigmoid Neuron + Loss", "Neurone Sigmoide a 2 Input + Loss"),
    TWO_BRANCH_MERGE("Path Merging (Grad Accumulation)", "Fusione Percorsi (Accumulo Gradienti)"),
    VANISHING_CHAIN("Deep Chain: Vanishing Gradient", "Catena Profonda: Vanishing Gradient"),
    DEAD_RELU("Dead ReLU Gate Experiment", "Esperimento Dead ReLU")
}

data class AutogradParamDef(
    val nodeId: String,
    val label: String,
    val defaultValue: Double,
    val minValue: Double,
    val maxValue: Double,
    val step: Double = 0.1,
    val tunable: Boolean = true
)

data class AutogradNodeDef(
    val id: String,
    val label: String,
    val op: AutogradOp,
    val inputs: List<String> = emptyList(),
    val xNorm: Float, // 0f..1f horizontal position
    val yNorm: Float, // 0f..1f vertical position
    val initialConst: Double = 0.0
)

data class AutogradGraphSpec(
    val presetId: AutogradPresetId,
    val descriptionEn: String,
    val descriptionIt: String,
    val targetOutputId: String,
    val nodes: List<AutogradNodeDef>,
    val params: List<AutogradParamDef>
)

data class LocalEdgeDeriv(
    val fromNodeId: String,
    val fromLabel: String,
    val localDeriv: Double,
    val ruleText: String,
    val outgoingContrib: Double
)

data class AutogradNodeRuntime(
    val def: AutogradNodeDef,
    val value: Double,
    val grad: Double,
    val forwardComputed: Boolean,
    val backwardComputed: Boolean,
    val edgeDerivsToInputs: List<LocalEdgeDeriv> = emptyList(),
    val chainExplanationEn: String = ""
)

data class AutogradExecutionSnapshot(
    val spec: AutogradGraphSpec,
    val forwardStep: Int, // 0 .. nodes.size
    val backwardStep: Int, // 0 .. nodes.size
    val nodesById: Map<String, AutogradNodeRuntime>,
    val forwardOrder: List<String>,
    val backwardOrder: List<String>,
    val activeNodeId: String?,
    val phaseLabel: String
) {
    val totalNodes: Int get() = forwardOrder.size
    val isForwardDone: Boolean get() = forwardStep >= totalNodes
    val isBackwardDone: Boolean get() = backwardStep >= totalNodes
}

object AutogradEngine {

    fun buildSpec(
        preset: AutogradPresetId,
        chainDepth: Int = 4,
        chainActivation: AutogradOp = AutogradOp.SIGMOID
    ): AutogradGraphSpec = when (preset) {
        AutogradPresetId.ARITHMETIC -> AutogradGraphSpec(
            presetId = preset,
            descriptionEn = "Step through z = (x + y) · w. Notice how addition splits incoming gradients equally (local ∂ = 1), while multiplication swaps factors!",
            descriptionIt = "Esplora z = (x + y) · w: la somma copia il gradiente (∂ locale = 1), mentre la moltiplicazione scambia i fattori!",
            targetOutputId = "z",
            nodes = listOf(
                AutogradNodeDef("x", "x", AutogradOp.INPUT, xNorm = 0.14f, yNorm = 0.25f, initialConst = 2.0),
                AutogradNodeDef("y", "y", AutogradOp.INPUT, xNorm = 0.14f, yNorm = 0.65f, initialConst = 3.0),
                AutogradNodeDef("s", "s = x + y", AutogradOp.ADD, listOf("x", "y"), xNorm = 0.45f, yNorm = 0.45f),
                AutogradNodeDef("w", "w", AutogradOp.PARAM, xNorm = 0.45f, yNorm = 0.80f, initialConst = 4.0),
                AutogradNodeDef("z", "z = s · w", AutogradOp.MUL, listOf("s", "w"), xNorm = 0.82f, yNorm = 0.56f)
            ),
            params = listOf(
                AutogradParamDef("x", "x", 2.0, -5.0, 5.0),
                AutogradParamDef("y", "y", 3.0, -5.0, 5.0),
                AutogradParamDef("w", "w", 4.0, -5.0, 5.0)
            )
        )

        AutogradPresetId.SIGMOID_NEURON -> AutogradGraphSpec(
            presetId = preset,
            descriptionEn = "Classic 2-input neuron ŷ = σ(w1·x1 + w2·x2 + b) with squared error L = ½(ŷ - t)². Tap z or ŷ to inspect σ(z)(1-σ(z))!",
            descriptionIt = "Neurone a 2 ingressi ŷ = σ(w1·x1 + w2·x2 + b) con errore L = ½(ŷ - t)². Tocca z o ŷ per vedere σ(z)(1-σ(z)).",
            targetOutputId = "L",
            nodes = listOf(
                AutogradNodeDef("x1", "x₁", AutogradOp.INPUT, xNorm = 0.10f, yNorm = 0.18f, initialConst = 1.5),
                AutogradNodeDef("w1", "w₁", AutogradOp.PARAM, xNorm = 0.10f, yNorm = 0.38f, initialConst = 0.8),
                AutogradNodeDef("x2", "x₂", AutogradOp.INPUT, xNorm = 0.10f, yNorm = 0.62f, initialConst = -1.0),
                AutogradNodeDef("w2", "w₂", AutogradOp.PARAM, xNorm = 0.10f, yNorm = 0.82f, initialConst = 0.5),
                AutogradNodeDef("p1", "w₁x₁", AutogradOp.MUL, listOf("x1", "w1"), xNorm = 0.30f, yNorm = 0.28f),
                AutogradNodeDef("p2", "w₂x₂", AutogradOp.MUL, listOf("x2", "w2"), xNorm = 0.30f, yNorm = 0.72f),
                AutogradNodeDef("b", "b", AutogradOp.PARAM, xNorm = 0.30f, yNorm = 0.90f, initialConst = 0.2),
                AutogradNodeDef("sum1", "p₁+p₂", AutogradOp.ADD, listOf("p1", "p2"), xNorm = 0.47f, yNorm = 0.48f),
                AutogradNodeDef("z", "z", AutogradOp.ADD, listOf("sum1", "b"), xNorm = 0.61f, yNorm = 0.62f),
                AutogradNodeDef("yhat", "ŷ = σ(z)", AutogradOp.SIGMOID, listOf("z"), xNorm = 0.74f, yNorm = 0.46f),
                AutogradNodeDef("t", "target", AutogradOp.INPUT, xNorm = 0.74f, yNorm = 0.78f, initialConst = 1.0),
                AutogradNodeDef("err", "ŷ − t", AutogradOp.SUB, listOf("yhat", "t"), xNorm = 0.84f, yNorm = 0.60f),
                AutogradNodeDef("L", "L = ½e²", AutogradOp.HALF_SQ, listOf("err"), xNorm = 0.92f, yNorm = 0.42f)
            ),
            params = listOf(
                AutogradParamDef("w1", "w₁", 0.8, -3.0, 3.0),
                AutogradParamDef("w2", "w₂", 0.5, -3.0, 3.0),
                AutogradParamDef("b", "b", 0.2, -3.0, 3.0),
                AutogradParamDef("x1", "x₁", 1.5, -3.0, 3.0),
                AutogradParamDef("x2", "x₂", -1.0, -3.0, 3.0),
                AutogradParamDef("t", "target", 1.0, 0.0, 1.0)
            )
        )

        AutogradPresetId.TWO_BRANCH_MERGE -> AutogradGraphSpec(
            presetId = preset,
            descriptionEn = "Shared input x fans out into TWO branches (ReLU(w₁x) and w₂x) and merges into y = h₁ + h₂. Tap x after backward pass to see gradients SUM across both paths!",
            descriptionIt = "L'input x si divide su DUE rami (ReLU(w₁x) e w₂x) che poi si sommano. Tocca x per vedere i gradienti accumularsi!",
            targetOutputId = "L",
            nodes = listOf(
                AutogradNodeDef("x", "x (shared)", AutogradOp.INPUT, xNorm = 0.12f, yNorm = 0.50f, initialConst = 2.0),
                AutogradNodeDef("w1", "w₁", AutogradOp.PARAM, xNorm = 0.12f, yNorm = 0.20f, initialConst = 1.5),
                AutogradNodeDef("w2", "w₂", AutogradOp.PARAM, xNorm = 0.12f, yNorm = 0.80f, initialConst = -0.5),
                AutogradNodeDef("u1", "w₁·x", AutogradOp.MUL, listOf("w1", "x"), xNorm = 0.34f, yNorm = 0.28f),
                AutogradNodeDef("h1", "ReLU(u₁)", AutogradOp.RELU, listOf("u1"), xNorm = 0.52f, yNorm = 0.28f),
                AutogradNodeDef("h2", "w₂·x", AutogradOp.MUL, listOf("w2", "x"), xNorm = 0.43f, yNorm = 0.72f),
                AutogradNodeDef("yhat", "ŷ = h₁+h₂", AutogradOp.ADD, listOf("h1", "h2"), xNorm = 0.68f, yNorm = 0.50f),
                AutogradNodeDef("t", "target", AutogradOp.INPUT, xNorm = 0.68f, yNorm = 0.82f, initialConst = 3.0),
                AutogradNodeDef("err", "ŷ − t", AutogradOp.SUB, listOf("yhat", "t"), xNorm = 0.82f, yNorm = 0.62f),
                AutogradNodeDef("L", "L = ½e²", AutogradOp.HALF_SQ, listOf("err"), xNorm = 0.92f, yNorm = 0.42f)
            ),
            params = listOf(
                AutogradParamDef("x", "x", 2.0, -4.0, 4.0),
                AutogradParamDef("w1", "w₁", 1.5, -3.0, 3.0),
                AutogradParamDef("w2", "w₂", -0.5, -3.0, 3.0),
                AutogradParamDef("t", "target", 3.0, -2.0, 6.0)
            )
        )

        AutogradPresetId.VANISHING_CHAIN -> {
            val depth = chainDepth.coerceIn(2, 6)
            val actOp = when (chainActivation) {
                AutogradOp.TANH, AutogradOp.RELU -> chainActivation
                else -> AutogradOp.SIGMOID
            }
            val nodes = mutableListOf<AutogradNodeDef>()
            val params = mutableListOf<AutogradParamDef>()
            nodes += AutogradNodeDef("x", "x", AutogradOp.INPUT, xNorm = 0.08f, yNorm = 0.48f, initialConst = 1.0)
            params += AutogradParamDef("x", "x", 1.0, -3.0, 3.0)
            var prev = "x"
            val cols = depth + 1
            for (layer in 1..depth) {
                val wId = "w$layer"
                val zId = "z$layer"
                val aId = "a$layer"
                val baseX = 0.12f + (layer - 1).toFloat() / cols.toFloat() * 0.72f
                nodes += AutogradNodeDef(wId, "w$layer", AutogradOp.PARAM, xNorm = baseX, yNorm = 0.78f, initialConst = 0.9)
                nodes += AutogradNodeDef(zId, "z$layer", AutogradOp.MUL, listOf(prev, wId), xNorm = baseX + 0.07f, yNorm = 0.48f)
                nodes += AutogradNodeDef(aId, "${actOp.symbol}(z$layer)", actOp, listOf(zId), xNorm = baseX + 0.13f, yNorm = 0.48f)
                params += AutogradParamDef(wId, "w$layer", 0.9, -2.5, 2.5)
                prev = aId
            }
            nodes += AutogradNodeDef("t", "target", AutogradOp.INPUT, xNorm = 0.84f, yNorm = 0.78f, initialConst = 1.0)
            nodes += AutogradNodeDef("err", "a−t", AutogradOp.SUB, listOf(prev, "t"), xNorm = 0.88f, yNorm = 0.56f)
            nodes += AutogradNodeDef("L", "L=½e²", AutogradOp.HALF_SQ, listOf("err"), xNorm = 0.94f, yNorm = 0.36f)
            params += AutogradParamDef("t", "target", 1.0, 0.0, 2.0)

            AutogradGraphSpec(
                presetId = preset,
                descriptionEn = "Watch early weights (w₁) receive vanishing gradients under Sigmoid (each σ' ≤ 0.25) vs healthy gradients under ReLU!",
                descriptionIt = "Osserva i gradienti su w₁ svanire con Sigmoide (ogni σ' ≤ 0.25) rispetto a ReLU.",
                targetOutputId = "L",
                nodes = nodes,
                params = params
            )
        }

        AutogradPresetId.DEAD_RELU -> AutogradGraphSpec(
            presetId = preset,
            descriptionEn = "Dead ReLU Gate: initially w = -1.5, x = 2.0, b = 0.5 makes z = -2.5 ≤ 0, so ReLU(z) = 0 and gradient ∂L/∂w = 0! Raise bias b > 3.0 to revive the neuron.",
            descriptionIt = "Dead ReLU: con z = -2.5 ≤ 0, ReLU(z) = 0 blocca tutto il gradiente (∂L/∂w = 0)! Alza b > 3.0 per riattivarlo.",
            targetOutputId = "L",
            nodes = listOf(
                AutogradNodeDef("x", "x", AutogradOp.INPUT, xNorm = 0.12f, yNorm = 0.32f, initialConst = 2.0),
                AutogradNodeDef("w", "w", AutogradOp.PARAM, xNorm = 0.12f, yNorm = 0.68f, initialConst = -1.5),
                AutogradNodeDef("wx", "w·x", AutogradOp.MUL, listOf("w", "x"), xNorm = 0.31f, yNorm = 0.45f),
                AutogradNodeDef("b", "b", AutogradOp.PARAM, xNorm = 0.31f, yNorm = 0.80f, initialConst = 0.5),
                AutogradNodeDef("z", "z = wx+b", AutogradOp.ADD, listOf("wx", "b"), xNorm = 0.48f, yNorm = 0.55f),
                AutogradNodeDef("a", "a = ReLU(z)", AutogradOp.RELU, listOf("z"), xNorm = 0.65f, yNorm = 0.42f),
                AutogradNodeDef("t", "target", AutogradOp.INPUT, xNorm = 0.65f, yNorm = 0.78f, initialConst = 1.0),
                AutogradNodeDef("err", "a − t", AutogradOp.SUB, listOf("a", "t"), xNorm = 0.80f, yNorm = 0.56f),
                AutogradNodeDef("L", "L = ½e²", AutogradOp.HALF_SQ, listOf("err"), xNorm = 0.92f, yNorm = 0.38f)
            ),
            params = listOf(
                AutogradParamDef("w", "w", -1.5, -3.0, 3.0),
                AutogradParamDef("b", "b", 0.5, -3.0, 5.0),
                AutogradParamDef("x", "x", 2.0, -3.0, 4.0),
                AutogradParamDef("t", "target", 1.0, 0.0, 3.0)
            )
        )
    }

    private fun sigmoid(z: Double): Double {
        val c = z.coerceIn(-40.0, 40.0)
        return 1.0 / (1.0 + exp(-c))
    }

    fun evaluate(
        spec: AutogradGraphSpec,
        paramValues: Map<String, Double>,
        forwardStep: Int = spec.nodes.size,
        backwardStep: Int = spec.nodes.size
    ): AutogradExecutionSnapshot {
        val forwardOrder = spec.nodes.map { it.id }
        val backwardOrder = forwardOrder.reversed()

        val clampedFwd = forwardStep.coerceIn(0, forwardOrder.size)
        val clampedBwd = if (clampedFwd < forwardOrder.size) 0 else backwardStep.coerceIn(0, backwardOrder.size)

        val fwdSet = forwardOrder.take(clampedFwd).toSet()
        val bwdSet = backwardOrder.take(clampedBwd).toSet()

        // Full forward pass first for mathematical values
        val vals = LinkedHashMap<String, Double>(spec.nodes.size * 2)
        for (node in spec.nodes) {
            val v = when (node.op) {
                AutogradOp.INPUT, AutogradOp.PARAM -> paramValues[node.id] ?: node.initialConst
                AutogradOp.ADD -> vals[node.inputs[0]]!! + vals[node.inputs[1]]!!
                AutogradOp.SUB -> vals[node.inputs[0]]!! - vals[node.inputs[1]]!!
                AutogradOp.MUL -> vals[node.inputs[0]]!! * vals[node.inputs[1]]!!
                AutogradOp.SQUARE -> vals[node.inputs[0]]!!.let { it * it }
                AutogradOp.HALF_SQ -> vals[node.inputs[0]]!!.let { 0.5 * it * it }
                AutogradOp.RELU -> max(0.0, vals[node.inputs[0]]!!)
                AutogradOp.SIGMOID -> sigmoid(vals[node.inputs[0]]!!)
                AutogradOp.TANH -> tanh(vals[node.inputs[0]]!!)
            }
            vals[node.id] = v
        }

        // Accumulate reverse-mode gradients step by step in reverse topological order
        val grads = LinkedHashMap<String, Double>(spec.nodes.size * 2)
        spec.nodes.forEach { grads[it.id] = 0.0 }
        val edgeDerivsByConsumer = LinkedHashMap<String, List<LocalEdgeDeriv>>()

        if (backwardOrder.firstOrNull() in bwdSet) {
            grads[spec.targetOutputId] = 1.0
        }

        val defById = spec.nodes.associateBy { it.id }
        for (nodeId in backwardOrder) {
            if (nodeId !in bwdSet) continue
            val node = defById[nodeId] ?: continue
            val outGrad = grads[nodeId] ?: 0.0
            val edgeList = mutableListOf<LocalEdgeDeriv>()

            when (node.op) {
                AutogradOp.INPUT, AutogradOp.PARAM -> Unit
                AutogradOp.ADD -> {
                    node.inputs.forEach { inId ->
                        val local = 1.0
                        val contrib = outGrad * local
                        grads[inId] = (grads[inId] ?: 0.0) + contrib
                        edgeList += LocalEdgeDeriv(inId, defById[inId]?.label ?: inId, local, "∂(a+b)/∂u = 1", contrib)
                    }
                }
                AutogradOp.SUB -> {
                    val leftId = node.inputs[0]
                    val rightId = node.inputs[1]
                    grads[leftId] = (grads[leftId] ?: 0.0) + outGrad * 1.0
                    grads[rightId] = (grads[rightId] ?: 0.0) + outGrad * (-1.0)
                    edgeList += LocalEdgeDeriv(leftId, defById[leftId]?.label ?: leftId, 1.0, "∂(a−b)/∂a = +1", outGrad)
                    edgeList += LocalEdgeDeriv(rightId, defById[rightId]?.label ?: rightId, -1.0, "∂(a−b)/∂b = −1", -outGrad)
                }
                AutogradOp.MUL -> {
                    val aId = node.inputs[0]
                    val bId = node.inputs[1]
                    val aVal = vals[aId] ?: 0.0
                    val bVal = vals[bId] ?: 0.0
                    val cA = outGrad * bVal
                    val cB = outGrad * aVal
                    grads[aId] = (grads[aId] ?: 0.0) + cA
                    grads[bId] = (grads[bId] ?: 0.0) + cB
                    edgeList += LocalEdgeDeriv(aId, defById[aId]?.label ?: aId, bVal, "∂(a·b)/∂a = b (${fmt(bVal)})", cA)
                    edgeList += LocalEdgeDeriv(bId, defById[bId]?.label ?: bId, aVal, "∂(a·b)/∂b = a (${fmt(aVal)})", cB)
                }
                AutogradOp.SQUARE -> {
                    val uId = node.inputs[0]
                    val local = 2.0 * (vals[uId] ?: 0.0)
                    val contrib = outGrad * local
                    grads[uId] = (grads[uId] ?: 0.0) + contrib
                    edgeList += LocalEdgeDeriv(uId, defById[uId]?.label ?: uId, local, "∂(u²)/∂u = 2u", contrib)
                }
                AutogradOp.HALF_SQ -> {
                    val uId = node.inputs[0]
                    val local = vals[uId] ?: 0.0
                    val contrib = outGrad * local
                    grads[uId] = (grads[uId] ?: 0.0) + contrib
                    edgeList += LocalEdgeDeriv(uId, defById[uId]?.label ?: uId, local, "∂(½u²)/∂u = u (${fmt(local)})", contrib)
                }
                AutogradOp.RELU -> {
                    val uId = node.inputs[0]
                    val uVal = vals[uId] ?: 0.0
                    val local = if (uVal > 0.0) 1.0 else 0.0
                    val contrib = outGrad * local
                    grads[uId] = (grads[uId] ?: 0.0) + contrib
                    val rule = if (uVal > 0.0) "z > 0 → ReLU'(z) = 1" else "z ≤ 0 → Dead ReLU'(z) = 0!"
                    edgeList += LocalEdgeDeriv(uId, defById[uId]?.label ?: uId, local, rule, contrib)
                }
                AutogradOp.SIGMOID -> {
                    val uId = node.inputs[0]
                    val s = vals[nodeId] ?: 0.5
                    val local = s * (1.0 - s)
                    val contrib = outGrad * local
                    grads[uId] = (grads[uId] ?: 0.0) + contrib
                    edgeList += LocalEdgeDeriv(uId, defById[uId]?.label ?: uId, local, "σ(z)(1−σ(z)) = ${fmt(local)}", contrib)
                }
                AutogradOp.TANH -> {
                    val uId = node.inputs[0]
                    val t = vals[nodeId] ?: 0.0
                    val local = 1.0 - t * t
                    val contrib = outGrad * local
                    grads[uId] = (grads[uId] ?: 0.0) + contrib
                    edgeList += LocalEdgeDeriv(uId, defById[uId]?.label ?: uId, local, "1 − tanh²(z) = ${fmt(local)}", contrib)
                }
            }
            edgeDerivsByConsumer[nodeId] = edgeList
        }

        val activeNodeId = when {
            clampedBwd in 1..backwardOrder.size -> backwardOrder[clampedBwd - 1]
            clampedFwd in 1..forwardOrder.size -> forwardOrder[clampedFwd - 1]
            else -> null
        }

        val phaseLabel = when {
            clampedFwd == 0 -> "Ready · Press Step Forward"
            clampedFwd < forwardOrder.size -> "Forward Pass ($clampedFwd / ${forwardOrder.size})"
            clampedBwd == 0 -> "Forward Complete · Step Backward for Gradients"
            clampedBwd < backwardOrder.size -> "Backward Pass ($clampedBwd / ${backwardOrder.size})"
            else -> "Full Forward + Backward Pass Complete"
        }

        val runtimes = spec.nodes.associate { node ->
            val v = vals[node.id] ?: 0.0
            val g = grads[node.id] ?: 0.0
            val incoming = edgeDerivsByConsumer[node.id].orEmpty()
            val chainNote = buildChainNote(node, v, g, incoming, node.id in bwdSet)
            node.id to AutogradNodeRuntime(
                def = node,
                value = v,
                grad = g,
                forwardComputed = node.id in fwdSet,
                backwardComputed = node.id in bwdSet,
                edgeDerivsToInputs = incoming,
                chainExplanationEn = chainNote
            )
        }

        return AutogradExecutionSnapshot(
            spec = spec,
            forwardStep = clampedFwd,
            backwardStep = clampedBwd,
            nodesById = runtimes,
            forwardOrder = forwardOrder,
            backwardOrder = backwardOrder,
            activeNodeId = activeNodeId,
            phaseLabel = phaseLabel
        )
    }

    private fun buildChainNote(
        node: AutogradNodeDef,
        value: Double,
        grad: Double,
        edgeDerivs: List<LocalEdgeDeriv>,
        bwdReady: Boolean
    ): String {
        if (!bwdReady) return "Value = ${fmt(value)}. Step backward to compute ∂Out/∂${node.label}."
        return when (node.op) {
            AutogradOp.INPUT, AutogradOp.PARAM ->
                "Accumulated upstream gradient ∂Out/∂${node.label} = ${fmt(grad)} (sum of incoming paths)."
            else -> {
                val pieces = edgeDerivs.joinToString(" | ") { "${it.fromLabel}: ${it.ruleText} → ${fmt(it.outgoingContrib)}" }
                "Node value = ${fmt(value)}, incoming ∂ = ${fmt(grad)}. Propagates: $pieces"
            }
        }
    }

    /** Numerical central finite difference for verifying exactness of backprop gradients. */
    fun finiteDifferenceGrad(
        spec: AutogradGraphSpec,
        paramValues: Map<String, Double>,
        paramNodeId: String,
        eps: Double = 1e-5
    ): Double {
        val base = paramValues[paramNodeId]
            ?: spec.nodes.firstOrNull { it.id == paramNodeId }?.initialConst
            ?: 0.0
        val plusMap = paramValues.toMutableMap().apply { put(paramNodeId, base + eps) }
        val minusMap = paramValues.toMutableMap().apply { put(paramNodeId, base - eps) }
        val yPlus = evaluate(spec, plusMap).nodesById[spec.targetOutputId]?.value ?: 0.0
        val yMinus = evaluate(spec, minusMap).nodesById[spec.targetOutputId]?.value ?: 0.0
        return (yPlus - yMinus) / (2.0 * eps)
    }

    fun fmt(v: Double): String {
        val clean = if (abs(v) < 1e-9) 0.0 else v
        return if (abs(clean) >= 1000 || (abs(clean) > 0 && abs(clean) < 0.001)) {
            "%.2e".format(clean)
        } else {
            "%.4f".format(clean).trimEnd('0').trimEnd('.')
        }
    }
}
