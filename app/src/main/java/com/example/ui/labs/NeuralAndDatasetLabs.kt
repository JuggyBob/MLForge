package com.example.ui.labs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.ActivationType
import com.example.core.math.BuiltInDatasets
import com.example.core.math.CsvParseResult
import com.example.core.math.DataPoint2D
import com.example.core.math.DatasetTable
import com.example.core.math.MathResult
import com.example.core.math.NeuralDatasets
import com.example.core.math.TinyMLP
import com.example.core.math.computeStats
import com.example.core.math.formatNum
import com.example.core.math.parseCsvDataset
import com.example.core.math.pearsonCorrelation
import com.example.core.math.softmax
import com.example.ui.components.CorrelationHeatmapCanvas
import com.example.ui.components.ForgeCard
import com.example.ui.components.FormulaBlock
import com.example.ui.components.FunctionPlotCanvas
import com.example.ui.components.HistogramCanvas
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.LossCurveCanvas
import com.example.ui.components.MetricChip
import com.example.ui.components.NeuralNetCanvas
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.ScatterPlotCanvas
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun NeuralNetLab(language: AppLanguage) {
    var tab by remember { mutableIntStateOf(0) } // 0=Playground XOR, 1=Activations, 2=Single Neuron

    // Playground state
    var preset by remember { mutableStateOf(NeuralDatasets.XOR) }
    var hiddenSize by remember { mutableIntStateOf(3) }
    var activation by remember { mutableStateOf(ActivationType.TANH) }
    var lr by remember { mutableFloatStateOf(0.8f) }
    var mlp by remember { mutableStateOf(TinyMLP(hiddenSize, activation, 1337L)) }
    val losses = remember { mutableStateListOf<Double>() }
    var refreshTick by remember { mutableIntStateOf(0) }

    // Single neuron state
    var x1 by remember { mutableFloatStateOf(1.0f) }
    var x2 by remember { mutableFloatStateOf(-1.0f) }
    var nw1 by remember { mutableFloatStateOf(0.8f) }
    var nw2 by remember { mutableFloatStateOf(1.2f) }
    var nb by remember { mutableFloatStateOf(0.2f) }
    var neuronAct by remember { mutableStateOf(ActivationType.RELU) }

    // Activations preview state
    var previewAct by remember { mutableStateOf(ActivationType.SIGMOID) }

    fun rebuildNetwork(h: Int = hiddenSize, act: ActivationType = activation) {
        hiddenSize = h; activation = act
        mlp = TinyMLP(h, act, 1337L)
        losses.clear()
        refreshTick++
    }

    val sample = remember(mlp, refreshTick, preset) {
        val p = preset.points.firstOrNull { it.label == 1 } ?: preset.points.first()
        mlp.forward(p.x, p.y, p.label.toDouble())
    }
    val currentLoss = remember(mlp, refreshTick, preset) { mlp.evaluateLoss(preset.points) }
    val currentAcc = remember(mlp, refreshTick, preset) { mlp.evaluateAccuracy(preset.points) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill(tr(language, "Live Trainer (XOR)", "Trainer (XOR)"), tab == 0, { tab = 0 })
                SelectablePill(tr(language, "Activations", "Attivazioni"), tab == 1, { tab = 1 })
                SelectablePill(tr(language, "Single Neuron", "Singolo Neurone"), tab == 2, { tab = 2 })
            }
        }
        when (tab) {
            0 -> {

                item {
                    HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                        NeuralDatasets.all.forEach { d ->
                            SelectablePill(tr(language, d.nameEn, d.nameIt), preset.id == d.id, {
                                preset = d; rebuildNetwork()
                            })
                        }
                    }
                }
                item {
                    ScatterPlotCanvas(
                        points = preset.points,
                        xRange = -1.7..1.7,
                        yRange = -1.7..1.7,
                        heatmapFn = { x, y -> mlp.predict(x, y) },
                        height = 220.dp
                    )
                }
                item {
                    NeuralNetCanvas(
                        wIH = mlp.wIH,
                        wHO = mlp.wHO,
                        hiddenActivations = sample.hiddenAct,
                        outputActivation = sample.outputAct,
                        height = 175.dp
                    )
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricChip(tr(language, "Epoch", "Epoca"), "${mlp.epoch}", Modifier.weight(1f))
                        MetricChip("Loss", formatNum(currentLoss, 3), Modifier.weight(1f))
                        MetricChip(tr(language, "Accur.", "Accur."), "${formatNum(currentAcc * 100, 0)}%", Modifier.weight(1f))
                    }
                }
                item { LossCurveCanvas(losses = losses.toList()) }
                item {
                    ForgeCard {
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            listOf(1, 2, 3, 4).forEach { h ->
                                SelectablePill("H=$h", hiddenSize == h, { rebuildNetwork(h = h) })
                            }
                            listOf(ActivationType.TANH, ActivationType.SIGMOID, ActivationType.RELU).forEach { a ->
                                SelectablePill(a.label, activation == a, { rebuildNetwork(act = a) })
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LabeledSlider(tr(language, "Learning rate", "Learning rate"), formatNum(lr.toDouble(), 2), lr, 0.05f..2.0f, { lr = it })
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryForgeButton(
                                label = tr(language, "Train +50", "Allena +50"),
                                icon = Icons.Default.PlayArrow,
                                onClick = {
                                    repeat(50) {
                                        losses.add(mlp.trainEpoch(preset.points, lr.toDouble()))
                                    }
                                    refreshTick++
                                },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedForgeButton(
                                label = UiStrings.reset(language),
                                icon = Icons.Default.Refresh,
                                onClick = { rebuildNetwork() }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            tr(language, "Live Forward & Backprop Inspector (1 sample):", "Ispezione Forward & Backprop (1 campione):") +
                                "\nz_out=${formatNum(sample.outputPre, 2)} → ŷ=${formatNum(sample.outputAct, 2)} (target=${formatNum(sample.target, 0)}) · ∂L/∂z_out=${formatNum(sample.dLossDOutPre, 2)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            1 -> {
                item {
                    HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                        ActivationType.entries.forEach { a ->
                            SelectablePill(a.label, previewAct == a, { previewAct = a })
                        }
                    }
                }
                item {
                    FunctionPlotCanvas(
                        primaryFn = { x -> previewAct.apply(x) },
                        secondaryFn = { x -> previewAct.derivativeFromPreActivation(x) },
                        xRange = -4.0..4.0,
                        yRange = -1.5..2.5
                    )
                }
                item {
                    ForgeCard {
                        FormulaBlock(previewAct.formula)
                        Spacer(Modifier.height(8.dp))
                        val desc = when (previewAct) {
                            ActivationType.SIGMOID -> tr(language, "Squashes any input into (0, 1). Ideal for binary probabilities; solid curve is σ(z), dashed is derivative.", "Comprime ogni input in (0, 1). Ideale per probabilità binarie; tratteggiata è la derivata.")
                            ActivationType.TANH -> tr(language, "Zero-centered between -1 and 1. Often trains faster than sigmoid in hidden layers.", "Centrata sullo zero tra -1 e 1. Spesso converge prima della sigmoide negli strati nascosti.")
                            ActivationType.RELU -> tr(language, "Zero for negatives, linear for positives. Most common default inside deep networks.", "Zero per i negativi, lineare per i positivi. La scelta più usata nelle reti profonde.")
                            ActivationType.LEAKY_RELU -> tr(language, "Allows a small 0.1 slope on negatives so neurons never get permanently stuck at 0.", "Mantiene una pendenza di 0,1 sui negativi evitando neuroni 'morti'.")
                            ActivationType.SOFTMAX -> trFmt(
                                language,
                                "Multi-class output converter! Example logits [2.0, 1.0, 0.1] → {0} (sums to 1.0).",
                                "Converte punteggi multiclasse! Esempio [2, 1, 0.1] → {0} (somma 1,0).",
                                softmax(listOf(2.0, 1.0, 0.1)).joinToString { formatNum(it, 2) }
                            )
                        }
                        Text(desc, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            else -> {
                val z = nw1 * x1 + nw2 * x2 + nb
                val out = neuronAct.apply(z.toDouble())
                item {
                    ForgeCard(highlighted = true) {
                        FormulaBlock("z = (${formatNum(nw1.toDouble(), 1)})(${formatNum(x1.toDouble(), 1)}) + (${formatNum(nw2.toDouble(), 1)})(${formatNum(x2.toDouble(), 1)}) + ${formatNum(nb.toDouble(), 1)} = ${formatNum(z.toDouble(), 2)}")
                        Spacer(Modifier.height(8.dp))
                        FormulaBlock("a = ${neuronAct.label}(${formatNum(z.toDouble(), 2)}) = ${formatNum(out, 3)}")
                        Spacer(Modifier.height(10.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            listOf(ActivationType.RELU, ActivationType.SIGMOID, ActivationType.TANH, ActivationType.LEAKY_RELU).forEach { a ->
                                SelectablePill(a.label, neuronAct == a, { neuronAct = a })
                            }
                        }
                        LabeledSlider("x₁", formatNum(x1.toDouble(), 1), x1, -3f..3f, { x1 = it })
                        LabeledSlider("x₂", formatNum(x2.toDouble(), 1), x2, -3f..3f, { x2 = it })
                        LabeledSlider("w₁", formatNum(nw1.toDouble(), 1), nw1, -2f..2f, { nw1 = it })
                        LabeledSlider("w₂", formatNum(nw2.toDouble(), 1), nw2, -2f..2f, { nw2 = it })
                        LabeledSlider(tr(language, "bias b", "bias b"), formatNum(nb.toDouble(), 1), nb, -2f..2f, { nb = it })
                    }
                }
            }
        }
    }
}

@Composable
fun DatasetExplorerLab(language: AppLanguage) {
    val context = LocalContext.current
    var datasets by remember { mutableStateOf(BuiltInDatasets.all) }
    var selected by remember { mutableStateOf(BuiltInDatasets.iris) }
    var featureIdx by remember { mutableIntStateOf(0) }
    var csvError by remember { mutableStateOf<String?>(null) }
    var splitInfo by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                when (val res = parseCsvDataset(raw, uri.lastPathSegment?.substringAfterLast('/') ?: "Custom CSV")) {
                    is CsvParseResult.Success -> {
                        csvError = null
                        datasets = datasets + res.table
                        selected = res.table
                        featureIdx = 0
                    }
                    is CsvParseResult.Error -> {
                        csvError = res.localizedMessage(language)
                    }
                }
            } catch (e: Exception) {
                csvError = tr(language, "Could not read file locally.", "Impossibile leggere il file localmente.")
            }
        }
    }

    val safeIdx = featureIdx.coerceIn(0, (selected.colCount - 1).coerceAtLeast(0))
    val colData = selected.column(safeIdx)
    val stats = computeStats(colData)
    val corrMatrix = remember(selected) {
        selected.featureNames.indices.map { r ->
            selected.featureNames.indices.map { c ->
                val res = pearsonCorrelation(selected.column(r), selected.column(c))
                if (res is MathResult.Ok) res.value else 0.0
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                datasets.forEach { d ->
                    SelectablePill(
                        label = d.localizedName(language),
                        selected = selected.id == d.id,
                        onClick = { selected = d; featureIdx = 0; splitInfo = null }
                    )
                }
            }
        }
        item {
            ForgeCard {
                Text(selected.localizedDescription(language), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    trFmt(language, "{0} rows × {1} features · {2}", selected.rowCount, selected.colCount, selected.attribution),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedForgeButton(
                        label = tr(language, "Import CSV", "Importa CSV"),
                        icon = Icons.Default.UploadFile,
                        onClick = { launcher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain")) },
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryForgeButton(
                        label = tr(language, "Split 80/20", "Dividi 80/20"),
                        onClick = {
                            if (selected.rowCount < 2) {
                                csvError = tr(language, "Train/test split requires at least 2 rows.", "La divisione train/test richiede almeno 2 righe.")
                                splitInfo = null
                            } else {
                                csvError = null
                                val (trSet, teSet) = selected.trainTestSplit(0.8)
                                splitInfo = trFmt(
                                    language,
                                    "Train: {0} samples · Test: {1} samples (seed 42)",
                                    "Train: {0} righe · Test: {1} righe (seed 42)",
                                    trSet.rowCount,
                                    teSet.rowCount
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (csvError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(csvError!!, color = ClassColorB, style = MaterialTheme.typography.bodySmall)
                }
                if (splitInfo != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(splitInfo!!, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                selected.featureNames.forEachIndexed { idx, name ->
                    SelectablePill(name, safeIdx == idx, { featureIdx = idx })
                }
            }
        }
        item { HistogramCanvas(values = colData, bins = 7) }
        if (stats is MathResult.Ok) {
            val s = stats.value
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip(tr(language, "Mean", "Media"), formatNum(s.mean, 2), Modifier.weight(1f))
                    MetricChip("σ", formatNum(s.populationStdDev, 2), Modifier.weight(1f))
                    MetricChip("Min", formatNum(s.min, 1), Modifier.weight(1f))
                    MetricChip("Max", formatNum(s.max, 1), Modifier.weight(1f))
                }
            }
        }
        if (selected.colCount >= 2) {
            item {
                Text(tr(language, "Correlation Heatmap", "Mappa di Correlazione"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                CorrelationHeatmapCanvas(labels = selected.featureNames, matrix = corrMatrix)
            }
        }
        item {
            ForgeCard {
                Text(tr(language, "Sample rows (first 5)", "Prime 5 righe di esempio"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                selected.rows.take(5).forEachIndexed { i, r ->
                    val lbl = selected.labels.getOrElse(i) { "" }
                    Text(
                        "${r.joinToString("  |  ") { formatNum(it, 1) }}   → $lbl",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
