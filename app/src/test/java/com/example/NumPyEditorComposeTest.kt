package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.example.core.numpy.allNumPyExercises
import com.example.core.persistence.UserPreferences
import com.example.ui.AppUiState
import com.example.ui.screens.NumPyLabScreen
import com.example.ui.theme.MLForgeTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NumPyEditorComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun numpyLabWorkspaceTabsAndEvaluationWorkEndToEnd() {
        val ex = allNumPyExercises.first()
        var savedPassed = false
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))

        composeRule.setContent {
            MLForgeTheme {
                NumPyLabScreen(
                    state = state,
                    initialExerciseId = ex.id,
                    onBack = {},
                    onSaveDraft = { _, _ -> },
                    onSaveProgress = { _, _, passed, _, _ -> if (passed) savedPassed = true },
                    onAskTutor = {},
                    onLanguageClick = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Opens on Code tab with custom syntax-highlighted editor + toolbar
        composeRule.onNodeWithTag("numpy_tab_code").assertIsDisplayed()
        composeRule.onNodeWithTag("numpy_code_editor").assertIsDisplayed()
        composeRule.onNodeWithTag("numpy_code_column").performScrollToIndex(1)
        composeRule.onNodeWithTag("numpy_code_column").performTouchInput { swipeUp() }
        composeRule.onNodeWithTag("numpy_code_editor_tab").assertIsDisplayed()
        composeRule.onNodeWithTag("numpy_code_editor_dedent").assertIsDisplayed()

        // Problem tab displays prompt, hints, and Load Solution helper
        composeRule.onNodeWithTag("numpy_tab_problem").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("numpy_problem_column").performScrollToIndex(1)
        composeRule.onNodeWithTag("numpy_show_solution_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("numpy_problem_column").performTouchInput { swipeUp() }
        composeRule.onNodeWithTag("numpy_load_solution_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Loading solution returns to Code tab; clicking Evaluate runs NumPyRuntime
        composeRule.onNodeWithTag("numpy_code_editor").assertIsDisplayed()
        composeRule.onNodeWithTag("numpy_eval_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 6_000) { savedPassed }
        assertTrue(savedPassed)

        // Automatically switches to Output tab showing passed results
        composeRule.onNodeWithTag("numpy_output_subtab_tests").assertIsDisplayed()
        composeRule.onNodeWithTag("numpy_output_subtab_stdout").assertIsDisplayed()
        composeRule.onNodeWithTag("numpy_output_subtab_shapes").assertIsDisplayed()
    }
}
