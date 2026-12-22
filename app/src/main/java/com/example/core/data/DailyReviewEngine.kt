package com.example.core.data

import com.example.core.localization.AppLanguage
import com.example.core.localization.LText
import com.example.core.localization.tr
import com.example.core.numpy.NumPyExercise
import com.example.core.numpy.allNumPyExercises
import com.example.core.persistence.ConceptMasteryEntity
import com.example.core.persistence.ConceptReinforcementEntity
import com.example.core.persistence.DailyReviewStateEntity
import com.example.core.persistence.DerivationProgressEntity
import com.example.core.persistence.ExerciseAttemptEntity
import com.example.core.persistence.FeynmanAttemptEntity
import com.example.core.persistence.FlashcardReviewEntity
import com.example.core.persistence.LessonProgressEntity
import com.example.core.persistence.NumPyExerciseProgressEntity
import com.example.core.persistence.ShapeDrillProgressEntity
import java.util.Calendar
import java.util.Locale

enum class DailyReviewItemType(val label: LText) {
    FLASHCARD(LText("Flashcard", "Flashcard")),
    CONCEPT_CHECK(LText("Concept Recall", "Ripasso Concetto")),
    EXERCISE(LText("Targeted Practice", "Esercizio Mirato")),
    NUMPY_DRILL(LText("NumPy / Debug", "NumPy / Debug")),
    SHAPE_DRILL(LText("Tensor Shape", "Shape Tensori")),
    MISCONCEPTION(LText("Misconception Check", "Verifica Trappola")),
    DERIVATION_MINI(LText("Derivation Step", "Passaggio Derivazione")),
    FEYNMAN_PROMPT(LText("Explain It Back", "Metodo Feynman"))
}

enum class DailyReviewAvailability {
    NO_HISTORY_YET,
    DUE_NOW,
    IN_PROGRESS,
    COMPLETED_TODAY,
    ALL_CAUGHT_UP
}

data class DailyReviewItem(
    val id: String,
    val type: DailyReviewItemType,
    val topicId: String,
    val refId: String,
    val title: LText,
    val reasonTag: LText,
    val priorityScore: Double,
    val variantIndex: Int = 0
)

data class DailyReviewPlan(
    val dateKey: String,
    val availability: DailyReviewAvailability,
    val items: List<DailyReviewItem>,
    val completedIndices: Set<Int> = emptySet(),
    val correctCount: Int = 0,
    val currentIndex: Int = 0,
    val estimatedMinutes: Int,
    val dueBreakdown: Map<DailyReviewItemType, Int>
) {
    val totalCount: Int get() = items.size
    val remainingCount: Int get() = (items.size - completedIndices.size).coerceAtLeast(0)
}

data class LessonConceptQuestion(
    val prompt: LText,
    val options: List<LText>,
    val correctIndex: Int,
    val explanation: LText
)

object DailyReviewEngine {
    const val DAY_MS: Long = 24L * 60L * 60L * 1000L

    fun todayDateKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun buildPlan(
        nowMs: Long = System.currentTimeMillis(),
        targetCount: Int = 8,
        lessonProgress: List<LessonProgressEntity>,
        flashcardReviews: List<FlashcardReviewEntity>,
        conceptReinforcements: List<ConceptReinforcementEntity>,
        exerciseAttempts: List<ExerciseAttemptEntity>,
        conceptMastery: List<ConceptMasteryEntity>,
        numPyProgress: List<NumPyExerciseProgressEntity>,
        derivationProgress: List<DerivationProgressEntity>,
        shapeDrillProgress: List<ShapeDrillProgressEntity>,
        feynmanAttempts: List<FeynmanAttemptEntity>,
        savedState: DailyReviewStateEntity?,
        allAvailableLessons: List<Lesson> = allLessons
    ): DailyReviewPlan {
        val dateKey = todayDateKey(nowMs)

        // Check persisted session for today
        if (savedState != null && savedState.dateKey == dateKey && savedState.queueJson.isNotBlank()) {
            val restoredItems = deserializeItems(savedState.queueJson)
            val completedSet = deserializeIntSet(savedState.completedIdsJson)
            val restoredCorrect = savedState.correctIdsJson.trim().toIntOrNull()
                ?: deserializeIntSet(savedState.correctIdsJson).size
            if (savedState.completedAt > 0L && restoredItems.isNotEmpty()) {
                return DailyReviewPlan(
                    dateKey = dateKey,
                    availability = DailyReviewAvailability.COMPLETED_TODAY,
                    items = restoredItems,
                    completedIndices = completedSet,
                    correctCount = restoredCorrect,
                    currentIndex = restoredItems.size,
                    estimatedMinutes = 0,
                    dueBreakdown = restoredItems.groupingBy { it.type }.eachCount()
                )
            } else if (restoredItems.isNotEmpty() && savedState.currentIndex < restoredItems.size) {
                return DailyReviewPlan(
                    dateKey = dateKey,
                    availability = DailyReviewAvailability.IN_PROGRESS,
                    items = restoredItems,
                    completedIndices = completedSet,
                    correctCount = restoredCorrect,
                    currentIndex = savedState.currentIndex.coerceIn(0, restoredItems.lastIndex),
                    estimatedMinutes = ((restoredItems.size - completedSet.size) * 0.9f).toInt().coerceAtLeast(1),
                    dueBreakdown = restoredItems.groupingBy { it.type }.eachCount()
                )
            }
        }

        val completedLessons = lessonProgress.filter { it.completed }
        val hasAnyLearningHistory = completedLessons.isNotEmpty() ||
            flashcardReviews.isNotEmpty() ||
            exerciseAttempts.isNotEmpty() ||
            numPyProgress.isNotEmpty() ||
            derivationProgress.isNotEmpty() ||
            shapeDrillProgress.isNotEmpty() ||
            feynmanAttempts.isNotEmpty()

        if (!hasAnyLearningHistory) {
            return DailyReviewPlan(
                dateKey = dateKey,
                availability = DailyReviewAvailability.NO_HISTORY_YET,
                items = emptyList(),
                estimatedMinutes = 0,
                dueBreakdown = emptyMap()
            )
        }

        val candidates = mutableListOf<DailyReviewItem>()

        // 1. Due SM-2/Leitner Flashcards
        val cardMap = flashcardReviews.associateBy { it.cardId }
        richFlashcardsCatalog.forEach { card ->
            val rev = cardMap[card.id]
            if (rev != null && rev.nextReviewAt > 0L && rev.nextReviewAt <= nowMs) {
                val overdueDays = ((nowMs - rev.nextReviewAt).toDouble() / DAY_MS).coerceAtLeast(0.0)
                candidates += DailyReviewItem(
                    id = "fc_${card.id}",
                    type = DailyReviewItemType.FLASHCARD,
                    topicId = card.deck.name.lowercase(),
                    refId = card.id,
                    title = LText(card.front, card.front),
                    reasonTag = LText(
                        if (overdueDays >= 1.0) "Overdue for spaced review" else "Due for spaced review",
                        if (overdueDays >= 1.0) "In ritardo per ripasso" else "Scaduta per ripasso"
                    ),
                    priorityScore = 88.0 + minOf(20.0, overdueDays * 4.0) + if (rev.box <= 1) 8.0 else 0.0
                )
            }
        }

        // Starter flashcards if user has completed lessons/exercises but zero flashcards reviewed yet
        if (flashcardReviews.isEmpty() && completedLessons.isNotEmpty()) {
            richFlashcardsCatalog.take(3).forEachIndexed { idx, card ->
                candidates += DailyReviewItem(
                    id = "fc_starter_${card.id}",
                    type = DailyReviewItemType.FLASHCARD,
                    topicId = card.deck.name.lowercase(),
                    refId = card.id,
                    title = LText(card.front, card.front),
                    reasonTag = LText("Spaced recall starter", "Avvio ripasso attivo"),
                    priorityScore = 52.0 - idx * 2.0
                )
            }
        }

        // 2. Decaying Completed Lessons (3 / 7 / 21-day spacing via ConceptReinforcementEntity or completedAt)
        val reinforcementMap = conceptReinforcements.associateBy { it.lessonId }
        val lessonLookup = allAvailableLessons.associateBy { it.id }
        completedLessons.forEach { prog ->
            val lesson = lessonLookup[prog.lessonId] ?: return@forEach
            val cr = reinforcementMap[prog.lessonId]
            val baseCompletedAt = when {
                prog.completedAt > 0L -> prog.completedAt
                prog.lastVisitedAt > 0L -> prog.lastVisitedAt
                else -> 0L
            }
            val dueAt = when {
                cr != null -> cr.nextDueAt
                baseCompletedAt > 0L -> baseCompletedAt + 3L * DAY_MS
                else -> Long.MAX_VALUE
            }
            if (dueAt <= nowMs) {
                val overdueDays = ((nowMs - dueAt).toDouble() / DAY_MS).coerceAtLeast(0.0)
                val intervalLabel = cr?.stageDay ?: 3
                val variant = ((cr?.lastQuestionIndex ?: -1) + 1) % 3
                candidates += DailyReviewItem(
                    id = "cr_${lesson.id}",
                    type = DailyReviewItemType.CONCEPT_CHECK,
                    topicId = lesson.moduleId,
                    refId = lesson.id,
                    title = lesson.title,
                    reasonTag = LText(
                        "${intervalLabel}-day memory check",
                        "Verifica memoria ${intervalLabel}g"
                    ),
                    priorityScore = 96.0 + minOf(25.0, overdueDays * 5.0),
                    variantIndex = variant
                )
            }
        }

        // 3. Targeted Practice (mistakes & weak concepts — preferring sibling exercise on same lesson/topic!)
        val attemptMap = exerciseAttempts.associateBy { it.exerciseId }
        val weakTopicIds = conceptMastery.filter { it.attemptsCount >= 1 && it.score < 0.72f }.map { it.topicId }.toSet()
        val mistakeExs = exerciseAttempts.filter { !it.lastCorrect }
        val chosenExerciseIds = mutableSetOf<String>()

        mistakeExs.forEach { wrong ->
            val orig = curatedRichExercises.firstOrNull { it.id == wrong.exerciseId } ?: return@forEach
            // Prefer a sibling exercise on the same lessonId so we test transfer, not rote memory
            val sibling = curatedRichExercises.firstOrNull {
                it.id != orig.id &&
                    it.id !in chosenExerciseIds &&
                    it.lessonId != null &&
                    it.lessonId == orig.lessonId &&
                    (attemptMap[it.id]?.lastCorrect != true)
            } ?: orig
            if (chosenExerciseIds.add(sibling.id)) {
                val ageDays = ((nowMs - wrong.updatedAt).coerceAtLeast(0L).toDouble() / DAY_MS)
                candidates += DailyReviewItem(
                    id = "ex_${sibling.id}",
                    type = DailyReviewItemType.EXERCISE,
                    topicId = sibling.lessonId ?: sibling.subject.en,
                    refId = sibling.id,
                    title = sibling.title,
                    reasonTag = LText(
                        if (sibling.id != orig.id) "Sibling transfer check" else "Fix recent mistake",
                        if (sibling.id != orig.id) "Esercizio gemello di rinforzo" else "Correggi errore recente"
                    ),
                    priorityScore = 92.0 - minOf(12.0, ageDays * 1.5)
                )
            }
        }

        // Fill with weak-topic exercises if few mistakes
        curatedRichExercises.filter { ex ->
            val tid = ex.lessonId ?: ex.subject.en
            (tid in weakTopicIds) && ex.id !in chosenExerciseIds && (attemptMap[ex.id]?.lastCorrect != true)
        }.take(2).forEach { ex ->
            if (chosenExerciseIds.add(ex.id)) {
                candidates += DailyReviewItem(
                    id = "ex_weak_${ex.id}",
                    type = DailyReviewItemType.EXERCISE,
                    topicId = ex.lessonId ?: ex.subject.en,
                    refId = ex.id,
                    title = ex.title,
                    reasonTag = LText("Weak concept practice", "Rinforzo punto debole"),
                    priorityScore = 80.0
                )
            }
        }

        // 4. NumPy / Bug Hunt / Shape Drills / Misconception / Derivation / Feynman (1–2 high-leverage items)
        val passedNumPy = numPyProgress.filter { it.passed }.map { it.exerciseId }.toSet()
        val failedOrNextBugHunt = allNumPyExercises.firstOrNull { ex ->
            val prog = numPyProgress.firstOrNull { it.exerciseId == ex.id }
            (prog != null && !prog.passed) || (ex.isBugHunt && ex.id !in passedNumPy)
        }
        if (failedOrNextBugHunt != null && completedLessons.size >= 2) {
            candidates += DailyReviewItem(
                id = "np_${failedOrNextBugHunt.id}",
                type = DailyReviewItemType.NUMPY_DRILL,
                topicId = failedOrNextBugHunt.mathConcept,
                refId = failedOrNextBugHunt.id,
                title = LText(failedOrNextBugHunt.title, failedOrNextBugHunt.title),
                reasonTag = LText(
                    if (failedOrNextBugHunt.isBugHunt) "NumPy Bug Hunt" else "NumPy coding transfer",
                    if (failedOrNextBugHunt.isBugHunt) "Caccia ai Bug NumPy" else "Pratica NumPy"
                ),
                priorityScore = if (numPyProgress.any { it.exerciseId == failedOrNextBugHunt.id && !it.passed }) 86.0 else 68.0
            )
        }

        val solvedShapes = shapeDrillProgress.filter { it.solved }.map { it.drillId }.toSet()
        val nextShape = TensorShapeDrillsCatalog.allDrills.firstOrNull { it.id !in solvedShapes }
        if (nextShape != null && completedLessons.size >= 2) {
            candidates += DailyReviewItem(
                id = "ts_${nextShape.id}",
                type = DailyReviewItemType.SHAPE_DRILL,
                topicId = nextShape.topicId,
                refId = nextShape.id,
                title = nextShape.title,
                reasonTag = LText("Shape fluency drill", "Esercizio rapido shape"),
                priorityScore = 66.0
            )
        }

        // Relevant Misconception check matching completed lessons
        val completedIds = completedLessons.map { it.lessonId }.toSet()
        val matchingMisc = FeynmanCatalog.allMisconceptions.firstOrNull { it.relatedLessonId in completedIds }
            ?: FeynmanCatalog.allMisconceptions.firstOrNull()
        if (matchingMisc != null && completedLessons.isNotEmpty()) {
            candidates += DailyReviewItem(
                id = "mc_${matchingMisc.id}",
                type = DailyReviewItemType.MISCONCEPTION,
                topicId = matchingMisc.topicId,
                refId = matchingMisc.id,
                title = matchingMisc.claimTitle,
                reasonTag = LText("Misconception probe", "Verifica trappola concettuale"),
                priorityScore = 72.0
            )
        }

        // Derivation mini-step if an in-progress derivation exists
        val activeDeriv = derivationProgress.firstOrNull { !it.completed && it.currentStep > 0 }
            ?.let { p -> DerivationCatalog.byId(p.derivationId) }
        if (activeDeriv != null) {
            candidates += DailyReviewItem(
                id = "dv_${activeDeriv.id}",
                type = DailyReviewItemType.DERIVATION_MINI,
                topicId = activeDeriv.topicId,
                refId = activeDeriv.id,
                title = activeDeriv.title,
                reasonTag = LText("Resume derivation step", "Riprendi derivazione"),
                priorityScore = 75.0
            )
        }

        // Feynman check matching a completed lesson not yet solidly explained
        val solidFeynmanIds = feynmanAttempts.filter { it.confidenceBand == "SOLID" }.map { it.promptId }.toSet()
        val dueFeynman = FeynmanCatalog.allPrompts.firstOrNull {
            it.relatedLessonId in completedIds && it.id !in solidFeynmanIds
        }
        if (dueFeynman != null) {
            candidates += DailyReviewItem(
                id = "fy_${dueFeynman.id}",
                type = DailyReviewItemType.FEYNMAN_PROMPT,
                topicId = dueFeynman.topicId,
                refId = dueFeynman.id,
                title = dueFeynman.title,
                reasonTag = LText("Explain it back in 2 sentences", "Spiegalo con parole tue"),
                priorityScore = 70.0
            )
        }

        if (candidates.isEmpty()) {
            return DailyReviewPlan(
                dateKey = dateKey,
                availability = DailyReviewAvailability.ALL_CAUGHT_UP,
                items = emptyList(),
                estimatedMinutes = 0,
                dueBreakdown = emptyMap()
            )
        }

        // Balance modalities: sort deterministically, cap flashcards at <= 50% when other modalities exist
        val sorted = candidates.sortedWith(
            compareByDescending<DailyReviewItem> { it.priorityScore }.thenBy { it.id }
        )
        val nonCards = sorted.filter { it.type != DailyReviewItemType.FLASHCARD }
        val cards = sorted.filter { it.type == DailyReviewItemType.FLASHCARD }

        val selected = mutableListOf<DailyReviewItem>()
        val maxCards = if (nonCards.isNotEmpty()) (targetCount / 2).coerceAtLeast(1) else targetCount
        val chosenCards = cards.take(maxCards)
        val chosenNonCards = nonCards.take((targetCount - chosenCards.size).coerceAtLeast(0))

        // Interleave cleanly so sessions feel varied rather than monotonous blocks
        var ci = 0
        var ni = 0
        while (selected.size < targetCount && (ci < chosenCards.size || ni < chosenNonCards.size)) {
            if (ni < chosenNonCards.size) selected += chosenNonCards[ni++]
            if (selected.size >= targetCount) break
            if (ni < chosenNonCards.size && ni >= ci + 1) selected += chosenNonCards[ni++]
            if (selected.size >= targetCount) break
            if (ci < chosenCards.size) selected += chosenCards[ci++]
        }

        // Top up from remaining items if needed
        if (selected.size < targetCount) {
            val usedIds = selected.map { it.id }.toSet()
            val extraNon = nonCards.filterNot { it.id in usedIds }.take(targetCount - selected.size)
            selected += extraNon
        }

        return DailyReviewPlan(
            dateKey = dateKey,
            availability = DailyReviewAvailability.DUE_NOW,
            items = selected,
            estimatedMinutes = (selected.size * 0.85f).toInt().coerceAtLeast(2),
            dueBreakdown = selected.groupingBy { it.type }.eachCount()
        )
    }

    /** Generates rotating conceptual check variants for any completed lesson so checks don't repeat identically. */
    fun buildLessonConceptQuestion(lesson: Lesson, variantIndex: Int): LessonConceptQuestion {
        val mod = ((variantIndex % 3) + 3) % 3
        val baseCheck = lesson.check
        if ((mod == 0 || lesson.objectives.isEmpty()) && baseCheck != null) {
            return LessonConceptQuestion(
                prompt = baseCheck.question,
                options = baseCheck.options,
                correctIndex = baseCheck.correctIndex,
                explanation = baseCheck.explanation
            )
        }
        val primaryObjective = lesson.objectives.firstOrNull() ?: lesson.summary
        if (mod == 1 || (mod == 0 && baseCheck == null)) {
            val wrongA = lesson.commonMistake
            return LessonConceptQuestion(
                prompt = LText(
                    "Which statement accurately reflects the core takeaway from this lesson?",
                    "Quale affermazione riassume correttamente il punto chiave di questa lezione?"
                ),
                options = listOf(
                    primaryObjective,
                    wrongA,
                    LText("The parameter should always be set to zero before any training loop starts.", "Il parametro va sempre impostato a zero prima di iniziare.")
                ),
                correctIndex = 0,
                explanation = lesson.summary
            )
        }
        // Variant 2: avoid the classic mistake
        return LessonConceptQuestion(
            prompt = LText(
                "In this lesson, which pitfall should you explicitly watch out for?",
                "In questa lezione, quale errore tipico devi assolutamente evitare?"
            ),
            options = listOf(
                lesson.commonMistake,
                primaryObjective,
                lesson.summary
            ),
            correctIndex = 0,
            explanation = lesson.mlConnection
        )
    }

    fun serializeItems(items: List<DailyReviewItem>): String =
        items.joinToString("\n") { item ->
            listOf(
                item.type.name,
                esc(item.id),
                esc(item.topicId),
                esc(item.refId),
                esc(item.title.en),
                esc(item.title.it),
                esc(item.reasonTag.en),
                esc(item.reasonTag.it),
                item.priorityScore.toString(),
                item.variantIndex.toString()
            ).joinToString("\t")
        }

    fun deserializeItems(raw: String): List<DailyReviewItem> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            if (line.isBlank()) return@mapNotNull null
            val parts = line.split("\t")
            if (parts.size < 10) return@mapNotNull null
            val type = DailyReviewItemType.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
            DailyReviewItem(
                id = unesc(parts[1]),
                type = type,
                topicId = unesc(parts[2]),
                refId = unesc(parts[3]),
                title = LText(unesc(parts[4]), unesc(parts[5])),
                reasonTag = LText(unesc(parts[6]), unesc(parts[7])),
                priorityScore = parts[8].toDoubleOrNull() ?: 50.0,
                variantIndex = parts[9].toIntOrNull() ?: 0
            )
        }
    }

    fun serializeIntSet(indices: Set<Int>): String = indices.sorted().joinToString(",")

    fun deserializeIntSet(csv: String): Set<Int> =
        csv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    private fun esc(s: String): String = s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")
    private fun unesc(s: String): String = s.replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")
}
