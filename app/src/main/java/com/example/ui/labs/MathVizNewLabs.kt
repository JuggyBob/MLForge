package com.example.ui.labs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.components.ForgeCard
import com.example.ui.components.FormulaBlock
import com.example.ui.components.MetricChip
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private fun fmt(v: Double, d: Int = 2) = String.format(Locale.US, "%.${d}f", v)

@Composable
fun UnitCircleLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var deg by remember { mutableFloatStateOf(45f) }
    val rad = deg * PI / 180.0
    val cxVal = cos(rad)
    val syVal = sin(rad)
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(230.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension * 0.4f
                    drawLine(outline, Offset(center.x - r * 1.2f, center.y), Offset(center.x + r * 1.2f, center.y), 2f)
                    drawLine(outline, Offset(center.x, center.y - r * 1.2f), Offset(center.x, center.y + r * 1.2f), 2f)
                    drawCircle(outline, r, center, style = Stroke(2.5f))
                    val px = center.x + (cxVal * r).toFloat()
                    val py = center.y - (syVal * r).toFloat()
                    drawLine(SemanticSuccess, center, Offset(px, center.y), 5f, StrokeCap.Round)
                    drawLine(ClassColorB, Offset(px, center.y), Offset(px, py), 5f, StrokeCap.Round)
                    drawLine(primary, center, Offset(px, py), 5f, StrokeCap.Round)
                    drawCircle(primary, 9f, Offset(px, py))
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("cos θ", fmt(cxVal, 3), Modifier.weight(1f))
                MetricChip("sin θ", fmt(syVal, 3), Modifier.weight(1f))
                MetricChip("rad", fmt(rad, 2), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text("${tr(language, "Angle", "Angolo")}: ${deg.toInt()}° (tan = ${if (abs(cxVal) < 0.01) "∞" else fmt(syVal / cxVal)})", style = MaterialTheme.typography.titleSmall)
                Slider(value = deg, onValueChange = { deg = it; onReport("θ=${it.toInt()}°", "cos=${fmt(cos(it * PI / 180))}, sin=${fmt(sin(it * PI / 180))}") }, valueRange = 0f..360f)
                FormulaBlock("cos²θ + sin²θ = ${fmt(cxVal * cxVal + syVal * syVal, 2)}")
                OutlinedForgeButton(tr(language, "Reset", "Reset"), onClick = { deg = 45f }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun PolynomialExplorerLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var a by remember { mutableFloatStateOf(0.5f) }
    var b by remember { mutableFloatStateOf(0f) }
    var c by remember { mutableFloatStateOf(-2f) }
    var d by remember { mutableFloatStateOf(0f) }
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                    val midX = size.width / 2f
                    val midY = size.height / 2f
                    drawLine(outline, Offset(0f, midY), Offset(size.width, midY), 2f)
                    drawLine(outline, Offset(midX, 0f), Offset(midX, size.height), 2f)
                    val path = Path()
                    val xRange = 4.0
                    val yScale = size.height / 14f
                    for (i in 0..100) {
                        val x = -xRange + 2 * xRange * i / 100.0
                        val y = a * x * x * x + b * x * x + c * x + d
                        val px = (i / 100f) * size.width
                        val py = (midY - y * yScale).toFloat().coerceIn(-40f, size.height + 40f)
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(path, primary, style = Stroke(4.5f, cap = StrokeCap.Round))
                }
            }
        }
        item {
            ForgeCard {
                FormulaBlock("f(x) = ${fmt(a.toDouble(), 1)}x³ + ${fmt(b.toDouble(), 1)}x² + ${fmt(c.toDouble(), 1)}x + ${fmt(d.toDouble(), 1)}")
                Text(trFmt(language, "a (cubic) = {0}", fmt(a.toDouble(), 1))); Slider(a, { a = it; onReport("a=${fmt(a.toDouble(),1)}", "f(1)=${fmt((a+b+c+d).toDouble(),2)}") }, valueRange = -2f..2f)
                Text(trFmt(language, "b (quadratic) = {0}", fmt(b.toDouble(), 1))); Slider(b, { b = it }, valueRange = -3f..3f)
                Text(trFmt(language, "c (linear) = {0}", fmt(c.toDouble(), 1))); Slider(c, { c = it }, valueRange = -4f..4f)
                Text(trFmt(language, "d (intercept) = {0}", fmt(d.toDouble(), 1))); Slider(d, { d = it }, valueRange = -4f..4f)
                OutlinedForgeButton(tr(language, "Reset", "Reset"), onClick = { a = 0.5f; b = 0f; c = -2f; d = 0f }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun VectorProjectionLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var ux by remember { mutableFloatStateOf(3f) }
    var uy by remember { mutableFloatStateOf(1f) }
    var vx by remember { mutableFloatStateOf(2f) }
    var vy by remember { mutableFloatStateOf(3f) }
    val uu = (ux * ux + uy * uy).coerceAtLeast(0.001f)
    val scale = (vx * ux + vy * uy) / uu
    val px = scale * ux
    val py = scale * uy
    val rx = vx - px
    val ry = vy - py
    val resNorm = sqrt((rx * rx + ry * ry).toDouble())
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(230.dp)) {
                    val o = Offset(size.width * 0.28f, size.height * 0.72f)
                    val s = 34f
                    drawLine(outline, Offset(0f, o.y), Offset(size.width, o.y), 1.5f)
                    drawLine(outline, Offset(o.x, 0f), Offset(o.x, size.height), 1.5f)
                    val uEnd = Offset(o.x + ux * s, o.y - uy * s)
                    val vEnd = Offset(o.x + vx * s, o.y - vy * s)
                    val pEnd = Offset(o.x + px * s, o.y - py * s)
                    drawLine(outline, o, uEnd, 5f, StrokeCap.Round)
                    drawLine(primary, o, vEnd, 5f, StrokeCap.Round)
                    drawLine(SemanticSuccess, o, pEnd, 6f, StrokeCap.Round)
                    drawLine(ClassColorB, pEnd, vEnd, 3.5f, StrokeCap.Round)
                    drawCircle(SemanticSuccess, 7f, pEnd)
                    drawCircle(primary, 7f, vEnd)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(tr(language, "proj coef", "coeff. proiez."), fmt(scale.toDouble()), Modifier.weight(1f))
                MetricChip("‖residual‖", fmt(resNorm), Modifier.weight(1f))
                MetricChip("proj·res", fmt((px * rx + py * ry).toDouble(), 2), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text("v = (${fmt(vx.toDouble(), 1)}, ${fmt(vy.toDouble(), 1)}) · u = (${fmt(ux.toDouble(), 1)}, ${fmt(uy.toDouble(), 1)})", style = MaterialTheme.typography.titleSmall)
                Slider(vx, { vx = it; onReport("v=(${fmt(vx.toDouble(),1)},${fmt(vy.toDouble(),1)})", "‖res‖=${fmt(resNorm)}") }, valueRange = -2f..5f)
                Slider(vy, { vy = it }, valueRange = -2f..5f)
                Slider(ux, { ux = it }, valueRange = 0.5f..5f)
                Slider(uy, { uy = it }, valueRange = -2f..4f)
                Text(
                    tr(language, "Orthogonal residual (red) is always perpendicular to u (dot ≈ 0) — the geometry behind least squares & Gram-Schmidt.", "Il residuo (rosso) è sempre perpendicolare a u — base dei minimi quadrati e di Gram-Schmidt."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EigenGeometryLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var a by remember { mutableFloatStateOf(2f) }
    var b by remember { mutableFloatStateOf(0.5f) }
    var c by remember { mutableFloatStateOf(0.5f) }
    var d by remember { mutableFloatStateOf(1f) }
    val trace = a + d
    val det = a * d - b * c
    val disc = trace * trace - 4f * det
    val eigenText = if (disc >= 0f) {
        val sd = sqrt(disc.toDouble())
        "λ₁=${fmt((trace + sd) / 2.0)}, λ₂=${fmt((trace - sd) / 2.0)}"
    } else {
        "Complex: ${fmt(trace / 2.0)} ± ${fmt(sqrt(-disc.toDouble()) / 2.0)}i"
    }
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                    val o = Offset(size.width / 2f, size.height / 2f)
                    val s = 34f
                    drawLine(outline, Offset(0f, o.y), Offset(size.width, o.y), 1.5f)
                    drawLine(outline, Offset(o.x, 0f), Offset(o.x, size.height), 1.5f)
                    val unit = listOf(0f to 0f, 1f to 0f, 1f to 1f, 0f to 1f)
                    val pOrig = Path().apply {
                        unit.forEachIndexed { i, (x, y) ->
                            val pt = Offset(o.x + x * s, o.y - y * s)
                            if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }
                    drawPath(pOrig, outline, style = Stroke(2.5f))
                    val pTrans = Path().apply {
                        unit.forEachIndexed { i, (x, y) ->
                            val tx = a * x + b * y
                            val ty = c * x + d * y
                            val pt = Offset(o.x + tx * s, o.y - ty * s)
                            if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }
                    drawPath(pTrans, primary.copy(alpha = 0.25f))
                    drawPath(pTrans, primary, style = Stroke(4f))
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(tr(language, "trace", "traccia"), fmt(trace.toDouble()), Modifier.weight(1f))
                MetricChip(tr(language, "det (area)", "det (area)"), fmt(det.toDouble()), Modifier.weight(1f))
                MetricChip("Δ", fmt(disc.toDouble()), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(eigenText, style = MaterialTheme.typography.titleSmall, color = primary)
                Slider(a, { a = it; onReport("det=${fmt(det.toDouble())}", eigenText) }, valueRange = -2.5f..3f)
                Slider(b, { b = it }, valueRange = -2f..2f)
                Slider(c, { c = it }, valueRange = -2f..2f)
                Slider(d, { d = it }, valueRange = -2.5f..3f)
                OutlinedForgeButton(tr(language, "Reset", "Reset"), onClick = { a = 2f; b = 0.5f; c = 0.5f; d = 1f }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun LinearSystems2DLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var m1 by remember { mutableFloatStateOf(1f) }
    var b1 by remember { mutableFloatStateOf(1f) }
    var m2 by remember { mutableFloatStateOf(-1f) }
    var b2 by remember { mutableFloatStateOf(3f) }
    val parallel = abs(m1 - m2) < 0.05f
    val ix = if (parallel) 0f else (b2 - b1) / (m1 - m2)
    val iy = m1 * ix + b1
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                    val midX = size.width / 2f; val midY = size.height / 2f; val s = 26f
                    drawLine(outline, Offset(0f, midY), Offset(size.width, midY), 1.5f)
                    drawLine(outline, Offset(midX, 0f), Offset(midX, size.height), 1.5f)
                    drawLine(primary, Offset(0f, midY - (m1 * (-midX / s) + b1) * s), Offset(size.width, midY - (m1 * (midX / s) + b1) * s), 4f)
                    drawLine(ClassColorB, Offset(0f, midY - (m2 * (-midX / s) + b2) * s), Offset(size.width, midY - (m2 * (midX / s) + b2) * s), 4f)
                    if (!parallel) drawCircle(SemanticSuccess, 9f, Offset(midX + ix * s, midY - iy * s))
                }
            }
        }
        item {
            ForgeCard {
                Text(
                    text = when {
                        parallel && abs(b1 - b2) < 0.1f -> tr(language, "Infinite solutions (coincident lines)", "Infinite soluzioni (rette coincidenti)")
                        parallel -> tr(language, "No solution (parallel singular system)", "Nessuna soluzione (sistema singolare)")
                        else -> "${tr(language, "Solution", "Soluzione")}: (${fmt(ix.toDouble())}, ${fmt(iy.toDouble())})"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (parallel) ClassColorB else SemanticSuccess
                )
                Spacer(Modifier.height(4.dp))
                Text("L1: y = ${fmt(m1.toDouble(),1)}x + ${fmt(b1.toDouble(),1)}"); Slider(m1, { m1 = it; onReport("m1=${fmt(m1.toDouble(),1)}", "x=${fmt(ix.toDouble())}") }, valueRange = -3f..3f)
                Slider(b1, { b1 = it }, valueRange = -3f..4f)
                Text("L2: y = ${fmt(m2.toDouble(),1)}x + ${fmt(b2.toDouble(),1)}"); Slider(m2, { m2 = it }, valueRange = -3f..3f)
                Slider(b2, { b2 = it }, valueRange = -3f..4f)
            }
        }
    }
}
