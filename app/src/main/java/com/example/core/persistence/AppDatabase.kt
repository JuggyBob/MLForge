package com.example.core.persistence

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean = false,
    val lastVisitedAt: Long = System.currentTimeMillis(),
    val checkPassed: Boolean = false,
    val completedAt: Long = 0L
)

@Entity(tableName = "exercise_attempts")
data class ExerciseAttemptEntity(
    @PrimaryKey val exerciseId: String,
    val solved: Boolean = false,
    val attempts: Int = 0,
    val lastCorrect: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val lessonId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val lessonId: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "experiment_progress")
data class ExperimentProgressEntity(
    @PrimaryKey val experimentId: String,
    val completed: Boolean = false,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcard_progress")
data class FlashcardProgressEntity(
    @PrimaryKey val cardId: String,
    val known: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ml_projects")
data class MLProjectEntity(
    @PrimaryKey val projectId: String,
    val name: String,
    val datasetId: String,
    val targetColumn: String,
    val modelType: String,
    val scaling: String = "STANDARD",
    val imputeStrategy: String = "MEAN",
    val trainSplit: Double = 0.8,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ml_runs")
data class MLRunEntity(
    @PrimaryKey val runId: String,
    val projectId: String,
    val modelType: String,
    val hyperparamsJson: String,
    val metricName: String,
    val trainScore: Double,
    val valScore: Double,
    val secondaryMetric: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "challenge_progress")
data class ChallengeProgressEntity(
    @PrimaryKey val challengeId: String,
    val completed: Boolean = false,
    val bestScore: Double = 0.0,
    val attempts: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

// ==================== v3 AI Tutor, Generated Content & Exercise History ====================

@Entity(tableName = "ai_conversations")
data class AIConversationEntity(
    @PrimaryKey val conversationId: String,
    val title: String,
    val contextType: String = "GENERAL",
    val contextId: String = "",
    val contextLabel: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_messages")
data class AIMessageEntity(
    @PrimaryKey val messageId: String,
    val conversationId: String,
    val role: String,
    val content: String,
    val modeId: String? = null,
    val hasImage: Boolean = false,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val providerId: String? = null,
    val modelId: String? = null,
    val bookmarked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "generated_lessons")
data class GeneratedLessonEntity(
    @PrimaryKey val lessonId: String,
    val pathId: String? = null,
    val title: String,
    val subject: String,
    val difficulty: String,
    val language: String,
    val schemaVersion: Int = 1,
    val payloadJson: String,
    val relatedLessonId: String? = null,
    val mathValidated: Boolean = false,
    val validationNote: String = "",
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "generated_paths")
data class GeneratedPathEntity(
    @PrimaryKey val pathId: String,
    val title: String,
    val goal: String,
    val difficulty: String,
    val language: String,
    val outlineJson: String,
    val schemaVersion: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "generated_exercises")
data class GeneratedExerciseEntity(
    @PrimaryKey val exerciseId: String,
    val lessonId: String? = null,
    val subject: String,
    val difficulty: String,
    val kind: String,
    val language: String,
    val schemaVersion: Int = 1,
    val payloadJson: String,
    val mathValidated: Boolean = false,
    val validationNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "concept_mastery")
data class ConceptMasteryEntity(
    @PrimaryKey val topicId: String,
    val label: String,
    val level: String = "LEARNING", // NEW, LEARNING, PRACTICING, COMFORTABLE, MASTERED
    val score: Float = 0f,
    val attemptsCount: Int = 0,
    val correctCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercise_sessions")
data class ExerciseSessionEntity(
    @PrimaryKey val sessionId: String,
    val title: String,
    val filterLabel: String,
    val totalCount: Int,
    val answeredCount: Int,
    val correctCount: Int,
    val currentIndex: Int = 0,
    val exerciseIdsJson: String,
    val completed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercise_bookmarks")
data class ExerciseBookmarkEntity(
    @PrimaryKey val exerciseId: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// ==================== v4 Flashcards, Adaptive Logs, NumPy Lab & Glossary ====================

@Entity(tableName = "generated_flashcard_decks")
data class GeneratedFlashcardDeckEntity(
    @PrimaryKey val deckId: String,
    val title: String,
    val topic: String,
    val difficulty: String,
    val language: String,
    val cardCount: Int = 0,
    val schemaVersion: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_flashcards")
data class CustomFlashcardEntity(
    @PrimaryKey val cardId: String,
    val deckId: String,
    val category: String,
    val difficulty: String,
    val front: String,
    val back: String,
    val formula: String? = null,
    val hint: String? = null,
    val isAiGenerated: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcard_reviews")
data class FlashcardReviewEntity(
    @PrimaryKey val cardId: String,
    val box: Int = 0,                // Leitner/SM-2 style box 0..5
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val streak: Int = 0,
    val reviewCount: Int = 0,
    val lapseCount: Int = 0,
    val lastRating: String = "UNSEEN", // UNSEEN, AGAIN, HARD, GOOD, EASY
    val saved: Boolean = false,
    val nextReviewAt: Long = 0L,
    val lastReviewedAt: Long = 0L
)

@Entity(tableName = "exercise_attempt_log")
data class ExerciseAttemptLogEntity(
    @PrimaryKey(autoGenerate = true) val logId: Long = 0L,
    val exerciseId: String,
    val topicId: String,
    val difficulty: String,
    val correct: Boolean,
    val hintsUsed: Int = 0,
    val answerPreview: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "numpy_exercise_progress")
data class NumPyExerciseProgressEntity(
    @PrimaryKey val exerciseId: String,
    val lastCode: String = "",
    val passed: Boolean = false,
    val attempts: Int = 0,
    val hintsUsed: Int = 0,
    val lastError: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "glossary_prefs")
data class GlossaryPrefEntity(
    @PrimaryKey val termId: String,
    val favorite: Boolean = false,
    val lastViewedAt: Long = 0L
)

@Dao
interface LearningV4Dao {
    @Query("SELECT * FROM generated_flashcard_decks ORDER BY createdAt DESC")
    fun observeFlashcardDecks(): Flow<List<GeneratedFlashcardDeckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcardDeck(item: GeneratedFlashcardDeckEntity)

    @Query("DELETE FROM generated_flashcard_decks WHERE deckId = :deckId")
    suspend fun deleteFlashcardDeck(deckId: String)

    @Query("DELETE FROM generated_flashcard_decks")
    suspend fun clearFlashcardDecks()

    @Query("SELECT * FROM custom_flashcards ORDER BY createdAt ASC")
    fun observeCustomFlashcards(): Flow<List<CustomFlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomFlashcards(items: List<CustomFlashcardEntity>)

    @Query("DELETE FROM custom_flashcards WHERE deckId = :deckId")
    suspend fun deleteCustomFlashcardsForDeck(deckId: String)

    @Query("DELETE FROM custom_flashcards")
    suspend fun clearCustomFlashcards()

    @Query("SELECT * FROM flashcard_reviews")
    fun observeFlashcardReviews(): Flow<List<FlashcardReviewEntity>>

    @Query("SELECT * FROM flashcard_reviews WHERE cardId = :cardId")
    suspend fun getFlashcardReview(cardId: String): FlashcardReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcardReview(item: FlashcardReviewEntity)

    @Query("DELETE FROM flashcard_reviews")
    suspend fun clearFlashcardReviews()

    @Query("SELECT * FROM exercise_attempt_log ORDER BY timestamp DESC LIMIT 500")
    fun observeAttemptLogs(): Flow<List<ExerciseAttemptLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttemptLog(item: ExerciseAttemptLogEntity)

    @Query("DELETE FROM exercise_attempt_log")
    suspend fun clearAttemptLogs()

    @Query("SELECT * FROM numpy_exercise_progress")
    fun observeNumPyProgress(): Flow<List<NumPyExerciseProgressEntity>>

    @Query("SELECT * FROM numpy_exercise_progress WHERE exerciseId = :exerciseId")
    suspend fun getNumPyProgress(exerciseId: String): NumPyExerciseProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNumPyProgress(item: NumPyExerciseProgressEntity)

    @Query("DELETE FROM numpy_exercise_progress")
    suspend fun clearNumPyProgress()

    @Query("SELECT * FROM glossary_prefs")
    fun observeGlossaryPrefs(): Flow<List<GlossaryPrefEntity>>

    @Query("SELECT * FROM glossary_prefs WHERE termId = :termId")
    suspend fun getGlossaryPref(termId: String): GlossaryPrefEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGlossaryPref(item: GlossaryPrefEntity)

    @Query("DELETE FROM glossary_prefs")
    suspend fun clearGlossaryPrefs()
}

// ==================== v5 Mastery Systems Entities & DAO ====================

@Entity(tableName = "concept_reinforcement")
data class ConceptReinforcementEntity(
    @PrimaryKey val lessonId: String,
    val stageDay: Int = 3, // 3 -> 7 -> 21 -> 99 (graduated)
    val nextDueAt: Long = 0L,
    val lastReviewedAt: Long = 0L,
    val correctStreak: Int = 0,
    val attempts: Int = 0,
    val lastQuestionIndex: Int = 0
)

@Entity(tableName = "daily_review_state")
data class DailyReviewStateEntity(
    @PrimaryKey val stateId: String = "today",
    val dateKey: String = "",
    val queueJson: String = "[]",
    val completedIdsJson: String = "[]",
    val correctIdsJson: String = "[]",
    val currentIndex: Int = 0,
    val completedAt: Long = 0L
)

@Entity(tableName = "derivation_progress")
data class DerivationProgressEntity(
    @PrimaryKey val derivationId: String,
    val completed: Boolean = false,
    val currentStep: Int = 0,
    val mistakesCount: Int = 0,
    val hintsUsed: Int = 0,
    val attempts: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shape_drill_progress")
data class ShapeDrillProgressEntity(
    @PrimaryKey val drillId: String,
    val solved: Boolean = false,
    val attempts: Int = 0,
    val lastCorrect: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "feynman_attempts")
data class FeynmanAttemptEntity(
    @PrimaryKey val promptId: String,
    val lastResponse: String = "",
    val coveredCount: Int = 0,
    val totalCheckpoints: Int = 0,
    val confidenceBand: String = "UNRATED",
    val aiFeedback: String = "",
    val attempts: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "diagnostic_mission_progress")
data class DiagnosticMissionProgressEntity(
    @PrimaryKey val missionId: String,
    val completed: Boolean = false,
    val bestScore: Int = 0,
    val chosenFixId: String = "",
    val attempts: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface LearningV5Dao {
    @Query("SELECT * FROM concept_reinforcement")
    fun observeConceptReinforcements(): Flow<List<ConceptReinforcementEntity>>

    @Query("SELECT * FROM concept_reinforcement WHERE lessonId = :lessonId")
    suspend fun getConceptReinforcement(lessonId: String): ConceptReinforcementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConceptReinforcement(item: ConceptReinforcementEntity)

    @Query("DELETE FROM concept_reinforcement")
    suspend fun clearConceptReinforcements()

    @Query("SELECT * FROM daily_review_state WHERE stateId = 'today'")
    fun observeDailyReviewState(): Flow<DailyReviewStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyReviewState(item: DailyReviewStateEntity)

    @Query("DELETE FROM daily_review_state")
    suspend fun clearDailyReviewState()

    @Query("SELECT * FROM derivation_progress")
    fun observeDerivationProgress(): Flow<List<DerivationProgressEntity>>

    @Query("SELECT * FROM derivation_progress WHERE derivationId = :id")
    suspend fun getDerivationProgress(id: String): DerivationProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDerivationProgress(item: DerivationProgressEntity)

    @Query("DELETE FROM derivation_progress")
    suspend fun clearDerivationProgress()

    @Query("SELECT * FROM shape_drill_progress")
    fun observeShapeDrillProgress(): Flow<List<ShapeDrillProgressEntity>>

    @Query("SELECT * FROM shape_drill_progress WHERE drillId = :id")
    suspend fun getShapeDrillProgress(id: String): ShapeDrillProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShapeDrillProgress(item: ShapeDrillProgressEntity)

    @Query("DELETE FROM shape_drill_progress")
    suspend fun clearShapeDrillProgress()

    @Query("SELECT * FROM feynman_attempts")
    fun observeFeynmanAttempts(): Flow<List<FeynmanAttemptEntity>>

    @Query("SELECT * FROM feynman_attempts WHERE promptId = :id")
    suspend fun getFeynmanAttempt(id: String): FeynmanAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeynmanAttempt(item: FeynmanAttemptEntity)

    @Query("DELETE FROM feynman_attempts")
    suspend fun clearFeynmanAttempts()

    @Query("SELECT * FROM diagnostic_mission_progress")
    fun observeDiagnosticMissions(): Flow<List<DiagnosticMissionProgressEntity>>

    @Query("SELECT * FROM diagnostic_mission_progress WHERE missionId = :id")
    suspend fun getDiagnosticMission(id: String): DiagnosticMissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiagnosticMission(item: DiagnosticMissionProgressEntity)

    @Query("DELETE FROM diagnostic_mission_progress")
    suspend fun clearDiagnosticMissions()
}


@Dao
interface LearningDao {
    @Query("SELECT * FROM lesson_progress ORDER BY lastVisitedAt DESC")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(item: LessonProgressEntity)

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("SELECT * FROM exercise_attempts")
    fun observeExerciseAttempts(): Flow<List<ExerciseAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExerciseAttempt(item: ExerciseAttemptEntity)

    @Query("DELETE FROM exercise_attempts")
    suspend fun clearExerciseAttempts()

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(item: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE lessonId = :lessonId")
    suspend fun deleteBookmark(lessonId: String)

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(item: NoteEntity)

    @Query("DELETE FROM notes WHERE lessonId = :lessonId")
    suspend fun deleteNote(lessonId: String)

    @Query("DELETE FROM notes")
    suspend fun clearNotes()

    @Query("SELECT * FROM experiment_progress")
    fun observeExperiments(): Flow<List<ExperimentProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExperiment(item: ExperimentProgressEntity)

    @Query("DELETE FROM experiment_progress")
    suspend fun clearExperiments()

    @Query("SELECT * FROM flashcard_progress")
    fun observeFlashcards(): Flow<List<FlashcardProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcard(item: FlashcardProgressEntity)

    @Query("DELETE FROM flashcard_progress")
    suspend fun clearFlashcards()
}

@Dao
interface StudioDao {
    @Query("SELECT * FROM ml_projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<MLProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(item: MLProjectEntity)

    @Query("DELETE FROM ml_projects WHERE projectId = :projectId")
    suspend fun deleteProject(projectId: String)

    @Query("DELETE FROM ml_projects")
    suspend fun clearProjects()

    @Query("SELECT * FROM ml_runs ORDER BY createdAt DESC")
    fun observeRuns(): Flow<List<MLRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRun(item: MLRunEntity)

    @Query("DELETE FROM ml_runs WHERE projectId = :projectId")
    suspend fun deleteRunsForProject(projectId: String)

    @Query("DELETE FROM ml_runs")
    suspend fun clearRuns()

    @Query("SELECT * FROM challenge_progress")
    fun observeChallenges(): Flow<List<ChallengeProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenge(item: ChallengeProgressEntity)

    @Query("DELETE FROM challenge_progress")
    suspend fun clearChallenges()
}

@Dao
interface AIDao {
    @Query("SELECT * FROM ai_conversations ORDER BY updatedAt DESC")
    fun observeConversations(): Flow<List<AIConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversation(item: AIConversationEntity)

    @Query("DELETE FROM ai_conversations WHERE conversationId = :id")
    suspend fun deleteConversation(id: String)

    @Query("DELETE FROM ai_conversations")
    suspend fun clearConversations()

    @Query("SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun observeMessages(conversationId: String): Flow<List<AIMessageEntity>>

    @Query("SELECT * FROM ai_messages ORDER BY timestamp ASC")
    fun observeAllMessages(): Flow<List<AIMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(item: AIMessageEntity)

    @Query("DELETE FROM ai_messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesForConversation(conversationId: String)

    @Query("UPDATE ai_messages SET bookmarked = :bookmarked WHERE messageId = :messageId")
    suspend fun setMessageBookmarked(messageId: String, bookmarked: Boolean)

    @Query("DELETE FROM ai_messages")
    suspend fun clearAllMessages()

    @Query("SELECT * FROM generated_lessons ORDER BY createdAt DESC")
    fun observeGeneratedLessons(): Flow<List<GeneratedLessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGeneratedLesson(item: GeneratedLessonEntity)

    @Query("DELETE FROM generated_lessons WHERE lessonId = :lessonId")
    suspend fun deleteGeneratedLesson(lessonId: String)

    @Query("DELETE FROM generated_lessons")
    suspend fun clearGeneratedLessons()

    @Query("SELECT * FROM generated_paths ORDER BY createdAt DESC")
    fun observeGeneratedPaths(): Flow<List<GeneratedPathEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGeneratedPath(item: GeneratedPathEntity)

    @Query("DELETE FROM generated_paths WHERE pathId = :pathId")
    suspend fun deleteGeneratedPath(pathId: String)

    @Query("DELETE FROM generated_paths")
    suspend fun clearGeneratedPaths()

    @Query("SELECT * FROM generated_exercises ORDER BY createdAt DESC")
    fun observeGeneratedExercises(): Flow<List<GeneratedExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGeneratedExercise(item: GeneratedExerciseEntity)

    @Query("DELETE FROM generated_exercises WHERE exerciseId = :exerciseId")
    suspend fun deleteGeneratedExercise(exerciseId: String)

    @Query("DELETE FROM generated_exercises")
    suspend fun clearGeneratedExercises()

    @Query("SELECT * FROM concept_mastery ORDER BY updatedAt DESC")
    fun observeMastery(): Flow<List<ConceptMasteryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMastery(item: ConceptMasteryEntity)

    @Query("DELETE FROM concept_mastery")
    suspend fun clearMastery()

    @Query("SELECT * FROM exercise_sessions ORDER BY updatedAt DESC")
    fun observeExerciseSessions(): Flow<List<ExerciseSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExerciseSession(item: ExerciseSessionEntity)

    @Query("DELETE FROM exercise_sessions WHERE sessionId = :id")
    suspend fun deleteExerciseSession(id: String)

    @Query("DELETE FROM exercise_sessions")
    suspend fun clearExerciseSessions()

    @Query("SELECT * FROM exercise_bookmarks ORDER BY createdAt DESC")
    fun observeExerciseBookmarks(): Flow<List<ExerciseBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExerciseBookmark(item: ExerciseBookmarkEntity)

    @Query("DELETE FROM exercise_bookmarks WHERE exerciseId = :exerciseId")
    suspend fun deleteExerciseBookmark(exerciseId: String)

    @Query("DELETE FROM exercise_bookmarks")
    suspend fun clearExerciseBookmarks()
}

@Database(
    entities = [
        LessonProgressEntity::class,
        ExerciseAttemptEntity::class,
        BookmarkEntity::class,
        NoteEntity::class,
        ExperimentProgressEntity::class,
        FlashcardProgressEntity::class,
        MLProjectEntity::class,
        MLRunEntity::class,
        ChallengeProgressEntity::class,
        AIConversationEntity::class,
        AIMessageEntity::class,
        GeneratedLessonEntity::class,
        GeneratedPathEntity::class,
        GeneratedExerciseEntity::class,
        ConceptMasteryEntity::class,
        ExerciseSessionEntity::class,
        ExerciseBookmarkEntity::class,
        GeneratedFlashcardDeckEntity::class,
        CustomFlashcardEntity::class,
        FlashcardReviewEntity::class,
        ExerciseAttemptLogEntity::class,
        NumPyExerciseProgressEntity::class,
        GlossaryPrefEntity::class,
        ConceptReinforcementEntity::class,
        DailyReviewStateEntity::class,
        DerivationProgressEntity::class,
        ShapeDrillProgressEntity::class,
        FeynmanAttemptEntity::class,
        DiagnosticMissionProgressEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun learningDao(): LearningDao
    abstract fun studioDao(): StudioDao
    abstract fun aiDao(): AIDao
    abstract fun v4Dao(): LearningV4Dao
    abstract fun v5Dao(): LearningV5Dao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS ml_projects (
                        projectId TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        datasetId TEXT NOT NULL,
                        targetColumn TEXT NOT NULL,
                        modelType TEXT NOT NULL,
                        scaling TEXT NOT NULL,
                        imputeStrategy TEXT NOT NULL,
                        trainSplit REAL NOT NULL,
                        notes TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS ml_runs (
                        runId TEXT NOT NULL PRIMARY KEY,
                        projectId TEXT NOT NULL,
                        modelType TEXT NOT NULL,
                        hyperparamsJson TEXT NOT NULL,
                        metricName TEXT NOT NULL,
                        trainScore REAL NOT NULL,
                        valScore REAL NOT NULL,
                        secondaryMetric TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS challenge_progress (
                        challengeId TEXT NOT NULL PRIMARY KEY,
                        completed INTEGER NOT NULL,
                        bestScore REAL NOT NULL,
                        attempts INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS ai_conversations (
                        conversationId TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        contextType TEXT NOT NULL,
                        contextId TEXT NOT NULL,
                        contextLabel TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS ai_messages (
                        messageId TEXT NOT NULL PRIMARY KEY,
                        conversationId TEXT NOT NULL,
                        role TEXT NOT NULL,
                        content TEXT NOT NULL,
                        modeId TEXT,
                        hasImage INTEGER NOT NULL,
                        imageWidth INTEGER,
                        imageHeight INTEGER,
                        providerId TEXT,
                        modelId TEXT,
                        bookmarked INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS generated_lessons (
                        lessonId TEXT NOT NULL PRIMARY KEY,
                        pathId TEXT,
                        title TEXT NOT NULL,
                        subject TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        language TEXT NOT NULL,
                        schemaVersion INTEGER NOT NULL,
                        payloadJson TEXT NOT NULL,
                        relatedLessonId TEXT,
                        mathValidated INTEGER NOT NULL,
                        validationNote TEXT NOT NULL,
                        completed INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS generated_paths (
                        pathId TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        goal TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        language TEXT NOT NULL,
                        outlineJson TEXT NOT NULL,
                        schemaVersion INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS generated_exercises (
                        exerciseId TEXT NOT NULL PRIMARY KEY,
                        lessonId TEXT,
                        subject TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        kind TEXT NOT NULL,
                        language TEXT NOT NULL,
                        schemaVersion INTEGER NOT NULL,
                        payloadJson TEXT NOT NULL,
                        mathValidated INTEGER NOT NULL,
                        validationNote TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS concept_mastery (
                        topicId TEXT NOT NULL PRIMARY KEY,
                        label TEXT NOT NULL,
                        level TEXT NOT NULL,
                        score REAL NOT NULL,
                        attemptsCount INTEGER NOT NULL,
                        correctCount INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS exercise_sessions (
                        sessionId TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        filterLabel TEXT NOT NULL,
                        totalCount INTEGER NOT NULL,
                        answeredCount INTEGER NOT NULL,
                        correctCount INTEGER NOT NULL,
                        currentIndex INTEGER NOT NULL,
                        exerciseIdsJson TEXT NOT NULL,
                        completed INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS exercise_bookmarks (
                        exerciseId TEXT NOT NULL PRIMARY KEY,
                        note TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )"""
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS generated_flashcard_decks (
                        deckId TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        topic TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        language TEXT NOT NULL,
                        cardCount INTEGER NOT NULL,
                        schemaVersion INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS custom_flashcards (
                        cardId TEXT NOT NULL PRIMARY KEY,
                        deckId TEXT NOT NULL,
                        category TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        front TEXT NOT NULL,
                        back TEXT NOT NULL,
                        formula TEXT,
                        hint TEXT,
                        isAiGenerated INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS flashcard_reviews (
                        cardId TEXT NOT NULL PRIMARY KEY,
                        box INTEGER NOT NULL,
                        easeFactor REAL NOT NULL,
                        intervalDays INTEGER NOT NULL,
                        streak INTEGER NOT NULL,
                        reviewCount INTEGER NOT NULL,
                        lapseCount INTEGER NOT NULL,
                        lastRating TEXT NOT NULL,
                        saved INTEGER NOT NULL,
                        nextReviewAt INTEGER NOT NULL,
                        lastReviewedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS exercise_attempt_log (
                        logId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        exerciseId TEXT NOT NULL,
                        topicId TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        correct INTEGER NOT NULL,
                        hintsUsed INTEGER NOT NULL,
                        answerPreview TEXT NOT NULL,
                        timestamp INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS numpy_exercise_progress (
                        exerciseId TEXT NOT NULL PRIMARY KEY,
                        lastCode TEXT NOT NULL,
                        passed INTEGER NOT NULL,
                        attempts INTEGER NOT NULL,
                        hintsUsed INTEGER NOT NULL,
                        lastError TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS glossary_prefs (
                        termId TEXT NOT NULL PRIMARY KEY,
                        favorite INTEGER NOT NULL,
                        lastViewedAt INTEGER NOT NULL
                    )"""
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE lesson_progress ADD COLUMN completedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE lesson_progress SET completedAt = lastVisitedAt WHERE completed = 1 AND completedAt = 0")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS concept_reinforcement (
                        lessonId TEXT NOT NULL PRIMARY KEY,
                        stageDay INTEGER NOT NULL,
                        nextDueAt INTEGER NOT NULL,
                        lastReviewedAt INTEGER NOT NULL,
                        correctStreak INTEGER NOT NULL,
                        attempts INTEGER NOT NULL,
                        lastQuestionIndex INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS daily_review_state (
                        stateId TEXT NOT NULL PRIMARY KEY,
                        dateKey TEXT NOT NULL,
                        queueJson TEXT NOT NULL,
                        completedIdsJson TEXT NOT NULL,
                        correctIdsJson TEXT NOT NULL,
                        currentIndex INTEGER NOT NULL,
                        completedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS derivation_progress (
                        derivationId TEXT NOT NULL PRIMARY KEY,
                        completed INTEGER NOT NULL,
                        currentStep INTEGER NOT NULL,
                        mistakesCount INTEGER NOT NULL,
                        hintsUsed INTEGER NOT NULL,
                        attempts INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS shape_drill_progress (
                        drillId TEXT NOT NULL PRIMARY KEY,
                        solved INTEGER NOT NULL,
                        attempts INTEGER NOT NULL,
                        lastCorrect INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS feynman_attempts (
                        promptId TEXT NOT NULL PRIMARY KEY,
                        lastResponse TEXT NOT NULL,
                        coveredCount INTEGER NOT NULL,
                        totalCheckpoints INTEGER NOT NULL,
                        confidenceBand TEXT NOT NULL,
                        aiFeedback TEXT NOT NULL,
                        attempts INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS diagnostic_mission_progress (
                        missionId TEXT NOT NULL PRIMARY KEY,
                        completed INTEGER NOT NULL,
                        bestScore INTEGER NOT NULL,
                        chosenFixId TEXT NOT NULL,
                        attempts INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )"""
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ml_forge_offline.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
