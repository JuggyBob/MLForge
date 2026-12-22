package com.example

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.core.data.FeynmanCatalog
import com.example.core.data.TensorShapeDrillsCatalog
import com.example.core.localization.AppLanguage
import com.example.core.persistence.UserPreferences
import com.example.ui.AppUiState
import com.example.ui.labs.ChallengesScreen
import com.example.ui.labs.allChallenges
import com.example.ui.screens.FeynmanScreen
import com.example.ui.screens.TensorShapeDrillsScreen
import com.example.ui.screens.exercisePrefsSubscreen
import com.example.ui.theme.MLForgeTheme
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SquareTileLayoutComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun assertSquare(tag: String) {
        val bounds = composeRule.onNodeWithTag(tag).getBoundsInRoot()
        val width = (bounds.right - bounds.left).value
        val height = (bounds.bottom - bounds.top).value
        assertTrue("Expected non-zero size for $tag, got ${width}x${height}", width >= 40f && height >= 40f)
        assertTrue(
            "Expected square (1:1) proportion for $tag, got ${width}dp x ${height}dp",
            abs(width - height) <= 2f
        )
    }

    @Test
    fun tensorShapeDrillsJumpTilesAreSquare() {
        val firstId = TensorShapeDrillsCatalog.allDrills.first().id
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        composeRule.setContent {
            MLForgeTheme {
                TensorShapeDrillsScreen(
                    state = state,
                    onBack = {},
                    onRecordResult = { _, _, _ -> },
                    onOpenLesson = {},
                    onAskTutor = {},
                    onLanguageClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        assertSquare("shape_jump_$firstId")
    }

    @Test
    fun feynmanChallengesAndExercisePrefTilesAreSquare() {
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        composeRule.setContent {
            MLForgeTheme {
                FeynmanScreen(
                    state = state,
                    onBack = {},
                    onSaveFeynmanAttempt = { _, _, _, _, _, _, _ -> },
                    onEvaluateWithAI = { _, _, _ -> Result.success("") },
                    onOpenLesson = {},
                    onOpenLab = {},
                    onOpenGlossary = {},
                    onAskTutor = {},
                    onLanguageClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        val firstPromptId = FeynmanCatalog.allPrompts.first().id
        assertSquare("feynman_jump_$firstPromptId")
    }

    @Test
    fun challengesAndSessionLengthTilesAreSquare() {
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        composeRule.setContent {
            MLForgeTheme {
                LazyColumn {
                    exercisePrefsSubscreen(
                        state = state,
                        onSessionLength = {},
                        onShowWorkedAuto = {},
                        onNumericTolerance = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertSquare("session_len_5")
    }

    @Test
    fun challengeJumpTilesAreSquare() {
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        composeRule.setContent {
            MLForgeTheme {
                ChallengesScreen(
                    state = state,
                    onRecordChallenge = { _, _, _ -> },
                    language = AppLanguage.EN
                )
            }
        }
        composeRule.waitForIdle()
        assertSquare("challenge_jump_${allChallenges.first().id}")
    }
}
