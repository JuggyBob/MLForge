package com.example

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.example.core.data.richFlashcardsCatalog
import com.example.core.persistence.UserPreferences
import com.example.ui.AppUiState
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.theme.MLForgeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FlashcardsPolishComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hintPopupAppearsDirectlyBelowHintButtonAndRatingAdvancesWithFeedback() {
        val firstCard = richFlashcardsCatalog.first()
        var ratedQuality: Int? = null
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))

        composeRule.setContent {
            MLForgeTheme {
                FlashcardsScreen(
                    state = state,
                    onBack = {},
                    onRateCard = { _, quality -> ratedQuality = quality },
                    onToggleSaved = {},
                    onDeleteAiDeck = {},
                    onOpenAIStudio = {},
                    onLanguageClick = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Hint popup is initially closed
        composeRule.onAllNodesWithTag("flashcard_hint_popup").assertCountEquals(0)
        composeRule.onNodeWithText(firstCard.front).assertIsDisplayed()

        // Scroll to & click Hint button -> popup opens directly below it
        composeRule.onNodeWithTag("flashcard_hint_btn").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("flashcard_hint_popup").performScrollTo().assertIsDisplayed()
        firstCard.hint?.let { hintText ->
            composeRule.onNodeWithText(hintText).assertIsDisplayed()
        }

        val hintBtnBounds = composeRule.onNodeWithTag("flashcard_hint_btn").getBoundsInRoot()
        val popupBounds = composeRule.onNodeWithTag("flashcard_hint_popup").getBoundsInRoot()
        assertTrue(
            "Expected hint popup (top=${popupBounds.top}) to render below Hint button (bottom=${hintBtnBounds.bottom})",
            popupBounds.top >= hintBtnBounds.bottom - 2.dp
        )

        // Dismiss hint popup
        composeRule.onNodeWithTag("flashcard_hint_close_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("flashcard_hint_popup").assertCountEquals(0)

        // Flip card shows answer
        composeRule.onNodeWithTag("flashcard_3d_surface").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ANSWER").assertIsDisplayed()

        // Rate Good -> invokes callback, updates feedback pill & moves to card 2
        composeRule.onNodeWithTag("fc_rate_good").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(4, ratedQuality)
        composeRule.onNodeWithText("Saved: Good").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(richFlashcardsCatalog[1].front).performScrollTo().assertIsDisplayed()

        // Navigate back to card 1 -> feedback pill clears and card 1 reappears
        composeRule.onNodeWithTag("flashcard_prev_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("Saved: Good").assertCountEquals(0)
        composeRule.onNodeWithText(firstCard.front).performScrollTo().assertIsDisplayed()
    }
}
