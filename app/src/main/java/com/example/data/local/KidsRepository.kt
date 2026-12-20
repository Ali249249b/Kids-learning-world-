package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import com.example.data.model.EducationalContentMore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class KidsRepository(
    private val context: Context,
    private val dao: KidsDao
) {
    val settingsFlow: Flow<AppSettingsEntity> =
        dao.observeSettings().map { it ?: AppSettingsEntity() }

    val progressFlow: Flow<List<LessonProgressEntity>> = dao.observeAllProgress()
    val quizAttemptsFlow: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
    val badgesFlow: Flow<List<BadgeUnlockEntity>> = dao.observeUnlockedBadges()
    val drawingsFlow: Flow<List<SavedDrawingEntity>> = dao.observeSavedDrawings()

    suspend fun ensureInitialized() {
        if (dao.getSettingsOnce() == null) {
            dao.upsertSettings(AppSettingsEntity())
        }
    }

    suspend fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        val current = dao.getSettingsOnce() ?: AppSettingsEntity()
        dao.upsertSettings(transform(current))
    }

    suspend fun recordLessonComplete(
        categoryId: String,
        lessonKey: String,
        stars: Int,
        allCurrentProgress: List<LessonProgressEntity>
    ): List<String> {
        val alreadyExists = allCurrentProgress.any {
            it.categoryId == categoryId && it.lessonKey == lessonKey
        }
        dao.upsertLessonProgress(
            LessonProgressEntity(
                categoryId = categoryId,
                lessonKey = lessonKey,
                starsEarned = stars,
                completedAt = System.currentTimeMillis()
            )
        )
        val currentSettings = dao.getSettingsOnce() ?: AppSettingsEntity()
        val addedStars = if (alreadyExists) 0 else stars
        val newTotal = currentSettings.totalStars + addedStars
        dao.upsertSettings(
            currentSettings.copy(
                totalStars = newTotal,
                lastCategoryId = categoryId
            )
        )
        val updatedProgress = if (alreadyExists) allCurrentProgress else {
            allCurrentProgress + LessonProgressEntity(categoryId, lessonKey, stars)
        }
        return checkAndUnlockBadges(newTotal, updatedProgress)
    }

    suspend fun recordQuizAttempt(categoryId: String, isCorrect: Boolean) {
        dao.insertQuizAttempt(QuizAttemptEntity(categoryId = categoryId, isCorrect = isCorrect))
    }

    suspend fun addBonusStars(amount: Int, allCurrentProgress: List<LessonProgressEntity>): List<String> {
        val current = dao.getSettingsOnce() ?: AppSettingsEntity()
        val newTotal = current.totalStars + amount
        dao.upsertSettings(current.copy(totalStars = newTotal))
        return checkAndUnlockBadges(newTotal, allCurrentProgress)
    }

    suspend fun claimDailyChallenge(todayKey: String, bonusStars: Int, allCurrentProgress: List<LessonProgressEntity>): List<String> {
        val current = dao.getSettingsOnce() ?: AppSettingsEntity()
        if (current.lastDailyClaimDate == todayKey) return emptyList()
        val newTotal = current.totalStars + bonusStars
        dao.upsertSettings(current.copy(totalStars = newTotal, lastDailyClaimDate = todayKey))
        return checkAndUnlockBadges(newTotal, allCurrentProgress)
    }

    suspend fun addLearningMinutes(minutes: Int) {
        if (minutes <= 0) return
        val current = dao.getSettingsOnce() ?: AppSettingsEntity()
        dao.upsertSettings(current.copy(totalMinutesLearned = current.totalMinutesLearned + minutes))
    }

    private suspend fun checkAndUnlockBadges(
        totalStars: Int,
        progress: List<LessonProgressEntity>
    ): List<String> {
        val newlyUnlocked = mutableListOf<String>()
        val countsByCat = progress.groupingBy { it.categoryId }.eachCount()
        EducationalContentMore.badgesList.forEach { badge ->
            val meetsStars = badge.targetStars > 0 && totalStars >= badge.targetStars
            val meetsCat = badge.requiredCategory != null &&
                (countsByCat[badge.requiredCategory.id] ?: 0) >= badge.requiredCount
            if (meetsStars || meetsCat) {
                dao.insertBadge(BadgeUnlockEntity(badge.id))
                newlyUnlocked.add(badge.id)
            }
        }
        return newlyUnlocked
    }

    suspend fun saveDrawingBitmap(bitmap: Bitmap, title: String): SavedDrawingEntity? =
        withContext(Dispatchers.IO) {
            runCatching {
                val folder = File(context.filesDir, "drawings").apply { mkdirs() }
                val file = File(folder, "art_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                val entity = SavedDrawingEntity(title = title, filePath = file.absolutePath)
                dao.insertDrawing(entity)
                entity
            }.getOrNull()
        }

    suspend fun deleteDrawing(drawing: SavedDrawingEntity) = withContext(Dispatchers.IO) {
        runCatching { File(drawing.filePath).delete() }
        dao.deleteDrawingById(drawing.id)
    }

    suspend fun resetAllProgress() {
        withContext(Dispatchers.IO) {
            runCatching {
                File(context.filesDir, "drawings").deleteRecursively()
            }
        }
        dao.clearLessonProgress()
        dao.clearQuizAttempts()
        dao.clearBadges()
        dao.clearSavedDrawings()
        val current = dao.getSettingsOnce() ?: AppSettingsEntity()
        dao.upsertSettings(
            current.copy(
                totalStars = 0,
                totalMinutesLearned = 0,
                lastDailyClaimDate = "",
                lastCategoryId = "urdu"
            )
        )
    }
}
