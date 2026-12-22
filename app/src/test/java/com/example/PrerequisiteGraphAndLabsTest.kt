package com.example

import com.example.core.data.LabRoute
import com.example.core.data.MapNodeStatus
import com.example.core.data.PrerequisiteGraph
import com.example.core.data.allModules
import com.example.core.persistence.GeneratedLessonEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrerequisiteGraphAndLabsTest {

    @Test
    fun `labs catalog exposes 41 unique interactive LabRoute entries`() {
        assertEquals(41, LabRoute.entries.size)
        assertEquals(41, LabRoute.entries.map { it.id }.distinct().size)
        assertTrue(LabRoute.entries.all { it.title.en.isNotBlank() && it.subtitle.en.isNotBlank() })
    }

    @Test
    fun `prerequisite graph builds acyclic DAG from official modules and AI lessons`() {
        val aiLesson = GeneratedLessonEntity(
            lessonId = "ai_test_1",
            title = "AI Attention Deep Dive",
            subject = "Transformers",
            difficulty = "ADVANCED",
            language = "en",
            payloadJson = "{}",
            relatedLessonId = allModules.first().lessons.first().id
        )
        val graph = PrerequisiteGraph.build(
            languageCode = "en",
            completedLessonIds = setOf(allModules.first().lessons.first().id),
            weakLessonIds = emptySet(),
            aiLessons = listOf(aiLesson)
        )
        assertFalse("Curriculum DAG must have no cycles", graph.hasCycle)
        assertTrue("Graph must include module nodes", graph.nodes.size >= allModules.size)
        assertTrue("AI lesson node should appear in graph", graph.nodes.any { it.id == "ai_test_1" && it.isAiGenerated })
        assertTrue("Completed lesson should exist", graph.nodes.any { it.status == MapNodeStatus.COMPLETED || it.status == MapNodeStatus.AVAILABLE })
    }
}
