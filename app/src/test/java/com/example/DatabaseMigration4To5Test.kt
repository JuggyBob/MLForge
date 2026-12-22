package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.core.persistence.AppDatabase
import com.example.core.persistence.DailyReviewStateEntity
import com.example.core.persistence.LearningRepository
import com.example.core.persistence.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseMigration4To5Test {

    @Test
    fun `migration 4 to 5 preserves v4 rows, backfills completedAt, and enables all v5 tables`() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_mig_v4_to_v5_${System.nanoTime()}.db"

        // 1. Create a real v4 SQLite schema and populate v4 rows
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(ctx)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE lesson_progress (lessonId TEXT NOT NULL PRIMARY KEY, completed INTEGER NOT NULL, lastVisitedAt INTEGER NOT NULL, checkPassed INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE exercise_attempts (exerciseId TEXT NOT NULL PRIMARY KEY, solved INTEGER NOT NULL, attempts INTEGER NOT NULL, lastCorrect INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE bookmarks (lessonId TEXT NOT NULL PRIMARY KEY, createdAt INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE notes (lessonId TEXT NOT NULL PRIMARY KEY, content TEXT NOT NULL, updatedAt INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE experiment_progress (experimentId TEXT NOT NULL PRIMARY KEY, completed INTEGER NOT NULL, completedAt INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE flashcard_progress (cardId TEXT NOT NULL PRIMARY KEY, known INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                        AppDatabase.MIGRATION_1_2.migrate(db)
                        AppDatabase.MIGRATION_2_3.migrate(db)
                        AppDatabase.MIGRATION_3_4.migrate(db)
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.use { sqlDb ->
            sqlDb.execSQL("INSERT INTO lesson_progress (lessonId, completed, lastVisitedAt, checkPassed) VALUES ('m1_l1', 1, 1690000000000, 1)")
            sqlDb.execSQL("INSERT INTO numpy_exercise_progress (exerciseId, lastCode, passed, attempts, hintsUsed, lastError, updatedAt) VALUES ('np01', 'a = 1', 1, 2, 0, '', 1690000000000)")
        }
        helper.close()

        // 2. Open with Room v5 + MIGRATION_4_5 (NO fallback)
        val roomDb = Room.databaseBuilder(ctx, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5)
            .allowMainThreadQueries()
            .build()
        try {
            val migratedLesson = roomDb.learningDao().getLessonProgress("m1_l1")!!
            assertTrue(migratedLesson.completed)
            assertEquals(1690000000000L, migratedLesson.completedAt)
            assertTrue(roomDb.v4Dao().getNumPyProgress("np01")!!.passed)

            val repo = LearningRepository(roomDb.learningDao(), roomDb.studioDao(), roomDb.aiDao(), roomDb.v4Dao(), roomDb.v5Dao())
            val now = 1_700_000_000_000L
            repo.setLessonCompleted("nn2_backprop", true, nowMs = now)
            val reinf = roomDb.v5Dao().getConceptReinforcement("nn2_backprop")!!
            assertEquals(3, reinf.stageDay)
            repo.recordConceptReinforcementResult("nn2_backprop", "Backprop", correct = true, questionIndex = 1, nowMs = now + 1000L)
            assertEquals(7, roomDb.v5Dao().getConceptReinforcement("nn2_backprop")!!.stageDay)

            repo.recordDerivationProgress("deriv_backprop", completed = true, currentStep = 5, mistakesDelta = 0, hintsDelta = 1, topicId = "backprop", topicLabel = "Backprop")
            repo.recordShapeDrillResult("ts01", correct = true, topicId = "tensors", topicLabel = "Tensors")
            repo.saveFeynmanAttempt("fy01", "clear sample text here", 3, 3, "SOLID", "", "gd", "GD")
            repo.recordDiagnosticMission("dm01", completed = true, score = 95, chosenFixId = "dm01_i1", topicId = "overfitting", topicLabel = "Overfitting")
            repo.saveDailyReviewState(DailyReviewStateEntity("today", "2026-12-21", "[]", "[0]", "1", 1, now))

            // Export v5 backup & verify round-trip restore into a clean in-memory DB
            val backup = repo.exportBackupJson(UserPreferences())
            assertTrue(backup.contains("\"version\": 5"))

            val cleanDb = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).allowMainThreadQueries().build()
            try {
                val restoreRepo = LearningRepository(cleanDb.learningDao(), cleanDb.studioDao(), cleanDb.aiDao(), cleanDb.v4Dao(), cleanDb.v5Dao())
                val imported = restoreRepo.importBackupJson(backup)
                assertTrue(imported.isSuccess)
                assertTrue(cleanDb.v5Dao().observeDerivationProgress().first().first().completed)
                assertTrue(cleanDb.v5Dao().observeShapeDrillProgress().first().first().solved)
                assertEquals("SOLID", cleanDb.v5Dao().observeFeynmanAttempts().first().first().confidenceBand)
                assertEquals(95, cleanDb.v5Dao().observeDiagnosticMissions().first().first().bestScore)
            } finally {
                cleanDb.close()
            }
        } finally {
            roomDb.close()
            ctx.deleteDatabase(dbName)
        }
    }
}
