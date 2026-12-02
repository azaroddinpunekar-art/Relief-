package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ScriptureIntegrityReport
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.UserPreferences
import com.example.ui.components.ScriptureIntegrityBanner
import com.example.ui.i18n.tr
import com.example.ui.theme.LocalReliefColors
import com.example.ui.viewmodel.HydratedDailyWisdom
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    preferences: UserPreferences,
    currentUser: FirebaseUser?,
    integrityReport: ScriptureIntegrityReport,
    dailyWisdom: HydratedDailyWisdom?,
    bookmarksCount: Int,
    onToggleLanguage: () -> Unit,
    onOpenAskRelief: (String?) -> Unit,
    onOpenQuran: (Int?) -> Unit,
    onOpenGita: (Int?) -> Unit,
    onOpenCommonWisdom: () -> Unit,
    onOpenDailyWisdom: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenLearning: () -> Unit,
    onOpenIntegrityInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = preferences.language
    val reliefColors = LocalReliefColors.current

    val samplePrompts = if (lang == AppLanguage.HINDI) {
        listOf(
            "मैं आर्थिक संकट से जूझ रहा हूँ। मुझे क्या करना चाहिए?",
            "मैं अपने गुस्से पर काबू नहीं रख पा रहा हूँ।",
            "असफलता से निराश हूँ, आगे कैसे बढ़ूँ?"
        )
    } else {
        listOf(
            "I am financially struggling. What should I do?",
            "I am unable to control my anger.",
            "I am struggling with failure."
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "RELIEF",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = tr(
                                "Quran & Bhagavad Gita Guidance",
                                "क़ुरआन और भगवद्गीता से मार्गदर्शन",
                                lang
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("home_language_toggle")
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.ENGLISH) "हिन्दी" else "EN")
                        }
                        Surface(
                            onClick = onOpenLearning,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.testTag("home_account_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.AccountCircle,
                                    contentDescription = tr("Account", "खाता", lang),
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = currentUser?.displayName?.split(" ")?.firstOrNull()
                                        ?: tr("Guest", "अतिथि", lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Hero Sanctuary Card + Ask RELIEF Primary CTA
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_ask_relief_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_sanctuary_1796210688749),
                                contentDescription = tr("Peaceful sanctuary illustration", "शांत आध्यात्मिक वातावरण", lang),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.55f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = tr("Ask RELIEF", "RELIEF से पूछें", lang),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = tr(
                                        "Share any everyday challenge for calm, verified scripture wisdom",
                                        "अपने जीवन की किसी भी कठिनाई के लिए सत्यापित धर्मग्रंथ मार्गदर्शन पाएं",
                                        lang
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Button(
                                onClick = { onOpenAskRelief(null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("home_ask_relief_button")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    tr("Describe Your Situation", "अपनी समस्या या स्थिति लिखें", lang),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = tr("Quick Life Questions", "तुरंत पूछने के लिए उदाहरण", lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                samplePrompts.forEach { prompt ->
                                    AssistChip(
                                        onClick = { onOpenAskRelief(prompt) },
                                        label = {
                                            Text(
                                                text = prompt,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Explore Quran & Explore Bhagavad Gita Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        onClick = { onOpenQuran(null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_explore_quran_card"),
                        colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                        border = BorderStroke(1.dp, reliefColors.quranAccent.copy(alpha = 0.35f)),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_quran_card_1796210688392),
                                contentDescription = tr("Holy Quran", "पवित्र क़ुरआन", lang),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = tr("Explore the Quran", "पवित्र क़ुरआन पढ़ें", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = reliefColors.quranAccent
                            )
                            Text(
                                text = tr("114 Surahs • 6,236 Verses", "114 सूरा • 6,236 आयतें", lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                onClick = { onOpenQuran(preferences.lastQuranSurah) },
                                color = reliefColors.quranContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = tr(
                                        "Resume ${preferences.lastQuranSurah}:${preferences.lastQuranVerse}",
                                        "जारी रखें ${preferences.lastQuranSurah}:${preferences.lastQuranVerse}",
                                        lang
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = reliefColors.quranAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Card(
                        onClick = { onOpenGita(null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_explore_gita_card"),
                        colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                        border = BorderStroke(1.dp, reliefColors.gitaAccent.copy(alpha = 0.35f)),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_gita_card_1796210689462),
                                contentDescription = tr("Bhagavad Gita", "भगवद्गीता", lang),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = tr("Explore the Gita", "भगवद्गीता पढ़ें", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = reliefColors.gitaAccent
                            )
                            Text(
                                text = tr("18 Chapters • 700 Verses", "18 अध्याय • 700 श्लोक", lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                onClick = { onOpenGita(preferences.lastGitaChapter) },
                                color = reliefColors.gitaContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = tr(
                                        "Resume ${preferences.lastGitaChapter}:${preferences.lastGitaVerse}",
                                        "जारी रखें ${preferences.lastGitaChapter}:${preferences.lastGitaVerse}",
                                        lang
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = reliefColors.gitaAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Common Wisdom Banner
            item {
                Card(
                    onClick = onOpenCommonWisdom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_common_wisdom_card"),
                    colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                    border = BorderStroke(1.dp, reliefColors.goldAccent.copy(alpha = 0.45f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_common_wisdom_1796210690051),
                            contentDescription = tr("Common Wisdom", "साझा ज्ञान", lang),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(MaterialTheme.shapes.small)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Common Wisdom", "साझा नैतिक ज्ञान", lang),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = tr(
                                    "Explore 15 shared ethical teachings—compassion, patience, honesty, duty, forgiveness & more.",
                                    "करुणा, धैर्य, सत्य, कर्तव्य और क्षमा सहित 15 साझा जीवन मूल्यों को जानें।",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = reliefColors.goldAccent
                        )
                    }
                }
            }

            // Daily Wisdom Preview Card
            item {
                Card(
                    onClick = onOpenDailyWisdom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_daily_wisdom_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.WbSunny,
                                contentDescription = null,
                                tint = reliefColors.goldAccent
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr("Daily Wisdom", "आज का दैनिक ज्ञान", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        if (dailyWisdom != null) {
                            Text(
                                text = tr(dailyWisdom.spec.lessonEn, dailyWisdom.spec.lessonHi, lang),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                dailyWisdom.quranVerse?.let { q ->
                                    Surface(color = reliefColors.quranContainer, shape = MaterialTheme.shapes.small) {
                                        Text(
                                            text = tr(q.referenceEn, q.referenceHi, lang),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = reliefColors.quranAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                dailyWisdom.gitaVerse?.let { g ->
                                    Surface(color = reliefColors.gitaContainer, shape = MaterialTheme.shapes.small) {
                                        Text(
                                            text = tr(g.referenceEn, g.referenceHi, lang),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = reliefColors.gitaAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = tr("Preparing today's paired verses...", "आज के श्लोक और आयत तैयार हो रहे हैं...", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // My Bookmarks & My Learning Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        onClick = onOpenBookmarks,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_bookmarks_card"),
                        colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = reliefColors.goldAccent
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = tr("My Bookmarks", "मेरे बुकमार्क", lang),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = tr("$bookmarksCount saved verses", "$bookmarksCount सहेजे गए", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(
                        onClick = onOpenLearning,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_learning_card"),
                        colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                Icons.Filled.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = tr("My Learning", "मेरा अध्ययन", lang),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = tr(
                                    "${preferences.readQuranSurahs.size}/114 Surahs • ${preferences.readGitaChapters.size}/18 Ch",
                                    "${preferences.readQuranSurahs.size}/114 सूरा • ${preferences.readGitaChapters.size}/18 अध्याय",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Scripture Validation Banner
            item {
                ScriptureIntegrityBanner(
                    report = integrityReport,
                    language = lang,
                    onInspectClick = onOpenIntegrityInfo
                )
            }
        }
    }
}
