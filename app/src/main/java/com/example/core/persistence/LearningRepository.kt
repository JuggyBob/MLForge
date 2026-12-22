package com.example.core.persistence

import com.example.core.ai.AIProviderType
import com.example.core.ai.LearningProfile
import com.example.core.data.Difficulty
import com.example.core.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import org.json.JSONArray
import org.json.JSONObject

class LearningRepository(
    private val dao: LearningDao,
    private val studioDao: StudioDao? = null,
    private val aiDao: AIDao? = null,
    private val v4Dao: LearningV4Dao? = null,
    private val v5Dao: LearningV5Dao? = null
) {
    val lessonProgress: Flow<List<LessonProgressEntity>> = dao.observeLessonProgress()
    val exerciseAttempts: Flow<List<ExerciseAttemptEntity>> = dao.observeExerciseAttempts()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val notes: Flow<List<NoteEntity>> = dao.observeNotes()
    val experiments: Flow<List<ExperimentProgressEntity>> = dao.observeExperiments()
    val flashcards: Flow<List<FlashcardProgressEntity>> = dao.observeFlashcards()
    val projects: Flow<List<MLProjectEntity>> = studioDao?.observeProjects() ?: flowOf(emptyList())
    val runs: Flow<List<MLRunEntity>> = studioDao?.observeRuns() ?: flowOf(emptyList())
    val challenges: Flow<List<ChallengeProgressEntity>> = studioDao?.observeChallenges() ?: flowOf(emptyList())

    // v3 flows
    val aiConversations: Flow<List<AIConversationEntity>> = aiDao?.observeConversations() ?: flowOf(emptyList())
    val aiMessages: Flow<List<AIMessageEntity>> = aiDao?.observeAllMessages() ?: flowOf(emptyList())
    val generatedLessons: Flow<List<GeneratedLessonEntity>> = aiDao?.observeGeneratedLessons() ?: flowOf(emptyList())
    val generatedPaths: Flow<List<GeneratedPathEntity>> = aiDao?.observeGeneratedPaths() ?: flowOf(emptyList())
    val generatedExercises: Flow<List<GeneratedExerciseEntity>> = aiDao?.observeGeneratedExercises() ?: flowOf(emptyList())
    val conceptMastery: Flow<List<ConceptMasteryEntity>> = aiDao?.observeMastery() ?: flowOf(emptyList())
    val exerciseSessions: Flow<List<ExerciseSessionEntity>> = aiDao?.observeExerciseSessions() ?: flowOf(emptyList())
    val exerciseBookmarks: Flow<List<ExerciseBookmarkEntity>> = aiDao?.observeExerciseBookmarks() ?: flowOf(emptyList())

    // v4 flows
    val flashcardDecks: Flow<List<GeneratedFlashcardDeckEntity>> = v4Dao?.observeFlashcardDecks() ?: flowOf(emptyList())
    val customFlashcards: Flow<List<CustomFlashcardEntity>> = v4Dao?.observeCustomFlashcards() ?: flowOf(emptyList())
    val flashcardReviews: Flow<List<FlashcardReviewEntity>> = v4Dao?.observeFlashcardReviews() ?: flowOf(emptyList())
    val attemptLogs: Flow<List<ExerciseAttemptLogEntity>> = v4Dao?.observeAttemptLogs() ?: flowOf(emptyList())
    val numPyProgress: Flow<List<NumPyExerciseProgressEntity>> = v4Dao?.observeNumPyProgress() ?: flowOf(emptyList())
    val glossaryPrefs: Flow<List<GlossaryPrefEntity>> = v4Dao?.observeGlossaryPrefs() ?: flowOf(emptyList())

    // v5 flows
    val conceptReinforcements: Flow<List<ConceptReinforcementEntity>> = v5Dao?.observeConceptReinforcements() ?: flowOf(emptyList())
    val dailyReviewState: Flow<DailyReviewStateEntity?> = v5Dao?.observeDailyReviewState() ?: flowOf(null)
    val derivationProgress: Flow<List<DerivationProgressEntity>> = v5Dao?.observeDerivationProgress() ?: flowOf(emptyList())
    val shapeDrillProgress: Flow<List<ShapeDrillProgressEntity>> = v5Dao?.observeShapeDrillProgress() ?: flowOf(emptyList())
    val feynmanAttempts: Flow<List<FeynmanAttemptEntity>> = v5Dao?.observeFeynmanAttempts() ?: flowOf(emptyList())
    val diagnosticMissions: Flow<List<DiagnosticMissionProgressEntity>> = v5Dao?.observeDiagnosticMissions() ?: flowOf(emptyList())

    suspend fun markLessonVisited(lessonId: String) {
        val current = dao.getLessonProgress(lessonId)
        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = current?.completed ?: false,
                checkPassed = current?.checkPassed ?: false,
                lastVisitedAt = System.currentTimeMillis(),
                completedAt = current?.completedAt ?: 0L
            )
        )
    }

    suspend fun setLessonCompleted(lessonId: String, completed: Boolean, nowMs: Long = System.currentTimeMillis()) {
        val current = dao.getLessonProgress(lessonId)
        val completedAt = when {
            !completed -> 0L
            current != null && current.completed && current.completedAt > 0L -> current.completedAt
            else -> nowMs
        }
        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = completed,
                checkPassed = current?.checkPassed ?: false,
                lastVisitedAt = nowMs,
                completedAt = completedAt
            )
        )
        if (completed && v5Dao != null) {
            val existingReinf = v5Dao.getConceptReinforcement(lessonId)
            val dayMs = 86_400_000L
            if (existingReinf == null) {
                v5Dao.upsertConceptReinforcement(
                    ConceptReinforcementEntity(
                        lessonId = lessonId,
                        stageDay = 3,
                        nextDueAt = completedAt + 3L * dayMs,
                        lastReviewedAt = 0L,
                        correctStreak = 0,
                        attempts = 0,
                        lastQuestionIndex = 0
                    )
                )
            } else if (existingReinf.stageDay >= 99) {
                // Re-completing a previously graduated lesson schedules a gentle 7-day check
                v5Dao.upsertConceptReinforcement(
                    existingReinf.copy(stageDay = 7, nextDueAt = nowMs + 7L * dayMs)
                )
            }
        }
    }

    suspend fun setLessonCheckPassed(lessonId: String, passed: Boolean) {
        val current = dao.getLessonProgress(lessonId)
        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = current?.completed ?: false,
                checkPassed = passed || (current?.checkPassed ?: false),
                lastVisitedAt = System.currentTimeMillis(),
                completedAt = current?.completedAt ?: 0L
            )
        )
    }

    suspend fun recordExerciseAttempt(
        exerciseId: String,
        correct: Boolean,
        topicId: String? = null,
        topicLabel: String? = null,
        difficulty: String = "BEGINNER",
        hintsUsed: Int = 0,
        answerPreview: String = ""
    ) {
        val now = System.currentTimeMillis()
        val prev = exerciseAttempts.first().firstOrNull { it.exerciseId == exerciseId }
        dao.upsertExerciseAttempt(
            ExerciseAttemptEntity(
                exerciseId = exerciseId,
                solved = (prev?.solved ?: false) || correct,
                attempts = (prev?.attempts ?: 0) + 1,
                lastCorrect = correct,
                updatedAt = now
            )
        )
        v4Dao?.insertAttemptLog(
            ExerciseAttemptLogEntity(
                exerciseId = exerciseId,
                topicId = topicId?.ifBlank { "general" } ?: "general",
                difficulty = difficulty,
                correct = correct,
                hintsUsed = hintsUsed,
                answerPreview = answerPreview.take(120),
                timestamp = now
            )
        )
        if (!topicId.isNullOrBlank() && aiDao != null) {
            val prevMastery = conceptMastery.first().firstOrNull { it.topicId == topicId }
            val attempts = (prevMastery?.attemptsCount ?: 0) + 1
            val corrects = (prevMastery?.correctCount ?: 0) + if (correct) 1 else 0
            val score = (corrects.toFloat() / attempts.toFloat()).coerceIn(0f, 1f)
            val level = when {
                attempts < 2 -> "LEARNING"
                score >= 0.85f && attempts >= 4 -> "MASTERED"
                score >= 0.7f -> "COMFORTABLE"
                else -> "PRACTICING"
            }
            aiDao.upsertMastery(
                ConceptMasteryEntity(
                    topicId = topicId,
                    label = topicLabel ?: prevMastery?.label ?: topicId,
                    level = level,
                    score = score,
                    attemptsCount = attempts,
                    correctCount = corrects,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun toggleBookmark(lessonId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) dao.deleteBookmark(lessonId)
        else dao.upsertBookmark(BookmarkEntity(lessonId))
    }

    suspend fun toggleExerciseBookmark(exerciseId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) aiDao?.deleteExerciseBookmark(exerciseId)
        else aiDao?.upsertExerciseBookmark(ExerciseBookmarkEntity(exerciseId))
    }

    suspend fun saveNote(lessonId: String, content: String) {
        if (content.isBlank()) dao.deleteNote(lessonId)
        else dao.upsertNote(NoteEntity(lessonId, content.trim()))
    }

    suspend fun setExperimentCompleted(experimentId: String, completed: Boolean) {
        dao.upsertExperiment(ExperimentProgressEntity(experimentId, completed))
    }

    suspend fun setFlashcardKnown(cardId: String, known: Boolean) {
        dao.upsertFlashcard(FlashcardProgressEntity(cardId, known))
        rateFlashcard(cardId, if (known) "GOOD" else "AGAIN")
    }

    /** SM-2 / Leitner-inspired persisted review scheduling. */
    suspend fun rateFlashcard(cardId: String, rating: String) {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val prev = v4Dao?.getFlashcardReview(cardId) ?: FlashcardReviewEntity(cardId = cardId)
        val (newBox, newEase, newInterval, newStreak, lapses) = when (rating.uppercase()) {
            "AGAIN" -> listOf(0, (prev.easeFactor - 0.2f).coerceAtLeast(1.3f), 0, 0, prev.lapseCount + 1)
            "HARD" -> listOf((prev.box).coerceAtLeast(1), (prev.easeFactor - 0.1f).coerceAtLeast(1.3f), maxOf(1, prev.intervalDays), prev.streak + 1, prev.lapseCount)
            "EASY" -> listOf((prev.box + 2).coerceAtMost(5), (prev.easeFactor + 0.15f).coerceAtMost(3.0f), maxOf(4, (prev.intervalDays * prev.easeFactor * 1.3f).toInt()), prev.streak + 1, prev.lapseCount)
            else -> listOf((prev.box + 1).coerceAtMost(5), prev.easeFactor, when (prev.box) { 0 -> 1; 1 -> 3; else -> maxOf(4, (prev.intervalDays * prev.easeFactor).toInt()) }, prev.streak + 1, prev.lapseCount)
        }
        val boxInt = newBox as Int
        val ease = newEase as Float
        val interval = newInterval as Int
        val streak = newStreak as Int
        val lapseCnt = lapses as Int
        val nextAt = if (rating.uppercase() == "AGAIN") now + 10 * 60_000L else now + interval * dayMs
        v4Dao?.upsertFlashcardReview(
            prev.copy(
                box = boxInt,
                easeFactor = ease,
                intervalDays = interval,
                streak = streak,
                reviewCount = prev.reviewCount + 1,
                lapseCount = lapseCnt,
                lastRating = rating.uppercase(),
                nextReviewAt = nextAt,
                lastReviewedAt = now
            )
        )
        dao.upsertFlashcard(FlashcardProgressEntity(cardId, rating.uppercase() == "GOOD" || rating.uppercase() == "EASY", now))
    }

    suspend fun toggleFlashcardSaved(cardId: String) {
        val prev = v4Dao?.getFlashcardReview(cardId) ?: FlashcardReviewEntity(cardId = cardId)
        v4Dao?.upsertFlashcardReview(prev.copy(saved = !prev.saved))
    }

    suspend fun saveGeneratedFlashcardDeck(deck: GeneratedFlashcardDeckEntity, cards: List<CustomFlashcardEntity>) {
        v4Dao?.upsertFlashcardDeck(deck.copy(cardCount = cards.size))
        v4Dao?.deleteCustomFlashcardsForDeck(deck.deckId)
        v4Dao?.upsertCustomFlashcards(cards)
    }

    suspend fun deleteFlashcardDeck(deckId: String) {
        v4Dao?.deleteCustomFlashcardsForDeck(deckId)
        v4Dao?.deleteFlashcardDeck(deckId)
    }

    suspend fun saveNumPyProgress(exerciseId: String, code: String, passed: Boolean, hintsUsed: Int, lastError: String = "") {
        val prev = v4Dao?.getNumPyProgress(exerciseId)
        v4Dao?.upsertNumPyProgress(
            NumPyExerciseProgressEntity(
                exerciseId = exerciseId,
                lastCode = code,
                passed = (prev?.passed ?: false) || passed,
                attempts = (prev?.attempts ?: 0) + 1,
                hintsUsed = maxOf(prev?.hintsUsed ?: 0, hintsUsed),
                lastError = lastError.take(300),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveNumPyDraft(exerciseId: String, code: String) {
        val prev = v4Dao?.getNumPyProgress(exerciseId)
        v4Dao?.upsertNumPyProgress(
            (prev ?: NumPyExerciseProgressEntity(exerciseId = exerciseId)).copy(
                lastCode = code,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleGlossaryFavorite(termId: String) {
        val prev = v4Dao?.getGlossaryPref(termId) ?: GlossaryPrefEntity(termId = termId)
        v4Dao?.upsertGlossaryPref(prev.copy(favorite = !prev.favorite))
    }

    suspend fun markGlossaryViewed(termId: String) {
        val prev = v4Dao?.getGlossaryPref(termId) ?: GlossaryPrefEntity(termId = termId)
        v4Dao?.upsertGlossaryPref(prev.copy(lastViewedAt = System.currentTimeMillis()))
    }

    // ==================== v5 Mastery Systems ====================

    suspend fun recordMasteryEvidence(
        topicId: String,
        label: String,
        correct: Boolean,
        weight: Int = 1,
        nowMs: Long = System.currentTimeMillis()
    ) {
        if (topicId.isBlank() || aiDao == null) return
        val w = weight.coerceIn(1, 3)
        val prev = conceptMastery.first().firstOrNull { it.topicId == topicId }
        val prevAtt = prev?.attemptsCount ?: 0
        val prevCorr = prev?.correctCount ?: 0
        val attempts = prevAtt + w
        val corrects = prevCorr + if (correct) w else 0
        // Smooth damping so an isolated correct click doesn't jump straight to 100%,
        // and a single failed advanced task doesn't wipe accumulated mastery.
        val rawAcc = (corrects.toFloat() / attempts.toFloat()).coerceIn(0f, 1f)
        val prior = prev?.score ?: 0.5f
        val dampedScore = if (prevAtt >= 3 && !correct) {
            (prior * 0.72f + rawAcc * 0.28f).coerceIn(0f, 1f)
        } else {
            val conf = (attempts.toFloat() / 4f).coerceIn(0.25f, 1f)
            (rawAcc * conf + 0.5f * (1f - conf)).coerceIn(0f, 1f)
        }
        val level = when {
            attempts < 2 -> "LEARNING"
            dampedScore >= 0.85f && attempts >= 4 -> "MASTERED"
            dampedScore >= 0.70f && attempts >= 3 -> "COMFORTABLE"
            else -> "PRACTICING"
        }
        aiDao.upsertMastery(
            ConceptMasteryEntity(
                topicId = topicId,
                label = label.ifBlank { prev?.label ?: topicId },
                level = level,
                score = dampedScore,
                attemptsCount = attempts,
                correctCount = corrects,
                updatedAt = nowMs
            )
        )
    }

    /** Schedules 3 -> 7 -> 21-day concept reinforcement checkpoints; resets/shortens cleanly on mistakes. */
    suspend fun recordConceptReinforcementResult(
        lessonId: String,
        topicLabel: String,
        correct: Boolean,
        questionIndex: Int,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val dayMs = 86_400_000L
        val prev = v5Dao?.getConceptReinforcement(lessonId)
        val currentStage = prev?.stageDay ?: 3
        val nextStage = if (correct) {
            when (currentStage) {
                0, 1, 3 -> 7
                7 -> 21
                else -> 99
            }
        } else {
            1 // Resurface in 1 day to re-test concept
        }
        val nextDue = if (nextStage >= 99) nowMs + 60L * dayMs else nowMs + nextStage.toLong() * dayMs
        v5Dao?.upsertConceptReinforcement(
            ConceptReinforcementEntity(
                lessonId = lessonId,
                stageDay = nextStage,
                nextDueAt = nextDue,
                lastReviewedAt = nowMs,
                correctStreak = if (correct) (prev?.correctStreak ?: 0) + 1 else 0,
                attempts = (prev?.attempts ?: 0) + 1,
                lastQuestionIndex = questionIndex
            )
        )
        recordMasteryEvidence(lessonId, topicLabel, correct, weight = 1, nowMs = nowMs)
    }

    suspend fun saveDailyReviewState(state: DailyReviewStateEntity) {
        v5Dao?.upsertDailyReviewState(state)
    }

    suspend fun recordDerivationProgress(
        derivationId: String,
        completed: Boolean,
        currentStep: Int,
        mistakesDelta: Int,
        hintsDelta: Int,
        topicId: String,
        topicLabel: String
    ) {
        val prev = v5Dao?.getDerivationProgress(derivationId)
        val now = System.currentTimeMillis()
        v5Dao?.upsertDerivationProgress(
            DerivationProgressEntity(
                derivationId = derivationId,
                completed = (prev?.completed ?: false) || completed,
                currentStep = maxOf(prev?.currentStep ?: 0, currentStep),
                mistakesCount = (prev?.mistakesCount ?: 0) + mistakesDelta,
                hintsUsed = (prev?.hintsUsed ?: 0) + hintsDelta,
                attempts = (prev?.attempts ?: 0) + 1,
                updatedAt = now
            )
        )
        if (completed) {
            recordMasteryEvidence(topicId, topicLabel, correct = mistakesDelta <= 1, weight = 2, nowMs = now)
        }
    }

    suspend fun recordShapeDrillResult(
        drillId: String,
        correct: Boolean,
        topicId: String,
        topicLabel: String
    ) {
        val prev = v5Dao?.getShapeDrillProgress(drillId)
        val now = System.currentTimeMillis()
        v5Dao?.upsertShapeDrillProgress(
            ShapeDrillProgressEntity(
                drillId = drillId,
                solved = (prev?.solved ?: false) || correct,
                attempts = (prev?.attempts ?: 0) + 1,
                lastCorrect = correct,
                updatedAt = now
            )
        )
        recordMasteryEvidence(topicId, topicLabel, correct = correct, weight = 1, nowMs = now)
    }

    suspend fun saveFeynmanAttempt(
        promptId: String,
        response: String,
        coveredCount: Int,
        totalCheckpoints: Int,
        confidenceBand: String,
        aiFeedback: String,
        topicId: String,
        topicLabel: String
    ) {
        val prev = v5Dao?.getFeynmanAttempt(promptId)
        val now = System.currentTimeMillis()
        v5Dao?.upsertFeynmanAttempt(
            FeynmanAttemptEntity(
                promptId = promptId,
                lastResponse = response,
                coveredCount = maxOf(prev?.coveredCount ?: 0, coveredCount),
                totalCheckpoints = totalCheckpoints,
                confidenceBand = confidenceBand,
                aiFeedback = aiFeedback.ifBlank { prev?.aiFeedback.orEmpty() },
                attempts = (prev?.attempts ?: 0) + 1,
                updatedAt = now
            )
        )
        val solid = confidenceBand == "SOLID" || coveredCount >= ((totalCheckpoints + 1) / 2).coerceAtLeast(2)
        recordMasteryEvidence(topicId, topicLabel, correct = solid, weight = 2, nowMs = now)
    }

    suspend fun recordDiagnosticMission(
        missionId: String,
        completed: Boolean,
        score: Int,
        chosenFixId: String,
        topicId: String,
        topicLabel: String
    ) {
        val prev = v5Dao?.getDiagnosticMission(missionId)
        val now = System.currentTimeMillis()
        v5Dao?.upsertDiagnosticMission(
            DiagnosticMissionProgressEntity(
                missionId = missionId,
                completed = (prev?.completed ?: false) || completed,
                bestScore = maxOf(prev?.bestScore ?: 0, score),
                chosenFixId = chosenFixId.ifBlank { prev?.chosenFixId.orEmpty() },
                attempts = (prev?.attempts ?: 0) + 1,
                updatedAt = now
            )
        )
        recordMasteryEvidence(topicId, topicLabel, correct = completed, weight = 2, nowMs = now)
    }

    // Studio & Challenges
    suspend fun upsertProject(project: MLProjectEntity) {
        studioDao?.upsertProject(project.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProject(projectId: String) {
        studioDao?.deleteRunsForProject(projectId)
        studioDao?.deleteProject(projectId)
    }

    suspend fun clearAllProjects() {
        studioDao?.clearRuns()
        studioDao?.clearProjects()
    }

    suspend fun recordRun(run: MLRunEntity) {
        studioDao?.upsertRun(run)
    }

    suspend fun recordChallengeResult(challengeId: String, completed: Boolean, score: Double) {
        val prev = challenges.first().firstOrNull { it.challengeId == challengeId }
        studioDao?.upsertChallenge(
            ChallengeProgressEntity(
                challengeId = challengeId,
                completed = (prev?.completed ?: false) || completed,
                bestScore = maxOf(prev?.bestScore ?: 0.0, score),
                attempts = (prev?.attempts ?: 0) + 1,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // AI conversations & messages
    suspend fun upsertConversation(c: AIConversationEntity) {
        aiDao?.upsertConversation(c)
    }

    suspend fun deleteConversation(id: String) {
        aiDao?.deleteMessagesForConversation(id)
        aiDao?.deleteConversation(id)
    }

    suspend fun clearAllConversations() {
        aiDao?.clearAllMessages()
        aiDao?.clearConversations()
    }

    suspend fun upsertMessage(m: AIMessageEntity) {
        aiDao?.upsertMessage(m)
    }

    suspend fun setMessageBookmarked(messageId: String, bookmarked: Boolean) {
        aiDao?.setMessageBookmarked(messageId, bookmarked)
    }

    // Generated content
    suspend fun upsertGeneratedLesson(item: GeneratedLessonEntity) {
        aiDao?.upsertGeneratedLesson(item)
    }

    suspend fun deleteGeneratedLesson(id: String) {
        aiDao?.deleteGeneratedLesson(id)
    }

    suspend fun clearGeneratedContent() {
        aiDao?.clearGeneratedLessons()
        aiDao?.clearGeneratedPaths()
        aiDao?.clearGeneratedExercises()
    }

    suspend fun upsertGeneratedPath(item: GeneratedPathEntity) {
        aiDao?.upsertGeneratedPath(item)
    }

    suspend fun deleteGeneratedPath(id: String) {
        aiDao?.deleteGeneratedPath(id)
    }

    suspend fun upsertGeneratedExercise(item: GeneratedExerciseEntity) {
        aiDao?.upsertGeneratedExercise(item)
    }

    suspend fun deleteGeneratedExercise(id: String) {
        aiDao?.deleteGeneratedExercise(id)
    }

    // Mastery & Exercise Sessions
    suspend fun upsertMastery(item: ConceptMasteryEntity) {
        aiDao?.upsertMastery(item)
    }

    suspend fun clearMastery() {
        aiDao?.clearMastery()
    }

    suspend fun upsertExerciseSession(session: ExerciseSessionEntity) {
        aiDao?.upsertExerciseSession(session)
    }

    suspend fun deleteExerciseSession(id: String) {
        aiDao?.deleteExerciseSession(id)
    }

    suspend fun resetAllProgress() {
        dao.clearLessonProgress()
        dao.clearExerciseAttempts()
        dao.clearExperiments()
        dao.clearFlashcards()
        studioDao?.clearChallenges()
        aiDao?.clearMastery()
        aiDao?.clearExerciseSessions()
        v4Dao?.clearAttemptLogs()
        v4Dao?.clearFlashcardReviews()
        v4Dao?.clearNumPyProgress()
        v5Dao?.clearConceptReinforcements()
        v5Dao?.clearDailyReviewState()
        v5Dao?.clearDerivationProgress()
        v5Dao?.clearShapeDrillProgress()
        v5Dao?.clearFeynmanAttempts()
        v5Dao?.clearDiagnosticMissions()
    }

    suspend fun clearAllBookmarks() {
        dao.clearBookmarks()
        aiDao?.clearExerciseBookmarks()
    }

    suspend fun clearAllNotes() = dao.clearNotes()

    suspend fun exportNotesText(): String {
        val list = notes.first()
        if (list.isEmpty()) return "ML Forge Personal Notes\n\n(No notes saved yet.)\n"
        return buildString {
            appendLine("ML Forge Personal Notes")
            appendLine("=======================")
            appendLine()
            list.forEach { n ->
                appendLine("[${n.lessonId}]")
                appendLine(n.content)
                appendLine()
            }
        }
    }

    /**
     * Exports backup JSON v3.
     * SECURITY: Raw API keys and secret headers are NEVER included in backups!
     */
    suspend fun exportBackupJson(prefs: UserPreferences, includeConversations: Boolean = false): String {
        val root = JSONObject()
        root.put("app", "ML Forge")
        root.put("version", 5)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("secretsExcluded", true)

        val prefsObj = JSONObject().apply {
            put("themeMode", prefs.themeMode.name)
            put("accentHex", prefs.accentHex)
            put("fontChoice", prefs.fontChoice.name)
            put("fontScale", prefs.fontScale.toDouble())
            put("reducedMotion", prefs.reducedMotion)
            put("expressiveAnimations", prefs.expressiveAnimations)
            put("liquidGlassNavBar", prefs.liquidGlassNavBar)
            put("liquidGlassTransparency", prefs.liquidGlassTransparency.toDouble())
            put("language", prefs.language.code)
            put("showDerivations", prefs.showDerivations)
            put("enableHints", prefs.enableHints)
            put("defaultDifficulty", prefs.defaultDifficulty.name)
            put("explanationDepth", prefs.explanationDepth.name)
            put("feedbackStyle", prefs.feedbackStyle.name)
            put("autoScrollNext", prefs.autoScrollNext)
            put("defaultSessionLength", prefs.defaultSessionLength)
            put("showWorkedSolutionsAuto", prefs.showWorkedSolutionsAuto)
            put("defaultNumericTolerance", prefs.defaultNumericTolerance.toDouble())
            put("activeProvider", prefs.activeProvider.id)
            put("activeModelId", prefs.activeModelId)
        }
        root.put("preferences", prefsObj)

        val prof = prefs.learningProfile
        root.put("learningProfile", JSONObject().apply {
            put("displayName", prof.displayName)
            put("mathBackground", prof.mathBackground)
            put("linearAlgebraLevel", prof.linearAlgebraLevel)
            put("calculusLevel", prof.calculusLevel)
            put("statsLevel", prof.statsLevel)
            put("pythonLevel", prof.pythonLevel)
            put("mlGoals", prof.mlGoals)
            put("preferredStyle", prof.preferredStyle)
            put("struggleTopics", prof.struggleTopics)
            put("strongestTopics", prof.strongestTopics)
        })

        val lessonsArr = JSONArray()
        lessonProgress.first().forEach {
            lessonsArr.put(JSONObject().apply {
                put("lessonId", it.lessonId)
                put("completed", it.completed)
                put("checkPassed", it.checkPassed)
                put("lastVisitedAt", it.lastVisitedAt)
            })
        }
        root.put("lessonProgress", lessonsArr)

        val exArr = JSONArray()
        exerciseAttempts.first().forEach {
            exArr.put(JSONObject().apply {
                put("exerciseId", it.exerciseId)
                put("solved", it.solved)
                put("attempts", it.attempts)
                put("lastCorrect", it.lastCorrect)
            })
        }
        root.put("exerciseAttempts", exArr)

        val bmArr = JSONArray()
        bookmarks.first().forEach { bmArr.put(it.lessonId) }
        root.put("bookmarks", bmArr)

        val exBmArr = JSONArray()
        exerciseBookmarks.first().forEach { exBmArr.put(it.exerciseId) }
        root.put("exerciseBookmarks", exBmArr)

        val notesArr = JSONArray()
        notes.first().forEach {
            notesArr.put(JSONObject().apply {
                put("lessonId", it.lessonId)
                put("content", it.content)
            })
        }
        root.put("notes", notesArr)

        val expArr = JSONArray()
        experiments.first().filter { it.completed }.forEach { expArr.put(it.experimentId) }
        root.put("completedExperiments", expArr)

        val chArr = JSONArray()
        challenges.first().forEach {
            chArr.put(JSONObject().apply {
                put("challengeId", it.challengeId)
                put("completed", it.completed)
                put("bestScore", it.bestScore)
                put("attempts", it.attempts)
            })
        }
        root.put("challenges", chArr)

        val projArr = JSONArray()
        projects.first().forEach {
            projArr.put(JSONObject().apply {
                put("projectId", it.projectId)
                put("name", it.name)
                put("datasetId", it.datasetId)
                put("targetColumn", it.targetColumn)
                put("modelType", it.modelType)
                put("scaling", it.scaling)
                put("imputeStrategy", it.imputeStrategy)
                put("trainSplit", it.trainSplit)
                put("notes", it.notes)
            })
        }
        root.put("projects", projArr)

        val masteryArr = JSONArray()
        conceptMastery.first().forEach {
            masteryArr.put(JSONObject().apply {
                put("topicId", it.topicId)
                put("label", it.label)
                put("level", it.level)
                put("score", it.score.toDouble())
                put("attemptsCount", it.attemptsCount)
                put("correctCount", it.correctCount)
            })
        }
        root.put("conceptMastery", masteryArr)

        val genLessonsArr = JSONArray()
        generatedLessons.first().forEach {
            genLessonsArr.put(JSONObject().apply {
                put("lessonId", it.lessonId)
                put("pathId", it.pathId ?: JSONObject.NULL)
                put("title", it.title)
                put("subject", it.subject)
                put("difficulty", it.difficulty)
                put("language", it.language)
                put("schemaVersion", it.schemaVersion)
                put("payloadJson", it.payloadJson)
                put("completed", it.completed)
            })
        }
        root.put("generatedLessons", genLessonsArr)

        val genExArr = JSONArray()
        generatedExercises.first().forEach {
            genExArr.put(JSONObject().apply {
                put("exerciseId", it.exerciseId)
                put("lessonId", it.lessonId ?: JSONObject.NULL)
                put("subject", it.subject)
                put("difficulty", it.difficulty)
                put("kind", it.kind)
                put("language", it.language)
                put("schemaVersion", it.schemaVersion)
                put("payloadJson", it.payloadJson)
            })
        }
        root.put("generatedExercises", genExArr)

        val npArr = JSONArray()
        numPyProgress.first().forEach {
            npArr.put(JSONObject().apply {
                put("exerciseId", it.exerciseId)
                put("lastCode", it.lastCode)
                put("passed", it.passed)
                put("attempts", it.attempts)
                put("hintsUsed", it.hintsUsed)
            })
        }
        root.put("numPyProgress", npArr)

        val glArr = JSONArray()
        glossaryPrefs.first().forEach {
            glArr.put(JSONObject().apply {
                put("termId", it.termId)
                put("favorite", it.favorite)
                put("lastViewedAt", it.lastViewedAt)
            })
        }
        root.put("glossaryPrefs", glArr)

        val decksArr = JSONArray()
        flashcardDecks.first().forEach {
            decksArr.put(JSONObject().apply {
                put("deckId", it.deckId)
                put("title", it.title)
                put("topic", it.topic)
                put("difficulty", it.difficulty)
                put("language", it.language)
                put("cardCount", it.cardCount)
            })
        }
        root.put("flashcardDecks", decksArr)

        val customFcArr = JSONArray()
        customFlashcards.first().forEach {
            customFcArr.put(JSONObject().apply {
                put("cardId", it.cardId)
                put("deckId", it.deckId)
                put("category", it.category)
                put("difficulty", it.difficulty)
                put("front", it.front)
                put("back", it.back)
                put("formula", it.formula ?: JSONObject.NULL)
                put("hint", it.hint ?: JSONObject.NULL)
                put("isAiGenerated", it.isAiGenerated)
            })
        }
        root.put("customFlashcards", customFcArr)

        val derivArr = JSONArray()
        derivationProgress.first().forEach {
            derivArr.put(JSONObject().apply {
                put("derivationId", it.derivationId)
                put("completed", it.completed)
                put("currentStep", it.currentStep)
                put("mistakesCount", it.mistakesCount)
                put("hintsUsed", it.hintsUsed)
                put("attempts", it.attempts)
            })
        }
        root.put("derivationProgress", derivArr)

        val shapeArr = JSONArray()
        shapeDrillProgress.first().forEach {
            shapeArr.put(JSONObject().apply {
                put("drillId", it.drillId)
                put("solved", it.solved)
                put("attempts", it.attempts)
                put("lastCorrect", it.lastCorrect)
            })
        }
        root.put("shapeDrillProgress", shapeArr)

        val feynArr = JSONArray()
        feynmanAttempts.first().forEach {
            feynArr.put(JSONObject().apply {
                put("promptId", it.promptId)
                put("lastResponse", it.lastResponse)
                put("coveredCount", it.coveredCount)
                put("totalCheckpoints", it.totalCheckpoints)
                put("confidenceBand", it.confidenceBand)
                put("attempts", it.attempts)
            })
        }
        root.put("feynmanAttempts", feynArr)

        val missArr = JSONArray()
        diagnosticMissions.first().forEach {
            missArr.put(JSONObject().apply {
                put("missionId", it.missionId)
                put("completed", it.completed)
                put("bestScore", it.bestScore)
                put("chosenFixId", it.chosenFixId)
                put("attempts", it.attempts)
            })
        }
        root.put("diagnosticMissions", missArr)

        if (includeConversations) {
            val convArr = JSONArray()
            aiConversations.first().forEach {
                convArr.put(JSONObject().apply {
                    put("conversationId", it.conversationId)
                    put("title", it.title)
                    put("contextType", it.contextType)
                    put("contextId", it.contextId)
                    put("contextLabel", it.contextLabel)
                })
            }
            root.put("aiConversations", convArr)
        }

        return root.toString(2)
    }

    suspend fun importBackupJson(json: String): Result<UserPreferences?> = runCatching {
        val root = JSONObject(json)
        if (root.optString("app") != "ML Forge") {
            throw IllegalArgumentException("Not a valid ML Forge backup file.")
        }
        root.optJSONArray("lessonProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.upsertLessonProgress(
                    LessonProgressEntity(
                        lessonId = o.getString("lessonId"),
                        completed = o.optBoolean("completed", false),
                        checkPassed = o.optBoolean("checkPassed", false),
                        lastVisitedAt = o.optLong("lastVisitedAt", System.currentTimeMillis()),
                        completedAt = o.optLong("completedAt", 0L)
                    )
                )
            }
        }
        root.optJSONArray("exerciseAttempts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.upsertExerciseAttempt(
                    ExerciseAttemptEntity(
                        exerciseId = o.getString("exerciseId"),
                        solved = o.optBoolean("solved", false),
                        attempts = o.optInt("attempts", 0),
                        lastCorrect = o.optBoolean("lastCorrect", false)
                    )
                )
            }
        }
        root.optJSONArray("bookmarks")?.let { arr ->
            for (i in 0 until arr.length()) dao.upsertBookmark(BookmarkEntity(arr.getString(i)))
        }
        root.optJSONArray("exerciseBookmarks")?.let { arr ->
            for (i in 0 until arr.length()) aiDao?.upsertExerciseBookmark(ExerciseBookmarkEntity(arr.getString(i)))
        }
        root.optJSONArray("notes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.upsertNote(NoteEntity(o.getString("lessonId"), o.getString("content")))
            }
        }
        root.optJSONArray("completedExperiments")?.let { arr ->
            for (i in 0 until arr.length()) dao.upsertExperiment(ExperimentProgressEntity(arr.getString(i), true))
        }
        root.optJSONArray("challenges")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                studioDao?.upsertChallenge(
                    ChallengeProgressEntity(
                        challengeId = o.getString("challengeId"),
                        completed = o.optBoolean("completed", false),
                        bestScore = o.optDouble("bestScore", 0.0),
                        attempts = o.optInt("attempts", 0)
                    )
                )
            }
        }
        root.optJSONArray("projects")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                studioDao?.upsertProject(
                    MLProjectEntity(
                        projectId = o.getString("projectId"),
                        name = o.optString("name", "Imported Project"),
                        datasetId = o.optString("datasetId", "iris"),
                        targetColumn = o.optString("targetColumn", "species"),
                        modelType = o.optString("modelType", "LOGISTIC"),
                        scaling = o.optString("scaling", "STANDARD"),
                        imputeStrategy = o.optString("imputeStrategy", "MEAN"),
                        trainSplit = o.optDouble("trainSplit", 0.8),
                        notes = o.optString("notes", "")
                    )
                )
            }
        }
        root.optJSONArray("conceptMastery")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                aiDao?.upsertMastery(
                    ConceptMasteryEntity(
                        topicId = o.getString("topicId"),
                        label = o.optString("label", o.getString("topicId")),
                        level = o.optString("level", "LEARNING"),
                        score = o.optDouble("score", 0.0).toFloat(),
                        attemptsCount = o.optInt("attemptsCount", 0),
                        correctCount = o.optInt("correctCount", 0)
                    )
                )
            }
        }
        root.optJSONArray("generatedLessons")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                aiDao?.upsertGeneratedLesson(
                    GeneratedLessonEntity(
                        lessonId = o.getString("lessonId"),
                        pathId = o.optString("pathId").takeIf { it.isNotBlank() && it != "null" },
                        title = o.optString("title", "Custom Lesson"),
                        subject = o.optString("subject", "ML"),
                        difficulty = o.optString("difficulty", "BEGINNER"),
                        language = o.optString("language", "en"),
                        schemaVersion = o.optInt("schemaVersion", 1),
                        payloadJson = o.getString("payloadJson"),
                        completed = o.optBoolean("completed", false)
                    )
                )
            }
        }
        root.optJSONArray("generatedExercises")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                aiDao?.upsertGeneratedExercise(
                    GeneratedExerciseEntity(
                        exerciseId = o.getString("exerciseId"),
                        lessonId = o.optString("lessonId").takeIf { it.isNotBlank() && it != "null" },
                        subject = o.optString("subject", "ML"),
                        difficulty = o.optString("difficulty", "BEGINNER"),
                        kind = o.optString("kind", "MULTIPLE_CHOICE"),
                        language = o.optString("language", "en"),
                        schemaVersion = o.optInt("schemaVersion", 1),
                        payloadJson = o.getString("payloadJson")
                    )
                )
            }
        }

        root.optJSONArray("numPyProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v4Dao?.upsertNumPyProgress(
                    NumPyExerciseProgressEntity(
                        exerciseId = o.getString("exerciseId"),
                        lastCode = o.optString("lastCode"),
                        passed = o.optBoolean("passed", false),
                        attempts = o.optInt("attempts", 0),
                        hintsUsed = o.optInt("hintsUsed", 0)
                    )
                )
            }
        }
        root.optJSONArray("glossaryPrefs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v4Dao?.upsertGlossaryPref(
                    GlossaryPrefEntity(
                        termId = o.getString("termId"),
                        favorite = o.optBoolean("favorite", false),
                        lastViewedAt = o.optLong("lastViewedAt", 0L)
                    )
                )
            }
        }
        root.optJSONArray("flashcardDecks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v4Dao?.upsertFlashcardDeck(
                    GeneratedFlashcardDeckEntity(
                        deckId = o.getString("deckId"),
                        title = o.optString("title", "AI Deck"),
                        topic = o.optString("topic", "ML"),
                        difficulty = o.optString("difficulty", "BEGINNER"),
                        language = o.optString("language", "en"),
                        cardCount = o.optInt("cardCount", 0)
                    )
                )
            }
        }
        root.optJSONArray("customFlashcards")?.let { arr ->
            val cards = mutableListOf<CustomFlashcardEntity>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                cards.add(
                    CustomFlashcardEntity(
                        cardId = o.getString("cardId"),
                        deckId = o.getString("deckId"),
                        category = o.optString("category", "AI"),
                        difficulty = o.optString("difficulty", "BEGINNER"),
                        front = o.optString("front"),
                        back = o.optString("back"),
                        formula = o.optString("formula").takeIf { it.isNotBlank() && it != "null" },
                        hint = o.optString("hint").takeIf { it.isNotBlank() && it != "null" },
                        isAiGenerated = o.optBoolean("isAiGenerated", true)
                    )
                )
            }
            if (cards.isNotEmpty()) v4Dao?.upsertCustomFlashcards(cards)
        }

        root.optJSONArray("derivationProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v5Dao?.upsertDerivationProgress(
                    DerivationProgressEntity(
                        derivationId = o.getString("derivationId"),
                        completed = o.optBoolean("completed", false),
                        currentStep = o.optInt("currentStep", 0),
                        mistakesCount = o.optInt("mistakesCount", 0),
                        hintsUsed = o.optInt("hintsUsed", 0),
                        attempts = o.optInt("attempts", 0)
                    )
                )
            }
        }
        root.optJSONArray("shapeDrillProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v5Dao?.upsertShapeDrillProgress(
                    ShapeDrillProgressEntity(
                        drillId = o.getString("drillId"),
                        solved = o.optBoolean("solved", false),
                        attempts = o.optInt("attempts", 0),
                        lastCorrect = o.optBoolean("lastCorrect", false)
                    )
                )
            }
        }
        root.optJSONArray("feynmanAttempts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v5Dao?.upsertFeynmanAttempt(
                    FeynmanAttemptEntity(
                        promptId = o.getString("promptId"),
                        lastResponse = o.optString("lastResponse"),
                        coveredCount = o.optInt("coveredCount", 0),
                        totalCheckpoints = o.optInt("totalCheckpoints", 0),
                        confidenceBand = o.optString("confidenceBand", "UNRATED"),
                        attempts = o.optInt("attempts", 0)
                    )
                )
            }
        }
        root.optJSONArray("diagnosticMissions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v5Dao?.upsertDiagnosticMission(
                    DiagnosticMissionProgressEntity(
                        missionId = o.getString("missionId"),
                        completed = o.optBoolean("completed", false),
                        bestScore = o.optInt("bestScore", 0),
                        chosenFixId = o.optString("chosenFixId"),
                        attempts = o.optInt("attempts", 0)
                    )
                )
            }
        }

        root.optJSONArray("derivationProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v5Dao?.upsertDerivationProgress(
                    DerivationProgressEntity(
                        derivationId = o.getString("derivationId"),
                        completed = o.optBoolean("completed", false),
                        currentStep = o.optInt("currentStep", 0),
                        mistakesCount = o.optInt("mistakesCount", 0),
                        hintsUsed = o.optInt("hintsUsed", 0),
                        attempts = o.optInt("attempts", 0)
                    )
                )
            }
        }
        root.optJSONArray("shapeDrillProgress")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v5Dao?.upsertShapeDrillProgress(
                    ShapeDrillProgressEntity(
                        drillId = o.getString("drillId"),
                        solved = o.optBoolean("solved", false),
                        attempts = o.optInt("attempts", 0),
                        lastCorrect = o.optBoolean("lastCorrect", false)
                    )
                )
            }
        }
        root.optJSONArray("feynmanAttempts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v5Dao?.upsertFeynmanAttempt(
                    FeynmanAttemptEntity(
                        promptId = o.getString("promptId"),
                        lastResponse = o.optString("lastResponse"),
                        coveredCount = o.optInt("coveredCount", 0),
                        totalCheckpoints = o.optInt("totalCheckpoints", 0),
                        confidenceBand = o.optString("confidenceBand", "UNRATED"),
                        attempts = o.optInt("attempts", 0)
                    )
                )
            }
        }
        root.optJSONArray("diagnosticMissions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                v5Dao?.upsertDiagnosticMission(
                    DiagnosticMissionProgressEntity(
                        missionId = o.getString("missionId"),
                        completed = o.optBoolean("completed", false),
                        bestScore = o.optInt("bestScore", 0),
                        chosenFixId = o.optString("chosenFixId"),
                        attempts = o.optInt("attempts", 0)
                    )
                )
            }
        }

        val profile = root.optJSONObject("learningProfile")?.let { p ->
            val d = LearningProfile()
            LearningProfile(
                displayName = p.optString("displayName", d.displayName),
                mathBackground = p.optString("mathBackground", d.mathBackground),
                linearAlgebraLevel = p.optString("linearAlgebraLevel", d.linearAlgebraLevel),
                calculusLevel = p.optString("calculusLevel", d.calculusLevel),
                statsLevel = p.optString("statsLevel", d.statsLevel),
                pythonLevel = p.optString("pythonLevel", d.pythonLevel),
                mlGoals = p.optString("mlGoals", d.mlGoals),
                preferredStyle = p.optString("preferredStyle", d.preferredStyle),
                struggleTopics = p.optString("struggleTopics", d.struggleTopics),
                strongestTopics = p.optString("strongestTopics", d.strongestTopics)
            )
        } ?: LearningProfile()

        root.optJSONObject("preferences")?.let { p ->
            val activeProv = AIProviderType.fromId(p.optString("activeProvider", "gemini"))
            UserPreferences(
                themeMode = ThemeMode.entries.firstOrNull { it.name == p.optString("themeMode") } ?: ThemeMode.DARK,
                accentHex = p.optString("accentHex", DEFAULT_ACCENT_HEX),
                fontChoice = FontChoice.entries.firstOrNull { it.name == p.optString("fontChoice") } ?: FontChoice.POPPINS,
                fontScale = p.optDouble("fontScale", 1.0).toFloat().coerceIn(0.85f, 1.25f),
                reducedMotion = p.optBoolean("reducedMotion", false),
                expressiveAnimations = p.optBoolean("expressiveAnimations", true),
                liquidGlassNavBar = p.optBoolean("liquidGlassNavBar", true),
                liquidGlassTransparency = p.optDouble("liquidGlassTransparency", 0.55).toFloat().coerceIn(0.15f, 0.90f),
                language = AppLanguage.fromCode(p.optString("language", "en")),
                showDerivations = p.optBoolean("showDerivations", true),
                enableHints = p.optBoolean("enableHints", true),
                defaultDifficulty = Difficulty.entries.firstOrNull { it.name == p.optString("defaultDifficulty") } ?: Difficulty.BEGINNER,
                explanationDepth = ExplanationDepth.entries.firstOrNull { it.name == p.optString("explanationDepth") } ?: ExplanationDepth.BALANCED,
                feedbackStyle = FeedbackStyle.entries.firstOrNull { it.name == p.optString("feedbackStyle") } ?: FeedbackStyle.IMMEDIATE,
                autoScrollNext = p.optBoolean("autoScrollNext", true),
                defaultSessionLength = p.optInt("defaultSessionLength", 5).coerceIn(3, 20),
                showWorkedSolutionsAuto = p.optBoolean("showWorkedSolutionsAuto", false),
                defaultNumericTolerance = p.optDouble("defaultNumericTolerance", 0.05).toFloat().coerceIn(0.001f, 0.5f),
                activeProvider = activeProv,
                activeModelId = p.optString("activeModelId", activeProv.defaultModel),
                learningProfile = profile
            )
        }
    }
}
