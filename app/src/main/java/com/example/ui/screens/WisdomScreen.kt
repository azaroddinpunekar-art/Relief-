package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.preferences.AppLanguage
import com.example.data.repository.VerifiedGitaVerse
import com.example.data.repository.VerifiedQuranVerse
import com.example.ui.components.GitaVerseCard
import com.example.ui.components.QuranVerseCard
import com.example.ui.components.sharePlainText
import com.example.ui.i18n.tr
import com.example.ui.theme.LocalReliefColors
import com.example.ui.viewmodel.HydratedCommonWisdomTopic
import com.example.ui.viewmodel.HydratedDailyWisdom

enum class WisdomTab { COMMON, DAILY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WisdomScreen(
    activeTab: WisdomTab,
    onTabChange: (WisdomTab) -> Unit,
    language: AppLanguage,
    fontScale: Float,
    dailyWisdom: HydratedDailyWisdom?,
    topics: List<HydratedCommonWisdomTopic>,
    selectedTopic: HydratedCommonWisdomTopic?,
    bookmarkedKeys: Set<String>,
    audioState: AudioPlaybackState,
    onSelectTopic: (HydratedCommonWisdomTopic?) -> Unit,
    onToggleBookmarkQuran: (VerifiedQuranVerse) -> Unit,
    onToggleBookmarkGita: (VerifiedGitaVerse) -> Unit,
    onToggleAudio: (VerifiedQuranVerse) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reliefColors = LocalReliefColors.current

    if (selectedTopic != null) {
        BackHandler { onSelectTopic(null) }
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
                        IconButton(
                            onClick = { onSelectTopic(null) },
                            modifier = Modifier.testTag("common_wisdom_back")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Back", "वापस", language))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(selectedTopic.spec.titleEn, selectedTopic.spec.titleHi, language),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = tr(selectedTopic.spec.subtitleEn, selectedTopic.spec.subtitleHi, language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = reliefColors.goldContainer.copy(alpha = 0.45f)),
                            border = BorderStroke(1.dp, reliefColors.goldAccent.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = tr("Common Ethical Principle", "साझा नैतिक सिद्धांत", language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = reliefColors.goldAccent
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = tr(selectedTopic.spec.principleEn, selectedTopic.spec.principleHi, language),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = tr("Quranic Verses", "क़ुरआन की आयतें", language),
                            style = MaterialTheme.typography.titleMedium,
                            color = reliefColors.quranAccent
                        )
                    }
                    items(selectedTopic.quranVerses, key = { it.verse.id }) { qItem ->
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

                    item {
                        Text(
                            text = tr("Bhagavad Gita Verses", "भगवद्गीता के श्लोक", language),
                            style = MaterialTheme.typography.titleMedium,
                            color = reliefColors.gitaAccent
                        )
                    }
                    items(selectedTopic.gitaVerses, key = { it.verse.id }) { gItem ->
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

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = tr("Distinct Philosophical & Religious Context", "दार्शनिक एवं धार्मिक संदर्भ की भिन्नता", language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = tr(selectedTopic.spec.differencesEn, selectedTopic.spec.differencesHi, language),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = tr("Relevance to Modern Society", "आधुनिक समाज में प्रासंगिकता", language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = tr(selectedTopic.spec.modernRelevanceEn, selectedTopic.spec.modernRelevanceHi, language),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = tr("Wisdom & Reflection", "ज्ञान और चिंतन", language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            PrimaryTabRow(selectedTabIndex = activeTab.ordinal) {
                Tab(
                    selected = activeTab == WisdomTab.COMMON,
                    onClick = { onTabChange(WisdomTab.COMMON) },
                    text = { Text(tr("Common Wisdom (15)", "साझा ज्ञान (15)", language)) },
                    modifier = Modifier.testTag("tab_common_wisdom")
                )
                Tab(
                    selected = activeTab == WisdomTab.DAILY,
                    onClick = { onTabChange(WisdomTab.DAILY) },
                    text = { Text(tr("Daily Wisdom", "दैनिक ज्ञान", language)) },
                    modifier = Modifier.testTag("tab_daily_wisdom")
                )
            }

            when (activeTab) {
                WisdomTab.COMMON -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                                border = BorderStroke(1.dp, reliefColors.goldAccent.copy(alpha = 0.4f))
                            ) {
                                Column {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_common_wisdom_1796210690051),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .clip(MaterialTheme.shapes.medium)
                                    )
                                    Text(
                                        text = tr(
                                            "Both scriptures preserve distinct theologies while sharing deep ethical principles for human dignity and peace.",
                                            "दोनों धर्मग्रंथ अपनी अलग दार्शनिक पहचान रखते हुए भी मानवता, सदाचार और शांति के गहन साझा मूल्य सिखाते हैं।",
                                            language
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }

                        items(topics, key = { it.spec.id }) { topic ->
                            Card(
                                onClick = { onSelectTopic(topic) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("common_topic_${topic.spec.id}"),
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
                                        color = reliefColors.goldContainer,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = topic.spec.id.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = reliefColors.goldAccent,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr(topic.spec.titleEn, topic.spec.titleHi, language),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = tr(topic.spec.subtitleEn, topic.spec.subtitleHi, language),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                    }
                }

                WisdomTab.DAILY -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (dailyWisdom == null) {
                            item {
                                Text(
                                    tr("Loading today's wisdom...", "आज का ज्ञान लोड हो रहा है...", language),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        } else {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = reliefColors.goldContainer.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, reliefColors.goldAccent.copy(alpha = 0.45f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.WbSunny, contentDescription = null, tint = reliefColors.goldAccent)
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = tr("Today's Practical Lesson", "आज का व्यावहारिक संदेश", language),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = reliefColors.goldAccent
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val q = dailyWisdom.quranVerse
                                                    val g = dailyWisdom.gitaVerse
                                                    val text = buildString {
                                                        appendLine("RELIEF Daily Wisdom")
                                                        q?.let { appendLine("\n${it.referenceEn}:\n${it.verse.englishText}") }
                                                        g?.let { appendLine("\n${it.referenceEn}:\n${it.verse.englishText}") }
                                                        appendLine("\nLesson: ${dailyWisdom.spec.lessonEn}")
                                                    }
                                                    sharePlainText(context, "RELIEF Daily Wisdom", text)
                                                }
                                            ) {
                                                Icon(Icons.Outlined.Share, contentDescription = tr("Share", "साझा करें", language))
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = tr(dailyWisdom.spec.lessonEn, dailyWisdom.spec.lessonHi, language),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = tr(dailyWisdom.spec.reflectionEn, dailyWisdom.spec.reflectionHi, language),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }

                            dailyWisdom.quranVerse?.let { qItem ->
                                item {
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
                            }

                            dailyWisdom.gitaVerse?.let { gItem ->
                                item {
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
}
