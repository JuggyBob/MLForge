package com.example.core.data

import com.example.core.persistence.GeneratedLessonEntity

enum class MapNodeStatus {
    COMPLETED,
    AVAILABLE,
    LOCKED,
    NEEDS_REVIEW
}

data class CurriculumNode(
    val id: String,
    val title: String,
    val moduleId: String,
    val moduleTitle: String,
    val stageNumber: Int,
    val difficulty: Difficulty,
    val prerequisites: List<String>,
    val unlocks: List<String>,
    val linkedLab: LabRoute?,
    val isAiGenerated: Boolean,
    val status: MapNodeStatus,
    val tier: Int,
    val lane: Int
)

data class CurriculumEdge(
    val fromId: String,
    val toId: String
)

data class PrerequisiteGraphData(
    val nodes: List<CurriculumNode>,
    val edges: List<CurriculumEdge>,
    val hasCycle: Boolean,
    val cycleIds: Set<String>
)

object PrerequisiteGraph {
    fun build(
        languageCode: String = "en",
        completedLessonIds: Set<String> = emptySet(),
        weakLessonIds: Set<String> = emptySet(),
        aiLessons: List<GeneratedLessonEntity> = emptyList()
    ): PrerequisiteGraphData {
        val rawNodes = mutableListOf<RawNode>()
        val validIds = mutableSetOf<String>()

        for (mod in allModules) {
            val modTitle = mod.title.en
            mod.lessons.forEachIndexed { idx, l ->
                validIds.add(l.id)
                val title = if (languageCode == "it") l.title.it else l.title.en
                rawNodes.add(
                    RawNode(
                        id = l.id,
                        title = title,
                        moduleId = mod.id,
                        moduleTitle = modTitle,
                        stageNumber = mod.stageNumber,
                        difficulty = l.difficulty,
                        rawPrereqs = l.prerequisites,
                        fallbackPrereq = if (idx > 0) mod.lessons[idx - 1].id else null,
                        linkedLab = l.linkedLab,
                        isAiGenerated = false
                    )
                )
            }
        }

        // Attach saved AI-generated lessons into the graph under a dedicated optional track
        aiLessons.forEachIndexed { idx, gl ->
            validIds.add(gl.lessonId)
            val diff = runCatching { Difficulty.valueOf(gl.difficulty.uppercase()) }.getOrDefault(Difficulty.INTERMEDIATE)
            rawNodes.add(
                RawNode(
                    id = gl.lessonId,
                    title = gl.title,
                    moduleId = "mod_ai_custom",
                    moduleTitle = "AI Custom Library",
                    stageNumber = allModules.size + 1,
                    difficulty = diff,
                    rawPrereqs = emptyList(),
                    fallbackPrereq = if (idx > 0) aiLessons[idx - 1].lessonId else null,
                    linkedLab = null,
                    isAiGenerated = true
                )
            )
        }

        val prereqsMap = mutableMapOf<String, List<String>>()
        val unlocksMap = mutableMapOf<String, MutableList<String>>()
        val edges = mutableListOf<CurriculumEdge>()

        for (rn in rawNodes) {
            val explicit = rn.rawPrereqs.filter { it in validIds && it != rn.id }.distinct()
            val finalPrereqs = if (explicit.isNotEmpty()) explicit else listOfNotNull(rn.fallbackPrereq?.takeIf { it in validIds && it != rn.id })
            prereqsMap[rn.id] = finalPrereqs
            for (p in finalPrereqs) {
                edges.add(CurriculumEdge(p, rn.id))
                unlocksMap.getOrPut(p) { mutableListOf() }.add(rn.id)
            }
        }

        // Cycle detection via Kahn's topological sort
        val inDegree = rawNodes.associate { it.id to (prereqsMap[it.id]?.size ?: 0) }.toMutableMap()
        val queue = ArrayDeque<String>()
        inDegree.forEach { (id, deg) -> if (deg == 0) queue.add(id) }
        val topoOrder = mutableListOf<String>()
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            topoOrder.add(cur)
            for (nxt in unlocksMap[cur].orEmpty()) {
                val nd = (inDegree[nxt] ?: 1) - 1
                inDegree[nxt] = nd
                if (nd == 0) queue.add(nxt)
            }
        }
        val visitedSet = topoOrder.toSet()
        val cycleIds = validIds - visitedSet

        // Group visually into compact stage-based columns (tier = stageNumber - 1) and lesson lane
        val laneCounters = mutableMapOf<Int, Int>()
        val nodes = rawNodes.map { rn ->
            val prereqs = prereqsMap[rn.id].orEmpty()
            val status = when {
                rn.id in weakLessonIds -> MapNodeStatus.NEEDS_REVIEW
                rn.id in completedLessonIds -> MapNodeStatus.COMPLETED
                prereqs.all { it in completedLessonIds } -> MapNodeStatus.AVAILABLE
                else -> MapNodeStatus.LOCKED
            }
            val tier = (rn.stageNumber - 1).coerceAtLeast(0)
            val lane = laneCounters.getOrDefault(tier, 0)
            laneCounters[tier] = lane + 1
            CurriculumNode(
                id = rn.id,
                title = rn.title,
                moduleId = rn.moduleId,
                moduleTitle = rn.moduleTitle,
                stageNumber = rn.stageNumber,
                difficulty = rn.difficulty,
                prerequisites = prereqs,
                unlocks = unlocksMap[rn.id].orEmpty(),
                linkedLab = rn.linkedLab,
                isAiGenerated = rn.isAiGenerated,
                status = status,
                tier = tier,
                lane = lane
            )
        }

        return PrerequisiteGraphData(
            nodes = nodes,
            edges = edges,
            hasCycle = cycleIds.isNotEmpty(),
            cycleIds = cycleIds
        )
    }

    private data class RawNode(
        val id: String,
        val title: String,
        val moduleId: String,
        val moduleTitle: String,
        val stageNumber: Int,
        val difficulty: Difficulty,
        val rawPrereqs: List<String>,
        val fallbackPrereq: String?,
        val linkedLab: LabRoute?,
        val isAiGenerated: Boolean
    )
}
