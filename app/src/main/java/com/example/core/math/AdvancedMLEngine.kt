package com.example.core.math

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

// =========================================================================
// 1. PCA & Jacobi Eigenvalue Decomposition for N×N Real Symmetric Matrices
// =========================================================================

data class PcaResult(
    val mean: List<Double>,
    val std: List<Double>,
    val covarianceMatrix: List<List<Double>>,
    val eigenvalues: List<Double>,
    val eigenvectors: List<List<Double>>, // each element is a column eigenvector of length d
    val explainedVarianceRatio: List<Double>,
    val cumulativeVarianceRatio: List<Double>,
    val projected: List<List<Double>>,
    val reconstructed: List<List<Double>>,
    val reconstructionMse: Double
)

object AdvancedMLEngine {

    /**
     * Exact iterative Jacobi eigenvalue solver for real symmetric matrices.
     * Returns sorted (eigenvalue desc, unit eigenvector) pairs.
     */
    fun jacobiEigenSymmetric(matrix: List<List<Double>>, maxIter: Int = 200, tol: Double = 1e-10): List<Pair<Double, List<Double>>> {
        val n = matrix.size
        if (n == 0) return emptyList()
        val a = Array(n) { r -> DoubleArray(n) { c -> matrix[r][c] } }
        val v = Array(n) { r -> DoubleArray(n) { c -> if (r == c) 1.0 else 0.0 } }

        for (iter in 0 until maxIter) {
            var p = 0; var q = 1; var maxOff = 0.0
            for (i in 0 until n) {
                for (j in i + 1 until n) {
                    val valAbs = abs(a[i][j])
                    if (valAbs > maxOff) {
                        maxOff = valAbs; p = i; q = j
                    }
                }
            }
            if (maxOff < tol || n < 2) break

            val app = a[p][p]; val aqq = a[q][q]; val apq = a[p][q]
            val theta = 0.5 * atan2(2.0 * apq, aqq - app)
            val c = cos(theta)
            val s = sin(theta)

            for (i in 0 until n) {
                if (i != p && i != q) {
                    val aip = a[i][p]; val aiq = a[i][q]
                    a[i][p] = c * aip - s * aiq
                    a[p][i] = a[i][p]
                    a[i][q] = s * aip + c * aiq
                    a[q][i] = a[i][q]
                }
            }
            a[p][p] = c * c * app - 2.0 * s * c * apq + s * s * aqq
            a[q][q] = s * s * app + 2.0 * s * c * apq + c * c * aqq
            a[p][q] = 0.0
            a[q][p] = 0.0

            for (i in 0 until n) {
                val vip = v[i][p]; val viq = v[i][q]
                v[i][p] = c * vip - s * viq
                v[i][q] = s * vip + c * viq
            }
        }

        return (0 until n).map { j ->
            val vec = (0 until n).map { i -> v[i][j] }
            a[j][j].coerceAtLeast(0.0) to vec
        }.sortedByDescending { it.first }
    }

    fun computePca(data: List<List<Double>>, numComponents: Int, standardize: Boolean = false): PcaResult {
        if (data.isEmpty() || data[0].isEmpty()) {
            return PcaResult(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), 0.0)
        }
        val n = data.size
        val d = data[0].size
        val k = numComponents.coerceIn(1, d)

        val means = List(d) { j -> data.map { it[j] }.average() }
        val stds = List(d) { j ->
            val v = data.map { (it[j] - means[j]).pow(2) }.average()
            sqrt(v).let { if (it < 1e-12) 1.0 else it }
        }
        val norm = data.map { row ->
            List(d) { j ->
                val centered = row[j] - means[j]
                if (standardize) centered / stds[j] else centered
            }
        }

        val denom = (n - 1).coerceAtLeast(1).toDouble()
        val cov = List(d) { r ->
            List(d) { c ->
                var acc = 0.0
                for (i in 0 until n) acc += norm[i][r] * norm[i][c]
                acc / denom
            }
        }

        val eigen = jacobiEigenSymmetric(cov)
        val evals = eigen.map { it.first }
        val evecs = eigen.map { it.second }
        val totalVar = evals.sum().coerceAtLeast(1e-12)
        val ratios = evals.map { it / totalVar }
        var cum = 0.0
        val cumRatios = ratios.map { cum += it; cum.coerceAtMost(1.0) }

        val topVecs = evecs.take(k)
        val projected = norm.map { row ->
            topVecs.map { pc -> row.indices.sumOf { j -> row[j] * pc[j] } }
        }
        val reconstructedNorm = projected.map { z ->
            List(d) { j -> topVecs.indices.sumOf { c -> z[c] * topVecs[c][j] } }
        }
        val reconstructed = reconstructedNorm.map { row ->
            List(d) { j ->
                if (standardize) row[j] * stds[j] + means[j] else row[j] + means[j]
            }
        }
        var mse = 0.0
        for (i in 0 until n) {
            for (j in 0 until d) {
                val diff = data[i][j] - reconstructed[i][j]
                mse += diff * diff
            }
        }
        mse /= (n * d).coerceAtLeast(1)

        return PcaResult(means, stds, cov, evals, evecs, ratios, cumRatios, projected, reconstructed, mse)
    }

    // =========================================================================
    // 2. Model Evaluation & Diagnostics
    // =========================================================================

    data class ClassificationMetrics(
        val tp: Int, val fp: Int, val tn: Int, val fn: Int,
        val accuracy: Double, val precision: Double, val recall: Double,
        val specificity: Double, val f1: Double, val balancedAccuracy: Double
    )

    fun confusionMetrics(tp: Int, fp: Int, tn: Int, fn: Int): ClassificationMetrics {
        val total = (tp + fp + tn + fn).coerceAtLeast(1).toDouble()
        val acc = (tp + tn) / total
        val prec = if (tp + fp == 0) 0.0 else tp.toDouble() / (tp + fp)
        val rec = if (tp + fn == 0) 0.0 else tp.toDouble() / (tp + fn)
        val spec = if (tn + fp == 0) 0.0 else tn.toDouble() / (tn + fp)
        val f1 = if (prec + rec < 1e-12) 0.0 else 2.0 * prec * rec / (prec + rec)
        val bal = (rec + spec) / 2.0
        return ClassificationMetrics(tp, fp, tn, fn, acc, prec, rec, spec, f1, bal)
    }

    data class RocPoint(val threshold: Double, val fpr: Double, val tpr: Double, val precision: Double)

    fun computeRocAndPr(yTrue: List<Int>, scores: List<Double>, steps: Int = 25): Pair<List<RocPoint>, Double> {
        val pts = (0..steps).map { s ->
            val th = s.toDouble() / steps
            var tp = 0; var fp = 0; var tn = 0; var fn = 0
            for (i in yTrue.indices) {
                val pred = if (scores[i] >= th) 1 else 0
                when {
                    yTrue[i] == 1 && pred == 1 -> tp++
                    yTrue[i] == 0 && pred == 1 -> fp++
                    yTrue[i] == 0 && pred == 0 -> tn++
                    else -> fn++
                }
            }
            val tpr = if (tp + fn == 0) 0.0 else tp.toDouble() / (tp + fn)
            val fpr = if (fp + tn == 0) 0.0 else fp.toDouble() / (fp + tn)
            val prec = if (tp + fp == 0) 1.0 else tp.toDouble() / (tp + fp)
            RocPoint(th, fpr, tpr, prec)
        }.sortedWith(compareBy<RocPoint> { it.fpr }.thenBy { it.tpr })

        var auc = 0.0
        for (i in 1 until pts.size) {
            val dx = pts[i].fpr - pts[i - 1].fpr
            val avgY = (pts[i].tpr + pts[i - 1].tpr) / 2.0
            auc += dx * avgY
        }
        return pts to auc.coerceIn(0.0, 1.0)
    }

    data class RegressionDiagnostics(
        val mae: Double, val mse: Double, val rmse: Double, val r2: Double, val residuals: List<Double>
    )

    fun regressionMetrics(yTrue: List<Double>, yPred: List<Double>): RegressionDiagnostics {
        if (yTrue.isEmpty()) return RegressionDiagnostics(0.0, 0.0, 0.0, 0.0, emptyList())
        val n = yTrue.size
        val res = (0 until n).map { yTrue[it] - yPred[it] }
        val mae = res.map { abs(it) }.average()
        val mse = res.map { it * it }.average()
        val rmse = sqrt(mse)
        val meanY = yTrue.average()
        val ssTot = yTrue.sumOf { (it - meanY).pow(2) }
        val ssRes = res.sumOf { it * it }
        val r2 = if (ssTot < 1e-12) 0.0 else 1.0 - ssRes / ssTot
        return RegressionDiagnostics(mae, mse, rmse, r2, res)
    }

    data class PolyFitResult(val degree: Int, val trainMse: Double, val valMse: Double, val predict: (Double) -> Double)

    fun fitPolynomialComplexity(degree: Int): PolyFitResult {
        val rng = Random(42)
        val trainPts = (-10..10 step 2).map { i ->
            val x = i / 10.0
            x to (sin(x * Math.PI) + (rng.nextDouble() - 0.5) * 0.25)
        }
        val valPts = (-9..9 step 2).map { i ->
            val x = i / 10.0
            x to (sin(x * Math.PI) + (rng.nextDouble() - 0.5) * 0.25)
        }
        val d = degree.coerceIn(1, 9)
        // Ridge normal equations (X^T X + λI) w = X^T y
        val m = d + 1
        val xtx = MutableList(m) { r -> MutableList(m) { c -> if (r == c && r > 0) 1e-5 else 0.0 } }
        val xty = MutableList(m) { 0.0 }
        for ((x, y) in trainPts) {
            val phi = List(m) { p -> x.pow(p) }
            for (r in 0 until m) {
                xty[r] += phi[r] * y
                for (c in 0 until m) xtx[r][c] += phi[r] * phi[c]
            }
        }
        val w = solveLinearSystem(xtx, xty) ?: List(m) { 0.0 }
        val fn: (Double) -> Double = { x -> w.indices.sumOf { p -> w[p] * x.pow(p) } }
        val trainMse = trainPts.map { (x, y) -> (fn(x) - y).pow(2) }.average()
        val valMse = valPts.map { (x, y) -> (fn(x) - y).pow(2) }.average()
        return PolyFitResult(d, trainMse, valMse, fn)
    }

    private fun solveLinearSystem(a: List<List<Double>>, b: List<Double>): List<Double>? {
        val n = b.size
        val aug = Array(n) { r -> DoubleArray(n + 1) { c -> if (c < n) a[r][c] else b[r] } }
        for (col in 0 until n) {
            var pivot = col
            for (r in col + 1 until n) if (abs(aug[r][col]) > abs(aug[pivot][col])) pivot = r
            if (abs(aug[pivot][col]) < 1e-12) return null
            val tmp = aug[col]; aug[col] = aug[pivot]; aug[pivot] = tmp
            val div = aug[col][col]
            for (j in col..n) aug[col][j] /= div
            for (r in 0 until n) if (r != col) {
                val factor = aug[r][col]
                for (j in col..n) aug[r][j] -= factor * aug[col][j]
            }
        }
        return (0 until n).map { aug[it][n] }
    }

    fun kFoldIndices(n: Int, k: Int): List<Pair<List<Int>, List<Int>>> {
        val safeK = k.coerceIn(2, n.coerceAtLeast(2))
        val indices = (0 until n).toList()
        return (0 until safeK).map { fold ->
            val valIdx = indices.filter { it % safeK == fold }
            val trainIdx = indices.filter { it % safeK != fold }
            trainIdx to valIdx
        }
    }

    // =========================================================================
    // 3. Feature Engineering & Data Preprocessing
    // =========================================================================

    enum class ImputeStrategy { DROP, MEAN, MEDIAN }

    fun imputeColumn(values: List<Double?>, strategy: ImputeStrategy): List<Double> {
        val present = values.filterNotNull()
        if (present.isEmpty()) return if (strategy == ImputeStrategy.DROP) emptyList() else values.map { 0.0 }
        return when (strategy) {
            ImputeStrategy.DROP -> present
            ImputeStrategy.MEAN -> {
                val m = present.average()
                values.map { it ?: m }
            }
            ImputeStrategy.MEDIAN -> {
                val sorted = present.sorted()
                val mid = sorted.size / 2
                val med = if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2.0
                values.map { it ?: med }
            }
        }
    }

    fun minMaxScale(values: List<Double>): List<Double> {
        val mn = values.minOrNull() ?: return values
        val mx = values.maxOrNull() ?: return values
        val span = (mx - mn).let { if (it < 1e-12) 1.0 else it }
        return values.map { (it - mn) / span }
    }

    fun zScoreScale(values: List<Double>): List<Double> {
        if (values.isEmpty()) return emptyList()
        val m = values.average()
        val sd = sqrt(values.map { (it - m).pow(2) }.average()).let { if (it < 1e-12) 1.0 else it }
        return values.map { (it - m) / sd }
    }

    fun oneHotEncode(categories: List<String>): Pair<List<String>, List<List<Int>>> {
        val unique = categories.distinct().sorted()
        val rows = categories.map { cat -> unique.map { if (it == cat) 1 else 0 } }
        return unique to rows
    }

    fun ordinalEncode(categories: List<String>): Pair<Map<String, Int>, List<Int>> {
        val unique = categories.distinct().sorted()
        val map = unique.withIndex().associate { (i, c) -> c to i }
        return map to categories.map { map[it] ?: 0 }
    }

    data class OutlierReport(val indices: List<Int>, val lowerBound: Double, val upperBound: Double)

    fun detectOutliersIqr(values: List<Double>, k: Double = 1.5): OutlierReport {
        if (values.size < 4) return OutlierReport(emptyList(), 0.0, 0.0)
        val sorted = values.sorted()
        val q1 = sorted[sorted.size / 4]
        val q3 = sorted[(sorted.size * 3) / 4]
        val iqr = q3 - q1
        val lo = q1 - k * iqr
        val hi = q3 + k * iqr
        val idx = values.indices.filter { values[it] < lo || values[it] > hi }
        return OutlierReport(idx, lo, hi)
    }

    fun detectOutliersZScore(values: List<Double>, threshold: Double = 2.0): OutlierReport {
        if (values.isEmpty()) return OutlierReport(emptyList(), 0.0, 0.0)
        val m = values.average()
        val sd = sqrt(values.map { (it - m).pow(2) }.average()).let { if (it < 1e-12) 1.0 else it }
        val idx = values.indices.filter { abs((values[it] - m) / sd) > threshold }
        return OutlierReport(idx, m - threshold * sd, m + threshold * sd)
    }

    // =========================================================================
    // 4. Explainable AI: Linear Attribution, Tree Path, Permutation, PDP, Shapley
    // =========================================================================

    data class FeatureAttribution(val name: String, val value: Double, val contribution: Double)

    fun linearContributions(featureNames: List<String>, weights: List<Double>, x: List<Double>, bias: Double): List<FeatureAttribution> {
        val items = featureNames.indices.map { i ->
            FeatureAttribution(featureNames[i], x[i], weights[i] * x[i])
        }.toMutableList()
        items.add(FeatureAttribution("Bias", 1.0, bias))
        return items
    }

    /**
     * Exact Shapley-value attribution for small linear/non-linear models (n <= 6 features).
     * Clearly scoped for educational interpretability.
     */
    fun exactShapleyValues(
        featureNames: List<String>,
        x: List<Double>,
        baseline: List<Double>,
        model: (List<Double>) -> Double
    ): List<FeatureAttribution> {
        val n = min(featureNames.size, 6)
        val fact = IntArray(n + 1) { 1 }
        for (i in 1..n) fact[i] = fact[i - 1] * i
        val totalMasks = 1 shl n
        val cache = DoubleArray(totalMasks) { mask ->
            val input = List(n) { j -> if ((mask and (1 shl j)) != 0) x[j] else baseline[j] }
            model(input)
        }
        return (0 until n).map { i ->
            var phi = 0.0
            for (mask in 0 until totalMasks) {
                if ((mask and (1 shl i)) == 0) {
                    val sSize = Integer.bitCount(mask)
                    val w = fact[sSize].toDouble() * fact[n - sSize - 1] / fact[n]
                    phi += w * (cache[mask or (1 shl i)] - cache[mask])
                }
            }
            FeatureAttribution(featureNames[i], x[i], phi)
        }
    }

    fun permutationImportance(
        dataset: List<Pair<List<Double>, Double>>,
        featureNames: List<String>,
        model: (List<Double>) -> Double
    ): List<Pair<String, Double>> {
        if (dataset.isEmpty()) return emptyList()
        val baseMse = dataset.map { (x, y) -> (model(x) - y).pow(2) }.average()
        val rng = Random(123)
        return featureNames.indices.map { fIdx ->
            val shuffledCol = dataset.map { it.first[fIdx] }.shuffled(rng)
            val permMse = dataset.indices.map { i ->
                val xCopy = dataset[i].first.toMutableList()
                xCopy[fIdx] = shuffledCol[i]
                (model(xCopy) - dataset[i].second).pow(2)
            }.average()
            featureNames[fIdx] to max(0.0, permMse - baseMse)
        }.sortedByDescending { it.second }
    }

    fun partialDependence(
        dataset: List<List<Double>>,
        featureIndex: Int,
        grid: List<Double>,
        model: (List<Double>) -> Double
    ): List<Pair<Double, Double>> {
        if (dataset.isEmpty()) return emptyList()
        return grid.map { gv ->
            val avg = dataset.map { row ->
                val mod = row.toMutableList()
                mod[featureIndex] = gv
                model(mod)
            }.average()
            gv to avg
        }
    }
}
