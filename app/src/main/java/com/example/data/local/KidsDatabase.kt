package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AppSettingsEntity::class,
        LessonProgressEntity::class,
        QuizAttemptEntity::class,
        BadgeUnlockEntity::class,
        SavedDrawingEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class KidsDatabase : RoomDatabase() {
    abstract fun kidsDao(): KidsDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE app_settings ADD COLUMN ageGroup TEXT NOT NULL DEFAULT '3-5'")
            }
        }

        @Volatile
        private var INSTANCE: KidsDatabase? = null

        fun getInstance(context: Context): KidsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KidsDatabase::class.java,
                    "kids_learning_world.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
