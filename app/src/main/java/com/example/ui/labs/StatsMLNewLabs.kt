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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.components.ForgeCard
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
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private fun fmtS(v: Double, d: Int = 3) = String.format(Locale.US, "%.${d}f", v)

private fun normalPdf(x: Double): Double = exp(-0.5 * x * x) / sqrt(2.0 * PI)

// Abramowitz-Stegun approximation for erf(x)
private fun erf(x: Double): Double {
    val sign = if (x < 0) -1.0 else 1.0
    val ax = abs(x)
    val t = 1.0 / (1.0 + 0.3275911 * ax)
    val poly = (((((1.061405429 * t - 1.453152027) * t) + 1.421413741) * t - 0.284496736) * t + 0.254829592) * t
    return sign * (1.0 - poly * exp(-ax * ax))
}

private fun normalCdf(z: Double): Double = 0.5 * (1.0 + erf(z / sqrt(2.0)))

private fun invNormalZ(confidence: Float): Double = when {
    confidence >= 0.99f -> 2.576
    confidence >= 0.95f -> 1.960
    confidence >= 0.90f -> 1.645
    else -> 1.282
}

@Composable
fun HypothesisTestLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var zScore by remember { mutableFloatStateOf(2.15f) }
    var alpha by remember { mutableFloatStateOf(0.05f) }
    var twoTailed by remember { mutableIntStateOf(1) } // 1 = two-tailed, 0 = right-tailed

    val pValue = if (twoTailed == 1) {
        2.0 * (1.0 - normalCdf(abs(zScore.toDouble())))
    } else {
        1.0 - normalCdf(zScore.toDouble())
    }
    val reject = pValue < alpha
    val zCrit = when {
        twoTailed == 1 && alpha <= 0.011f -> 2.576
        twoTailed == 1 && alpha <= 0.051f -> 1.960
        twoTailed == 1 -> 1.645
        alpha <= 0.011f -> 2.326
        alpha <= 0.051f -> 1.645
        else -> 1.282
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    LaunchedEffect(zScore, alpha, pValue, reject) {
        onReport("z=${fmtS(zScore.toDouble(), 2)}, alpha=$alpha", "p=${fmtS(pValue, 4)}, reject=$reject")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("z", fmtS(zScore.toDouble(), 2), Modifier.weight(1f))
                MetricChip("p-value", fmtS(pValue, 4), Modifier.weight(1f))
                MetricChip(
                    tr(language, "Decision", "Decisione"),
                    if (reject) tr(language, "Reject H₀", "Rifiuta H₀") else tr(language, "Keep H₀", "Mantieni H₀"),
                    Modifier.weight(1f)
                )
            }
        }
        item {
            ForgeCard {
                Text(
                    tr(language, "Standard Normal z-Test Rejection Region", "Regione di Rifiuto Test z Normale Standard"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(210.dp)) {
                    val w = size.width
                    val h = size.height
                    val xMin = -4.0
                    val xMax = 4.0
                    val baseY = h - 22f
                    val scaleY = (h - 38f) / 0.42f
                    fun sx(x: Double) = ((x - xMin) / (xMax - xMin) * w).toFloat()
                    fun sy(y: Double) = baseY - (y * scaleY).toFloat()

                    // Rejection shaded tails
                    val steps = 160
                    val rightTail = Path()
                    val leftTail = Path()
                    var rStarted = false
                    var lStarted = false
                    for (i in 0..steps) {
                        val x = xMin + (xMax - xMin) * i / steps
                        val y = normalPdf(x)
                        if (x >= zCrit) {
                            if (!rStarted) { rightTail.moveTo(sx(x), baseY); rStarted = true }
                            rightTail.lineTo(sx(x), sy(y))
                        }
                        if (twoTailed == 1 && x <= -zCrit) {
                            if (!lStarted) { leftTail.moveTo(sx(x), baseY); lStarted = true }
                            leftTail.lineTo(sx(x), sy(y))
                        }
                    }
                    if (rStarted) { rightTail.lineTo(sx(xMax), baseY); rightTail.close(); drawPath(rightTail, ClassColorB.copy(alpha = 0.28f)) }
                    if (lStarted) { leftTail.lineTo(sx(-zCrit), baseY); leftTail.close(); drawPath(leftTail, ClassColorB.copy(alpha = 0.28f)) }

                    // Bell curve
                    val curve = Path()
                    for (i in 0..steps) {
                        val x = xMin + (xMax - xMin) * i / steps
                        val px = sx(x); val py = sy(normalPdf(x))
                        if (i == 0) curve.moveTo(px, py) else curve.lineTo(px, py)
                    }
                    drawLine(outlineColor, Offset(0f, baseY), Offset(w, baseY), strokeWidth = 2f)
                    drawPath(curve, primaryColor, style = Stroke(3.5f))

                    // Observed z marker
                    val zx = sx(zScore.toDouble().coerceIn(xMin, xMax))
                    drawLine(
                        if (reject) ClassColorB else SemanticSuccess,
                        Offset(zx, 12f), Offset(zx, baseY),
                        strokeWidth = 4f
                    )
                    drawCircle(
                        if (reject) ClassColorB else SemanticSuccess,
                        radius = 7f,
                        center = Offset(zx, sy(normalPdf(zScore.toDouble().coerceIn(xMin, xMax))))
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectablePill(tr(language, "Two-tailed", "Due code"), twoTailed == 1, { twoTailed = 1 })
                    SelectablePill(tr(language, "Right-tailed", "Coda destra"), twoTailed == 0, { twoTailed = 0 })
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.10f, 0.05f, 0.01f).forEach { a ->
                        SelectablePill("α=${fmtS(a.toDouble(), 2)}", abs(alpha - a) < 0.002f, { alpha = a })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("${tr(language, "Observed z-score", "z-score osservato")}: ${fmtS(zScore.toDouble(), 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(zScore, { zScore = it }, valueRange = -3.6f..3.6f)
                Text(
                    trFmt(
                        language,
                        "Critical boundary z* = ±{0}. Smaller p-value means stronger surprise under H₀, never the probability H₀ is true.",
                        "Soglia critica z* = ±{0}. Un p-value basso misura la sorpresa sotto H₀, non la probabilità che H₀ sia vera.",
                        fmtS(zCrit, 3)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ConfidenceIntervalLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var confidence by remember { mutableFloatStateOf(0.95f) }
    var sampleSize by remember { mutableFloatStateOf(25f) }
    var seed by remember { mutableIntStateOf(42) }

    val trueMean = 50.0
    val sigma = 12.0
    val zStar = invNormalZ(confidence)
    val n = sampleSize.toInt().coerceAtLeast(5)
    val halfWidth = zStar * sigma / sqrt(n.toDouble())

    val intervals = remember(seed, n, confidence) {
        val rng = Random(seed)
        List(20) {
            var sum = 0.0
            for (k in 0 until n) {
                // Box-Muller
                val u1 = max(1e-6, rng.nextDouble())
                val u2 = rng.nextDouble()
                val z = sqrt(-2.0 * ln(u1)) * cos(2.0 * PI * u2)
                sum += trueMean + sigma * z
            }
            val mean = sum / n
            val lo = mean - halfWidth
            val hi = mean + halfWidth
            Triple(mean, lo, hi)
        }
    }
    val covered = intervals.count { trueMean in it.second..it.third }
    val primaryColor = MaterialTheme.colorScheme.primary
    LaunchedEffect(confidence, n, covered, halfWidth) {
        onReport("conf=${(confidence * 100).toInt()}%, n=$n", "coverage=$covered/20, hw=${fmtS(halfWidth, 2)}")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(tr(language, "Coverage", "Copertura"), "$covered/20", Modifier.weight(1f))
                MetricChip(tr(language, "Margin ±", "Margine ±"), fmtS(halfWidth, 2), Modifier.weight(1f))
                MetricChip("z*", fmtS(zStar, 2), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "20 Simulated Confidence Intervals (μ = 50, σ = 12)", "20 Intervalli Simulati (μ = 50, σ = 12)"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(250.dp)) {
                    val w = size.width; val h = size.height
                    val xMin = 35.0; val xMax = 65.0
                    fun sx(x: Double) = ((x - xMin) / (xMax - xMin) * w).toFloat().coerceIn(0f, w)
                    val trueX = sx(trueMean)
                    drawLine(primaryColor, Offset(trueX, 0f), Offset(trueX, h), strokeWidth = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                    val rowH = h / 21f
                    intervals.forEachIndexed { i, (m, lo, hi) ->
                        val y = (i + 1) * rowH
                        val hits = trueMean in lo..hi
                        val c = if (hits) SemanticSuccess else ClassColorB
                        drawLine(c, Offset(sx(lo), y), Offset(sx(hi), y), strokeWidth = 4f, cap = StrokeCap.Round)
                        drawCircle(c, radius = 4.5f, center = Offset(sx(m), y))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.80f, 0.90f, 0.95f, 0.99f).forEach { c ->
                        SelectablePill("${(c * 100).toInt()}%", abs(confidence - c) < 0.005f, { confidence = c })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("${tr(language, "Sample size n", "Campione n")}: $n", style = MaterialTheme.typography.labelLarge)
                Slider(sampleSize, { sampleSize = it }, valueRange = 5f..100f)
                PrimaryForgeButton(
                    label = tr(language, "Resample 20 Trials", "Risimula 20 Prove"),
                    onClick = { seed += 1 },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun RegularizationLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var mode by remember { mutableIntStateOf(0) } // 0 = L2 Ridge, 1 = L1 Lasso
    var radius by remember { mutableFloatStateOf(1.25f) }
    var targetW1 by remember { mutableFloatStateOf(2.4f) }
    var targetW2 by remember { mutableFloatStateOf(1.1f) }

    // Closed-form projection onto L2 ball or L1 diamond approximation via dense grid
    val best = remember(mode, radius, targetW1, targetW2) {
        var bx = 0.0; var by = 0.0; var bestLoss = Double.MAX_VALUE
        val r = radius.toDouble()
        for (ix in -40..40) {
            for (iy in -40..40) {
                val x = r * ix / 25.0
                val y = r * iy / 25.0
                val ok = if (mode == 0) (x * x + y * y <= r * r + 1e-9) else (abs(x) + abs(y) <= r + 1e-9)
                if (ok) {
                    val dx = x - targetW1; val dy = y - targetW2
                    val loss = dx * dx + 2.6 * dy * dy // anisotropic OLS bowl
                    if (loss < bestLoss) { bestLoss = loss; bx = x; by = y }
                }
            }
        }
        Triple(bx, by, bestLoss)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    LaunchedEffect(mode, radius, best) {
        onReport(if (mode == 0) "L2, r=${fmtS(radius.toDouble(), 2)}" else "L1, r=${fmtS(radius.toDouble(), 2)}", "w=(${fmtS(best.first, 2)}, ${fmtS(best.second, 2)})")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("w₁*", fmtS(best.first, 2), Modifier.weight(1f))
                MetricChip("w₂*", fmtS(best.second, 2), Modifier.weight(1f))
                MetricChip(tr(language, "Loss", "Loss"), fmtS(best.third, 2), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Constraint Geometry: Circle (L2) vs Diamond (L1)", "Geometria del Vincolo: Cerchio (L2) vs Rombo (L1)"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectablePill("L2 Ridge", mode == 0, { mode = 0 })
                    SelectablePill("L1 Lasso", mode == 1, { mode = 1 })
                }
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(230.dp)) {
                    val cx = size.width / 2f; val cy = size.height / 2f
                    val scale = min(size.width, size.height) / 7.2f
                    fun sx(x: Double) = (cx + x * scale).toFloat()
                    fun sy(y: Double) = (cy - y * scale).toFloat()

                    drawLine(outlineColor, Offset(0f, cy), Offset(size.width, cy), 1.5f)
                    drawLine(outlineColor, Offset(cx, 0f), Offset(cx, size.height), 1.5f)

                    // OLS loss ellipses
                    listOf(0.5, 1.2, 2.2, 3.6, 5.4).forEach { lvl ->
                        val rx = (sqrt(lvl) * scale).toFloat()
                        val ry = (sqrt(lvl / 2.6) * scale).toFloat()
                        drawOval(
                            color = ClassColorB.copy(alpha = 0.4f),
                            topLeft = Offset(sx(targetW1.toDouble()) - rx, sy(targetW2.toDouble()) - ry),
                            size = Size(rx * 2, ry * 2),
                            style = Stroke(2f)
                        )
                    }

                    // Penalty ball
                    val rPx = radius * scale
                    if (mode == 0) {
                        drawCircle(primaryColor.copy(alpha = 0.18f), radius = rPx, center = Offset(cx, cy))
                        drawCircle(primaryColor, radius = rPx, center = Offset(cx, cy), style = Stroke(3f))
                    } else {
                        val p = Path().apply {
                            moveTo(cx, cy - rPx)
                            lineTo(cx + rPx, cy)
                            lineTo(cx, cy + rPx)
                            lineTo(cx - rPx, cy)
                            close()
                        }
                        drawPath(p, primaryColor.copy(alpha = 0.18f))
                        drawPath(p, primaryColor, style = Stroke(3f))
                    }

                    // Unregularized OLS point & regularized optimum
                    drawCircle(ClassColorB, 6f, Offset(sx(targetW1.toDouble()), sy(targetW2.toDouble())))
                    drawCircle(SemanticSuccess, 8f, Offset(sx(best.first), sy(best.second)))
                }
                Spacer(Modifier.height(8.dp))
                Text("${tr(language, "Penalty budget", "Budget vincolo")} t = ${fmtS(radius.toDouble(), 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(radius, { radius = it }, valueRange = 0.4f..2.6f)
                Text("${tr(language, "Unregularized w₁", "w₁ non regolarizzato")} = ${fmtS(targetW1.toDouble(), 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(targetW1, { targetW1 = it }, valueRange = -2.8f..2.8f)
                Text("${tr(language, "Unregularized w₂", "w₂ non regolarizzato")} = ${fmtS(targetW2.toDouble(), 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(targetW2, { targetW2 = it }, valueRange = -2.5f..2.5f)
            }
        }
    }
}

@Composable
fun BiasVarianceCurveLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var complexity by remember { mutableFloatStateOf(4f) }
    var noise by remember { mutableFloatStateOf(0.25f) }

    fun biasSq(c: Double) = 1.65 * exp(-0.55 * c)
    fun variance(c: Double, n: Double) = (0.015 + 0.045 * n) * c.pow(1.9)
    val c = complexity.toDouble()
    val b2 = biasSq(c)
    val vr = variance(c, noise.toDouble())
    val ir = (noise * noise).toDouble()
    val trainErr = max(0.02, b2 * 0.65 + ir * (1.0 - 0.05 * c).coerceAtLeast(0.15))
    val testErr = b2 + vr + ir
    val status = when {
        c < 2.8 -> tr(language, "Underfitting", "Underfitting")
        c > 6.8 -> tr(language, "Overfitting", "Overfitting")
        else -> tr(language, "Sweet Spot", "Ottimo")
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    LaunchedEffect(c, noise, testErr, status) {
        onReport("complexity=$c, noise=$noise", "testErr=${fmtS(testErr, 2)} ($status)")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("Bias²", fmtS(b2, 2), Modifier.weight(1f))
                MetricChip(tr(language, "Variance", "Varianza"), fmtS(vr, 2), Modifier.weight(1f))
                MetricChip(tr(language, "Regime", "Regime"), status, Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Bias² + Variance + Noise = Expected Test Error", "Bias² + Varianza + Rumore = Errore di Test Atteso"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(220.dp)) {
                    val w = size.width; val h = size.height
                    val maxErr = 2.6
                    fun sx(k: Double) = ((k - 1.0) / 9.0 * (w - 24f) + 12f).toFloat()
                    fun sy(e: Double) = (h - 20f - (min(e, maxErr) / maxErr * (h - 34f))).toFloat()

                    drawLine(outlineColor, Offset(12f, h - 20f), Offset(w - 12f, h - 20f), 1.5f)
                    val pTrain = Path(); val pTest = Path(); val pBias = Path(); val pVar = Path()
                    for (i in 0..90) {
                        val k = 1.0 + 9.0 * i / 90.0
                        val bi = biasSq(k)
                        val va = variance(k, noise.toDouble())
                        val te = bi + va + ir
                        val trE = max(0.02, bi * 0.65 + ir * (1.0 - 0.05 * k).coerceAtLeast(0.15))
                        if (i == 0) {
                            pTrain.moveTo(sx(k), sy(trE)); pTest.moveTo(sx(k), sy(te))
                            pBias.moveTo(sx(k), sy(bi)); pVar.moveTo(sx(k), sy(va))
                        } else {
                            pTrain.lineTo(sx(k), sy(trE)); pTest.lineTo(sx(k), sy(te))
                            pBias.lineTo(sx(k), sy(bi)); pVar.lineTo(sx(k), sy(va))
                        }
                    }
                    drawPath(pBias, outlineColor, style = Stroke(2.5f))
                    drawPath(pVar, primaryColor.copy(alpha = 0.55f), style = Stroke(2.5f))
                    drawPath(pTrain, SemanticSuccess, style = Stroke(3.5f))
                    drawPath(pTest, ClassColorB, style = Stroke(4f))

                    val cx = sx(c)
                    drawLine(primaryColor, Offset(cx, 10f), Offset(cx, h - 20f), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f)))
                    drawCircle(ClassColorB, 7f, Offset(cx, sy(testErr)))
                    drawCircle(SemanticSuccess, 6f, Offset(cx, sy(trainErr)))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    tr(language, "Green = Train error · Red = Test error (U-curve) · Gray = Bias² · Blue = Variance", "Verde = Errore train · Rosso = Errore test · Grigio = Bias² · Blu = Varianza"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text("${tr(language, "Model complexity", "Complessità modello")}: ${fmtS(c, 1)}", style = MaterialTheme.typography.labelLarge)
                Slider(complexity, { complexity = it }, valueRange = 1f..10f)
                Text("${tr(language, "Irreducible noise σ", "Rumore irriducibile σ")}: ${fmtS(noise.toDouble(), 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(noise, { noise = it }, valueRange = 0.05f..0.7f)
            }
        }
    }
}

@Composable
fun SvmMarginLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var angleDeg by remember { mutableFloatStateOf(45f) }
    var cPenalty by remember { mutableFloatStateOf(1.0f) }

    val rad = angleDeg * PI / 180.0
    val nx = cos(rad); val ny = sin(rad)
    val pts = remember {
        listOf(
            Triple(-2.0, -1.6, -1), Triple(-1.4, -1.8, -1), Triple(-0.7, -0.9, -1), Triple(-1.8, -0.3, -1), Triple(0.2, -0.5, -1),
            Triple(1.8, 1.5, 1), Triple(1.2, 1.9, 1), Triple(0.8, 0.7, 1), Triple(2.0, 0.3, 1), Triple(-0.2, 0.8, 1)
        )
    }
    val margins = pts.map { (x, y, cls) -> cls * (nx * x + ny * y) }
    val minHardMargin = margins.minOrNull() ?: 0.0
    // Soft-margin effective width allows slight slack when C is small
    val slackAllowance = (1.0 / (cPenalty + 0.4)) * 0.55
    val effWidth = (max(0.0, minHardMargin) + slackAllowance).coerceAtMost(1.4)
    val violations = margins.count { it < effWidth }
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    LaunchedEffect(angleDeg, cPenalty, effWidth, violations) {
        onReport("angle=${angleDeg.toInt()}°, C=${fmtS(cPenalty.toDouble(), 2)}", "margin=${fmtS(effWidth * 2, 2)}, violations=$violations")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(tr(language, "Width", "Larghezza"), fmtS(effWidth * 2, 2), Modifier.weight(1f))
                MetricChip(tr(language, "Violations", "Violazioni"), "$violations", Modifier.weight(1f))
                MetricChip("C", fmtS(cPenalty.toDouble(), 1), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Linear SVM Hyperplane & Soft Margin", "Iperpiano SVM Lineare e Margine Morbido"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(230.dp)) {
                    val cx = size.width / 2f; val cy = size.height / 2f
                    val scale = min(size.width, size.height) / 5.4f
                    fun sx(x: Double) = (cx + x * scale).toFloat()
                    fun sy(y: Double) = (cy - y * scale).toFloat()

                    drawLine(outlineColor, Offset(0f, cy), Offset(size.width, cy), 1f)
                    drawLine(outlineColor, Offset(cx, 0f), Offset(cx, size.height), 1f)

                    // Hyperplane nx*x + ny*y = d -> tangent is (-ny, nx)
                    val tx = -ny; val ty = nx
                    fun drawOffsetLine(d: Double, color: androidx.compose.ui.graphics.Color, width: Float, dashed: Boolean) {
                        val px = nx * d; val py = ny * d
                        drawLine(
                            color,
                            Offset(sx(px - tx * 4), sy(py - ty * 4)),
                            Offset(sx(px + tx * 4), sy(py + ty * 4)),
                            strokeWidth = width,
                            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(10f, 7f)) else null
                        )
                    }
                    drawOffsetLine(0.0, primaryColor, 4f, false)
                    drawOffsetLine(effWidth, primaryColor.copy(alpha = 0.55f), 2.5f, true)
                    drawOffsetLine(-effWidth, primaryColor.copy(alpha = 0.55f), 2.5f, true)

                    pts.forEachIndexed { idx, (x, y, cls) ->
                        val col = if (cls == 1) primaryColor else ClassColorB
                        if (margins[idx] < effWidth) {
                            drawCircle(col.copy(alpha = 0.25f), 14f, Offset(sx(x), sy(y)))
                        }
                        drawCircle(col, 7f, Offset(sx(x), sy(y)))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("${tr(language, "Hyperplane normal angle", "Angolo normale iperpiano")}: ${angleDeg.toInt()}°", style = MaterialTheme.typography.labelLarge)
                Slider(angleDeg, { angleDeg = it }, valueRange = 0f..180f)
                Text("${tr(language, "Penalty C (higher = stricter)", "Penalità C (più alta = più severa)")}: ${fmtS(cPenalty.toDouble(), 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(cPenalty, { cPenalty = it }, valueRange = 0.2f..8f)
                OutlinedForgeButton(
                    label = tr(language, "Snap to Best Angle (45°)", "Allinea all'Angolo Ottimo (45°)"),
                    onClick = { angleDeg = 45f },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
