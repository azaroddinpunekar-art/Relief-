package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.local.ScriptureIntegrityReport
import com.example.data.preferences.AppLanguage
import com.example.data.repository.VerifiedGitaVerse
import com.example.data.repository.VerifiedQuranVerse
import com.example.ui.i18n.tr
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.LocalReliefColors

fun sharePlainText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

@Composable
fun QuranVerseCard(
    item: VerifiedQuranVerse,
    language: AppLanguage,
    fontScale: Float,
    isBookmarked: Boolean,
    audioState: AudioPlaybackState,
    onToggleBookmark: () -> Unit,
    onToggleAudio: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reliefColors = LocalReliefColors.current
    val isPlaying = audioState is AudioPlaybackState.Playing && audioState.verseId == item.verse.id
    val isLoadingAudio = audioState is AudioPlaybackState.Loading && audioState.verseId == item.verse.id

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quran_verse_card_${item.verse.surahNumber}_${item.verse.verseNumber}"),
        colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = reliefColors.quranContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = tr(item.referenceEn, item.referenceHi, language),
                        style = MaterialTheme.typography.labelLarge,
                        color = reliefColors.quranAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier.testTag("audio_btn_${item.verse.id}")
                    ) {
                        if (isLoadingAudio) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = tr("Play recitation", "तिलावत सुनें", language),
                                tint = reliefColors.quranAccent
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_btn_${item.verse.id}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = tr("Bookmark verse", "आयत सहेजें", language),
                            tint = if (isBookmarked) reliefColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_btn_${item.verse.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = tr("Share verse", "आयत साझा करें", language),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (audioState is AudioPlaybackState.Error && audioState.verseId == item.verse.id) {
                Text(
                    text = audioState.message,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Original Arabic with guaranteed Right-to-Left rendering
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.verse.arabicText,
                    fontFamily = ArabicFontFamily,
                    fontSize = (24 * fontScale).sp,
                    lineHeight = (40 * fontScale).sp,
                    textAlign = TextAlign.Right,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = item.verse.transliteration,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )

            Text(
                text = tr("English (Abdullah Yusuf Ali)", "अंग्रेज़ी (अब्दुल्लाह यूसुफ अली)", language),
                style = MaterialTheme.typography.labelMedium,
                color = reliefColors.quranAccent
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = item.verse.englishText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = tr("Hindi (हिन्दी अनुवाद)", "हिन्दी अनुवाद", language),
                style = MaterialTheme.typography.labelMedium,
                color = reliefColors.quranAccent
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = item.verse.hindiText,
                fontFamily = DevanagariFontFamily,
                fontSize = (15 * fontScale).sp,
                lineHeight = (24 * fontScale).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun GitaVerseCard(
    item: VerifiedGitaVerse,
    language: AppLanguage,
    fontScale: Float,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reliefColors = LocalReliefColors.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("gita_verse_card_${item.verse.chapterNumber}_${item.verse.verseNumber}"),
        colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = reliefColors.gitaContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = tr(item.referenceEn, item.referenceHi, language),
                        style = MaterialTheme.typography.labelLarge,
                        color = reliefColors.gitaAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_btn_${item.verse.id}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = tr("Bookmark verse", "श्लोक सहेजें", language),
                            tint = if (isBookmarked) reliefColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_btn_${item.verse.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = tr("Share verse", "श्लोक साझा करें", language),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (item.verse.speaker.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.verse.speaker,
                    style = MaterialTheme.typography.labelMedium,
                    color = reliefColors.gitaAccent
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = item.verse.sanskritText,
                fontFamily = DevanagariFontFamily,
                fontSize = (19 * fontScale).sp,
                lineHeight = (30 * fontScale).sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = item.verse.transliteration,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )

            Text(
                text = tr("English (Swami Sivananda)", "अंग्रेज़ी (स्वामी शिवानंद)", language),
                style = MaterialTheme.typography.labelMedium,
                color = reliefColors.gitaAccent
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = item.verse.englishText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = tr("Hindi (Swami Tejomayananda)", "हिन्दी (स्वामी तेजोमयानंद)", language),
                style = MaterialTheme.typography.labelMedium,
                color = reliefColors.gitaAccent
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = item.verse.hindiText,
                fontFamily = DevanagariFontFamily,
                fontSize = (15 * fontScale).sp,
                lineHeight = (24 * fontScale).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun ScriptureIntegrityBanner(
    report: ScriptureIntegrityReport,
    language: AppLanguage,
    onInspectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reliefColors = LocalReliefColors.current
    val isComplete = report.isAllComplete

    Card(
        onClick = onInspectClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("scripture_integrity_banner"),
        colors = CardDefaults.cardColors(
            containerColor = if (isComplete) reliefColors.goldContainer.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.errorContainer
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (report.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Icon(
                    imageVector = if (isComplete) Icons.Filled.CheckCircle else Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = if (isComplete) reliefColors.goldAccent else MaterialTheme.colorScheme.error
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        report.isLoading -> tr("Verifying complete scriptures...", "संपूर्ण धर्मग्रंथों का सत्यापन हो रहा है...", language)
                        isComplete -> tr("Verified Complete Scripture Library", "सत्यापित संपूर्ण धर्मग्रंथ पुस्तकालय", language)
                        else -> tr("Scripture Validation Status: Incomplete", "सत्यापन स्थिति: अपूर्ण डेटा", language)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tr(
                        "Quran: ${report.quranSurahsCount}/114 Surahs (${report.quranVersesCount}/6,236) • Gita: ${report.gitaChaptersCount}/18 Ch (${report.gitaVersesCount}/700)",
                        "क़ुरआन: ${report.quranSurahsCount}/114 सूरा (${report.quranVersesCount}/6,236) • गीता: ${report.gitaChaptersCount}/18 अध्याय (${report.gitaVersesCount}/700)",
                        language
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
