package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.ai.GuidanceResponse
import com.example.audio.AudioPlaybackState
import com.example.data.local.EditionMetadataEntity
import com.example.data.local.GitaChapterEntity
import com.example.data.local.GitaVerseEntity
import com.example.data.local.LocalAiHistoryEntity
import com.example.data.local.LocalBookmarkEntity
import com.example.data.local.LocalReadingHistoryEntity
import com.example.data.local.LocalSearchHistoryEntity
import com.example.data.local.QuranSurahEntity
import com.example.data.local.QuranVerseEntity
import com.example.data.local.ScriptureIntegrityReport
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.repository.ScriptureFilter
import com.example.data.repository.SearchLanguageFilter
import com.example.data.repository.SearchResultsBundle
import com.example.data.repository.VerifiedGitaVerse
import com.example.data.repository.VerifiedQuranVerse
import com.example.data.wisdom.CommonWisdomCatalog
import com.example.data.wisdom.CommonWisdomTopicSpec
import com.example.data.wisdom.DailyWisdomCatalog
import com.example.data.wisdom.DailyWisdomSpec
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.awaitClose
import org.json.JSONArray
import java.time.LocalDate

data class HydratedDailyWisdom(
    val spec: DailyWisdomSpec,
    val quranVerse: VerifiedQuranVerse?,
    val gitaVerse: VerifiedGitaVerse?
)

data class HydratedCommonWisdomTopic(
    val spec: CommonWisdomTopicSpec,
    val quranVerses: List<VerifiedQuranVerse>,
    val gitaVerses: List<VerifiedGitaVerse>
)

sealed interface AskUiState {
    data object Idle : AskUiState
    data object Loading : AskUiState
    data class Success(val response: GuidanceResponse) : AskUiState
    data class Error(val message: String) : AskUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ReliefMainViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val auth = Firebase.auth
    private val quranDao = container.database.quranDao()
    private val gitaDao = container.database.gitaDao()
    private val userDataDao = container.database.localUserDataDao()
    private val editionDao = container.database.editionMetadataDao()

    val currentUser: StateFlow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), auth.currentUser)

    val preferences: StateFlow<UserPreferences> = container.preferences.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val integrityReport: StateFlow<ScriptureIntegrityReport> = container.seeder.integrityReport

    val editions: StateFlow<List<EditionMetadataEntity>> = editionDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val localBookmarks: StateFlow<List<LocalBookmarkEntity>> = userDataDao.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingHistory: StateFlow<List<LocalReadingHistoryEntity>> = userDataDao.observeReadingHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<LocalSearchHistoryEntity>> = userDataDao.observeSearchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiHistory: StateFlow<List<LocalAiHistoryEntity>> = userDataDao.observeAiHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cloud bookmarks synced ONLY when authenticated with non-blank UID
    val cloudSyncError = MutableStateFlow<String?>(null)

    val cloudBookmarksCount: StateFlow<Int> = currentUser
        .flatMapLatest { user ->
            val uid = user?.uid?.takeIf { it.isNotBlank() }
            if (uid == null) {
                flowOf(0)
            } else {
                container.cloudSync.observeBookmarks(uid)
                    .map { it.size }
                    .catch { e ->
                        if (e is CancellationException) throw e
                        Log.w(TAG, "Cloud bookmark stream notice: ${e.message}")
                        emit(0)
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val audioState: StateFlow<AudioPlaybackState> = container.audioPlayer.state

    private val _dailyWisdom = MutableStateFlow<HydratedDailyWisdom?>(null)
    val dailyWisdom: StateFlow<HydratedDailyWisdom?> = _dailyWisdom.asStateFlow()

    private val _commonWisdomTopics = MutableStateFlow<List<HydratedCommonWisdomTopic>>(emptyList())
    val commonWisdomTopics: StateFlow<List<HydratedCommonWisdomTopic>> = _commonWisdomTopics.asStateFlow()

    init {
        viewModelScope.launch {
            val report = container.seeder.ensureSeededAndValidated()
            if (report.isAllComplete || report.quranVersesCount > 0 || report.gitaVersesCount > 0) {
                loadDailyWisdom()
                loadCommonWisdom()
            }
        }
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) {
                    syncProfileToCloud(user)
                }
            }
        }
    }

    private suspend fun loadDailyWisdom() {
        val spec = DailyWisdomCatalog.specForDate(LocalDate.now())
        val q = container.retriever.hydrateQuranVerses(listOf(spec.quranId)).firstOrNull()
        val g = container.retriever.hydrateGitaVerses(listOf(spec.gitaId)).firstOrNull()
        _dailyWisdom.value = HydratedDailyWisdom(spec, q, g)
    }

    private suspend fun loadCommonWisdom() {
        val hydrated = CommonWisdomCatalog.topics.map { topic ->
            HydratedCommonWisdomTopic(
                spec = topic,
                quranVerses = container.retriever.hydrateQuranVerses(topic.quranIds),
                gitaVerses = container.retriever.hydrateGitaVerses(topic.gitaIds)
            )
        }
        _commonWisdomTopics.value = hydrated
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            container.preferences.setLanguage(language)
            currentUser.value?.let { syncProfileToCloud(it) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            container.preferences.setThemeMode(mode)
            currentUser.value?.let { syncProfileToCloud(it) }
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            container.preferences.setFontScale(scale)
            currentUser.value?.let { syncProfileToCloud(it) }
        }
    }

    fun toggleBookmarkQuran(item: VerifiedQuranVerse) {
        viewModelScope.launch {
            val existing = localBookmarks.value.any { it.verseKey == item.verse.id }
            if (existing) {
                userDataDao.deleteBookmark(item.verse.id)
                if (currentUser.value != null) {
                    container.cloudSync.deleteBookmark(item.verse.id)
                }
            } else {
                userDataDao.upsertBookmark(
                    LocalBookmarkEntity(
                        verseKey = item.verse.id,
                        scriptureType = "QURAN",
                        referenceTitle = item.referenceEn,
                        originalText = item.verse.arabicText,
                        transliteration = item.verse.transliteration,
                        englishText = item.verse.englishText,
                        hindiText = item.verse.hindiText
                    )
                )
                if (currentUser.value != null) {
                    container.cloudSync.saveBookmark(
                        verseKey = item.verse.id,
                        scriptureType = "QURAN",
                        referenceTitle = item.referenceEn,
                        originalText = item.verse.arabicText,
                        transliteration = item.verse.transliteration,
                        englishText = item.verse.englishText,
                        hindiText = item.verse.hindiText
                    )
                }
            }
        }
    }

    fun toggleBookmarkGita(item: VerifiedGitaVerse) {
        viewModelScope.launch {
            val existing = localBookmarks.value.any { it.verseKey == item.verse.id }
            if (existing) {
                userDataDao.deleteBookmark(item.verse.id)
                if (currentUser.value != null) {
                    container.cloudSync.deleteBookmark(item.verse.id)
                }
            } else {
                userDataDao.upsertBookmark(
                    LocalBookmarkEntity(
                        verseKey = item.verse.id,
                        scriptureType = "GITA",
                        referenceTitle = item.referenceEn,
                        originalText = item.verse.sanskritText,
                        transliteration = item.verse.transliteration,
                        englishText = item.verse.englishText,
                        hindiText = item.verse.hindiText
                    )
                )
                if (currentUser.value != null) {
                    container.cloudSync.saveBookmark(
                        verseKey = item.verse.id,
                        scriptureType = "GITA",
                        referenceTitle = item.referenceEn,
                        originalText = item.verse.sanskritText,
                        transliteration = item.verse.transliteration,
                        englishText = item.verse.englishText,
                        hindiText = item.verse.hindiText
                    )
                }
            }
        }
    }

    fun removeBookmark(verseKey: String) {
        viewModelScope.launch {
            userDataDao.deleteBookmark(verseKey)
            if (currentUser.value != null) {
                container.cloudSync.deleteBookmark(verseKey)
            }
        }
    }

    fun recordQuranRead(surahNumber: Int, verseNumber: Int, title: String) {
        viewModelScope.launch {
            container.preferences.updateQuranProgress(surahNumber, verseNumber)
            userDataDao.insertReadingHistory(
                LocalReadingHistoryEntity(
                    scriptureType = "QURAN",
                    chapterOrSurah = surahNumber,
                    verseNumber = verseNumber,
                    title = title
                )
            )
            if (currentUser.value != null) {
                container.cloudSync.recordReadingHistory("QURAN", surahNumber, verseNumber, title)
                currentUser.value?.let { syncProfileToCloud(it) }
            }
        }
    }

    fun recordGitaRead(chapterNumber: Int, verseNumber: Int, title: String) {
        viewModelScope.launch {
            container.preferences.updateGitaProgress(chapterNumber, verseNumber)
            userDataDao.insertReadingHistory(
                LocalReadingHistoryEntity(
                    scriptureType = "GITA",
                    chapterOrSurah = chapterNumber,
                    verseNumber = verseNumber,
                    title = title
                )
            )
            if (currentUser.value != null) {
                container.cloudSync.recordReadingHistory("GITA", chapterNumber, verseNumber, title)
                currentUser.value?.let { syncProfileToCloud(it) }
            }
        }
    }

    fun toggleAudio(verse: VerifiedQuranVerse) {
        container.audioPlayer.togglePlay(verse.verse.id, verse.audioUrl)
    }

    fun stopAudio() {
        container.audioPlayer.stop()
    }

    fun clearReadingHistory() {
        viewModelScope.launch { userDataDao.clearReadingHistory() }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { userDataDao.clearSearchHistory() }
    }

    fun deleteAiHistoryItem(id: String) {
        viewModelScope.launch { userDataDao.deleteAiHistory(id) }
    }

    private suspend fun syncProfileToCloud(user: FirebaseUser) {
        val prefs = preferences.value
        val result = container.cloudSync.upsertUserProfile(
            displayName = user.displayName,
            email = user.email,
            preferredLanguage = prefs.language.code,
            fontScale = prefs.fontScale,
            themeMode = prefs.themeMode.key,
            lastQuranSurah = prefs.lastQuranSurah,
            lastQuranVerse = prefs.lastQuranVerse,
            lastGitaChapter = prefs.lastGitaChapter,
            lastGitaVerse = prefs.lastGitaVerse
        )
        cloudSyncError.value = result.exceptionOrNull()?.localizedMessage
    }

    override fun onCleared() {
        super.onCleared()
        container.audioPlayer.stop()
    }

    private companion object {
        const val TAG = "ReliefMainVM"
    }
}

class AskReliefViewModel(
    private val container: AppContainer
) : ViewModel() {
    private val _uiState = MutableStateFlow<AskUiState>(AskUiState.Idle)
    val uiState: StateFlow<AskUiState> = _uiState.asStateFlow()

    private val _sessionResponses = MutableStateFlow<List<GuidanceResponse>>(emptyList())
    val sessionResponses: StateFlow<List<GuidanceResponse>> = _sessionResponses.asStateFlow()

    private val _queryText = MutableStateFlow("")
    val queryText: StateFlow<String> = _queryText.asStateFlow()

    private var activeJob: Job? = null

    fun updateQuery(text: String) {
        _queryText.value = text
    }

    fun submitQuestion(question: String, language: AppLanguage, isSignedIn: Boolean) {
        val cleaned = question.trim()
        if (cleaned.isBlank()) return
        activeJob?.cancel()
        _queryText.value = ""

        activeJob = viewModelScope.launch {
            _uiState.value = AskUiState.Loading
            try {
                val contextPairs = _sessionResponses.value.map { it.question to it.understanding }
                val result = container.aiRepository.askGuidance(
                    question = cleaned,
                    language = language,
                    conversationContext = contextPairs
                )
                _sessionResponses.value = _sessionResponses.value + result
                _uiState.value = AskUiState.Success(result)

                // Persist locally and optionally to Cloud Firestore
                val qIdsCsv = result.quranVerses.joinToString(",") { it.verse.id }
                val gIdsCsv = result.gitaVerses.joinToString(",") { it.verse.id }
                val actionsJson = JSONArray(result.practicalActions).toString()

                container.database.localUserDataDao().upsertAiHistory(
                    LocalAiHistoryEntity(
                        id = result.id,
                        question = result.question,
                        understanding = result.understanding,
                        quranPerspectiveSummary = result.quranSummary,
                        quranVerseIdsCsv = qIdsCsv,
                        gitaPerspectiveSummary = result.gitaSummary,
                        gitaVerseIdsCsv = gIdsCsv,
                        commonWisdom = result.commonWisdom,
                        practicalActionsJson = actionsJson,
                        reflectionQuestion = result.reflectionQuestion,
                        safetyNotice = result.safetyNotice.orEmpty(),
                        createdAtMillis = result.createdAtMillis
                    )
                )

                if (isSignedIn) {
                    container.cloudSync.saveAiConversation(
                        conversationId = result.id,
                        question = result.question,
                        understanding = result.understanding,
                        quranPerspectiveSummary = result.quranSummary,
                        quranVerseIdsCsv = qIdsCsv,
                        gitaPerspectiveSummary = result.gitaSummary,
                        gitaVerseIdsCsv = gIdsCsv,
                        commonWisdom = result.commonWisdom,
                        practicalActionsJson = actionsJson,
                        reflectionQuestion = result.reflectionQuestion,
                        safetyNotice = result.safetyNotice.orEmpty()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Ask RELIEF error", e)
                _uiState.value = AskUiState.Error(
                    e.localizedMessage ?: "Unable to retrieve guidance right now."
                )
            }
        }
    }

    fun loadSavedConversation(entry: LocalAiHistoryEntity) {
        viewModelScope.launch {
            val qIds = entry.quranVerseIdsCsv.split(",").filter { it.isNotBlank() }
            val gIds = entry.gitaVerseIdsCsv.split(",").filter { it.isNotBlank() }
            val qVerses = container.retriever.hydrateQuranVerses(qIds)
            val gVerses = container.retriever.hydrateGitaVerses(gIds)
            val actions = try {
                val arr = JSONArray(entry.practicalActionsJson)
                (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
            } catch (_: Exception) {
                emptyList()
            }
            val restored = GuidanceResponse(
                id = entry.id,
                question = entry.question,
                understanding = entry.understanding,
                quranSummary = entry.quranPerspectiveSummary,
                quranVerses = qVerses,
                gitaSummary = entry.gitaPerspectiveSummary,
                gitaVerses = gVerses,
                commonWisdom = entry.commonWisdom,
                philosophicalDifferences = "",
                practicalActions = actions,
                reflectionQuestion = entry.reflectionQuestion,
                safetyNotice = entry.safetyNotice.takeIf { it.isNotBlank() },
                createdAtMillis = entry.createdAtMillis
            )
            _sessionResponses.value = listOf(restored)
            _uiState.value = AskUiState.Success(restored)
        }
    }

    fun startNewSession() {
        _sessionResponses.value = emptyList()
        _uiState.value = AskUiState.Idle
    }

    private companion object {
        const val TAG = "AskReliefVM"
    }
}

class ScriptureReaderViewModel(
    private val container: AppContainer
) : ViewModel() {
    private val quranDao = container.database.quranDao()
    private val gitaDao = container.database.gitaDao()

    val surahs: StateFlow<List<QuranSurahEntity>> = quranDao.observeAllSurahs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gitaChapters: StateFlow<List<GitaChapterEntity>> = gitaDao.observeAllChapters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSurah = MutableStateFlow<QuranSurahEntity?>(null)
    val selectedSurah: StateFlow<QuranSurahEntity?> = _selectedSurah.asStateFlow()

    private val _surahVerses = MutableStateFlow<List<QuranVerseEntity>>(emptyList())
    val surahVerses: StateFlow<List<QuranVerseEntity>> = _surahVerses.asStateFlow()

    private val _hasMoreSurahVerses = MutableStateFlow(false)
    val hasMoreSurahVerses: StateFlow<Boolean> = _hasMoreSurahVerses.asStateFlow()

    private val _selectedGitaChapter = MutableStateFlow<GitaChapterEntity?>(null)
    val selectedGitaChapter: StateFlow<GitaChapterEntity?> = _selectedGitaChapter.asStateFlow()

    private val _gitaVerses = MutableStateFlow<List<GitaVerseEntity>>(emptyList())
    val gitaVerses: StateFlow<List<GitaVerseEntity>> = _gitaVerses.asStateFlow()

    private val _hasMoreGitaVerses = MutableStateFlow(false)
    val hasMoreGitaVerses: StateFlow<Boolean> = _hasMoreGitaVerses.asStateFlow()

    private val _searchResults = MutableStateFlow<SearchResultsBundle?>(null)
    val searchResults: StateFlow<SearchResultsBundle?> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    fun openSurah(surahNumber: Int) {
        viewModelScope.launch {
            val surah = quranDao.getSurah(surahNumber) ?: return@launch
            _selectedSurah.value = surah
            val page = quranDao.getVersesBySurahPaged(surahNumber, PAGE_SIZE, 0)
            _surahVerses.value = page
            _hasMoreSurahVerses.value = page.size < surah.ayahCount
        }
    }

    fun loadMoreSurahVerses() {
        val surah = _selectedSurah.value ?: return
        val current = _surahVerses.value
        if (current.size >= surah.ayahCount) {
            _hasMoreSurahVerses.value = false
            return
        }
        viewModelScope.launch {
            val next = quranDao.getVersesBySurahPaged(surah.number, PAGE_SIZE, current.size)
            val combined = current + next
            _surahVerses.value = combined
            _hasMoreSurahVerses.value = combined.size < surah.ayahCount
        }
    }

    fun jumpToSurahVerse(surahNumber: Int, verseNumber: Int) {
        viewModelScope.launch {
            val surah = quranDao.getSurah(surahNumber) ?: return@launch
            _selectedSurah.value = surah
            val targetLimit = ((verseNumber / PAGE_SIZE) + 1) * PAGE_SIZE
            val loaded = quranDao.getVersesBySurahPaged(surahNumber, targetLimit.coerceAtLeast(PAGE_SIZE), 0)
            _surahVerses.value = loaded
            _hasMoreSurahVerses.value = loaded.size < surah.ayahCount
        }
    }

    fun openGitaChapter(chapterNumber: Int) {
        viewModelScope.launch {
            val chapter = gitaDao.getChapter(chapterNumber) ?: return@launch
            _selectedGitaChapter.value = chapter
            val page = gitaDao.getVersesByChapterPaged(chapterNumber, PAGE_SIZE, 0)
            _gitaVerses.value = page
            _hasMoreGitaVerses.value = page.size < chapter.versesCount
        }
    }

    fun loadMoreGitaVerses() {
        val chapter = _selectedGitaChapter.value ?: return
        val current = _gitaVerses.value
        if (current.size >= chapter.versesCount) {
            _hasMoreGitaVerses.value = false
            return
        }
        viewModelScope.launch {
            val next = gitaDao.getVersesByChapterPaged(chapter.number, PAGE_SIZE, current.size)
            val combined = current + next
            _gitaVerses.value = combined
            _hasMoreGitaVerses.value = combined.size < chapter.versesCount
        }
    }

    fun jumpToGitaVerse(chapterNumber: Int, verseNumber: Int) {
        viewModelScope.launch {
            val chapter = gitaDao.getChapter(chapterNumber) ?: return@launch
            _selectedGitaChapter.value = chapter
            val targetLimit = ((verseNumber / PAGE_SIZE) + 1) * PAGE_SIZE
            val loaded = gitaDao.getVersesByChapterPaged(chapterNumber, targetLimit.coerceAtLeast(PAGE_SIZE), 0)
            _gitaVerses.value = loaded
            _hasMoreGitaVerses.value = loaded.size < chapter.versesCount
        }
    }

    fun runSmartSearch(
        query: String,
        scriptureFilter: ScriptureFilter,
        languageFilter: SearchLanguageFilter
    ) {
        val cleaned = query.trim()
        if (cleaned.isBlank()) {
            _searchResults.value = null
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            try {
                container.database.localUserDataDao().upsertSearchQuery(
                    LocalSearchHistoryEntity(query = cleaned)
                )
                _searchResults.value = container.retriever.smartSearch(
                    rawQuery = cleaned,
                    scriptureFilter = scriptureFilter,
                    languageFilter = languageFilter
                )
            } finally {
                _isSearching.value = false
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 30
    }
}
