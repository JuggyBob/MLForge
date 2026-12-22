package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.DailyReviewAvailability
import com.example.core.data.DailyReviewPlan
import com.example.core.data.LabRoute
import com.example.core.data.allLessons
import com.example.core.data.findLesson
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeGroupedSection
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeSectionHeader
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.MotionTokens
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.rememberEffectiveReducedMotion
import com.example.ui.theme.SemanticSuccess
import kotlin.math.exp
import kotlin.math.sin

@Composable
fun HomeScreen(
    state: AppUiState,
    dailyReviewPlan: DailyReviewPlan,
    onOpenLesson: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onNavigateLearn: () -> Unit,
    onNavigateLabs: () -> Unit,
    onOpenDailyReview: () -> Unit,
    onOpenDerivations: () -> Unit,
    onOpenBugHunts: () -> Unit,
    onOpenShapeDrills: () -> Unit,
    onOpenFeynman: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenSettings: () -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val reducedMotion = rememberEffectiveReducedMotion(state.prefs.reducedMotion)
    val doneCount = state.completedLessonIds.size
    val totalCount = allLessons.size
    val targetFrac = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount
    val progressFrac by animateFloatAsState(
        targetValue = targetFrac,
        animationSpec = tween(if (reducedMotion) 0 else MotionTokens.EMPHASIZED_MS),
        label = "home_progress"
    )

    val continueLesson = state.recentLessonIds.firstOrNull()?.let { findLesson(it) }
        ?: allLessons.firstOrNull { it.id !in state.completedLessonIds }
        ?: allLessons.first()

    val recentLessons = state.recentLessonIds.mapNotNull { findLesson(it) }.take(4)

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = "ML Forge",
            subtitle = UiStrings.offlineBadge(lang),
            language = lang,
            onLanguageClick = onLanguageClick,
            actions = {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button")
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = UiStrings.navSettings(lang),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 88.dp + com.example.ui.components.LocalFloatingNavExtraBottom.current),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Subtle, refined mathematical hero card with live Canvas wave responding to theme & accent
            item {
                val accent = MaterialTheme.colorScheme.primary
                val gridLine = MaterialTheme.colorScheme.outlineVariant
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().heightIn(min = 132.dp)) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val step = 36f
                            var x = size.width * 0.48f
                            while (x < size.width) {
                                drawLine(gridLine.copy(alpha = 0.45f), Offset(x, 0f), Offset(x, size.height), 1f)
                                x += step
                            }
                            var y = step
                            while (y < size.height) {
                                drawLine(gridLine.copy(alpha = 0.45f), Offset(size.width * 0.48f, y), Offset(size.width, y), 1f)
                                y += step
                            }
                            val path = Path()
                            val startX = size.width * 0.45f
                            for (i in 0..80) {
                                val t = i / 80f
                                val px = startX + (size.width - startX) * t
                                val sig = 1f / (1f + exp(-(t * 8f - 4f)))
                                val py = size.height * (0.82f - sig * 0.62f)
                                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                            }
                            drawPath(path, accent, style = Stroke(width = 5f, cap = StrokeCap.Round))

                            val wave = Path()
                            for (i in 0..80) {
                                val t = i / 80f
                                val px = startX + (size.width - startX) * t
                                val py = size.height * (0.52f + 0.16f * sin(t * 7f).toFloat())
                                if (i == 0) wave.moveTo(px, py) else wave.lineTo(px, py)
                            }
                            drawPath(wave, accent.copy(alpha = 0.3f), style = Stroke(width = 3f))
                            drawCircle(accent, radius = 8f, center = Offset(startX + (size.width - startX) * 0.5f, size.height * 0.51f))
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.82f)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                UiStrings.homeWelcomeTitle(lang),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                UiStrings.homeWelcomeSub(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Continue Learning (Primary next action)
            item {
                ForgeCard(highlighted = true, onClick = { onOpenLesson(continueLesson.id) }) {
                    Text(
                        text = if (state.recentLessonIds.isEmpty()) UiStrings.recommendedNext(lang) else UiStrings.continueLearning(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = continueLesson.title.get(lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = continueLesson.summary.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${continueLesson.difficulty.label.get(lang)} · ${continueLesson.durationMinutes} min",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PrimaryForgeButton(
                            label = if (state.recentLessonIds.isEmpty()) UiStrings.startLearning(lang) else UiStrings.openLesson(lang),
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { onOpenLesson(continueLesson.id) },
                            testTag = "home_continue_button"
                        )
                    }
                }
            }

            // Today's Review Card (Unified Daily Review Engine)
            item {
                val isDone = dailyReviewPlan.availability == DailyReviewAvailability.COMPLETED_TODAY
                val isNew = dailyReviewPlan.availability == DailyReviewAvailability.NO_HISTORY_YET
                val isCaughtUp = dailyReviewPlan.availability == DailyReviewAvailability.ALL_CAUGHT_UP
                ForgeCard(
                    highlighted = dailyReviewPlan.availability == DailyReviewAvailability.DUE_NOW ||
                        dailyReviewPlan.availability == DailyReviewAvailability.IN_PROGRESS,
                    onClick = onOpenDailyReview,
                    modifier = Modifier.testTag("home_daily_review_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr(lang, "Today's Review", "Ripasso di Oggi"),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                when (dailyReviewPlan.availability) {
                                    DailyReviewAvailability.NO_HISTORY_YET -> tr(
                                        lang,
                                        "Complete a lesson or problem to unlock personalized spaced review",
                                        "Completa una lezione o un esercizio per attivare il ripasso"
                                    )
                                    DailyReviewAvailability.COMPLETED_TODAY -> tr(
                                        lang,
                                        "Daily review complete! Come back tomorrow or explore new skills.",
                                        "Ripasso giornaliero completato! Ottimo lavoro oggi."
                                    )
                                    DailyReviewAvailability.ALL_CAUGHT_UP -> tr(
                                        lang,
                                        "All caught up — nothing overdue right now.",
                                        "Sei in pari — nessuna scadenza al momento."
                                    )
                                    DailyReviewAvailability.IN_PROGRESS -> trFmt(
                                        lang,
                                        "{0} of {1} completed · ~{2} min left",
                                        "{0} di {1} completati · ~{2} min rimasti",
                                        dailyReviewPlan.completedIndices.size,
                                        dailyReviewPlan.totalCount,
                                        dailyReviewPlan.estimatedMinutes
                                    )
                                    DailyReviewAvailability.DUE_NOW -> trFmt(
                                        lang,
                                        "{0} items ready · ~{1} min mixed practice",
                                        "{0} elementi pronti · ~{1} min di ripasso misto",
                                        dailyReviewPlan.totalCount,
                                        dailyReviewPlan.estimatedMinutes
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isDone || isCaughtUp) {
                            Icon(Icons.Default.CheckCircle, null, tint = SemanticSuccess, modifier = Modifier.size(26.dp))
                        }
                    }

                    if (dailyReviewPlan.dueBreakdown.isNotEmpty() && !isDone) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp), spacing = 6) {
                            dailyReviewPlan.dueBreakdown.forEach { (type, count) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        "$count× ${type.label.get(lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (!isNew && !isCaughtUp && !isDone) {
                        Spacer(Modifier.height(10.dp))
                        PrimaryForgeButton(
                            label = if (dailyReviewPlan.availability == DailyReviewAvailability.IN_PROGRESS) {
                                tr(lang, "Resume Review", "Riprendi Ripasso")
                            } else {
                                tr(lang, "Start Today's Review", "Inizia Ripasso di Oggi")
                            },
                            icon = Icons.Default.PlayArrow,
                            onClick = onOpenDailyReview,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "home_start_daily_review_btn"
                        )
                    }
                }
            }

            // Compact curriculum progress overview
            item {
                ForgeCard(onClick = onNavigateLearn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(UiStrings.overallProgress(lang), style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${(progressFrac * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    ForgeProgressBar(
                        progress = targetFrac,
                        heightDp = 8,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        UiStrings.lessonsCompletedOf(lang, doneCount, totalCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Mastery Systems horizontal toolkit strip
            item {
                ForgeSectionHeader(
                    title = tr(lang, "Mastery Systems", "Strumenti di Padronanza"),
                    subtitle = tr(lang, "Derivations, Bug Hunts, Autograd & Case Studies", "Derivazioni, Debug, Autograd e Casi ML")
                )
                Spacer(Modifier.height(8.dp))
                HorizontalOptionRow(contentPadding = PaddingValues(0.dp), spacing = 10) {
                    QuickLabTile(Icons.Default.Functions, tr(lang, "Derivations", "Derivazioni"), onOpenDerivations, "home_tile_derivations")
                    QuickLabTile(Icons.Default.BugReport, tr(lang, "Bug Hunts", "Bug Hunt"), onOpenBugHunts, "home_tile_bughunts")
                    QuickLabTile(Icons.Default.GridView, tr(lang, "Shape Drills", "Shape Tensori"), onOpenShapeDrills, "home_tile_shapes")
                    QuickLabTile(Icons.Default.Hub, tr(lang, "Autograd Lab", "Autograd Lab"), { onOpenLab(LabRoute.AUTOGRAD_GRAPH) }, "home_tile_autograd")
                    QuickLabTile(Icons.Default.Psychology, tr(lang, "Explain It Back", "Metodo Feynman"), onOpenFeynman, "home_tile_feynman")
                    QuickLabTile(Icons.Default.MedicalServices, tr(lang, "ML Missions", "Missioni ML"), onOpenMissions, "home_tile_missions")
                }
            }

            // Quick Laboratories row (strictly single horizontally scrollable row)
            item {
                ForgeSectionHeader(
                    title = UiStrings.exploreLabs(lang),
                    action = {
                        Text(
                            tr(lang, "See all", "Vedi tutti"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onNavigateLabs)
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                )
                Spacer(Modifier.height(8.dp))
                HorizontalOptionRow(contentPadding = PaddingValues(0.dp), spacing = 10) {
                    QuickLabTile(Icons.Default.AutoGraph, tr(lang, "Vectors", "Vettori"), { onOpenLab(LabRoute.VECTORS) })
                    QuickLabTile(Icons.Default.Science, tr(lang, "Gradient Descent", "Discesa Grad."), { onOpenLab(LabRoute.CALCULUS) })
                    QuickLabTile(Icons.Default.Hub, tr(lang, "Neural XOR", "Rete XOR"), { onOpenLab(LabRoute.NEURAL_NET) })
                    QuickLabTile(Icons.Default.TableChart, tr(lang, "Datasets", "Dataset"), { onOpenLab(LabRoute.DATASETS) })
                    QuickLabTile(Icons.Default.MenuBook, tr(lang, "Matrices", "Matrici"), { onOpenLab(LabRoute.MATRICES) })
                }
            }

            // Recently accessed lessons grouped cleanly with dividers
            if (recentLessons.isNotEmpty()) {
                item {
                    ForgeSectionHeader(title = UiStrings.recentlyAccessed(lang))
                    Spacer(Modifier.height(8.dp))
                    ForgeGroupedSection {
                        recentLessons.forEachIndexed { idx, lesson ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clickable { onOpenLesson(lesson.id) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        lesson.title.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        lesson.chapter.get(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = UiStrings.openLesson(lang),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (idx < recentLessons.lastIndex) {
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
private fun QuickLabTile(icon: ImageVector, label: String, onClick: () -> Unit, testTag: String? = null) {
    Surface(
        modifier = Modifier
            .width(142.dp)
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
