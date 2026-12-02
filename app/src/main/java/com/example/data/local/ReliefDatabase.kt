package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuranSurahEntity::class,
        QuranVerseEntity::class,
        GitaChapterEntity::class,
        GitaVerseEntity::class,
        EditionMetadataEntity::class,
        LocalBookmarkEntity::class,
        LocalReadingHistoryEntity::class,
        LocalSearchHistoryEntity::class,
        LocalAiHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ReliefDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun gitaDao(): GitaDao
    abstract fun editionMetadataDao(): EditionMetadataDao
    abstract fun localUserDataDao(): LocalUserDataDao

    companion object {
        @Volatile
        private var INSTANCE: ReliefDatabase? = null

        fun getInstance(context: Context): ReliefDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ReliefDatabase::class.java,
                    "relief_scriptures.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
