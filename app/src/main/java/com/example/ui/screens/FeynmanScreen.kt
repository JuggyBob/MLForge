package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.FeynmanCatalog
import com.example.core.data.FeynmanEvalResult
import com.example.core.data.FeynmanEvaluationBand
import com.example.core.data.FeynmanEvaluator
import com.example.core.data.LabRoute
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeCircularLoadingIndicator
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.components.SquareNumberTile
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning
import kotlinx.coroutines.launch

@Composable
fun FeynmanScreen(
    state: AppUiState,
    initialPromptId: String? = null,
    initialTab: Int = 0, // 0 = Explain It Back, 1 = Misconception Checks
    onBack: () -> Unit,
    onSaveFeynmanAttempt: (promptId: String, topicId: String, responseText: String, scoreBand: Int, checkpointsMet: Int, totalCheckpoints: Int, aiFeedback: String?) -> Unit,
    onEvaluateWithAI: suspend (promptTitle: String, promptQuestion: String, studentExplanation: String) -> Result<String>,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onOpenGlossary: () -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    val scope = rememberCoroutineScope()

    val prompts = FeynmanCatalog.allPrompts
    var promptIdx by remember(initialPromptId) {
        val found = initialPromptId?.let { id -> prompts.indexOfFirst { it.id == id }.takeIf { it >= 0 } } ?: 0
        mutableIntStateOf(found)
    }

    val misconceptions = FeynmanCatalog.allMisconceptions
    var miscIdx by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = tr(lang, "Explain It Back & Traps", "Metodo Feynman e Trappole"),
            subtitle = tr(
                lang,
                "Test genuine conceptual understanding offline",
                "Metti alla prova la comprensione reale offline"
            ),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectablePill(
                label = trFmt(lang, "Explain It Back ({0})", "Spiega Tu ({0})", prompts.size),
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                modifier = Modifier.weight(1f),
                testTag = "feynman_tab_explain"
            )
            SelectablePill(
                label = trFmt(lang, "Misconceptions ({0})", "Miti da Sfatare ({0})", misconceptions.size),
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                modifier = Modifier.weight(1f),
                testTag = "feynman_tab_misconceptions"
            )
        }

        if (activeTab == 0) {
            val activePrompt = prompts[promptIdx.coerceIn(0, prompts.lastIndex)]
            val latestSaved = state.feynmanAttempts.firstOrNull { it.promptId == activePrompt.id }
            var draft by remember(activePrompt.id) { mutableStateOf(latestSaved?.lastResponse ?: "") }
            var evalResult by remember(activePrompt.id) { mutableStateOf<FeynmanEvalResult?>(null) }
            var showModel by remember(activePrompt.id) { mutableStateOf(false) }
            var showHint by remember(activePrompt.id) { mutableStateOf(false) }
            var aiBusy by remember(activePrompt.id) { mutableStateOf(false) }
            var aiFeedback by remember(activePrompt.id) { mutableStateOf(latestSaved?.aiFeedback?.takeIf { it.isNotBlank() }) }
            var aiError by remember(activePrompt.id) { mutableStateOf<String?>(null) }

            val canUseOptionalAi = state.prefs.aiPermissions.aiEnabled &&
                state.prefs.aiPermissions.privacyNoticeAccepted &&
                state.prefs.aiPermissions.allowPersonalization

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp), spacing = 6) {
                        prompts.forEachIndexed { idx, p ->
                            val saved = state.feynmanAttempts.firstOrNull { it.promptId == p.id }
                            val band = saved?.confidenceBand
                            SquareNumberTile(
                                label = "${idx + 1}",
                                selected = idx == promptIdx,
                                completed = band == "SOLID",
                                statusDot = if (band == "PARTIAL") SemanticWarning else null,
                                onClick = { promptIdx = idx },
                                testTag = "feynman_jump_${p.id}"
                            )
                        }
                    }
                }

                item {
                    ForgeCard(highlighted = true) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Psychology, null, tint = MaterialTheme.colorScheme.primary)
                            Text(activePrompt.title.get(lang), style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(activePrompt.prompt.get(lang), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                            AssistChip(
                                onClick = { onOpenLesson(activePrompt.relatedLessonId) },
                                label = { Text(tr(lang, "Lesson", "Lezione")) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(16.dp)) }
                            )
                            activePrompt.linkedLab?.let { lab ->
                                AssistChip(
                                    onClick = { onOpenLab(lab) },
                                    label = { Text(tr(lang, "Lab", "Lab")) },
                                    leadingIcon = { Icon(Icons.Default.Science, null, Modifier.size(16.dp)) }
                                )
                            }
                            AssistChip(
                                onClick = onOpenGlossary,
                                label = { Text(tr(lang, "Glossary", "Glossario")) }
                            )
                            AssistChip(
                                onClick = {
                                    onAskTutor(
                                        ActiveScreenContext.MasteryContext(
                                            featureLabel = "Explain It Back (Feynman Mode)",
                                            itemTitle = activePrompt.title.get(lang),
                                            currentStateSummary = "Prompt: ${activePrompt.prompt.get(lang)}\nUser draft: $draft",
                                            topicId = activePrompt.topicId,
                                            linkedLessonId = activePrompt.relatedLessonId
                                        )
                                    )
                                },
                                label = { Text(tr(lang, "Ask Tutor", "Chiedi al Tutor")) },
                                leadingIcon = { Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp)) }
                            )
                        }
                    }
                }

                item {
                    ForgeCard {
                        Text(
                            tr(lang, "Your 2–3 Sentence Explanation", "La Tua Spiegazione in 2–3 Frasi"),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = {
                                Text(
                                    tr(
                                        lang,
                                        "Explain simply in your own words without jargon...",
                                        "Spiega con parole tue in modo chiaro e semplice..."
                                    )
                                )
                            },
                            minLines = 3,
                            maxLines = 6,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feynman_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedForgeButton(
                                label = tr(lang, "Focus Hint", "Suggerimento"),
                                onClick = { showHint = !showHint },
                                icon = Icons.Default.Lightbulb,
                                modifier = Modifier.weight(1f)
                            )
                            PrimaryForgeButton(
                                label = tr(lang, "Check Understanding", "Verifica"),
                                onClick = {
                                    val res = FeynmanEvaluator.evaluateOffline(activePrompt, draft, lang)
                                    evalResult = res
                                    onSaveFeynmanAttempt(
                                        activePrompt.id,
                                        activePrompt.topicId,
                                        draft,
                                        res.band.scoreValue,
                                        res.checkpointsMetCount,
                                        res.totalCheckpoints,
                                        aiFeedback
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "feynman_submit_btn"
                            )
                        }
                        if (showHint) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                activePrompt.targetAudienceHint.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                evalResult?.let { res ->
                    item {
                        val bandColor = when (res.band) {
                            FeynmanEvaluationBand.SOLID -> SemanticSuccess
                            FeynmanEvaluationBand.PARTIAL -> SemanticWarning
                            FeynmanEvaluationBand.INCOMPLETE -> MaterialTheme.colorScheme.error
                        }
                        ForgeCard(highlighted = res.band == FeynmanEvaluationBand.SOLID) {
                            Text(
                                "${tr(lang, res.band.labelEn, res.band.labelIt)} · ${res.checkpointsMetCount}/${res.totalCheckpoints}",
                                style = MaterialTheme.typography.titleSmall,
                                color = bandColor
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(res.feedbackSummary, style = MaterialTheme.typography.bodySmall)
                            if (res.detectedMisconceptions.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                res.detectedMisconceptions.forEach { warn ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.WarningAmber, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            Text(warn, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            res.metCheckpoints.forEach { cp ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.CheckCircle, null, tint = SemanticSuccess, modifier = Modifier.size(16.dp))
                                    Text(cp.label.get(lang), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            res.missingCheckpoints.forEach { cp ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.RadioButtonUnchecked, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
                                    Text(
                                        "${tr(lang, "Missing", "Mancante")}: ${cp.label.get(lang)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedForgeButton(
                                    label = if (showModel) tr(lang, "Hide Model", "Nascondi Modello") else tr(lang, "Compare Model", "Confronta Modello"),
                                    onClick = { showModel = !showModel },
                                    modifier = Modifier.weight(1f),
                                    testTag = "feynman_toggle_model"
                                )
                                PrimaryForgeButton(
                                    label = tr(lang, "Next Prompt", "Prossima Domanda"),
                                    onClick = { promptIdx = (promptIdx + 1) % prompts.size },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (showModel) {
                    item {
                        ForgeCard {
                            Text(
                                tr(lang, "Clear Reference Explanation", "Spiegazione di Riferimento"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(activePrompt.modelExplanation.get(lang), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Explicit, user-confirmed optional AI feedback card (no silent network send!)
                item {
                    ForgeCard {
                        Text(
                            tr(lang, "Optional AI Deep Feedback", "Feedback IA Opzionale"),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (canUseOptionalAi) {
                                tr(
                                    lang,
                                    "Your explanation is graded offline by default. Tap below only if you want your draft sent to your configured AI provider for detailed phrasing critique.",
                                    "La verifica principale è 100% offline. Premi sotto solo se desideri inviare la bozza al tuo provider IA per un commento dettagliato."
                                )
                            } else {
                                tr(
                                    lang,
                                    "AI evaluation is disabled or personalization/privacy consent is off in Settings > AI. Offline checkpoint grading remains fully active.",
                                    "La valutazione IA è disattiva o il consenso privacy/personalizzazione è spento in Impostazioni > IA."
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (canUseOptionalAi) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedForgeButton(
                                label = if (aiBusy) tr(lang, "Reviewing...", "Analisi...") else tr(lang, "Send Draft for AI Critique", "Invia Bozza al Tutor IA"),
                                onClick = {
                                    aiBusy = true
                                    aiError = null
                                    scope.launch {
                                        val r = onEvaluateWithAI(
                                            activePrompt.title.get(lang),
                                            activePrompt.prompt.get(lang),
                                            draft
                                        )
                                        aiBusy = false
                                        r.onSuccess { text ->
                                            aiFeedback = text
                                            val offlineRes = evalResult ?: FeynmanEvaluator.evaluateOffline(activePrompt, draft, lang)
                                            onSaveFeynmanAttempt(
                                                activePrompt.id,
                                                activePrompt.topicId,
                                                draft,
                                                offlineRes.band.scoreValue,
                                                offlineRes.checkpointsMetCount,
                                                offlineRes.totalCheckpoints,
                                                text
                                            )
                                        }.onFailure { err ->
                                            aiError = err.message ?: "AI feedback unavailable"
                                        }
                                    }
                                },
                                enabled = !aiBusy && draft.trim().length >= 15,
                                icon = Icons.Default.AutoAwesome,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (aiBusy) {
                            Spacer(Modifier.height(6.dp))
                            ForgeCircularLoadingIndicator(modifier = Modifier.size(22.dp))
                        }
                        aiError?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        aiFeedback?.let { fb ->
                            Spacer(Modifier.height(8.dp))
                            Text(fb, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        } else {
            // Misconception Checks Tab
            val activeProbe = misconceptions[miscIdx.coerceIn(0, misconceptions.lastIndex)]
            var selectedIdx by remember(activeProbe.id) { mutableStateOf<Int?>(null) }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp), spacing = 6) {
                        misconceptions.forEachIndexed { idx, m ->
                            SquareNumberTile(
                                label = "${idx + 1}",
                                selected = idx == miscIdx,
                                onClick = { miscIdx = idx },
                                testTag = "misconception_jump_${m.id}"
                            )
                        }
                    }
                }
                item {
                    ForgeCard(highlighted = true) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.ErrorOutline, null, tint = SemanticWarning)
                            Text(
                                trFmt(lang, "Misconception Trap {0}/{1}", "Trappola Concettuale {0}/{1}", miscIdx + 1, misconceptions.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = SemanticWarning
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(activeProbe.claimTitle.get(lang), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                activeProbe.statementClaim.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activeProbe.options.forEachIndexed { idx, opt ->
                            val picked = selectedIdx == idx
                            val answered = selectedIdx != null
                            val isRight = idx == activeProbe.correctIndex
                            val border = when {
                                answered && isRight -> SemanticSuccess
                                picked && !isRight -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                onClick = { if (selectedIdx == null) selectedIdx = idx },
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    answered && isRight -> SemanticSuccess.copy(alpha = 0.12f)
                                    picked && !isRight -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(if (picked || (answered && isRight)) 1.5.dp else 1.dp, border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("misconception_opt_$idx")
                            ) {
                                Text(opt.get(lang), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                }
                item {
                    AnimatedVisibility(visible = selectedIdx != null, enter = fadeIn() + expandVertically()) {
                        val right = selectedIdx == activeProbe.correctIndex
                        ForgeCard(highlighted = right) {
                            Text(
                                if (right) tr(lang, "Trap Avoided!", "Trappola Evitata!") else tr(lang, "Watch Out — Classic Trap!", "Attenzione — Errore Classico!"),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (right) SemanticSuccess else MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("${tr(lang, "Counterexample", "Controesempio")}: ${activeProbe.counterExample.get(lang)}", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            Text(activeProbe.coreCorrection.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(
                                    onClick = { onOpenLesson(activeProbe.relatedLessonId) },
                                    label = { Text(tr(lang, "Review Lesson", "Rivedi Lezione")) }
                                )
                                activeProbe.linkedLab?.let { lab ->
                                    AssistChip(
                                        onClick = { onOpenLab(lab) },
                                        label = { Text(tr(lang, "Open Lab", "Apri Lab")) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            PrimaryForgeButton(
                                label = tr(lang, "Next Misconception", "Prossima Trappola"),
                                onClick = { miscIdx = (miscIdx + 1) % misconceptions.size },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
