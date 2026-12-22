package com.example.core.math

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

enum class ExploreFunction(val label: String, val formula: String, val derivativeFormula: String) {
    QUADRATIC("Quadratic", "f(x) = x² - 2x + 1", "f'(x) = 2x - 2"),
    CUBIC_WELL("Double Well", "f(x) = 0.25x⁴ - x² + 0.5x", "f'(x) = x³ - 2x + 0.5"),
    SINE_WAVE("Damped Wave", "f(x) = x²/6 + sin(2x)", "f'(x) = x/3 + 2cos(2x)"),
    STEEP_BOWL("Steep Bowl", "f(x) = 2x²", "f'(x) = 4x");

    fun eval(x: Double): Double = when (this) {
        QUADRATIC -> (x - 1.0) * (x - 1.0)
        CUBIC_WELL -> 0.25 * x * x * x * x - x * x + 0.5 * x
        SINE_WAVE -> (x * x) / 6.0 + kotlin.math.sin(2.0 * x)
        STEEP_BOWL -> 2.0 * x * x
    }

    fun derivative(x: Double): Double = when (this) {
        QUADRATIC -> 2.0 * (x - 1.0)
        CUBIC_WELL -> x * x * x - 2.0 * x + 0.5
        SINE_WAVE -> x / 3.0 + 2.0 * cos(2.0 * x)
        STEEP_BOWL -> 4.0 * x
    }
}

/** Numerical central finite difference check: (f(x+h) - f(x-h)) / (2h). */
fun numericalDerivative(h: Double = 1e-6, x: Double, f: (Double) -> Double): Double =
    (f(x + h) - f(x - h)) / (2.0 * h)

data class GdStep(
    val step: Int,
    val x: Double,
    val fx: Double,
    val slope: Double
)

fun runGradientDescent1D(
    fn: ExploreFunction,
    startX: Double,
    learningRate: Double,
    steps: Int
): List<GdStep> {
    val trace = mutableListOf<GdStep>()
    var x = startX
    for (i in 0..steps) {
        val fx = fn.eval(x)
        val g = fn.derivative(x)
        trace.add(GdStep(i, x, fx, g))
        if (!fx.isFinite() || !g.isFinite() || abs(x) > 1e5) break
        x -= learningRate * g
    }
    return trace
}

data class DescriptiveStats(
    val count: Int,
    val mean: Double,
    val median: Double,
    val mode: List<Double>,
    val min: Double,
    val max: Double,
    val range: Double,
    val populationVariance: Double,
    val sampleVariance: Double,
    val populationStdDev: Double,
    val sampleStdDev: Double,
    val q1: Double,
    val q3: Double,
    val iqr: Double,
    val outliers: List<Double>
)

fun percentile(sorted: List<Double>, p: Double): Double {
    if (sorted.isEmpty()) return 0.0
    if (sorted.size == 1) return sorted[0]
    val clamped = p.coerceIn(0.0, 100.0)
    val index = (clamped / 100.0) * (sorted.size - 1)
    val lo = kotlin.math.floor(index).toInt()
    val hi = kotlin.math.ceil(index).toInt()
    val frac = index - lo
    return sorted[lo] * (1.0 - frac) + sorted[hi] * frac
}

fun computeStats(values: List<Double>): MathResult<DescriptiveStats> {
    val clean = values.filter { it.isFinite() }
    if (clean.isEmpty()) {
        return MathResult.Err("empty_dataset", "Cannot compute statistics on an empty dataset.")
    }
    val sorted = clean.sorted()
    val n = sorted.size
    val mean = sorted.sum() / n
    val median = percentile(sorted, 50.0)
    val q1 = percentile(sorted, 25.0)
    val q3 = percentile(sorted, 75.0)
    val iqr = q3 - q1
    val lowerFence = q1 - 1.5 * iqr
    val upperFence = q3 + 1.5 * iqr
    val outliers = sorted.filter { it < lowerFence || it > upperFence }

    val freq = sorted.groupingBy { kotlin.math.round(it * 100.0) / 100.0 }.eachCount()
    val maxFreq = freq.values.maxOrNull() ?: 1
    val mode = if (maxFreq == 1 && n > 1) emptyList() else freq.filterValues { it == maxFreq }.keys.sorted()

    val sqSum = sorted.sumOf { (it - mean) * (it - mean) }
    val popVar = sqSum / n
    val sampleVar = if (n > 1) sqSum / (n - 1) else 0.0

    return MathResult.Ok(
        DescriptiveStats(
            count = n,
            mean = mean,
            median = median,
            mode = mode,
            min = sorted.first(),
            max = sorted.last(),
            range = sorted.last() - sorted.first(),
            populationVariance = popVar,
            sampleVariance = sampleVar,
            populationStdDev = sqrt(popVar),
            sampleStdDev = sqrt(sampleVar),
            q1 = q1,
            q3 = q3,
            iqr = iqr,
            outliers = outliers
        )
    )
}

fun minMaxNormalize(values: List<Double>): MathResult<List<Double>> {
    if (values.isEmpty()) return MathResult.Err("empty_dataset", "Dataset is empty.")
    val min = values.min()
    val max = values.max()
    val span = max - min
    if (span < MATH_EPS) return MathResult.Err("zero_variance", "All values are identical (range = 0).")
    return MathResult.Ok(values.map { (it - min) / span })
}

fun zScoreStandardize(values: List<Double>): MathResult<List<Double>> {
    val statsRes = computeStats(values)
    if (statsRes is MathResult.Err) return statsRes
    val stats = (statsRes as MathResult.Ok).value
    if (stats.populationStdDev < MATH_EPS) {
        return MathResult.Err("zero_variance", "Standard deviation is 0; cannot standardize.")
    }
    return MathResult.Ok(values.map { (it - stats.mean) / stats.populationStdDev })
}

fun covariance(xs: List<Double>, ys: List<Double>, sample: Boolean = true): MathResult<Double> {
    if (xs.size != ys.size) return MathResult.Err("dim_mismatch", "Lists must have equal length.")
    val n = xs.size
    if (n < if (sample) 2 else 1) return MathResult.Err("insufficient_samples", "Not enough data points.")
    val mx = xs.average()
    val my = ys.average()
    var sum = 0.0
    for (i in 0 until n) sum += (xs[i] - mx) * (ys[i] - my)
    return MathResult.Ok(sum / (if (sample) n - 1 else n))
}

fun pearsonCorrelation(xs: List<Double>, ys: List<Double>): MathResult<Double> {
    if (xs.size != ys.size) return MathResult.Err("dim_mismatch", "Lists must have equal length.")
    if (xs.size < 2) return MathResult.Err("insufficient_samples", "Need at least 2 points for correlation.")
    val mx = xs.average()
    val my = ys.average()
    var num = 0.0; var dx2 = 0.0; var dy2 = 0.0
    for (i in xs.indices) {
        val dx = xs[i] - mx
        val dy = ys[i] - my
        num += dx * dy
        dx2 += dx * dx
        dy2 += dy * dy
    }
    val denom = sqrt(dx2 * dy2)
    if (denom < MATH_EPS) return MathResult.Err("zero_variance", "Correlation is undefined when a variable is constant.")
    return MathResult.Ok((num / denom).coerceIn(-1.0, 1.0))
}

// Probability Distributions
fun normalPdf(x: Double, mean: Double, stdDev: Double): Double {
    val s = stdDev.coerceAtLeast(1e-6)
    val z = (x - mean) / s
    return (1.0 / (s * sqrt(2.0 * PI))) * exp(-0.5 * z * z)
}

fun uniformPdf(x: Double, a: Double, b: Double): Double {
    if (b <= a) return 0.0
    return if (x in a..b) 1.0 / (b - a) else 0.0
}

fun bernoulliPmf(k: Int, p: Double): Double {
    val cp = p.coerceIn(0.0, 1.0)
    return when (k) {
        1 -> cp
        0 -> 1.0 - cp
        else -> 0.0
    }
}

private fun logFactorial(n: Int): Double {
    var s = 0.0
    for (i in 2..n) s += ln(i.toDouble())
    return s
}

fun binomialPmf(k: Int, n: Int, p: Double): Double {
    if (n < 0 || k < 0 || k > n) return 0.0
    val cp = p.coerceIn(0.0, 1.0)
    if (cp == 0.0) return if (k == 0) 1.0 else 0.0
    if (cp == 1.0) return if (k == n) 1.0 else 0.0
    val logC = logFactorial(n) - logFactorial(k) - logFactorial(n - k)
    return exp(logC + k * ln(cp) + (n - k) * ln(1.0 - cp))
}

/** Bayes Theorem: P(A|B) = P(B|A)*P(A) / [P(B|A)*P(A) + P(B|notA)*(1-P(A))] */
fun bayesPosterior(prior: Double, sensitivity: Double, falsePositiveRate: Double): Double {
    val pA = prior.coerceIn(0.0, 1.0)
    val num = sensitivity * pA
    val denom = num + falsePositiveRate * (1.0 - pA)
    return if (denom < MATH_EPS) 0.0 else (num / denom).coerceIn(0.0, 1.0)
}
