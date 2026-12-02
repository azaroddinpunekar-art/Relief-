package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<QuranSurahEntity>>

    @Query("SELECT * FROM quran_surahs ORDER BY number ASC")
    suspend fun getAllSurahs(): List<QuranSurahEntity>

    @Query("SELECT * FROM quran_surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): QuranSurahEntity?

    @Query("SELECT * FROM quran_verses WHERE surahNumber = :surahNumber ORDER BY verseNumber ASC LIMIT :limit OFFSET :offset")
    suspend fun getVersesBySurahPaged(surahNumber: Int, limit: Int, offset: Int): List<QuranVerseEntity>

    @Query("SELECT * FROM quran_verses WHERE surahNumber = :surahNumber ORDER BY verseNumber ASC")
    fun observeVersesBySurah(surahNumber: Int): Flow<List<QuranVerseEntity>>

    @Query("SELECT * FROM quran_verses WHERE id = :id LIMIT 1")
    suspend fun getVerseById(id: String): QuranVerseEntity?

    @Query("SELECT * FROM quran_verses WHERE id IN (:ids)")
    suspend fun getVersesByIds(ids: List<String>): List<QuranVerseEntity>

    @Query(
        """
        SELECT * FROM quran_verses
        WHERE englishText LIKE '%' || :query || '%'
           OR hindiText LIKE '%' || :query || '%'
           OR transliteration LIKE '%' || :query || '%'
           OR arabicText LIKE '%' || :query || '%'
        ORDER BY surahNumber ASC, verseNumber ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun searchVerses(query: String, limit: Int, offset: Int): List<QuranVerseEntity>

    @Query("SELECT COUNT(*) FROM quran_surahs")
    suspend fun countSurahs(): Int

    @Query("SELECT COUNT(*) FROM quran_verses")
    suspend fun countVerses(): Int

    @Query(
        """
        SELECT COUNT(*) FROM quran_verses
        WHERE length(trim(arabicText)) > 0
          AND length(trim(transliteration)) > 0
          AND length(trim(englishText)) > 0
          AND length(trim(hindiText)) > 0
        """
    )
    suspend fun countCompleteVerses(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<QuranSurahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<QuranVerseEntity>)
}

@Dao
interface GitaDao {
    @Query("SELECT * FROM gita_chapters ORDER BY number ASC")
    fun observeAllChapters(): Flow<List<GitaChapterEntity>>

    @Query("SELECT * FROM gita_chapters ORDER BY number ASC")
    suspend fun getAllChapters(): List<GitaChapterEntity>

    @Query("SELECT * FROM gita_chapters WHERE number = :chapterNumber LIMIT 1")
    suspend fun getChapter(chapterNumber: Int): GitaChapterEntity?

    @Query("SELECT * FROM gita_verses WHERE chapterNumber = :chapterNumber ORDER BY verseNumber ASC LIMIT :limit OFFSET :offset")
    suspend fun getVersesByChapterPaged(chapterNumber: Int, limit: Int, offset: Int): List<GitaVerseEntity>

    @Query("SELECT * FROM gita_verses WHERE chapterNumber = :chapterNumber ORDER BY verseNumber ASC")
    fun observeVersesByChapter(chapterNumber: Int): Flow<List<GitaVerseEntity>>

    @Query("SELECT * FROM gita_verses WHERE id = :id LIMIT 1")
    suspend fun getVerseById(id: String): GitaVerseEntity?

    @Query("SELECT * FROM gita_verses WHERE id IN (:ids)")
    suspend fun getVersesByIds(ids: List<String>): List<GitaVerseEntity>

    @Query(
        """
        SELECT * FROM gita_verses
        WHERE englishText LIKE '%' || :query || '%'
           OR hindiText LIKE '%' || :query || '%'
           OR transliteration LIKE '%' || :query || '%'
           OR sanskritText LIKE '%' || :query || '%'
        ORDER BY chapterNumber ASC, verseNumber ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun searchVerses(query: String, limit: Int, offset: Int): List<GitaVerseEntity>

    @Query("SELECT COUNT(*) FROM gita_chapters")
    suspend fun countChapters(): Int

    @Query("SELECT COUNT(*) FROM gita_verses")
    suspend fun countVerses(): Int

    @Query(
        """
        SELECT COUNT(*) FROM gita_verses
        WHERE length(trim(sanskritText)) > 0
          AND length(trim(transliteration)) > 0
          AND length(trim(englishText)) > 0
          AND length(trim(hindiText)) > 0
        """
    )
    suspend fun countCompleteVerses(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<GitaChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<GitaVerseEntity>)
}

@Dao
interface EditionMetadataDao {
    @Query("SELECT * FROM edition_metadata ORDER BY scripture ASC, fieldName ASC")
    fun observeAll(): Flow<List<EditionMetadataEntity>>

    @Query("SELECT * FROM edition_metadata ORDER BY scripture ASC, fieldName ASC")
    suspend fun getAll(): List<EditionMetadataEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EditionMetadataEntity>)
}

@Dao
interface LocalUserDataDao {
    @Query("SELECT * FROM local_bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<LocalBookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM local_bookmarks WHERE verseKey = :verseKey)")
    fun observeIsBookmarked(verseKey: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: LocalBookmarkEntity)

    @Query("DELETE FROM local_bookmarks WHERE verseKey = :verseKey")
    suspend fun deleteBookmark(verseKey: String)

    @Query("SELECT * FROM local_reading_history ORDER BY visitedAtMillis DESC LIMIT 50")
    fun observeReadingHistory(): Flow<List<LocalReadingHistoryEntity>>

    @Insert
    suspend fun insertReadingHistory(entry: LocalReadingHistoryEntity)

    @Query("DELETE FROM local_reading_history")
    suspend fun clearReadingHistory()

    @Query("SELECT * FROM local_search_history ORDER BY searchedAtMillis DESC LIMIT 20")
    fun observeSearchHistory(): Flow<List<LocalSearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearchQuery(entry: LocalSearchHistoryEntity)

    @Query("DELETE FROM local_search_history")
    suspend fun clearSearchHistory()

    @Query("SELECT * FROM local_ai_history ORDER BY createdAtMillis DESC LIMIT 40")
    fun observeAiHistory(): Flow<List<LocalAiHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiHistory(entry: LocalAiHistoryEntity)

    @Query("DELETE FROM local_ai_history WHERE id = :id")
    suspend fun deleteAiHistory(id: String)
}
