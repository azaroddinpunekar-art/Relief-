package com.example.data.local

import android.content.Context
import android.util.JsonReader
import android.util.Log
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

data class ScriptureIntegrityReport(
    val isLoading: Boolean = true,
    val quranSurahsCount: Int = 0,
    val quranExpectedSurahs: Int = 114,
    val quranVersesCount: Int = 0,
    val quranExpectedVerses: Int = 6236,
    val quranPopulatedVersesCount: Int = 0,
    val quranMissingIdentifiers: Int = 0,
    val gitaChaptersCount: Int = 0,
    val gitaExpectedChapters: Int = 18,
    val gitaVersesCount: Int = 0,
    val gitaExpectedVerses: Int = 700,
    val gitaPopulatedVersesCount: Int = 0,
    val gitaMissingIdentifiers: Int = 0,
    val errorMessage: String? = null
) {
    val isQuranComplete: Boolean
        get() = !isLoading &&
            errorMessage == null &&
            quranSurahsCount == quranExpectedSurahs &&
            quranVersesCount == quranExpectedVerses &&
            quranPopulatedVersesCount == quranExpectedVerses &&
            quranMissingIdentifiers == 0

    val isGitaComplete: Boolean
        get() = !isLoading &&
            errorMessage == null &&
            gitaChaptersCount == gitaExpectedChapters &&
            gitaVersesCount == gitaExpectedVerses &&
            gitaPopulatedVersesCount == gitaExpectedVerses &&
            gitaMissingIdentifiers == 0

    val isAllComplete: Boolean get() = isQuranComplete && isGitaComplete
}

class ScriptureSeederAndValidator(
    private val context: Context,
    private val db: ReliefDatabase
) {
    private val mutex = Mutex()
    private val _report = MutableStateFlow(ScriptureIntegrityReport(isLoading = true))
    val integrityReport: StateFlow<ScriptureIntegrityReport> = _report.asStateFlow()

    suspend fun ensureSeededAndValidated(): ScriptureIntegrityReport = mutex.withLock {
        withContext(Dispatchers.IO) {
            try {
                val quranDao = db.quranDao()
                val gitaDao = db.gitaDao()
                val editionDao = db.editionMetadataDao()

                val needsQuranSeed = quranDao.countSurahs() != 114 || quranDao.countVerses() != 6236
                val needsGitaSeed = gitaDao.countChapters() != 18 || gitaDao.countVerses() != 700

                if (needsQuranSeed) {
                    seedQuranFromAssets(quranDao, editionDao)
                }
                if (needsGitaSeed) {
                    seedGitaFromAssets(gitaDao, editionDao)
                }

                val report = runStrictValidation(quranDao, gitaDao)
                _report.value = report
                report
            } catch (e: Exception) {
                Log.e(TAG, "Scripture seeding/validation failed", e)
                val failed = ScriptureIntegrityReport(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Failed to load scripture library"
                )
                _report.value = failed
                failed
            }
        }
    }

    suspend fun refreshValidation(): ScriptureIntegrityReport = withContext(Dispatchers.IO) {
        val report = runStrictValidation(db.quranDao(), db.gitaDao())
        _report.value = report
        report
    }

    private suspend fun runStrictValidation(
        quranDao: QuranDao,
        gitaDao: GitaDao
    ): ScriptureIntegrityReport {
        val qSurahs = quranDao.getAllSurahs()
        val qVerseCount = quranDao.countVerses()
        val qCompleteCount = quranDao.countCompleteVerses()
        val qExpectedFromSurahs = qSurahs.sumOf { it.ayahCount }
        val qMissingIds = if (qSurahs.size == 114 && qSurahs.map { it.number }.toSet().size == 114 && qExpectedFromSurahs == 6236) {
            (6236 - qVerseCount).coerceAtLeast(0)
        } else {
            (6236 - qVerseCount).coerceAtLeast(1)
        }

        val gChapters = gitaDao.getAllChapters()
        val gVerseCount = gitaDao.countVerses()
        val gCompleteCount = gitaDao.countCompleteVerses()
        val gExpectedFromChapters = gChapters.sumOf { it.versesCount }
        val gMissingIds = if (gChapters.size == 18 && gChapters.map { it.number }.toSet().size == 18 && gExpectedFromChapters == 700) {
            (700 - gVerseCount).coerceAtLeast(0)
        } else {
            (700 - gVerseCount).coerceAtLeast(1)
        }

        return ScriptureIntegrityReport(
            isLoading = false,
            quranSurahsCount = qSurahs.size,
            quranVersesCount = qVerseCount,
            quranPopulatedVersesCount = qCompleteCount,
            quranMissingIdentifiers = qMissingIds,
            gitaChaptersCount = gChapters.size,
            gitaVersesCount = gVerseCount,
            gitaPopulatedVersesCount = gCompleteCount,
            gitaMissingIdentifiers = gMissingIds
        )
    }

    private suspend fun seedQuranFromAssets(
        quranDao: QuranDao,
        editionDao: EditionMetadataDao
    ) {
        val editions = mutableListOf<EditionMetadataEntity>()
        val surahs = mutableListOf<QuranSurahEntity>()
        val verses = mutableListOf<QuranVerseEntity>()

        context.assets.open("quran_complete.json").use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "metadata" -> readEditionsFromMetadata(reader, "Holy Quran", editions)
                        "surahs" -> {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                surahs.add(readSurah(reader))
                            }
                            reader.endArray()
                        }
                        "verses" -> {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                verses.add(readQuranVerse(reader))
                            }
                            reader.endArray()
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }

        db.withTransaction {
            editionDao.insertAll(editions)
            quranDao.insertSurahs(surahs)
            verses.chunked(500).forEach { batch ->
                quranDao.insertVerses(batch)
            }
        }
    }

    private suspend fun seedGitaFromAssets(
        gitaDao: GitaDao,
        editionDao: EditionMetadataDao
    ) {
        val editions = mutableListOf<EditionMetadataEntity>()
        val chapters = mutableListOf<GitaChapterEntity>()
        val verses = mutableListOf<GitaVerseEntity>()

        context.assets.open("gita_complete.json").use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "metadata" -> readEditionsFromMetadata(reader, "Bhagavad Gita", editions)
                        "chapters" -> {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                chapters.add(readGitaChapter(reader))
                            }
                            reader.endArray()
                        }
                        "verses" -> {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                verses.add(readGitaVerse(reader))
                            }
                            reader.endArray()
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }

        db.withTransaction {
            editionDao.insertAll(editions)
            gitaDao.insertChapters(chapters)
            verses.chunked(250).forEach { batch ->
                gitaDao.insertVerses(batch)
            }
        }
    }

    private fun readEditionsFromMetadata(
        reader: JsonReader,
        defaultScripture: String,
        out: MutableList<EditionMetadataEntity>
    ) {
        var scripture = defaultScripture
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "scripture" -> scripture = reader.nextString()
                "editions" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        var field = ""
                        var edition = ""
                        var translator = ""
                        var language = ""
                        var source = ""
                        var license = ""
                        reader.beginObject()
                        while (reader.hasNext()) {
                            when (reader.nextName()) {
                                "field" -> field = reader.nextString()
                                "edition" -> edition = reader.nextString()
                                "translator" -> translator = reader.nextString()
                                "language" -> language = reader.nextString()
                                "source" -> source = reader.nextString()
                                "license" -> license = reader.nextString()
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                        out.add(
                            EditionMetadataEntity(
                                id = "${scripture}_$field",
                                scripture = scripture,
                                fieldName = field,
                                edition = edition,
                                translator = translator,
                                language = language,
                                source = source,
                                license = license
                            )
                        )
                    }
                    reader.endArray()
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()
    }

    private fun readSurah(reader: JsonReader): QuranSurahEntity {
        var number = 0
        var arabicName = ""
        var englishName = ""
        var englishNameTranslation = ""
        var revelationType = ""
        var ayahCount = 0
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "number" -> number = reader.nextInt()
                "arabicName" -> arabicName = reader.nextString()
                "englishName" -> englishName = reader.nextString()
                "englishNameTranslation" -> englishNameTranslation = reader.nextString()
                "revelationType" -> revelationType = reader.nextString()
                "ayahCount" -> ayahCount = reader.nextInt()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return QuranSurahEntity(number, arabicName, englishName, englishNameTranslation, revelationType, ayahCount)
    }

    private fun readQuranVerse(reader: JsonReader): QuranVerseEntity {
        var g = 0
        var s = 0
        var v = 0
        var ar = ""
        var tr = ""
        var en = ""
        var hi = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "g" -> g = reader.nextInt()
                "s" -> s = reader.nextInt()
                "v" -> v = reader.nextInt()
                "ar" -> ar = reader.nextString()
                "tr" -> tr = reader.nextString()
                "en" -> en = reader.nextString()
                "hi" -> hi = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return QuranVerseEntity(
            id = "Q:$s:$v",
            globalNumber = g,
            surahNumber = s,
            verseNumber = v,
            arabicText = ar,
            transliteration = tr,
            englishText = en,
            hindiText = hi
        )
    }

    private fun readGitaChapter(reader: JsonReader): GitaChapterEntity {
        var number = 0
        var versesCount = 0
        var sanskritName = ""
        var englishName = ""
        var hindiName = ""
        var transliteration = ""
        var summaryEn = ""
        var summaryHi = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "number" -> number = reader.nextInt()
                "versesCount" -> versesCount = reader.nextInt()
                "sanskritName" -> sanskritName = reader.nextString()
                "englishName" -> englishName = reader.nextString()
                "hindiName" -> hindiName = reader.nextString()
                "transliteration" -> transliteration = reader.nextString()
                "summaryEn" -> summaryEn = reader.nextString()
                "summaryHi" -> summaryHi = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return GitaChapterEntity(
            number, versesCount, sanskritName, englishName, hindiName, transliteration, summaryEn, summaryHi
        )
    }

    private fun readGitaVerse(reader: JsonReader): GitaVerseEntity {
        var c = 0
        var v = 0
        var sp = ""
        var sa = ""
        var tr = ""
        var en = ""
        var hi = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "c" -> c = reader.nextInt()
                "v" -> v = reader.nextInt()
                "sp" -> sp = reader.nextString()
                "sa" -> sa = reader.nextString()
                "tr" -> tr = reader.nextString()
                "en" -> en = reader.nextString()
                "hi" -> hi = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return GitaVerseEntity(
            id = "G:$c:$v",
            chapterNumber = c,
            verseNumber = v,
            speaker = sp,
            sanskritText = sa,
            transliteration = tr,
            englishText = en,
            hindiText = hi
        )
    }

    private companion object {
        const val TAG = "ScriptureSeeder"
    }
}
