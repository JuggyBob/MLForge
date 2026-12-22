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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.ui.components.ForgeCard
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.MetricChip
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private fun fmt2(v: Double, d: Int = 3) = String.format(Locale.US, "%.${d}f", v)

private fun factorial(n: Int): Double {
    var acc = 1.0
    for (i in 2..n) acc *= i
    return acc
}

@Composable
fun TaylorSeriesLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var fnIdx by remember { mutableIntStateOf(0) } // 0=sin, 1=cos, 2=exp
    var degree by remember { mutableIntStateOf(3) }
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    fun exact(x: Double): Double = when (fnIdx) {
        0 -> sin(x); 1 -> cos(x); else -> exp(x)
    }

    fun approx(x: Double): Double {
        var s = 0.0
        for (n in 0..degree) {
            when (fnIdx) {
                0 -> if (n % 2 == 1) s += (if (((n - 1) / 2) % 2 == 0) 1.0 else -1.0) * x.pow(n) / factorial(n)
                1 -> if (n % 2 == 0) s += (if ((n / 2) % 2 == 0) 1.0 else -1.0) * x.pow(n) / factorial(n)
                else -> s += x.pow(n) / factorial(n)
            }
        }
        return s
    }

    val errAt2 = abs(exact(2.0) - approx(2.0))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill("sin(x)", fnIdx == 0, { fnIdx = 0 })
                SelectablePill("cos(x)", fnIdx == 1, { fnIdx = 1 })
                SelectablePill("exp(x)", fnIdx == 2, { fnIdx = 2 })
            }
        }
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(215.dp)) {
                    val midX = size.width / 2f; val midY = size.height / 2f
                    drawLine(outline, Offset(0f, midY), Offset(size.width, midY), 1.5f)
                    drawLine(outline, Offset(midX, 0f), Offset(midX, size.height), 1.5f)
                    val pEx = Path(); val pAp = Path()
                    val xMax = if (fnIdx == 2) 2.6 else PI
                    val yScale = if (fnIdx == 2) size.height / 16f else size.height / 3.6f
                    for (i in 0..100) {
                        val x = -xMax + 2 * xMax * i / 100.0
                        val px = (i / 100f) * size.width
                        val ye = (midY - exact(x) * yScale).toFloat().coerceIn(-30f, size.height + 30f)
                        val ya = (midY - approx(x) * yScale).toFloat().coerceIn(-30f, size.height + 30f)
                        if (i == 0) { pEx.moveTo(px, ye); pAp.moveTo(px, ya) } else { pEx.lineTo(px, ye); pAp.lineTo(px, ya) }
                    }
                    drawPath(pEx, SemanticSuccess, style = Stroke(3.5f))
                    drawPath(pAp, primary, style = Stroke(4.5f))
                }
            }
        }
        item {
            ForgeCard {
                Text("${tr(language, "Polynomial Degree", "Grado Polinomio")}: $degree · |err(2)| = ${fmt2(errAt2)}", style = MaterialTheme.typography.titleSmall)
                Slider(degree.toFloat(), { degree = it.toInt(); onReport("deg=$degree", "err=${fmt2(errAt2)}") }, valueRange = 0f..9f, steps = 8)
                Text(
                    tr(language, "Green = exact curve, Blue = Taylor polynomial around x = 0.", "Verde = curva esatta, Blu = polinomio di Taylor attorno a x = 0."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PartialsContourLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var mode by remember { mutableIntStateOf(0) } // 0=bowl, 1=saddle
    var px by remember { mutableFloatStateOf(1.5f) }
    var py by remember { mutableFloatStateOf(1.2f) }
    val z = if (mode == 0) px * px + 2f * py * py else px * px - py * py
    val gx = 2f * px
    val gy = if (mode == 0) 4f * py else -2f * py
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill(tr(language, "Bowl (x² + 2y²)", "Valle (x² + 2y²)"), mode == 0, { mode = 0 })
                SelectablePill(tr(language, "Saddle (x² − y²)", "Sella (x² − y²)"), mode == 1, { mode = 1 })
            }
        }
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(215.dp)) {
                    val cx = size.width / 2f; val cy = size.height / 2f; val s = 38f
                    listOf(0.8f, 1.5f, 2.2f, 2.9f).forEach { r ->
                        drawCircle(outline.copy(alpha = 0.6f), r * s, Offset(cx, cy), style = Stroke(1.8f))
                    }
                    val dot = Offset(cx + px * s, cy - py * s)
                    val gLen = sqrt((gx * gx + gy * gy).toDouble()).coerceAtLeast(0.01).toFloat()
                    val arrow = Offset(dot.x + (gx / gLen) * 44f, dot.y - (gy / gLen) * 44f)
                    val down = Offset(dot.x - (gx / gLen) * 44f, dot.y + (gy / gLen) * 44f)
                    drawLine(ClassColorB, dot, arrow, 5f, StrokeCap.Round)
                    drawLine(SemanticSuccess, dot, down, 5f, StrokeCap.Round)
                    drawCircle(primary, 9f, dot)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("f(x,y)", fmt2(z.toDouble(), 2), Modifier.weight(1f))
                MetricChip("∂f/∂x", fmt2(gx.toDouble(), 2), Modifier.weight(1f))
                MetricChip("∂f/∂y", fmt2(gy.toDouble(), 2), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text("x = ${fmt2(px.toDouble(), 1)}"); Slider(px, { px = it; onReport("($px,$py)", "∇f=($gx,$gy)") }, valueRange = -2.5f..2.5f)
                Text("y = ${fmt2(py.toDouble(), 1)}"); Slider(py, { py = it }, valueRange = -2.5f..2.5f)
                Text(
                    tr(language, "Red = +∇f (steepest climb), Green = −∇f (gradient descent step).", "Rosso = +∇f (salita), Verde = −∇f (discesa del gradiente)."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun OptimizersCompareLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var lr by remember { mutableFloatStateOf(0.08f) }
    var steps by remember { mutableIntStateOf(25) }

    val trails = remember(lr, steps) {
        fun simulate(opt: Int): List<Pair<Double, Double>> {
            var x = -3.0; var y = 2.0
            var vx = 0.0; var vy = 0.0
            var sx = 0.0; var sy = 0.0
            val pts = mutableListOf(x to y)
            for (t in 1..steps) {
                // Elongated ravine: f(x,y) = 0.5*x^2 + 6*y^2
                val gx = x; val gy = 12.0 * y
                when (opt) {
                    0 -> { x -= lr * gx; y -= lr * gy } // SGD
                    1 -> { vx = 0.8 * vx + gx; vy = 0.8 * vy + gy; x -= lr * 0.5 * vx; y -= lr * 0.5 * vy } // Momentum
                    2 -> { sx = 0.9 * sx + 0.1 * gx * gx; sy = 0.9 * sy + 0.1 * gy * gy; x -= lr * 2.5 * gx / (sqrt(sx) + 1e-6); y -= lr * 2.5 * gy / (sqrt(sy) + 1e-6) } // RMSProp
                    else -> {
                        vx = 0.9 * vx + 0.1 * gx; vy = 0.9 * vy + 0.1 * gy
                        sx = 0.99 * sx + 0.01 * gx * gx; sy = 0.99 * sy + 0.01 * gy * gy
                        val vxh = vx / (1 - 0.9.pow(t)); val vyh = vy / (1 - 0.9.pow(t))
                        val sxh = sx / (1 - 0.99.pow(t)); val syh = sy / (1 - 0.99.pow(t))
                        x -= lr * 2.5 * vxh / (sqrt(sxh) + 1e-6); y -= lr * 2.5 * vyh / (sqrt(syh) + 1e-6)
                    }
                }
                pts.add(x.coerceIn(-4.5, 4.5) to y.coerceIn(-3.0, 3.0))
            }
            return pts
        }
        listOf(simulate(0), simulate(1), simulate(2), simulate(3))
    }

    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outlineVariant
    val colors = listOf(ClassColorB, tertiary, primary, SemanticSuccess)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(215.dp)) {
                    val cx = size.width / 2f; val cy = size.height / 2f
                    val sx = size.width / 9f; val sy = size.height / 6f
                    drawCircle(SemanticSuccess.copy(alpha = 0.4f), 8f, Offset(cx, cy))
                    drawLine(outline, Offset(0f, cy), Offset(size.width, cy), 1f)
                    drawLine(outline, Offset(cx, 0f), Offset(cx, size.height), 1f)
                    trails.forEachIndexed { idx, pts ->
                        val p = Path()
                        pts.forEachIndexed { i, (x, y) ->
                            val pt = Offset(cx + (x * sx).toFloat(), cy - (y * sy).toFloat())
                            if (i == 0) p.moveTo(pt.x, pt.y) else p.lineTo(pt.x, pt.y)
                        }
                        drawPath(p, colors[idx], style = Stroke(3.8f, cap = StrokeCap.Round))
                    }
                }
            }
        }
        item {
            ForgeCard {
                Text(
                    tr(language, "Red: SGD · Purple: Momentum · Blue: RMSProp · Green: Adam", "Rosso: SGD · Viola: Momentum · Blu: RMSProp · Verde: Adam"),
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(Modifier.height(6.dp))
                Text("${tr(language, "Learning Rate", "Learning Rate")}: ${fmt2(lr.toDouble(), 3)}")
                Slider(lr, { lr = it; onReport("lr=${fmt2(lr.toDouble(),3)}", "steps=$steps") }, valueRange = 0.01f..0.16f)
                Text("${tr(language, "Iterations", "Iterazioni")}: $steps")
                Slider(steps.toFloat(), { steps = it.toInt() }, valueRange = 5f..60f)
            }
        }
    }
}

@Composable
fun BayesUpdaterLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var prior by remember { mutableFloatStateOf(0.01f) }
    var sens by remember { mutableFloatStateOf(0.95f) }
    var spec by remember { mutableFloatStateOf(0.90f) }
    val pPos = prior * sens + (1f - prior) * (1f - spec)
    val posterior = if (pPos == 0f) 0f else (prior * sens) / pPos
    val primary = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("Prior", "${fmt2(prior * 100.0, 1)}%", Modifier.weight(1f))
                MetricChip("P(+)", "${fmt2(pPos * 100.0, 1)}%", Modifier.weight(1f))
                MetricChip("P(D|+)", "${fmt2(posterior * 100.0, 1)}%", Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                    val h = 34f
                    drawRect(primary.copy(alpha = 0.25f), Offset(0f, 12f), Size(size.width, h))
                    drawRect(primary, Offset(0f, 12f), Size(size.width * prior, h))
                    drawRect(SemanticSuccess.copy(alpha = 0.25f), Offset(0f, 64f), Size(size.width, h))
                    drawRect(SemanticSuccess, Offset(0f, 64f), Size(size.width * posterior, h))
                }
                Text(tr(language, "Top: Prior prevalence · Bottom: Updated Posterior P(Disease | Positive)", "Sopra: Prior · Sotto: Probabilità a posteriori P(Malattia | Positivo)"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            ForgeCard {
                Text("${tr(language, "Base Rate (Prior)", "Prevalenza")}: ${fmt2(prior * 100.0, 1)}%"); Slider(prior, { prior = it; onReport("prior=${fmt2(prior*100.0,1)}%", "post=${fmt2(posterior*100.0,1)}%") }, valueRange = 0.005f..0.5f)
                Text("${tr(language, "Sensitivity (TPR)", "Sensibilità")}: ${fmt2(sens * 100.0, 1)}%"); Slider(sens, { sens = it }, valueRange = 0.5f..0.999f)
                Text("${tr(language, "Specificity (TNR)", "Specificità")}: ${fmt2(spec * 100.0, 1)}%"); Slider(spec, { spec = it }, valueRange = 0.5f..0.999f)
            }
        }
    }
}

@Composable
fun CltSimulatorLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var sampleSize by remember { mutableIntStateOf(10) }
    var seed by remember { mutableIntStateOf(1) }
    val bins = remember(sampleSize, seed) {
        val rng = Random(seed * 997 + sampleSize)
        val hist = IntArray(20)
        repeat(800) {
            var sum = 0.0
            repeat(sampleSize) { sum += rng.nextDouble().pow(2.0) } // skewed base distribution!
            val avg = sum / sampleSize
            val b = (avg * 19.99).toInt().coerceIn(0, 19)
            hist[b]++
        }
        hist
    }
    val maxCount = (bins.maxOrNull() ?: 1).coerceAtLeast(1)
    val primary = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard {
                Canvas(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                    val bw = size.width / bins.size
                    bins.forEachIndexed { i, count ->
                        val h = (count.toFloat() / maxCount) * (size.height - 16f)
                        drawRect(primary, Offset(i * bw + 2f, size.height - h), Size(bw - 4f, h))
                    }
                }
            }
        }
        item {
            ForgeCard {
                Text("${tr(language, "Sample size n per mean", "Dimensione campione n")}: $sampleSize", style = MaterialTheme.typography.titleSmall)
                Slider(sampleSize.toFloat(), { sampleSize = it.toInt(); onReport("n=$sampleSize", "800 means") }, valueRange = 1f..40f)
                PrimaryForgeButton(tr(language, "Resample 800 Means", "Ricampiona 800 Medie"), onClick = { seed++ }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Text(
                    tr(language, "Base draws are strongly skewed (U²). As n grows, the distribution of sample means turns bell-shaped!", "La distribuzione di base è asimmetrica (U²). Al crescere di n, la media diventa Gaussiana!"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
