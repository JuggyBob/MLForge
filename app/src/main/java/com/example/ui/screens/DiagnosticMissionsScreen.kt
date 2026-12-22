package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.DiagnosticIntervention
import com.example.core.data.DiagnosticMission
import com.example.core.data.DiagnosticMissionsEngine
import com.example.core.data.Difficulty
import com.example.core.data.LabRoute
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeSectionHeader
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.MetricChip
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorA
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning
import kotlin.math.abs

@Composable
fun DiagnosticMissionsScreen(
    state: AppUiState,
    initialMissionId: String? = null,
    onBack: () -> Unit,
    onRecordMission: (missionId: String, topicId: String, score: Int, selectedFixId: String, completed: Boolean) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onOpenBugHunt: (String) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    var activeId by remember(initialMissionId) { mutableStateOf(initialMissionId) }
    var diffFilter by remember { mutableStateOf<Difficulty?>(null) }

    val activeMission = remember(activeId) { activeId?.let { DiagnosticMissionsEngine.byId(it) } }
    BackHandler(enabled = activeMission != null && initialMissionId == null) {
        activeId = null
    }

    if (activeMission != null) {
        DiagnosticMissionWorkspace(
            mission = activeMission,
            state = state,
            onBack = { if (initialMissionId != null) onBack() else activeId = null },
            onRecordMission = onRecordMission,
            onOpenLesson = onOpenLesson,
            onOpenLab = onOpenLab,
            onOpenBugHunt = onOpenBugHunt,
            onAskTutor = onAskTutor,
            onLanguageClick = onLanguageClick
        )
        return
    }

    val all = DiagnosticMissionsEngine.allMissions
    val completedIds = state.completedMissionIds
    val filtered = remember(diffFilter) {
        all.filter { diffFilter == null || it.difficulty == diffFilter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = tr(lang, "Diagnostic Missions", "Missioni Diagnostiche"),
            subtitle = trFmt(
                lang,
                "{0}/{1} ML engineering cases solved",
                "{0}/{1} casi di debugging ML risolti",
                completedIds.size,
                all.size
            ),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ForgeProgressBar(
                progress = if (all.isEmpty()) 0f else completedIds.size.toFloat() / all.size,
                heightDp = 7,
                color = SemanticSuccess
            )
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                SelectablePill(tr(lang, "All", "Tutte"), diffFilter == null, { diffFilter = null })
                Difficulty.entries.forEach { d ->
                    SelectablePill(
                        label = d.label.get(lang),
                        selected = diffFilter == d,
                        onClick = { diffFilter = if (diffFilter == d) null else d }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { m ->
                val prog = state.diagnosticMissions.firstOrNull { it.missionId == m.id }
                val solved = prog?.completed == true
                ForgeCard(
                    highlighted = solved,
                    onClick = { activeId = m.id },
                    modifier = Modifier.testTag("mission_card_${m.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            if (solved) Icons.Default.CheckCircle else Icons.Default.MedicalServices,
                            contentDescription = m.title.get(lang),
                            tint = if (solved) SemanticSuccess else MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.title.get(lang), style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${m.domainTag.get(lang)} · ${m.difficulty.label.get(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (prog != null && prog.bestScore > 0) {
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(
                                    "${prog.bestScore}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(m.scenario.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun DiagnosticMissionWorkspace(
    mission: DiagnosticMission,
    state: AppUiState,
    onBack: () -> Unit,
    onRecordMission: (missionId: String, topicId: String, score: Int, selectedFixId: String, completed: Boolean) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onOpenBugHunt: (String) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val executedProbes = remember(mission.id) { mutableStateListOf<String>() }
    var appliedFix by remember(mission.id) { mutableStateOf<DiagnosticIntervention?>(null) }
    var selectedRootIdx by remember(mission.id) { mutableStateOf<Int?>(null) }
    var completedNow by remember(mission.id) { mutableStateOf(false) }

    val activeCurveA = appliedFix?.simulatedCurveA ?: mission.initialCurveA
    val activeCurveB = appliedFix?.simulatedCurveB ?: mission.initialCurveB
    val activePrimary = appliedFix?.resultMetricPrimary ?: mission.initialPrimary
    val activeSecondary = appliedFix?.resultMetricSecondary ?: mission.initialSecondary

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = mission.title.get(lang),
            subtitle = "${mission.domainTag.get(lang)} · ${mission.difficulty.label.get(lang)}",
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                    AssistChip(
                        onClick = { onOpenLesson(mission.relatedLessonId) },
                        label = { Text(tr(lang, "Lesson", "Lezione")) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(16.dp)) }
                    )
                    AssistChip(
                        onClick = { onOpenLab(mission.linkedLab) },
                        label = { Text(mission.linkedLab.title.get(lang)) },
                        leadingIcon = { Icon(Icons.Default.Science, null, Modifier.size(16.dp)) }
                    )
                    mission.relatedBugHuntId?.let { bhId ->
                        AssistChip(
                            onClick = { onOpenBugHunt(bhId) },
                            label = { Text(tr(lang, "Code Bug Hunt", "Bug Hunt Codice")) },
                            leadingIcon = { Icon(Icons.Default.BugReport, null, Modifier.size(16.dp)) }
                        )
                    }
                    AssistChip(
                        onClick = {
                            onAskTutor(
                                ActiveScreenContext.MasteryContext(
                                    featureLabel = "Diagnostic Mission",
                                    itemTitle = mission.title.get(lang),
                                    currentStateSummary = "${mission.scenario.get(lang)} | Applied fix: ${appliedFix?.label?.get(lang) ?: "None yet"}",
                                    topicId = mission.topicId,
                                    linkedLessonId = mission.relatedLessonId
                                )
                            )
                        },
                        label = { Text(tr(lang, "Ask Tutor", "Chiedi al Tutor")) },
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp)) }
                    )
                }
            }

            // 1. Live Evidence & Recalculated Metric Chart
            item {
                ForgeCard(highlighted = appliedFix?.isValidFix == true) {
                    Text(tr(lang, "1. System Evidence & Metrics", "1. Evidenze e Metriche"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(mission.scenario.get(lang), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        mission.targetPrimaryDescription,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricChip(
                            label = mission.metricPrimaryLabel,
                            value = fmtMetric(activePrimary),
                            modifier = Modifier.weight(1f)
                        )
                        MetricChip(
                            label = mission.metricSecondaryLabel,
                            value = fmtMetric(activeSecondary),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    MissionTrendChart(
                        seriesA = activeCurveA,
                        seriesB = activeCurveB,
                        labelA = mission.curveALabel,
                        labelB = mission.curveBLabel
                    )
                }
            }

            // 2. Diagnostic Probes
            item {
                ForgeSectionHeader(
                    title = tr(lang, "2. Run Diagnostic Probes", "2. Esegui Test Diagnostici"),
                    subtitle = tr(lang, "Inspect signals before altering the model", "Analizza i segnali prima di modificare")
                )
            }
            items(mission.probes, key = { it.id }) { probe ->
                val ran = probe.id in executedProbes
                Surface(
                    onClick = { if (!ran) executedProbes += probe.id },
                    shape = RoundedCornerShape(14.dp),
                    color = if (ran) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (ran) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mission_probe_${probe.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(probe.label.get(lang), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text(
                                if (ran) tr(lang, "Inspected", "Eseguito") else tr(lang, "Inspect", "Ispeziona"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        AnimatedVisibility(visible = ran) {
                            Text(probe.findingOutput.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // 3. Apply Corrective Intervention
            item {
                ForgeSectionHeader(
                    title = tr(lang, "3. Apply Engineering Fix", "3. Applica Intervento Correttivo"),
                    subtitle = tr(lang, "Multiple valid trade-offs may work; watch live recalculation", "Osserva il ricalcolo dal vivo delle metriche")
                )
            }
            items(mission.interventions, key = { it.id }) { fix ->
                val picked = appliedFix?.id == fix.id
                val border = when {
                    picked && fix.isValidFix -> SemanticSuccess
                    picked && !fix.isValidFix -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                Surface(
                    onClick = { appliedFix = fix },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        picked && fix.isValidFix -> SemanticSuccess.copy(alpha = 0.12f)
                        picked && !fix.isValidFix -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(if (picked) 1.6.dp else 1.dp, border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mission_fix_${fix.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(fix.label.get(lang), style = MaterialTheme.typography.titleSmall)
                        if (picked) {
                            Text(
                                "${fix.categoryTag}: ${fix.explanation.get(lang)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "${tr(lang, "Trade-off", "Compromesso")}: ${fix.tradeOffNote.get(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (fix.isValidFix) SemanticSuccess else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // 4. Root Cause Confirmation & Completion
            val currentFix = appliedFix
            if (currentFix != null) {
                item {
                    ForgeCard(highlighted = completedNow) {
                        Text(tr(lang, "4. Confirm Root Cause Diagnosis", "4. Conferma la Causa Radice"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            mission.rootCauseOptions.forEachIndexed { idx, opt ->
                                val isSel = selectedRootIdx == idx
                                Surface(
                                    onClick = { selectedRootIdx = idx },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mission_cause_$idx")
                                ) {
                                    Text(opt.get(lang), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        AnimatedVisibility(visible = completedNow, enter = fadeIn() + expandVertically()) {
                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Text(
                                    tr(lang, "Mission Verified & Saved to Progress!", "Missione Verificata e Salvata nei Progressi!"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SemanticSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        val canSubmit = currentFix.isValidFix && selectedRootIdx != null
                        PrimaryForgeButton(
                            label = if (currentFix.isValidFix) {
                                tr(lang, "Verify & Complete Mission", "Verifica e Completa Missione")
                            } else {
                                tr(lang, "Apply a Valid Fix Above First", "Seleziona Prima un Intervento Valido")
                            },
                            enabled = canSubmit,
                            onClick = {
                                val rootOk = selectedRootIdx == mission.correctRootCauseIndex
                                val informative = mission.probes.count { it.id in executedProbes && it.isInformative }
                                val score = DiagnosticMissionsEngine.computeMissionScore(
                                    mission = mission,
                                    probesRun = executedProbes.size,
                                    informativeProbesRun = informative,
                                    selectedIntervention = currentFix,
                                    rootCauseCorrect = rootOk
                                )
                                onRecordMission(mission.id, mission.topicId, score, currentFix.id, true)
                                completedNow = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "mission_complete_btn"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionTrendChart(
    seriesA: List<Float>,
    seriesB: List<Float>,
    labelA: String,
    labelB: String
) {
    val colA = ClassColorA
    val colB = ClassColorB
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("— $labelA", style = MaterialTheme.typography.labelSmall, color = colA, fontFamily = JetBrainsMonoFontFamily)
            Text("— $labelB", style = MaterialTheme.typography.labelSmall, color = colB, fontFamily = JetBrainsMonoFontFamily)
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val allVals = (seriesA + seriesB).filter { it.isFinite() }.map { it.coerceAtMost(120f) }
                val maxV = (allVals.maxOrNull() ?: 1f).coerceAtLeast(1f)
                val minV = (allVals.minOrNull() ?: 0f).coerceAtMost(0f)
                val span = (maxV - minV).coerceAtLeast(0.01f)

                drawLine(gridColor, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
                drawLine(gridColor, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 1.dp.toPx())

                fun drawSeries(vals: List<Float>, color: Color) {
                    if (vals.size < 2) return
                    val path = Path()
                    vals.forEachIndexed { idx, v ->
                        val clamped = v.coerceIn(minV, maxV)
                        val x = idx.toFloat() / (vals.size - 1) * size.width
                        val y = size.height - ((clamped - minV) / span) * size.height
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color, radius = 3.5.dp.toPx(), center = Offset(x, y))
                    }
                    drawPath(path, color, style = Stroke(width = 2.4.dp.toPx()))
                }
                drawSeries(seriesA, colA)
                drawSeries(seriesB, colB)
            }
        }
    }
}

private fun fmtMetric(v: Double): String = when {
    v >= 500 -> "NaN / >500"
    abs(v) < 10.0 -> "%.3f".format(v)
    else -> "%.1f".format(v)
}
