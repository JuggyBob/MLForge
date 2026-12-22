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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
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
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

private fun fmtA(v: Double, d: Int = 3) = String.format(Locale.US, "%.${d}f", v)

private fun comb(n: Int, k: Int): Double {
    var r = 1.0
    for (i in 1..k) r = r * (n - i + 1) / i
    return r
}

@Composable
fun EnsembleVotingLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var singleAcc by remember { mutableFloatStateOf(0.65f) }
    var numModels by remember { mutableFloatStateOf(9f) }

    val m = (numModels.toInt() or 1).coerceIn(1, 25) // keep odd for crisp majority
    val p = singleAcc.toDouble()
    fun majorityAcc(count: Int): Double {
        val needed = count / 2 + 1
        var sum = 0.0
        for (k in needed..count) sum += comb(count, k) * p.pow(k) * (1.0 - p).pow(count - k)
        return sum
    }
    val ensAcc = majorityAcc(m)
    val gain = (ensAcc - p) * 100
    val primaryColor = MaterialTheme.colorScheme.primary
    LaunchedEffect(p, m, ensAcc) {
        onReport("p=${fmtA(p, 2)}, M=$m", "ensemble=${fmtA(ensAcc, 3)}")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(tr(language, "Single", "Singolo"), "${(p * 100).toInt()}%", Modifier.weight(1f))
                MetricChip(tr(language, "Ensemble", "Ensemble"), "${fmtA(ensAcc * 100, 1)}%", Modifier.weight(1f))
                MetricChip(tr(language, "Gain", "Guadagno"), "${if (gain >= 0) "+" else ""}${fmtA(gain, 1)}%", Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Independent Majority-Vote Accuracy vs # Models", "Accuratezza Voto di Maggioranza vs # Modelli"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(210.dp)) {
                    val w = size.width; val h = size.height
                    val oddMs = (1..25 step 2).toList()
                    val bw = (w - 24f) / oddMs.size
                    val halfY = h - 20f - (0.5f * (h - 32f))
                    drawLine(ClassColorB.copy(alpha = 0.5f), Offset(12f, halfY), Offset(w - 12f, halfY), 2f)
                    oddMs.forEachIndexed { idx, count ->
                        val acc = majorityAcc(count)
                        val bh = (acc * (h - 32f)).toFloat()
                        val col = if (count == m) SemanticSuccess else primaryColor.copy(alpha = 0.72f)
                        drawRect(col, Offset(12f + idx * bw + 3f, h - 20f - bh), Size(bw - 6f, bh))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("${tr(language, "Base classifier accuracy p", "Accuratezza singolo classificatore p")}: ${fmtA(p, 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(singleAcc, { singleAcc = it }, valueRange = 0.35f..0.92f)
                Text("${tr(language, "Ensemble size (odd)", "Numero di modelli (dispari)")}: $m", style = MaterialTheme.typography.labelLarge)
                Slider(numModels, { numModels = it }, valueRange = 1f..25f)
                Text(
                    tr(
                        language,
                        "Notice Condorcet's Jury Theorem: if p > 0.50, independent voting amplifies accuracy toward 100%. Below 0.50, it amplifies errors!",
                        "Nota il Teorema della Giuria di Condorcet: se p > 0.50, il voto amplifica l'accuratezza verso il 100%. Sotto 0.50 amplifica gli errori!"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun KMeansStepLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    val pts = remember {
        listOf(
            Pair(0.9, 1.1), Pair(1.4, 1.6), Pair(1.8, 0.9), Pair(1.2, 2.0), Pair(0.7, 1.7),
            Pair(4.2, 4.5), Pair(4.8, 4.0), Pair(5.1, 4.9), Pair(4.5, 5.2), Pair(3.9, 4.8),
            Pair(4.6, 1.2), Pair(5.2, 1.6), Pair(4.1, 1.8), Pair(4.9, 0.9), Pair(5.4, 1.1)
        )
    }
    val initialCentroids = remember { listOf(Pair(0.5, 4.5), Pair(3.0, 2.5), Pair(5.5, 5.5)) }
    var centroids by remember { mutableStateOf(initialCentroids) }
    var assignments by remember { mutableStateOf(List(pts.size) { 0 }) }
    var step by remember { mutableIntStateOf(0) }
    var phase by remember { mutableIntStateOf(0) } // 0 = assign next, 1 = update next

    val inertia = pts.indices.sumOf { i ->
        val c = centroids[assignments[i]]
        (pts[i].first - c.first).pow(2) + (pts[i].second - c.second).pow(2)
    }
    val cColors = listOf(MaterialTheme.colorScheme.primary, ClassColorB, SemanticSuccess)
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    LaunchedEffect(step, inertia) {
        onReport("step=$step", "inertia=${fmtA(inertia, 2)}")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(tr(language, "Step", "Passo"), "$step", Modifier.weight(1f))
                MetricChip(tr(language, "Inertia", "Inerzia"), fmtA(inertia, 2), Modifier.weight(1f))
                MetricChip("K", "3", Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "K-Means Lloyd's Algorithm Step-by-Step", "Algoritmo K-Means Passo-Passo"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(230.dp)) {
                    val w = size.width; val h = size.height
                    fun sx(x: Double) = (x / 6.2 * (w - 24f) + 12f).toFloat()
                    fun sy(y: Double) = (h - 14f - y / 6.2 * (h - 28f)).toFloat()

                    drawRect(outlineColor.copy(alpha = 0.2f), Offset(12f, 14f), Size(w - 24f, h - 28f), style = Stroke(1.5f))
                    pts.forEachIndexed { i, p ->
                        val c = centroids[assignments[i]]
                        val col = cColors[assignments[i]]
                        drawLine(col.copy(alpha = 0.28f), Offset(sx(p.first), sy(p.second)), Offset(sx(c.first), sy(c.second)), 2f)
                        drawCircle(col, 6.5f, Offset(sx(p.first), sy(p.second)))
                    }
                    centroids.forEachIndexed { ci, c ->
                        val col = cColors[ci]
                        drawCircle(col, 13f, Offset(sx(c.first), sy(c.second)), style = Stroke(3.5f))
                        drawCircle(col, 5f, Offset(sx(c.first), sy(c.second)))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryForgeButton(
                        label = if (phase == 0) tr(language, "Assign Points", "Assegna Punti") else tr(language, "Update Centroids", "Aggiorna Centroidi"),
                        onClick = {
                            if (phase == 0) {
                                assignments = pts.map { p ->
                                    centroids.indices.minByOrNull { ci ->
                                        (p.first - centroids[ci].first).pow(2) + (p.second - centroids[ci].second).pow(2)
                                    } ?: 0
                                }
                                phase = 1
                            } else {
                                centroids = centroids.mapIndexed { ci, old ->
                                    val members = pts.filterIndexed { i, _ -> assignments[i] == ci }
                                    if (members.isEmpty()) old
                                    else Pair(members.map { it.first }.average(), members.map { it.second }.average())
                                }
                                phase = 0
                            }
                            step++
                        },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedForgeButton(
                        label = tr(language, "Reset", "Reset"),
                        onClick = {
                            centroids = initialCentroids
                            assignments = List(pts.size) { 0 }
                            step = 0; phase = 0
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ActivationsGradLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var fnIdx by remember { mutableIntStateOf(0) } // 0=Sigmoid, 1=Tanh, 2=ReLU, 3=LeakyReLU
    var xProbe by remember { mutableFloatStateOf(1.2f) }
    var layers by remember { mutableFloatStateOf(6f) }

    fun act(x: Double): Double = when (fnIdx) {
        0 -> 1.0 / (1.0 + exp(-x))
        1 -> tanh(x)
        2 -> max(0.0, x)
        else -> if (x >= 0) x else 0.1 * x
    }
    fun deriv(x: Double): Double = when (fnIdx) {
        0 -> { val s = act(x); s * (1.0 - s) }
        1 -> { val t = tanh(x); 1.0 - t * t }
        2 -> if (x > 0) 1.0 else 0.0
        else -> if (x >= 0) 1.0 else 0.1
    }

    val dVal = deriv(xProbe.toDouble())
    val depth = layers.toInt()
    val backpropSignal = dVal.pow(depth)
    val names = listOf("Sigmoid", "Tanh", "ReLU", "LeakyReLU")
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    LaunchedEffect(fnIdx, xProbe, depth, backpropSignal) {
        onReport("fn=${names[fnIdx]}, x=${fmtA(xProbe.toDouble(), 2)}, L=$depth", "grad=$backpropSignal")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("f(x)", fmtA(act(xProbe.toDouble()), 3), Modifier.weight(1f))
                MetricChip("f'(x)", fmtA(dVal, 3), Modifier.weight(1f))
                MetricChip("f'(x)^$depth", if (backpropSignal < 0.001) "<0.001" else fmtA(backpropSignal, 3), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                HorizontalOptionRow {
                    names.forEachIndexed { idx, name ->
                        SelectablePill(name, fnIdx == idx, { fnIdx = idx })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(210.dp)) {
                    val w = size.width; val h = size.height
                    val xMin = -5.0; val xMax = 5.0
                    val yMin = -1.5; val yMax = 2.5
                    fun sx(x: Double) = ((x - xMin) / (xMax - xMin) * w).toFloat()
                    fun sy(y: Double) = (h - (y - yMin) / (yMax - yMin) * h).toFloat().coerceIn(0f, h)

                    drawLine(outlineColor, Offset(0f, sy(0.0)), Offset(w, sy(0.0)), 1.5f)
                    drawLine(outlineColor, Offset(sx(0.0), 0f), Offset(sx(0.0), h), 1.5f)

                    val pf = Path(); val pd = Path()
                    for (i in 0..120) {
                        val x = xMin + (xMax - xMin) * i / 120.0
                        if (i == 0) { pf.moveTo(sx(x), sy(act(x))); pd.moveTo(sx(x), sy(deriv(x))) }
                        else { pf.lineTo(sx(x), sy(act(x))); pd.lineTo(sx(x), sy(deriv(x))) }
                    }
                    drawPath(pf, primaryColor, style = Stroke(3.5f))
                    drawPath(pd, ClassColorB, style = Stroke(2.8f))
                    drawCircle(primaryColor, 7f, Offset(sx(xProbe.toDouble()), sy(act(xProbe.toDouble()))))
                    drawCircle(ClassColorB, 6f, Offset(sx(xProbe.toDouble()), sy(dVal)))
                }
                Spacer(Modifier.height(6.dp))
                Text(tr(language, "Blue = f(x) · Red = derivative f'(x)", "Blu = f(x) · Rosso = derivata f'(x)"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text("x = ${fmtA(xProbe.toDouble(), 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(xProbe, { xProbe = it }, valueRange = -4.5f..4.5f)
                Text("${tr(language, "Network depth L", "Profondità rete L")}: $depth", style = MaterialTheme.typography.labelLarge)
                Slider(layers, { layers = it }, valueRange = 1f..12f)
            }
        }
    }
}

@Composable
fun SoftmaxTempLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var z0 by remember { mutableFloatStateOf(2.4f) }
    var z1 by remember { mutableFloatStateOf(1.2f) }
    var z2 by remember { mutableFloatStateOf(0.5f) }
    var z3 by remember { mutableFloatStateOf(-0.4f) }
    var temp by remember { mutableFloatStateOf(1.0f) }

    val logits = listOf(z0.toDouble(), z1.toDouble(), z2.toDouble(), z3.toDouble())
    val scaled = logits.map { it / max(0.1, temp.toDouble()) }
    val mx = scaled.maxOrNull() ?: 0.0
    val exps = scaled.map { exp(it - mx) }
    val sumExp = exps.sum()
    val probs = exps.map { it / sumExp }
    val entropy = -probs.sumOf { if (it > 1e-12) it * ln(it) else 0.0 }
    val maxEnt = ln(probs.size.toDouble())
    val primaryColor = MaterialTheme.colorScheme.primary
    LaunchedEffect(temp, entropy, maxEnt) {
        onReport("T=${fmtA(temp.toDouble(), 2)}", "entropy=${fmtA(entropy, 3)} / ${fmtA(maxEnt, 2)}")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(tr(language, "Top p", "P max"), "${((probs.maxOrNull() ?: 0.0) * 100).toInt()}%", Modifier.weight(1f))
                MetricChip(tr(language, "Entropy H", "Entropia H"), fmtA(entropy, 2), Modifier.weight(1f))
                MetricChip(tr(language, "Temp T", "Temp T"), fmtA(temp.toDouble(), 2), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Softmax Distribution & Entropy Sharpness", "Distribuzione Softmax ed Entropia"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(180.dp)) {
                    val w = size.width; val h = size.height
                    val bw = w / (probs.size * 1.5f)
                    val gap = bw * 0.5f
                    probs.forEachIndexed { idx, p ->
                        val bh = (p * (h - 24f)).toFloat()
                        val col = if (p == probs.maxOrNull()) SemanticSuccess else primaryColor
                        drawRect(col, Offset(gap / 2 + idx * (bw + gap), h - 16f - bh), Size(bw, bh))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("${tr(language, "Temperature T (low = greedy, high = uniform)", "Temperatura T (bassa = picco, alta = uniforme)")}: ${fmtA(temp.toDouble(), 2)}", style = MaterialTheme.typography.labelLarge)
                Slider(temp, { temp = it }, valueRange = 0.2f..4.0f)
                Text(trFmt(language, "Logit A = {0} ({1}%)", "Logit A = {0} ({1}%)", fmtA(z0.toDouble(), 1), (probs[0] * 100).toInt()), style = MaterialTheme.typography.labelMedium)
                Slider(z0, { z0 = it }, valueRange = -3f..5f)
                Text(trFmt(language, "Logit B = {0} ({1}%)", "Logit B = {0} ({1}%)", fmtA(z1.toDouble(), 1), (probs[1] * 100).toInt()), style = MaterialTheme.typography.labelMedium)
                Slider(z1, { z1 = it }, valueRange = -3f..5f)
                Text(trFmt(language, "Logit C = {0} ({1}%)", "Logit C = {0} ({1}%)", fmtA(z2.toDouble(), 1), (probs[2] * 100).toInt()), style = MaterialTheme.typography.labelMedium)
                Slider(z2, { z2 = it }, valueRange = -3f..5f)
                Text(trFmt(language, "Logit D = {0} ({1}%)", "Logit D = {0} ({1}%)", fmtA(z3.toDouble(), 1), (probs[3] * 100).toInt()), style = MaterialTheme.typography.labelMedium)
                Slider(z3, { z3 = it }, valueRange = -3f..5f)
            }
        }
    }
}

@Composable
fun PosEncodingLab(language: AppLanguage, onReport: (String, String) -> Unit = { _, _ -> }) {
    var dModel by remember { mutableFloatStateOf(16f) }
    var probePos by remember { mutableFloatStateOf(4f) }
    val dim = (dModel.toInt() / 2 * 2).coerceIn(8, 32)
    val maxPos = 16
    val pos = probePos.toInt().coerceIn(0, maxPos - 1)

    fun peVec(p: Int): DoubleArray = DoubleArray(dim) { i ->
        val div = 10000.0.pow((2.0 * (i / 2)) / dim)
        if (i % 2 == 0) sin(p / div) else cos(p / div)
    }
    val matrix = remember(dim) { List(maxPos) { peVec(it) } }
    val probe = matrix[pos]
    val sims = matrix.map { v ->
        var dot = 0.0; var na = 0.0; var nb = 0.0
        for (i in 0 until dim) { dot += probe[i] * v[i]; na += probe[i] * probe[i]; nb += v[i] * v[i] }
        dot / (sqrt(na * nb) + 1e-9)
    }
    val primaryColor = MaterialTheme.colorScheme.primary
    LaunchedEffect(dim, pos, sims) {
        onReport("d_model=$dim, pos=$pos", "sim(pos,pos+1)=${fmtA(sims.getOrElse(pos + 1) { 1.0 }, 2)}")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip("d_model", "$dim", Modifier.weight(1f))
                MetricChip("pos", "$pos", Modifier.weight(1f))
                MetricChip("cos(+1)", fmtA(sims.getOrElse(pos + 1) { 1.0 }, 2), Modifier.weight(1f))
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Sinusoidal Positional Encoding Matrix (pos × dim)", "Matrice Codifica Posizionale Sinusoidale"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Canvas(Modifier.fillMaxWidth().height(190.dp)) {
                    val cw = size.width / dim
                    val ch = size.height / maxPos
                    for (r in 0 until maxPos) {
                        for (c in 0 until dim) {
                            val v = ((matrix[r][c] + 1.0) / 2.0).toFloat()
                            val col = if (r == pos) SemanticSuccess.copy(alpha = 0.25f + 0.75f * v)
                            else if (matrix[r][c] >= 0) primaryColor.copy(alpha = v)
                            else ClassColorB.copy(alpha = 1f - v)
                            drawRect(col, Offset(c * cw, r * ch), Size(cw + 0.5f, ch + 0.5f))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(tr(language, "Cosine Similarity to Position pos", "Similarità Coseno rispetto a pos"), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                Canvas(Modifier.fillMaxWidth().height(90.dp)) {
                    val bw = size.width / maxPos
                    sims.forEachIndexed { idx, s ->
                        val norm = ((s + 1.0) / 2.0).toFloat().coerceIn(0f, 1f)
                        val bh = norm * (size.height - 8f)
                        drawRect(
                            if (idx == pos) SemanticSuccess else primaryColor.copy(alpha = 0.75f),
                            Offset(idx * bw + 2f, size.height - bh),
                            Size(bw - 4f, bh)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("${tr(language, "Probe position", "Posizione osservata")}: $pos", style = MaterialTheme.typography.labelLarge)
                Slider(probePos, { probePos = it }, valueRange = 0f..15f)
                Text("${tr(language, "Embedding dimension d_model", "Dimensione d_model")}: $dim", style = MaterialTheme.typography.labelLarge)
                Slider(dModel, { dModel = it }, valueRange = 8f..32f)
            }
        }
    }
}
