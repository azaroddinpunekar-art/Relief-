package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppLanguage(val code: String, val labelEn: String, val labelHi: String) {
    ENGLISH("en", "English", "अंग्रेज़ी (English)"),
    HINDI("hi", "Hindi (हिन्दी)", "हिन्दी")
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark")
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontScale: Float = 1.05f,
    val lastQuranSurah: Int = 1,
    val lastQuranVerse: Int = 1,
    val lastGitaChapter: Int = 1,
    val lastGitaVerse: Int = 1,
    val readQuranSurahs: Set<Int> = emptySet(),
    val readGitaChapters: Set<Int> = emptySet()
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "relief_prefs")

class PreferencesRepository(private val context: Context) {

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val langCode = prefs[KEY_LANGUAGE] ?: AppLanguage.ENGLISH.code
        val themeKey = prefs[KEY_THEME] ?: ThemeMode.SYSTEM.key
        UserPreferences(
            language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ENGLISH,
            themeMode = ThemeMode.entries.firstOrNull { it.key == themeKey } ?: ThemeMode.SYSTEM,
            fontScale = (prefs[KEY_FONT_SCALE] ?: 1.05f).coerceIn(0.85f, 1.45f),
            lastQuranSurah = prefs[KEY_LAST_QURAN_SURAH] ?: 1,
            lastQuranVerse = prefs[KEY_LAST_QURAN_VERSE] ?: 1,
            lastGitaChapter = prefs[KEY_LAST_GITA_CHAPTER] ?: 1,
            lastGitaVerse = prefs[KEY_LAST_GITA_VERSE] ?: 1,
            readQuranSurahs = (prefs[KEY_READ_QURAN_SURAHS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet(),
            readGitaChapters = (prefs[KEY_READ_GITA_CHAPTERS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[KEY_LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[KEY_THEME] = mode.key }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[KEY_FONT_SCALE] = scale.coerceIn(0.85f, 1.45f) }
    }

    suspend fun updateQuranProgress(surahNumber: Int, verseNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_QURAN_SURAH] = surahNumber
            prefs[KEY_LAST_QURAN_VERSE] = verseNumber
            val current = prefs[KEY_READ_QURAN_SURAHS] ?: emptySet()
            prefs[KEY_READ_QURAN_SURAHS] = current + surahNumber.toString()
        }
    }

    suspend fun updateGitaProgress(chapterNumber: Int, verseNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_GITA_CHAPTER] = chapterNumber
            prefs[KEY_LAST_GITA_VERSE] = verseNumber
            val current = prefs[KEY_READ_GITA_CHAPTERS] ?: emptySet()
            prefs[KEY_READ_GITA_CHAPTERS] = current + chapterNumber.toString()
        }
    }

    private companion object {
        val KEY_LANGUAGE = stringPreferencesKey("language")
        val KEY_THEME = stringPreferencesKey("theme_mode")
        val KEY_FONT_SCALE = floatPreferencesKey("font_scale")
        val KEY_LAST_QURAN_SURAH = intPreferencesKey("last_quran_surah")
        val KEY_LAST_QURAN_VERSE = intPreferencesKey("last_quran_verse")
        val KEY_LAST_GITA_CHAPTER = intPreferencesKey("last_gita_chapter")
        val KEY_LAST_GITA_VERSE = intPreferencesKey("last_gita_verse")
        val KEY_READ_QURAN_SURAHS = stringSetPreferencesKey("read_quran_surahs")
        val KEY_READ_GITA_CHAPTERS = stringSetPreferencesKey("read_gita_chapters")
    }
}
