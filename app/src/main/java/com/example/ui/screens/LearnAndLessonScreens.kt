package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.Difficulty
import com.example.core.data.GlossaryTerm
import com.example.core.data.LabRoute
import com.example.core.data.allGlossaryTerms
import com.example.core.data.allLessons
import com.example.core.data.allModules
import com.example.core.data.findLesson
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.persistence.ExplanationDepth
import com.example.core.persistence.FeedbackStyle
import com.example.ui.AppUiState
import com.example.ui.components.CodeBlock
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeGroupedSection
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.FormulaBlock
import com.example.ui.components.FormulaExplanationCard
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LessonVisualPreview
import com.example.ui.components.MotionTokens
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.RichMathText
import com.example.ui.components.SelectablePill
import com.example.ui.components.rememberEffectiveReducedMotion
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import androidx.compose.material.icons.filled.AccountTree
import com.example.core.ai.ContentGenerationPipeline
import com.example.core.data.DerivationCatalog
import com.example.core.data.DiagnosticMissionsEngine
import com.example.core.data.FeynmanCatalog
import com.example.core.data.SymbolMeaning
import com.example.core.data.WorkedStep
import com.example.core.localization.LText
import com.example.ui.components.ForgeProgressBar
import com.example.ui.theme.SemanticSuccess
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Psychology

@Composable
fun LearnScreen(
    state: AppUiState,
    onOpenLesson: (String) -> Unit,
    onOpenCurriculumMap: () -> Unit = {},
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val reducedMotion = rememberEffectiveReducedMotion(state.prefs.reducedMotion)
    var query by remember { mutableStateOf("") }
    var diffFilter by remember { mutableStateOf<Difficulty?>(null) }
    var onlySaved by remember { mutableStateOf(false) }

    val filteredModules = remember(query, diffFilter, onlySaved, state.bookmarkedIds, lang) {
        val q = query.trim().lowercase()
        allModules.mapNotNull { mod ->
            val lessons = mod.lessons.filter { lesson ->
                val matchesDiff = diffFilter == null || lesson.difficulty == diffFilter
                val matchesSaved = !onlySaved || lesson.id in state.bookmarkedIds
                val matchesQ = q.isEmpty() ||
                    lesson.title.get(lang).lowercase().contains(q) ||
                    lesson.summary.get(lang).lowercase().contains(q) ||
                    lesson.chapter.get(lang).lowercase().contains(q) ||
                    mod.title.get(lang).lowercase().contains(q)
                matchesDiff && matchesSaved && matchesQ
            }
            if (lessons.isEmpty()) null else mod.copy(lessons = lessons)
        }
    }

    val filteredAiLessons = remember(state.generatedLessons, query, diffFilter, onlySaved, state.bookmarkedIds) {
        val q = query.trim().lowercase()
        state.generatedLessons.filter { gl ->
            val matchesDiff = diffFilter == null || gl.difficulty.equals(diffFilter!!.name, ignoreCase = true)
            val matchesSaved = !onlySaved || gl.lessonId in state.bookmarkedIds
            val matchesQ = q.isEmpty() ||
                gl.title.lowercase().contains(q) ||
                gl.subject.lowercase().contains(q)
            matchesDiff && matchesSaved && matchesQ
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = UiStrings.navLearn(lang),
            subtitle = "${allModules.size} ${tr(lang, "modules", "moduli")} · ${state.completedLessonIds.size}/${allLessons.size} ${tr(lang, "done", "completate")}",
            language = lang,
            onLanguageClick = onLanguageClick,
            actions = {
                IconButton(
                    onClick = onOpenCurriculumMap,
                    modifier = Modifier.testTag("learn_open_map_btn")
                ) {
                    Icon(
                        Icons.Default.AccountTree,
                        contentDescription = tr(lang, "Prerequisite Map", "Mappa Prerequisiti"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(UiStrings.search(lang)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp)
                .testTag("curriculum_search")
        )

        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp)) {
            SelectablePill(UiStrings.all(lang), diffFilter == null && !onlySaved, { diffFilter = null; onlySaved = false })
            SelectablePill(UiStrings.beginner(lang), diffFilter == Difficulty.BEGINNER, { diffFilter = Difficulty.BEGINNER; onlySaved = false })
            SelectablePill(UiStrings.intermediate(lang), diffFilter == Difficulty.INTERMEDIATE, { diffFilter = Difficulty.INTERMEDIATE; onlySaved = false })
            SelectablePill(UiStrings.advanced(lang), diffFilter == Difficulty.ADVANCED, { diffFilter = Difficulty.ADVANCED; onlySaved = false })
            SelectablePill(UiStrings.bookmarked(lang), onlySaved, { onlySaved = !onlySaved })
        }

        if (filteredModules.isEmpty() && filteredAiLessons.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.SearchOff,
                title = UiStrings.noResults(lang),
                subtitle = UiStrings.tryDifferentSearch(lang),
                actionLabel = UiStrings.reset(lang),
                onAction = { query = ""; diffFilter = null; onlySaved = false }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().imePadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp + com.example.ui.components.LocalFloatingNavExtraBottom.current),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (filteredAiLessons.isNotEmpty()) {
                    item(key = "ai_generated_lessons_section") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        tr(lang, "AI-Generated Lessons", "Lezioni Generate IA"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    "${filteredAiLessons.size}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ForgeGroupedSection {
                                filteredAiLessons.forEachIndexed { idx, gl ->
                                    val isDone = gl.lessonId in state.completedLessonIds
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 60.dp)
                                            .clickable { onOpenLesson(gl.lessonId) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(gl.title, style = MaterialTheme.typography.titleSmall)
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                "${gl.subject} · ${gl.difficulty} · ${tr(lang, "AI-Generated", "Generata IA")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Icon(
                                            if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = if (isDone) UiStrings.completed(lang) else UiStrings.notStarted(lang),
                                            tint = if (isDone) SemanticSuccess else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    if (idx < filteredAiLessons.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                items(filteredModules, key = { it.id }) { mod ->
                    val fullMod = allModules.firstOrNull { it.id == mod.id } ?: mod
                    val modDone = fullMod.lessons.count { it.id in state.completedLessonIds }
                    val modTotal = fullMod.lessons.size.coerceAtLeast(1)
                    val targetProgress = modDone.toFloat() / modTotal.toFloat()
                    val progress by animateFloatAsState(
                        targetValue = targetProgress,
                        animationSpec = tween(if (reducedMotion) 0 else MotionTokens.EMPHASIZED_MS),
                        label = "mod_progress_${mod.id}"
                    )
                    val remaining = fullMod.lessons.size - modDone

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${tr(lang, "Stage", "Fase")} ${mod.stageNumber} · ${mod.title.get(lang)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$modDone/${fullMod.lessons.size}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (remaining == 0) SemanticSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ForgeProgressBar(
                            progress = targetProgress,
                            heightDp = 6,
                            color = if (remaining == 0) SemanticSuccess else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text(
                            text = mod.subtitle.get(lang) + " · " + if (remaining == 0) {
                                tr(lang, "Module completed", "Modulo completato")
                            } else {
                                trFmt(lang, "{0} remaining", "{0} rimanenti", remaining)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ForgeGroupedSection {
                            mod.lessons.forEachIndexed { lessonIdx, lesson ->
                                val isDone = lesson.id in state.completedLessonIds
                                val isSaved = lesson.id in state.bookmarkedIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 64.dp)
                                        .clickable { onOpenLesson(lesson.id) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isDone) SemanticSuccess.copy(alpha = 0.14f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = "${lessonIdx + 1}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isDone) SemanticSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lesson.title.get(lang), style = MaterialTheme.typography.titleSmall)
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            lesson.summary.get(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "${lesson.difficulty.label.get(lang)} · ${lesson.durationMinutes} min",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isSaved) {
                                            Icon(
                                                Icons.Default.Bookmark,
                                                contentDescription = UiStrings.bookmarked(lang),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Icon(
                                            if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = if (isDone) UiStrings.completed(lang) else UiStrings.notStarted(lang),
                                            tint = if (isDone) SemanticSuccess else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                if (lessonIdx < mod.lessons.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lessonId: String,
    state: AppUiState,
    onBack: () -> Unit,
    onNavigateLesson: (String) -> Unit,
    onOpenLab: (LabRoute) -> Unit,
    onMarkComplete: (Boolean) -> Unit,
    onCheckPassed: (Boolean) -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveNote: (String) -> Unit,
    onLanguageClick: () -> Unit,
    onPracticeLesson: ((String) -> Unit)? = null,
    onAskTutor: ((com.example.core.ai.ActiveScreenContext.LessonContext) -> Unit)? = null,
    onOpenDerivation: ((String) -> Unit)? = null,
    onOpenFeynman: ((String) -> Unit)? = null,
    onOpenMission: ((String) -> Unit)? = null
) {
    val lang = state.prefs.language
    val reducedMotion = rememberEffectiveReducedMotion(state.prefs.reducedMotion)
    val aiLesson = remember(lessonId, state.generatedLessons) {
        state.generatedLessons.firstOrNull { it.lessonId == lessonId }
    }
    if (aiLesson != null) {
        val parsed = remember(aiLesson.payloadJson) {
            ContentGenerationPipeline.parseAndValidateLesson(aiLesson.payloadJson).getOrNull()
        }
        val isDone = lessonId in state.completedLessonIds
        Column(modifier = Modifier.fillMaxSize()) {
            ForgeTopBar(
                title = aiLesson.title,
                subtitle = "${aiLesson.subject} · ${tr(lang, "AI-Generated · Local", "Generata IA · Locale")}",
                onBack = onBack,
                language = lang,
                onLanguageClick = onLanguageClick,
                actions = {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            if (lessonId in state.bookmarkedIds) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = UiStrings.bookmark(lang),
                            tint = if (lessonId in state.bookmarkedIds) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (parsed != null) {
                    item {
                        ForgeCard(highlighted = true) {
                            Text(
                                tr(lang, "AI-Generated · Verify subtle details", "Generata IA · Verifica i dettagli"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(parsed.summary, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(8.dp))
                            RichMathText(parsed.intuition, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (!parsed.formula.isNullOrBlank()) {
                        item {
                            FormulaExplanationCard(
                                language = lang,
                                formula = parsed.formula,
                                intuitionText = parsed.formulaIntuition,
                                symbols = parsed.symbols.map { SymbolMeaning(it.symbol, LText(it.meaning, it.meaning)) },
                                workedSteps = parsed.workedSteps.map { WorkedStep(it.math, LText(it.explanation, it.explanation)) },
                                interpretation = parsed.interpretation
                            )
                        }
                    }
                    if (!parsed.numpyCode.isNullOrBlank()) {
                        item { CodeBlock(parsed.numpyCode) }
                    }
                    if (parsed.mlConnection.isNotBlank()) {
                        item {
                            ForgeCard {
                                Text(tr(lang, "ML Connection", "Connessione ML"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text(parsed.mlConnection, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                item {
                    PrimaryForgeButton(
                        label = if (isDone) tr(lang, "Completed", "Completata") else tr(lang, "Mark Complete", "Segna completata"),
                        icon = Icons.Default.CheckCircle,
                        onClick = { onMarkComplete(!isDone) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        return
    }
    val lessonIndex = remember(lessonId) { allLessons.indexOfFirst { it.id == lessonId } }
    val lesson = remember(lessonId) { findLesson(lessonId) } ?: return
    val currentModule = remember(lesson.moduleId) { allModules.firstOrNull { it.id == lesson.moduleId } }
    val moduleLessons = currentModule?.lessons ?: listOf(lesson)
    val modDone = moduleLessons.count { it.id in state.completedLessonIds }
    val modProgress by animateFloatAsState(
        targetValue = modDone.toFloat() / moduleLessons.size.coerceAtLeast(1).toFloat(),
        animationSpec = tween(if (reducedMotion) 0 else MotionTokens.EMPHASIZED_MS),
        label = "lesson_mod_progress"
    )

    val prevLesson = remember(lessonIndex) {
        if (lessonIndex > 0) allLessons[lessonIndex - 1] else null
    }
    val nextLesson = remember(lessonIndex) {
        if (lessonIndex in 0 until allLessons.lastIndex) allLessons[lessonIndex + 1] else null
    }

    var showOutlineSheet by remember { mutableStateOf(false) }
    var activeGlossary by remember { mutableStateOf<GlossaryTerm?>(null) }
    val isBookmarked = lessonId in state.bookmarkedIds

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = currentModule?.title?.get(lang) ?: lesson.chapter.get(lang),
            subtitle = UiStrings.lessonOfTotal(lang, lessonIndex + 1, allLessons.size),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick,
            actions = {
                IconButton(
                    onClick = { showOutlineSheet = true },
                    modifier = Modifier.testTag("lesson_outline_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.FormatListBulleted,
                        contentDescription = UiStrings.chapterOutline(lang),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("lesson_bookmark_button")
                ) {
                    Icon(
                        if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = UiStrings.bookmark(lang),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        )

        // Compact chapter progress bar
        ForgeProgressBar(
            progress = modDone.toFloat() / moduleLessons.size.coerceAtLeast(1).toFloat(),
            heightDp = 3,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        // Animated lesson content pane (respects reducedMotion)
        AnimatedContent(
            targetState = lessonId,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    val forward = allLessons.indexOfFirst { it.id == targetState } >=
                        allLessons.indexOfFirst { it.id == initialState }
                    val dir = if (forward) 1 else -1
                    (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { dir * it / 5 }) togetherWith
                        (fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { -dir * it / 6 })
                }
            },
            label = "lesson_content_transition"
        ) { targetId ->
            val currentLesson = remember(targetId) { findLesson(targetId) } ?: return@AnimatedContent
            val listState = rememberLazyListState()
            val isDone = targetId in state.completedLessonIds
            val existingNote = remember(state.notes, targetId) {
                state.notes.firstOrNull { it.lessonId == targetId }?.content ?: ""
            }
            var noteDraft by remember(targetId, existingNote) { mutableStateOf(existingNote) }
            var noteSavedFlash by remember(targetId) { mutableStateOf(false) }
            var selectedOpt by remember(targetId) { mutableStateOf<Int?>(null) }
            var checkSubmitted by remember(targetId) { mutableStateOf(false) }
            var showHint by remember(targetId) { mutableStateOf(false) }

            LaunchedEffect(targetId) {
                if (state.prefs.autoScrollNext) {
                    listState.scrollToItem(0)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().imePadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        currentLesson.chapter.get(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(currentLesson.title.get(lang), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(6.dp))
                    RichMathText(
                        text = currentLesson.summary.get(lang),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${currentLesson.difficulty.label.get(lang)} · ${currentLesson.durationMinutes} min",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isDone) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SemanticSuccess.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    UiStrings.completed(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SemanticSuccess,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                if (currentLesson.glossaryIds.isNotEmpty()) {
                    item {
                        HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                            currentLesson.glossaryIds.mapNotNull { id -> allGlossaryTerms.firstOrNull { it.id == id } }.forEach { term ->
                                SelectablePill(term.term.get(lang), false, { activeGlossary = term })
                            }
                        }
                    }
                }

                item {
                    ForgeCard {
                        Text(UiStrings.whatYouLearn(lang), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        currentLesson.objectives.forEach {
                            Text("• ${it.get(lang)}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                item {
                    ForgeCard {
                        Text(UiStrings.intuitiveIdea(lang), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        RichMathText(currentLesson.intuition.get(lang), style = MaterialTheme.typography.bodyLarge)
                        if (state.prefs.explanationDepth != ExplanationDepth.MATHEMATICAL) {
                            Spacer(Modifier.height(12.dp))
                            Text(UiStrings.realWorldAnalogy(lang), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            RichMathText(currentLesson.analogy.get(lang), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                item {
                    LessonVisualPreview(
                        lesson = currentLesson,
                        language = lang,
                        onOpenLab = onOpenLab
                    )
                }

                if (currentLesson.prerequisites.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                tr(lang, "Prerequisites", "Prerequisiti"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                currentLesson.prerequisites.mapNotNull { findLesson(it) }.forEach { pre ->
                                    SelectablePill(
                                        label = pre.title.get(lang),
                                        selected = pre.id in state.completedLessonIds,
                                        onClick = { onNavigateLesson(pre.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (currentLesson.formula != null) {
                    item {
                        FormulaExplanationCard(
                            language = lang,
                            formula = currentLesson.formula,
                            intuitionText = currentLesson.summary.get(lang),
                            symbols = if (state.prefs.showDerivations && state.prefs.explanationDepth != ExplanationDepth.SIMPLE) currentLesson.symbols else emptyList(),
                            exampleTitle = currentLesson.workedExampleTitle?.get(lang),
                            workedSteps = currentLesson.workedSteps,
                            interpretation = currentLesson.mlConnection.get(lang)
                        )
                    }
                } else if (currentLesson.workedSteps.isNotEmpty()) {
                    item {
                        ForgeCard {
                            Text(currentLesson.workedExampleTitle?.get(lang) ?: UiStrings.workedExample(lang), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            currentLesson.workedSteps.forEachIndexed { i, step ->
                                Text(
                                    "${i + 1}. ${step.math}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                RichMathText(
                                    step.explanation.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (i < currentLesson.workedSteps.lastIndex) {
                                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                }

                if (onAskTutor != null || onPracticeLesson != null) {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (onPracticeLesson != null) {
                                OutlinedForgeButton(
                                    label = tr(lang, "Practice lesson", "Pratica lezione"),
                                    icon = Icons.Default.Quiz,
                                    onClick = { onPracticeLesson(currentLesson.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (onAskTutor != null) {
                                PrimaryForgeButton(
                                    label = tr(lang, "Ask AI Tutor", "Chiedi al Tutor"),
                                    icon = Icons.Default.AutoAwesome,
                                    onClick = {
                                        onAskTutor(
                                            com.example.core.ai.ActiveScreenContext.LessonContext(
                                                lessonId = currentLesson.id,
                                                title = currentLesson.title.get(lang),
                                                subject = currentLesson.chapter.get(lang),
                                                formula = currentLesson.formula,
                                                summary = currentLesson.summary.get(lang),
                                                objectives = currentLesson.objectives.map { it.get(lang) },
                                                prerequisites = currentLesson.prerequisites.mapNotNull { pid -> findLesson(pid)?.title?.get(lang) },
                                                intuitionExcerpt = currentLesson.intuition.get(lang).take(220),
                                                difficulty = currentLesson.difficulty.label.get(lang)
                                            )
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "lesson_ask_tutor_button"
                                )
                            }
                        }
                    }
                }

                if (currentLesson.numpy != null) {
                    item {
                        Text(UiStrings.numpyConnection(lang), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        CodeBlock(currentLesson.numpy.code)
                        Spacer(Modifier.height(6.dp))
                        Text(currentLesson.numpy.explanation.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (currentLesson.linkedLab != null) {
                    item {
                        PrimaryForgeButton(
                            label = "${UiStrings.tryItInLab(lang)}: ${currentLesson.linkedLab.title.get(lang)}",
                            icon = Icons.Default.Science,
                            onClick = { onOpenLab(currentLesson.linkedLab) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                val matchedDeriv = DerivationCatalog.allDerivations.firstOrNull { currentLesson.id in it.relatedLessonIds }
                val matchedFeynman = FeynmanCatalog.allPrompts.firstOrNull { it.relatedLessonId == currentLesson.id }
                val matchedMission = DiagnosticMissionsEngine.allMissions.firstOrNull { it.relatedLessonId == currentLesson.id }
                if ((matchedDeriv != null && onOpenDerivation != null) ||
                    (matchedFeynman != null && onOpenFeynman != null) ||
                    (matchedMission != null && onOpenMission != null)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                tr(lang, "Go Deeper with Mastery Systems", "Approfondisci con i Sistemi di Padronanza"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                if (matchedDeriv != null && onOpenDerivation != null) {
                                    OutlinedForgeButton(
                                        label = "${tr(lang, "Derive", "Deriva")}: ${matchedDeriv.title.get(lang)}",
                                        icon = Icons.Default.Functions,
                                        onClick = { onOpenDerivation(matchedDeriv.id) }
                                    )
                                }
                                if (matchedFeynman != null && onOpenFeynman != null) {
                                    OutlinedForgeButton(
                                        label = tr(lang, "Explain It Back", "Metodo Feynman"),
                                        icon = Icons.Default.Psychology,
                                        onClick = { onOpenFeynman(matchedFeynman.id) }
                                    )
                                }
                                if (matchedMission != null && onOpenMission != null) {
                                    OutlinedForgeButton(
                                        label = tr(lang, "Diagnose Case", "Caso Diagnostico"),
                                        icon = Icons.Default.MedicalServices,
                                        onClick = { onOpenMission(matchedMission.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    ForgeCard {
                        Text(UiStrings.mlConnection(lang), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        RichMathText(currentLesson.mlConnection.get(lang), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        Text(UiStrings.commonMistakes(lang), style = MaterialTheme.typography.titleSmall, color = ClassColorB)
                        Spacer(Modifier.height(4.dp))
                        RichMathText(currentLesson.commonMistake.get(lang), style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // Structured Conclusion / Key Takeaways
                if (currentLesson.keyTakeaways.isNotEmpty()) {
                    item {
                        ForgeCard(highlighted = true) {
                            Text(UiStrings.summaryTitle(lang), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                            currentLesson.keyTakeaways.forEach { t ->
                                Row(Modifier.padding(vertical = 2.dp)) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = SemanticSuccess,
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(t.get(lang), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                currentLesson.check?.let { chk ->
                    item {
                        val isCorrect = selectedOpt == chk.correctIndex
                        ForgeCard(highlighted = checkSubmitted && isCorrect) {
                            Text(UiStrings.quickCheck(lang), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            RichMathText(chk.question.get(lang), style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(10.dp))
                            chk.options.forEachIndexed { idx, opt ->
                                val isSelected = selectedOpt == idx
                                val instantOk = state.prefs.feedbackStyle == FeedbackStyle.IMMEDIATE && isSelected && checkSubmitted && isCorrect
                                val instantBad = state.prefs.feedbackStyle == FeedbackStyle.IMMEDIATE && isSelected && checkSubmitted && !isCorrect
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedOpt = idx
                                            checkSubmitted = false
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        instantOk -> SemanticSuccess.copy(alpha = 0.16f)
                                        instantBad -> ClassColorB.copy(alpha = 0.15f)
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    },
                                    border = BorderStroke(
                                        if (isSelected) 1.5.dp else 1.dp,
                                        when {
                                            instantOk -> SemanticSuccess
                                            instantBad -> ClassColorB
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                                ) {
                                    Text(opt.get(lang), modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (state.prefs.enableHints) {
                                    OutlinedForgeButton(
                                        label = UiStrings.showHint(lang),
                                        onClick = { showHint = !showHint },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                PrimaryForgeButton(
                                    label = UiStrings.submitAnswer(lang),
                                    enabled = selectedOpt != null,
                                    onClick = {
                                        checkSubmitted = true
                                        onCheckPassed(selectedOpt == chk.correctIndex)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            AnimatedVisibility(showHint) {
                                Text(
                                    chk.hint.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            AnimatedVisibility(checkSubmitted) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    Text(
                                        if (isCorrect) UiStrings.correct(lang) else UiStrings.notQuite(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCorrect) SemanticSuccess else ClassColorB
                                    )
                                    Text(chk.explanation.get(lang), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                item {
                    ForgeCard {
                        Text(UiStrings.personalNotes(lang), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it; noteSavedFlash = false },
                            placeholder = { Text(UiStrings.notePlaceholder(lang)) },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedForgeButton(
                                label = UiStrings.saveNote(lang),
                                onClick = {
                                    onSaveNote(noteDraft)
                                    noteSavedFlash = true
                                }
                            )
                            if (noteSavedFlash) {
                                Text(
                                    tr(lang, "Saved locally", "Salvato offline"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SemanticSuccess
                                )
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = isDone,
                        enter = if (reducedMotion) fadeIn(tween(0)) else (fadeIn(tween(MotionTokens.STANDARD_MS)) + scaleIn(tween(MotionTokens.STANDARD_MS), initialScale = 0.94f)),
                        exit = fadeOut(tween(if (reducedMotion) 0 else MotionTokens.QUICK_MS))
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = SemanticSuccess.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SemanticSuccess.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(20.dp))
                                Text(
                                    tr(lang, "Lesson mastered! Continue to the next step below.", "Lezione completata! Prosegui alla prossima lezione."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SemanticSuccess
                                )
                            }
                        }
                    }
                    PrimaryForgeButton(
                        label = if (isDone) UiStrings.lessonCompletedBadge(lang) else UiStrings.markComplete(lang),
                        icon = Icons.Default.CheckCircle,
                        onClick = { onMarkComplete(!isDone) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "lesson_complete_button"
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        // Prominent sticky Previous / Next Lesson navigation bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = prevLesson != null) {
                            prevLesson?.let { onNavigateLesson(it.id) }
                        }
                        .testTag("lesson_prev_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (prevLesson != null) MaterialTheme.colorScheme.surfaceVariant
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = UiStrings.previousLesson(lang),
                            tint = if (prevLesson != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                UiStrings.previousLesson(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                prevLesson?.title?.get(lang) ?: UiStrings.firstLessonInCourse(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (prevLesson != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = nextLesson != null) {
                            nextLesson?.let { onNavigateLesson(it.id) }
                        }
                        .testTag("lesson_next_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (nextLesson != null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text(
                                UiStrings.nextLesson(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (nextLesson != null) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                nextLesson?.title?.get(lang) ?: UiStrings.endOfCourse(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (nextLesson != null) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.outline,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = UiStrings.nextLesson(lang),
                            tint = if (nextLesson != null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showOutlineSheet) {
        ModalBottomSheet(onDismissRequest = { showOutlineSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    "${UiStrings.chapterOutline(lang)} · ${state.completedLessonIds.size}/${allLessons.size}",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    tr(lang, "Jump directly to any lesson", "Vai direttamente a qualsiasi lezione"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allModules.forEach { mod ->
                        item(key = "hdr_${mod.id}") {
                            Text(
                                "${tr(lang, "Stage", "Fase")} ${mod.stageNumber} · ${mod.title.get(lang)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            )
                        }
                        items(mod.lessons, key = { it.id }) { item ->
                            val isCurrent = item.id == lessonId
                            val isItemDone = item.id in state.completedLessonIds
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        showOutlineSheet = false
                                        onNavigateLesson(item.id)
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = if (isCurrent) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        if (isItemDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isItemDone) SemanticSuccess else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        item.title.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${item.durationMinutes}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeGlossary?.let { term ->
        ModalBottomSheet(onDismissRequest = { activeGlossary = null }) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(term.term.get(lang), style = MaterialTheme.typography.titleLarge)
                Text(term.category.get(lang), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                RichMathText(term.shortDef.get(lang), style = MaterialTheme.typography.bodyLarge)
                term.formula?.let { FormulaBlock(it) }
                Text(term.simpleExample.get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
