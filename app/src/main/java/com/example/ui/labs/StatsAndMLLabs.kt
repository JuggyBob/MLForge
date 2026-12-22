package com.example.ui.labs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.math.DataPoint2D
import com.example.core.math.DistanceMetric
import com.example.core.math.KMeansState
import com.example.core.math.LinearRegressionModel
import com.example.core.math.LogisticRegressionModel
import com.example.core.math.MathResult
import com.example.core.math.SimpleSpamNaiveBayes
import com.example.core.math.Vec2
import com.example.core.math.bayesPosterior
import com.example.core.math.binomialPmf
import com.example.core.math.computeStats
import com.example.core.math.covariance
import com.example.core.math.findBestSplit
import com.example.core.math.formatNum
import com.example.core.math.knnPredict
import com.example.core.math.normalPdf
import com.example.core.math.pearsonCorrelation
import com.example.ui.components.DecisionTreeCanvas
import com.example.ui.components.ForgeCard
import com.example.ui.components.FormulaBlock
import com.example.ui.components.FunctionPlotCanvas
import com.example.ui.components.HistogramCanvas
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.LossCurveCanvas
import com.example.ui.components.MetricChip
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.ScatterPlotCanvas
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.ClassColorC

@Composable
fun StatsDistributionsLab(
    language: AppLanguage,
    onLiveState: (String, String) -> Unit = { _, _ -> }
) {
    var tab by remember { mutableIntStateOf(0) } // 0=stats, 1=normal/binom, 2=bayes, 3=corr
    val values = remember { mutableStateListOf(12.0, 14.0, 15.0, 16.0, 17.0, 18.0, 20.0) }
    var newValueText by remember { mutableStateOf("50") }
    var inputError by remember { mutableStateOf<String?>(null) }

    var mean by remember { mutableFloatStateOf(0f) }
    var std by remember { mutableFloatStateOf(1f) }
    var binomN by remember { mutableFloatStateOf(10f) }
    var binomP by remember { mutableFloatStateOf(0.5f) }

    var prior by remember { mutableFloatStateOf(0.01f) }
    var sensitivity by remember { mutableFloatStateOf(0.95f) }
    var fpr by remember { mutableFloatStateOf(0.05f) }

    val corrPoints = remember {
        mutableStateListOf(
            DataPoint2D(-1.5, -1.3), DataPoint2D(-0.8, -0.5),
            DataPoint2D(0.0, 0.2), DataPoint2D(0.8, 0.7), DataPoint2D(1.5, 1.6)
        )
    }

    LaunchedEffect(tab, values.size, mean, std, binomN, binomP, prior, sensitivity, fpr, corrPoints.size) {
        val (p, o) = when (tab) {
            0 -> {
                val s = (computeStats(values) as? MathResult.Ok)?.value
                "tab=Stats, n=${values.size}" to (s?.let { "mean=${formatNum(it.mean, 2)}, median=${formatNum(it.median, 2)}, std=${formatNum(it.populationStdDev, 2)}, outliers=${it.outliers.size}" } ?: "")
            }
            1 -> "tab=Distributions, mu=${formatNum(mean.toDouble(), 1)}, sigma=${formatNum(std.toDouble(), 2)}, n=${binomN.toInt()}, p=${formatNum(binomP.toDouble(), 2)}" to
                "binomialMid=${formatNum(binomialPmf((binomN / 2).toInt(), binomN.toInt(), binomP.toDouble()), 3)}"
            2 -> "tab=Bayes, prior=${formatNum(prior * 100.0, 1)}%, sens=${formatNum(sensitivity * 100.0, 0)}%, fpr=${formatNum(fpr * 100.0, 1)}%" to
                "posterior=${formatNum(bayesPosterior(prior.toDouble(), sensitivity.toDouble(), fpr.toDouble()) * 100.0, 1)}%"
            else -> {
                val r = (pearsonCorrelation(corrPoints.map { it.x }, corrPoints.map { it.y }) as? MathResult.Ok)?.value
                "tab=Correlation, points=${corrPoints.size}" to "pearsonR=${r?.let { formatNum(it, 3) } ?: "—"}"
            }
        }
        onLiveState(p, o)
    }

    LazyColumn(
        modifier = Modifier.imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill(tr(language, "Outliers & Stats", "Outlier e Statistiche"), tab == 0, { tab = 0 })
                SelectablePill(tr(language, "Distributions", "Distribuzioni"), tab == 1, { tab = 1 })
                SelectablePill(tr(language, "Bayes", "Bayes"), tab == 2, { tab = 2 })
                SelectablePill(tr(language, "Correlation", "Correlazione"), tab == 3, { tab = 3 })
            }
        }
        when (tab) {
            0 -> {
                val stats = computeStats(values)
                item { HistogramCanvas(values = values.toList(), bins = 7) }
                if (stats is MathResult.Ok) {
                    val s = stats.value
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip(tr(language, "Mean", "Media"), formatNum(s.mean, 1), Modifier.weight(1f))
                            MetricChip(tr(language, "Median", "Mediana"), formatNum(s.median, 1), Modifier.weight(1f))
                            MetricChip("σ", formatNum(s.populationStdDev, 1), Modifier.weight(1f))
                            MetricChip(tr(language, "Outliers", "Outlier"), "${s.outliers.size}", Modifier.weight(1f))
                        }
                    }
                }
                item {
                    ForgeCard {
                        Text(tr(language, "Values:", "Valori:") + " " + values.joinToString(", ") { formatNum(it, 0) }, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newValueText,
                                onValueChange = { newValueText = it; inputError = null },
                                label = { Text(tr(language, "Add value", "Aggiungi")) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            PrimaryForgeButton(
                                label = tr(language, "Add", "Agg."),
                                icon = Icons.Default.Add,
                                onClick = {
                                    val parsed = newValueText.trim().replace(',', '.').toDoubleOrNull()
                                    if (parsed == null || !parsed.isFinite()) {
                                        inputError = tr(language, "Please enter a valid number.", "Inserisci un numero valido.")
                                    } else {
                                        values.add(parsed)
                                    }
                                }
                            )
                        }
                        if (inputError != null) Text(inputError!!, color = ClassColorB, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        OutlinedForgeButton(
                            label = UiStrings.reset(language),
                            icon = Icons.Default.Refresh,
                            onClick = { values.clear(); values.addAll(listOf(12.0, 14.0, 15.0, 16.0, 17.0, 18.0, 20.0)); newValueText = "50" }
                        )
                    }
                }
            }
            1 -> {
                item {
                    FunctionPlotCanvas(
                        primaryFn = { x -> normalPdf(x, mean.toDouble(), std.toDouble()) },
                        xRange = -5.0..5.0,
                        yRange = 0.0..0.85
                    )
                }
                item {
                    ForgeCard {
                        Text(tr(language, "Normal Distribution (Bell Curve)", "Distribuzione Normale (Campana)"), style = MaterialTheme.typography.titleSmall)
                        LabeledSlider(tr(language, "Mean (μ)", "Media (μ)"), formatNum(mean.toDouble(), 1), mean, -2.5f..2.5f, { mean = it })
                        LabeledSlider(tr(language, "Std Dev (σ)", "Dev. std (σ)"), formatNum(std.toDouble(), 2), std, 0.5f..2.2f, { std = it })
                        Spacer(Modifier.height(8.dp))
                        val exact = binomialPmf((binomN / 2).toInt(), binomN.toInt(), binomP.toDouble())
                        Text(tr(language, "Binomial check:", "Controllo Binomiale:") + " n=${binomN.toInt()}, p=${formatNum(binomP.toDouble(), 2)} → P(k=${(binomN/2).toInt()}) = ${formatNum(exact, 3)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        LabeledSlider("n", "${binomN.toInt()}", binomN, 2f..20f, { binomN = it })
                        LabeledSlider("p", formatNum(binomP.toDouble(), 2), binomP, 0.1f..0.9f, { binomP = it })
                    }
                }
            }
            2 -> {
                val post = bayesPosterior(prior.toDouble(), sensitivity.toDouble(), fpr.toDouble())
                item {
                    ForgeCard(highlighted = true) {
                        Text(tr(language, "Posterior P(Disease | Positive)", "Posteriore P(Malattia | Positivo)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        FormulaBlock("P(A|B) = ${formatNum(post * 100, 1)}%")
                        Spacer(Modifier.height(10.dp))
                        LabeledSlider(tr(language, "Prior P(A)", "Prior P(A)"), "${formatNum(prior * 100.0, 1)}%", prior, 0.005f..0.5f, { prior = it })
                        LabeledSlider(tr(language, "Sensitivity P(B|A)", "Sensibilità P(B|A)"), "${formatNum(sensitivity * 100.0, 0)}%", sensitivity, 0.5f..0.99f, { sensitivity = it })
                        LabeledSlider(tr(language, "False positive P(B|¬A)", "Falso positivo P(B|¬A)"), "${formatNum(fpr * 100.0, 1)}%", fpr, 0.005f..0.3f, { fpr = it })
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr(language, "Even with 95% sensitivity, a rare 1% prior produces mostly false alarms!", "Anche con sensibilità 95%, un prior raro all'1% genera molti falsi positivi!"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                val xs = corrPoints.map { it.x }
                val ys = corrPoints.map { it.y }
                val r = pearsonCorrelation(xs, ys)
                val cov = covariance(xs, ys)
                item {
                    ScatterPlotCanvas(
                        points = corrPoints.toList(),
                        onTapPoint = { x, y -> corrPoints.add(DataPoint2D(x, y)) }
                    )
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricChip("Pearson r", (r as? MathResult.Ok)?.let { formatNum(it.value, 2) } ?: "—", Modifier.weight(1f))
                        MetricChip("Cov(x,y)", (cov as? MathResult.Ok)?.let { formatNum(it.value, 2) } ?: "—", Modifier.weight(1f))
                        MetricChip(tr(language, "Points", "Punti"), "${corrPoints.size}", Modifier.weight(1f))
                    }
                }
                item {
                    ForgeCard {
                        Text(tr(language, "Tap anywhere on the plot to add a point and watch r and covariance update live!", "Tocca sul grafico per aggiungere un punto e vedere r e covarianza cambiare dal vivo!"), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        OutlinedForgeButton(
                            label = UiStrings.reset(language),
                            onClick = {
                                corrPoints.clear()
                                corrPoints.addAll(listOf(DataPoint2D(-1.5, -1.3), DataPoint2D(-0.8, -0.5), DataPoint2D(0.0, 0.2), DataPoint2D(0.8, 0.7), DataPoint2D(1.5, 1.6)))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RegressionLab(
    language: AppLanguage,
    onLiveState: (String, String) -> Unit = { _, _ -> }
) {
    var tab by remember { mutableIntStateOf(0) } // 0=linear, 1=logistic

    // Linear regression state
    val linPoints = remember {
        mutableStateListOf(
            DataPoint2D(-1.6, -1.1), DataPoint2D(-0.9, -0.4), DataPoint2D(-0.2, 0.2),
            DataPoint2D(0.6, 0.9), DataPoint2D(1.3, 1.3), DataPoint2D(1.7, 1.9)
        )
    }
    var w by remember { mutableFloatStateOf(0.2f) }
    var b by remember { mutableFloatStateOf(0.0f) }
    val linLosses = remember { mutableStateListOf<Double>() }

    // Logistic regression state
    val logPoints = remember {
        mutableStateListOf(
            DataPoint2D(-1.4, -1.0, 0), DataPoint2D(-0.9, -0.3, 0), DataPoint2D(-0.4, -1.1, 0),
            DataPoint2D(-1.1, 0.4, 0), DataPoint2D(0.8, 0.7, 1), DataPoint2D(1.2, 1.4, 1),
            DataPoint2D(1.5, 0.3, 1), DataPoint2D(0.4, 1.2, 1)
        )
    }
    var logModel by remember { mutableStateOf(LogisticRegressionModel(0.4, 0.4, 0.0)) }
    var threshold by remember { mutableFloatStateOf(0.5f) }
    val logLosses = remember { mutableStateListOf<Double>() }

    LaunchedEffect(tab, w, b, linPoints.size, logModel, threshold) {
        if (tab == 0) {
            val m = LinearRegressionModel(w.toDouble(), b.toDouble())
            onLiveState(
                "Linear Regression, w=${formatNum(m.w, 2)}, b=${formatNum(m.b, 2)}, points=${linPoints.size}",
                "MSE=${formatNum(m.mse(linPoints), 3)}, MAE=${formatNum(m.mae(linPoints), 3)}"
            )
        } else {
            onLiveState(
                "Logistic Regression, threshold=${formatNum(threshold.toDouble(), 2)}, points=${logPoints.size}",
                "BCE=${formatNum(logModel.loss(logPoints), 3)}, Accuracy=${formatNum(logModel.accuracy(logPoints, threshold.toDouble()) * 100, 0)}%"
            )
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill(tr(language, "Linear Regression", "Reg. Lineare"), tab == 0, { tab = 0 })
                SelectablePill(tr(language, "Logistic Regression", "Reg. Logistica"), tab == 1, { tab = 1 })
            }
        }
        if (tab == 0) {
            val model = LinearRegressionModel(w.toDouble(), b.toDouble())
            item {
                ScatterPlotCanvas(
                    points = linPoints.toList(),
                    lineWB = model.w to model.b,
                    onTapPoint = { x, y -> linPoints.add(DataPoint2D(x, y)) }
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("w", formatNum(model.w, 2), Modifier.weight(1f))
                    MetricChip("b", formatNum(model.b, 2), Modifier.weight(1f))
                    MetricChip("MSE", formatNum(model.mse(linPoints), 3), Modifier.weight(1f))
                    MetricChip("MAE", formatNum(model.mae(linPoints), 3), Modifier.weight(1f))
                }
            }
            item { LossCurveCanvas(losses = linLosses.toList()) }
            item {
                ForgeCard {
                    Text(tr(language, "Tap chart to add points, drag sliders manually, or run gradient descent!", "Tocca il grafico per aggiungere punti, regola w/b o avvia la discesa!"), style = MaterialTheme.typography.bodySmall)
                    LabeledSlider(tr(language, "Weight (w)", "Peso (w)"), formatNum(w.toDouble(), 2), w, -2.5f..2.5f, { w = it })
                    LabeledSlider(tr(language, "Bias (b)", "Bias (b)"), formatNum(b.toDouble(), 2), b, -2f..2f, { b = it })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryForgeButton(
                            label = tr(language, "Train 25 steps", "Allena 25 passi"),
                            icon = Icons.Default.PlayArrow,
                            onClick = {
                                var cur = LinearRegressionModel(w.toDouble(), b.toDouble())
                                repeat(25) {
                                    cur = cur.stepGradientDescent(linPoints, 0.1)
                                    linLosses.add(cur.mse(linPoints))
                                }
                                w = cur.w.toFloat().coerceIn(-2.5f, 2.5f)
                                b = cur.b.toFloat().coerceIn(-2f, 2f)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedForgeButton(
                            label = UiStrings.reset(language),
                            onClick = {
                                w = 0.2f; b = 0f; linLosses.clear()
                                linPoints.clear()
                                linPoints.addAll(listOf(DataPoint2D(-1.6, -1.1), DataPoint2D(-0.9, -0.4), DataPoint2D(-0.2, 0.2), DataPoint2D(0.6, 0.9), DataPoint2D(1.3, 1.3), DataPoint2D(1.7, 1.9)))
                            }
                        )
                    }
                }
            }
        } else {
            item {
                ScatterPlotCanvas(
                    points = logPoints.toList(),
                    heatmapFn = { x, y -> if (logModel.probability(x, y) >= threshold) logModel.probability(x, y) else logModel.probability(x, y) * 0.8 }
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("BCE Loss", formatNum(logModel.loss(logPoints), 3), Modifier.weight(1f))
                    MetricChip(tr(language, "Accuracy", "Accur."), "${formatNum(logModel.accuracy(logPoints, threshold.toDouble()) * 100, 0)}%", Modifier.weight(1f))
                    MetricChip(tr(language, "Thresh.", "Soglia"), formatNum(threshold.toDouble(), 2), Modifier.weight(1f))
                }
            }
            item { LossCurveCanvas(losses = logLosses.toList()) }
            item {
                ForgeCard {
                    LabeledSlider(tr(language, "Decision Threshold", "Soglia Decisionale"), formatNum(threshold.toDouble(), 2), threshold, 0.1f..0.9f, { threshold = it })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryForgeButton(
                            label = tr(language, "Train 40 steps", "Allena 40 passi"),
                            icon = Icons.Default.PlayArrow,
                            onClick = {
                                var m = logModel
                                repeat(40) {
                                    m = m.stepGradientDescent(logPoints, 0.4)
                                    logLosses.add(m.loss(logPoints))
                                }
                                logModel = m
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedForgeButton(
                            label = UiStrings.reset(language),
                            onClick = { logModel = LogisticRegressionModel(0.4, 0.4, 0.0); threshold = 0.5f; logLosses.clear() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClassificationLab(
    language: AppLanguage,
    onLiveState: (String, String) -> Unit = { _, _ -> }
) {
    var tab by remember { mutableIntStateOf(0) } // 0=KNN, 1=K-Means, 2=Tree, 3=Naive Bayes

    // KNN state
    val knnTrain = remember {
        listOf(
            DataPoint2D(-1.2, -0.8, 0), DataPoint2D(-1.0, 0.4, 0), DataPoint2D(-0.5, -1.0, 0),
            DataPoint2D(-0.3, -0.2, 0), DataPoint2D(-1.5, -0.1, 0),
            DataPoint2D(0.9, 0.6, 1), DataPoint2D(1.3, 1.2, 1), DataPoint2D(0.6, 1.1, 1),
            DataPoint2D(1.1, -0.3, 1), DataPoint2D(0.2, 0.5, 1)
        )
    }
    var query by remember { mutableStateOf(Vec2(0.0, 0.1)) }
    var kVal by remember { mutableIntStateOf(3) }
    var metric by remember { mutableStateOf(DistanceMetric.EUCLIDEAN) }

    // K-Means state
    val kmPoints = remember {
        listOf(
            DataPoint2D(-1.3, -1.1), DataPoint2D(-1.0, -0.8), DataPoint2D(-1.4, -0.7), DataPoint2D(-0.8, -1.2),
            DataPoint2D(1.2, 1.0), DataPoint2D(0.9, 1.3), DataPoint2D(1.4, 0.7), DataPoint2D(1.0, 0.9),
            DataPoint2D(-0.9, 1.2), DataPoint2D(-1.2, 0.9), DataPoint2D(-0.6, 1.3), DataPoint2D(-1.0, 1.5)
        )
    }
    var kmK by remember { mutableIntStateOf(3) }
    var kmSeed by remember { mutableIntStateOf(42) }
    var kmState by remember { mutableStateOf(KMeansState.init(kmPoints, 3, 42L)) }

    // Naive Bayes state
    var nbWords by remember { mutableStateOf(setOf("free", "offer")) }
    val bestSplit = remember(knnTrain) { findBestSplit(knnTrain) }

    LaunchedEffect(tab, query, kVal, metric, kmState, nbWords) {
        val (p, o) = when (tab) {
            0 -> {
                val pred = (knnPredict(knnTrain, query.x, query.y, kVal, metric) as? MathResult.Ok)?.value
                "KNN K=$kVal, metric=${metric.name}, query=(${formatNum(query.x, 2)}, ${formatNum(query.y, 2)})" to
                    "class=${if (pred?.predictedClass == 0) "A" else "B"}, votes=${pred?.voteCounts}"
            }
            1 -> "K-Means K=$kmK, iter=${kmState.iteration}" to "inertia=${formatNum(kmState.inertia, 2)}, converged=${kmState.converged}"
            2 -> "Decision Tree best split axis=${if (bestSplit.featureAxis == 0) "x" else "y"}, threshold=${formatNum(bestSplit.threshold, 2)}" to
                "infoGain=${formatNum(bestSplit.infoGainEntropy, 3)}, parentGini=${formatNum(bestSplit.parentGini, 3)}"
            else -> {
                val res = SimpleSpamNaiveBayes.classify(nbWords)
                "Naive Bayes words=${nbWords.joinToString(",")}" to "predicted=${res.predictedLabel}, P(Spam)=${formatNum(res.posteriorSpam * 100, 1)}%"
            }
        }
        onLiveState(p, o)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                SelectablePill("KNN", tab == 0, { tab = 0 })
                SelectablePill("K-Means", tab == 1, { tab = 1 })
                SelectablePill(tr(language, "Decision Tree", "Albero"), tab == 2, { tab = 2 })
                SelectablePill("Naive Bayes", tab == 3, { tab = 3 })
            }
        }
        when (tab) {
            0 -> {
                val pred = knnPredict(knnTrain, query.x, query.y, kVal, metric)
                val nbVecs = (pred as? MathResult.Ok)?.value?.neighbors?.map { Vec2(it.point.x, it.point.y) } ?: emptyList()
                item {
                    ScatterPlotCanvas(
                        points = knnTrain,
                        queryPoint = query,
                        neighbors = nbVecs,
                        onTapPoint = { x, y -> query = Vec2(x, y) }
                    )
                }
                item {
                    ForgeCard {
                        if (pred is MathResult.Ok) {
                            Text(
                                tr(language, "Predicted Class:", "Classe Prevista:") + " " + (if (pred.value.predictedClass == 0) "A (●)" else "B (■)") + "  ·  ${pred.value.voteCounts}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(tr(language, "Tap anywhere on the plane to move the amber query point.", "Tocca un punto sul piano per spostare il punto query ambra."), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            listOf(1, 3, 5, 7).forEach { k ->
                                SelectablePill("K=$k", kVal == k, { kVal = k })
                            }
                            SelectablePill("L2", metric == DistanceMetric.EUCLIDEAN, { metric = DistanceMetric.EUCLIDEAN })
                            SelectablePill("L1", metric == DistanceMetric.MANHATTAN, { metric = DistanceMetric.MANHATTAN })
                        }
                    }
                }
            }
            1 -> {
                val coloredPoints = kmState.points.mapIndexed { idx, p -> p.copy(label = kmState.assignments.getOrElse(idx) { 0 }) }
                item { ScatterPlotCanvas(points = coloredPoints, centroids = kmState.centroids) }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricChip(tr(language, "Iter", "Iter"), "${kmState.iteration}", Modifier.weight(1f))
                        MetricChip(tr(language, "Inertia", "Inerzia"), formatNum(kmState.inertia, 2), Modifier.weight(1f))
                        MetricChip(tr(language, "State", "Stato"), if (kmState.converged) tr(language, "Done", "OK") else tr(language, "Moving", "Attivo"), Modifier.weight(1f))
                    }
                }
                item {
                    ForgeCard {
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            listOf(2, 3, 4).forEach { k ->
                                SelectablePill("K=$k", kmK == k, {
                                    kmK = k; kmState = KMeansState.init(kmPoints, k, kmSeed.toLong())
                                })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryForgeButton(
                                label = tr(language, "Next Step", "Passo Succ."),
                                onClick = { kmState = kmState.step() },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedForgeButton(
                                label = tr(language, "Reseed", "Nuovo Seed"),
                                onClick = { kmSeed += 7; kmState = KMeansState.init(kmPoints, kmK, kmSeed.toLong()) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            2 -> {
                item {
                    ScatterPlotCanvas(
                        points = knnTrain,
                        splitAxis = bestSplit.featureAxis,
                        splitThreshold = bestSplit.threshold
                    )
                }
                item {
                    DecisionTreeCanvas(
                        featureName = if (bestSplit.featureAxis == 0) "x" else "y",
                        threshold = bestSplit.threshold,
                        leftCounts = bestSplit.leftCounts,
                        rightCounts = bestSplit.rightCounts
                    )
                }
                item {
                    ForgeCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip(tr(language, "Parent Gini", "Gini Padre"), formatNum(bestSplit.parentGini, 3), Modifier.weight(1f))
                            MetricChip(tr(language, "Left Gini", "Gini Sin."), formatNum(bestSplit.leftGini, 3), Modifier.weight(1f))
                            MetricChip(tr(language, "Info Gain", "Guadagno Info"), formatNum(bestSplit.infoGainEntropy, 3), Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr(language, "Best automatic split maximizes Entropy Information Gain across all candidate thresholds.", "Lo split migliore massimizza il guadagno informativo di Entropia."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                val res = SimpleSpamNaiveBayes.classify(nbWords)
                item {
                    ForgeCard(highlighted = true) {
                        Text(tr(language, "Select words inside a message:", "Seleziona le parole nel messaggio:"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            SimpleSpamNaiveBayes.vocabulary.forEach { w ->
                                val active = w in nbWords
                                SelectablePill(w, active, {
                                    nbWords = if (active) nbWords - w else nbWords + w
                                })
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        FormulaBlock("P(Spam) = ${formatNum(res.posteriorSpam * 100, 1)}%   |   P(Normal) = ${formatNum(res.posteriorHam * 100, 1)}%")
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr(language, "Prediction:", "Previsione:") + " ${res.predictedLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (res.predictedLabel == "Spam") ClassColorB else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tr(language, "Called 'naive' because it multiplies each word's likelihood independently (with Laplace smoothing).", "Detto 'naive' perché moltiplica le probabilità delle parole in modo indipendente (con Laplace smoothing)."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
