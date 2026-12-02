package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.preferences.AppLanguage
import com.example.firebase.AuthManager
import com.example.firebase.configureAppCheck
import com.example.ui.i18n.tr
import com.example.ui.screens.AskReliefScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryTab
import com.example.ui.screens.SavedAndProfileScreen
import com.example.ui.screens.SavedTab
import com.example.ui.screens.ScriptureIntegrityDialog
import com.example.ui.screens.ScriptureLibraryScreen
import com.example.ui.screens.WisdomScreen
import com.example.ui.screens.WisdomTab
import com.example.ui.theme.ReliefTheme
import com.example.ui.viewmodel.AskReliefViewModel
import com.example.ui.viewmodel.HydratedCommonWisdomTopic
import com.example.ui.viewmodel.ReliefMainViewModel
import com.example.ui.viewmodel.ScriptureReaderViewModel

object NavRoutes {
    const val HOME = "home"
    const val ASK = "ask"
    const val LIBRARY = "library"
    const val WISDOM = "wisdom"
    const val SAVED = "saved"
}

private data class TopNavItem(
    val route: String,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before Compose UI or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val container = AppContainer(applicationContext)

        setContent {
            val mainViewModel: ReliefMainViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { ReliefMainViewModel(container) }
                }
            )
            val askViewModel: AskReliefViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { AskReliefViewModel(container) }
                }
            )
            val readerViewModel: ScriptureReaderViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { ScriptureReaderViewModel(container) }
                }
            )

            val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()

            ReliefTheme(
                themeMode = preferences.themeMode,
                fontScale = preferences.fontScale
            ) {
                ReliefAppShell(
                    mainViewModel = mainViewModel,
                    askViewModel = askViewModel,
                    readerViewModel = readerViewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}

@Composable
fun ReliefAppShell(
    mainViewModel: ReliefMainViewModel,
    askViewModel: AskReliefViewModel,
    readerViewModel: ScriptureReaderViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Silent auto sign-in check on startup; Guest access remains immediately available
    LaunchedEffect(Unit) {
        AuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {},
            onUnauthenticated = {}
        )
    }

    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: NavRoutes.HOME

    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
    val currentUser by mainViewModel.currentUser.collectAsStateWithLifecycle()
    val integrityReport by mainViewModel.integrityReport.collectAsStateWithLifecycle()
    val editions by mainViewModel.editions.collectAsStateWithLifecycle()
    val dailyWisdom by mainViewModel.dailyWisdom.collectAsStateWithLifecycle()
    val commonTopics by mainViewModel.commonWisdomTopics.collectAsStateWithLifecycle()
    val localBookmarks by mainViewModel.localBookmarks.collectAsStateWithLifecycle()
    val readingHistory by mainViewModel.readingHistory.collectAsStateWithLifecycle()
    val searchHistory by mainViewModel.searchHistory.collectAsStateWithLifecycle()
    val aiHistory by mainViewModel.aiHistory.collectAsStateWithLifecycle()
    val cloudBookmarksCount by mainViewModel.cloudBookmarksCount.collectAsStateWithLifecycle()
    val audioState by mainViewModel.audioState.collectAsStateWithLifecycle()

    val askQuery by askViewModel.queryText.collectAsStateWithLifecycle()
    val askUiState by askViewModel.uiState.collectAsStateWithLifecycle()
    val askResponses by askViewModel.sessionResponses.collectAsStateWithLifecycle()

    val surahs by readerViewModel.surahs.collectAsStateWithLifecycle()
    val selectedSurah by readerViewModel.selectedSurah.collectAsStateWithLifecycle()
    val surahVerses by readerViewModel.surahVerses.collectAsStateWithLifecycle()
    val hasMoreSurahVerses by readerViewModel.hasMoreSurahVerses.collectAsStateWithLifecycle()

    val gitaChapters by readerViewModel.gitaChapters.collectAsStateWithLifecycle()
    val selectedGitaChapter by readerViewModel.selectedGitaChapter.collectAsStateWithLifecycle()
    val gitaVerses by readerViewModel.gitaVerses.collectAsStateWithLifecycle()
    val hasMoreGitaVerses by readerViewModel.hasMoreGitaVerses.collectAsStateWithLifecycle()

    val searchResults by readerViewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by readerViewModel.isSearching.collectAsStateWithLifecycle()

    val bookmarkedKeys = remember(localBookmarks) { localBookmarks.map { it.verseKey }.toSet() }
    val lang = preferences.language

    var libraryTab by rememberSaveable { mutableStateOf(LibraryTab.QURAN) }
    var wisdomTab by rememberSaveable { mutableStateOf(WisdomTab.COMMON) }
    var savedTab by rememberSaveable { mutableStateOf(SavedTab.BOOKMARKS) }
    var selectedTopicId by rememberSaveable { mutableStateOf<Int?>(null) }
    var activeSurahNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var activeGitaChapterNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var showIntegrityDialog by remember { mutableStateOf(false) }

    val selectedTopic: HydratedCommonWisdomTopic? = remember(commonTopics, selectedTopicId) {
        selectedTopicId?.let { id -> commonTopics.firstOrNull { it.spec.id == id } }
    }

    val navItems = remember {
        listOf(
            TopNavItem(NavRoutes.HOME, "Home", "होम", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            TopNavItem(NavRoutes.ASK, "Ask RELIEF", "पूछें", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ask"),
            TopNavItem(NavRoutes.LIBRARY, "Scriptures", "ग्रंथ", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_library"),
            TopNavItem(NavRoutes.WISDOM, "Wisdom", "ज्ञान", Icons.Filled.Spa, Icons.Outlined.Spa, "nav_wisdom"),
            TopNavItem(NavRoutes.SAVED, "Saved", "सहेजे", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_saved")
        )
    }

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(NavRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = tr(item.labelEn, item.labelHi, lang)
                                    )
                                },
                                label = { Text(tr(item.labelEn, item.labelHi, lang)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = tr(item.labelEn, item.labelHi, lang)
                                    )
                                },
                                label = { Text(tr(item.labelEn, item.labelHi, lang)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(NavRoutes.HOME) {
                        HomeScreen(
                            preferences = preferences,
                            currentUser = currentUser,
                            integrityReport = integrityReport,
                            dailyWisdom = dailyWisdom,
                            bookmarksCount = localBookmarks.size,
                            onToggleLanguage = {
                                val next = if (lang == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
                                mainViewModel.setLanguage(next)
                            },
                            onOpenAskRelief = { prefillPrompt ->
                                if (!prefillPrompt.isNullOrBlank()) {
                                    askViewModel.submitQuestion(prefillPrompt, lang, currentUser != null)
                                }
                                navigateTop(NavRoutes.ASK)
                            },
                            onOpenQuran = { surahNum ->
                                libraryTab = LibraryTab.QURAN
                                if (surahNum != null) {
                                    activeSurahNumber = surahNum
                                    readerViewModel.openSurah(surahNum)
                                } else {
                                    activeSurahNumber = null
                                }
                                navigateTop(NavRoutes.LIBRARY)
                            },
                            onOpenGita = { chapterNum ->
                                libraryTab = LibraryTab.GITA
                                if (chapterNum != null) {
                                    activeGitaChapterNumber = chapterNum
                                    readerViewModel.openGitaChapter(chapterNum)
                                } else {
                                    activeGitaChapterNumber = null
                                }
                                navigateTop(NavRoutes.LIBRARY)
                            },
                            onOpenCommonWisdom = {
                                wisdomTab = WisdomTab.COMMON
                                selectedTopicId = null
                                navigateTop(NavRoutes.WISDOM)
                            },
                            onOpenDailyWisdom = {
                                wisdomTab = WisdomTab.DAILY
                                selectedTopicId = null
                                navigateTop(NavRoutes.WISDOM)
                            },
                            onOpenBookmarks = {
                                savedTab = SavedTab.BOOKMARKS
                                navigateTop(NavRoutes.SAVED)
                            },
                            onOpenLearning = {
                                savedTab = SavedTab.LEARNING
                                navigateTop(NavRoutes.SAVED)
                            },
                            onOpenIntegrityInfo = { showIntegrityDialog = true }
                        )
                    }

                    composable(NavRoutes.ASK) {
                        AskReliefScreen(
                            language = lang,
                            fontScale = preferences.fontScale,
                            queryText = askQuery,
                            uiState = askUiState,
                            sessionResponses = askResponses,
                            aiHistory = aiHistory,
                            bookmarkedKeys = bookmarkedKeys,
                            audioState = audioState,
                            onQueryChange = askViewModel::updateQuery,
                            onSendQuestion = { q ->
                                askViewModel.submitQuestion(q, lang, currentUser != null)
                            },
                            onNewSession = askViewModel::startNewSession,
                            onLoadSavedConversation = askViewModel::loadSavedConversation,
                            onToggleBookmarkQuran = mainViewModel::toggleBookmarkQuran,
                            onToggleBookmarkGita = mainViewModel::toggleBookmarkGita,
                            onToggleAudio = mainViewModel::toggleAudio
                        )
                    }

                    composable(NavRoutes.LIBRARY) {
                        ScriptureLibraryScreen(
                            activeTab = libraryTab,
                            onTabChange = { tab ->
                                libraryTab = tab
                                mainViewModel.stopAudio()
                            },
                            language = lang,
                            fontScale = preferences.fontScale,
                            integrityReport = integrityReport,
                            surahs = surahs,
                            selectedSurah = if (activeSurahNumber != null) selectedSurah else null,
                            surahVerses = surahVerses,
                            hasMoreSurahVerses = hasMoreSurahVerses,
                            gitaChapters = gitaChapters,
                            selectedGitaChapter = if (activeGitaChapterNumber != null) selectedGitaChapter else null,
                            gitaVerses = gitaVerses,
                            hasMoreGitaVerses = hasMoreGitaVerses,
                            searchResults = searchResults,
                            isSearching = isSearching,
                            searchHistory = searchHistory,
                            bookmarkedKeys = bookmarkedKeys,
                            audioState = audioState,
                            onOpenSurah = { num ->
                                activeSurahNumber = num
                                readerViewModel.openSurah(num)
                            },
                            onCloseSurah = {
                                activeSurahNumber = null
                                mainViewModel.stopAudio()
                            },
                            onLoadMoreSurahVerses = readerViewModel::loadMoreSurahVerses,
                            onJumpSurahVerse = readerViewModel::jumpToSurahVerse,
                            onOpenGitaChapter = { ch ->
                                activeGitaChapterNumber = ch
                                readerViewModel.openGitaChapter(ch)
                            },
                            onCloseGitaChapter = { activeGitaChapterNumber = null },
                            onLoadMoreGitaVerses = readerViewModel::loadMoreGitaVerses,
                            onJumpGitaVerse = readerViewModel::jumpToGitaVerse,
                            onRunSearch = readerViewModel::runSmartSearch,
                            onAdjustFontScale = mainViewModel::setFontScale,
                            onToggleBookmarkQuran = mainViewModel::toggleBookmarkQuran,
                            onToggleBookmarkGita = mainViewModel::toggleBookmarkGita,
                            onToggleAudio = mainViewModel::toggleAudio,
                            onRecordQuranRead = mainViewModel::recordQuranRead,
                            onRecordGitaRead = mainViewModel::recordGitaRead,
                            onOpenIntegrityInfo = { showIntegrityDialog = true }
                        )
                    }

                    composable(NavRoutes.WISDOM) {
                        WisdomScreen(
                            activeTab = wisdomTab,
                            onTabChange = { wisdomTab = it },
                            language = lang,
                            fontScale = preferences.fontScale,
                            dailyWisdom = dailyWisdom,
                            topics = commonTopics,
                            selectedTopic = selectedTopic,
                            bookmarkedKeys = bookmarkedKeys,
                            audioState = audioState,
                            onSelectTopic = { topic -> selectedTopicId = topic?.spec?.id },
                            onToggleBookmarkQuran = mainViewModel::toggleBookmarkQuran,
                            onToggleBookmarkGita = mainViewModel::toggleBookmarkGita,
                            onToggleAudio = mainViewModel::toggleAudio
                        )
                    }

                    composable(NavRoutes.SAVED) {
                        SavedAndProfileScreen(
                            activeTab = savedTab,
                            onTabChange = { savedTab = it },
                            preferences = preferences,
                            currentUser = currentUser,
                            cloudBookmarksCount = cloudBookmarksCount,
                            bookmarks = localBookmarks,
                            readingHistory = readingHistory,
                            searchHistory = searchHistory,
                            aiHistory = aiHistory,
                            onRemoveBookmark = mainViewModel::removeBookmark,
                            onOpenQuranSurah = { surahNum ->
                                libraryTab = LibraryTab.QURAN
                                activeSurahNumber = surahNum
                                readerViewModel.openSurah(surahNum)
                                navigateTop(NavRoutes.LIBRARY)
                            },
                            onOpenGitaChapter = { chNum ->
                                libraryTab = LibraryTab.GITA
                                activeGitaChapterNumber = chNum
                                readerViewModel.openGitaChapter(chNum)
                                navigateTop(NavRoutes.LIBRARY)
                            },
                            onReopenAiConversation = { entry ->
                                askViewModel.loadSavedConversation(entry)
                                navigateTop(NavRoutes.ASK)
                            },
                            onDeleteAiConversation = mainViewModel::deleteAiHistoryItem,
                            onClearReadingHistory = mainViewModel::clearReadingHistory,
                            onClearSearchHistory = mainViewModel::clearSearchHistory,
                            onSetLanguage = mainViewModel::setLanguage,
                            onSetThemeMode = mainViewModel::setThemeMode,
                            onSetFontScale = mainViewModel::setFontScale
                        )
                    }
                }
            }
        }
    }

    if (showIntegrityDialog) {
        ScriptureIntegrityDialog(
            report = integrityReport,
            editions = editions,
            language = lang,
            onDismiss = { showIntegrityDialog = false }
        )
    }
}
