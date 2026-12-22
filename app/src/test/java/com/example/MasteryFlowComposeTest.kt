package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.ui.MLForgeApp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasteryFlowComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `home displays Today's Review card and opens Daily Review screen`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("home_daily_review_card"))
        composeTestRule.onNodeWithTag("home_daily_review_card").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Today's Review").assertIsDisplayed()
    }

    @Test
    fun `practice hub opens derivation builder, shows diagnostic feedback and progressive hint`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_practice").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("practice_open_derivations"))
        composeTestRule.onNodeWithTag("practice_open_derivations").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("deriv_card_deriv_backprop").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // Tap progressive hint, then wrong option, then right option
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("deriv_hint_button"))
        composeTestRule.onNodeWithTag("deriv_hint_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("deriv_opt_bp_s0_b"))
        composeTestRule.onNodeWithTag("deriv_opt_bp_s0_b").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Sum instead of product").assertIsDisplayed()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("deriv_opt_bp_s0_a"))
        composeTestRule.onNodeWithTag("deriv_opt_bp_s0_a").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("deriv_next_step"))
        composeTestRule.onNodeWithTag("deriv_next_step").assertIsDisplayed()
    }

    @Test
    fun `practice hub opens shape drills and verifies answer`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_practice").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("practice_open_shape_drills"))
        composeTestRule.onNodeWithTag("practice_open_shape_drills").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("shape_opt_0"))
        composeTestRule.onNodeWithTag("shape_opt_0").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Shape Verified!"))
        composeTestRule.onNodeWithText("Shape Verified!").assertIsDisplayed()
    }

    @Test
    fun `labs hub opens Live Autograd Lab and switches presets and steps`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_labs").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("labs_search_input").performTextInput("Autograd")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Live Autograd Graph").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("autograd_preset_DEAD_RELU").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("autograd_reset").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("autograd_step_fwd").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("autograd_step_bwd").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `practice hub opens feynman mode and diagnostic missions end-to-end`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        // Feynman & Misconception Traps
        composeTestRule.onNodeWithTag("nav_practice").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("practice_open_feynman"))
        composeTestRule.onNodeWithTag("practice_open_feynman").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("feynman_input").performTextInput(
            "The gradient points uphill of steepest increase so subtracting moves opposite downhill and large eta overshoots."
        )
        composeTestRule.onNodeWithTag("feynman_submit_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("feynman_tab_misconceptions").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("misconception_opt_0").assertExists()

        // Back out to Practice Hub and launch Diagnostic Missions
        composeTestRule.onNodeWithTag("top_bar_back").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("practice_open_missions"))
        composeTestRule.onNodeWithTag("practice_open_missions").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("mission_card_dm01").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("mission_probe_dm01_p1"))
        composeTestRule.onNodeWithTag("mission_probe_dm01_p1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("mission_fix_dm01_i1"))
        composeTestRule.onNodeWithTag("mission_fix_dm01_i1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("mission_cause_0"))
        composeTestRule.onNodeWithTag("mission_cause_0").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("mission_complete_btn"))
        composeTestRule.onNodeWithTag("mission_complete_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Mission Verified & Saved to Progress!").assertIsDisplayed()
    }
}
