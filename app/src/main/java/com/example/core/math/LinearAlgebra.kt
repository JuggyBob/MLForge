package com.example.core.math

import com.example.core.localization.AppLanguage
import com.example.core.localization.trFmt
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.sqrt

const val MATH_EPS = 1e-9

sealed class MathResult<out T> {
    data class Ok<T>(val value: T) : MathResult<T>()
    data class Err(val code: String, val message: String) : MathResult<Nothing>()
}

data class Vec2(val x: Double, val y: Double) {
    operator fun plus(other: Vec2): Vec2 = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2): Vec2 = Vec2(x - other.x, y - other.y)
    operator fun times(scalar: Double): Vec2 = Vec2(x * scalar, y * scalar)

    fun dot(other: Vec2): Double = x * other.x + y * other.y
    fun magnitude(): Double = sqrt(x * x + y * y)
    fun manhattanNorm(): Double = abs(x) + abs(y)
    fun distanceTo(other: Vec2): Double = (this - other).magnitude()
    fun manhattanDistanceTo(other: Vec2): Double = abs(x - other.x) + abs(y - other.y)

    fun normalize(): MathResult<Vec2> {
        val mag = magnitude()
        if (mag < MATH_EPS) {
            return MathResult.Err("zero_vector", "Cannot normalize the zero vector (0, 0).")
        }
        return MathResult.Ok(Vec2(x / mag, y / mag))
    }

    fun angleRad(other: Vec2): MathResult<Double> {
        val denom = magnitude() * other.magnitude()
        if (denom < MATH_EPS) {
            return MathResult.Err("zero_vector", "Angle is undefined when a vector has zero length.")
        }
        val cosTheta = (dot(other) / denom).coerceIn(-1.0, 1.0)
        return MathResult.Ok(acos(cosTheta))
    }

    fun angleDeg(other: Vec2): MathResult<Double> = when (val r = angleRad(other)) {
        is MathResult.Ok -> MathResult.Ok(r.value * 180.0 / PI)
        is MathResult.Err -> r
    }

    /** Projects this vector onto [onto]. Returns projection vector and orthogonal remainder. */
    fun projectOnto(onto: Vec2): MathResult<ProjectionResult> {
        val denom = onto.dot(onto)
        if (denom < MATH_EPS) {
            return MathResult.Err("zero_vector", "Cannot project onto the zero vector.")
        }
        val scalar = dot(onto) / denom
        val proj = onto * scalar
        val ortho = this - proj
        return MathResult.Ok(ProjectionResult(scalar, proj, ortho))
    }
}

data class ProjectionResult(
    val scalarFactor: Double,
    val projection: Vec2,
    val orthogonalComponent: Vec2
)

data class Vec(val components: List<Double>) {
    val size: Int get() = components.size

    fun add(other: Vec): MathResult<Vec> {
        if (size != other.size) {
            return MathResult.Err("dim_mismatch", "Vector dimensions must match ($size vs ${other.size}).")
        }
        return MathResult.Ok(Vec(components.indices.map { components[it] + other.components[it] }))
    }

    fun sub(other: Vec): MathResult<Vec> {
        if (size != other.size) {
            return MathResult.Err("dim_mismatch", "Vector dimensions must match ($size vs ${other.size}).")
        }
        return MathResult.Ok(Vec(components.indices.map { components[it] - other.components[it] }))
    }

    fun scale(scalar: Double): Vec = Vec(components.map { it * scalar })

    fun dot(other: Vec): MathResult<Double> {
        if (size != other.size) {
            return MathResult.Err("dim_mismatch", "Vector dimensions must match ($size vs ${other.size}).")
        }
        var sum = 0.0
        for (i in components.indices) sum += components[i] * other.components[i]
        return MathResult.Ok(sum)
    }

    fun l2Norm(): Double = sqrt(components.sumOf { it * it })
    fun l1Norm(): Double = components.sumOf { abs(it) }

    fun normalize(): MathResult<Vec> {
        val norm = l2Norm()
        if (norm < MATH_EPS) {
            return MathResult.Err("zero_vector", "Cannot normalize a zero-length vector.")
        }
        return MathResult.Ok(Vec(components.map { it / norm }))
    }
}

data class Matrix(val rows: Int, val cols: Int, val data: List<List<Double>>) {
    init {
        require(rows > 0 && cols > 0) { "Matrix dimensions must be positive." }
        require(data.size == rows && data.all { it.size == cols }) {
            "Matrix data does not match ($rows x $cols)."
        }
    }

    operator fun get(r: Int, c: Int): Double = data[r][c]

    fun transpose(): Matrix {
        val t = List(cols) { c -> List(rows) { r -> data[r][c] } }
        return Matrix(cols, rows, t)
    }

    fun add(other: Matrix): MathResult<Matrix> {
        if (rows != other.rows || cols != other.cols) {
            return MathResult.Err(
                "dim_mismatch",
                "Cannot add ${rows}x$cols and ${other.rows}x${other.cols} matrices."
            )
        }
        return MathResult.Ok(
            Matrix(rows, cols, List(rows) { r -> List(cols) { c -> data[r][c] + other.data[r][c] } })
        )
    }

    fun sub(other: Matrix): MathResult<Matrix> {
        if (rows != other.rows || cols != other.cols) {
            return MathResult.Err(
                "dim_mismatch",
                "Cannot subtract ${rows}x$cols and ${other.rows}x${other.cols} matrices."
            )
        }
        return MathResult.Ok(
            Matrix(rows, cols, List(rows) { r -> List(cols) { c -> data[r][c] - other.data[r][c] } })
        )
    }

    fun scale(scalar: Double): Matrix =
        Matrix(rows, cols, data.map { row -> row.map { it * scalar } })

    fun multiply(other: Matrix): MathResult<Matrix> {
        if (cols != other.rows) {
            return MathResult.Err(
                "dim_mismatch",
                "Incompatible dimensions: ${rows}x$cols cannot multiply ${other.rows}x${other.cols} (inner dimensions $cols ≠ ${other.rows})."
            )
        }
        val out = List(rows) { r ->
            List(other.cols) { c ->
                var sum = 0.0
                for (k in 0 until cols) sum += data[r][k] * other.data[k][c]
                sum
            }
        }
        return MathResult.Ok(Matrix(rows, other.cols, out))
    }

    fun transform(v: Vec2): MathResult<Vec2> {
        if (rows != 2 || cols != 2) {
            return MathResult.Err("dim_mismatch", "2D transform requires a 2x2 matrix.")
        }
        return MathResult.Ok(
            Vec2(
                x = data[0][0] * v.x + data[0][1] * v.y,
                y = data[1][0] * v.x + data[1][1] * v.y
            )
        )
    }

    fun determinant(): MathResult<Double> {
        if (rows != cols) {
            return MathResult.Err("not_square", "Determinant requires a square matrix.")
        }
        return when (rows) {
            1 -> MathResult.Ok(data[0][0])
            2 -> MathResult.Ok(data[0][0] * data[1][1] - data[0][1] * data[1][0])
            3 -> {
                val a = data[0][0]; val b = data[0][1]; val c = data[0][2]
                val d = data[1][0]; val e = data[1][1]; val f = data[1][2]
                val g = data[2][0]; val h = data[2][1]; val i = data[2][2]
                MathResult.Ok(a * (e * i - f * h) - b * (d * i - f * g) + c * (d * h - e * g))
            }
            else -> {
                // Gaussian elimination determinant
                val m = data.map { it.toDoubleArray() }.toMutableList()
                var det = 1.0
                for (col in 0 until rows) {
                    var pivot = col
                    for (r in col + 1 until rows) {
                        if (abs(m[r][col]) > abs(m[pivot][col])) pivot = r
                    }
                    if (abs(m[pivot][col]) < MATH_EPS) return MathResult.Ok(0.0)
                    if (pivot != col) {
                        val tmp = m[col]; m[col] = m[pivot]; m[pivot] = tmp
                        det = -det
                    }
                    det *= m[col][col]
                    for (r in col + 1 until rows) {
                        val factor = m[r][col] / m[col][col]
                        for (c in col until rows) m[r][c] -= factor * m[col][c]
                    }
                }
                MathResult.Ok(det)
            }
        }
    }

    fun inverse(): MathResult<Matrix> {
        if (rows != cols) {
            return MathResult.Err("not_square", "Inverse requires a square matrix.")
        }
        val n = rows
        val aug = Array(n) { r ->
            DoubleArray(2 * n) { c ->
                if (c < n) data[r][c] else if (c - n == r) 1.0 else 0.0
            }
        }
        for (col in 0 until n) {
            var pivot = col
            for (r in col + 1 until n) {
                if (abs(aug[r][col]) > abs(aug[pivot][col])) pivot = r
            }
            if (abs(aug[pivot][col]) < MATH_EPS) {
                return MathResult.Err("singular", "Matrix is singular (determinant ≈ 0) and has no inverse.")
            }
            if (pivot != col) {
                val tmp = aug[col]; aug[col] = aug[pivot]; aug[pivot] = tmp
            }
            val pv = aug[col][col]
            for (c in 0 until 2 * n) aug[col][c] /= pv
            for (r in 0 until n) {
                if (r != col) {
                    val factor = aug[r][col]
                    for (c in 0 until 2 * n) aug[r][c] -= factor * aug[col][c]
                }
            }
        }
        val invData = List(n) { r -> List(n) { c -> aug[r][n + c] } }
        return MathResult.Ok(Matrix(n, n, invData))
    }

    companion object {
        fun identity(n: Int): Matrix =
            Matrix(n, n, List(n) { r -> List(n) { c -> if (r == c) 1.0 else 0.0 } })

        fun from2x2(a: Double, b: Double, c: Double, d: Double): Matrix =
            Matrix(2, 2, listOf(listOf(a, b), listOf(c, d)))
    }
}

enum class SystemSolutionType { UNIQUE, NO_SOLUTION, INFINITE_SOLUTIONS }

data class EliminationStep(
    val descriptionEn: String,
    val descriptionIt: String,
    val augmentedMatrix: List<List<Double>>,
    val args: List<String> = emptyList()
) {
    fun description(lang: AppLanguage): String =
        if (args.isEmpty()) com.example.core.localization.tr(lang, descriptionEn, descriptionIt)
        else trFmt(lang, descriptionEn, descriptionIt, *args.toTypedArray())
}

data class LinearSystemSolution(
    val type: SystemSolutionType,
    val solution: List<Double>?,
    val steps: List<EliminationStep>
)

/** Solves A * x = b using Gauss-Jordan elimination and records every row operation. */
fun solveLinearSystemWithSteps(a: Matrix, b: List<Double>): MathResult<LinearSystemSolution> {
    if (a.rows != b.size) {
        return MathResult.Err("dim_mismatch", "Matrix rows (${a.rows}) must equal b size (${b.size}).")
    }
    val m = a.rows
    val n = a.cols
    val aug = Array(m) { r -> DoubleArray(n + 1) { c -> if (c < n) a[r, c] else b[r] } }
    fun snapshot(): List<List<Double>> = aug.map { row -> row.map { if (abs(it) < 1e-12) 0.0 else it } }

    val steps = mutableListOf(
        EliminationStep(
            "Start with augmented matrix [A | b]",
            "Iniziamo dalla matrice aumentata [A | b]",
            snapshot()
        )
    )

    var pivotRow = 0
    val pivotCols = mutableListOf<Int>()
    for (col in 0 until n) {
        if (pivotRow >= m) break
        var maxRow = pivotRow
        for (r in pivotRow + 1 until m) {
            if (abs(aug[r][col]) > abs(aug[maxRow][col])) maxRow = r
        }
        if (abs(aug[maxRow][col]) < MATH_EPS) continue
        if (maxRow != pivotRow) {
            val tmp = aug[pivotRow]; aug[pivotRow] = aug[maxRow]; aug[maxRow] = tmp
            steps.add(
                EliminationStep(
                    "Swap R{0} ↔ R{1}",
                    "Scambia R{0} ↔ R{1}",
                    snapshot(),
                    listOf("${pivotRow + 1}", "${maxRow + 1}")
                )
            )
        }
        val pv = aug[pivotRow][col]
        if (abs(pv - 1.0) > MATH_EPS) {
            for (c in col..n) aug[pivotRow][c] /= pv
            steps.add(
                EliminationStep(
                    "Divide R{0} by {1} to make pivot 1",
                    "Dividi R{0} per {1} per rendere il pivot 1",
                    snapshot(),
                    listOf("${pivotRow + 1}", formatNum(pv))
                )
            )
        }
        for (r in 0 until m) {
            if (r == pivotRow) continue
            val factor = aug[r][col]
            if (abs(factor) > MATH_EPS) {
                for (c in col..n) aug[r][c] -= factor * aug[pivotRow][c]
                val sign = if (factor > 0) "-" else "+"
                steps.add(
                    EliminationStep(
                        "R${r + 1} ← R${r + 1} $sign ${formatNum(abs(factor))} · R${pivotRow + 1}",
                        "R${r + 1} ← R${r + 1} $sign ${formatNum(abs(factor))} · R${pivotRow + 1}",
                        snapshot()
                    )
                )
            }
        }
        pivotCols.add(col)
        pivotRow++
    }

    // Check inconsistency: row of zeros = nonzero
    for (r in pivotRow until m) {
        if (abs(aug[r][n]) > MATH_EPS) {
            return MathResult.Ok(LinearSystemSolution(SystemSolutionType.NO_SOLUTION, null, steps))
        }
    }
    if (pivotCols.size < n) {
        return MathResult.Ok(LinearSystemSolution(SystemSolutionType.INFINITE_SOLUTIONS, null, steps))
    }
    val sol = DoubleArray(n)
    for (i in pivotCols.indices) sol[pivotCols[i]] = aug[i][n]
    return MathResult.Ok(LinearSystemSolution(SystemSolutionType.UNIQUE, sol.toList(), steps))
}

data class Eigen2x2(
    val hasRealEigenvalues: Boolean,
    val lambda1: Double?,
    val lambda2: Double?,
    val vec1: Vec2?,
    val vec2: Vec2?
)

/** Computes real eigenvalues and unit eigenvectors of a 2x2 matrix. */
fun eigen2x2(m: Matrix): Eigen2x2 {
    require(m.rows == 2 && m.cols == 2) { "eigen2x2 requires a 2x2 matrix." }
    val a = m[0, 0]; val b = m[0, 1]
    val c = m[1, 0]; val d = m[1, 1]
    val trace = a + d
    val det = a * d - b * c
    val disc = trace * trace - 4.0 * det
    if (disc < -MATH_EPS) {
        return Eigen2x2(false, null, null, null, null)
    }
    val sqrtD = sqrt(disc.coerceAtLeast(0.0))
    val l1 = (trace + sqrtD) / 2.0
    val l2 = (trace - sqrtD) / 2.0

    fun eigenvectorFor(lambda: Double): Vec2 {
        val raw = when {
            abs(b) > MATH_EPS -> Vec2(b, lambda - a)
            abs(c) > MATH_EPS -> Vec2(lambda - d, c)
            abs(a - lambda) < MATH_EPS -> Vec2(1.0, 0.0)
            else -> Vec2(0.0, 1.0)
        }
        return when (val n = raw.normalize()) {
            is MathResult.Ok -> n.value
            is MathResult.Err -> Vec2(1.0, 0.0)
        }
    }

    return Eigen2x2(true, l1, l2, eigenvectorFor(l1), eigenvectorFor(l2))
}

fun formatNum(value: Double, decimals: Int = 2): String {
    if (value.isNaN()) return "NaN"
    if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
    val clean = if (abs(value) < 1e-9) 0.0 else value
    return "%.${decimals}f".format(java.util.Locale.US, clean).trimEnd('0').trimEnd('.').ifEmpty { "0" }
}
