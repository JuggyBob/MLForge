package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.math.DataPoint2D
import com.example.core.math.ExploreFunction
import com.example.core.math.GdStep
import com.example.core.math.Matrix
import com.example.core.math.ProjectionResult
import com.example.core.math.Vec2
import com.example.core.math.formatNum
import com.example.ui.theme.ClassColorA
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.ClassColorC
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private fun DrawScope.drawAxisLabel(text: String, x: Float, y: Float, color: Color, sizePx: Float = 26f) {
    drawContext.canvas.nativeCanvas.drawText(
        text,
        x,
        y,
        android.graphics.Paint().apply {
            isAntiAlias = true
            this.color = android.graphics.Color.argb(
                (color.alpha * 255).toInt(),
                (color.red * 255).toInt(),
                (color.green * 255).toInt(),
                (color.blue * 255).toInt()
            )
            textSize = sizePx
        }
    )
}

private fun DrawScope.drawArrow(start: Offset, end: Offset, color: Color, strokeWidth: Float = 6f) {
    drawLine(color, start, end, strokeWidth = strokeWidth, cap = StrokeCap.Round)
    val dx = end.x - start.x; val dy = end.y - start.y
    val len = kotlin.math.hypot(dx, dy)
    if (len < 12f) return
    val angle = atan2(dy, dx)
    val head = 20f
    val p1 = Offset(end.x - head * cos(angle - 0.45f), end.y - head * sin(angle - 0.45f))
    val p2 = Offset(end.x - head * cos(angle + 0.45f), end.y - head * sin(angle + 0.45f))
    val path = Path().apply {
        moveTo(end.x, end.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawCartesianGrid(
    xMin: Double, xMax: Double, yMin: Double, yMax: Double,
    gridColor: Color, axisColor: Color, labelColor: Color
) {
    fun toSx(x: Double) = ((x - xMin) / (xMax - xMin) * size.width).toFloat()
    fun toSy(y: Double) = ((1.0 - (y - yMin) / (yMax - yMin)) * size.height).toFloat()

    val xStep = max(1, ((xMax - xMin) / 8.0).toInt())
    val yStep = max(1, ((yMax - yMin) / 8.0).toInt())

    var gx = kotlin.math.ceil(xMin / xStep).toInt() * xStep
    while (gx <= xMax) {
        val sx = toSx(gx.toDouble())
        drawLine(gridColor, Offset(sx, 0f), Offset(sx, size.height), strokeWidth = 1.5f)
        if (gx != 0) drawAxisLabel("$gx", sx + 4f, toSy(0.0).coerceIn(28f, size.height - 8f) + 22f, labelColor, 22f)
        gx += xStep
    }
    var gy = kotlin.math.ceil(yMin / yStep).toInt() * yStep
    while (gy <= yMax) {
        val sy = toSy(gy.toDouble())
        drawLine(gridColor, Offset(0f, sy), Offset(size.width, sy), strokeWidth = 1.5f)
        if (gy != 0) drawAxisLabel("$gy", toSx(0.0).coerceIn(6f, size.width - 44f) + 6f, sy - 6f, labelColor, 22f)
        gy += yStep
    }
    if (0.0 in xMin..xMax) drawLine(axisColor, Offset(toSx(0.0), 0f), Offset(toSx(0.0), size.height), strokeWidth = 3f)
    if (0.0 in yMin..yMax) drawLine(axisColor, Offset(0f, toSy(0.0)), Offset(size.width, toSy(0.0)), strokeWidth = 3f)
}

@Composable
fun FunctionPlotCanvas(
    primaryFn: (Double) -> Double,
    secondaryFn: ((Double) -> Double)? = null,
    xRange: ClosedFloatingPointRange<Double> = -5.0..5.0,
    yRange: ClosedFloatingPointRange<Double> = -5.0..5.0,
    tangentAtX: Double? = null,
    tangentSlope: Double? = null,
    height: Dp = 240.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val grid = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val axis = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val label = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = ClassColorC

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
    ) {
        val xMin = xRange.start; val xMax = xRange.endInclusive
        val yMin = yRange.start; val yMax = yRange.endInclusive
        fun sx(x: Double) = ((x - xMin) / (xMax - xMin) * size.width).toFloat()
        fun sy(y: Double) = ((1.0 - (y - yMin) / (yMax - yMin)) * size.height).toFloat()

        drawCartesianGrid(xMin, xMax, yMin, yMax, grid, axis, label)

        fun plotCurve(fn: (Double) -> Double, color: Color, dashed: Boolean = false) {
            val path = Path()
            var started = false
            val steps = 160
            for (i in 0..steps) {
                val x = xMin + (xMax - xMin) * i / steps
                val y = fn(x)
                if (!y.isFinite() || abs(y) > 1000) {
                    started = false; continue
                }
                val pt = Offset(sx(x), sy(y))
                if (!started) { path.moveTo(pt.x, pt.y); started = true } else path.lineTo(pt.x, pt.y)
            }
            drawPath(
                path, color,
                style = Stroke(
                    width = 5f,
                    pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 10f)) else null
                )
            )
        }

        plotCurve(primaryFn, primaryColor)
        if (secondaryFn != null) plotCurve(secondaryFn, secondaryColor, dashed = true)

        if (tangentAtX != null && tangentSlope != null) {
            val y0 = primaryFn(tangentAtX)
            if (y0.isFinite()) {
                val x1 = tangentAtX - 1.5; val x2 = tangentAtX + 1.5
                drawLine(
                    ClassColorB,
                    Offset(sx(x1), sy(y0 + tangentSlope * (x1 - tangentAtX))),
                    Offset(sx(x2), sy(y0 + tangentSlope * (x2 - tangentAtX))),
                    strokeWidth = 4.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
                drawCircle(ClassColorB, radius = 9f, center = Offset(sx(tangentAtX), sy(y0)))
            }
        }
    }
}

@Composable
fun VectorPlaneCanvas(
    u: Vec2,
    v: Vec2,
    mode: String, // "add", "sub", "dot", "proj"
    projection: ProjectionResult? = null,
    height: Dp = 260.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val grid = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val axis = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val label = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
    ) {
        val bound = 6.0
        fun sx(x: Double) = ((x + bound) / (2 * bound) * size.width).toFloat()
        fun sy(y: Double) = ((1.0 - (y + bound) / (2 * bound)) * size.height).toFloat()
        val o = Offset(sx(0.0), sy(0.0))

        drawCartesianGrid(-bound, bound, -bound, bound, grid, axis, label)

        when (mode) {
            "add" -> {
                val sum = u + v
                drawLine(accent.copy(alpha = 0.45f), Offset(sx(u.x), sy(u.y)), Offset(sx(sum.x), sy(sum.y)), strokeWidth = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                drawLine(ClassColorB.copy(alpha = 0.45f), Offset(sx(v.x), sy(v.y)), Offset(sx(sum.x), sy(sum.y)), strokeWidth = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                drawArrow(o, Offset(sx(sum.x), sy(sum.y)), ClassColorC, 6.5f)
                drawAxisLabel("u+v", sx(sum.x) + 8f, sy(sum.y) - 8f, ClassColorC, 26f)
            }
            "sub" -> {
                val diff = u - v
                drawArrow(Offset(sx(v.x), sy(v.y)), Offset(sx(u.x), sy(u.y)), ClassColorC, 6.5f)
                drawArrow(o, Offset(sx(diff.x), sy(diff.y)), ClassColorC.copy(alpha = 0.55f), 4f)
                drawAxisLabel("u-v", sx(diff.x) + 8f, sy(diff.y) - 8f, ClassColorC, 26f)
            }
            "proj" -> if (projection != null) {
                val p = projection.projection
                drawLine(
                    ClassColorC.copy(alpha = 0.7f),
                    Offset(sx(u.x), sy(u.y)), Offset(sx(p.x), sy(p.y)),
                    strokeWidth = 3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
                drawArrow(o, Offset(sx(p.x), sy(p.y)), ClassColorC, 7.5f)
                drawAxisLabel("proj", sx(p.x) + 8f, sy(p.y) + 26f, ClassColorC, 24f)
            }
        }

        drawArrow(o, Offset(sx(u.x), sy(u.y)), accent, 7f)
        drawAxisLabel("u", sx(u.x) + 8f, sy(u.y) - 8f, accent, 28f)
        drawArrow(o, Offset(sx(v.x), sy(v.y)), ClassColorB, 7f)
        drawAxisLabel("v", sx(v.x) + 8f, sy(v.y) - 8f, ClassColorB, 28f)
    }
}

@Composable
fun MatrixTransformCanvas(
    matrix: Matrix,
    progress: Float, // 0 = identity, 1 = full matrix transform
    eigenvectors: Pair<Vec2?, Vec2?> = null to null,
    height: Dp = 260.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val baseGrid = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val accent = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
    ) {
        val bound = 4.0
        fun lerp(a: Double, b: Double, t: Float) = a + (b - a) * t
        val m00 = lerp(1.0, matrix[0, 0], progress); val m01 = lerp(0.0, matrix[0, 1], progress)
        val m10 = lerp(0.0, matrix[1, 0], progress); val m11 = lerp(1.0, matrix[1, 1], progress)

        fun tx(x: Double, y: Double) = m00 * x + m01 * y
        fun ty(x: Double, y: Double) = m10 * x + m11 * y
        fun sx(x: Double) = ((x + bound) / (2 * bound) * size.width).toFloat()
        fun sy(y: Double) = ((1.0 - (y + bound) / (2 * bound)) * size.height).toFloat()

        // Transformed grid lines
        for (k in -4..4) {
            drawLine(
                accent.copy(alpha = 0.25f),
                Offset(sx(tx(k.toDouble(), -4.0)), sy(ty(k.toDouble(), -4.0))),
                Offset(sx(tx(k.toDouble(), 4.0)), sy(ty(k.toDouble(), 4.0))),
                strokeWidth = 2f
            )
            drawLine(
                accent.copy(alpha = 0.25f),
                Offset(sx(tx(-4.0, k.toDouble())), sy(ty(-4.0, k.toDouble()))),
                Offset(sx(tx(4.0, k.toDouble())), sy(ty(4.0, k.toDouble()))),
                strokeWidth = 2f
            )
        }
        // Origin cross
        drawLine(baseGrid, Offset(sx(-4.0), sy(0.0)), Offset(sx(4.0), sy(0.0)), 2f)
        drawLine(baseGrid, Offset(sx(0.0), sy(-4.0)), Offset(sx(0.0), sy(4.0)), 2f)

        // Unit square polygon transformed
        val poly = listOf(Vec2(0.0, 0.0), Vec2(1.0, 0.0), Vec2(1.0, 1.0), Vec2(0.0, 1.0))
        val path = Path().apply {
            poly.forEachIndexed { idx, p ->
                val o = Offset(sx(tx(p.x, p.y)), sy(ty(p.x, p.y)))
                if (idx == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
            }
            close()
        }
        drawPath(path, accent.copy(alpha = 0.22f))
        drawPath(path, accent, style = Stroke(4f))

        // Basis vectors i-hat & j-hat
        val origin = Offset(sx(0.0), sy(0.0))
        drawArrow(origin, Offset(sx(m00), sy(m10)), accent, 7f)
        drawArrow(origin, Offset(sx(m01), sy(m11)), ClassColorB, 7f)

        // Eigenvector guide lines
        listOf(eigenvectors.first, eigenvectors.second).forEach { ev ->
            if (ev != null) {
                drawLine(
                    ClassColorC.copy(alpha = 0.8f),
                    Offset(sx(-ev.x * 4.0), sy(-ev.y * 4.0)),
                    Offset(sx(ev.x * 4.0), sy(ev.y * 4.0)),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
            }
        }
    }
}

@Composable
fun GradientDescentCanvas(
    fn: ExploreFunction,
    trace: List<GdStep>,
    visibleStep: Int,
    height: Dp = 230.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val grid = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val axis = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val label = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
    ) {
        val xMin = -3.5; val xMax = 3.5
        val ys = (0..80).map { fn.eval(xMin + (xMax - xMin) * it / 80.0) }.filter { it.isFinite() }
        val yMin = (ys.minOrNull() ?: -2.0) - 1.0
        val yMax = (ys.maxOrNull() ?: 8.0).coerceAtMost(28.0) + 1.5
        fun sx(x: Double) = ((x - xMin) / (xMax - xMin) * size.width).toFloat()
        fun sy(y: Double) = ((1.0 - (y - yMin) / (yMax - yMin)) * size.height).toFloat()

        drawCartesianGrid(xMin, xMax, yMin, yMax, grid, axis, label)

        val path = Path()
        for (i in 0..140) {
            val x = xMin + (xMax - xMin) * i / 140.0
            val y = fn.eval(x).coerceIn(yMin - 2, yMax + 2)
            if (i == 0) path.moveTo(sx(x), sy(y)) else path.lineTo(sx(x), sy(y))
        }
        drawPath(path, accent, style = Stroke(5f))

        val endIdx = visibleStep.coerceIn(0, max(0, trace.size - 1))
        for (i in 0..endIdx) {
            val s = trace[i]
            if (!s.fx.isFinite() || abs(s.x) > 10) continue
            val pt = Offset(sx(s.x.coerceIn(xMin, xMax)), sy(s.fx.coerceIn(yMin, yMax)))
            if (i > 0) {
                val prev = trace[i - 1]
                if (prev.fx.isFinite() && abs(prev.x) <= 10) {
                    val pp = Offset(sx(prev.x.coerceIn(xMin, xMax)), sy(prev.fx.coerceIn(yMin, yMax)))
                    drawLine(ClassColorC.copy(alpha = 0.7f), pp, pt, 3f)
                }
            }
            if (i == endIdx) {
                drawCircle(ClassColorB, radius = 12f, center = pt)
                drawCircle(Color.White, radius = 5f, center = pt)
            } else {
                drawCircle(ClassColorC, radius = 6f, center = pt)
            }
        }
    }
}

@Composable
fun LossCurveCanvas(
    losses: List<Double>,
    height: Dp = 120.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val accent = MaterialTheme.colorScheme.primary
    val label = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
    ) {
        if (losses.size < 2) {
            drawAxisLabel("Loss curve appears after training starts", 24f, size.height / 2f, label, 24f)
            return@Canvas
        }
        val maxL = (losses.maxOrNull() ?: 1.0).coerceAtLeast(0.05)
        val minL = 0.0
        val pad = 20f
        val w = size.width - 2 * pad
        val h = size.height - 2 * pad
        val path = Path()
        losses.forEachIndexed { i, l ->
            val x = pad + w * i / (losses.size - 1).coerceAtLeast(1)
            val y = pad + h * (1.0 - ((l - minL) / (maxL - minL)).coerceIn(0.0, 1.0)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, accent, style = Stroke(4.5f))
        drawAxisLabel(formatNum(maxL, 2), pad, 28f, label, 20f)
        drawAxisLabel("0", pad, size.height - 8f, label, 20f)
    }
}

@Composable
fun HistogramCanvas(
    values: List<Double>,
    bins: Int = 8,
    height: Dp = 170.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val accent = MaterialTheme.colorScheme.primary
    val label = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
    ) {
        if (values.isEmpty()) return@Canvas
        val minV = values.min(); val maxV = values.max()
        val span = (maxV - minV).coerceAtLeast(1e-6)
        val counts = IntArray(bins)
        values.forEach { v ->
            val idx = (((v - minV) / span) * bins).toInt().coerceIn(0, bins - 1)
            counts[idx]++
        }
        val maxC = (counts.maxOrNull() ?: 1).coerceAtLeast(1)
        val padX = 24f; val padTop = 20f; val padBot = 32f
        val barW = (size.width - 2 * padX) / bins
        counts.forEachIndexed { i, c ->
            val barH = ((c.toFloat() / maxC) * (size.height - padTop - padBot))
            drawRoundRect(
                color = accent.copy(alpha = 0.85f),
                topLeft = Offset(padX + i * barW + 4f, size.height - padBot - barH),
                size = Size((barW - 8f).coerceAtLeast(4f), barH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            if (c > 0) {
                drawAxisLabel("$c", padX + i * barW + barW * 0.35f, size.height - padBot - barH - 6f, label, 20f)
            }
        }
        drawAxisLabel(formatNum(minV, 1), padX, size.height - 8f, label, 20f)
        drawAxisLabel(formatNum(maxV, 1), size.width - padX - 42f, size.height - 8f, label, 20f)
    }
}

@Composable
fun ScatterPlotCanvas(
    points: List<DataPoint2D>,
    xRange: ClosedFloatingPointRange<Double> = -2.0..2.0,
    yRange: ClosedFloatingPointRange<Double> = -2.0..2.0,
    lineWB: Pair<Double, Double>? = null,
    queryPoint: Vec2? = null,
    neighbors: List<Vec2> = emptyList(),
    centroids: List<Vec2> = emptyList(),
    splitAxis: Int? = null,
    splitThreshold: Double? = null,
    heatmapFn: ((Double, Double) -> Double)? = null,
    onTapPoint: ((Double, Double) -> Unit)? = null,
    height: Dp = 250.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val grid = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val axis = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    val label = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val classPalette = listOf(primary, ClassColorB, ClassColorC, ClassColorA)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .then(
                if (onTapPoint != null) {
                    Modifier.pointerInput(xRange, yRange) {
                        detectTapGestures { pos ->
                            val x = xRange.start + (pos.x / size.width) * (xRange.endInclusive - xRange.start)
                            val y = yRange.start + (1.0 - pos.y / size.height) * (yRange.endInclusive - yRange.start)
                            onTapPoint(x, y)
                        }
                    }
                } else Modifier
            )
    ) {
        val xMin = xRange.start; val xMax = xRange.endInclusive
        val yMin = yRange.start; val yMax = yRange.endInclusive
        fun sx(x: Double) = ((x - xMin) / (xMax - xMin) * size.width).toFloat()
        fun sy(y: Double) = ((1.0 - (y - yMin) / (yMax - yMin)) * size.height).toFloat()

        // Optional probability/decision-boundary background field
        if (heatmapFn != null) {
            val cols = 28; val rows = 20
            val cw = size.width / cols; val ch = size.height / rows
            for (c in 0 until cols) {
                for (r in 0 until rows) {
                    val x = xMin + (c + 0.5) / cols * (xMax - xMin)
                    val y = yMax - (r + 0.5) / rows * (yMax - yMin)
                    val p = heatmapFn(x, y).coerceIn(0.0, 1.0).toFloat()
                    val color = if (p >= 0.5f) primary.copy(alpha = (p - 0.5f) * 0.55f)
                    else ClassColorB.copy(alpha = (0.5f - p) * 0.55f)
                    drawRect(color, topLeft = Offset(c * cw, r * ch), size = Size(cw + 1f, ch + 1f))
                }
            }
        }

        drawCartesianGrid(xMin, xMax, yMin, yMax, grid, axis, label)

        // Decision tree split line
        if (splitAxis != null && splitThreshold != null) {
            if (splitAxis == 0) {
                drawLine(ClassColorC, Offset(sx(splitThreshold), 0f), Offset(sx(splitThreshold), size.height), strokeWidth = 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
            } else {
                drawLine(ClassColorC, Offset(0f, sy(splitThreshold)), Offset(size.width, sy(splitThreshold)), strokeWidth = 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
            }
        }

        // Regression line + residuals
        if (lineWB != null) {
            val (w, b) = lineWB
            points.forEach { p ->
                val py = w * p.x + b
                drawLine(
                    ClassColorC.copy(alpha = 0.6f),
                    Offset(sx(p.x), sy(p.y)),
                    Offset(sx(p.x), sy(py)),
                    strokeWidth = 2.5f
                )
            }
            drawLine(
                primary,
                Offset(sx(xMin), sy(w * xMin + b)),
                Offset(sx(xMax), sy(w * xMax + b)),
                strokeWidth = 5.5f
            )
        }

        // KNN neighbor rays
        if (queryPoint != null) {
            neighbors.forEach { nb ->
                drawLine(
                    ClassColorC.copy(alpha = 0.85f),
                    Offset(sx(queryPoint.x), sy(queryPoint.y)),
                    Offset(sx(nb.x), sy(nb.y)),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            }
        }

        // Data points (distinct shapes for accessibility!)
        points.forEach { p ->
            val col = classPalette[abs(p.label) % classPalette.size]
            val c = Offset(sx(p.x), sy(p.y))
            when (abs(p.label) % 3) {
                0 -> drawCircle(col, radius = 10f, center = c)
                1 -> drawRect(col, topLeft = Offset(c.x - 9f, c.y - 9f), size = Size(18f, 18f))
                else -> {
                    val tri = Path().apply {
                        moveTo(c.x, c.y - 11f); lineTo(c.x - 10f, c.y + 8f); lineTo(c.x + 10f, c.y + 8f); close()
                    }
                    drawPath(tri, col)
                }
            }
            drawCircle(Color.White.copy(alpha = 0.7f), radius = 10f, center = c, style = Stroke(1.5f))
        }

        // K-Means centroids
        centroids.forEachIndexed { idx, c ->
            val col = classPalette[idx % classPalette.size]
            val pt = Offset(sx(c.x), sy(c.y))
            drawCircle(Color.White, radius = 15f, center = pt)
            drawCircle(col, radius = 11f, center = pt, style = Stroke(4f))
        }

        // KNN query point
        if (queryPoint != null) {
            val pt = Offset(sx(queryPoint.x), sy(queryPoint.y))
            drawCircle(Color.White, radius = 13f, center = pt)
            drawCircle(ClassColorC, radius = 9f, center = pt)
        }
    }
}

@Composable
fun CorrelationHeatmapCanvas(
    labels: List<String>,
    matrix: List<List<Double>>,
    height: Dp = 200.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val primary = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
    ) {
        val n = labels.size
        if (n == 0) return@Canvas
        val padLeft = 110f; val padTop = 36f
        val cellW = (size.width - padLeft - 16f) / n
        val cellH = (size.height - padTop - 16f) / n
        for (r in 0 until n) {
            drawAxisLabel(labels[r].take(8), 12f, padTop + r * cellH + cellH * 0.6f, textColor, 20f)
            drawAxisLabel(labels[r].take(6), padLeft + r * cellW + 8f, padTop - 10f, textColor, 18f)
            for (c in 0 until n) {
                val v = matrix[r][c]
                val col = if (v >= 0) primary.copy(alpha = (v.toFloat()).coerceIn(0.08f, 0.9f))
                else ClassColorB.copy(alpha = (abs(v).toFloat()).coerceIn(0.08f, 0.9f))
                drawRoundRect(
                    col,
                    topLeft = Offset(padLeft + c * cellW + 2f, padTop + r * cellH + 2f),
                    size = Size(cellW - 4f, cellH - 4f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawAxisLabel(
                    formatNum(v, 2),
                    padLeft + c * cellW + cellW * 0.22f,
                    padTop + r * cellH + cellH * 0.58f,
                    textColor,
                    20f
                )
            }
        }
    }
}

@Composable
fun NeuralNetCanvas(
    wIH: Array<DoubleArray>,
    wHO: DoubleArray,
    hiddenActivations: List<Double> = emptyList(),
    outputActivation: Double = 0.5,
    height: Dp = 200.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val primary = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
    ) {
        val hCount = wHO.size
        val xIn = size.width * 0.16f
        val xHid = size.width * 0.50f
        val xOut = size.width * 0.84f

        val inNodes = List(2) { i -> Offset(xIn, size.height * (0.33f + i * 0.34f)) }
        val hidNodes = List(hCount) { h ->
            val frac = if (hCount == 1) 0.5f else (0.2f + 0.6f * h / (hCount - 1))
            Offset(xHid, size.height * frac)
        }
        val outNode = Offset(xOut, size.height * 0.5f)

        // Connections input -> hidden
        for (h in 0 until hCount) {
            for (i in 0 until 2) {
                val w = wIH[h][i]
                val col = if (w >= 0) primary else ClassColorB
                drawLine(col.copy(alpha = (abs(w).toFloat() / 3f).coerceIn(0.25f, 0.95f)), inNodes[i], hidNodes[h], strokeWidth = (abs(w).toFloat() * 2.2f).coerceIn(2f, 8f))
            }
        }
        // Connections hidden -> output
        for (h in 0 until hCount) {
            val w = wHO[h]
            val col = if (w >= 0) primary else ClassColorB
            drawLine(col.copy(alpha = (abs(w).toFloat() / 3f).coerceIn(0.25f, 0.95f)), hidNodes[h], outNode, strokeWidth = (abs(w).toFloat() * 2.2f).coerceIn(2f, 8f))
        }

        // Draw nodes
        inNodes.forEachIndexed { idx, p ->
            drawCircle(bg, 22f, p)
            drawCircle(textColor, 22f, p, style = Stroke(3f))
            drawAxisLabel("x${idx + 1}", p.x - 11f, p.y + 8f, textColor, 22f)
        }
        hidNodes.forEachIndexed { h, p ->
            val a = hiddenActivations.getOrNull(h) ?: 0.0
            val fill = if (a >= 0) primary.copy(alpha = abs(a).toFloat().coerceIn(0.1f, 0.85f))
            else ClassColorB.copy(alpha = abs(a).toFloat().coerceIn(0.1f, 0.85f))
            drawCircle(bg, 22f, p)
            drawCircle(fill, 22f, p)
            drawCircle(primary, 22f, p, style = Stroke(3f))
            drawAxisLabel("h${h + 1}", p.x - 11f, p.y + 8f, textColor, 20f)
        }
        drawCircle(bg, 26f, outNode)
        drawCircle(primary.copy(alpha = outputActivation.toFloat().coerceIn(0.1f, 0.9f)), 26f, outNode)
        drawCircle(primary, 26f, outNode, style = Stroke(3.5f))
        drawAxisLabel(formatNum(outputActivation, 2), outNode.x - 20f, outNode.y + 8f, textColor, 20f)
    }
}

@Composable
fun DecisionTreeCanvas(
    featureName: String,
    threshold: Double,
    leftCounts: Map<Int, Int>,
    rightCounts: Map<Int, Int>,
    height: Dp = 170.dp,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerLowest
    val border = MaterialTheme.colorScheme.outlineVariant
    val primary = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
    ) {
        val rootCenter = Offset(size.width * 0.5f, 44f)
        val leftCenter = Offset(size.width * 0.25f, size.height - 46f)
        val rightCenter = Offset(size.width * 0.75f, size.height - 46f)
        drawLine(primary, rootCenter, leftCenter, strokeWidth = 3.5f)
        drawLine(ClassColorB, rootCenter, rightCenter, strokeWidth = 3.5f)

        // Root box
        drawRoundRect(bg, Offset(rootCenter.x - 140f, rootCenter.y - 26f), Size(280f, 52f), CornerRadius(12f, 12f))
        drawRoundRect(primary, Offset(rootCenter.x - 140f, rootCenter.y - 26f), Size(280f, 52f), CornerRadius(12f, 12f), style = Stroke(3f))
        drawAxisLabel("$featureName ≤ ${formatNum(threshold, 2)} ?", rootCenter.x - 90f, rootCenter.y + 8f, textColor, 24f)

        drawAxisLabel("YES", size.width * 0.30f, size.height * 0.52f, primary, 20f)
        drawAxisLabel("NO", size.width * 0.65f, size.height * 0.52f, ClassColorB, 20f)

        // Left leaf
        val lText = "A:${leftCounts[0] ?: 0}  B:${leftCounts[1] ?: 0}"
        drawRoundRect(primary.copy(alpha = 0.2f), Offset(leftCenter.x - 95f, leftCenter.y - 24f), Size(190f, 48f), CornerRadius(12f, 12f))
        drawRoundRect(primary, Offset(leftCenter.x - 95f, leftCenter.y - 24f), Size(190f, 48f), CornerRadius(12f, 12f), style = Stroke(2.5f))
        drawAxisLabel(lText, leftCenter.x - 56f, leftCenter.y + 8f, textColor, 22f)

        // Right leaf
        val rText = "A:${rightCounts[0] ?: 0}  B:${rightCounts[1] ?: 0}"
        drawRoundRect(ClassColorB.copy(alpha = 0.2f), Offset(rightCenter.x - 95f, rightCenter.y - 24f), Size(190f, 48f), CornerRadius(12f, 12f))
        drawRoundRect(ClassColorB, Offset(rightCenter.x - 95f, rightCenter.y - 24f), Size(190f, 48f), CornerRadius(12f, 12f), style = Stroke(2.5f))
        drawAxisLabel(rText, rightCenter.x - 56f, rightCenter.y + 8f, textColor, 22f)
    }
}
