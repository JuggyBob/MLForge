package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.DerivationCatalog
import com.example.core.data.DerivationOption
import com.example.core.data.DerivationStepTaskType
import com.example.core.data.Difficulty
import com.example.core.data.GuidedDerivation
import com.example.core.data.LabRoute
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeSectionHeader
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning

@Composable
fun DerivationBuilderScreen(
    state: AppUiState,
    initialDerivationId: String? = null,
    onBack: () -> Unit,
    onRecordStepProgress: (derivationId: String, stepIndex: Int, totalSteps: Int, completed: Boolean, mistakesAdded: Int, hintsAdded: Int) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onOpenGlossary: () -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    var activeId by remember(initialDerivationId) { mutableStateOf(initialDerivationId) }
    var difficultyFilter by remember { mutableStateOf<Difficulty?>(null) }

    val activeDerivation = remember(activeId) { activeId?.let { DerivationCatalog.byId(it) } }
    BackHandler(enabled = activeDerivation != null && initialDerivationId == null) {
        activeId = null
    }

    if (activeDerivation != null) {
        DerivationWorkspace(
            derivation = activeDerivation,
            state = state,
            onBack = {
                if (initialDerivationId != null) onBack() else activeId = null
            },
            onRecordStepProgress = onRecordStepProgress,
            onOpenLesson = onOpenLesson,
            onOpenLab = onOpenLab,
            onOpenGlossary = onOpenGlossary,
            onAskTutor = onAskTutor,
            onLanguageClick = onLanguageClick
        )
        return
    }

    val all = DerivationCatalog.allDerivations
    val completedIds = state.completedDerivationIds
    val filtered = remember(difficultyFilter) {
        all.filter { difficultyFilter == null || it.difficulty == difficultyFilter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = tr(lang, "Derivation Builder", "Costruttore di Derivazioni"),
            subtitle = trFmt(
                lang,
                "{0}/{1} derivations completed",
                "{0}/{1} derivazioni completate",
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
                color = SemanticSuccess,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                SelectablePill(tr(lang, "All", "Tutte"), difficultyFilter == null, { difficultyFilter = null })
                Difficulty.entries.forEach { d ->
                    SelectablePill(
                        label = d.label.get(lang),
                        selected = difficultyFilter == d,
                        onClick = { difficultyFilter = if (difficultyFilter == d) null else d }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { deriv ->
                val prog = state.derivationProgress.firstOrNull { it.derivationId == deriv.id }
                val done = prog?.completed == true
                ForgeCard(
                    highlighted = done,
                    onClick = { activeId = deriv.id },
                    modifier = Modifier.testTag("deriv_card_${deriv.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.Functions,
                            contentDescription = deriv.title.get(lang),
                            tint = if (done) SemanticSuccess else MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(deriv.title.get(lang), style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${deriv.topicLabel.get(lang)} · ${deriv.difficulty.label.get(lang)} · ${trFmt(lang, "{0} steps", "{0} passi", deriv.steps.size)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (prog != null && !done && prog.currentStep > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    "${prog.currentStep}/${deriv.steps.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        deriv.subtitle.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FormulaBlock(formula = deriv.goalLatex)
                }
            }
        }
    }
}

@Composable
private fun DerivationWorkspace(
    derivation: GuidedDerivation,
    state: AppUiState,
    onBack: () -> Unit,
    onRecordStepProgress: (derivationId: String, stepIndex: Int, totalSteps: Int, completed: Boolean, mistakesAdded: Int, hintsAdded: Int) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onOpenGlossary: () -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val saved = state.derivationProgress.firstOrNull { it.derivationId == derivation.id }
    val totalSteps = derivation.steps.size

    var currentStepIndex by remember(derivation.id) {
        val resume = saved?.let {
            if (it.completed) totalSteps else it.currentStep.coerceIn(0, totalSteps)
        } ?: 0
        mutableIntStateOf(resume)
    }
    var selectedOption by remember(derivation.id, currentStepIndex) { mutableStateOf<DerivationOption?>(null) }
    var revealedHints by remember(derivation.id, currentStepIndex) { mutableIntStateOf(0) }
    var stepMistakes by remember(derivation.id, currentStepIndex) { mutableIntStateOf(0) }
    var stepCorrect by remember(derivation.id, currentStepIndex) { mutableStateOf(false) }

    val isFinished = currentStepIndex >= totalSteps
    val activeStep = if (!isFinished) derivation.steps[currentStepIndex] else null

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = derivation.title.get(lang),
            subtitle = if (isFinished) {
                tr(lang, "Derivation complete", "Derivazione completata")
            } else {
                trFmt(lang, "Step {0} of {1}", "Passaggio {0} di {1}", currentStepIndex + 1, totalSteps)
            },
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
                progress = currentStepIndex.toFloat() / totalSteps.coerceAtLeast(1),
                heightDp = 7,
                color = if (isFinished) SemanticSuccess else MaterialTheme.colorScheme.primary
            )
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                AssistChip(
                    onClick = {
                        onAskTutor(
                            ActiveScreenContext.MasteryContext(
                                featureLabel = "Derivation Builder",
                                itemTitle = derivation.title.get(lang),
                                currentStateSummary = activeStep?.let {
                                    "Step ${it.stepIndex + 1}/$totalSteps: ${it.title.get(lang)} · ${it.currentLatex}"
                                } ?: "Completed derivation: ${derivation.goalLatex}",
                                topicId = derivation.topicId,
                                linkedLessonId = derivation.relatedLessonIds.firstOrNull()
                            )
                        )
                    },
                    label = { Text(tr(lang, "Ask AI Tutor", "Chiedi al Tutor")) },
                    leadingIcon = { Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("deriv_ask_tutor")
                )
                derivation.relatedLessonIds.firstOrNull()?.let { lessonId ->
                    AssistChip(
                        onClick = { onOpenLesson(lessonId) },
                        label = { Text(tr(lang, "Lesson", "Lezione")) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(16.dp)) }
                    )
                }
                derivation.linkedLab?.let { lab ->
                    AssistChip(
                        onClick = { onOpenLab(lab) },
                        label = { Text(tr(lang, "Open Lab", "Apri Lab")) },
                        leadingIcon = { Icon(Icons.Default.Science, null, Modifier.size(16.dp)) }
                    )
                }
                AssistChip(
                    onClick = onOpenGlossary,
                    label = { Text(tr(lang, "Glossary", "Glossario")) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "goal_card") {
                ForgeCard {
                    Text(
                        tr(lang, "Target Identity", "Identità Obiettivo"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    FormulaBlock(formula = derivation.goalLatex)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        derivation.prerequisitesNote.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Completed chain so far
            val completedSteps = derivation.steps.take(currentStepIndex)
            if (completedSteps.isNotEmpty()) {
                item(key = "chain_header") {
                    ForgeSectionHeader(
                        title = tr(lang, "Verified Derivation Chain", "Catena Verificata"),
                        subtitle = trFmt(
                            lang,
                            "{0} verified transformations",
                            "{0} trasformazioni verificate",
                            completedSteps.size
                        )
                    )
                }
                items(completedSteps, key = { "done_${it.stepIndex}" }) { step ->
                    ForgeCard(highlighted = false) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                step.title.get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = SemanticSuccess,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    tr(lang, step.ruleApplied),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        FormulaBlock(formula = step.resultLatex)
                    }
                }
            }

            if (activeStep != null) {
                item(key = "active_step_${activeStep.stepIndex}") {
                    val isSpotInvalid = activeStep.taskType == DerivationStepTaskType.SPOT_INVALID
                    ForgeCard(highlighted = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isSpotInvalid) {
                                Icon(Icons.Default.WarningAmber, null, tint = SemanticWarning, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    tr(lang, activeStep.taskType.labelEn, activeStep.taskType.labelIt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSpotInvalid) SemanticWarning else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    activeStep.title.get(lang),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr(lang, "Current State", "Stato Attuale"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        FormulaBlock(formula = activeStep.currentLatex)
                        Spacer(Modifier.height(8.dp))
                        Text(activeStep.taskPrompt.get(lang), style = MaterialTheme.typography.bodyMedium)
                    }
                }

                items(activeStep.options, key = { it.id }) { option ->
                    val isSelected = selectedOption?.id == option.id
                    val border = when {
                        isSelected && option.isCorrect -> SemanticSuccess
                        isSelected && !option.isCorrect -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Surface(
                        onClick = {
                            if (!stepCorrect) {
                                selectedOption = option
                                if (option.isCorrect) {
                                    stepCorrect = true
                                    val nextReached = currentStepIndex + 1
                                    val finishedNow = nextReached >= totalSteps
                                    onRecordStepProgress(
                                        derivation.id,
                                        nextReached,
                                        totalSteps,
                                        finishedNow,
                                        if (stepMistakes > 0) 0 else 0,
                                        0
                                    )
                                } else {
                                    stepMistakes++
                                    onRecordStepProgress(derivation.id, currentStepIndex, totalSteps, false, 1, 0)
                                }
                            }
                        },
                        enabled = !stepCorrect || isSelected,
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isSelected && option.isCorrect -> SemanticSuccess.copy(alpha = 0.10f)
                            isSelected && !option.isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.32f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(if (isSelected) 1.6.dp else 1.dp, border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deriv_opt_${option.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (option.isFormula) {
                                FormulaBlock(formula = option.formulaOrText)
                            } else {
                                Text(option.formulaOrText, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (isSelected && !option.isCorrect && !option.errorTag.isNullOrBlank()) {
                                Text(
                                    option.errorTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Feedback & Progressive Hint Card
                item(key = "controls_${activeStep.stepIndex}") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val chosen = selectedOption
                        AnimatedVisibility(visible = chosen != null, enter = fadeIn() + expandVertically()) {
                            if (chosen != null) {
                                ForgeCard(highlighted = chosen.isCorrect) {
                                    Text(
                                        if (chosen.isCorrect) {
                                            trFmt(lang, "Valid Transformation — {0}", "Trasformazione Valida — {0}", tr(lang, activeStep.ruleApplied))
                                        } else {
                                            tr(lang, "Why that step breaks", "Perché questo passaggio non funziona")
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (chosen.isCorrect) SemanticSuccess else MaterialTheme.colorScheme.error
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(chosen.diagnosticFeedback.get(lang), style = MaterialTheme.typography.bodySmall)
                                    if (chosen.isCorrect) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(activeStep.explanation.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        if (!stepCorrect && revealedHints > 0) {
                            ForgeCard {
                                Text(
                                    trFmt(lang, "Hint {0} of {1}", "Suggerimento {0} di {1}", revealedHints, activeStep.hints.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                activeStep.hints.take(revealedHints).forEachIndexed { idx, h ->
                                    Text("${idx + 1}. ${h.get(lang)}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!stepCorrect) {
                                OutlinedForgeButton(
                                    label = trFmt(
                                        lang,
                                        "Hint ({0}/{1})",
                                        "Aiuto ({0}/{1})",
                                        revealedHints,
                                        activeStep.hints.size
                                    ),
                                    onClick = {
                                        if (revealedHints < activeStep.hints.size) {
                                            revealedHints++
                                            onRecordStepProgress(derivation.id, currentStepIndex, totalSteps, false, 0, 1)
                                        }
                                    },
                                    enabled = revealedHints < activeStep.hints.size,
                                    icon = Icons.Default.Lightbulb,
                                    modifier = Modifier.weight(1f),
                                    testTag = "deriv_hint_button"
                                )
                            } else {
                                PrimaryForgeButton(
                                    label = if (currentStepIndex == totalSteps - 1) {
                                        tr(lang, "Complete Derivation", "Completa Derivazione")
                                    } else {
                                        tr(lang, "Continue to Next Step", "Vai al Prossimo Passaggio")
                                    },
                                    onClick = { currentStepIndex++ },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "deriv_next_step"
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "completed_summary") {
                    ForgeCard(highlighted = true) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = SemanticSuccess, modifier = Modifier.size(28.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    tr(lang, "Derivation Mastered!", "Derivazione Completata!"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SemanticSuccess
                                )
                                Text(
                                    tr(
                                        lang,
                                        "Every step verified cleanly and recorded to your Mastery Profile.",
                                        "Tutti i passaggi verificati e registrati nel tuo Profilo di Padronanza."
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedForgeButton(
                                label = tr(lang, "Practice Again", "Ripeti"),
                                onClick = { currentStepIndex = 0 },
                                icon = Icons.Default.Refresh,
                                modifier = Modifier.weight(1f)
                            )
                            PrimaryForgeButton(
                                label = tr(lang, "Done", "Fine"),
                                onClick = onBack,
                                modifier = Modifier.weight(1f),
                                testTag = "deriv_done_button"
                            )
                        }
                    }
                }
            }
        }
    }
}
