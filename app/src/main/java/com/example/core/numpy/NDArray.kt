package com.example.core.numpy

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

/**
 * Compact, self-contained N-dimensional array supporting 0D–3D shapes, broadcasting,
 * matrix multiplication, reductions along axes, sorting, slicing, and boolean masking.
 * Used exclusively by ML Forge's offline sandboxed NumPy-subset interpreter.
 */
class NDArray(
    val data: DoubleArray,
    val shape: IntArray,
    val dtype: String = "float64"
) {
    val ndim: Int get() = shape.size
    val size: Int get() = data.size

    val strides: IntArray = IntArray(shape.size).also { s ->
        var acc = 1
        for (i in shape.lastIndex downTo 0) {
            s[i] = acc
            acc *= shape[i].coerceAtLeast(1)
        }
    }

    fun copy(): NDArray = NDArray(data.copyOf(), shape.copyOf(), dtype)

    fun flatIndex(indices: IntArray): Int {
        var idx = 0
        for (i in indices.indices) {
            val dim = shape[i]
            val raw = indices[i]
            val adj = if (raw < 0) raw + dim else raw
            if (adj !in 0 until dim) {
                throw IndexOutOfBoundsException("index $raw is out of bounds for axis $i with size $dim")
            }
            idx += adj * strides[i]
        }
        return idx
    }

    fun coordsFromFlat(flat: Int): IntArray {
        val out = IntArray(shape.size)
        var rem = flat
        for (i in shape.indices) {
            val st = strides[i]
            out[i] = if (st == 0) 0 else rem / st
            rem = if (st == 0) 0 else rem % st
        }
        return out
    }

    fun reshape(newShapeRaw: IntArray): NDArray {
        var inferIdx = -1
        var knownProd = 1
        val ns = newShapeRaw.copyOf()
        for (i in ns.indices) {
            if (ns[i] == -1) {
                if (inferIdx != -1) throw IllegalArgumentException("can only specify one unknown dimension (-1)")
                inferIdx = i
            } else {
                if (ns[i] < 0) throw IllegalArgumentException("negative dimension ${ns[i]}")
                knownProd *= ns[i]
            }
        }
        if (inferIdx != -1) {
            if (knownProd == 0 || size % knownProd != 0) {
                throw IllegalArgumentException("cannot reshape array of size $size into shape ${ns.contentToString()}")
            }
            ns[inferIdx] = size / knownProd
        } else {
            val prod = ns.fold(1) { a, b -> a * b }
            if (prod != size) {
                throw IllegalArgumentException("cannot reshape array of size $size into shape ${ns.contentToString()}")
            }
        }
        return NDArray(data.copyOf(), ns, dtype)
    }

    fun flatten(): NDArray = NDArray(data.copyOf(), intArrayOf(size), dtype)

    fun transpose(): NDArray {
        if (ndim <= 1) return copy()
        if (ndim == 2) {
            val r = shape[0]; val c = shape[1]
            val out = DoubleArray(size)
            for (i in 0 until r) for (j in 0 until c) out[j * r + i] = data[i * c + j]
            return NDArray(out, intArrayOf(c, r), dtype)
        }
        val rev = shape.reversedArray()
        val out = DoubleArray(size)
        val res = NDArray(out, rev, dtype)
        for (f in 0 until size) {
            val src = coordsFromFlat(f)
            val dst = src.reversedArray()
            out[res.flatIndex(dst)] = data[f]
        }
        return res
    }

    fun mapElement(fn: (Double) -> Double): NDArray =
        NDArray(DoubleArray(size) { fn(data[it]) }, shape.copyOf(), dtype)

    fun astype(newDtype: String): NDArray {
        val norm = newDtype.lowercase()
        val mapped = when {
            norm.startsWith("int") -> DoubleArray(size) { data[it].toLong().toDouble() }
            norm == "bool" -> DoubleArray(size) { if (data[it] != 0.0) 1.0 else 0.0 }
            else -> data.copyOf()
        }
        val finalType = when {
            norm.startsWith("int") -> "int64"
            norm == "bool" -> "bool"
            else -> "float64"
        }
        return NDArray(mapped, shape.copyOf(), finalType)
    }

    fun isBoolArray(): Boolean = dtype == "bool"
    fun isIntArray(): Boolean = dtype == "int64"

    fun reduceAll(op: String): Double {
        if (size == 0) return when (op) {
            "sum" -> 0.0
            "prod" -> 1.0
            "all" -> 1.0
            "any" -> 0.0
            else -> Double.NaN
        }
        return when (op) {
            "sum" -> data.sum()
            "prod" -> data.fold(1.0) { a, b -> a * b }
            "mean" -> data.sum() / size
            "var" -> {
                val m = data.sum() / size
                data.sumOf { (it - m) * (it - m) } / size
            }
            "std" -> {
                val m = data.sum() / size
                sqrt(data.sumOf { (it - m) * (it - m) } / size)
            }
            "min" -> data.min()
            "max" -> data.max()
            "argmin" -> data.indices.minBy { data[it] }.toDouble()
            "argmax" -> data.indices.maxBy { data[it] }.toDouble()
            "all" -> if (data.all { it != 0.0 }) 1.0 else 0.0
            "any" -> if (data.any { it != 0.0 }) 1.0 else 0.0
            "nansum" -> data.filter { !it.isNaN() }.sum()
            "nanmean" -> {
                val valid = data.filter { !it.isNaN() }
                if (valid.isEmpty()) Double.NaN else valid.sum() / valid.size
            }
            else -> throw IllegalArgumentException("Unknown reduction: $op")
        }
    }

    fun reduceAxis(axisRaw: Int, op: String, ddof: Int = 0, keepdims: Boolean = false): NDArray {
        val axis = if (axisRaw < 0) axisRaw + ndim else axisRaw
        if (axis !in 0 until ndim) throw IllegalArgumentException("axis $axisRaw out of bounds for array of dimension $ndim")
        val outShapeList = shape.filterIndexed { i, _ -> i != axis }.toMutableList()
        val outShape = if (outShapeList.isEmpty()) intArrayOf() else outShapeList.toIntArray()
        val outSize = if (outShape.isEmpty()) 1 else outShape.fold(1) { a, b -> a * b }
        val axisLen = shape[axis]
        val outData = DoubleArray(outSize)
        val helper = NDArray(DoubleArray(outSize), if (outShape.isEmpty()) intArrayOf(1) else outShape)

        for (o in 0 until outSize) {
            if (axisLen == 0) {
                outData[o] = when (op) {
                    "sum", "nansum" -> 0.0
                    "prod" -> 1.0
                    "all" -> 1.0
                    "any" -> 0.0
                    else -> Double.NaN
                }
                continue
            }
            val outCoords = if (outShape.isEmpty()) intArrayOf() else helper.coordsFromFlat(o)
            val vals = DoubleArray(axisLen)
            val fullCoords = IntArray(ndim)
            var oi = 0
            for (d in 0 until ndim) {
                if (d != axis) fullCoords[d] = outCoords[oi++]
            }
            for (k in 0 until axisLen) {
                fullCoords[axis] = k
                vals[k] = data[flatIndex(fullCoords)]
            }
            outData[o] = when (op) {
                "sum" -> vals.sum()
                "prod" -> vals.fold(1.0) { a, b -> a * b }
                "mean" -> vals.sum() / axisLen
                "var" -> {
                    val m = vals.sum() / axisLen
                    val denom = (axisLen - ddof).coerceAtLeast(1)
                    vals.sumOf { (it - m) * (it - m) } / denom
                }
                "std" -> {
                    val m = vals.sum() / axisLen
                    val denom = (axisLen - ddof).coerceAtLeast(1)
                    sqrt(vals.sumOf { (it - m) * (it - m) } / denom)
                }
                "min" -> vals.min()
                "max" -> vals.max()
                "argmin" -> vals.indices.minBy { vals[it] }.toDouble()
                "argmax" -> vals.indices.maxBy { vals[it] }.toDouble()
                "all" -> if (vals.all { it != 0.0 }) 1.0 else 0.0
                "any" -> if (vals.any { it != 0.0 }) 1.0 else 0.0
                "nansum" -> vals.filter { !it.isNaN() }.sum()
                "nanmean" -> {
                    val valid = vals.filter { !it.isNaN() }
                    if (valid.isEmpty()) Double.NaN else valid.sum() / valid.size
                }
                "median" -> {
                    val sorted = vals.sorted()
                    val m = sorted.size / 2
                    if (sorted.size % 2 == 1) sorted[m] else (sorted[m - 1] + sorted[m]) / 2.0
                }
                else -> throw IllegalArgumentException("Unknown axis reduction: $op")
            }
        }
        val finalShape = if (keepdims) {
            shape.copyOf().also { it[axis] = 1 }
        } else {
            outShape
        }
        val finalDtype = when (op) {
            "argmin", "argmax" -> "int64"
            "all", "any" -> "bool"
            else -> if (op == "sum" && isIntArray()) "int64" else "float64"
        }
        return NDArray(outData, finalShape, finalDtype)
    }

    fun format(indent: Int = 0): String {
        if (ndim == 0) return formatScalar(data[0], dtype)
        if (ndim == 1) {
            val inner = data.joinToString(", ") { formatScalar(it, dtype) }
            return "[$inner]"
        }
        if (ndim == 2) {
            val r = shape[0]; val c = shape[1]
            val rows = (0 until r).joinToString(",\n${" ".repeat(indent + 1)}") { i ->
                "[" + (0 until c).joinToString(", ") { j -> formatScalar(data[i * c + j], dtype) } + "]"
            }
            return "[$rows]"
        }
        val sliceSize = size / shape[0]
        val subShape = shape.copyOfRange(1, shape.size)
        val parts = (0 until shape[0]).joinToString(",\n") { i ->
            NDArray(data.copyOfRange(i * sliceSize, (i + 1) * sliceSize), subShape, dtype).format(indent + 1)
        }
        return "[$parts]"
    }

    companion object {
        fun scalar(v: Double, dtype: String = "float64"): NDArray = NDArray(doubleArrayOf(v), intArrayOf(), dtype)

        fun formatScalar(v: Double, dtype: String): String = when {
            dtype == "bool" -> if (v != 0.0) "True" else "False"
            v.isNaN() -> "nan"
            v.isInfinite() -> if (v > 0) "inf" else "-inf"
            dtype == "int64" -> v.toLong().toString()
            abs(v - round(v)) < 1e-10 && abs(v) < 1e12 -> {
                val asLong = round(v).toLong()
                if (v == 0.0) "0." else "$asLong."
            }
            else -> "%.6g".format(java.util.Locale.US, v)
        }

        fun broadcastShape(a: IntArray, b: IntArray): IntArray {
            val len = max(a.size, b.size)
            val res = IntArray(len)
            for (i in 0 until len) {
                val da = if (i < len - a.size) 1 else a[i - (len - a.size)]
                val db = if (i < len - b.size) 1 else b[i - (len - b.size)]
                if (da != db && da != 1 && db != 1) {
                    throw IllegalArgumentException(
                        "operands could not be broadcast together with shapes (${a.joinToString(",")}) (${b.joinToString(",")})"
                    )
                }
                res[i] = max(da, db)
            }
            return res
        }

        fun broadcastOp(a: NDArray, b: NDArray, resultDtype: String? = null, op: (Double, Double) -> Double): NDArray {
            val outShape = broadcastShape(a.shape, b.shape)
            val outSize = if (outShape.isEmpty()) 1 else outShape.fold(1) { x, y -> x * y }
            val out = DoubleArray(outSize)
            val helper = NDArray(out, if (outShape.isEmpty()) intArrayOf(1) else outShape)
            val aPad = outShape.size - a.ndim
            val bPad = outShape.size - b.ndim
            val aIdx = IntArray(a.ndim)
            val bIdx = IntArray(b.ndim)

            for (i in 0 until outSize) {
                val c = if (outShape.isEmpty()) intArrayOf() else helper.coordsFromFlat(i)
                for (d in 0 until a.ndim) {
                    val coord = c[d + aPad]
                    aIdx[d] = if (a.shape[d] == 1) 0 else coord
                }
                for (d in 0 until b.ndim) {
                    val coord = c[d + bPad]
                    bIdx[d] = if (b.shape[d] == 1) 0 else coord
                }
                val av = if (a.ndim == 0) a.data[0] else a.data[a.flatIndex(aIdx)]
                val bv = if (b.ndim == 0) b.data[0] else b.data[b.flatIndex(bIdx)]
                out[i] = op(av, bv)
            }
            val dt = resultDtype ?: if (a.isIntArray() && b.isIntArray()) "int64" else "float64"
            return NDArray(out, outShape, dt)
        }

        fun matmul(a: NDArray, b: NDArray): NDArray {
            if (a.ndim == 1 && b.ndim == 1) {
                if (a.size != b.size) throw IllegalArgumentException("shapes (${a.size},) and (${b.size},) not aligned")
                var s = 0.0
                for (i in 0 until a.size) s += a.data[i] * b.data[i]
                return scalar(s, if (a.isIntArray() && b.isIntArray()) "int64" else "float64")
            }
            if (a.ndim == 2 && b.ndim == 1) {
                val m = a.shape[0]; val k = a.shape[1]
                if (k != b.shape[0]) throw IllegalArgumentException("shapes (${a.shape.joinToString(",")}) and (${b.shape.joinToString(",")}) not aligned")
                val out = DoubleArray(m)
                for (i in 0 until m) {
                    var s = 0.0
                    for (j in 0 until k) s += a.data[i * k + j] * b.data[j]
                    out[i] = s
                }
                return NDArray(out, intArrayOf(m))
            }
            if (a.ndim == 1 && b.ndim == 2) {
                val k = a.shape[0]; val n = b.shape[1]
                if (k != b.shape[0]) throw IllegalArgumentException("shapes (${a.shape.joinToString(",")}) and (${b.shape.joinToString(",")}) not aligned")
                val out = DoubleArray(n)
                for (j in 0 until n) {
                    var s = 0.0
                    for (i in 0 until k) s += a.data[i] * b.data[i * n + j]
                    out[j] = s
                }
                return NDArray(out, intArrayOf(n))
            }
            if (a.ndim == 2 && b.ndim == 2) {
                val m = a.shape[0]; val k = a.shape[1]; val n = b.shape[1]
                if (k != b.shape[0]) {
                    throw IllegalArgumentException("matmul: shapes (${a.shape.joinToString(",")}) and (${b.shape.joinToString(",")}) not aligned")
                }
                val out = DoubleArray(m * n)
                for (i in 0 until m) {
                    for (p in 0 until k) {
                        val aip = a.data[i * k + p]
                        for (j in 0 until n) {
                            out[i * n + j] += aip * b.data[p * n + j]
                        }
                    }
                }
                return NDArray(out, intArrayOf(m, n))
            }
            throw IllegalArgumentException("matmul supports 1D and 2D arrays in this subset (got ${a.ndim}D and ${b.ndim}D)")
        }

        fun allClose(a: NDArray, b: NDArray, rtol: Double = 1e-5, atol: Double = 1e-8): Boolean {
            if (!a.shape.contentEquals(b.shape)) {
                // Allow broadcasting check only if sizes match after squeeze? Stick strictly to NumPy broadcast
                return runCatching {
                    val diff = broadcastOp(a, b) { x, y -> if (abs(x - y) <= atol + rtol * abs(y)) 1.0 else 0.0 }
                    diff.data.all { it != 0.0 }
                }.getOrDefault(false)
            }
            for (i in a.data.indices) {
                val x = a.data[i]; val y = b.data[i]
                if (x.isNaN() || y.isNaN()) return false
                if (abs(x - y) > atol + rtol * abs(y)) return false
            }
            return true
        }

        fun applyUnary(a: NDArray, name: String): NDArray = when (name) {
            "sqrt" -> a.mapElement { sqrt(it) }
            "exp" -> a.mapElement { exp(it) }
            "expm1" -> a.mapElement { kotlin.math.expm1(it) }
            "log" -> a.mapElement { ln(it) }
            "log1p" -> a.mapElement { kotlin.math.ln1p(it) }
            "log2" -> a.mapElement { log2(it) }
            "log10" -> a.mapElement { log10(it) }
            "sin" -> a.mapElement { sin(it) }
            "cos" -> a.mapElement { cos(it) }
            "tan" -> a.mapElement { tan(it) }
            "tanh" -> a.mapElement { tanh(it) }
            "arcsin" -> a.mapElement { kotlin.math.asin(it) }
            "arccos" -> a.mapElement { kotlin.math.acos(it) }
            "arctan" -> a.mapElement { kotlin.math.atan(it) }
            "abs", "fabs" -> a.mapElement { abs(it) }
            "floor" -> a.mapElement { floor(it) }
            "ceil" -> a.mapElement { ceil(it) }
            "round" -> a.mapElement { round(it) }
            "sign" -> a.mapElement { sign(it) }
            "square" -> a.mapElement { it * it }
            "isnan" -> NDArray(DoubleArray(a.size) { if (a.data[it].isNaN()) 1.0 else 0.0 }, a.shape.copyOf(), "bool")
            "isinf" -> NDArray(DoubleArray(a.size) { if (a.data[it].isInfinite()) 1.0 else 0.0 }, a.shape.copyOf(), "bool")
            "isfinite" -> NDArray(DoubleArray(a.size) { if (a.data[it].isFinite()) 1.0 else 0.0 }, a.shape.copyOf(), "bool")
            "nan_to_num" -> a.mapElement { if (it.isNaN()) 0.0 else if (it.isInfinite()) if (it > 0) 1e30 else -1e30 else it }
            else -> throw IllegalArgumentException("Unknown unary op: $name")
        }

        fun determinant(a: NDArray): Double {
            if (a.ndim != 2 || a.shape[0] != a.shape[1]) {
                throw IllegalArgumentException("det requires a square 2D matrix")
            }
            val n = a.shape[0]
            val m = Array(n) { r -> DoubleArray(n) { c -> a.data[r * n + c] } }
            var det = 1.0
            for (i in 0 until n) {
                var pivot = i
                for (r in i + 1 until n) if (abs(m[r][i]) > abs(m[pivot][i])) pivot = r
                if (abs(m[pivot][i]) < 1e-12) return 0.0
                if (pivot != i) {
                    val tmp = m[i]; m[i] = m[pivot]; m[pivot] = tmp
                    det = -det
                }
                det *= m[i][i]
                for (r in i + 1 until n) {
                    val f = m[r][i] / m[i][i]
                    for (c in i until n) m[r][c] -= f * m[i][c]
                }
            }
            return det
        }

        fun solve(a: NDArray, b: NDArray): NDArray {
            if (a.ndim != 2 || a.shape[0] != a.shape[1]) throw IllegalArgumentException("solve requires a square matrix A")
            val n = a.shape[0]
            val is2D = b.ndim == 2
            val rhsCols = if (is2D) b.shape[1] else 1
            if (b.shape[0] != n) throw IllegalArgumentException("incompatible dimensions for solve")
            val aug = Array(n) { r ->
                DoubleArray(n + rhsCols) { c ->
                    if (c < n) a.data[r * n + c]
                    else if (is2D) b.data[r * rhsCols + (c - n)] else b.data[r]
                }
            }
            for (i in 0 until n) {
                var pivot = i
                for (r in i + 1 until n) if (abs(aug[r][i]) > abs(aug[pivot][i])) pivot = r
                if (abs(aug[pivot][i]) < 1e-12) throw IllegalArgumentException("Singular matrix")
                if (pivot != i) {
                    val tmp = aug[i]; aug[i] = aug[pivot]; aug[pivot] = tmp
                }
                val diag = aug[i][i]
                for (c in i until n + rhsCols) aug[i][c] /= diag
                for (r in 0 until n) {
                    if (r == i) continue
                    val f = aug[r][i]
                    for (c in i until n + rhsCols) aug[r][c] -= f * aug[i][c]
                }
            }
            val out = DoubleArray(n * rhsCols)
            for (r in 0 until n) for (c in 0 until rhsCols) out[r * rhsCols + c] = aug[r][n + c]
            return NDArray(out, if (is2D) intArrayOf(n, rhsCols) else intArrayOf(n))
        }

        fun inverse(a: NDArray): NDArray {
            val n = a.shape[0]
            val eye = DoubleArray(n * n)
            for (i in 0 until n) eye[i * n + i] = 1.0
            return solve(a, NDArray(eye, intArrayOf(n, n)))
        }

        fun quantile(sorted: DoubleArray, q: Double): Double {
            if (sorted.isEmpty()) return Double.NaN
            if (sorted.size == 1) return sorted[0]
            val pos = q.coerceIn(0.0, 1.0) * (sorted.size - 1)
            val lo = floor(pos).toInt()
            val hi = min(lo + 1, sorted.size - 1)
            val frac = pos - lo
            return sorted[lo] * (1.0 - frac) + sorted[hi] * frac
        }

        fun max(a: NDArray, b: NDArray): NDArray = broadcastOp(a, b) { x, y -> max(x, y) }
        fun min(a: NDArray, b: NDArray): NDArray = broadcastOp(a, b) { x, y -> min(x, y) }
    }
}
