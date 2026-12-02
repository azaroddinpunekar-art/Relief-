package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "quran_surahs")
data class QuranSurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val ayahCount: Int
)

@Entity(
    tableName = "quran_verses",
    indices = [
        Index(value = ["surahNumber", "verseNumber"], unique = true),
        Index(value = ["globalNumber"], unique = true)
    ]
)
data class QuranVerseEntity(
    @PrimaryKey val id: String, // "Q:{surah}:{verse}"
    val globalNumber: Int,
    val surahNumber: Int,
    val verseNumber: Int,
    val arabicText: String,
    val transliteration: String,
    val englishText: String,
    val hindiText: String
)

@Entity(tableName = "gita_chapters")
data class GitaChapterEntity(
    @PrimaryKey val number: Int,
    val versesCount: Int,
    val sanskritName: String,
    val englishName: String,
    val hindiName: String,
    val transliteration: String,
    val summaryEn: String,
    val summaryHi: String
)

@Entity(
    tableName = "gita_verses",
    indices = [Index(value = ["chapterNumber", "verseNumber"], unique = true)]
)
data class GitaVerseEntity(
    @PrimaryKey val id: String, // "G:{chapter}:{verse}"
    val chapterNumber: Int,
    val verseNumber: Int,
    val speaker: String,
    val sanskritText: String,
    val transliteration: String,
    val englishText: String,
    val hindiText: String
)

@Entity(tableName = "edition_metadata")
data class EditionMetadataEntity(
    @PrimaryKey val id: String,
    val scripture: String,
    val fieldName: String,
    val edition: String,
    val translator: String,
    val language: String,
    val source: String,
    val license: String
)

@Entity(tableName = "local_bookmarks")
data class LocalBookmarkEntity(
    @PrimaryKey val verseKey: String, // "Q:2:286" or "G:2:47"
    val scriptureType: String, // "QURAN" or "GITA"
    val referenceTitle: String,
    val originalText: String,
    val transliteration: String,
    val englishText: String,
    val hindiText: String,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_reading_history")
data class LocalReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scriptureType: String, // "QURAN" or "GITA"
    val chapterOrSurah: Int,
    val verseNumber: Int,
    val title: String,
    val visitedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_search_history")
data class LocalSearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_ai_history")
data class LocalAiHistoryEntity(
    @PrimaryKey val id: String,
    val question: String,
    val understanding: String,
    val quranPerspectiveSummary: String,
    val quranVerseIdsCsv: String,
    val gitaPerspectiveSummary: String,
    val gitaVerseIdsCsv: String,
    val commonWisdom: String,
    val practicalActionsJson: String,
    val reflectionQuestion: String,
    val safetyNotice: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
