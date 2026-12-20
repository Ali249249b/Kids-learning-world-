package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppSettingsEntity::class,
        LessonProgressEntity::class,
        QuizAttemptEntity::class,
        BadgeUnlockEntity::class,
        SavedDrawingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KidsDatabase : RoomDatabase() {
    abstract fun kidsDao(): KidsDao

    companion object {
        @Volatile
        private var INSTANCE: KidsDatabase? = null

        fun getInstance(context: Context): KidsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KidsDatabase::class.java,
                    "kids_learning_world.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
