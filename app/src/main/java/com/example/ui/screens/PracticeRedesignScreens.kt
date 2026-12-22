package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.AdaptiveExerciseEngine
import com.example.core.data.AdaptiveRecommendationReason
import com.example.core.data.Difficulty
import com.example.core.data.ExerciseCategory
import com.example.core.data.ExerciseGrader
import com.example.core.data.LabRoute
import com.example.core.data.RichExercise
import com.example.core.data.RichExerciseFormat
import com.example.core.data.allExperiments
import com.example.core.data.allFlashcards
import com.example.core.data.richFlashcardsCatalog
import com.example.core.data.allGlossaryTerms
import com.example.core.data.DerivationCatalog
import com.example.core.data.DiagnosticMissionsEngine
import com.example.core.data.FeynmanCatalog
import com.example.core.data.TensorShapeDrillsCatalog
import com.example.core.data.allGlossaryTermsExpanded
import com.example.core.data.allRichExercises
import com.example.core.data.findLesson
import com.example.core.data.parseStoredGeneratedExercise
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.numpy.allNumPyExercises
import com.example.ui.AppUiState
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Today
import com.example.ui.components.CodeBlock
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeGroupedSection
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeSectionHeader
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.MetricChip
import com.example.ui.components.MotionTokens
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.RichMathText
import com.example.ui.components.SelectablePill
import com.example.ui.components.rememberEffectiveReducedMotion
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning

sealed interface PracticeRoute {
    data object Home : PracticeRoute
    data class Browser(val initialCategory: ExerciseCategory? = null, val lessonId: String? = null, val mistakesOnly: Boolean = false) : PracticeRoute
    data class ExerciseDetail(val exerciseId: String) : PracticeRoute
    data class FocusedSession(val title: String, val exerciseIds: List<String>) : PracticeRoute
    data class SessionSummary(val title: String, val total: Int, val correct: Int, val missedIds: List<String>) : PracticeRoute
    data object Flashcards : PracticeRoute
    data object Glossary : PracticeRoute
    data object Experiments : PracticeRoute
}

@Composable
fun PracticeHubScreen(
    state: AppUiState,
    initialLessonId: String? = null,
    onRecordExercise: (String, Boolean, String?, String?, String, Int, String) -> Unit,
    onToggleExerciseBookmark: (String) -> Unit,
    onFlashcardKnown: (String, Boolean) -> Unit,
    onExperimentCompleted: (String, Boolean) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onOpenAIStudio: (Int) -> Unit,
    onOpenNumPyLab: () -> Unit = {},
    onOpenDailyReview: () -> Unit = {},
    onOpenDerivations: () -> Unit = {},
    onOpenBugHunts: () -> Unit = {},
    onOpenShapeDrills: () -> Unit = {},
    onOpenFeynman: () -> Unit = {},
    onOpenMissions: () -> Unit = {},
    onOpenFlashcards: () -> Unit = {},
    onOpenGlossary: () -> Unit = {},
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val generatedExercises = remember(state.generatedExercises, lang) {
        state.generatedExercises.mapNotNull { e ->
            parseStoredGeneratedExercise(e.exerciseId, e.payloadJson, e.subject, lang)
        }
    }
    val bank = remember(generatedExercises) { allRichExercises(generatedExercises) }

    var route by remember(initialLessonId) {
        mutableStateOf<PracticeRoute>(
            if (initialLessonId != null) PracticeRoute.Browser(lessonId = initialLessonId)
            else PracticeRoute.Home
        )
    }

    BackHandler(enabled = route != PracticeRoute.Home) {
        route = when (route) {
            is PracticeRoute.ExerciseDetail -> PracticeRoute.Browser()
            is PracticeRoute.FocusedSession -> PracticeRoute.Home
            is PracticeRoute.SessionSummary -> PracticeRoute.Home
            else -> PracticeRoute.Home
        }
    }

    when (val r = route) {
        PracticeRoute.Home -> {
            val solvedCount = state.exerciseAttempts.count { it.solved }
            val mistakesCount = state.exerciseAttempts.count { !it.lastCorrect && it.attempts > 0 }
            val numpyPassedCount = state.passedNumPyIds.size
            val totalProgress = (solvedCount + numpyPassedCount).toFloat() / (bank.size + allNumPyExercises.size).coerceAtLeast(1)
            val diagnostics = remember(state.conceptMastery, state.attemptLogs) {
                AdaptiveExerciseEngine.computeDiagnostics(state.conceptMastery, state.attemptLogs)
            }
            val adaptivePlan = remember(bank, state.exerciseAttempts, state.attemptLogs, state.conceptMastery, state.prefs.defaultSessionLength, state.prefs.defaultDifficulty) {
                AdaptiveExerciseEngine.buildAdaptiveSession(
                    bank = bank,
                    attempts = state.exerciseAttempts,
                    logs = state.attemptLogs,
                    mastery = state.conceptMastery,
                    targetCount = state.prefs.defaultSessionLength,
                    defaultDifficulty = state.prefs.defaultDifficulty
                )
            }
            val weakCount = diagnostics.count { it.score < 0.65f }
            val aiExercisesCount = generatedExercises.size

            Column(Modifier.fillMaxSize()) {
                ForgeTopBar(
                    title = UiStrings.navPractice(lang),
                    language = lang,
                    onLanguageClick = onLanguageClick
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 88.dp + com.example.ui.components.LocalFloatingNavExtraBottom.current),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${tr(lang, "Solved", "Risolti")} $solvedCount/${bank.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        "${tr(lang, "NumPy", "NumPy")} $numpyPassedCount/${allNumPyExercises.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        "${tr(lang, "Mistakes", "Errori")} $mistakesCount",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (mistakesCount > 0) ClassColorB else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                ForgeProgressBar(
                                    progress = totalProgress,
                                    heightDp = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Adaptive Session Hero Card
                    item {
                        val focusSummary = when {
                            mistakesCount > 0 -> trFmt(lang, "Prioritizes {0} recent mistake(s) + diverse review", "Priorità a {0} errore/i recente/i + ripasso", mistakesCount)
                            weakCount > 0 -> trFmt(lang, "Targets {0} weak concept(s) at your right difficulty", "Mira a {0} concetto/i debole/i", weakCount)
                            else -> trFmt(lang, "Balanced {0}-problem mix tailored to your progress", "Mix bilanciato di {0} esercizi", adaptivePlan.size)
                        }
                        val reasonCounts = adaptivePlan.groupingBy { it.reason }.eachCount()
                        ForgeCard(highlighted = true, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                                ) {
                                    Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        tr(lang, "Adaptive Practice Session", "Sessione Adattiva"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        focusSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (reasonCounts.isNotEmpty()) {
                                Spacer(Modifier.height(2.dp))
                                HorizontalOptionRow(contentPadding = PaddingValues(0.dp), spacing = 6) {
                                    reasonCounts.forEach { (reason, count) ->
                                        val (lbl, chipColor) = when (reason) {
                                            AdaptiveRecommendationReason.RECENT_MISTAKE ->
                                                trFmt(lang, "{0} retry", "{0} riprova", count) to ClassColorB
                                            AdaptiveRecommendationReason.WEAK_CONCEPT ->
                                                trFmt(lang, "{0} weak", "{0} deboli", count) to SemanticWarning
                                            AdaptiveRecommendationReason.DIFFICULTY_STEP_UP ->
                                                trFmt(lang, "{0} step-up", "{0} sfida", count) to MaterialTheme.colorScheme.tertiary
                                            AdaptiveRecommendationReason.UNSEEN_CORE ->
                                                trFmt(lang, "{0} new", "{0} nuovi", count) to MaterialTheme.colorScheme.primary
                                            AdaptiveRecommendationReason.MASTERY_CHECK ->
                                                trFmt(lang, "{0} check", "{0} verifica", count) to SemanticSuccess
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = chipColor.copy(alpha = 0.11f),
                                            border = BorderStroke(1.dp, chipColor.copy(alpha = 0.28f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(chipColor)
                                                )
                                                Text(
                                                    lbl,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = chipColor,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            PrimaryForgeButton(
                                label = tr(lang, "Start Adaptive Session", "Inizia Sessione Adattiva"),
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = {
                                    val pool = adaptivePlan.map { it.exercise.id }
                                    route = PracticeRoute.FocusedSession(tr(lang, "Adaptive Session", "Sessione Adattiva"), pool)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "practice_start_session"
                            )
                        }
                    }

                    // Diagnostics preview if user has attempted topics
                    if (diagnostics.isNotEmpty()) {
                        item {
                            ForgeSectionHeader(title = tr(lang, "Focus Areas", "Aree di Focus"))
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                diagnostics.take(3).forEach { diag ->
                                    ForgeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(diag.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                            Text(
                                                "${(diag.score * 100).toInt()}% · ${diag.recommendedDifficulty.label.get(lang)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (diag.score < 0.65f) ClassColorB else SemanticSuccess
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        ForgeProgressBar(
                                            progress = diag.score,
                                            modifier = Modifier.fillMaxWidth().height(5.dp),
                                            color = if (diag.score < 0.65f) ClassColorB else SemanticSuccess
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ForgeSectionHeader(title = tr(lang, "Coding & Exercise Banks", "Coding ed Esercizi"))
                        Spacer(Modifier.height(4.dp))
                        ForgeGroupedSection {
                            PracticeMenuRow(
                                icon = Icons.Default.Code,
                                title = tr(lang, "NumPy Coding Lab", "Laboratorio NumPy"),
                                subtitle = trFmt(lang, "{0} executable Python/NumPy-subset exercises · {1} passed", "{0} esercizi eseguibili · {1} superati", allNumPyExercises.size, numpyPassedCount),
                                onClick = onOpenNumPyLab,
                                testTag = "practice_open_numpy_lab"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            PracticeMenuRow(
                                icon = Icons.Default.Quiz,
                                title = tr(lang, "Browse Exercise Bank", "Sfoglia Esercizi"),
                                subtitle = trFmt(lang, "{0} exercises ({1} AI-generated)", "{0} esercizi ({1} IA)", bank.size, aiExercisesCount),
                                onClick = { route = PracticeRoute.Browser() },
                                testTag = "practice_browse_bank"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            PracticeMenuRow(
                                icon = Icons.Default.ErrorOutline,
                                title = tr(lang, "Review Mistakes", "Ripassa gli Errori"),
                                subtitle = if (mistakesCount == 0) tr(lang, "No missed exercises yet!", "Nessun errore da ripassare!")
                                else trFmt(lang, "{0} exercises ready to retry", "{0} esercizi da riprovare", mistakesCount),
                                onClick = { route = PracticeRoute.Browser(mistakesOnly = true) },
                                testTag = "practice_review_mistakes"
                            )
                        }
                    }

                    item {
                        val bugHunts = remember { allNumPyExercises.filter { it.isBugHunt } }
                        val bugSolved = bugHunts.count { it.id in state.passedNumPyIds }
                        val feynSolid = state.feynmanAttempts.count { it.confidenceBand == "SOLID" }
                        ForgeSectionHeader(title = tr(lang, "Mastery Systems", "Sistemi di Padronanza"))
                        Spacer(Modifier.height(8.dp))
                        ForgeGroupedSection {
                            PracticeMenuRow(
                                icon = Icons.Default.Today,
                                title = tr(lang, "Daily Review Queue", "Coda di Ripasso Giornaliera"),
                                subtitle = tr(lang, "Flashcards, 3/7/21d memory checks & targeted drills", "Flashcard, verifiche 3/7/21g ed esercizi mirati"),
                                onClick = onOpenDailyReview,
                                testTag = "practice_open_daily_review"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            PracticeMenuRow(
                                icon = Icons.Default.Functions,
                                title = tr(lang, "Step-by-Step Derivations", "Derivazioni Guidate"),
                                subtitle = trFmt(lang, "{0}/{1} proofs mastered", "{0}/{1} derivazioni completate", state.completedDerivationIds.size, DerivationCatalog.allDerivations.size),
                                onClick = onOpenDerivations,
                                testTag = "practice_open_derivations"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            PracticeMenuRow(
                                icon = Icons.Default.BugReport,
                                title = tr(lang, "NumPy Bug-Hunt Debugging", "Debug Bug-Hunt NumPy"),
                                subtitle = trFmt(lang, "{0}/{1} silent bugs fixed", "{0}/{1} bug risolti", bugSolved, bugHunts.size),
                                onClick = onOpenBugHunts,
                                testTag = "practice_open_bughunts"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            PracticeMenuRow(
                                icon = Icons.Default.GridView,
                                title = tr(lang, "Tensor Shape Drills", "Esercizi Shape Tensori"),
                                subtitle = trFmt(lang, "{0}/{1} shape & parameter drills solved", "{0}/{1} esercizi risolti", state.solvedShapeDrillIds.size, TensorShapeDrillsCatalog.allDrills.size),
                                onClick = onOpenShapeDrills,
                                testTag = "practice_open_shape_drills"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            PracticeMenuRow(
                                icon = Icons.Default.Psychology,
                                title = tr(lang, "Explain It Back & Traps", "Metodo Feynman e Trappole"),
                                subtitle = trFmt(lang, "{0}/{1} solid · {2} misconception checks", "{0}/{1} solidi · {2} trappole concettuali", feynSolid, FeynmanCatalog.allPrompts.size, FeynmanCatalog.allMisconceptions.size),
                                onClick = onOpenFeynman,
                                testTag = "practice_open_feynman"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            PracticeMenuRow(
                                icon = Icons.Default.MedicalServices,
                                title = tr(lang, "ML Diagnostic Missions", "Missioni Diagnostiche ML"),
                                subtitle = trFmt(lang, "{0}/{1} failure cases diagnosed", "{0}/{1} casi diagnostici risolti", state.completedMissionIds.size, DiagnosticMissionsEngine.allMissions.size),
                                onClick = onOpenMissions,
                                testTag = "practice_open_missions"
                            )
                        }
                    }

                    item {
                        ForgeSectionHeader(title = tr(lang, "Study Tools", "Strumenti di Studio"))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MiniToolTile(
                                Icons.Default.Style,
                                "${UiStrings.tabFlashcards(lang)} (${richFlashcardsCatalog.size + state.customFlashcards.size})",
                                onOpenFlashcards,
                                Modifier.weight(1f).testTag("practice_open_flashcards")
                            )
                            MiniToolTile(
                                Icons.Default.MenuBook,
                                "${UiStrings.tabGlossary(lang)} (${allGlossaryTermsExpanded.size})",
                                onOpenGlossary,
                                Modifier.weight(1f).testTag("practice_open_glossary")
                            )
                            MiniToolTile(
                                Icons.Default.Science,
                                UiStrings.tabExperiments(lang),
                                { route = PracticeRoute.Experiments },
                                Modifier.weight(1f).testTag("practice_open_experiments")
                            )
                        }
                    }

                    item {
                        ForgeSectionHeader(title = tr(lang, "Create with AI", "Crea con l'IA"))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedForgeButton(
                                label = tr(lang, "Generate Exercises", "Genera Esercizi"),
                                icon = Icons.Default.AutoAwesome,
                                onClick = { onOpenAIStudio(2) },
                                modifier = Modifier.weight(1f).testTag("practice_open_ai_studio")
                            )
                            OutlinedForgeButton(
                                label = tr(lang, "Generate Flashcards", "Genera Flashcard"),
                                icon = Icons.Default.Style,
                                onClick = { onOpenAIStudio(3) },
                                modifier = Modifier.weight(1f).testTag("practice_open_ai_flashcards")
                            )
                        }
                    }
                }
            }
        }

        is PracticeRoute.Browser -> {
            var category by remember(r.initialCategory) { mutableStateOf(r.initialCategory) }
            var diff by remember { mutableStateOf<Difficulty?>(null) }
            var onlyMistakes by remember(r.mistakesOnly) { mutableStateOf(r.mistakesOnly) }
            var onlySaved by remember { mutableStateOf(false) }
            var onlyAi by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }

            val filtered = remember(bank, category, diff, onlyMistakes, onlySaved, onlyAi, query, r.lessonId, state.exerciseAttempts, state.bookmarkedExerciseIds, lang) {
                val q = query.trim().lowercase()
                bank.filter { ex ->
                    (r.lessonId == null || ex.lessonId == r.lessonId) &&
                        (category == null || ex.category == category) &&
                        (diff == null || ex.difficulty == diff) &&
                        (!onlyMistakes || state.exerciseAttempts.any { it.exerciseId == ex.id && !it.lastCorrect && it.attempts > 0 }) &&
                        (!onlySaved || ex.id in state.bookmarkedExerciseIds) &&
                        (!onlyAi || ex.isAiGenerated) &&
                        (q.isEmpty() || ex.title.get(lang).lowercase().contains(q) || ex.prompt.get(lang).lowercase().contains(q) || ex.subject.get(lang).lowercase().contains(q))
                }
            }

            Column(Modifier.fillMaxSize()) {
                ForgeTopBar(
                    title = r.lessonId?.let { findLesson(it)?.title?.get(lang) }
                        ?: if (onlyMistakes) tr(lang, "Mistake Review", "Ripasso Errori")
                        else tr(lang, "Exercise Bank", "Archivio Esercizi"),
                    subtitle = "${filtered.size} ${tr(lang, "exercises", "esercizi")}",
                    onBack = { route = PracticeRoute.Home },
                    language = lang,
                    onLanguageClick = onLanguageClick
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(UiStrings.search(lang)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                )
                HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                    SelectablePill(UiStrings.all(lang), category == null && !onlySaved && !onlyAi, { category = null; onlySaved = false; onlyAi = false })
                    ExerciseCategory.entries.forEach { c ->
                        SelectablePill(c.label.get(lang), category == c, { category = if (category == c) null else c })
                    }
                    SelectablePill(tr(lang, "Saved", "Salvati"), onlySaved, { onlySaved = !onlySaved })
                    SelectablePill(tr(lang, "AI-Gen", "IA"), onlyAi, { onlyAi = !onlyAi })
                }
                HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                    SelectablePill(UiStrings.all(lang), diff == null, { diff = null })
                    Difficulty.entries.forEach { d ->
                        SelectablePill(d.label.get(lang), diff == d, { diff = if (diff == d) null else d })
                    }
                }

                if (filtered.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Default.Quiz,
                        title = UiStrings.noResults(lang),
                        subtitle = tr(lang, "Adjust filters or generate new exercises in AI Studio.", "Cambia i filtri o genera nuovi esercizi nello Studio IA."),
                        actionLabel = UiStrings.reset(lang),
                        onAction = { category = null; diff = null; onlyMistakes = false; onlySaved = false; onlyAi = false; query = "" }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().imePadding(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp + com.example.ui.components.LocalFloatingNavExtraBottom.current),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { ex ->
                            val solved = state.exerciseAttempts.any { it.exerciseId == ex.id && it.solved }
                            val missed = state.exerciseAttempts.any { it.exerciseId == ex.id && !it.lastCorrect && it.attempts > 0 }
                            ForgeCard(
                                highlighted = solved,
                                contentPadding = PaddingValues(14.dp),
                                onClick = { route = PracticeRoute.ExerciseDetail(ex.id) }
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${ex.category.label.get(lang)} · ${ex.difficulty.label.get(lang)}" + if (ex.isAiGenerated) " · AI" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (solved) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(18.dp))
                                        else if (missed) Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ClassColorB, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(ex.title.get(lang), style = MaterialTheme.typography.titleSmall)
                                Text(ex.prompt.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }

        is PracticeRoute.ExerciseDetail -> {
            val ex = bank.firstOrNull { it.id == r.exerciseId }
            if (ex == null) {
                route = PracticeRoute.Browser()
                return
            }
            SingleExerciseWorkspace(
                exercise = ex,
                state = state,
                title = ex.title.get(lang),
                subtitle = "${ex.subject.get(lang)} · ${ex.difficulty.label.get(lang)}",
                onBack = { route = PracticeRoute.Browser() },
                onSubmit = { ok, hints, preview ->
                    onRecordExercise(ex.id, ok, ex.lessonId ?: ex.subject.en, ex.subject.get(lang), ex.difficulty.name, hints, preview)
                },
                onToggleBookmark = { onToggleExerciseBookmark(ex.id) },
                onAskTutor = onAskTutor,
                onLanguageClick = onLanguageClick
            )
        }

        is PracticeRoute.FocusedSession -> {
            val sessionList = remember(r.exerciseIds, bank) { r.exerciseIds.mapNotNull { id -> bank.firstOrNull { it.id == id } } }
            var idx by remember(r.exerciseIds) { mutableIntStateOf(0) }
            var results by remember(r.exerciseIds) { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
            val current = sessionList.getOrNull(idx)
            if (current == null) {
                route = PracticeRoute.Home
                return
            }
            val reducedMotion = rememberEffectiveReducedMotion(state.prefs.reducedMotion)
            val sessionProgress by animateFloatAsState(
                targetValue = (idx + 1).toFloat() / sessionList.size.coerceAtLeast(1),
                animationSpec = tween(if (reducedMotion) 0 else MotionTokens.STANDARD_MS),
                label = "session_progress"
            )
            Column(Modifier.fillMaxSize()) {
                ForgeProgressBar(
                    progress = sessionProgress,
                    heightDp = 6,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                SingleExerciseWorkspace(
                    exercise = current,
                    state = state,
                    title = "${r.title} (${idx + 1}/${sessionList.size})",
                    subtitle = current.title.get(lang),
                    onBack = { route = PracticeRoute.Home },
                    onSubmit = { ok, hints, preview ->
                        results = results + (current.id to ok)
                        onRecordExercise(current.id, ok, current.lessonId ?: current.subject.en, current.subject.get(lang), current.difficulty.name, hints, preview)
                    },
                    onToggleBookmark = { onToggleExerciseBookmark(current.id) },
                    onAskTutor = onAskTutor,
                    onLanguageClick = onLanguageClick,
                    footer = {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedForgeButton(
                                label = tr(lang, "Previous", "Precedente"),
                                enabled = idx > 0,
                                onClick = { if (idx > 0) idx-- },
                                modifier = Modifier.weight(1f)
                            )
                            PrimaryForgeButton(
                                label = if (idx < sessionList.lastIndex) tr(lang, "Next", "Avanti") else tr(lang, "Finish", "Concludi"),
                                onClick = {
                                    if (idx < sessionList.lastIndex) idx++
                                    else {
                                        val missed = sessionList.filter { results[it.id] != true }.map { it.id }
                                        route = PracticeRoute.SessionSummary(r.title, sessionList.size, results.values.count { it }, missed)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                )
            }
        }

        is PracticeRoute.SessionSummary -> {
            val pct = if (r.total == 0) 0 else (r.correct * 100 / r.total)
            Column(Modifier.fillMaxSize()) {
                ForgeTopBar(title = tr(lang, "Session Complete", "Sessione Completata"), onBack = { route = PracticeRoute.Home }, language = lang, onLanguageClick = onLanguageClick)
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    ForgeCard(highlighted = true) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$pct%", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(trFmt(lang, "{0} of {1} correct", "{0} su {1} corretti", r.correct, r.total), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    if (r.missedIds.isNotEmpty()) {
                        PrimaryForgeButton(
                            label = trFmt(lang, "Retry Missed ({0})", "Riprova Errori ({0})", r.missedIds.size),
                            onClick = { route = PracticeRoute.FocusedSession(tr(lang, "Mistake Retry", "Ripasso Errori"), r.missedIds) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedForgeButton(
                        label = tr(lang, "Back to Practice", "Torna alla Pratica"),
                        onClick = { route = PracticeRoute.Home },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        PracticeRoute.Flashcards -> {
            Column(Modifier.fillMaxSize()) {
                ForgeTopBar(title = UiStrings.tabFlashcards(lang), onBack = { route = PracticeRoute.Home }, language = lang, onLanguageClick = onLanguageClick)
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(allFlashcards, key = { it.id }) { card ->
                        var revealed by remember(card.id) { mutableStateOf(false) }
                        val known = card.id in state.knownFlashcardIds
                        ForgeCard(highlighted = known, onClick = { revealed = !revealed }) {
                            Text(card.category.get(lang), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                            Text(card.front.get(lang), style = MaterialTheme.typography.titleMedium)
                            if (!revealed) {
                                Spacer(Modifier.height(8.dp))
                                Text(UiStrings.tapToReveal(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Spacer(Modifier.height(8.dp))
                                Text(card.back.get(lang), style = MaterialTheme.typography.bodyMedium)
                                card.formula?.let { Spacer(Modifier.height(8.dp)); FormulaBlock(it) }
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedForgeButton(UiStrings.reviewAgain(lang), { onFlashcardKnown(card.id, false) }, Modifier.weight(1f))
                                    PrimaryForgeButton(UiStrings.knewIt(lang), { onFlashcardKnown(card.id, true) }, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        PracticeRoute.Glossary -> {
            var q by remember { mutableStateOf("") }
            val filteredTerms = remember(q, lang) {
                val query = q.trim().lowercase()
                allGlossaryTerms.filter { query.isEmpty() || it.term.get(lang).lowercase().contains(query) || it.shortDef.get(lang).lowercase().contains(query) }
            }
            Column(Modifier.fillMaxSize()) {
                ForgeTopBar(title = UiStrings.tabGlossary(lang), onBack = { route = PracticeRoute.Home }, language = lang, onLanguageClick = onLanguageClick)
                OutlinedTextField(
                    value = q,
                    onValueChange = { q = it },
                    placeholder = { Text(UiStrings.search(lang)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize().imePadding(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp + com.example.ui.components.LocalFloatingNavExtraBottom.current),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTerms, key = { it.id }) { t ->
                        ForgeCard(contentPadding = PaddingValues(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(t.term.get(lang), style = MaterialTheme.typography.titleSmall)
                                Text(t.category.get(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(t.shortDef.get(lang), style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(t.simpleExample.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            t.formula?.let { Spacer(Modifier.height(6.dp)); FormulaBlock(it) }
                            Spacer(Modifier.height(8.dp))
                            OutlinedForgeButton(
                                label = tr(lang, "Ask AI about term", "Chiedi all'IA"),
                                icon = Icons.Default.AutoAwesome,
                                onClick = {
                                    onAskTutor(
                                        ActiveScreenContext.GlossaryContext(
                                            term = t.term.get(lang),
                                            definition = t.shortDef.get(lang),
                                            formula = t.formula
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        PracticeRoute.Experiments -> {
            Column(Modifier.fillMaxSize()) {
                ForgeTopBar(title = UiStrings.tabExperiments(lang), onBack = { route = PracticeRoute.Home }, language = lang, onLanguageClick = onLanguageClick)
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(allExperiments, key = { it.id }) { exp ->
                        val done = exp.id in state.completedExperimentIds
                        ForgeCard(highlighted = done) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${exp.subject.get(lang)} · ${exp.difficulty.label.get(lang)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                if (done) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(exp.title.get(lang), style = MaterialTheme.typography.titleMedium)
                            Text(exp.objective.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            exp.instructions.forEachIndexed { i, ins -> Text("${i + 1}. ${ins.get(lang)}", style = MaterialTheme.typography.bodySmall) }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrimaryForgeButton(
                                    label = UiStrings.openLab(lang),
                                    onClick = { onOpenLab(exp.lab) },
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.Science
                                )
                                OutlinedForgeButton(if (done) UiStrings.completed(lang) else tr(lang, "Mark done", "Completato"), { onExperimentCompleted(exp.id, !done) }, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SingleExerciseWorkspace(
    exercise: RichExercise,
    state: AppUiState,
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    onSubmit: (Boolean, Int, String) -> Unit,
    onToggleBookmark: () -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit,
    footer: (@Composable () -> Unit)? = null
) {
    val lang = state.prefs.language
    val reducedMotion = rememberEffectiveReducedMotion(state.prefs.reducedMotion)
    val isBookmarked = exercise.id in state.bookmarkedExerciseIds
    val prevAttempts = state.exerciseAttempts.firstOrNull { it.exerciseId == exercise.id }?.attempts ?: 0
    var selectedOpt by remember(exercise.id) { mutableStateOf<Int?>(null) }
    var textAnswer by remember(exercise.id) { mutableStateOf("") }
    var m00 by remember(exercise.id) { mutableStateOf("") }
    var m01 by remember(exercise.id) { mutableStateOf("") }
    var m10 by remember(exercise.id) { mutableStateOf("") }
    var m11 by remember(exercise.id) { mutableStateOf("") }
    var submitted by remember(exercise.id) { mutableStateOf(false) }
    var correct by remember(exercise.id) { mutableStateOf(false) }
    var hintsShown by remember(exercise.id) { mutableIntStateOf(0) }
    var showSolution by remember(exercise.id) { mutableStateOf(state.prefs.showWorkedSolutionsAuto) }

    Column(Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = title,
            subtitle = subtitle,
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick,
            actions = {
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = UiStrings.bookmark(lang),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        )
        LazyColumn(
            modifier = Modifier.weight(1f).imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ForgeCard {
                    Text(
                        "${exercise.category.label.get(lang)} · ${exercise.difficulty.label.get(lang)}" +
                            if (exercise.isAiGenerated) tr(lang, " · AI-Generated", " · Generato da IA") else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    RichMathText(exercise.prompt.get(lang), style = MaterialTheme.typography.titleMedium)
                    exercise.formula?.let {
                        Spacer(Modifier.height(10.dp))
                        FormulaBlock(it)
                    }
                }
            }

            if (exercise.format == RichExerciseFormat.NUMPY_WORKBOOK) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            tr(
                                lang,
                                "Workbook exercise: Python/NumPy code is NOT executed inside ML Forge. Run it on your computer and enter the predicted output below.",
                                "Esercizio workbook: il codice Python/NumPy NON viene eseguito nell'app. Eseguilo sul tuo computer e inserisci l'output previsto qui sotto."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                exercise.starterCode?.let { code ->
                    item { CodeBlock(code) }
                }
            }

            item {
                ForgeCard(highlighted = submitted && correct) {
                    when (exercise.format) {
                        RichExerciseFormat.MULTIPLE_CHOICE -> {
                            exercise.options.forEachIndexed { idx, opt ->
                                val chosen = selectedOpt == idx
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedOpt = idx; submitted = false },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (chosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = BorderStroke(if (chosen) 1.5.dp else 1.dp, if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(opt.get(lang), modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        RichExerciseFormat.NUMERIC -> {
                            OutlinedTextField(
                                value = textAnswer,
                                onValueChange = { textAnswer = it; submitted = false },
                                label = { Text(trFmt(lang, "Numeric answer (tolerance ±{0})", "Risposta numerica (tolleranza ±{0})", exercise.tolerance)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("exercise_numeric_input")
                            )
                        }
                        RichExerciseFormat.MATRIX_2X2 -> {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(m00, { m00 = it; submitted = false }, label = { Text("C₁₁") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(m01, { m01 = it; submitted = false }, label = { Text("C₁₂") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(m10, { m10 = it; submitted = false }, label = { Text("C₂₁") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(m11, { m11 = it; submitted = false }, label = { Text("C₂₂") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                        }
                        RichExerciseFormat.NUMPY_WORKBOOK -> {
                            OutlinedTextField(
                                value = textAnswer,
                                onValueChange = { textAnswer = it; submitted = false },
                                label = { Text(tr(lang, "Predicted output", "Output previsto")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    val ready = when (exercise.format) {
                        RichExerciseFormat.MULTIPLE_CHOICE -> selectedOpt != null
                        RichExerciseFormat.NUMERIC, RichExerciseFormat.NUMPY_WORKBOOK -> textAnswer.isNotBlank()
                        RichExerciseFormat.MATRIX_2X2 -> m00.isNotBlank() && m01.isNotBlank() && m10.isNotBlank() && m11.isNotBlank()
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (exercise.hints.isNotEmpty() && hintsShown < exercise.hints.size && state.prefs.enableHints) {
                            OutlinedForgeButton(
                                label = trFmt(lang, "Hint {0}/{1}", "Aiuto {0}/{1}", hintsShown + 1, exercise.hints.size),
                                onClick = { hintsShown++ },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        PrimaryForgeButton(
                            label = UiStrings.submitAnswer(lang),
                            enabled = ready,
                            onClick = {
                                val ok = when (exercise.format) {
                                    RichExerciseFormat.MULTIPLE_CHOICE -> selectedOpt == exercise.correctIndex
                                    RichExerciseFormat.NUMERIC -> ExerciseGrader.gradeNumeric(textAnswer, exercise.numericAnswer ?: 0.0, exercise.tolerance)
                                    RichExerciseFormat.MATRIX_2X2 -> ExerciseGrader.gradeMatrix2x2(listOf(m00, m01, m10, m11), exercise.matrixAnswer ?: emptyList())
                                    RichExerciseFormat.NUMPY_WORKBOOK -> ExerciseGrader.gradeOutputPrediction(textAnswer, exercise.expectedOutput.orEmpty())
                                }
                                correct = ok
                                submitted = true
                                val preview = when (exercise.format) {
                                    RichExerciseFormat.MULTIPLE_CHOICE -> selectedOpt?.let { exercise.options.getOrNull(it)?.get(lang) }.orEmpty()
                                    RichExerciseFormat.MATRIX_2X2 -> "[$m00,$m01;$m10,$m11]"
                                    else -> textAnswer
                                }.take(80)
                                onSubmit(ok, hintsShown, preview)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "exercise_submit_button"
                        )
                    }
                }
            }

            if (hintsShown > 0) {
                item {
                    ForgeCard {
                        Text(tr(lang, "Hints", "Suggerimenti"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        exercise.hints.take(hintsShown).forEachIndexed { i, h ->
                            Text("${i + 1}. ${h.get(lang)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = submitted || showSolution,
                    enter = if (reducedMotion) fadeIn(tween(0)) else (fadeIn(tween(MotionTokens.STANDARD_MS)) + expandVertically(tween(MotionTokens.STANDARD_MS))),
                    exit = fadeOut(tween(if (reducedMotion) 0 else MotionTokens.QUICK_MS)) + shrinkVertically(tween(if (reducedMotion) 0 else MotionTokens.QUICK_MS))
                ) {
                    ForgeCard(highlighted = submitted && correct) {
                        if (submitted) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    if (correct) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (correct) SemanticSuccess else ClassColorB,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    if (correct) UiStrings.correct(lang) else UiStrings.notQuite(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (correct) SemanticSuccess else ClassColorB
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        RichMathText(exercise.explanation.get(lang), style = MaterialTheme.typography.bodyMedium)
                        exercise.expectedOutput?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(trFmt(lang, "Expected output: {0}", "Output atteso: {0}", it), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        exercise.solutionCode?.let {
                            Spacer(Modifier.height(8.dp))
                            CodeBlock(it)
                        }
                        if (exercise.commonMistake.get(lang).isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(trFmt(lang, "Common mistake: {0}", "Errore comune: {0}", exercise.commonMistake.get(lang)), style = MaterialTheme.typography.bodySmall, color = ClassColorB)
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedForgeButton(
                        label = if (showSolution) tr(lang, "Hide solution", "Nascondi soluzione") else tr(lang, "Reveal solution", "Mostra soluzione"),
                        onClick = { showSolution = !showSolution },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedForgeButton(
                        label = tr(lang, "Ask AI Tutor", "Chiedi al Tutor"),
                        icon = Icons.Default.AutoAwesome,
                        onClick = {
                            val ansSummary = when (exercise.format) {
                                RichExerciseFormat.MULTIPLE_CHOICE -> selectedOpt?.let { exercise.options.getOrNull(it)?.get(lang) }.orEmpty()
                                RichExerciseFormat.MATRIX_2X2 -> "[$m00, $m01; $m10, $m11]"
                                else -> textAnswer
                            }
                            onAskTutor(
                                ActiveScreenContext.ExerciseContext(
                                    exerciseId = exercise.id,
                                    title = exercise.title.get(lang),
                                    question = exercise.prompt.get(lang),
                                    userAnswer = ansSummary,
                                    lastCorrect = if (submitted) correct else null,
                                    hintsShown = hintsShown,
                                    isCodingWorkbook = exercise.format == RichExerciseFormat.NUMPY_WORKBOOK,
                                    difficulty = exercise.difficulty.label.get(lang),
                                    objective = exercise.subject.get(lang),
                                    previousAttempts = prevAttempts
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        footer?.invoke()
    }
}

@Composable
private fun PracticeMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        ) {
            Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun MiniToolTile(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = 72.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}
