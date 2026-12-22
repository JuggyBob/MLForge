package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.ShapeDrillTier
import com.example.core.data.ShapeVisualSpec
import com.example.core.data.TensorShapeDrill
import com.example.core.data.TensorShapeDrillsCatalog
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.CodeBlock
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LocalExpressiveMotion
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MotionTokens
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.components.SquareNumberTile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess

@Composable
fun TensorShapeDrillsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onRecordResult: (drillId: String, topicId: String, correct: Boolean) -> Unit,
    onOpenLesson: (String) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    var selectedTier by remember { mutableStateOf<ShapeDrillTier?>(null) }
    var currentIndex by remember(selectedTier) { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }

    val drills = remember(selectedTier) {
        TensorShapeDrillsCatalog.allDrills.filter { selectedTier == null || it.tier == selectedTier }
    }
    val safeIndex = currentIndex.coerceIn(0, (drills.size - 1).coerceAtLeast(0))
    val active = drills.getOrNull(safeIndex)
    val solvedIds = state.solvedShapeDrillIds

    var selectedOptionIndex by remember(active?.id) { mutableStateOf<Int?>(null) }
    var submitted by remember(active?.id) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = tr(lang, "Tensor Shape Drills", "Esercizi sulle Shape"),
            subtitle = trFmt(
                lang,
                "{0}/{1} solved · Streak {2}",
                "{0}/{1} risolti · Serie {2}",
                solvedIds.size,
                TensorShapeDrillsCatalog.allDrills.size,
                streak
            ),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ForgeProgressBar(
                progress = if (TensorShapeDrillsCatalog.allDrills.isEmpty()) 0f
                else solvedIds.size.toFloat() / TensorShapeDrillsCatalog.allDrills.size,
                heightDp = 7,
                color = SemanticSuccess
            )
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                SelectablePill(tr(lang, "All Tiers", "Tutti i Livelli"), selectedTier == null, { selectedTier = null })
                ShapeDrillTier.entries.forEach { tier ->
                    SelectablePill(
                        label = tier.label.get(lang),
                        selected = selectedTier == tier,
                        onClick = { selectedTier = if (selectedTier == tier) null else tier }
                    )
                }
            }
            // Fast jump bar across drills in tier — guaranteed 1:1 square tiles
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp), spacing = 6) {
                drills.forEachIndexed { idx, d ->
                    val done = d.id in solvedIds
                    SquareNumberTile(
                        label = "${idx + 1}",
                        selected = idx == safeIndex,
                        completed = done,
                        onClick = { currentIndex = idx },
                        testTag = "shape_jump_${d.id}"
                    )
                }
            }
        }

        if (active != null) {
            val reducedMotion = LocalReducedMotion.current
            val expressiveMotion = LocalExpressiveMotion.current
            AnimatedContent(
                targetState = safeIndex to active,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else if (expressiveMotion) {
                        val forward = targetState.first >= initialState.first
                        val slideIn = slideInHorizontally(tween(MotionTokens.STANDARD_MS, easing = MotionTokens.StandardEasing)) { w ->
                            if (forward) w / 10 else -w / 10
                        }
                        val slideOut = slideOutHorizontally(tween(MotionTokens.QUICK_MS, easing = MotionTokens.StandardEasing)) { w ->
                            if (forward) -w / 12 else w / 12
                        }
                        (fadeIn(tween(MotionTokens.STANDARD_MS)) + slideIn) togetherWith
                            (fadeOut(tween(MotionTokens.QUICK_MS)) + slideOut)
                    } else {
                        fadeIn(tween(MotionTokens.QUICK_MS)) togetherWith fadeOut(tween(MotionTokens.QUICK_MS))
                    }
                },
                label = "shape_drill_anim",
                modifier = Modifier.weight(1f)
            ) { (_, drill) ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ForgeCard(highlighted = drill.id in solvedIds) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    drill.tier.label.get(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "${safeIndex + 1} / ${drills.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(drill.title.get(lang), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(drill.prompt.get(lang), style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            CodeBlock(code = drill.codeExpression)
                            Spacer(Modifier.height(10.dp))
                            TensorDiagramPanel(visual = drill.visual, lang = lang)
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            drill.options.forEachIndexed { idx, opt ->
                                val chosen = selectedOptionIndex == idx
                                val isRight = idx == drill.correctIndex
                                val borderColor = when {
                                    submitted && isRight -> SemanticSuccess
                                    submitted && chosen && !isRight -> MaterialTheme.colorScheme.error
                                    chosen -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                                Surface(
                                    onClick = {
                                        if (!submitted) {
                                            selectedOptionIndex = idx
                                            submitted = true
                                            val ok = idx == drill.correctIndex
                                            streak = if (ok) streak + 1 else 0
                                            onRecordResult(drill.id, drill.topicId, ok)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        submitted && isRight -> SemanticSuccess.copy(alpha = 0.12f)
                                        submitted && chosen && !isRight -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(if (chosen || (submitted && isRight)) 1.5.dp else 1.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("shape_opt_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            opt,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (submitted && isRight) {
                                            Icon(Icons.Default.CheckCircle, null, tint = SemanticSuccess, modifier = Modifier.size(20.dp))
                                        } else if (submitted && chosen && !isRight) {
                                            Icon(Icons.Default.Close, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        AnimatedVisibility(visible = submitted, enter = fadeIn() + expandVertically()) {
                            val ok = selectedOptionIndex == drill.correctIndex
                            ForgeCard(highlighted = ok) {
                                Text(
                                    if (ok) tr(lang, "Shape Verified!", "Shape Verificata!") else tr(lang, "Check Dimensional Alignment", "Controlla l'Allineamento"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (ok) SemanticSuccess else MaterialTheme.colorScheme.error
                                )
                                Spacer(Modifier.height(6.dp))
                                FormulaBlock(formula = drill.formulaHint)
                                Spacer(Modifier.height(6.dp))
                                Text(drill.explanation.get(lang), style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AssistChip(
                                        onClick = { onOpenLesson(drill.relatedLessonId) },
                                        label = { Text(tr(lang, "Open Lesson", "Apri Lezione")) },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(16.dp)) }
                                    )
                                    AssistChip(
                                        onClick = {
                                            onAskTutor(
                                                ActiveScreenContext.MasteryContext(
                                                    featureLabel = "Tensor Shape Drills",
                                                    itemTitle = drill.title.get(lang),
                                                    currentStateSummary = "${drill.codeExpression} -> Expected ${drill.options[drill.correctIndex]}",
                                                    topicId = drill.topicId,
                                                    linkedLessonId = drill.relatedLessonId
                                                )
                                            )
                                        },
                                        label = { Text(tr(lang, "Ask Tutor", "Chiedi al Tutor")) },
                                        leadingIcon = { Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp)) }
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                PrimaryForgeButton(
                                    label = if (safeIndex < drills.lastIndex) {
                                        tr(lang, "Next Drill", "Prossimo Esercizio")
                                    } else {
                                        tr(lang, "Restart Tier", "Ricomincia Livello")
                                    },
                                    onClick = {
                                        currentIndex = if (safeIndex < drills.lastIndex) safeIndex + 1 else 0
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "shape_next_drill"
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
private fun TensorDiagramPanel(visual: ShapeVisualSpec, lang: AppLanguage) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.GridView, null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                Text(tr(lang, "Shape Diagram", "Diagramma Dimensioni"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp), spacing = 6) {
                TensorBoxPill(name = visual.leftName, dims = visual.leftShape)
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        visual.operationSymbol,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
                if (visual.rightName != null && visual.rightShape != null) {
                    TensorBoxPill(name = visual.rightName, dims = visual.rightShape)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
                    Text(
                        "→ ${visual.resultPattern}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TensorBoxPill(name: String, dims: List<String>) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            dims.forEach { d ->
                Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        d,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
