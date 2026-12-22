package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.DerivationCatalog
import com.example.core.data.DiagnosticMissionsEngine
import com.example.core.data.FeynmanCatalog
import com.example.core.data.TensorShapeDrillsCatalog
import com.example.core.data.allExperiments
import com.example.core.data.allFlashcards
import com.example.core.data.allLessons
import com.example.core.data.allModules
import com.example.core.data.allRichExercises
import com.example.core.data.findLesson
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.numpy.allNumPyExercises
import com.example.ui.AppUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeGroupedSection
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeSectionHeader
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.MetricChip
import com.example.ui.components.MotionTokens
import com.example.ui.components.rememberEffectiveReducedMotion
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess

@Composable
fun ProgressScreen(
    state: AppUiState,
    onOpenLesson: (String) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val reducedMotion = rememberEffectiveReducedMotion(state.prefs.reducedMotion)
    val totalExerciseBankSize = allRichExercises().size
    val solvedCount = state.exerciseAttempts.count { it.solved }
    val totalAttempts = state.exerciseAttempts.sumOf { it.attempts }
    val accuracy = if (totalAttempts == 0) 0 else (solvedCount * 100 / state.exerciseAttempts.size.coerceAtLeast(1)).coerceAtMost(100)
    val bookmarkedLessons = state.bookmarkedIds.mapNotNull { findLesson(it) }
    val weakConcepts = state.conceptMastery.filter { it.score < 0.7f }.take(5)

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = UiStrings.navProgress(lang),
            subtitle = UiStrings.lessonsCompletedOf(lang, state.completedLessonIds.size, allLessons.size),
            language = lang,
            onLanguageClick = onLanguageClick
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp + com.example.ui.components.LocalFloatingNavExtraBottom.current),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip(UiStrings.completed(lang), "${state.completedLessonIds.size}/${allLessons.size}", Modifier.weight(1f))
                    MetricChip(UiStrings.exercisesSolved(lang), "$solvedCount/$totalExerciseBankSize", Modifier.weight(1f))
                    MetricChip(UiStrings.quizAccuracy(lang), "$accuracy%", Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip(UiStrings.experimentsDone(lang), "${state.completedExperimentIds.size}/${allExperiments.size}", Modifier.weight(1f))
                    MetricChip(UiStrings.tabFlashcards(lang), "${state.knownFlashcardIds.size}/${allFlashcards.size}", Modifier.weight(1f))
                }
            }

            item {
                val bugTotal = allNumPyExercises.count { it.isBugHunt }
                val bugDone = allNumPyExercises.count { it.isBugHunt && it.id in state.passedNumPyIds }
                val feynSolid = state.feynmanAttempts.count { it.confidenceBand == "SOLID" }
                ForgeSectionHeader(title = tr(lang, "Mastery Systems", "Sistemi di Padronanza"))
                Spacer(Modifier.height(8.dp))
                ForgeCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MasteryBreakdownRow(
                            label = tr(lang, "Guided Derivations", "Derivazioni Guidate"),
                            done = state.completedDerivationIds.size,
                            total = DerivationCatalog.allDerivations.size
                        )
                        MasteryBreakdownRow(
                            label = tr(lang, "NumPy Bug Hunts", "Bug-Hunt NumPy"),
                            done = bugDone,
                            total = bugTotal
                        )
                        MasteryBreakdownRow(
                            label = tr(lang, "Tensor Shape Drills", "Shape dei Tensori"),
                            done = state.solvedShapeDrillIds.size,
                            total = TensorShapeDrillsCatalog.allDrills.size
                        )
                        MasteryBreakdownRow(
                            label = tr(lang, "Explain It Back (Solid)", "Metodo Feynman (Solidi)"),
                            done = feynSolid,
                            total = FeynmanCatalog.allPrompts.size
                        )
                        MasteryBreakdownRow(
                            label = tr(lang, "Diagnostic Missions", "Missioni Diagnostiche"),
                            done = state.completedMissionIds.size,
                            total = DiagnosticMissionsEngine.allMissions.size
                        )
                    }
                }
            }

            if (weakConcepts.isNotEmpty()) {
                item {
                    ForgeSectionHeader(
                        title = tr(lang, "Focus areas to reinforce", "Argomenti da rafforzare"),
                        subtitle = tr(lang, "Concepts with lower recent accuracy", "Concetti con accuratezza recente più bassa")
                    )
                    Spacer(Modifier.height(8.dp))
                    ForgeGroupedSection {
                        weakConcepts.forEachIndexed { idx, m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(m.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(
                                    "${(m.score * 100).toInt()}% · ${m.level}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ClassColorB
                                )
                            }
                            if (idx < weakConcepts.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                ForgeSectionHeader(title = tr(lang, "Progress by stage", "Avanzamento per fase"))
                Spacer(Modifier.height(8.dp))
                ForgeCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        allModules.forEach { mod ->
                            val done = mod.lessons.count { it.id in state.completedLessonIds }
                            val targetFrac = if (mod.lessons.isEmpty()) 0f else done.toFloat() / mod.lessons.size
                            val frac by animateFloatAsState(
                                targetValue = targetFrac,
                                animationSpec = tween(if (reducedMotion) 0 else MotionTokens.EMPHASIZED_MS),
                                label = "prog_${mod.id}"
                            )
                            val complete = done == mod.lessons.size && mod.lessons.isNotEmpty()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        if (complete) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Text(
                                            "${mod.stageNumber}. ${mod.title.get(lang)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "$done/${mod.lessons.size}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (complete) SemanticSuccess else MaterialTheme.colorScheme.primary
                                    )
                                }
                                ForgeProgressBar(
                                    progress = if (mod.lessons.isEmpty()) 0f else done.toFloat() / mod.lessons.size,
                                    heightDp = 6,
                                    color = if (complete) SemanticSuccess else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                ForgeSectionHeader(title = UiStrings.bookmarksTitle(lang))
                Spacer(Modifier.height(8.dp))
                if (bookmarkedLessons.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Default.Bookmark,
                        title = UiStrings.bookmarksTitle(lang),
                        subtitle = UiStrings.noBookmarks(lang)
                    )
                } else {
                    ForgeGroupedSection {
                        bookmarkedLessons.forEachIndexed { idx, l ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clickable { onOpenLesson(l.id) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(l.title.get(lang), style = MaterialTheme.typography.titleSmall)
                                    Text(l.chapter.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                            if (idx < bookmarkedLessons.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                )
                            }
                        }
                    }
                }
            }

            if (state.notes.isNotEmpty()) {
                item {
                    ForgeSectionHeader(title = UiStrings.personalNotes(lang))
                    Spacer(Modifier.height(8.dp))
                    ForgeGroupedSection {
                        state.notes.forEachIndexed { idx, note ->
                            val l = findLesson(note.lessonId)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clickable { onOpenLesson(note.lessonId) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.NoteAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(l?.title?.get(lang) ?: note.lessonId, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    note.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (idx < state.notes.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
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
private fun MasteryBreakdownRow(label: String, done: Int, total: Int) {
    val safeTotal = total.coerceAtLeast(1)
    val complete = done >= total && total > 0
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(
                "$done/$total",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = if (complete) SemanticSuccess else MaterialTheme.colorScheme.primary
            )
        }
        ForgeProgressBar(
            progress = done.toFloat() / safeTotal.toFloat(),
            heightDp = 6,
            color = if (complete) SemanticSuccess else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
