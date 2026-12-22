package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.ui.MLForgeApp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MLForgeRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name matches ML Forge`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ML Forge", context.getString(R.string.app_name))
    }

    @Test
    fun `home loads and global language switcher switches to Italian Spanish and Japanese live`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("ML Forge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_quick_button").performClick()
        composeTestRule.waitForIdle()

        listOf("en", "it", "es", "fr", "de", "ru", "zh", "ja").forEach { code ->
            composeTestRule.onNodeWithTag("lang_option_$code").assertExists()
        }

        composeTestRule.onNodeWithTag("lang_option_it").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            try {
                composeTestRule.onNodeWithText("Bentornato").assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
        composeTestRule.onNodeWithText("Bentornato").assertIsDisplayed()

        // Switch live to Spanish
        composeTestRule.onNodeWithTag("language_quick_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lang_option_es").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            try {
                composeTestRule.onNodeWithText("Bienvenido de nuevo").assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
        composeTestRule.onNodeWithText("Aprender").assertIsDisplayed()

        // Switch live to Japanese
        composeTestRule.onNodeWithTag("language_quick_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lang_option_ja").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            try {
                composeTestRule.onNodeWithText("おかえりなさい").assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
        composeTestRule.onNodeWithText("学ぶ").assertIsDisplayed()

        // Restore English so subsequent tests sharing process DataStore start in EN
        composeTestRule.onNodeWithTag("language_quick_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lang_option_en").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            try {
                composeTestRule.onNodeWithText("Welcome back").assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    @Test
    fun `navigation across Learn Labs Practice Progress and Settings works`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_learn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("curriculum_search").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_labs").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Vector Plane").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_practice").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_start_session").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_progress").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Quiz accuracy").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_row_appearance").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_row_language").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_row_appearance").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("theme_amoled").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_color_wheel").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `lesson reader supports next previous and outline sheet navigation`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_learn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Functions: Inputs & Outputs").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("lesson_outline_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lesson_prev_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("lesson_prev_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lesson_outline_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `global AI tutor button opens tutor with privacy notice and settings navigation`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("global_ai_tutor_fab").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_accept_privacy_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_context_preview_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_chat_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_send_btn").assertIsDisplayed()
    }

    @Test
    fun `appearance font strip opens preview sheet and applies font cleanly`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_row_appearance").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("appearance_font_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("font_card_LATO").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            composeTestRule.onAllNodesWithTag("apply_font_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("apply_font_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `opening a lab exposes top bar AI tutor action`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_labs").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Vector Plane").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("lab_ai_tutor_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_chat_input").assertIsDisplayed()
    }
}
