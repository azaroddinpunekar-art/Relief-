package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.local.LocalAiHistoryEntity
import com.example.data.local.LocalBookmarkEntity
import com.example.data.local.LocalReadingHistoryEntity
import com.example.data.local.LocalSearchHistoryEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.firebase.AuthManager
import com.example.ui.components.sharePlainText
import com.example.ui.i18n.tr
import com.example.ui.theme.LocalReliefColors
import com.google.firebase.auth.FirebaseUser

enum class SavedTab { BOOKMARKS, LEARNING, SETTINGS }

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SavedAndProfileScreen(
    activeTab: SavedTab,
    onTabChange: (SavedTab) -> Unit,
    preferences: UserPreferences,
    currentUser: FirebaseUser?,
    cloudBookmarksCount: Int,
    bookmarks: List<LocalBookmarkEntity>,
    readingHistory: List<LocalReadingHistoryEntity>,
    searchHistory: List<LocalSearchHistoryEntity>,
    aiHistory: List<LocalAiHistoryEntity>,
    onRemoveBookmark: (String) -> Unit,
    onOpenQuranSurah: (Int) -> Unit,
    onOpenGitaChapter: (Int) -> Unit,
    onReopenAiConversation: (LocalAiHistoryEntity) -> Unit,
    onDeleteAiConversation: (String) -> Unit,
    onClearReadingHistory: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetFontScale: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val lang = preferences.language
    val reliefColors = LocalReliefColors.current

    var isAuthLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var bookmarkFilter by remember { mutableStateOf("ALL") }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = tr("My Sanctuary", "मेरा अध्ययन और सेटिंग्स", lang),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            PrimaryTabRow(selectedTabIndex = activeTab.ordinal) {
                Tab(
                    selected = activeTab == SavedTab.BOOKMARKS,
                    onClick = { onTabChange(SavedTab.BOOKMARKS) },
                    text = { Text(tr("Bookmarks (${bookmarks.size})", "बुकमार्क (${bookmarks.size})", lang)) },
                    modifier = Modifier.testTag("tab_bookmarks")
                )
                Tab(
                    selected = activeTab == SavedTab.LEARNING,
                    onClick = { onTabChange(SavedTab.LEARNING) },
                    text = { Text(tr("My Learning", "प्रगति", lang)) },
                    modifier = Modifier.testTag("tab_learning")
                )
                Tab(
                    selected = activeTab == SavedTab.SETTINGS,
                    onClick = { onTabChange(SavedTab.SETTINGS) },
                    text = { Text(tr("Account & Display", "खाता और सेटिंग्स", lang)) },
                    modifier = Modifier.testTag("tab_settings")
                )
            }

            when (activeTab) {
                SavedTab.BOOKMARKS -> {
                    val filtered = remember(bookmarks, bookmarkFilter) {
                        when (bookmarkFilter) {
                            "QURAN" -> bookmarks.filter { it.scriptureType == "QURAN" }
                            "GITA" -> bookmarks.filter { it.scriptureType == "GITA" }
                            else -> bookmarks
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = bookmarkFilter == "ALL",
                                    onClick = { bookmarkFilter = "ALL" },
                                    label = { Text(tr("All", "सभी", lang)) }
                                )
                                FilterChip(
                                    selected = bookmarkFilter == "QURAN",
                                    onClick = { bookmarkFilter = "QURAN" },
                                    label = { Text(tr("Quran", "क़ुरआन", lang)) }
                                )
                                FilterChip(
                                    selected = bookmarkFilter == "GITA",
                                    onClick = { bookmarkFilter = "GITA" },
                                    label = { Text(tr("Bhagavad Gita", "भगवद्गीता", lang)) }
                                )
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Text(
                                        text = tr(
                                            "No bookmarked verses yet. Tap the bookmark icon on any Quran or Bhagavad Gita verse to save it here.",
                                            "अभी कोई बुकमार्क नहीं है। किसी भी आयत या श्लोक पर बुकमार्क आइकन दबाकर यहाँ सहेजें।",
                                            lang
                                        ),
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(filtered, key = { it.verseKey }) { b ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = if (b.scriptureType == "QURAN") reliefColors.quranContainer else reliefColors.gitaContainer,
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Text(
                                                    text = b.referenceTitle,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (b.scriptureType == "QURAN") reliefColors.quranAccent else reliefColors.gitaAccent,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        sharePlainText(
                                                            context,
                                                            b.referenceTitle,
                                                            "${b.referenceTitle}\n${b.originalText}\n${b.transliteration}\n${b.englishText}\n${b.hindiText}"
                                                        )
                                                    }
                                                ) {
                                                    Icon(Icons.Outlined.Share, contentDescription = tr("Share", "साझा करें", lang))
                                                }
                                                IconButton(onClick = { onRemoveBookmark(b.verseKey) }) {
                                                    Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Remove", "हटाएं", lang))
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(b.originalText, style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = if (lang == AppLanguage.HINDI) b.hindiText else b.englishText,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SavedTab.LEARNING -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = tr("Reading Progress", "अध्ययन प्रगति", lang),
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Text(
                                        text = tr(
                                            "Holy Quran: ${preferences.readQuranSurahs.size} / 114 Surahs explored",
                                            "पवित्र क़ुरआन: ${preferences.readQuranSurahs.size} / 114 सूरा पढ़े गए",
                                            lang
                                        ),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    LinearProgressIndicator(
                                        progress = { (preferences.readQuranSurahs.size / 114f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedButton(onClick = { onOpenQuranSurah(preferences.lastQuranSurah) }) {
                                        Text(
                                            tr(
                                                "Continue Surah ${preferences.lastQuranSurah}:${preferences.lastQuranVerse}",
                                                "सूरा ${preferences.lastQuranSurah}:${preferences.lastQuranVerse} जारी रखें",
                                                lang
                                            )
                                        )
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = tr(
                                            "Bhagavad Gita: ${preferences.readGitaChapters.size} / 18 Chapters explored",
                                            "भगवद्गीता: ${preferences.readGitaChapters.size} / 18 अध्याय पढ़े गए",
                                            lang
                                        ),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    LinearProgressIndicator(
                                        progress = { (preferences.readGitaChapters.size / 18f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedButton(onClick = { onOpenGitaChapter(preferences.lastGitaChapter) }) {
                                        Text(
                                            tr(
                                                "Continue Chapter ${preferences.lastGitaChapter}:${preferences.lastGitaVerse}",
                                                "अध्याय ${preferences.lastGitaChapter}:${preferences.lastGitaVerse} जारी रखें",
                                                lang
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr("AI Guidance History", "सहेजे गए AI मार्गदर्शन", lang),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        if (aiHistory.isEmpty()) {
                            item {
                                Text(
                                    text = tr("No AI conversations yet.", "अभी कोई AI संवाद नहीं है।", lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(aiHistory, key = { it.id }) { item ->
                                Card(
                                    onClick = { onReopenAiConversation(item) },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.question, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                item.understanding,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2
                                            )
                                        }
                                        IconButton(onClick = { onDeleteAiConversation(item.id) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Delete", "हटाएं", lang))
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr("Recent Reading History", "हाल में पढ़ा गया", lang),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (readingHistory.isNotEmpty()) {
                                    TextButton(onClick = onClearReadingHistory) {
                                        Text(tr("Clear", "साफ़ करें", lang))
                                    }
                                }
                            }
                        }

                        items(readingHistory.take(15), key = { it.id }) { entry ->
                            Card(
                                onClick = {
                                    if (entry.scriptureType == "QURAN") onOpenQuranSurah(entry.chapterOrSurah)
                                    else onOpenGitaChapter(entry.chapterOrSurah)
                                },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(entry.title, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = if (entry.scriptureType == "QURAN") tr("Quran", "क़ुरआन", lang) else tr("Gita", "गीता", lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (searchHistory.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tr("Search History", "खोज इतिहास", lang),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    TextButton(onClick = onClearSearchHistory) {
                                        Text(tr("Clear", "साफ़ करें", lang))
                                    }
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    searchHistory.forEach { sh ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Text(
                                                text = sh.query,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SavedTab.SETTINGS -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Google Account / Guest Mode Card
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.AccountCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(36.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = currentUser?.displayName?.takeIf { it.isNotBlank() }
                                                    ?: tr("Guest Mode", "अतिथि मोड (Guest)", lang),
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = currentUser?.email?.takeIf { it.isNotBlank() }
                                                    ?: tr(
                                                        "Reading & local bookmarks work offline. Sign in with Google for cloud backup.",
                                                        "ऑफ़लाइन पठन और स्थानीय बुकमार्क सक्रिय हैं। क्लाउड सिंक के लिए Google से साइन इन करें।",
                                                        lang
                                                    ),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (currentUser != null) {
                                        Spacer(Modifier.height(10.dp))
                                        Surface(
                                            color = reliefColors.quranContainer,
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Filled.CloudDone,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = reliefColors.quranAccent
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = tr(
                                                        "Cloud Sync Active ($cloudBookmarksCount bookmarks synced)",
                                                        "क्लाउड सिंक सक्रिय ($cloudBookmarksCount बुकमार्क सिंक)",
                                                        lang
                                                    ),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = reliefColors.quranAccent
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        OutlinedButton(
                                            onClick = {
                                                AuthManager.signOut(credentialManager, scope)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("sign_out_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text(tr("Sign Out", "साइन आउट करें", lang))
                                        }
                                    } else {
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                isAuthLoading = true
                                                authError = null
                                                AuthManager.onGoogleSignInClicked(
                                                    context = context,
                                                    credentialManager = credentialManager,
                                                    scope = scope,
                                                    onAuthSuccess = { isAuthLoading = false },
                                                    onAuthError = { msg ->
                                                        isAuthLoading = false
                                                        authError = msg
                                                    },
                                                    onAuthCancelled = { isAuthLoading = false }
                                                )
                                            },
                                            enabled = !isAuthLoading,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("google_sign_in_button")
                                        ) {
                                            if (isAuthLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Text(tr("Sign in with Google", "Google से साइन इन करें", lang))
                                            }
                                        }
                                        if (!authError.isNullOrBlank()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = authError!!,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Language Selector
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = tr("Interface Language", "ऐप की भाषा", lang),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        FilterChip(
                                            selected = preferences.language == AppLanguage.ENGLISH,
                                            onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                                            label = { Text("English") },
                                            modifier = Modifier.testTag("lang_chip_en")
                                        )
                                        FilterChip(
                                            selected = preferences.language == AppLanguage.HINDI,
                                            onClick = { onSetLanguage(AppLanguage.HINDI) },
                                            label = { Text("हिन्दी (Hindi)") },
                                            modifier = Modifier.testTag("lang_chip_hi")
                                        )
                                    }
                                }
                            }
                        }

                        // Adjustable Text Size (Elder-Friendly)
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = tr(
                                            "Text Size (${(preferences.fontScale * 100).toInt()}%)",
                                            "अक्षर का आकार (${(preferences.fontScale * 100).toInt()}%)",
                                            lang
                                        ),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Slider(
                                        value = preferences.fontScale,
                                        onValueChange = onSetFontScale,
                                        valueRange = 0.85f..1.45f,
                                        steps = 5
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            0.9f to tr("Compact", "छोटा", lang),
                                            1.05f to tr("Standard", "सामान्य", lang),
                                            1.2f to tr("Large", "बड़ा", lang),
                                            1.35f to tr("Extra Large", "अति बड़ा", lang)
                                        ).forEach { (scale, label) ->
                                            FilterChip(
                                                selected = kotlin.math.abs(preferences.fontScale - scale) < 0.06f,
                                                onClick = { onSetFontScale(scale) },
                                                label = { Text(label) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Theme Mode
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = tr("Appearance Theme", "थीम मोड", lang),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            ThemeMode.SYSTEM to tr("System", "सिस्टम", lang),
                                            ThemeMode.LIGHT to tr("Light", "लाइट", lang),
                                            ThemeMode.DARK to tr("Dark", "डार्क", lang)
                                        ).forEach { (mode, label) ->
                                            FilterChip(
                                                selected = preferences.themeMode == mode,
                                                onClick = { onSetThemeMode(mode) },
                                                label = { Text(label) },
                                                modifier = Modifier.testTag("theme_chip_${mode.key}")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
