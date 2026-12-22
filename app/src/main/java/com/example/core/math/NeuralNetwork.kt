package com.example.core.math

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.tanh
import kotlin.random.Random

enum class ActivationType(val label: String, val formula: String) {
    SIGMOID("Sigmoid", "σ(z) = 1 / (1 + e⁻ᶻ)"),
    TANH("Tanh", "tanh(z) = (eᶻ - e⁻ᶻ) / (eᶻ + e⁻ᶻ)"),
    RELU("ReLU", "ReLU(z) = max(0, z)"),
    LEAKY_RELU("Leaky ReLU", "f(z) = z if z > 0 else 0.1z"),
    SOFTMAX("Softmax", "pᵢ = e^(zᵢ - max) / Σe^(zⱼ - max)");

    fun apply(z: Double): Double = when (this) {
        SIGMOID -> sigmoid(z)
        TANH -> tanh(z)
        RELU -> max(0.0, z)
        LEAKY_RELU -> if (z > 0.0) z else 0.1 * z
        SOFTMAX -> sigmoid(z) // single-scalar preview fallback
    }

    fun derivativeFromPreActivation(z: Double): Double = when (this) {
        SIGMOID -> {
            val s = sigmoid(z)
            s * (1.0 - s)
        }
        TANH -> {
            val t = tanh(z)
            1.0 - t * t
        }
        RELU -> if (z > 0.0) 1.0 else 0.0
        LEAKY_RELU -> if (z > 0.0) 1.0 else 0.1
        SOFTMAX -> {
            val s = sigmoid(z)
            s * (1.0 - s)
        }
    }
}

/** Numerically stabilized softmax subtracting max(logits). */
fun softmax(logits: List<Double>): List<Double> {
    if (logits.isEmpty()) return emptyList()
    val maxVal = logits.max()
    val exps = logits.map { exp((it - maxVal).coerceIn(-500.0, 500.0)) }
    val sum = exps.sum()
    return exps.map { it / sum }
}

fun categoricalCrossEntropy(trueIndex: Int, probs: List<Double>): Double {
    if (probs.isEmpty() || trueIndex !in probs.indices) return 0.0
    return -ln(probs[trueIndex].coerceIn(1e-12, 1.0))
}

data class ForwardSampleCache(
    val inputs: List<Double>,
    val hiddenPre: List<Double>,
    val hiddenAct: List<Double>,
    val outputPre: Double,
    val outputAct: Double,
    val target: Double,
    val loss: Double,
    val dLossDOutPre: Double,
    val dHiddenPre: List<Double>
)

/**
 * Compact, exact, numerically transparent 2 -> H -> 1 neural network trained via
 * real analytical backpropagation and binary cross-entropy loss.
 * Ideal for XOR, AND, OR, and custom 2D synthetic classification.
 */
class TinyMLP(
    val hiddenSize: Int = 3,
    val hiddenActivation: ActivationType = ActivationType.TANH,
    seed: Long = 1337L
) {
    var wIH: Array<DoubleArray> // [hidden][2]
    var bH: DoubleArray         // [hidden]
    var wHO: DoubleArray        // [hidden]
    var bO: Double = 0.0
    var epoch: Int = 0

    init {
        val rng = Random(seed)
        val scale = kotlin.math.sqrt(2.0 / (2.0 + hiddenSize))
        wIH = Array(hiddenSize) { DoubleArray(2) { rng.nextDouble(-1.0, 1.0) * 1.5 * scale } }
        bH = DoubleArray(hiddenSize) { 0.0 }
        wHO = DoubleArray(hiddenSize) { rng.nextDouble(-1.0, 1.0) * 1.5 * scale }
        bO = 0.0
    }

    fun forward(x1: Double, x2: Double, target: Double = 0.0): ForwardSampleCache {
        val zH = DoubleArray(hiddenSize)
        val aH = DoubleArray(hiddenSize)
        for (h in 0 until hiddenSize) {
            zH[h] = wIH[h][0] * x1 + wIH[h][1] * x2 + bH[h]
            aH[h] = hiddenActivation.apply(zH[h])
        }
        var zO = bO
        for (h in 0 until hiddenSize) zO += wHO[h] * aH[h]
        val yHat = sigmoid(zO)
        val loss = binaryCrossEntropy(target, yHat)
        // d(BCE)/d(zO) = yHat - target
        val dZO = yHat - target
        val dZH = DoubleArray(hiddenSize) { h ->
            dZO * wHO[h] * hiddenActivation.derivativeFromPreActivation(zH[h])
        }
        return ForwardSampleCache(
            inputs = listOf(x1, x2),
            hiddenPre = zH.toList(),
            hiddenAct = aH.toList(),
            outputPre = zO,
            outputAct = yHat,
            target = target,
            loss = loss,
            dLossDOutPre = dZO,
            dHiddenPre = dZH.toList()
        )
    }

    fun predict(x1: Double, x2: Double): Double = forward(x1, x2).outputAct

    fun evaluateLoss(dataset: List<DataPoint2D>): Double {
        if (dataset.isEmpty()) return 0.0
        return dataset.sumOf { forward(it.x, it.y, it.label.toDouble()).loss } / dataset.size
    }

    fun evaluateAccuracy(dataset: List<DataPoint2D>): Double {
        if (dataset.isEmpty()) return 0.0
        return dataset.count { (predict(it.x, it.y) >= 0.5) == (it.label == 1) }.toDouble() / dataset.size
    }

    fun trainEpoch(dataset: List<DataPoint2D>, learningRate: Double): Double {
        if (dataset.isEmpty()) return 0.0
        val gradWIH = Array(hiddenSize) { DoubleArray(2) }
        val gradBH = DoubleArray(hiddenSize)
        val gradWHO = DoubleArray(hiddenSize)
        var gradBO = 0.0
        var totalLoss = 0.0

        for (pt in dataset) {
            val cache = forward(pt.x, pt.y, pt.label.toDouble())
            totalLoss += cache.loss
            val dZO = cache.dLossDOutPre
            gradBO += dZO
            for (h in 0 until hiddenSize) {
                gradWHO[h] += dZO * cache.hiddenAct[h]
                val dZH = cache.dHiddenPre[h]
                gradBH[h] += dZH
                gradWIH[h][0] += dZH * pt.x
                gradWIH[h][1] += dZH * pt.y
            }
        }

        val invN = 1.0 / dataset.size
        bO -= learningRate * gradBO * invN
        for (h in 0 until hiddenSize) {
            wHO[h] -= learningRate * gradWHO[h] * invN
            bH[h] -= learningRate * gradBH[h] * invN
            wIH[h][0] -= learningRate * gradWIH[h][0] * invN
            wIH[h][1] -= learningRate * gradWIH[h][1] * invN
        }
        epoch++
        return totalLoss * invN
    }

    fun copyWeights(): TinyMLP {
        val c = TinyMLP(hiddenSize, hiddenActivation, 1L)
        c.wIH = Array(hiddenSize) { h -> wIH[h].copyOf() }
        c.bH = bH.copyOf()
        c.wHO = wHO.copyOf()
        c.bO = bO
        c.epoch = epoch
        return c
    }
}

data class NNDatasetPreset(
    val id: String,
    val nameEn: String,
    val nameIt: String,
    val points: List<DataPoint2D>
)

object NeuralDatasets {
    val XOR = NNDatasetPreset(
        id = "xor",
        nameEn = "XOR",
        nameIt = "XOR",
        points = listOf(
            DataPoint2D(-1.0, -1.0, 0),
            DataPoint2D(-1.0, 1.0, 1),
            DataPoint2D(1.0, -1.0, 1),
            DataPoint2D(1.0, 1.0, 0)
        )
    )
    val AND = NNDatasetPreset(
        id = "and",
        nameEn = "AND Gate",
        nameIt = "Porta AND",
        points = listOf(
            DataPoint2D(-1.0, -1.0, 0),
            DataPoint2D(-1.0, 1.0, 0),
            DataPoint2D(1.0, -1.0, 0),
            DataPoint2D(1.0, 1.0, 1)
        )
    )
    val OR = NNDatasetPreset(
        id = "or",
        nameEn = "OR Gate",
        nameIt = "Porta OR",
        points = listOf(
            DataPoint2D(-1.0, -1.0, 0),
            DataPoint2D(-1.0, 1.0, 1),
            DataPoint2D(1.0, -1.0, 1),
            DataPoint2D(1.0, 1.0, 1)
        )
    )
    val RING = NNDatasetPreset(
        id = "ring",
        nameEn = "Inner vs Outer",
        nameIt = "Dentro vs Fuori",
        points = buildList {
            // 8 inner points (class 1)
            for (i in 0 until 8) {
                val a = i * 2.0 * kotlin.math.PI / 8.0
                add(DataPoint2D(0.45 * kotlin.math.cos(a), 0.45 * kotlin.math.sin(a), 1))
            }
            // 8 outer points (class 0)
            for (i in 0 until 8) {
                val a = i * 2.0 * kotlin.math.PI / 8.0 + 0.2
                add(DataPoint2D(1.25 * kotlin.math.cos(a), 1.25 * kotlin.math.sin(a), 0))
            }
        }
    )
    val all = listOf(XOR, AND, OR, RING)
}
