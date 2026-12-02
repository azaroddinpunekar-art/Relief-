package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.local.GitaChapterEntity
import com.example.data.local.GitaVerseEntity
import com.example.data.local.LocalSearchHistoryEntity
import com.example.data.local.QuranSurahEntity
import com.example.data.local.QuranVerseEntity
import com.example.data.local.ScriptureIntegrityReport
import com.example.data.preferences.AppLanguage
import com.example.data.repository.ScriptureFilter
import com.example.data.repository.SearchLanguageFilter
import com.example.data.repository.SearchResultsBundle
import com.example.data.repository.VerifiedGitaVerse
import com.example.data.repository.VerifiedQuranVerse
import com.example.ui.components.GitaVerseCard
import com.example.ui.components.QuranVerseCard
import com.example.ui.components.ScriptureIntegrityBanner
import com.example.ui.components.sharePlainText
import com.example.ui.i18n.tr
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.LocalReliefColors

enum class LibraryTab { QURAN, GITA, SEARCH }

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScriptureLibraryScreen(
    activeTab: LibraryTab,
    onTabChange: (LibraryTab) -> Unit,
    language: AppLanguage,
    fontScale: Float,
    integrityReport: ScriptureIntegrityReport,
    surahs: List<QuranSurahEntity>,
    selectedSurah: QuranSurahEntity?,
    surahVerses: List<QuranVerseEntity>,
    hasMoreSurahVerses: Boolean,
    gitaChapters: List<GitaChapterEntity>,
    selectedGitaChapter: GitaChapterEntity?,
    gitaVerses: List<GitaVerseEntity>,
    hasMoreGitaVerses: Boolean,
    searchResults: SearchResultsBundle?,
    isSearching: Boolean,
    searchHistory: List<LocalSearchHistoryEntity>,
    bookmarkedKeys: Set<String>,
    audioState: AudioPlaybackState,
    onOpenSurah: (Int) -> Unit,
    onCloseSurah: () -> Unit,
    onLoadMoreSurahVerses: () -> Unit,
    onJumpSurahVerse: (Int, Int) -> Unit,
    onOpenGitaChapter: (Int) -> Unit,
    onCloseGitaChapter: () -> Unit,
    onLoadMoreGitaVerses: () -> Unit,
    onJumpGitaVerse: (Int, Int) -> Unit,
    onRunSearch: (String, ScriptureFilter, SearchLanguageFilter) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onToggleBookmarkQuran: (VerifiedQuranVerse) -> Unit,
    onToggleBookmarkGita: (VerifiedGitaVerse) -> Unit,
    onToggleAudio: (VerifiedQuranVerse) -> Unit,
    onRecordQuranRead: (Int, Int, String) -> Unit,
    onRecordGitaRead: (Int, Int, String) -> Unit,
    onOpenIntegrityInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reliefColors = LocalReliefColors.current

    // If reading a Surah, render Quran Surah Reader with BackHandler
    if (activeTab == LibraryTab.QURAN && selectedSurah != null) {
        BackHandler { onCloseSurah() }
        var jumpVerseInput by remember { mutableStateOf("") }
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                Surface(tonalElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onCloseSurah, modifier = Modifier.testTag("quran_reader_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Back", "वापस", language))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedSurah.number}. ${selectedSurah.englishName} (${selectedSurah.arabicName})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${selectedSurah.englishNameTranslation} • ${selectedSurah.ayahCount} ${tr("Verses", "आयतें", language)} • ${selectedSurah.revelationType}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onAdjustFontScale((fontScale - 0.1f).coerceAtLeast(0.85f)) }) {
                            Text("A-", style = MaterialTheme.typography.labelLarge)
                        }
                        IconButton(onClick = { onAdjustFontScale((fontScale + 0.1f).coerceAtMost(1.45f)) }) {
                            Text("A+", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Jump to verse bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = jumpVerseInput,
                        onValueChange = { s -> jumpVerseInput = s.filter { it.isDigit() } },
                        placeholder = { Text(tr("Verse # (1-${selectedSurah.ayahCount})", "आयत नं. (1-${selectedSurah.ayahCount})", language)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val v = jumpVerseInput.toIntOrNull()?.coerceIn(1, selectedSurah.ayahCount)
                            if (v != null) {
                                onJumpSurahVerse(selectedSurah.number, v)
                                onRecordQuranRead(selectedSurah.number, v, "${selectedSurah.englishName} ${selectedSurah.number}:$v")
                            }
                        }
                    ) {
                        Text(tr("Go", "जाएं", language))
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(surahVerses, key = { it.id }) { verse ->
                        val verified = VerifiedQuranVerse(verse, selectedSurah)
                        QuranVerseCard(
                            item = verified,
                            language = language,
                            fontScale = fontScale,
                            isBookmarked = verse.id in bookmarkedKeys,
                            audioState = audioState,
                            onToggleBookmark = {
                                onToggleBookmarkQuran(verified)
                                onRecordQuranRead(selectedSurah.number, verse.verseNumber, "${selectedSurah.englishName} ${selectedSurah.number}:${verse.verseNumber}")
                            },
                            onToggleAudio = {
                                onToggleAudio(verified)
                                onRecordQuranRead(selectedSurah.number, verse.verseNumber, "${selectedSurah.englishName} ${selectedSurah.number}:${verse.verseNumber}")
                            },
                            onShare = {
                                sharePlainText(
                                    context,
                                    verified.referenceEn,
                                    "${verified.referenceEn}\n${verse.arabicText}\n${verse.transliteration}\n${verse.englishText}\n${verse.hindiText}"
                                )
                            }
                        )
                    }

                    if (hasMoreSurahVerses) {
                        item {
                            OutlinedButton(
                                onClick = onLoadMoreSurahVerses,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("quran_load_more_verses")
                            ) {
                                Text(
                                    tr(
                                        "Load next verses (${surahVerses.size}/${selectedSurah.ayahCount} shown)",
                                        "अगली आयतें लोड करें (${surahVerses.size}/${selectedSurah.ayahCount})",
                                        language
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // If reading a Gita Chapter, render Gita Reader with BackHandler
    if (activeTab == LibraryTab.GITA && selectedGitaChapter != null) {
        BackHandler { onCloseGitaChapter() }
        var jumpVerseInput by remember { mutableStateOf("") }
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                Surface(tonalElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onCloseGitaChapter, modifier = Modifier.testTag("gita_reader_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Back", "वापस", language))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    "Ch ${selectedGitaChapter.number}: ${selectedGitaChapter.englishName}",
                                    "अध्याय ${selectedGitaChapter.number}: ${selectedGitaChapter.hindiName}",
                                    language
                                ),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${selectedGitaChapter.sanskritName} • ${selectedGitaChapter.versesCount} ${tr("Verses", "श्लोक", language)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onAdjustFontScale((fontScale - 0.1f).coerceAtLeast(0.85f)) }) {
                            Text("A-", style = MaterialTheme.typography.labelLarge)
                        }
                        IconButton(onClick = { onAdjustFontScale((fontScale + 0.1f).coerceAtMost(1.45f)) }) {
                            Text("A+", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = jumpVerseInput,
                        onValueChange = { s -> jumpVerseInput = s.filter { it.isDigit() } },
                        placeholder = { Text(tr("Verse # (1-${selectedGitaChapter.versesCount})", "श्लोक नं. (1-${selectedGitaChapter.versesCount})", language)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val v = jumpVerseInput.toIntOrNull()?.coerceIn(1, selectedGitaChapter.versesCount)
                            if (v != null) {
                                onJumpGitaVerse(selectedGitaChapter.number, v)
                                onRecordGitaRead(selectedGitaChapter.number, v, "Bhagavad Gita ${selectedGitaChapter.number}:$v")
                            }
                        }
                    ) {
                        Text(tr("Go", "जाएं", language))
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = reliefColors.gitaContainer.copy(alpha = 0.55f)),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = tr("Chapter Overview", "अध्याय सारांश", language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = reliefColors.gitaAccent
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (language == AppLanguage.HINDI) selectedGitaChapter.summaryHi else selectedGitaChapter.summaryEn,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    items(gitaVerses, key = { it.id }) { verse ->
                        val verified = VerifiedGitaVerse(verse, selectedGitaChapter)
                        GitaVerseCard(
                            item = verified,
                            language = language,
                            fontScale = fontScale,
                            isBookmarked = verse.id in bookmarkedKeys,
                            onToggleBookmark = {
                                onToggleBookmarkGita(verified)
                                onRecordGitaRead(selectedGitaChapter.number, verse.verseNumber, "Bhagavad Gita ${selectedGitaChapter.number}:${verse.verseNumber}")
                            },
                            onShare = {
                                sharePlainText(
                                    context,
                                    verified.referenceEn,
                                    "${verified.referenceEn}\n${verse.sanskritText}\n${verse.transliteration}\n${verse.englishText}\n${verse.hindiText}"
                                )
                            }
                        )
                    }

                    if (hasMoreGitaVerses) {
                        item {
                            OutlinedButton(
                                onClick = onLoadMoreGitaVerses,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("gita_load_more_verses")
                            ) {
                                Text(
                                    tr(
                                        "Load next verses (${gitaVerses.size}/${selectedGitaChapter.versesCount} shown)",
                                        "अगले श्लोक लोड करें (${gitaVerses.size}/${selectedGitaChapter.versesCount})",
                                        language
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // Main Scriptures & Search Tabs
    var surahFilter by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var scriptureFilter by remember { mutableStateOf(ScriptureFilter.BOTH) }
    var searchLanguageFilter by remember { mutableStateOf(SearchLanguageFilter.ALL) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("Sacred Libraries", "पवित्र धर्मग्रंथ", language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = onOpenIntegrityInfo,
                    modifier = Modifier.testTag("library_integrity_button")
                ) {
                    Icon(
                        Icons.Outlined.Verified,
                        contentDescription = tr("Dataset integrity & editions", "सत्यापन एवं अनुवाद विवरण", language),
                        tint = reliefColors.goldAccent
                    )
                }
            }

            PrimaryTabRow(selectedTabIndex = activeTab.ordinal) {
                Tab(
                    selected = activeTab == LibraryTab.QURAN,
                    onClick = { onTabChange(LibraryTab.QURAN) },
                    text = { Text(tr("Quran (114)", "क़ुरआन (114)", language)) },
                    modifier = Modifier.testTag("tab_quran")
                )
                Tab(
                    selected = activeTab == LibraryTab.GITA,
                    onClick = { onTabChange(LibraryTab.GITA) },
                    text = { Text(tr("Gita (18)", "गीता (18)", language)) },
                    modifier = Modifier.testTag("tab_gita")
                )
                Tab(
                    selected = activeTab == LibraryTab.SEARCH,
                    onClick = { onTabChange(LibraryTab.SEARCH) },
                    text = { Text(tr("Smart Search", "खोजें", language)) },
                    modifier = Modifier.testTag("tab_search")
                )
            }

            when (activeTab) {
                LibraryTab.QURAN -> {
                    val filteredSurahs = remember(surahs, surahFilter) {
                        val f = surahFilter.trim()
                        if (f.isBlank()) surahs
                        else surahs.filter {
                            it.englishName.contains(f, ignoreCase = true) ||
                                it.englishNameTranslation.contains(f, ignoreCase = true) ||
                                it.number.toString() == f
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            ScriptureIntegrityBanner(
                                report = integrityReport,
                                language = language,
                                onInspectClick = onOpenIntegrityInfo
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = surahFilter,
                                onValueChange = { surahFilter = it },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                placeholder = { Text(tr("Find Surah by name or number (1-114)", "सूरा का नाम या नंबर खोजें (1-114)", language)) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quran_surah_filter_input")
                            )
                        }
                        items(filteredSurahs, key = { it.number }) { surah ->
                            Card(
                                onClick = {
                                    onOpenSurah(surah.number)
                                    onRecordQuranRead(surah.number, 1, "${surah.englishName} ${surah.number}:1")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("surah_item_${surah.number}"),
                                colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = reliefColors.quranContainer,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = surah.number.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = reliefColors.quranAccent,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(surah.englishName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${surah.englishNameTranslation} • ${surah.ayahCount} ${tr("Verses", "आयतें", language)} • ${surah.revelationType}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = surah.arabicName,
                                        fontFamily = ArabicFontFamily,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = reliefColors.quranAccent
                                    )
                                }
                            }
                        }
                    }
                }

                LibraryTab.GITA -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            ScriptureIntegrityBanner(
                                report = integrityReport,
                                language = language,
                                onInspectClick = onOpenIntegrityInfo
                            )
                        }
                        items(gitaChapters, key = { it.number }) { ch ->
                            Card(
                                onClick = {
                                    onOpenGitaChapter(ch.number)
                                    onRecordGitaRead(ch.number, 1, "Bhagavad Gita ${ch.number}:1")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gita_chapter_item_${ch.number}"),
                                colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = reliefColors.gitaContainer,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = ch.number.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = reliefColors.gitaAccent,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (language == AppLanguage.HINDI) ch.hindiName else ch.englishName,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = ch.sanskritName,
                                            fontFamily = DevanagariFontFamily,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = reliefColors.gitaAccent
                                        )
                                        Text(
                                            text = "${ch.versesCount} ${tr("Verses", "श्लोक", language)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                LibraryTab.SEARCH -> {
                    val sampleSearchChips = if (language == AppLanguage.HINDI) {
                        listOf("धैर्य", "माता-पिता", "असफलता", "दान", "न्याय", "2:286")
                    } else {
                        listOf("patience", "parents", "failure", "greed", "charity", "injustice", "2:286")
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = {
                                        Text(
                                            tr(
                                                "Search verses or ask by topic (e.g. patience, 2:286)...",
                                                "विषय या आयत/श्लोक खोजें (जैसे धैर्य, 2:286)...",
                                                language
                                            )
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("smart_search_input")
                                )
                                Button(
                                    onClick = { onRunSearch(searchQuery, scriptureFilter, searchLanguageFilter) },
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("smart_search_button")
                                ) {
                                    Icon(Icons.Filled.Search, contentDescription = tr("Search", "खोजें", language))
                                }
                            }
                        }

                        // Scripture Filters
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    ScriptureFilter.BOTH to tr("Both", "दोनों", language),
                                    ScriptureFilter.QURAN to tr("Quran", "क़ुरआन", language),
                                    ScriptureFilter.GITA to tr("Bhagavad Gita", "भगवद्गीता", language)
                                ).forEach { (filter, label) ->
                                    FilterChip(
                                        selected = scriptureFilter == filter,
                                        onClick = {
                                            scriptureFilter = filter
                                            if (searchQuery.isNotBlank()) {
                                                onRunSearch(searchQuery, filter, searchLanguageFilter)
                                            }
                                        },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        // Language Filters
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    SearchLanguageFilter.ALL to tr("All Languages", "सभी भाषाएँ", language),
                                    SearchLanguageFilter.ENGLISH to tr("English", "अंग्रेज़ी", language),
                                    SearchLanguageFilter.HINDI to tr("Hindi", "हिन्दी", language),
                                    SearchLanguageFilter.ORIGINAL to tr("Arabic/Sanskrit", "मूल भाषा", language)
                                ).forEach { (lFilter, label) ->
                                    FilterChip(
                                        selected = searchLanguageFilter == lFilter,
                                        onClick = {
                                            searchLanguageFilter = lFilter
                                            if (searchQuery.isNotBlank()) {
                                                onRunSearch(searchQuery, scriptureFilter, lFilter)
                                            }
                                        },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        if (searchResults == null && !isSearching) {
                            item {
                                Text(
                                    text = tr("Try searching:", "इन्हें खोजकर देखें:", language),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    sampleSearchChips.forEach { chip ->
                                        AssistChip(
                                            onClick = {
                                                searchQuery = chip
                                                onRunSearch(chip, scriptureFilter, searchLanguageFilter)
                                            },
                                            label = { Text(chip) }
                                        )
                                    }
                                }
                            }

                            if (searchHistory.isNotEmpty()) {
                                item {
                                    Text(
                                        text = tr("Recent Searches", "हाल की खोजें", language),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        searchHistory.take(8).forEach { h ->
                                            AssistChip(
                                                onClick = {
                                                    searchQuery = h.query
                                                    onRunSearch(h.query, scriptureFilter, searchLanguageFilter)
                                                },
                                                label = { Text(h.query) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (isSearching) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        if (searchResults != null && !isSearching) {
                            val totalCount = searchResults.quranResults.size + searchResults.gitaResults.size
                            item {
                                Text(
                                    text = tr(
                                        "Found $totalCount verified verses (${searchResults.quranResults.size} Quran, ${searchResults.gitaResults.size} Gita)",
                                        "$totalCount सत्यापित वचन मिले (${searchResults.quranResults.size} क़ुरआन, ${searchResults.gitaResults.size} गीता)",
                                        language
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            items(searchResults.quranResults, key = { it.verse.id }) { qItem ->
                                QuranVerseCard(
                                    item = qItem,
                                    language = language,
                                    fontScale = fontScale,
                                    isBookmarked = qItem.verse.id in bookmarkedKeys,
                                    audioState = audioState,
                                    onToggleBookmark = { onToggleBookmarkQuran(qItem) },
                                    onToggleAudio = { onToggleAudio(qItem) },
                                    onShare = {
                                        sharePlainText(
                                            context,
                                            qItem.referenceEn,
                                            "${qItem.referenceEn}\n${qItem.verse.arabicText}\n${qItem.verse.transliteration}\n${qItem.verse.englishText}\n${qItem.verse.hindiText}"
                                        )
                                    }
                                )
                            }

                            items(searchResults.gitaResults, key = { it.verse.id }) { gItem ->
                                GitaVerseCard(
                                    item = gItem,
                                    language = language,
                                    fontScale = fontScale,
                                    isBookmarked = gItem.verse.id in bookmarkedKeys,
                                    onToggleBookmark = { onToggleBookmarkGita(gItem) },
                                    onShare = {
                                        sharePlainText(
                                            context,
                                            gItem.referenceEn,
                                            "${gItem.referenceEn}\n${gItem.verse.sanskritText}\n${gItem.verse.transliteration}\n${gItem.verse.englishText}\n${gItem.verse.hindiText}"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
