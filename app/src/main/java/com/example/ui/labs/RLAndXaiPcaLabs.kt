package com.example.ui.labs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.AdvancedMLEngine
import com.example.core.math.BuiltInDatasets
import com.example.core.math.GridAction
import com.example.core.math.GridWorldEnv
import com.example.core.math.QLearningSnapshot
import com.example.core.math.RLEngine
import com.example.ui.components.ForgeCard
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.MetricChip
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorA
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

// =========================================================================
// 1. Reinforcement Learning Lab (Grid-World Manual Play + Q-Learning)
// =========================================================================

@Composable
fun ReinforcementLearningLab(language: AppLanguage) {
    val env = remember { GridWorldEnv() }
    val scope = rememberCoroutineScope()
    var alpha by remember { mutableDoubleStateOf(0.25) }
    var gamma by remember { mutableDoubleStateOf(0.92) }
    var epsilon by remember { mutableDoubleStateOf(0.8) }
    var episodes by remember { mutableIntStateOf(200) }
    var showArrows by remember { mutableStateOf(true) }
    var agentPos by remember { mutableStateOf(env.start) }
    var manualReward by remember { mutableDoubleStateOf(0.0) }
    var manualStatus by remember { mutableStateOf("") }
    var snapshot by remember { mutableStateOf<QLearningSnapshot?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FormulaBlock("Q(s,a) \\leftarrow Q(s,a) + \\alpha \\left[ r + \\gamma \\max_{a'} Q(s',a') - Q(s,a) \\right]")
        }
        item {
            ForgeCard {
                Text(tr(language, "Grid-World Environment (5×5)", "Ambiente Grid-World (5×5)"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                val maxAbsQ = snapshot?.let { s ->
                    (0 until env.rows).flatMap { r -> (0 until env.cols).map { c -> abs(s.maxQ(r, c)) } }.maxOrNull()
                }?.coerceAtLeast(1.0) ?: 1.0
                val primary = MaterialTheme.colorScheme.primary

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (r in 0 until env.rows) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (c in 0 until env.cols) {
                                val cell = r to c
                                val isWall = cell in env.obstacles
                                val isGoal = cell == env.goal
                                val isTrap = cell in env.traps
                                val isAgent = cell == agentPos
                                val qVal = snapshot?.maxQ(r, c) ?: 0.0
                                val bg = when {
                                    isWall -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                    isGoal -> SemanticSuccess.copy(alpha = 0.75f)
                                    isTrap -> ClassColorB.copy(alpha = 0.65f)
                                    snapshot != null -> primary.copy(alpha = (0.1f + (qVal / maxAbsQ).toFloat().coerceIn(0f, 0.8f)))
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                Surface(
                                    modifier = Modifier.weight(1f).aspectRatio(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    color = bg,
                                    border = BorderStroke(if (isAgent) 2.5.dp else 1.dp, if (isAgent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        val label = when {
                                            isAgent -> "●"
                                            isGoal -> "G"
                                            isTrap -> "X"
                                            isWall -> "■"
                                            snapshot != null && showArrows -> snapshot!!.bestAction(r, c).arrow
                                            else -> ""
                                        }
                                        Text(label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                    GridAction.entries.forEach { act ->
                        OutlinedForgeButton(act.arrow, {
                            val res = env.step(agentPos, act)
                            agentPos = res.nextState
                            manualReward += res.reward
                            manualStatus = when {
                                agentPos == env.goal -> tr(language, "Goal reached!", "Obiettivo raggiunto!")
                                agentPos in env.traps -> tr(language, "Hit trap!", "Trappola!")
                                else -> ""
                            }
                        })
                    }
                    OutlinedForgeButton(tr(language, "Reset", "Reset"), {
                        agentPos = env.start; manualReward = 0.0; manualStatus = ""
                    })
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip(tr(language, "Manual reward", "Ricompensa"), "%.1f".format(manualReward))
                    snapshot?.optimalPathLength?.let {
                        MetricChip(tr(language, "Learned path", "Percorso"), trFmt(language, "{0} steps", "{0} passi", it))
                    }
                }
                if (manualStatus.isNotEmpty()) {
                    Text(manualStatus, style = MaterialTheme.typography.labelLarge, color = SemanticSuccess, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Q-Learning Hyperparameters", "Iperparametri Q-Learning"), style = MaterialTheme.typography.titleMedium)
                LabeledSlider(tr(language, "α (Learning rate)", "α (Tasso apprendimento)"), "%.2f".format(alpha), alpha.toFloat(), 0.05f..0.9f, { alpha = it.toDouble() })
                LabeledSlider(tr(language, "γ (Discount)", "γ (Sconto)"), "%.2f".format(gamma), gamma.toFloat(), 0.5f..0.99f, { gamma = it.toDouble() })
                LabeledSlider(tr(language, "ε (Explore)", "ε (Esplorazione)"), "%.2f".format(epsilon), epsilon.toFloat(), 0.1f..1.0f, { epsilon = it.toDouble() })
                LabeledSlider(tr(language, "Episodes", "Episodi"), "$episodes", episodes.toFloat(), 50f..600f, { episodes = it.toInt() })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(language, "Show policy arrows", "Mostra frecce policy"), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = showArrows, onCheckedChange = { showArrows = it })
                }
                Spacer(Modifier.height(8.dp))
                PrimaryForgeButton(
                    label = tr(language, "Train Q-Learning Agent", "Allena Agente Q-Learning"),
                    onClick = {
                        scope.launch {
                            val res = withContext(Dispatchers.Default) {
                                RLEngine.trainQLearning(env, episodes, alpha, gamma, epsilon)
                            }
                            snapshot = res
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        snapshot?.let { snap ->
            item {
                ForgeCard {
                    Text(tr(language, "Episode Reward Curve", "Curva Ricompensa per Episodio"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    val primary = MaterialTheme.colorScheme.primary
                    Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                        val mn = snap.episodeRewards.minOrNull() ?: -5.0
                        val mx = snap.episodeRewards.maxOrNull() ?: 10.0
                        val span = (mx - mn).coerceAtLeast(1.0)
                        val path = Path()
                        snap.episodeRewards.forEachIndexed { idx, r ->
                            val x = idx.toFloat() / (snap.episodeRewards.lastIndex.coerceAtLeast(1)) * size.width
                            val y = size.height - ((r - mn) / span).toFloat() * size.height
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, primary, style = Stroke(2.5f))
                    }
                    Text(
                        tr(language, "Final ε = %.3f · Avg last 20 reward = %.2f", "ε finale = %.3f · Media ultimi 20 = %.2f")
                            .format(snap.finalEpsilon, snap.episodeRewards.takeLast(20).average()),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// =========================================================================
// 2. Explainable AI Lab (Linear, Permutation, PDP, Exact Small-Model Shapley)
// =========================================================================

@Composable
fun ExplainableAILab(language: AppLanguage) {
    var tab by remember { mutableIntStateOf(0) }
    var sizeM2 by remember { mutableDoubleStateOf(110.0) }
    var rooms by remember { mutableDoubleStateOf(3.0) }
    var distKm by remember { mutableDoubleStateOf(4.0) }
    var ageYr by remember { mutableDoubleStateOf(12.0) }

    val names = listOf(tr(language, "Area (m²)", "Area (m²)"), tr(language, "Rooms", "Stanze"), tr(language, "Center km", "Dist. km"), tr(language, "Age (yr)", "Età"))
    val weights = listOf(2.2, 18.0, -9.5, -1.4)
    val bias = 40.0
    val x = listOf(sizeM2, rooms, distKm, ageYr)
    val baseline = listOf(80.0, 2.0, 6.0, 20.0)
    val model: (List<Double>) -> Double = { inp ->
        bias + weights[0] * inp[0] + weights[1] * inp[1] + weights[2] * inp[2] + weights[3] * inp[3]
    }
    val linear = remember(x) { AdvancedMLEngine.linearContributions(names, weights, x, bias) }
    val shapley = remember(x) { AdvancedMLEngine.exactShapleyValues(names, x, baseline, model) }
    val synthetic = remember {
        listOf(
            listOf(60.0, 2.0, 8.0, 25.0) to 105.0,
            listOf(85.0, 3.0, 5.0, 15.0) to 210.0,
            listOf(120.0, 4.0, 2.0, 5.0) to 345.0,
            listOf(95.0, 3.0, 9.0, 30.0) to 175.0,
            listOf(140.0, 5.0, 3.0, 8.0) to 405.0
        )
    }
    val permImp = remember { AdvancedMLEngine.permutationImportance(synthetic, names, model) }
    val pdp = remember {
        AdvancedMLEngine.partialDependence(synthetic.map { it.first }, 0, listOf(50.0, 75.0, 100.0, 125.0, 150.0), model)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            SelectablePill(tr(language, "Linear", "Lineare"), tab == 0, { tab = 0 })
            SelectablePill("Shapley", tab == 1, { tab = 1 })
            SelectablePill(tr(language, "Permutation", "Permutazione"), tab == 2, { tab = 2 })
            SelectablePill("PDP", tab == 3, { tab = 3 })
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ForgeCard {
                    Text(tr(language, "Local House Price Inspector", "Ispettore Locale Prezzo Casa"), style = MaterialTheme.typography.titleMedium)
                    MetricChip(tr(language, "Predicted price", "Prezzo stimato"), "%.1f k€".format(model(x)))
                    LabeledSlider(names[0], "${sizeM2.toInt()}", sizeM2.toFloat(), 40f..180f, { sizeM2 = it.toDouble() })
                    LabeledSlider(names[1], "${rooms.toInt()}", rooms.toFloat(), 1f..6f, { rooms = it.toDouble() }, steps = 4)
                    LabeledSlider(names[2], "%.1f".format(distKm), distKm.toFloat(), 0.5f..15f, { distKm = it.toDouble() })
                    LabeledSlider(names[3], "${ageYr.toInt()}", ageYr.toFloat(), 0f..40f, { ageYr = it.toDouble() })
                }
            }
            when (tab) {
                0 -> item {
                    ForgeCard {
                        Text(tr(language, "Linear Feature Contributions (wᵢ · xᵢ)", "Contributi Lineari (wᵢ · xᵢ)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        linear.forEach { a ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(a.name, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "%+.1f k€".format(a.contribution),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = if (a.contribution >= 0) SemanticSuccess else ClassColorB
                                )
                            }
                        }
                    }
                }
                1 -> item {
                    ForgeCard {
                        Text(tr(language, "Exact Small-Model Shapley Attribution", "Attribuzione Shapley (Modello Piccola Scala)"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            tr(language, "Computed exactly across all 2⁴ feature subsets vs baseline [80 m², 2 rooms, 6 km, 20 yr].", "Calcolato esattamente su tutti i 2⁴ sottoinsiemi rispetto al profilo base."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        shapley.forEach { a ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(a.name, style = MaterialTheme.typography.bodyMedium)
                                Text("%+.1f k€".format(a.contribution), fontFamily = JetBrainsMonoFontFamily, color = if (a.contribution >= 0) SemanticSuccess else ClassColorB)
                            }
                        }
                    }
                }
                2 -> item {
                    ForgeCard {
                        Text(tr(language, "Permutation Feature Importance (Δ MSE)", "Importanza per Permutazione (Δ MSE)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        val mx = permImp.maxOfOrNull { it.second }?.coerceAtLeast(1.0) ?: 1.0
                        permImp.forEach { (name, score) ->
                            Column(Modifier.padding(vertical = 4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(name, style = MaterialTheme.typography.bodyMedium)
                                    Text("%.1f".format(score), fontFamily = JetBrainsMonoFontFamily, color = MaterialTheme.colorScheme.primary)
                                }
                                Box(Modifier.fillMaxWidth().height(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(5.dp))) {
                                    Box(Modifier.fillMaxWidth((score / mx).toFloat().coerceIn(0f, 1f)).height(10.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(5.dp)))
                                }
                            }
                        }
                    }
                }
                else -> item {
                    ForgeCard {
                        Text(tr(language, "Partial Dependence Plot — Area (m²)", "Partial Dependence Plot — Area (m²)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        val primary = MaterialTheme.colorScheme.primary
                        Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                            val mnY = pdp.minOf { it.second }
                            val mxY = pdp.maxOf { it.second }.coerceAtLeast(mnY + 1.0)
                            val path = Path()
                            pdp.forEachIndexed { i, (_, avg) ->
                                val px = i.toFloat() / pdp.lastIndex.coerceAtLeast(1) * size.width
                                val py = size.height - ((avg - mnY) / (mxY - mnY)).toFloat() * size.height
                                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                                drawCircle(primary, 6.dp.toPx(), Offset(px, py))
                            }
                            drawPath(path, primary, style = Stroke(3.5f))
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 3. PCA & Dimensionality Reduction Lab (Jacobi Eigen Decomposition)
// =========================================================================

@Composable
fun PcaLab(language: AppLanguage) {
    var standardize by remember { mutableStateOf(true) }
    var numComponents by remember { mutableIntStateOf(2) }
    val irisData = remember {
        BuiltInDatasets.iris.rows
    }
    val pca = remember(standardize, numComponents) {
        AdvancedMLEngine.computePca(irisData, numComponents, standardize)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FormulaBlock("\\Sigma = \\frac{1}{n-1} X^T X \\qquad \\Sigma \\vec{v}_i = \\lambda_i \\vec{v}_i")
        }
        item {
            ForgeCard {
                Text(tr(language, "Iris Dataset PCA (4D → kD)", "PCA sul Dataset Iris (4D → kD)"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(language, "Standardize features (Z-score)", "Standardizza feature (Z-score)"), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = standardize, onCheckedChange = { standardize = it })
                }
                LabeledSlider(tr(language, "Components kept (k)", "Componenti mantenute (k)"), "$numComponents / 4", numComponents.toFloat(), 1f..4f, { numComponents = it.toInt() }, steps = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip(tr(language, "Retained var", "Varianza"), "%.1f%%".format((pca.cumulativeVarianceRatio.getOrNull(numComponents - 1) ?: 0.0) * 100))
                    MetricChip(tr(language, "Recon MSE", "Errore ric."), "%.4f".format(pca.reconstructionMse))
                }
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Explained Variance Ratio per Component", "Varianza Spiegata per Componente"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                pca.explainedVarianceRatio.forEachIndexed { idx, ratio ->
                    val kept = idx < numComponents
                    Column(Modifier.padding(vertical = 4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("PC${idx + 1} (λ = %.2f)".format(pca.eigenvalues[idx]), fontFamily = JetBrainsMonoFontFamily)
                            Text("%.1f%%".format(ratio * 100), fontFamily = JetBrainsMonoFontFamily, color = if (kept) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                        }
                        Box(Modifier.fillMaxWidth().height(12.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))) {
                            Box(Modifier.fillMaxWidth(ratio.toFloat().coerceIn(0f, 1f)).height(12.dp).background(if (kept) MaterialTheme.colorScheme.primary else Color.Gray, RoundedCornerShape(6.dp)))
                        }
                    }
                }
            }
        }
        if (numComponents >= 2) {
            item {
                ForgeCard {
                    Text(tr(language, "2D Projection (PC1 vs PC2)", "Proiezione 2D (PC1 vs PC2)"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                        val xs = pca.projected.map { it[0] }
                        val ys = pca.projected.map { it[1] }
                        val minX = xs.minOrNull() ?: -1.0; val maxX = xs.maxOrNull() ?: 1.0
                        val minY = ys.minOrNull() ?: -1.0; val maxY = ys.maxOrNull() ?: 1.0
                        val pad = 18.dp.toPx()
                        pca.projected.forEachIndexed { idx, pt ->
                            val species = BuiltInDatasets.iris.labels[idx]
                            val col = when (species) {
                                "setosa" -> SemanticSuccess
                                "versicolor" -> ClassColorA
                                else -> ClassColorB
                            }
                            val px = pad + ((pt[0] - minX) / (maxX - minX).coerceAtLeast(1e-6)).toFloat() * (size.width - 2 * pad)
                            val py = size.height - pad - ((pt[1] - minY) / (maxY - minY).coerceAtLeast(1e-6)).toFloat() * (size.height - 2 * pad)
                            drawCircle(col, 6.dp.toPx(), Offset(px, py))
                        }
                    }
                }
            }
        }
    }
}
