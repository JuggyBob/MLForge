package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import com.example.core.ai.AIProviderType
import com.example.core.ai.InMemoryApiKeyVault
import com.example.core.data.DailyReviewEngine
import com.example.core.data.allModules
import com.example.core.localization.AppLanguage
import com.example.core.persistence.ThemeMode
import com.example.core.persistence.UserPreferences
import com.example.ui.AppUiState
import com.example.ui.MLForgeApp
import com.example.ui.components.ForgeCircularLoadingIndicator
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeWavyLoadingBar
import com.example.ui.components.GlassNavItem
import com.example.ui.components.LiquidGlassFloatingNavBar
import com.example.ui.components.LocalExpressiveMotion
import com.example.ui.components.LocalReducedMotion
import com.example.ui.screens.CurriculumMapScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LabsHubScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsRoute
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MLForgeTheme
import com.example.ui.theme.normalizeHexColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OverhaulPolishComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreenHasNoDuplicateDailyReviewOrMasteryStrip() {
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        val plan = DailyReviewEngine.buildPlan(
            targetCount = 8,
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
        composeRule.setContent {
            MLForgeTheme {
                HomeScreen(
                    state = state,
                    dailyReviewPlan = plan,
                    onOpenLesson = {},
                    onOpenLab = {},
                    onNavigateLearn = {},
                    onNavigateLabs = {},
                    onOpenDailyReview = {},
                    onOpenDerivations = {},
                    onOpenBugHunts = {},
                    onOpenShapeDrills = {},
                    onOpenFeynman = {},
                    onOpenMissions = {},
                    onOpenSettings = {},
                    onLanguageClick = {}
                )
            }
        }
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("home_daily_review_card"))
        composeRule.onAllNodesWithTag("home_daily_review_card").assertCountEquals(1)
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("home_tile_derivations"))
        composeRule.onAllNodesWithTag("home_tile_derivations").assertCountEquals(1)
    }

    @Test
    fun practiceScreenHasSingleMasterySystemsSection() {
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        composeRule.setContent {
            MLForgeTheme {
                PracticeHubScreen(
                    state = state,
                    initialLessonId = null,
                    onRecordExercise = { _, _, _, _, _, _, _ -> },
                    onToggleExerciseBookmark = {},
                    onFlashcardKnown = { _, _ -> },
                    onExperimentCompleted = { _, _ -> },
                    onOpenLab = {},
                    onAskTutor = {},
                    onOpenAIStudio = {},
                    onOpenFlashcards = {},
                    onOpenNumPyLab = {},
                    onOpenGlossary = {},
                    onOpenDailyReview = {},
                    onOpenDerivations = {},
                    onOpenBugHunts = {},
                    onOpenShapeDrills = {},
                    onOpenFeynman = {},
                    onOpenMissions = {},
                    onLanguageClick = {}
                )
            }
        }
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("practice_open_daily_review"))
        composeRule.onAllNodesWithTag("practice_open_daily_review").assertCountEquals(1)
    }

    @Test
    fun wavyProgressAndLoadingIndicatorsRenderInBothExpressiveAndReducedMotion() {
        composeRule.setContent {
            MLForgeTheme {
                Column {
                    CompositionLocalProvider(LocalExpressiveMotion provides true, LocalReducedMotion provides false) {
                        ForgeProgressBar(progress = 0.55f)
                        ForgeWavyLoadingBar()
                        ForgeCircularLoadingIndicator()
                    }
                    CompositionLocalProvider(LocalExpressiveMotion provides false, LocalReducedMotion provides true) {
                        ForgeProgressBar(progress = 0.55f)
                        ForgeWavyLoadingBar()
                        ForgeCircularLoadingIndicator()
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun aiProvidersScreenShowsDeprecatedWarningAndOneTapSwitch() {
        val vault = InMemoryApiKeyVault()
        val state = AppUiState(
            prefs = UserPreferences(
                activeProvider = AIProviderType.ANTHROPIC,
                activeModelId = "claude-3-5-sonnet-latest",
                reducedMotion = true
            )
        )
        composeRule.setContent {
            MLForgeTheme {
                SettingsScreen(
                    state = state,
                    onBack = {},
                    onThemeMode = {},
                    onAccentHex = {},
                    onFontChoice = {},
                    onFontScale = {},
                    onReducedMotion = {},
                    onLanguage = {},
                    onShowDerivations = {},
                    onEnableHints = {},
                    onDefaultDifficulty = {},
                    onExplanationDepth = {},
                    onFeedbackStyle = {},
                    onAutoScrollNext = {},
                    onExportJson = { "{}" },
                    onExportNotes = { "" },
                    onImportJson = { Result.success(true) },
                    onResetProgress = {},
                    onClearBookmarks = {},
                    onClearNotes = {},
                    onClearProjects = {},
                    onResetSettings = {},
                    onLanguageClick = {},
                    initialRoute = SettingsRoute.AI_PROVIDERS,
                    keyVault = vault
                )
            }
        }
        composeRule.onNodeWithTag("deprecated_model_warning").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("switch_replacement_model_btn").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("ai_model_id_input").performScrollTo().assertTextContains("claude-sonnet-5-5")
    }

    @Test
    fun liquidGlassNavBarSupportsTapAndDragNavigationAcrossLightDarkAndAmoled() {
        val navItems = listOf(
            GlassNavItem("home", "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            GlassNavItem("learn", "Learn", Icons.Filled.School, Icons.Outlined.School, "nav_learn"),
            GlassNavItem("labs", "Labs", Icons.Filled.Build, Icons.Outlined.Build, "nav_labs"),
            GlassNavItem("practice", "Practice", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle, "nav_practice"),
            GlassNavItem("progress", "Progress", Icons.Filled.TrendingUp, Icons.Outlined.TrendingUp, "nav_progress")
        )
        var latestIndex = 0
        var activeTheme by mutableStateOf(ThemeMode.LIGHT)

        composeRule.setContent {
            MLForgeTheme(themeMode = activeTheme) {
                var selected by remember { mutableIntStateOf(0) }
                LiquidGlassFloatingNavBar(
                    items = navItems,
                    selectedIndex = selected,
                    themeMode = activeTheme,
                    transparency = 0.55f,
                    backdropLayer = null,
                    backdropOriginInRoot = Offset.Zero,
                    onSelectIndex = { idx ->
                        selected = idx
                        latestIndex = idx
                    }
                )
            }
        }

        // Verify tap in Light mode
        composeRule.onNodeWithTag("nav_labs").performClick()
        composeRule.waitForIdle()
        assertEquals(2, latestIndex)
        composeRule.onNodeWithTag("nav_labs").assertIsSelected()

        // Switch to Dark mode and verify drag across bar navigates to the hovered tab on release
        activeTheme = ThemeMode.DARK
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("liquid_glass_nav_bar").performTouchInput {
            down(Offset(width * 0.12f, height * 0.5f))
            moveBy(Offset(width * 0.78f, 0f))
            up()
        }
        composeRule.waitForIdle()
        assertEquals(4, latestIndex)
        composeRule.onNodeWithTag("nav_progress").assertIsSelected()

        // Switch to AMOLED mode and verify tap back to Learn
        activeTheme = ThemeMode.AMOLED
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_learn").performClick()
        composeRule.waitForIdle()
        assertEquals(1, latestIndex)
        composeRule.onNodeWithTag("nav_learn").assertIsSelected()
    }

    @Test
    fun appearanceSettingsTogglesLiquidGlassAndShowsTransparencyControls() {
        composeRule.setContent {
            var prefs by remember {
                mutableStateOf(
                    UserPreferences(
                        liquidGlassNavBar = true,
                        liquidGlassTransparency = 0.55f,
                        reducedMotion = true
                    )
                )
            }
            MLForgeTheme {
                SettingsScreen(
                    state = AppUiState(prefs = prefs),
                    onBack = {},
                    onThemeMode = { prefs = prefs.copy(themeMode = it) },
                    onAccentHex = {},
                    onFontChoice = {},
                    onFontScale = {},
                    onReducedMotion = {},
                    onLiquidGlassNavBar = { prefs = prefs.copy(liquidGlassNavBar = it) },
                    onLiquidGlassTransparency = { prefs = prefs.copy(liquidGlassTransparency = it) },
                    onLanguage = {},
                    onShowDerivations = {},
                    onEnableHints = {},
                    onDefaultDifficulty = {},
                    onExplanationDepth = {},
                    onFeedbackStyle = {},
                    onAutoScrollNext = {},
                    onExportJson = { "{}" },
                    onExportNotes = { "" },
                    onImportJson = { Result.success(true) },
                    onResetProgress = {},
                    onClearBookmarks = {},
                    onClearNotes = {},
                    onClearProjects = {},
                    onResetSettings = {},
                    onLanguageClick = {},
                    initialRoute = SettingsRoute.APPEARANCE
                )
            }
        }

        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("appearance_liquid_glass_card"))
        composeRule.onNodeWithTag("appearance_liquid_glass_toggle").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("appearance_liquid_glass_controls").performScrollTo().assertIsDisplayed()

        // Toggle off -> transparency controls hide
        composeRule.onNodeWithTag("appearance_liquid_glass_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("appearance_liquid_glass_controls").assertCountEquals(0)

        // Toggle back on -> transparency controls re-appear
        composeRule.onNodeWithTag("appearance_liquid_glass_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("appearance_liquid_glass_controls").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun systemDefaultLanguageResolvesSupportedLocalesAndFallsBackToEnglish() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.ITALIAN)
            assertEquals(AppLanguage.IT, AppLanguage.systemDefault())

            Locale.setDefault(Locale.JAPANESE)
            assertEquals(AppLanguage.JA, AppLanguage.systemDefault())

            Locale.setDefault(Locale.FRENCH)
            assertEquals(AppLanguage.FR, AppLanguage.systemDefault())

            Locale.setDefault(Locale.forLanguageTag("pt-BR"))
            assertEquals(AppLanguage.EN, AppLanguage.systemDefault())
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun onboardingSupportsNextPreviousSkipAndLiveLastPageCustomization() {
        var finishedCount = 0
        composeRule.setContent {
            var prefs by remember {
                mutableStateOf(
                    UserPreferences(
                        language = AppLanguage.EN,
                        themeMode = ThemeMode.DARK,
                        liquidGlassNavBar = false,
                        reducedMotion = true
                    )
                )
            }
            CompositionLocalProvider(LocalReducedMotion provides true) {
                MLForgeTheme(themeMode = prefs.themeMode, accentHex = prefs.accentHex, reducedMotion = true) {
                    OnboardingScreen(
                        prefs = prefs,
                        onThemeMode = { prefs = prefs.copy(themeMode = it) },
                        onAccentHex = { prefs = prefs.copy(accentHex = it) },
                        onLiquidGlassNavBar = { prefs = prefs.copy(liquidGlassNavBar = it) },
                        onLanguage = { prefs = prefs.copy(language = it) },
                        onFinish = { finishedCount++ }
                    )
                }
            }
        }

        // Page 0: Skip & Next visible, Previous hidden
        composeRule.onNodeWithTag("onboarding_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_skip_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("onboarding_prev_btn").assertCountEquals(0)

        // Next -> Page 1 reveals Previous
        composeRule.onNodeWithTag("onboarding_next_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_prev_btn").assertIsDisplayed()

        // Previous -> back to Page 0 hides Previous
        composeRule.onNodeWithTag("onboarding_prev_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("onboarding_prev_btn").assertCountEquals(0)

        // Advance to Page 3 (Personalize)
        repeat(3) {
            composeRule.onNodeWithTag("onboarding_next_btn").performClick()
            composeRule.waitForIdle()
        }

        // On last page, Skip is hidden and customization cards are visible
        composeRule.onAllNodesWithTag("onboarding_skip_btn").assertCountEquals(0)
        composeRule.onNodeWithTag("onboard_appearance_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("onboard_theme_light").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboard_liquid_glass_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboard_language_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("onboard_lang_it").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Localized "Get Started" updates immediately to Italian ("Inizia")
        composeRule.onNodeWithTag("onboarding_next_btn").assertTextContains("Inizia")
        composeRule.onNodeWithTag("onboarding_next_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(1, finishedCount)
    }

    @Test
    fun firstLaunchOnboardingGateShowsOnboardingAndTransitionsToHomeOnSkip() {
        composeRule.setContent {
            MLForgeApp(enableOnboardingOnFirstLaunch = true)
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("onboarding_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("onboarding_skip_btn").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("nav_home").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(composeRule.onAllNodesWithTag("nav_home").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun curriculumMapStageHeadersDoNotOverlapLaneZeroLessonNodes() {
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        composeRule.setContent {
            MLForgeTheme {
                CurriculumMapScreen(
                    state = state,
                    onBack = {},
                    onOpenLesson = {},
                    onOpenLab = {},
                    onLanguageClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        val stage1NodeId = allModules.first().lessons.first().id
        val header1Bounds = composeRule.onNodeWithTag("map_stage_header_1").fetchSemanticsNode().boundsInRoot
        val node1Bounds = composeRule.onNodeWithTag("map_node_$stage1NodeId").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Expected Stage 1 header bottom (${header1Bounds.bottom}) to be above first node top (${node1Bounds.top})",
            header1Bounds.bottom <= node1Bounds.top
        )

        val stage2NodeId = allModules[1].lessons.first().id
        val header2Bounds = composeRule.onNodeWithTag("map_stage_header_2").fetchSemanticsNode().boundsInRoot
        val node2Bounds = composeRule.onNodeWithTag("map_node_$stage2NodeId").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Expected Stage 2 header bottom (${header2Bounds.bottom}) to be above lane-0 node top (${node2Bounds.top})",
            header2Bounds.bottom <= node2Bounds.top
        )
    }

    @Test
    fun practiceMetricsAndScreenCardsHaveComfortableNonSquishedDimensions() {
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        composeRule.setContent {
            MLForgeTheme {
                PracticeHubScreen(
                    state = state,
                    initialLessonId = null,
                    onRecordExercise = { _, _, _, _, _, _, _ -> },
                    onToggleExerciseBookmark = {},
                    onFlashcardKnown = { _, _ -> },
                    onExperimentCompleted = { _, _ -> },
                    onOpenLab = {},
                    onAskTutor = {},
                    onOpenAIStudio = {},
                    onOpenFlashcards = {},
                    onOpenNumPyLab = {},
                    onOpenGlossary = {},
                    onOpenDailyReview = {},
                    onOpenDerivations = {},
                    onOpenBugHunts = {},
                    onOpenShapeDrills = {},
                    onOpenFeynman = {},
                    onOpenMissions = {},
                    onLanguageClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        val solvedBounds = composeRule.onNodeWithTag("practice_metric_solved").fetchSemanticsNode().boundsInRoot
        val numpyBounds = composeRule.onNodeWithTag("practice_metric_numpy").fetchSemanticsNode().boundsInRoot
        val mistakesBounds = composeRule.onNodeWithTag("practice_metric_mistakes").fetchSemanticsNode().boundsInRoot

        assertTrue("Solved metric chip height (${solvedBounds.height}) must not be squished", solvedBounds.height >= 70f)
        assertTrue("NumPy metric chip height (${numpyBounds.height}) must not be squished", numpyBounds.height >= 70f)
        assertTrue("Mistakes metric chip height (${mistakesBounds.height}) must not be squished", mistakesBounds.height >= 70f)
        assertTrue("Solved metric chip width (${solvedBounds.width}) should be proportional", solvedBounds.width >= 80f)
    }

    @Test
    fun appearanceSettingsAndColorWheelSupportRawHexadecimalInput() {
        assertEquals("#F59E0B", normalizeHexColor("f59e0b"))
        assertEquals("#00FF88", normalizeHexColor("#0f8"))
        assertEquals(null, normalizeHexColor("#12G45Z"))

        var latestAccent = "#10B981"
        composeRule.setContent {
            var prefs by remember {
                mutableStateOf(
                    UserPreferences(
                        accentHex = latestAccent,
                        reducedMotion = true
                    )
                )
            }
            MLForgeTheme(accentHex = prefs.accentHex, reducedMotion = true) {
                SettingsScreen(
                    state = AppUiState(prefs = prefs),
                    onBack = {},
                    onThemeMode = {},
                    onAccentHex = {
                        latestAccent = it
                        prefs = prefs.copy(accentHex = it)
                    },
                    onFontChoice = {},
                    onFontScale = {},
                    onReducedMotion = {},
                    onLanguage = {},
                    onShowDerivations = {},
                    onEnableHints = {},
                    onDefaultDifficulty = {},
                    onExplanationDepth = {},
                    onFeedbackStyle = {},
                    onAutoScrollNext = {},
                    onExportJson = { "{}" },
                    onExportNotes = { "" },
                    onImportJson = { Result.success(true) },
                    onResetProgress = {},
                    onClearBookmarks = {},
                    onClearNotes = {},
                    onClearProjects = {},
                    onResetSettings = {},
                    onLanguageClick = {},
                    initialRoute = SettingsRoute.APPEARANCE
                )
            }
        }

        // Inline raw hex entry (without '#' prefix, lowercase)
        composeRule.onNodeWithTag("appearance_hex_input").performScrollTo().performTextReplacement("f59e0b")
        composeRule.onNodeWithTag("appearance_apply_hex_btn").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals("#F59E0B", latestAccent)

        // Invalid hex disables Apply button
        composeRule.onNodeWithTag("appearance_hex_input").performScrollTo().performTextReplacement("ZZZZ")
        composeRule.onNodeWithTag("appearance_apply_hex_btn").performScrollTo().assertIsNotEnabled()

        // Color wheel dialog also accepts 3-digit shorthand hex
        composeRule.onNodeWithTag("open_color_wheel").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("color_wheel_hex_input").performScrollTo().performTextReplacement("#0f8")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("apply_custom_color").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals("#00FF88", latestAccent)
    }
}
