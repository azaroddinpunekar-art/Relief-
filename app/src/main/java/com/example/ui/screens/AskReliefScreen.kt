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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.GuidanceResponse
import com.example.audio.AudioPlaybackState
import com.example.data.local.LocalAiHistoryEntity
import com.example.data.preferences.AppLanguage
import com.example.data.repository.VerifiedGitaVerse
import com.example.data.repository.VerifiedQuranVerse
import com.example.ui.components.GitaVerseCard
import com.example.ui.components.QuranVerseCard
import com.example.ui.components.sharePlainText
import com.example.ui.i18n.tr
import com.example.ui.theme.LocalReliefColors
import com.example.ui.viewmodel.AskUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AskReliefScreen(
    language: AppLanguage,
    fontScale: Float,
    queryText: String,
    uiState: AskUiState,
    sessionResponses: List<GuidanceResponse>,
    aiHistory: List<LocalAiHistoryEntity>,
    bookmarkedKeys: Set<String>,
    audioState: AudioPlaybackState,
    onQueryChange: (String) -> Unit,
    onSendQuestion: (String) -> Unit,
    onNewSession: () -> Unit,
    onLoadSavedConversation: (LocalAiHistoryEntity) -> Unit,
    onToggleBookmarkQuran: (VerifiedQuranVerse) -> Unit,
    onToggleBookmarkGita: (VerifiedGitaVerse) -> Unit,
    onToggleAudio: (VerifiedQuranVerse) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reliefColors = LocalReliefColors.current
    var showHistorySheet by remember { mutableStateOf(false) }

    val starterExamples = if (language == AppLanguage.HINDI) {
        listOf(
            "मैं आर्थिक संकट से जूझ रहा हूँ। क्या करूँ?",
            "किसी ने मेरा विश्वास तोड़ा है।",
            "मैं गुस्से पर काबू नहीं रख पाता।",
            "ईर्ष्या से कैसे निपटें?",
            "माता-पिता के साथ कैसा व्यवहार करना चाहिए?",
            "करियर को लेकर उलझन में हूँ।",
            "डर पर कैसे काबू पाएं?",
            "अच्छे जीवन का क्या अर्थ है?"
        )
    } else {
        listOf(
            "I am financially struggling. What should I do?",
            "Someone has betrayed my trust.",
            "I am unable to control my anger.",
            "How should I deal with jealousy?",
            "I am struggling with failure.",
            "How should I treat my parents?",
            "I am confused about my career.",
            "How can I overcome fear?",
            "How should I deal with people who humiliate me?",
            "What is the meaning of a good life?"
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Ask RELIEF", "RELIEF मार्गदर्शन", language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tr(
                            "Verified Quran & Bhagavad Gita wisdom for real-life struggles",
                            "दैनिक जीवन की चुनौतियों के लिए सत्यापित क़ुरआन और गीता मार्गदर्शन",
                            language
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row {
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("ask_history_button")
                    ) {
                        Icon(
                            Icons.Filled.History,
                            contentDescription = tr("Conversation history", "पिछले प्रश्न", language)
                        )
                    }
                    if (sessionResponses.isNotEmpty()) {
                        IconButton(
                            onClick = onNewSession,
                            modifier = Modifier.testTag("ask_new_session_button")
                        ) {
                            Icon(
                                Icons.Filled.AddComment,
                                contentDescription = tr("New conversation", "नया संवाद", language)
                            )
                        }
                    }
                }
            }

            // Conversation Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (sessionResponses.isEmpty() && uiState !is AskUiState.Loading) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = reliefColors.goldAccent
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = tr("How RELIEF Works", "RELIEF कैसे काम करता है", language),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = tr(
                                        "Describe your situation in everyday words. RELIEF searches the complete verified Quran (6,236 verses) and Bhagavad Gita (700 verses), then offers respectful guidance separating original scripture from AI reflection.",
                                        "अपनी बात सरल शब्दों में लिखें। RELIEF संपूर्ण सत्यापित क़ुरआन (6,236 आयतें) और भगवद्गीता (700 श्लोक) में से संबंधित वचन खोजकर संतुलित मार्गदर्शन देता है।",
                                        language
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = tr("Tap any question to begin:", "शुरू करने के लिए कोई प्रश्न चुनें:", language),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    starterExamples.forEach { sample ->
                                        AssistChip(
                                            onClick = { onSendQuestion(sample) },
                                            label = { Text(sample) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(sessionResponses, key = { it.id }) { guidance ->
                    GuidanceResponseCard(
                        guidance = guidance,
                        language = language,
                        fontScale = fontScale,
                        bookmarkedKeys = bookmarkedKeys,
                        audioState = audioState,
                        onToggleBookmarkQuran = onToggleBookmarkQuran,
                        onToggleBookmarkGita = onToggleBookmarkGita,
                        onToggleAudio = onToggleAudio,
                        onShareGuidance = {
                            val shareBody = buildShareableGuidanceText(guidance, language)
                            sharePlainText(context, "RELIEF Guidance", shareBody)
                        }
                    )
                }

                if (uiState is AskUiState.Loading) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ask_loading_card"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = tr(
                                        "Searching verified Quran & Bhagavad Gita verses and preparing thoughtful guidance...",
                                        "सत्यापित क़ुरआन और भगवद्गीता के वचन खोजकर मार्गदर्शन तैयार किया जा रहा है...",
                                        language
                                    ),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                if (uiState is AskUiState.Error) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ask_error_card"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = tr("Unable to complete guidance", "मार्गदर्शन पूरा नहीं हो सका", language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Input Composer
            Surface(
                tonalElevation = 3.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    OutlinedTextField(
                        value = queryText,
                        onValueChange = onQueryChange,
                        placeholder = {
                            Text(
                                tr(
                                    "Share what you are going through...",
                                    "आप किस परिस्थिति से गुजर रहे हैं, यहाँ लिखें...",
                                    language
                                )
                            )
                        },
                        maxLines = 4,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ask_input_field")
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onSendQuestion(queryText) },
                        enabled = queryText.isNotBlank() && uiState !is AskUiState.Loading,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("ask_send_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = tr("Send", "भेजें", language)
                        )
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = tr("Saved Guidance History", "सहेजे गए मार्गदर्शन", language),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(10.dp))
                if (aiHistory.isEmpty()) {
                    Text(
                        text = tr("No saved guidance questions yet.", "अभी तक कोई पिछला प्रश्न नहीं है।", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(aiHistory, key = { it.id }) { item ->
                            Card(
                                onClick = {
                                    onLoadSavedConversation(item)
                                    showHistorySheet = false
                                },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(item.question, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        item.understanding,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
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

@Composable
private fun GuidanceResponseCard(
    guidance: GuidanceResponse,
    language: AppLanguage,
    fontScale: Float,
    bookmarkedKeys: Set<String>,
    audioState: AudioPlaybackState,
    onToggleBookmarkQuran: (VerifiedQuranVerse) -> Unit,
    onToggleBookmarkGita: (VerifiedGitaVerse) -> Unit,
    onToggleAudio: (VerifiedQuranVerse) -> Unit,
    onShareGuidance: () -> Unit
) {
    val reliefColors = LocalReliefColors.current
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // User Question Bubble
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = guidance.question,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onShareGuidance) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = tr("Share guidance", "मार्गदर्शन साझा करें", language),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Safety Notice if present
        if (!guidance.safetyNotice.isNullOrBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Outlined.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = tr("Practical Safety & Care Notice", "व्यावहारिक सुरक्षा एवं सहायता सूचना", language),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = guidance.safetyNotice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // A. Understanding the situation
        SectionCard(
            badge = tr("A. Understanding the Situation", "A. स्थिति की समझ", language),
            body = guidance.understanding,
            accentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        )

        // B. Quranic Perspective
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, reliefColors.quranAccent.copy(alpha = 0.35f)),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tr("B. Quranic Perspective", "B. क़ुरआन का दृष्टिकोण", language),
                    style = MaterialTheme.typography.titleMedium,
                    color = reliefColors.quranAccent
                )
                Text(
                    text = tr("AI Reflection (distinct from scripture):", "AI व्याख्या (मूल ग्रंथ से अलग):", language),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(guidance.quranSummary, style = MaterialTheme.typography.bodyLarge)

                if (guidance.quranVerses.isEmpty()) {
                    Text(
                        text = tr(
                            "No directly matching Quranic verse was cited from the retrieved set.",
                            "प्राप्त वचनों में से कोई सीधा संबंधित क़ुरआनी संदर्भ नहीं चुना गया।",
                            language
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    guidance.quranVerses.forEach { qItem ->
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
            }
        }

        // C. Bhagavad Gita Perspective
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, reliefColors.gitaAccent.copy(alpha = 0.35f)),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tr("C. Bhagavad Gita Perspective", "C. भगवद्गीता का दृष्टिकोण", language),
                    style = MaterialTheme.typography.titleMedium,
                    color = reliefColors.gitaAccent
                )
                Text(
                    text = tr("AI Reflection (distinct from scripture):", "AI व्याख्या (मूल ग्रंथ से अलग):", language),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(guidance.gitaSummary, style = MaterialTheme.typography.bodyLarge)

                if (guidance.gitaVerses.isEmpty()) {
                    Text(
                        text = tr(
                            "No directly matching Bhagavad Gita verse was cited from the retrieved set.",
                            "प्राप्त वचनों में से कोई सीधा संबंधित गीता श्लोक नहीं चुना गया।",
                            language
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    guidance.gitaVerses.forEach { gItem ->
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

        // D. Common Wisdom
        Card(
            colors = CardDefaults.cardColors(containerColor = reliefColors.goldContainer.copy(alpha = 0.4f)),
            border = BorderStroke(1.dp, reliefColors.goldAccent.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = tr("D. Common Wisdom", "D. साझा जीवन-दर्शन", language),
                    style = MaterialTheme.typography.titleMedium,
                    color = reliefColors.goldAccent
                )
                Spacer(Modifier.height(6.dp))
                Text(guidance.commonWisdom, style = MaterialTheme.typography.bodyLarge)
                if (guidance.philosophicalDifferences.isNotBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = tr("Distinctive Perspectives", "दार्शनिक भिन्नता का सम्मान", language),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        guidance.philosophicalDifferences,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // E. Practical Application
        Card(
            colors = CardDefaults.cardColors(containerColor = reliefColors.cardElevated),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr("E. Practical Application", "E. व्यावहारिक कदम", language),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                guidance.practicalActions.forEachIndexed { idx, action ->
                    Row(verticalAlignment = Alignment.Top) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = action,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // F. Reflection
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.medium
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = reliefColors.goldAccent)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = tr("F. Reflection", "F. आत्म-चिंतन प्रश्न", language),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(guidance.reflectionQuestion, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        Text(
            text = tr(
                "Note: AI reflections are supportive interpretations and do not replace qualified religious scholars or professional counsel.",
                "नोट: AI द्वारा दिया गया विश्लेषण एक सहायक दृष्टिकोण है और यह योग्य धर्म-विद्वानों या पेशेवर सलाह का विकल्प नहीं है।",
                language
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun SectionCard(
    badge: String,
    body: String,
    accentColor: androidx.compose.ui.graphics.Color,
    containerColor: androidx.compose.ui.graphics.Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = badge, style = MaterialTheme.typography.titleMedium, color = accentColor)
            Spacer(Modifier.height(6.dp))
            Text(text = body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun buildShareableGuidanceText(g: GuidanceResponse, lang: AppLanguage): String = buildString {
    appendLine("RELIEF Spiritual Guidance")
    appendLine("Question: ${g.question}")
    appendLine("\nA. Understanding:\n${g.understanding}")
    appendLine("\nB. Quranic Perspective:\n${g.quranSummary}")
    g.quranVerses.forEach { q ->
        appendLine("• ${q.referenceEn}: ${q.verse.englishText}")
    }
    appendLine("\nC. Bhagavad Gita Perspective:\n${g.gitaSummary}")
    g.gitaVerses.forEach { gt ->
        appendLine("• ${gt.referenceEn}: ${gt.verse.englishText}")
    }
    appendLine("\nD. Common Wisdom:\n${g.commonWisdom}")
    appendLine("\nE. Practical Steps:")
    g.practicalActions.forEachIndexed { idx, act -> appendLine("${idx + 1}. $act") }
    appendLine("\nF. Reflection:\n${g.reflectionQuestion}")
}
