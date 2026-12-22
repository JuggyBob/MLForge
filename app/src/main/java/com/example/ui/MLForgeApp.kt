package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.DailyReviewEngine
import com.example.core.data.DerivationCatalog
import com.example.core.data.DiagnosticMissionsEngine
import com.example.core.data.FeynmanCatalog
import com.example.core.data.LabRoute
import com.example.core.data.TensorShapeDrillsCatalog
import com.example.core.data.findLesson
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.numpy.NumPyCategory
import com.example.core.persistence.DailyReviewStateEntity
import com.example.core.update.UpdateCheckState
import com.example.ui.components.GlassNavItem
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.LiquidGlassFloatingNavBar
import com.example.ui.components.LocalExpressiveMotion
import com.example.ui.components.LocalFloatingNavExtraBottom
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MotionTokens
import com.example.ui.components.UpdateNotificationDialog
import com.example.ui.components.rememberEffectiveReducedMotion
import com.example.ui.screens.AILearningStudioScreen
import com.example.ui.screens.AITutorScreen
import com.example.ui.screens.CurriculumMapScreen
import com.example.ui.screens.DailyReviewScreen
import com.example.ui.screens.DerivationBuilderScreen
import com.example.ui.screens.DiagnosticMissionsScreen
import com.example.ui.screens.FeynmanScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LabHostScreen
import com.example.ui.screens.LabsHubScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.NumPyLabScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsRoute
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TensorShapeDrillsScreen
import com.example.ui.theme.MLForgeTheme
import kotlinx.coroutines.launch

enum class TopTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    LEARN(Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_learn"),
    LABS(Icons.Filled.Science, Icons.Outlined.Science, "nav_labs"),
    PRACTICE(Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_practice"),
    PROGRESS(Icons.Filled.Insights, Icons.Outlined.Insights, "nav_progress")
}

sealed interface AppOverlay {
    data class LessonDetail(val lessonId: String) : AppOverlay
    data class Lab(val route: LabRoute) : AppOverlay
    data class Settings(val initialRoute: SettingsRoute = SettingsRoute.OVERVIEW) : AppOverlay
    data class AITutor(val context: ActiveScreenContext) : AppOverlay
    data class AIStudio(val initialTab: Int = 0) : AppOverlay
    data object CurriculumMap : AppOverlay
    data class NumPyLab(val initialCategory: NumPyCategory? = null, val initialExerciseId: String? = null) : AppOverlay
    data object Glossary : AppOverlay
    data object Flashcards : AppOverlay
    data object DailyReview : AppOverlay
    data class Derivations(val initialId: String? = null) : AppOverlay
    data object TensorShapeDrills : AppOverlay
    data class Feynman(val initialId: String? = null, val initialTab: Int = 0) : AppOverlay
    data class DiagnosticMissions(val initialId: String? = null) : AppOverlay
}

@Composable
fun MLForgeApp(
    vm: MainViewModel = viewModel(),
    enableOnboardingOnFirstLaunch: Boolean = false
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val liveMessages by vm.liveMessages.collectAsStateWithLifecycle()
    val activeConversationId by vm.activeConversationId.collectAsStateWithLifecycle()
    val isStreaming by vm.isStreaming.collectAsStateWithLifecycle()
    val summarizingConversationId by vm.summarizingConversationId.collectAsStateWithLifecycle()
    val updateCheckState by vm.updateCheckState.collectAsStateWithLifecycle()
    val updateDownloadState by vm.updateDownloadState.collectAsStateWithLifecycle()
    val showUpdateDialog by vm.showUpdateDialog.collectAsStateWithLifecycle()
    val lang = state.prefs.language
    val effectiveReducedMotion = rememberEffectiveReducedMotion(state.prefs.reducedMotion)

    LaunchedEffect(state.prefs.autoCheckUpdates) {
        if (state.prefs.autoCheckUpdates) {
            vm.triggerStartupUpdateCheckIfEnabled()
        }
    }

    var currentTab by remember { mutableStateOf(TopTab.HOME) }
    val tabTapPulses = remember { mutableStateMapOf<TopTab, Int>() }
    val haptic = LocalHapticFeedback.current
    var practiceLessonId by remember { mutableStateOf<String?>(null) }
    var overlayStack by remember { mutableStateOf<List<AppOverlay>>(emptyList()) }
    var showLanguageSheet by remember { mutableStateOf(false) }

    val activeOverlay = overlayStack.lastOrNull()
    var liveLabContext by remember(activeOverlay) { mutableStateOf<ActiveScreenContext.LabContext?>(null) }

    val dailyReviewPlan = remember(
        state.lessonProgress,
        state.flashcardReviews,
        state.conceptReinforcements,
        state.exerciseAttempts,
        state.conceptMastery,
        state.numPyProgress,
        state.derivationProgress,
        state.shapeDrillProgress,
        state.feynmanAttempts,
        state.dailyReviewState,
        state.prefs.defaultSessionLength
    ) {
        DailyReviewEngine.buildPlan(
            targetCount = state.prefs.defaultSessionLength.coerceIn(6, 12),
            lessonProgress = state.lessonProgress,
            flashcardReviews = state.flashcardReviews,
            conceptReinforcements = state.conceptReinforcements,
            exerciseAttempts = state.exerciseAttempts,
            conceptMastery = state.conceptMastery,
            numPyProgress = state.numPyProgress,
            derivationProgress = state.derivationProgress,
            shapeDrillProgress = state.shapeDrillProgress,
            feynmanAttempts = state.feynmanAttempts,
            savedState = state.dailyReviewState
        )
    }

    fun pushOverlay(o: AppOverlay) {
        if (o is AppOverlay.LessonDetail) vm.markLessonVisited(o.lessonId)
        overlayStack = overlayStack + o
    }

    fun replaceOverlay(o: AppOverlay) {
        if (o is AppOverlay.LessonDetail) vm.markLessonVisited(o.lessonId)
        overlayStack = if (overlayStack.isNotEmpty() && overlayStack.last() is AppOverlay.LessonDetail && o is AppOverlay.LessonDetail) {
            overlayStack.dropLast(1) + o
        } else {
            overlayStack + o
        }
    }

    fun popOverlay() {
        if (overlayStack.isNotEmpty()) overlayStack = overlayStack.dropLast(1)
    }

    fun currentTutorContext(): ActiveScreenContext = when (val ov = activeOverlay) {
        is AppOverlay.LessonDetail -> {
            val l = findLesson(ov.lessonId)
            if (l != null) ActiveScreenContext.LessonContext(
                lessonId = l.id,
                title = l.title.get(lang),
                subject = l.chapter.get(lang),
                formula = l.formula,
                summary = l.summary.get(lang),
                objectives = l.objectives.map { it.get(lang) },
                prerequisites = l.prerequisites.mapNotNull { pid -> findLesson(pid)?.title?.get(lang) },
                intuitionExcerpt = l.intuition.get(lang).take(220),
                difficulty = l.difficulty.label.get(lang)
            ) else ActiveScreenContext.General
        }
        is AppOverlay.Lab -> liveLabContext ?: ActiveScreenContext.LabContext(
            labId = ov.route.id,
            title = ov.route.title.get(lang),
            parametersSummary = ov.route.subtitle.get(lang)
        )
        is AppOverlay.Derivations -> {
            val d = ov.initialId?.let { DerivationCatalog.byId(it) }
            ActiveScreenContext.MasteryContext(
                featureLabel = "Derivation Builder",
                itemTitle = d?.title?.get(lang) ?: "Guided Derivations",
                currentStateSummary = d?.goalLatex ?: "",
                topicId = d?.topicId.orEmpty(),
                linkedLessonId = d?.relatedLessonIds?.firstOrNull()
            )
        }
        AppOverlay.TensorShapeDrills -> ActiveScreenContext.MasteryContext(
            featureLabel = "Tensor Shape Drills",
            itemTitle = tr(lang, "Shape & Parameter Drills", "Esercizi sulle Shape"),
            currentStateSummary = "${state.solvedShapeDrillIds.size} solved"
        )
        is AppOverlay.Feynman -> ActiveScreenContext.MasteryContext(
            featureLabel = "Explain It Back",
            itemTitle = ov.initialId?.let { id -> FeynmanCatalog.allPrompts.firstOrNull { it.id == id }?.title?.get(lang) }
                ?: tr(lang, "Feynman & Misconception Checks", "Metodo Feynman e Trappole")
        )
        is AppOverlay.DiagnosticMissions -> {
            val m = ov.initialId?.let { DiagnosticMissionsEngine.byId(it) }
            ActiveScreenContext.MasteryContext(
                featureLabel = "Diagnostic Missions",
                itemTitle = m?.title?.get(lang) ?: tr(lang, "ML Debugging Cases", "Casi di Debug ML"),
                currentStateSummary = m?.scenario?.get(lang).orEmpty(),
                topicId = m?.topicId.orEmpty(),
                linkedLessonId = m?.relatedLessonId
            )
        }
        AppOverlay.DailyReview -> ActiveScreenContext.MasteryContext(
            featureLabel = "Daily Review Queue",
            itemTitle = tr(lang, "Today's Review", "Ripasso di Oggi"),
            currentStateSummary = "${dailyReviewPlan.remainingCount} items remaining"
        )
        else -> ActiveScreenContext.General
    }

    BackHandler(enabled = activeOverlay != null || currentTab != TopTab.HOME) {
        if (activeOverlay != null) popOverlay()
        else currentTab = TopTab.HOME
    }

    fun labelFor(tab: TopTab): String = when (tab) {
        TopTab.HOME -> UiStrings.navHome(lang)
        TopTab.LEARN -> UiStrings.navLearn(lang)
        TopTab.LABS -> UiStrings.navLabs(lang)
        TopTab.PRACTICE -> UiStrings.navPractice(lang)
        TopTab.PROGRESS -> UiStrings.navProgress(lang)
    }

    val expressiveMotion = state.prefs.expressiveAnimations && !effectiveReducedMotion
    val motionDuration = MotionTokens.durationMs(MotionTokens.STANDARD_MS, effectiveReducedMotion, expressiveMotion)
    val sheetDuration = MotionTokens.durationMs(MotionTokens.EXPRESSIVE_SHEET_MS, effectiveReducedMotion, expressiveMotion)

    CompositionLocalProvider(
        LocalExpressiveMotion provides expressiveMotion,
        LocalReducedMotion provides effectiveReducedMotion
    ) {
        MLForgeTheme(
            themeMode = state.prefs.themeMode,
            accentHex = state.prefs.accentHex,
            fontChoice = state.prefs.fontChoice,
            fontScale = state.prefs.fontScale,
            reducedMotion = effectiveReducedMotion
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                val launchStage = when {
                    !enableOnboardingOnFirstLaunch -> 2
                    !state.prefsLoaded -> 0
                    !state.prefs.onboardingCompleted -> 1
                    else -> 2
                }
                AnimatedContent(
                    targetState = launchStage,
                    transitionSpec = {
                        if (effectiveReducedMotion || initialState == 0) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            (fadeIn(tween(MotionTokens.STANDARD_MS)) + scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(MotionTokens.STANDARD_MS, easing = MotionTokens.StandardEasing)
                            )) togetherWith fadeOut(tween(MotionTokens.QUICK_MS))
                        }
                    },
                    label = "first_launch_onboarding_gate"
                ) { stage ->
                when (stage) {
                    0 -> Box(Modifier.fillMaxSize())
                    1 -> OnboardingScreen(
                        prefs = state.prefs,
                        onThemeMode = vm::setThemeMode,
                        onAccentHex = vm::setAccentHex,
                        onLiquidGlassNavBar = vm::setLiquidGlassNavBar,
                        onLanguage = vm::setLanguage,
                        onFinish = { vm.setOnboardingCompleted(true) }
                    )
                    else -> BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 700.dp

                    AnimatedContent(
                        targetState = activeOverlay,
                        transitionSpec = {
                            if (effectiveReducedMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                when {
                                    targetState is AppOverlay.AITutor -> {
                                        (slideInVertically(tween(sheetDuration, easing = MotionTokens.StandardEasing)) { it / 2 } + fadeIn(tween(motionDuration))) togetherWith
                                            fadeOut(tween(motionDuration))
                                    }
                                    initialState is AppOverlay.AITutor -> {
                                        fadeIn(tween(motionDuration)) togetherWith
                                            (slideOutVertically(tween(sheetDuration, easing = MotionTokens.StandardEasing)) { it / 2 } + fadeOut(tween(motionDuration)))
                                    }
                                    targetState != null && initialState == null -> {
                                        (slideInHorizontally(tween(motionDuration, easing = MotionTokens.StandardEasing)) { it / 5 } + fadeIn(tween(motionDuration))) togetherWith
                                            fadeOut(tween(MotionTokens.QUICK_MS))
                                    }
                                    targetState == null && initialState != null -> {
                                        fadeIn(tween(motionDuration)) togetherWith
                                            (slideOutHorizontally(tween(motionDuration, easing = MotionTokens.StandardEasing)) { it / 5 } + fadeOut(tween(MotionTokens.QUICK_MS)))
                                    }
                                    else -> {
                                        fadeIn(tween(motionDuration)) togetherWith fadeOut(tween(motionDuration))
                                    }
                                }
                            }
                        },
                        contentKey = { ov ->
                            when (ov) {
                                null -> "base_tabs"
                                is AppOverlay.LessonDetail -> "lesson_${ov.lessonId}"
                                is AppOverlay.Lab -> "lab_${ov.route.id}"
                                is AppOverlay.Settings -> "settings"
                                is AppOverlay.AITutor -> "ai_tutor"
                                is AppOverlay.AIStudio -> "ai_studio_${ov.initialTab}"
                                AppOverlay.CurriculumMap -> "curriculum_map"
                                is AppOverlay.NumPyLab -> "numpy_lab_${ov.initialCategory?.name}_${ov.initialExerciseId}"
                                AppOverlay.Glossary -> "glossary"
                                AppOverlay.Flashcards -> "flashcards"
                                AppOverlay.DailyReview -> "daily_review"
                                is AppOverlay.Derivations -> "derivations_${ov.initialId}"
                                AppOverlay.TensorShapeDrills -> "tensor_shape_drills"
                                is AppOverlay.Feynman -> "feynman_${ov.initialId}_${ov.initialTab}"
                                is AppOverlay.DiagnosticMissions -> "diagnostic_missions_${ov.initialId}"
                            }
                        },
                        label = "app_overlay_transition"
                    ) { ov ->
                    if (ov == null) {
                        val useLiquidGlass = state.prefs.liquidGlassNavBar && !useRail
                        val backdropLayer = rememberGraphicsLayer()
                        var backdropOriginInRoot by remember { mutableStateOf(Offset.Zero) }
                        val glassItems = remember(lang) {
                            TopTab.entries.map { t ->
                                GlassNavItem(
                                    id = t.name,
                                    label = labelFor(t),
                                    selectedIcon = t.selectedIcon,
                                    unselectedIcon = t.unselectedIcon,
                                    testTag = t.tag
                                )
                            }
                        }

                        CompositionLocalProvider(
                            LocalFloatingNavExtraBottom provides 0.dp
                        ) {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets.safeDrawing.exclude(WindowInsets.ime),
                                floatingActionButton = {
                                    FloatingActionButton(
                                        onClick = { pushOverlay(AppOverlay.AITutor(currentTutorContext())) },
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.testTag("global_ai_tutor_fab")
                                    ) {
                                        Icon(
                                            Icons.Default.AutoAwesome,
                                            contentDescription = tr(lang, "Open AI Tutor", "Apri Tutor IA")
                                        )
                                    }
                                },
                                bottomBar = {
                                    if (!useRail && useLiquidGlass) {
                                        val primaryTint = MaterialTheme.colorScheme.primary
                                        val tertiaryTint = MaterialTheme.colorScheme.tertiary
                                        val bgTint = MaterialTheme.colorScheme.background
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Canvas(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .onGloballyPositioned { coords ->
                                                        backdropOriginInRoot = coords.positionInRoot()
                                                    }
                                                    .drawWithContent {
                                                        backdropLayer.record {
                                                            this@drawWithContent.drawContent()
                                                        }
                                                        drawLayer(backdropLayer)
                                                    }
                                            ) {
                                                drawRect(color = bgTint)
                                                val w = size.width
                                                val h = size.height
                                                drawCircle(
                                                    brush = Brush.radialGradient(
                                                        colors = listOf(primaryTint.copy(alpha = 0.22f), Color.Transparent),
                                                        center = Offset(w * 0.26f, h * 0.45f),
                                                        radius = (w * 0.34f).coerceAtLeast(1f)
                                                    ),
                                                    radius = (w * 0.34f).coerceAtLeast(1f),
                                                    center = Offset(w * 0.26f, h * 0.45f)
                                                )
                                                drawCircle(
                                                    brush = Brush.radialGradient(
                                                        colors = listOf(tertiaryTint.copy(alpha = 0.18f), Color.Transparent),
                                                        center = Offset(w * 0.74f, h * 0.55f),
                                                        radius = (w * 0.32f).coerceAtLeast(1f)
                                                    ),
                                                    radius = (w * 0.32f).coerceAtLeast(1f),
                                                    center = Offset(w * 0.74f, h * 0.55f)
                                                )
                                            }
                                            LiquidGlassFloatingNavBar(
                                                items = glassItems,
                                                selectedIndex = currentTab.ordinal,
                                                themeMode = state.prefs.themeMode,
                                                transparency = state.prefs.liquidGlassTransparency,
                                                backdropLayer = backdropLayer,
                                                backdropOriginInRoot = backdropOriginInRoot,
                                                onSelectIndex = { idx ->
                                                    val tab = TopTab.entries[idx]
                                                    if (tab == TopTab.PRACTICE) practiceLessonId = null
                                                    tabTapPulses[tab] = (tabTapPulses[tab] ?: 0) + 1
                                                    currentTab = tab
                                                },
                                                modifier = Modifier.align(Alignment.BottomCenter)
                                            )
                                        }
                                    } else if (!useRail) {
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            windowInsets = WindowInsets.navigationBars
                                        ) {
                                            TopTab.entries.forEach { tab ->
                                                val selected = currentTab == tab
                                                val labelText = labelFor(tab)
                                                val labelScale by animateFloatAsState(
                                                    targetValue = if (selected && !effectiveReducedMotion) 1.05f else 1f,
                                                    animationSpec = if (effectiveReducedMotion) tween(0) else spring(
                                                        dampingRatio = 0.55f,
                                                        stiffness = Spring.StiffnessMedium
                                                    ),
                                                    label = "nav_label_scale_${tab.name}"
                                                )
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        tabTapPulses[tab] = (tabTapPulses[tab] ?: 0) + 1
                                                        if (tab == TopTab.PRACTICE) practiceLessonId = null
                                                        currentTab = tab
                                                    },
                                                    icon = {
                                                        AnimatedNavTabIcon(
                                                            tab = tab,
                                                            selected = selected,
                                                            tapPulse = tabTapPulses[tab] ?: 0,
                                                            contentDescription = labelText
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            labelText,
                                                            maxLines = 1,
                                                            modifier = Modifier.graphicsLayer {
                                                                scaleX = labelScale
                                                                scaleY = labelScale
                                                            }
                                                        )
                                                    },
                                                    modifier = Modifier.testTag(tab.tag)
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                                        if (useRail) {
                                            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                        TopTab.entries.forEach { tab ->
                                            val selected = currentTab == tab
                                            val labelText = labelFor(tab)
                                            val labelScale by animateFloatAsState(
                                                targetValue = if (selected && !effectiveReducedMotion) 1.05f else 1f,
                                                animationSpec = if (effectiveReducedMotion) tween(0) else spring(
                                                    dampingRatio = 0.55f,
                                                    stiffness = Spring.StiffnessMedium
                                                ),
                                                label = "rail_label_scale_${tab.name}"
                                            )
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    tabTapPulses[tab] = (tabTapPulses[tab] ?: 0) + 1
                                                    if (tab == TopTab.PRACTICE) practiceLessonId = null
                                                    currentTab = tab
                                                },
                                                icon = {
                                                    AnimatedNavTabIcon(
                                                        tab = tab,
                                                        selected = selected,
                                                        tapPulse = tabTapPulses[tab] ?: 0,
                                                        contentDescription = labelText
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        labelText,
                                                        maxLines = 1,
                                                        modifier = Modifier.graphicsLayer {
                                                            scaleX = labelScale
                                                            scaleY = labelScale
                                                        }
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier.weight(1f).fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    AnimatedContent(
                                        targetState = currentTab,
                                        modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                                        transitionSpec = {
                                            if (effectiveReducedMotion) {
                                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                            } else if (expressiveMotion) {
                                                val forward = targetState.ordinal >= initialState.ordinal
                                                val slideIn = slideInHorizontally(tween(MotionTokens.STANDARD_MS, easing = MotionTokens.StandardEasing)) { w ->
                                                    if (forward) w / 16 else -w / 16
                                                }
                                                val slideOut = slideOutHorizontally(tween(MotionTokens.QUICK_MS, easing = MotionTokens.StandardEasing)) { w ->
                                                    if (forward) -w / 18 else w / 18
                                                }
                                                (fadeIn(tween(MotionTokens.STANDARD_MS)) + slideIn) togetherWith
                                                    (fadeOut(tween(MotionTokens.QUICK_MS)) + slideOut)
                                            } else {
                                                fadeIn(tween(MotionTokens.QUICK_MS)) togetherWith
                                                    fadeOut(tween(MotionTokens.QUICK_MS))
                                            }
                                        },
                                        label = "top_tab_transition"
                                    ) { tab ->
                                        when (tab) {
                                            TopTab.HOME -> HomeScreen(
                                                state = state,
                                                dailyReviewPlan = dailyReviewPlan,
                                                onOpenLesson = { pushOverlay(AppOverlay.LessonDetail(it)) },
                                                onOpenLab = { pushOverlay(AppOverlay.Lab(it)) },
                                                onNavigateLearn = { currentTab = TopTab.LEARN },
                                                onNavigateLabs = { currentTab = TopTab.LABS },
                                                onOpenDailyReview = { pushOverlay(AppOverlay.DailyReview) },
                                                onOpenDerivations = { pushOverlay(AppOverlay.Derivations()) },
                                                onOpenBugHunts = { pushOverlay(AppOverlay.NumPyLab(initialCategory = NumPyCategory.BUG_HUNT)) },
                                                onOpenShapeDrills = { pushOverlay(AppOverlay.TensorShapeDrills) },
                                                onOpenFeynman = { pushOverlay(AppOverlay.Feynman()) },
                                                onOpenMissions = { pushOverlay(AppOverlay.DiagnosticMissions()) },
                                                onOpenSettings = { pushOverlay(AppOverlay.Settings()) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                            TopTab.LEARN -> LearnScreen(
                                                state = state,
                                                onOpenLesson = { pushOverlay(AppOverlay.LessonDetail(it)) },
                                                onOpenCurriculumMap = { pushOverlay(AppOverlay.CurriculumMap) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                            TopTab.LABS -> LabsHubScreen(
                                                language = lang,
                                                onOpenLab = { pushOverlay(AppOverlay.Lab(it)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                            TopTab.PRACTICE -> PracticeHubScreen(
                                                state = state,
                                                initialLessonId = practiceLessonId,
                                                onRecordExercise = { id, ok, topicId, topicLabel, diff, hints, preview ->
                                                    vm.recordExerciseAttempt(id, ok, topicId, topicLabel, diff, hints, preview)
                                                },
                                                onToggleExerciseBookmark = vm::toggleExerciseBookmark,
                                                onFlashcardKnown = vm::setFlashcardKnown,
                                                onExperimentCompleted = vm::setExperimentCompleted,
                                                onOpenLab = { pushOverlay(AppOverlay.Lab(it)) },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onOpenAIStudio = { tab -> pushOverlay(AppOverlay.AIStudio(tab)) },
                                                onOpenNumPyLab = { pushOverlay(AppOverlay.NumPyLab()) },
                                                onOpenDailyReview = { pushOverlay(AppOverlay.DailyReview) },
                                                onOpenDerivations = { pushOverlay(AppOverlay.Derivations()) },
                                                onOpenBugHunts = { pushOverlay(AppOverlay.NumPyLab(initialCategory = NumPyCategory.BUG_HUNT)) },
                                                onOpenShapeDrills = { pushOverlay(AppOverlay.TensorShapeDrills) },
                                                onOpenFeynman = { pushOverlay(AppOverlay.Feynman()) },
                                                onOpenMissions = { pushOverlay(AppOverlay.DiagnosticMissions()) },
                                                onOpenFlashcards = { pushOverlay(AppOverlay.Flashcards) },
                                                onOpenGlossary = { pushOverlay(AppOverlay.Glossary) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                            TopTab.PROGRESS -> ProgressScreen(
                                                state = state,
                                                onOpenLesson = { pushOverlay(AppOverlay.LessonDetail(it)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                    }
                                }
                            }
                            }
                        }
                    } else if (ov is AppOverlay.AITutor) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)) {
                                AITutorScreen(
                                    state = state,
                                    activeContext = ov.context,
                                    messages = liveMessages,
                                    activeConversationId = activeConversationId,
                                    isStreaming = isStreaming,
                                    summarizingConversationId = summarizingConversationId,
                                    hasSavedKeyForActive = vm.keyVault.hasKey(state.prefs.activeProvider),
                                    onBack = ::popOverlay,
                                    onSend = vm::sendTutorMessage,
                                    onStopStreaming = vm::stopStreaming,
                                    onRegenerateLast = vm::regenerateLast,
                                    onNewConversation = vm::newConversation,
                                    onSelectConversation = vm::selectConversation,
                                    onRenameConversation = vm::renameConversation,
                                    onSummarizeConversation = vm::summarizeConversationIntoNewChat,
                                    onDeleteConversation = vm::deleteConversation,
                                    onToggleMessageBookmark = vm::toggleMessageBookmark,
                                    onSaveMessageToNote = { lid, txt ->
                                        val existing = state.notes.firstOrNull { it.lessonId == lid }?.content.orEmpty()
                                        val merged = if (existing.isBlank()) txt else "$existing\n\n$txt"
                                        vm.saveNote(lid, merged)
                                    },
                                    onAcceptPrivacyAndEnable = vm::acceptPrivacyAndEnableAI,
                                    onOpenAISettings = { pushOverlay(AppOverlay.Settings(SettingsRoute.AI_PROVIDERS)) },
                                    onOpenAIStudio = { tab -> pushOverlay(AppOverlay.AIStudio(tab)) },
                                    onLanguageClick = { showLanguageSheet = true }
                                )
                            }
                        }
                    } else {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets.safeDrawing.exclude(WindowInsets.ime)
                        ) { overlayPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(overlayPadding),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)) {
                                    when (ov) {
                                        is AppOverlay.LessonDetail -> {
                                            LaunchedEffect(ov.lessonId) {
                                                vm.markLessonVisited(ov.lessonId)
                                            }
                                            LessonDetailScreen(
                                                lessonId = ov.lessonId,
                                                state = state,
                                                onBack = ::popOverlay,
                                                onNavigateLesson = { replaceOverlay(AppOverlay.LessonDetail(it)) },
                                                onOpenLab = { pushOverlay(AppOverlay.Lab(it)) },
                                                onMarkComplete = { vm.setLessonCompleted(ov.lessonId, it) },
                                                onCheckPassed = { vm.setLessonCheckPassed(ov.lessonId, it) },
                                                onToggleBookmark = { vm.toggleBookmark(ov.lessonId) },
                                                onSaveNote = { vm.saveNote(ov.lessonId, it) },
                                                onLanguageClick = { showLanguageSheet = true },
                                                onPracticeLesson = { lid ->
                                                    practiceLessonId = lid
                                                    overlayStack = emptyList()
                                                    currentTab = TopTab.PRACTICE
                                                },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onOpenDerivation = { drvId -> pushOverlay(AppOverlay.Derivations(drvId)) },
                                                onOpenFeynman = { fId -> pushOverlay(AppOverlay.Feynman(initialId = fId)) },
                                                onOpenMission = { mId -> pushOverlay(AppOverlay.DiagnosticMissions(mId)) }
                                            )
                                        }
                                        is AppOverlay.Lab -> {
                                            LabHostScreen(
                                                route = ov.route,
                                                state = state,
                                                vm = vm,
                                                language = lang,
                                                reducedMotion = effectiveReducedMotion,
                                                onBack = ::popOverlay,
                                                onLanguageClick = { showLanguageSheet = true },
                                                onUpdateLiveContext = { liveLabContext = it },
                                                onAskTutor = { pushOverlay(AppOverlay.AITutor(currentTutorContext())) }
                                            )
                                        }
                                        is AppOverlay.AIStudio -> {
                                            AILearningStudioScreen(
                                                state = state,
                                                initialTab = ov.initialTab,
                                                onBack = ::popOverlay,
                                                onGenerateLesson = vm::generateLesson,
                                                onGenerateOutline = vm::generateOutline,
                                                onGenerateExercises = vm::generateExercises,
                                                onGenerateFlashcardDeck = vm::generateFlashcardDeck,
                                                onSaveGeneratedLesson = vm::saveGeneratedLesson,
                                                onDeleteGeneratedLesson = vm::deleteGeneratedLesson,
                                                onSaveGeneratedPath = vm::saveGeneratedPath,
                                                onSaveGeneratedExercises = vm::saveGeneratedExercises,
                                                onSaveGeneratedFlashcardDeck = vm::saveGeneratedFlashcardDeck,
                                                onDeleteFlashcardDeck = vm::deleteFlashcardDeck,
                                                onOpenAISettings = { pushOverlay(AppOverlay.Settings(SettingsRoute.AI_PROVIDERS)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        is AppOverlay.Settings -> {
                                            SettingsScreen(
                                                state = state,
                                                onBack = ::popOverlay,
                                                onThemeMode = vm::setThemeMode,
                                                onAccentHex = vm::setAccentHex,
                                                onFontChoice = vm::setFontChoice,
                                                onFontScale = vm::setFontScale,
                                                onReducedMotion = vm::setReducedMotion,
                                                onExpressiveAnimations = vm::setExpressiveAnimations,
                                                onLiquidGlassNavBar = vm::setLiquidGlassNavBar,
                                                onLiquidGlassTransparency = vm::setLiquidGlassTransparency,
                                                onLanguage = vm::setLanguage,
                                                onShowDerivations = vm::setShowDerivations,
                                                onEnableHints = vm::setEnableHints,
                                                onDefaultDifficulty = vm::setDefaultDifficulty,
                                                onExplanationDepth = vm::setExplanationDepth,
                                                onFeedbackStyle = vm::setFeedbackStyle,
                                                onAutoScrollNext = vm::setAutoScrollNext,
                                                onExportJson = vm::exportBackupJson,
                                                onExportNotes = vm::exportNotesText,
                                                onImportJson = vm::importBackupJson,
                                                onResetProgress = vm::resetAllProgress,
                                                onClearBookmarks = vm::clearBookmarks,
                                                onClearNotes = vm::clearNotes,
                                                onClearProjects = vm::clearAllProjects,
                                                onResetSettings = vm::resetSettings,
                                                onLanguageClick = { showLanguageSheet = true },
                                                initialRoute = ov.initialRoute,
                                                keyVault = vm.keyVault,
                                                onSelectAIProvider = vm::setActiveProvider,
                                                onSaveCustomEndpoint = vm::setCustomEndpoint,
                                                onUpdateAIPermissions = vm::setAIPermissions,
                                                onSaveLearningProfile = vm::setLearningProfile,
                                                onClearConversations = vm::clearAllConversations,
                                                onClearMastery = vm::clearMastery,
                                                onSessionLength = vm::setSessionLength,
                                                onShowWorkedAuto = vm::setShowWorkedAuto,
                                                onNumericTolerance = vm::setNumericTolerance,
                                                onTestConnection = vm::testProviderConnection,
                                                onFetchModels = vm::fetchModelsForProvider,
                                                updateCheckState = updateCheckState,
                                                onAutoCheckUpdates = vm::setAutoCheckUpdates,
                                                onCheckForUpdates = { vm.checkForUpdates(manual = true) },
                                                onOpenUpdateDialog = vm::openUpdateDialog
                                            )
                                        }
                                        AppOverlay.CurriculumMap -> {
                                            CurriculumMapScreen(
                                                state = state,
                                                onBack = ::popOverlay,
                                                onOpenLesson = { lid -> pushOverlay(AppOverlay.LessonDetail(lid)) },
                                                onOpenLab = { lab -> pushOverlay(AppOverlay.Lab(lab)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        is AppOverlay.NumPyLab -> {
                                            NumPyLabScreen(
                                                state = state,
                                                initialCategory = ov.initialCategory,
                                                initialExerciseId = ov.initialExerciseId,
                                                onBack = ::popOverlay,
                                                onSaveDraft = vm::saveNumPyDraft,
                                                onSaveProgress = { id, code, passed, _, err ->
                                                    vm.saveNumPyProgress(id, code, passed, 0, err.orEmpty())
                                                },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        AppOverlay.Glossary -> {
                                            GlossaryScreen(
                                                state = state,
                                                onBack = ::popOverlay,
                                                onToggleFavorite = vm::toggleGlossaryFavorite,
                                                onMarkViewed = vm::markGlossaryViewed,
                                                onOpenLab = { lab -> pushOverlay(AppOverlay.Lab(lab)) },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        AppOverlay.Flashcards -> {
                                            FlashcardsScreen(
                                                state = state,
                                                onBack = ::popOverlay,
                                                onRateCard = { cardId, quality ->
                                                    val rating = when {
                                                        quality <= 2 -> "AGAIN"
                                                        quality == 3 -> "HARD"
                                                        quality >= 5 -> "EASY"
                                                        else -> "GOOD"
                                                    }
                                                    vm.rateFlashcard(cardId, rating)
                                                },
                                                onToggleSaved = vm::toggleFlashcardSaved,
                                                onDeleteAiDeck = vm::deleteFlashcardDeck,
                                                onOpenAIStudio = { pushOverlay(AppOverlay.AIStudio(3)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        AppOverlay.DailyReview -> {
                                            DailyReviewScreen(
                                                state = state,
                                                plan = dailyReviewPlan,
                                                onBack = ::popOverlay,
                                                onSaveSessionState = { dateKey, itemsJson, currentIndex, completedIndicesCsv, correctCount, completed ->
                                                    vm.saveDailyReviewState(
                                                        DailyReviewStateEntity(
                                                            stateId = "today",
                                                            dateKey = dateKey,
                                                            queueJson = itemsJson,
                                                            completedIdsJson = completedIndicesCsv,
                                                            correctIdsJson = correctCount.toString(),
                                                            currentIndex = currentIndex,
                                                            completedAt = if (completed) System.currentTimeMillis() else 0L
                                                        )
                                                    )
                                                },
                                                onRateFlashcard = { cardId, quality ->
                                                    val rating = when {
                                                        quality <= 0 -> "AGAIN"
                                                        quality == 1 -> "HARD"
                                                        quality >= 3 -> "EASY"
                                                        else -> "GOOD"
                                                    }
                                                    vm.rateFlashcard(cardId, rating)
                                                },
                                                onRecordConceptReinforcement = { lessonId, topicId, correct, qIdx ->
                                                    val label = findLesson(lessonId)?.title?.get(lang) ?: topicId
                                                    vm.recordConceptReinforcementResult(lessonId, label, correct, qIdx)
                                                },
                                                onRecordExerciseAttempt = { exId, topicId, topicLabel, correct, hints ->
                                                    vm.recordExerciseAttempt(exId, correct, topicId, topicLabel, "INTERMEDIATE", hints, "")
                                                },
                                                onRecordShapeDrill = { drillId, topicId, correct ->
                                                    val label = TensorShapeDrillsCatalog.allDrills.firstOrNull { it.id == drillId }?.title?.get(lang) ?: topicId
                                                    vm.recordShapeDrillResult(drillId, correct, topicId, label)
                                                },
                                                onSaveFeynman = { promptId, topicId, responseText, scoreBand, checkpointsMet, totalCheckpoints, aiFeedback ->
                                                    val bandStr = when (scoreBand) {
                                                        3 -> "SOLID"
                                                        2 -> "PARTIAL"
                                                        else -> "INCOMPLETE"
                                                    }
                                                    val label = FeynmanCatalog.allPrompts.firstOrNull { it.id == promptId }?.title?.get(lang) ?: topicId
                                                    vm.saveFeynmanAttempt(promptId, responseText, checkpointsMet, totalCheckpoints, bandStr, aiFeedback.orEmpty(), topicId, label)
                                                },
                                                onOpenNumPyExercise = { exId ->
                                                    pushOverlay(AppOverlay.NumPyLab(initialExerciseId = exId))
                                                },
                                                onOpenDerivation = { drvId ->
                                                    pushOverlay(AppOverlay.Derivations(initialId = drvId))
                                                },
                                                onOpenLesson = { lid -> pushOverlay(AppOverlay.LessonDetail(lid)) },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        is AppOverlay.Derivations -> {
                                            DerivationBuilderScreen(
                                                state = state,
                                                initialDerivationId = ov.initialId,
                                                onBack = ::popOverlay,
                                                onRecordStepProgress = { derivationId, stepIndex, _, completed, mistakesAdded, hintsAdded ->
                                                    val d = DerivationCatalog.byId(derivationId)
                                                    vm.recordDerivationProgress(
                                                        derivationId = derivationId,
                                                        completed = completed,
                                                        currentStep = stepIndex,
                                                        mistakesDelta = mistakesAdded,
                                                        hintsDelta = hintsAdded,
                                                        topicId = d?.topicId ?: derivationId,
                                                        topicLabel = d?.topicLabel?.get(lang) ?: derivationId
                                                    )
                                                },
                                                onOpenLesson = { lid -> pushOverlay(AppOverlay.LessonDetail(lid)) },
                                                onOpenLab = { lab -> pushOverlay(AppOverlay.Lab(lab)) },
                                                onOpenGlossary = { pushOverlay(AppOverlay.Glossary) },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        AppOverlay.TensorShapeDrills -> {
                                            TensorShapeDrillsScreen(
                                                state = state,
                                                onBack = ::popOverlay,
                                                onRecordResult = { drillId, topicId, correct ->
                                                    val label = TensorShapeDrillsCatalog.allDrills.firstOrNull { it.id == drillId }?.title?.get(lang) ?: topicId
                                                    vm.recordShapeDrillResult(drillId, correct, topicId, label)
                                                },
                                                onOpenLesson = { lid -> pushOverlay(AppOverlay.LessonDetail(lid)) },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        is AppOverlay.Feynman -> {
                                            FeynmanScreen(
                                                state = state,
                                                initialPromptId = ov.initialId,
                                                initialTab = ov.initialTab,
                                                onBack = ::popOverlay,
                                                onSaveFeynmanAttempt = { promptId, topicId, responseText, scoreBand, checkpointsMet, totalCheckpoints, aiFeedback ->
                                                    val bandStr = when (scoreBand) {
                                                        3 -> "SOLID"
                                                        2 -> "PARTIAL"
                                                        else -> "INCOMPLETE"
                                                    }
                                                    val p = FeynmanCatalog.allPrompts.firstOrNull { it.id == promptId }
                                                    vm.saveFeynmanAttempt(promptId, responseText, checkpointsMet, totalCheckpoints, bandStr, aiFeedback.orEmpty(), topicId, p?.title?.get(lang) ?: topicId)
                                                },
                                                onEvaluateWithAI = { promptTitle, promptQuestion, studentExplanation ->
                                                    val prompt = FeynmanCatalog.allPrompts.firstOrNull { it.title.get(lang) == promptTitle }
                                                    val checkpoints = prompt?.checkpoints?.map { it.label.get(lang) } ?: emptyList()
                                                    val lessonTitle = prompt?.relatedLessonId?.let { findLesson(it)?.title?.get(lang) } ?: promptTitle
                                                    vm.evaluateFeynmanWithAI(promptQuestion, studentExplanation, checkpoints, lessonTitle)
                                                },
                                                onOpenLesson = { lid -> pushOverlay(AppOverlay.LessonDetail(lid)) },
                                                onOpenLab = { lab -> pushOverlay(AppOverlay.Lab(lab)) },
                                                onOpenGlossary = { pushOverlay(AppOverlay.Glossary) },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        is AppOverlay.DiagnosticMissions -> {
                                            DiagnosticMissionsScreen(
                                                state = state,
                                                initialMissionId = ov.initialId,
                                                onBack = ::popOverlay,
                                                onRecordMission = { missionId, topicId, score, selectedFixId, completed ->
                                                    val m = DiagnosticMissionsEngine.byId(missionId)
                                                    vm.recordDiagnosticMission(missionId, completed, score, selectedFixId, topicId, m?.domainTag?.get(lang) ?: topicId)
                                                },
                                                onOpenLesson = { lid -> pushOverlay(AppOverlay.LessonDetail(lid)) },
                                                onOpenLab = { lab -> pushOverlay(AppOverlay.Lab(lab)) },
                                                onOpenBugHunt = { bhId -> pushOverlay(AppOverlay.NumPyLab(initialCategory = NumPyCategory.BUG_HUNT, initialExerciseId = bhId)) },
                                                onAskTutor = { ctx -> pushOverlay(AppOverlay.AITutor(ctx)) },
                                                onLanguageClick = { showLanguageSheet = true }
                                            )
                                        }
                                        is AppOverlay.AITutor -> Unit
                                    }
                                }
                            }
                        }
                    }
                }
            }
                }
                }
        }

        if (showLanguageSheet) {
            LanguagePickerSheet(
                current = lang,
                onSelect = vm::setLanguage,
                onDismiss = { showLanguageSheet = false }
            )
        }

        val activeUpdate = updateCheckState as? UpdateCheckState.UpdateAvailable
        if (showUpdateDialog && activeUpdate != null) {
            UpdateNotificationDialog(
                update = activeUpdate,
                downloadState = updateDownloadState,
                language = lang,
                onInstallClick = vm::downloadAndPrepareUpdate,
                onGrantPermissionClick = vm::openUnknownSourcesSettings,
                onLaunchInstallerAgain = vm::launchPendingInstaller,
                onNeverShowForVersion = vm::neverShowUpdateForVersion,
                onDismiss = vm::dismissUpdateDialog
            )
        }
    }
    }
}

@Composable
private fun AnimatedNavTabIcon(
    tab: TopTab,
    selected: Boolean,
    tapPulse: Int,
    contentDescription: String
) {
    val reducedMotion = LocalReducedMotion.current
    val expressiveMotion = LocalExpressiveMotion.current
    val density = LocalDensity.current
    val liftPx = remember(density) { with(density) { (-3.5).dp.toPx() } }

    val popScale = remember { Animatable(1f) }
    val liftY = remember { Animatable(0f) }
    val tiltDeg = remember { Animatable(0f) }
    var lastHandledPulse by remember { mutableStateOf(tapPulse) }

    val peakTilt = remember(tab) {
        when (tab) {
            TopTab.HOME -> 0f
            TopTab.LEARN -> -7f
            TopTab.LABS -> 10f
            TopTab.PRACTICE -> 7f
            TopTab.PROGRESS -> -5f
        }
    }

    LaunchedEffect(tapPulse, reducedMotion, expressiveMotion) {
        if (tapPulse <= lastHandledPulse) return@LaunchedEffect
        lastHandledPulse = tapPulse
        if (reducedMotion) {
            popScale.snapTo(1f)
            liftY.snapTo(0f)
            tiltDeg.snapTo(0f)
            return@LaunchedEffect
        }
        val peakScale = if (expressiveMotion) 1.28f else 1.14f
        val peakLift = if (expressiveMotion) liftPx else liftPx * 0.5f
        val peakRot = if (expressiveMotion) peakTilt else peakTilt * 0.4f
        val settleScaleSpec = if (expressiveMotion) {
            spring<Float>(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium)
        } else {
            spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        }
        val settleSpec = if (expressiveMotion) {
            spring<Float>(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)
        } else {
            spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        }

        launch {
            popScale.snapTo(0.86f)
            popScale.animateTo(peakScale, tween(85, easing = MotionTokens.StandardEasing))
            popScale.animateTo(1f, settleScaleSpec)
        }
        launch {
            liftY.animateTo(peakLift, tween(90, easing = MotionTokens.StandardEasing))
            liftY.animateTo(0f, settleSpec)
        }
        if (peakRot != 0f) {
            launch {
                tiltDeg.animateTo(peakRot, tween(85, easing = MotionTokens.StandardEasing))
                tiltDeg.animateTo(0f, settleSpec)
            }
        }
    }

    AnimatedContent(
        targetState = selected,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                (fadeIn(tween(140)) + scaleIn(
                    initialScale = 0.72f,
                    animationSpec = if (expressiveMotion) MotionTokens.expressiveSpring() else tween(140)
                )) togetherWith (fadeOut(tween(100)) + scaleOut(targetScale = 0.78f, animationSpec = tween(100)))
            }
        },
        modifier = Modifier.graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
            translationY = liftY.value
            rotationZ = tiltDeg.value
        },
        label = "nav_icon_${tab.name}"
    ) { isSelected ->
        Icon(
            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = contentDescription
        )
    }
}
