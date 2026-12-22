package com.example

import com.example.core.data.FlashcardDeckId
import com.example.core.data.allGlossaryTerms
import com.example.core.data.allGlossaryTermsExpanded
import com.example.core.data.glossaryRichDetails
import com.example.core.data.richFlashcardsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlossaryAndFlashcardsTest {

    @Test
    fun `glossary expanded catalog has at least 120 unique terms preserving baseline ids`() {
        assertTrue("Expected >= 120 glossary terms, got ${allGlossaryTermsExpanded.size}", allGlossaryTermsExpanded.size >= 120)
        val ids = allGlossaryTermsExpanded.map { it.id }
        assertEquals("Glossary IDs must be unique", ids.size, ids.distinct().size)
        val idSet = ids.toSet()
        assertTrue("All baseline glossary IDs must be preserved", allGlossaryTerms.all { it.id in idSet })
        // Every cross-link referenced by glossaryRichDetails must resolve to a valid term
        for ((termId, detail) in glossaryRichDetails) {
            assertTrue("Detail key $termId must exist", termId in idSet)
            for (rel in detail.relatedTermIds) {
                assertTrue("Related term $rel from $termId must exist", rel in idSet)
            }
        }
    }

    @Test
    fun `flashcards catalog has at least 100 unique cards spanning all built-in decks`() {
        assertTrue("Expected >= 100 flashcards, got ${richFlashcardsCatalog.size}", richFlashcardsCatalog.size >= 100)
        assertEquals(richFlashcardsCatalog.size, richFlashcardsCatalog.map { it.id }.distinct().size)
        val decksPresent = richFlashcardsCatalog.map { it.deck }.toSet()
        val topicDecks = FlashcardDeckId.entries.filter { it != FlashcardDeckId.ALL }.toSet()
        assertEquals("Expected all 9 built-in topic decks populated", topicDecks.size, decksPresent.size)
        assertEquals(topicDecks, decksPresent)
        assertTrue(richFlashcardsCatalog.all { it.front.isNotBlank() && it.back.isNotBlank() })
    }
}
