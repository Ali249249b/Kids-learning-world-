package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KidsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    @Query("SELECT * FROM lesson_progress ORDER BY completedAt DESC")
    fun observeAllProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC LIMIT 200")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM badge_unlocks ORDER BY unlockedAt DESC")
    fun observeUnlockedBadges(): Flow<List<BadgeUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: BadgeUnlockEntity)

    @Query("SELECT * FROM saved_drawings ORDER BY createdAt DESC")
    fun observeSavedDrawings(): Flow<List<SavedDrawingEntity>>

    @Insert
    suspend fun insertDrawing(drawing: SavedDrawingEntity)

    @Query("DELETE FROM saved_drawings WHERE id = :id")
    suspend fun deleteDrawingById(id: Int)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearQuizAttempts()

    @Query("DELETE FROM badge_unlocks")
    suspend fun clearBadges()

    @Query("DELETE FROM saved_drawings")
    suspend fun clearSavedDrawings()
}
