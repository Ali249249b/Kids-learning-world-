package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val languageCode: String = "both",
    val selectedCharacterId: String = "ali",
    val voiceGenderCode: String = "female",
    val speechSpeed: Float = 0.85f,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val lowGraphicsMode: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val ageGroup: String = "3-5",
    val totalStars: Int = 0,
    val totalMinutesLearned: Int = 0,
    val lastCategoryId: String = "urdu",
    val lastDailyClaimDate: String = ""
)

@Entity(tableName = "lesson_progress", primaryKeys = ["categoryId", "lessonKey"])
data class LessonProgressEntity(
    val categoryId: String,
    val lessonKey: String,
    val starsEarned: Int = 1,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: String,
    val isCorrect: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "badge_unlocks")
data class BadgeUnlockEntity(
    @PrimaryKey val badgeId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_drawings")
data class SavedDrawingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis()
)
