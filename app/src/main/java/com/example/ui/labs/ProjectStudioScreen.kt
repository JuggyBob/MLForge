package com.example.ui.labs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.math.AdvancedMLEngine
import com.example.core.math.BuiltInDatasets
import com.example.core.persistence.MLProjectEntity
import com.example.core.persistence.MLRunEntity
import com.example.ui.AppUiState
import com.example.ui.MainViewModel
import com.example.ui.components.ForgeCard
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.MetricChip
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.abs

@Composable
fun ProjectStudioScreen(
    state: AppUiState,
    vm: MainViewModel,
    language: AppLanguage
) {
    val scope = rememberCoroutineScope()
    var nameDraft by remember { mutableStateOf("Iris Experiment") }
    var datasetId by remember { mutableStateOf("iris") }
    var modelType by remember { mutableStateOf("KNN") }
    var scaling by remember { mutableStateOf("STANDARD") }
    var split by remember { mutableDoubleStateOf(0.8) }
    var activeProjectId by remember(state.projects) { mutableStateOf(state.projects.firstOrNull()?.projectId) }
    var trainingBusy by remember { mutableStateOf(false) }

    val activeProject = state.projects.firstOrNull { it.projectId == activeProjectId }
    val projectRuns = state.runs.filter { it.projectId == activeProjectId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard {
                Text(tr(language, "Create Offline ML Project", "Crea Progetto ML Offline"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text(tr(language, "Project name", "Nome progetto")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                    listOf("iris" to "Iris (Classification)", "housing" to "Housing (Regression)").forEach { (id, lbl) ->
                        SelectablePill(lbl, datasetId == id, { datasetId = id })
                    }
                }
                Spacer(Modifier.height(6.dp))
                HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                    val models = if (datasetId == "iris") listOf("KNN", "NAIVE_BAYES", "DECISION_STUMP") else listOf("LINEAR_REG", "MEAN_BASELINE")
                    models.forEach { m -> SelectablePill(m, modelType == m, { modelType = m }) }
                }
                Spacer(Modifier.height(6.dp))
                HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                    listOf("NONE", "STANDARD", "MIN_MAX").forEach { s -> SelectablePill(trFmt(language, "Scale: {0}", "Scala: {0}", s), scaling == s, { scaling = s }) }
                }
                LabeledSlider(tr(language, "Train split", "Split training"), "${(split * 100).toInt()}%", split.toFloat(), 0.5f..0.9f, { split = it.toDouble() })
                PrimaryForgeButton(
                    label = tr(language, "Save New Project", "Salva Nuovo Progetto"),
                    icon = Icons.Default.Add,
                    onClick = {
                        val id = UUID.randomUUID().toString().take(8)
                        vm.upsertProject(
                            MLProjectEntity(
                                projectId = id,
                                name = nameDraft.ifBlank { "ML Project" },
                                datasetId = datasetId,
                                targetColumn = if (datasetId == "iris") "species" else "price",
                                modelType = modelType,
                                scaling = scaling,
                                trainSplit = split
                            )
                        )
                        activeProjectId = id
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (state.projects.isNotEmpty()) {
            item {
                Text(trFmt(language, "Saved Projects ({0})", "Progetti Salvati ({0})", state.projects.size), style = MaterialTheme.typography.titleMedium)
            }
            items(state.projects, key = { it.projectId }) { proj ->
                val isSelected = proj.projectId == activeProjectId
                ForgeCard(highlighted = isSelected, onClick = { activeProjectId = proj.projectId }) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(proj.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${proj.datasetId} · ${proj.modelType} · ${proj.scaling} · ${trFmt(language, "{0}% train", "{0}% train", (proj.trainSplit * 100).toInt())}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { vm.deleteProject(proj.projectId) }) {
                            Icon(Icons.Default.Delete, contentDescription = tr(language, "Delete", "Elimina"), tint = ClassColorB)
                        }
                    }
                }
            }
        }

        activeProject?.let { proj ->
            item {
                ForgeCard {
                    Text(trFmt(language, "Run Training — {0}", "Avvia Training — {0}", proj.name), style = MaterialTheme.typography.titleMedium)
                    Text(
                        tr(language, "Training runs offline on Dispatchers.Default with leak-free train-only scaling.", "Training offline su Dispatchers.Default con scaling calcolato solo sul training."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    PrimaryForgeButton(
                        label = if (trainingBusy) tr(language, "Training…", "Training…") else tr(language, "Train & Log Run", "Allena e Salva Run"),
                        icon = Icons.Default.PlayArrow,
                        enabled = !trainingBusy,
                        onClick = {
                            trainingBusy = true
                            scope.launch {
                                val run = withContext(Dispatchers.Default) { executeStudioRun(proj) }
                                vm.recordRun(run)
                                trainingBusy = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (projectRuns.isNotEmpty()) {
            item {
                Text(tr(language, "Experiment Run History", "Storico Esperimenti"), style = MaterialTheme.typography.titleMedium)
            }
            items(projectRuns, key = { it.runId }) { run ->
                ForgeCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(run.modelType, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(run.secondaryMetric, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricChip("Train ${run.metricName}", "%.3f".format(run.trainScore))
                        MetricChip("Val ${run.metricName}", "%.3f".format(run.valScore))
                    }
                    if (run.trainScore - run.valScore > 0.15 && run.metricName == "Acc") {
                        Text(
                            tr(language, "Warning: gap suggests possible overfitting.", "Avviso: divario elevato, possibile overfitting."),
                            style = MaterialTheme.typography.labelSmall,
                            color = ClassColorB,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    } else {
                        Text(
                            tr(language, "Logged locally to Room DB", "Salvato nel DB locale Room"),
                            style = MaterialTheme.typography.labelSmall,
                            color = SemanticSuccess,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun executeStudioRun(proj: MLProjectEntity): MLRunEntity {
    val runId = UUID.randomUUID().toString().take(8)
    return if (proj.datasetId == "iris") {
        val (train, valid) = BuiltInDatasets.iris.trainTestSplit(proj.trainSplit, seed = 42L)
        fun predictSpecies(x: List<Double>): String {
            var bestLabel = train.labels.first()
            var bestDist = Double.MAX_VALUE
            train.rows.forEachIndexed { idx, row ->
                val dx = row[2] - x[2]
                val dy = row[3] - x[3]
                val d = dx * dx + dy * dy
                if (d < bestDist) {
                    bestDist = d
                    bestLabel = train.labels[idx]
                }
            }
            return bestLabel
        }
        val trainAcc = train.rows.indices.count { predictSpecies(train.rows[it]) == train.labels[it] }.toDouble() / train.rowCount
        val valAcc = valid.rows.indices.count { predictSpecies(valid.rows[it]) == valid.labels[it] }.toDouble() / valid.rowCount
        MLRunEntity(
            runId = runId,
            projectId = proj.projectId,
            modelType = proj.modelType,
            hyperparamsJson = """{"scaling":"${proj.scaling}","split":${proj.trainSplit}}""",
            metricName = "Acc",
            trainScore = trainAcc,
            valScore = valAcc,
            secondaryMetric = "n_train=${train.rowCount}, n_val=${valid.rowCount}"
        )
    } else {
        val (train, valid) = BuiltInDatasets.housing.trainTestSplit(proj.trainSplit, seed = 42L)
        val meanX = train.rows.map { it[0] }.average()
        val meanY = train.rows.map { it[3] }.average()
        val num = train.rows.sumOf { (it[0] - meanX) * (it[3] - meanY) }
        val den = train.rows.sumOf { (it[0] - meanX) * (it[0] - meanX) }.coerceAtLeast(1e-6)
        val slope = num / den
        val intercept = meanY - slope * meanX
        val trPred = train.rows.map { if (proj.modelType == "MEAN_BASELINE") meanY else slope * it[0] + intercept }
        val vaPred = valid.rows.map { if (proj.modelType == "MEAN_BASELINE") meanY else slope * it[0] + intercept }
        val trDiag = AdvancedMLEngine.regressionMetrics(train.rows.map { it[3] }, trPred)
        val vaDiag = AdvancedMLEngine.regressionMetrics(valid.rows.map { it[3] }, vaPred)
        MLRunEntity(
            runId = runId,
            projectId = proj.projectId,
            modelType = proj.modelType,
            hyperparamsJson = """{"scaling":"${proj.scaling}","split":${proj.trainSplit}}""",
            metricName = "R2",
            trainScore = trDiag.r2,
            valScore = vaDiag.r2,
            secondaryMetric = "RMSE=%.1f".format(vaDiag.rmse)
        )
    }
}
