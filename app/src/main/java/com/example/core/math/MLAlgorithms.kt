package com.example.core.math

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt
import kotlin.random.Random

data class DataPoint2D(
    val x: Double,
    val y: Double,
    val label: Int = 0
)

// Numerically stable sigmoid & log-loss helpers
fun sigmoid(z: Double): Double = when {
    z >= 0.0 -> {
        val e = exp(-z)
        1.0 / (1.0 + e)
    }
    else -> {
        val e = exp(z)
        e / (1.0 + e)
    }
}

fun binaryCrossEntropy(yTrue: Double, yPred: Double): Double {
    val eps = 1e-12
    val p = yPred.coerceIn(eps, 1.0 - eps)
    return -(yTrue * ln(p) + (1.0 - yTrue) * ln(1.0 - p))
}

// 1. Linear Regression (1D)
data class LinearRegressionModel(val w: Double = 0.0, val b: Double = 0.0) {
    fun predict(x: Double): Double = w * x + b

    fun mse(points: List<DataPoint2D>): Double {
        if (points.isEmpty()) return 0.0
        return points.sumOf { p ->
            val err = predict(p.x) - p.y
            err * err
        } / points.size
    }

    fun mae(points: List<DataPoint2D>): Double {
        if (points.isEmpty()) return 0.0
        return points.sumOf { p -> abs(predict(p.x) - p.y) } / points.size
    }

    fun stepGradientDescent(points: List<DataPoint2D>, learningRate: Double): LinearRegressionModel {
        if (points.isEmpty()) return this
        val n = points.size.toDouble()
        var dw = 0.0
        var db = 0.0
        for (p in points) {
            val err = (w * p.x + b) - p.y
            dw += (2.0 / n) * err * p.x
            db += (2.0 / n) * err
        }
        val nw = w - learningRate * dw
        val nb = b - learningRate * db
        return if (nw.isFinite() && nb.isFinite()) LinearRegressionModel(nw, nb) else this
    }
}

// 2. Logistic Regression (2D binary classification)
data class LogisticRegressionModel(val w1: Double = 0.0, val w2: Double = 0.0, val b: Double = 0.0) {
    fun probability(x: Double, y: Double): Double = sigmoid(w1 * x + w2 * y + b)

    fun classify(x: Double, y: Double, threshold: Double = 0.5): Int =
        if (probability(x, y) >= threshold) 1 else 0

    fun loss(points: List<DataPoint2D>): Double {
        if (points.isEmpty()) return 0.0
        return points.sumOf { binaryCrossEntropy(it.label.toDouble(), probability(it.x, it.y)) } / points.size
    }

    fun accuracy(points: List<DataPoint2D>, threshold: Double = 0.5): Double {
        if (points.isEmpty()) return 0.0
        return points.count { classify(it.x, it.y, threshold) == it.label }.toDouble() / points.size
    }

    fun stepGradientDescent(points: List<DataPoint2D>, learningRate: Double): LogisticRegressionModel {
        if (points.isEmpty()) return this
        val n = points.size.toDouble()
        var dw1 = 0.0; var dw2 = 0.0; var db = 0.0
        for (p in points) {
            val err = probability(p.x, p.y) - p.label.toDouble()
            dw1 += err * p.x / n
            dw2 += err * p.y / n
            db += err / n
        }
        return LogisticRegressionModel(w1 - learningRate * dw1, w2 - learningRate * dw2, b - learningRate * db)
    }
}

// 3. K-Nearest Neighbors
enum class DistanceMetric { EUCLIDEAN, MANHATTAN }

data class NeighborResult(
    val point: DataPoint2D,
    val distance: Double
)

data class KnnPrediction(
    val predictedClass: Int,
    val neighbors: List<NeighborResult>,
    val voteCounts: Map<Int, Int>
)

fun knnPredict(
    train: List<DataPoint2D>,
    queryX: Double,
    queryY: Double,
    k: Int,
    metric: DistanceMetric = DistanceMetric.EUCLIDEAN
): MathResult<KnnPrediction> {
    if (train.isEmpty()) return MathResult.Err("empty_dataset", "No training points available.")
    val safeK = k.coerceIn(1, train.size)
    val neighbors = train.map { pt ->
        val dist = when (metric) {
            DistanceMetric.EUCLIDEAN -> sqrt((pt.x - queryX) * (pt.x - queryX) + (pt.y - queryY) * (pt.y - queryY))
            DistanceMetric.MANHATTAN -> abs(pt.x - queryX) + abs(pt.y - queryY)
        }
        NeighborResult(pt, dist)
    }.sortedBy { it.distance }.take(safeK)
    val votes = neighbors.groupingBy { it.point.label }.eachCount()
    val predicted = votes.entries.sortedWith(
        compareByDescending<Map.Entry<Int, Int>> { it.value }
            .thenBy { entry -> neighbors.filter { it.point.label == entry.key }.minOf { it.distance } }
    ).first().key
    return MathResult.Ok(KnnPrediction(predicted, neighbors, votes))
}

// 4. K-Means Clustering
data class KMeansState(
    val points: List<DataPoint2D>,
    val centroids: List<Vec2>,
    val assignments: List<Int>,
    val iteration: Int,
    val converged: Boolean,
    val inertia: Double
) {
    companion object {
        fun init(points: List<DataPoint2D>, k: Int, seed: Long = 42L): KMeansState {
            val safeK = k.coerceIn(1, max(1, points.size))
            if (points.isEmpty()) {
                return KMeansState(emptyList(), emptyList(), emptyList(), 0, true, 0.0)
            }
            val rng = Random(seed)
            val shuffled = points.shuffled(rng)
            val centroids = shuffled.take(safeK).map { Vec2(it.x, it.y) }
            val assignments = assignPoints(points, centroids)
            return KMeansState(
                points = points,
                centroids = centroids,
                assignments = assignments,
                iteration = 0,
                converged = false,
                inertia = computeInertia(points, centroids, assignments)
            )
        }

        private fun assignPoints(points: List<DataPoint2D>, centroids: List<Vec2>): List<Int> =
            points.map { p ->
                val v = Vec2(p.x, p.y)
                centroids.indices.minByOrNull { c ->
                    val dx = v.x - centroids[c].x
                    val dy = v.y - centroids[c].y
                    dx * dx + dy * dy
                } ?: 0
            }

        private fun computeInertia(points: List<DataPoint2D>, centroids: List<Vec2>, assignments: List<Int>): Double {
            var sum = 0.0
            for (i in points.indices) {
                val c = centroids[assignments[i]]
                val dx = points[i].x - c.x
                val dy = points[i].y - c.y
                sum += dx * dx + dy * dy
            }
            return sum
        }
    }

    fun step(): KMeansState {
        if (points.isEmpty() || centroids.isEmpty()) return copy(converged = true)
        val newCentroids = centroids.indices.map { c ->
            val members = points.indices.filter { assignments[it] == c }.map { points[it] }
            if (members.isEmpty()) centroids[c]
            else Vec2(members.map { it.x }.average(), members.map { it.y }.average())
        }
        val newAssignments = assignPoints(points, newCentroids)
        val moved = centroids.indices.any {
            centroids[it].distanceTo(newCentroids[it]) > 1e-6
        }
        val sameAssign = newAssignments == assignments
        return KMeansState(
            points = points,
            centroids = newCentroids,
            assignments = newAssignments,
            iteration = iteration + 1,
            converged = !moved && sameAssign,
            inertia = computeInertia(points, newCentroids, newAssignments)
        )
    }
}

// 5. Decision Tree impurity & split metrics
fun giniImpurity(labels: List<Int>): Double {
    if (labels.isEmpty()) return 0.0
    val n = labels.size.toDouble()
    val counts = labels.groupingBy { it }.eachCount().values
    return 1.0 - counts.sumOf { (it / n) * (it / n) }
}

fun entropy(labels: List<Int>): Double {
    if (labels.isEmpty()) return 0.0
    val n = labels.size.toDouble()
    val counts = labels.groupingBy { it }.eachCount().values
    return -counts.sumOf {
        val p = it / n
        if (p <= 0.0) 0.0 else p * (ln(p) / ln(2.0))
    }
}

data class TreeSplit(
    val featureAxis: Int, // 0 = x, 1 = y
    val threshold: Double,
    val parentGini: Double,
    val leftGini: Double,
    val rightGini: Double,
    val infoGainEntropy: Double,
    val leftCounts: Map<Int, Int>,
    val rightCounts: Map<Int, Int>
)

fun evaluateSplit(points: List<DataPoint2D>, featureAxis: Int, threshold: Double): TreeSplit {
    val allLabels = points.map { it.label }
    val left = points.filter { (if (featureAxis == 0) it.x else it.y) <= threshold }.map { it.label }
    val right = points.filter { (if (featureAxis == 0) it.x else it.y) > threshold }.map { it.label }
    val n = max(1, points.size).toDouble()
    val parentEnt = entropy(allLabels)
    val childEnt = (left.size / n) * entropy(left) + (right.size / n) * entropy(right)
    return TreeSplit(
        featureAxis = featureAxis,
        threshold = threshold,
        parentGini = giniImpurity(allLabels),
        leftGini = giniImpurity(left),
        rightGini = giniImpurity(right),
        infoGainEntropy = (parentEnt - childEnt).coerceAtLeast(0.0),
        leftCounts = left.groupingBy { it }.eachCount(),
        rightCounts = right.groupingBy { it }.eachCount()
    )
}

fun findBestSplit(points: List<DataPoint2D>): TreeSplit {
    var best = evaluateSplit(points, 0, points.map { it.x }.average())
    for (axis in 0..1) {
        val coords = points.map { if (axis == 0) it.x else it.y }.sorted().distinct()
        for (i in 0 until coords.size - 1) {
            val mid = (coords[i] + coords[i + 1]) / 2.0
            val candidate = evaluateSplit(points, axis, mid)
            if (candidate.infoGainEntropy > best.infoGainEntropy) best = candidate
        }
    }
    return best
}

// 6. Simple Naive Bayes (word-bag spam/ham example)
data class NaiveBayesResult(
    val priorSpam: Double,
    val priorHam: Double,
    val likelihoodSpam: Double,
    val likelihoodHam: Double,
    val posteriorSpam: Double,
    val posteriorHam: Double,
    val predictedLabel: String
)

object SimpleSpamNaiveBayes {
    // Small transparent counts for educational inspection (Laplace smoothing alpha=1)
    private val spamTotal = 6.0
    private val hamTotal = 6.0
    private val spamWordCounts = mapOf("free" to 5, "win" to 4, "offer" to 4, "urgent" to 3, "meeting" to 0, "lesson" to 0)
    private val hamWordCounts = mapOf("free" to 1, "win" to 0, "offer" to 1, "urgent" to 1, "meeting" to 5, "lesson" to 4)
    val vocabulary = listOf("free", "win", "offer", "urgent", "meeting", "lesson")

    fun classify(selectedWords: Set<String>): NaiveBayesResult {
        val pSpam = spamTotal / (spamTotal + hamTotal)
        val pHam = hamTotal / (spamTotal + hamTotal)
        var likeS = 1.0
        var likeH = 1.0
        for (w in selectedWords) {
            likeS *= ((spamWordCounts[w] ?: 0) + 1.0) / (spamTotal + 2.0)
            likeH *= ((hamWordCounts[w] ?: 0) + 1.0) / (hamTotal + 2.0)
        }
        val numS = pSpam * likeS
        val numH = pHam * likeH
        val denom = numS + numH
        val postS = if (denom < MATH_EPS) 0.5 else numS / denom
        val postH = 1.0 - postS
        return NaiveBayesResult(pSpam, pHam, likeS, likeH, postS, postH, if (postS >= 0.5) "Spam" else "Normal")
    }
}
