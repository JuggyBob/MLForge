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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.AdvancedMLEngine
import com.example.ui.components.ForgeCard
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.MetricChip
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorA
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess

@Composable
fun DiagnosticsLab(language: AppLanguage) {
    var tab by remember { mutableIntStateOf(0) } // 0=Confusion, 1=ROC/PR, 2=Overfitting, 3=K-Fold/Leakage
    var tp by remember { mutableIntStateOf(42) }
    var fp by remember { mutableIntStateOf(8) }
    var fn by remember { mutableIntStateOf(6) }
    var tn by remember { mutableIntStateOf(44) }
    var threshold by remember { mutableDoubleStateOf(0.5) }
    var polyDeg by remember { mutableIntStateOf(3) }
    var kFolds by remember { mutableIntStateOf(5) }

    val cm = remember(tp, fp, tn, fn) { AdvancedMLEngine.confusionMetrics(tp, fp, tn, fn) }
    val sampleLabels = remember { listOf(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1) }
    val sampleScores = remember { listOf(0.12, 0.19, 0.25, 0.31, 0.44, 0.52, 0.38, 0.15, 0.48, 0.62, 0.71, 0.85, 0.91, 0.77, 0.55, 0.68) }
    val (rocPts, auc) = remember(sampleLabels, sampleScores) { AdvancedMLEngine.computeRocAndPr(sampleLabels, sampleScores, 20) }
    val polyFit = remember(polyDeg) { AdvancedMLEngine.fitPolynomialComplexity(polyDeg) }
    val polyCurve = remember { (1..9).map { d -> AdvancedMLEngine.fitPolynomialComplexity(d) } }
    val folds = remember(kFolds) { AdvancedMLEngine.kFoldIndices(20, kFolds) }

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            SelectablePill(tr(language, "Confusion Matrix", "Matrice Confusione"), tab == 0, { tab = 0 })
            SelectablePill("ROC & PR / AUC", tab == 1, { tab = 1 })
            SelectablePill(tr(language, "Overfitting", "Overfitting"), tab == 2, { tab = 2 })
            SelectablePill(tr(language, "K-Fold & Leakage", "K-Fold & Leakage"), tab == 3, { tab = 3 })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tab) {
                0 -> {
                    item {
                        FormulaBlock("F_1 = \\frac{2 \\cdot \\text{Precision} \\cdot \\text{Recall}}{\\text{Precision} + \\text{Recall}}")
                    }
                    item {
                        ForgeCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(language, "Confusion Matrix", "Matrice di Confusione"), style = MaterialTheme.typography.titleMedium)
                                OutlinedForgeButton(
                                    label = tr(language, "95/5 Imbalance", "Sbilanciato 95/5"),
                                    onClick = { tp = 0; fp = 0; fn = 5; tn = 95 }
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LabeledSlider("TP", "$tp", tp.toFloat(), 0f..100f, { tp = it.toInt() })
                            LabeledSlider("FP", "$fp", fp.toFloat(), 0f..100f, { fp = it.toInt() })
                            LabeledSlider("FN", "$fn", fn.toFloat(), 0f..100f, { fn = it.toInt() })
                            LabeledSlider("TN", "$tn", tn.toFloat(), 0f..100f, { tn = it.toInt() })
                            Spacer(Modifier.height(8.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                MetricChip(tr(language, "Accuracy", "Accuratezza"), "%.1f%%".format(cm.accuracy * 100))
                                MetricChip(tr(language, "Precision", "Precisione"), "%.2f".format(cm.precision))
                                MetricChip(tr(language, "Recall", "Richiamo"), "%.2f".format(cm.recall))
                                MetricChip(tr(language, "Specificity", "Specificità"), "%.2f".format(cm.specificity))
                                MetricChip("F1", "%.2f".format(cm.f1))
                            }
                            if (tp == 0 && fn > 0 && cm.accuracy > 0.9) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    tr(
                                        language,
                                        "Notice: 95% accuracy is completely misleading because Recall and F1 are 0.00! The model misses every single positive case.",
                                        "Attenzione: il 95% di accuratezza è fuorviante perché Recall e F1 sono 0,00!"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ClassColorB
                                )
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        ForgeCard {
                            Text(trFmt(language, "ROC Curve (AUC = {0})", "Curva ROC (AUC = {0})", "%.3f".format(auc)), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            LabeledSlider(tr(language, "Decision threshold", "Soglia decisionale"), "%.2f".format(threshold), threshold.toFloat(), 0.05f..0.95f, { threshold = it.toDouble() })
                            val primary = MaterialTheme.colorScheme.primary
                            Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                                drawLine(Color.Gray.copy(alpha = 0.5f), Offset(0f, size.height), Offset(size.width, 0f), 2f)
                                val path = Path()
                                rocPts.forEachIndexed { i, p ->
                                    val x = p.fpr.toFloat() * size.width
                                    val y = size.height - p.tpr.toFloat() * size.height
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(path, primary, style = Stroke(4f))
                                val closest = rocPts.minByOrNull { kotlin.math.abs(it.threshold - threshold) }
                                closest?.let {
                                    drawCircle(ClassColorB, 8.dp.toPx(), Offset(it.fpr.toFloat() * size.width, size.height - it.tpr.toFloat() * size.height))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            val sel = rocPts.minByOrNull { kotlin.math.abs(it.threshold - threshold) }
                            sel?.let {
                                HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                    MetricChip("TPR (Recall)", "%.2f".format(it.tpr))
                                    MetricChip("FPR", "%.2f".format(it.fpr))
                                    MetricChip(tr(language, "Precision", "Precisione"), "%.2f".format(it.precision))
                                }
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        ForgeCard {
                            Text(tr(language, "Polynomial Complexity vs Validation Error", "Complessità Polinomiale vs Errore"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            LabeledSlider(tr(language, "Polynomial degree", "Grado polinomio"), "$polyDeg", polyDeg.toFloat(), 1f..9f, { polyDeg = it.toInt() }, steps = 7)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip(tr(language, "Train MSE", "MSE Train"), "%.3f".format(polyFit.trainMse))
                                MetricChip(tr(language, "Val MSE", "MSE Val"), "%.3f".format(polyFit.valMse))
                            }
                            Spacer(Modifier.height(10.dp))
                            val primary = MaterialTheme.colorScheme.primary
                            Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                                val maxErr = polyCurve.maxOf { maxOf(it.trainMse, it.valMse) }.coerceAtLeast(0.5)
                                val trainPath = Path()
                                val valPath = Path()
                                polyCurve.forEachIndexed { idx, res ->
                                    val x = idx.toFloat() / (polyCurve.lastIndex) * size.width
                                    val ty = size.height - (res.trainMse / maxErr).toFloat().coerceIn(0f, 1f) * size.height
                                    val vy = size.height - (res.valMse / maxErr).toFloat().coerceIn(0f, 1f) * size.height
                                    if (idx == 0) {
                                        trainPath.moveTo(x, ty); valPath.moveTo(x, vy)
                                    } else {
                                        trainPath.lineTo(x, ty); valPath.lineTo(x, vy)
                                    }
                                }
                                drawPath(trainPath, SemanticSuccess, style = Stroke(3.5f))
                                drawPath(valPath, ClassColorB, style = Stroke(3.5f))
                                val selX = (polyDeg - 1).toFloat() / 8f * size.width
                                drawLine(primary, Offset(selX, 0f), Offset(selX, size.height), 2f)
                            }
                            Text(
                                tr(
                                    language,
                                    "Green = Train MSE · Red = Validation MSE. Degree 1–2 underfits; very high degree memorizes noise (overfits).",
                                    "Verde = MSE Train · Rosso = MSE Validazione. Grado 1–2 fa underfitting; gradi alti memorizzano il rumore (overfitting)."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                else -> {
                    item {
                        ForgeCard {
                            Text(tr(language, "K-Fold Cross-Validation Split", "Suddivisione K-Fold Cross-Validation"), style = MaterialTheme.typography.titleMedium)
                            LabeledSlider("K", "$kFolds", kFolds.toFloat(), 2f..8f, { kFolds = it.toInt() }, steps = 5)
                            Spacer(Modifier.height(8.dp))
                            folds.forEachIndexed { fIdx, (_, valIdx) ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("F${fIdx + 1}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(24.dp))
                                    (0 until 20).forEach { i ->
                                        val isVal = i in valIdx
                                        Box(
                                            Modifier
                                                .weight(1f)
                                                .height(16.dp)
                                                .background(if (isVal) ClassColorB else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ClassColorB.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, ClassColorB.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    tr(
                                        language,
                                        "Data Leakage Rule: ALWAYS fit scalers, imputers, and encoders on the training fold only — never on the full dataset before splitting!",
                                        "Regola Data Leakage: adatta SEMPRE scaler, imputatori ed encoder solo sul fold di training — mai sull'intero dataset prima dello split!"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureEngineeringLab(language: AppLanguage) {
    var tab by remember { mutableIntStateOf(0) } // 0=Missing, 1=Scaling, 2=Encoding, 3=Outliers
    var strategy by remember { mutableStateOf(AdvancedMLEngine.ImputeStrategy.MEAN) }
    var useZScore by remember { mutableStateOf(false) }
    var useOneHot by remember { mutableStateOf(true) }
    var outlierMethodIqr by remember { mutableStateOf(true) }

    val rawMissing = remember { listOf(12.0, null, 15.0, 14.0, null, 18.0, 100.0, 13.0) }
    val imputed = remember(strategy) { AdvancedMLEngine.imputeColumn(rawMissing, strategy) }
    val rawScale = remember { listOf(10.0, 20.0, 35.0, 50.0, 80.0, 100.0) }
    val scaled = remember(useZScore) { if (useZScore) AdvancedMLEngine.zScoreScale(rawScale) else AdvancedMLEngine.minMaxScale(rawScale) }
    val cats = remember { listOf("Red", "Blue", "Green", "Red", "Blue") }
    val outlierData = remember { listOf(10.0, 11.0, 12.0, 11.5, 13.0, 12.2, 42.0, 11.8, 12.4) }
    val outlierReport = remember(outlierMethodIqr) {
        if (outlierMethodIqr) AdvancedMLEngine.detectOutliersIqr(outlierData)
        else AdvancedMLEngine.detectOutliersZScore(outlierData, 2.0)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            SelectablePill(tr(language, "Missing Values", "Valori Mancanti"), tab == 0, { tab = 0 })
            SelectablePill(tr(language, "Scaling", "Scaling"), tab == 1, { tab = 1 })
            SelectablePill(tr(language, "Encoding", "Encoding"), tab == 2, { tab = 2 })
            SelectablePill(tr(language, "Outliers", "Outlier"), tab == 3, { tab = 3 })
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tab) {
                0 -> item {
                    ForgeCard {
                        Text(tr(language, "Missing Value Imputation", "Imputazione Valori Mancanti"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(tr(language, "Raw: [12, NaN, 15, 14, NaN, 18, 100, 13]", "Grezzi: [12, NaN, 15, 14, NaN, 18, 100, 13]"), fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            AdvancedMLEngine.ImputeStrategy.entries.forEach { st ->
                                SelectablePill(st.name, strategy == st, { strategy = st })
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(trFmt(language, "Result: [{0}]", "Risultato: [{0}]", imputed.joinToString(", ") { "%.1f".format(it) }), fontFamily = JetBrainsMonoFontFamily, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr(language, "Notice how the extreme value 100 pulls the Mean up strongly while the Median stays robust.", "Nota come il valore estremo 100 alzi molto la Media mentre la Mediana resta robusta."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                1 -> item {
                    ForgeCard {
                        FormulaBlock(if (useZScore) "z = \\frac{x - \\mu}{\\sigma}" else "x' = \\frac{x - x_{\\min}}{x_{\\max} - x_{\\min}}")
                        Spacer(Modifier.height(8.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            SelectablePill("Min-Max [0, 1]", !useZScore, { useZScore = false })
                            SelectablePill("Z-Score (μ=0, σ=1)", useZScore, { useZScore = true })
                        }
                        Spacer(Modifier.height(10.dp))
                        rawScale.indices.forEach { i ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("x = %.0f".format(rawScale[i]), fontFamily = JetBrainsMonoFontFamily)
                                Text("→  %.3f".format(scaled[i]), fontFamily = JetBrainsMonoFontFamily, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                2 -> item {
                    ForgeCard {
                        Text(tr(language, "Categorical Encoding", "Codifica Categorica"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            SelectablePill("One-Hot", useOneHot, { useOneHot = true })
                            SelectablePill(tr(language, "Ordinal", "Ordinale"), !useOneHot, { useOneHot = false })
                        }
                        Spacer(Modifier.height(10.dp))
                        if (useOneHot) {
                            val (cols, rows) = AdvancedMLEngine.oneHotEncode(cats)
                            Text(trFmt(language, "Columns: {0}", "Colonne: {0}", cols.joinToString(" | ")), fontFamily = JetBrainsMonoFontFamily, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                            rows.forEachIndexed { idx, row ->
                                Text("${cats[idx].padEnd(6)} → ${row.joinToString("   ")}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            val (map, enc) = AdvancedMLEngine.ordinalEncode(cats)
                            Text(trFmt(language, "Map: {0}", "Mappa: {0}", map), fontFamily = JetBrainsMonoFontFamily, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                            cats.forEachIndexed { idx, c ->
                                Text("${c.padEnd(6)} → ${enc[idx]}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                else -> item {
                    ForgeCard {
                        Text(tr(language, "Outlier Detection", "Rilevamento Outlier"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            SelectablePill("IQR (1.5×)", outlierMethodIqr, { outlierMethodIqr = true })
                            SelectablePill("Z-Score (|z|>2)", !outlierMethodIqr, { outlierMethodIqr = false })
                        }
                        Spacer(Modifier.height(8.dp))
                        MetricChip(tr(language, "Safe range", "Intervallo valido"), "[%.1f, %.1f]".format(outlierReport.lowerBound, outlierReport.upperBound))
                        Spacer(Modifier.height(8.dp))
                        outlierData.forEachIndexed { idx, v ->
                            val bad = idx in outlierReport.indices
                            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("[$idx]  %.1f".format(v), fontFamily = JetBrainsMonoFontFamily, color = if (bad) ClassColorB else MaterialTheme.colorScheme.onSurface)
                                Text(if (bad) "OUTLIER" else "ok", fontFamily = JetBrainsMonoFontFamily, color = if (bad) ClassColorB else ClassColorA)
                            }
                        }
                    }
                }
            }
        }
    }
}
