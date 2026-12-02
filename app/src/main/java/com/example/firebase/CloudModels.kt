package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val preferredLanguage: String = "en",
    val fontScale: Double = 1.05,
    val themeMode: String = "system",
    val lastQuranSurah: Long = 1L,
    val lastQuranVerse: Long = 1L,
    val lastGitaChapter: Long = 1L,
    val lastGitaVerse: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBookmarkDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val verseKey: String = "",
    val scriptureType: String = "QURAN",
    val referenceTitle: String = "",
    val originalText: String = "",
    val transliteration: String = "",
    val englishText: String = "",
    val hindiText: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudReadingHistoryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val scriptureType: String = "QURAN",
    val chapterOrSurah: Long = 1L,
    val verseNumber: Long = 1L,
    val title: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAiConversationDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val question: String = "",
    val understanding: String = "",
    val quranPerspectiveSummary: String = "",
    val quranVerseIdsCsv: String = "",
    val gitaPerspectiveSummary: String = "",
    val gitaVerseIdsCsv: String = "",
    val commonWisdom: String = "",
    val practicalActionsJson: String = "[]",
    val reflectionQuestion: String = "",
    val safetyNotice: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
