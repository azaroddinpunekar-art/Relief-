package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.EditionMetadataEntity
import com.example.data.local.ScriptureIntegrityReport
import com.example.data.preferences.AppLanguage
import com.example.ui.i18n.tr

@Composable
fun ScriptureIntegrityDialog(
    report: ScriptureIntegrityReport,
    editions: List<EditionMetadataEntity>,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr("Scripture Verification & Sources", "धर्मग्रंथ सत्यापन और स्रोत", language),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = tr("Holy Quran Validation", "पवित्र क़ुरआन सत्यापन", language),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = tr(
                                "Surahs: ${report.quranSurahsCount}/${report.quranExpectedSurahs}\nVerses: ${report.quranVersesCount}/${report.quranExpectedVerses}\nAll 4 fields populated: ${report.quranPopulatedVersesCount}/${report.quranExpectedVerses}\nMissing identifiers: ${report.quranMissingIdentifiers}\nStatus: ${if (report.isQuranComplete) "COMPLETE" else "INCOMPLETE"}",
                                "सूरा: ${report.quranSurahsCount}/${report.quranExpectedSurahs}\nआयतें: ${report.quranVersesCount}/${report.quranExpectedVerses}\nसभी 4 पाठ पूर्ण: ${report.quranPopulatedVersesCount}/${report.quranExpectedVerses}\nस्थिति: ${if (report.isQuranComplete) "संपूर्ण (COMPLETE)" else "अपूर्ण"}",
                                language
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = tr("Bhagavad Gita Validation", "भगवद्गीता सत्यापन", language),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = tr(
                                "Chapters: ${report.gitaChaptersCount}/${report.gitaExpectedChapters}\nVerses: ${report.gitaVersesCount}/${report.gitaExpectedVerses}\nAll 4 fields populated: ${report.gitaPopulatedVersesCount}/${report.gitaExpectedVerses}\nMissing identifiers: ${report.gitaMissingIdentifiers}\nStatus: ${if (report.isGitaComplete) "COMPLETE" else "INCOMPLETE"}",
                                "अध्याय: ${report.gitaChaptersCount}/${report.gitaExpectedChapters}\nश्लोक: ${report.gitaVersesCount}/${report.gitaExpectedVerses}\nसभी 4 पाठ पूर्ण: ${report.gitaPopulatedVersesCount}/${report.gitaExpectedVerses}\nस्थिति: ${if (report.isGitaComplete) "संपूर्ण (COMPLETE)" else "अपूर्ण"}",
                                language
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                HorizontalDivider()
                Text(
                    text = tr("Verified Editions & Licenses", "सत्यापित संस्करण एवं लाइसेंस", language),
                    style = MaterialTheme.typography.titleMedium
                )
                editions.forEach { ed ->
                    Column {
                        Text(
                            text = "${ed.scripture} — ${ed.fieldName} (${ed.language})",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "${ed.translator} • ${ed.edition}\n${ed.source} • ${ed.license}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Close", "बंद करें", language))
            }
        }
    )
}
