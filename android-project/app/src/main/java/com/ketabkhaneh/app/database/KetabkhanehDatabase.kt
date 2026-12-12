package com.ketabkhaneh.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Production Room database.
 * Starts completely empty with ZERO pre-populated user data.
 * Never uses fallbackToDestructiveMigration so user reading history is never lost.
 */
@Database(
    entities = [
        UserProfileEntity::class,
        LibraryEntity::class,
        BookEntity::class,
        ShelfEntity::class,
        BookShelfCrossRef::class,
        ReadingSessionEntity::class,
        NoteEntity::class,
        GoalEntity::class,
        ChallengeEntity::class,
        AchievementUnlockEntity::class,
        LendingRecordEntity::class,
        ReadingDiaryEntity::class,
        AureliusMemoryEntity::class,
        StudyRoomEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(KetabkhanehConverters::class)
abstract class KetabkhanehDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun libraryDao(): LibraryDao
    abstract fun bookDao(): BookDao
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun noteDao(): NoteDao
    abstract fun goalAndChallengeDao(): GoalAndChallengeDao
    abstract fun diaryAndExtraDao(): DiaryAndExtraDao

    companion object {
        @Volatile
        private var INSTANCE: KetabkhanehDatabase? = null

        fun getInstance(context: Context): KetabkhanehDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KetabkhanehDatabase::class.java,
                    "ketabkhaneh_production.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
