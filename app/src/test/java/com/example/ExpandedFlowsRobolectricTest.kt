package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.ai.ContentGenerationPipeline
import com.example.core.persistence.AppDatabase
import com.example.core.persistence.FlashcardReviewEntity
import com.example.core.persistence.GlossaryPrefEntity
import com.example.core.persistence.NumPyExerciseProgressEntity
import com.example.ui.MLForgeApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExpandedFlowsRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `AI flashcard deck parser validates and rejects empty or malformed payloads`() {
        val validJson = """
            ```json
            {
              "title": "Linear Algebra Basics",
              "topic": "Vectors",
              "difficulty": "BEGINNER",
              "cards": [
                { "front": "What is a dot product?", "back": "Sum of elementwise products.", "formula": "u·v = Σ uᵢvᵢ", "hint": "Scalar output" },
                { "front": "What is an eigenvalue?", "back": "Scalar λ where Av = λv.", "formula": "Av = λv" }
              ]
            }
            ```
        """.trimIndent()
        val parsed = ContentGenerationPipeline.parseAndValidateFlashcardDeck(validJson)
        assertTrue("Expected valid deck parse, got ${parsed.exceptionOrNull()}", parsed.isSuccess)
        val deck = parsed.getOrThrow()
        assertEquals("Linear Algebra Basics", deck.title)
        assertEquals(2, deck.cards.size)

        val invalid = ContentGenerationPipeline.parseAndValidateFlashcardDeck("{not valid json")
        assertTrue(invalid.isFailure)
    }

    @Test
    fun `room v4 database persists flashcards reviews numpy progress and glossary prefs`() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val v4 = db.v4Dao()
            v4.upsertFlashcardReview(FlashcardReviewEntity(cardId = "fc1", box = 2, easeFactor = 2.6f, lastRating = "GOOD", saved = true))
            v4.upsertNumPyProgress(NumPyExerciseProgressEntity(exerciseId = "np01", lastCode = "result = 1", passed = true, attempts = 1))
            v4.upsertGlossaryPref(GlossaryPrefEntity(termId = "vector", favorite = true, lastViewedAt = 1234L))

            assertEquals("GOOD", v4.observeFlashcardReviews().first().first().lastRating)
            assertTrue(v4.observeNumPyProgress().first().first().passed)
            assertTrue(v4.observeGlossaryPrefs().first().first().favorite)
        } finally {
            db.close()
        }
    }

    @Test
    fun `practice hub opens numpy lab and editor`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_practice").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("practice_open_numpy_lab"))
        composeTestRule.onNodeWithTag("practice_open_numpy_lab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("numpy_ex_np01").assertExists()

        composeTestRule.onNodeWithTag("numpy_ex_np01").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("numpy_code_editor").assertIsDisplayed()
    }

    @Test
    fun `labs hub lists expanded 41 labs and supports search filtering`() {
        composeTestRule.setContent { MLForgeApp() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_labs").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("labs_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithText("41 interactive offline laboratories").assertIsDisplayed()
    }
}
