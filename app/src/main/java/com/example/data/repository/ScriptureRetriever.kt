package com.example.data.repository

import com.example.data.local.GitaChapterEntity
import com.example.data.local.GitaDao
import com.example.data.local.GitaVerseEntity
import com.example.data.local.QuranDao
import com.example.data.local.QuranSurahEntity
import com.example.data.local.QuranVerseEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class ScriptureFilter { BOTH, QURAN, GITA }
enum class SearchLanguageFilter { ALL, ENGLISH, HINDI, ORIGINAL }

data class VerifiedQuranVerse(
    val verse: QuranVerseEntity,
    val surah: QuranSurahEntity?
) {
    val referenceEn: String get() = "${surah?.englishName ?: "Surah ${verse.surahNumber}"} ${verse.surahNumber}:${verse.verseNumber}"
    val referenceHi: String get() = "सूरा ${surah?.englishName ?: verse.surahNumber} ${verse.surahNumber}:${verse.verseNumber}"
    val audioUrl: String get() = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/${verse.globalNumber}.mp3"
}

data class VerifiedGitaVerse(
    val verse: GitaVerseEntity,
    val chapter: GitaChapterEntity?
) {
    val referenceEn: String get() = "Bhagavad Gita ${verse.chapterNumber}:${verse.verseNumber}"
    val referenceHi: String get() = "भगवद्गीता ${verse.chapterNumber}:${verse.verseNumber}"
}

data class SearchResultsBundle(
    val quranResults: List<VerifiedQuranVerse>,
    val gitaResults: List<VerifiedGitaVerse>,
    val expandedTerms: List<String>
)

class ScriptureRetriever(
    private val quranDao: QuranDao,
    private val gitaDao: GitaDao
) {
    private val stopWords = setOf(
        "i", "me", "my", "am", "is", "are", "was", "were", "the", "a", "an", "and", "or",
        "to", "of", "in", "on", "for", "with", "what", "how", "should", "do", "does", "can",
        "about", "both", "scriptures", "quran", "gita", "bhagavad", "verses", "verse", "teach",
        "say", "says", "deal", "people", "who", "when", "that", "this", "from", "have", "has",
        "मैं", "मेरा", "मुझे", "क्या", "कैसे", "करना", "चाहिए", "और", "के", "को", "में", "से", "है", "हैं", "पर"
    )

    private data class TopicAnchor(
        val triggers: List<String>,
        val searchTerms: List<String>,
        val quranIds: List<String>,
        val gitaIds: List<String>
    )

    // Curated verified verse anchors mapped by life challenge & ethical theme (always hydrated from Room)
    private val topicAnchors = listOf(
        TopicAnchor(
            triggers = listOf("financ", "money", "debt", "poor", "poverty", "wealth", "provision", "job", "salary", "sustenance", "पैसे", "आर्थिक", "गरीबी", "धन", "रोजगार"),
            searchTerms = listOf("provision", "spend", "wealth", "charity", "livelihood", "sustenance", "effort"),
            quranIds = listOf("Q:65:2", "Q:65:3", "Q:94:5", "Q:94:6", "Q:2:280", "Q:17:30", "Q:11:6"),
            gitaIds = listOf("G:2:47", "G:9:22", "G:18:45", "G:18:46", "G:16:12", "G:3:19")
        ),
        TopicAnchor(
            triggers = listOf("anger", "angry", "rage", "temper", "furious", "irritat", "गुस्सा", "क्रोध"),
            searchTerms = listOf("anger", "wrath", "restrain", "pardon", "self-control", "क्रोध"),
            quranIds = listOf("Q:3:134", "Q:42:37", "Q:7:199", "Q:41:34", "Q:16:126"),
            gitaIds = listOf("G:2:62", "G:2:63", "G:2:56", "G:5:26", "G:16:21", "G:16:3")
        ),
        TopicAnchor(
            triggers = listOf("betray", "trust", "cheat", "lie", "dishonest", "deceit", "hurt", "faithless", "धोखा", "विश्वासघात", "झूठ"),
            searchTerms = listOf("trust", "covenant", "truth", "betray", "faithful", "honest", "पवित्र"),
            quranIds = listOf("Q:8:27", "Q:4:58", "Q:4:135", "Q:16:90", "Q:41:34", "Q:42:40"),
            gitaIds = listOf("G:16:2", "G:16:3", "G:12:13", "G:12:14", "G:6:30", "G:17:15")
        ),
        TopicAnchor(
            triggers = listOf("jealous", "envy", "compar", "resent", "ईर्ष्या", "जलन"),
            searchTerms = listOf("envy", "covet", "grace", "bounty", "content", "ईर्ष्या"),
            quranIds = listOf("Q:4:32", "Q:4:54", "Q:113:5", "Q:20:131", "Q:14:7"),
            gitaIds = listOf("G:12:13", "G:12:14", "G:12:15", "G:4:22", "G:2:71", "G:16:2")
        ),
        TopicAnchor(
            triggers = listOf("fail", "failure", "lose", "loss", "hopeless", "disappoint", "give up", "असफल", "हार", "निराशा"),
            searchTerms = listOf("despair", "strive", "patient", "steadfast", "success", "failure", "effort"),
            quranIds = listOf("Q:39:53", "Q:12:87", "Q:94:5", "Q:94:6", "Q:2:286", "Q:53:39"),
            gitaIds = listOf("G:2:47", "G:2:48", "G:2:38", "G:6:5", "G:6:6", "G:18:78")
        ),
        TopicAnchor(
            triggers = listOf("parent", "mother", "father", "mom", "dad", "family", "elder", "माता", "पिता", "माँ", "परिवार"),
            searchTerms = listOf("parents", "mother", "father", "kindness", "माता", "पिता"),
            quranIds = listOf("Q:17:23", "Q:17:24", "Q:31:14", "Q:46:15", "Q:4:36", "Q:2:83"),
            gitaIds = listOf("G:17:14", "G:17:15", "G:16:2", "G:16:3", "G:13:7", "G:12:13")
        ),
        TopicAnchor(
            triggers = listOf("career", "work", "job", "confus", "purpose", "decision", "choice", "dilemma", "duty", "करियर", "काम", "कर्तव्य", "उलझन"),
            searchTerms = listOf("duty", "work", "wisdom", "counsel", "action", "karma", "guide"),
            quranIds = listOf("Q:3:159", "Q:42:38", "Q:2:286", "Q:94:7", "Q:94:8", "Q:28:26"),
            gitaIds = listOf("G:2:47", "G:3:19", "G:3:35", "G:18:45", "G:18:47", "G:18:63")
        ),
        TopicAnchor(
            triggers = listOf("fear", "afraid", "anxi", "worry", "panic", "scared", "stress", "डर", "भय", "चिंता"),
            searchTerms = listOf("fear", "grief", "peace", "tranquil", "heart", "भय", "शांति"),
            quranIds = listOf("Q:13:28", "Q:2:62", "Q:9:40", "Q:3:173", "Q:65:3", "Q:2:286"),
            gitaIds = listOf("G:2:56", "G:4:10", "G:18:66", "G:12:15", "G:16:1", "G:6:22")
        ),
        TopicAnchor(
            triggers = listOf("humiliat", "insult", "bully", "mock", "disrespect", "injustice", "unfair", "अपमान", "अन्याय"),
            searchTerms = listOf("mock", "pardon", "justice", "patient", "peace", "insult", "क्षमा"),
            quranIds = listOf("Q:25:63", "Q:41:34", "Q:42:40", "Q:4:135", "Q:5:8", "Q:49:11"),
            gitaIds = listOf("G:6:7", "G:12:13", "G:12:18", "G:14:24", "G:16:2", "G:16:3")
        ),
        TopicAnchor(
            triggers = listOf("good life", "meaning", "happiness", "peace", "content", "purpose of life", "अच्छा जीवन", "शांति", "सुख"),
            searchTerms = listOf("peace", "righteous", "good", "content", "tranquil", "wisdom"),
            quranIds = listOf("Q:16:97", "Q:13:28", "Q:2:177", "Q:28:77", "Q:103:1", "Q:103:2", "Q:103:3"),
            gitaIds = listOf("G:2:64", "G:2:70", "G:2:71", "G:5:21", "G:6:22", "G:12:13", "G:12:14")
        ),
        TopicAnchor(
            triggers = listOf("patience", "patient", "hardship", "suffer", "trial", "grief", "sad", "धैर्य", "सब्र", "दुख"),
            searchTerms = listOf("patience", "patient", "persever", "steadfast", "ease", "धैर्य"),
            quranIds = listOf("Q:2:153", "Q:2:155", "Q:2:156", "Q:3:200", "Q:39:10", "Q:94:5", "Q:94:6"),
            gitaIds = listOf("G:2:14", "G:2:15", "G:2:56", "G:12:14", "G:16:3", "G:18:33")
        ),
        TopicAnchor(
            triggers = listOf("charity", "donate", "help", "generous", "poor", "needy", "दान", "मदद", "दया"),
            searchTerms = listOf("charity", "spend", "poor", "needy", "orphan", "give", "दान"),
            quranIds = listOf("Q:2:261", "Q:2:267", "Q:2:274", "Q:57:18", "Q:76:8", "Q:90:14", "Q:90:15"),
            gitaIds = listOf("G:17:20", "G:17:21", "G:17:22", "G:16:1", "G:3:13", "G:18:5")
        ),
        TopicAnchor(
            triggers = listOf("greed", "material", "attachment", "possess", "ego", "pride", "arrogant", "लालच", "लोभ", "अहंकार"),
            searchTerms = listOf("greed", "pride", "arrogant", "humble", "covet", "wealth", "अहंकार"),
            quranIds = listOf("Q:31:18", "Q:17:37", "Q:102:1", "Q:102:2", "Q:57:20", "Q:4:36"),
            gitaIds = listOf("G:16:21", "G:2:71", "G:12:13", "G:13:7", "G:16:4", "G:18:53")
        ),
        TopicAnchor(
            triggers = listOf("forgiv", "mercy", "compassion", "kind", "pardon", "क्षमा", "माफ", "दया", "करुणा"),
            searchTerms = listOf("forgive", "pardon", "mercy", "compassion", "kind", "क्षमा"),
            quranIds = listOf("Q:24:22", "Q:42:43", "Q:7:199", "Q:3:134", "Q:41:34", "Q:16:90"),
            gitaIds = listOf("G:16:2", "G:16:3", "G:12:13", "G:12:14", "G:10:4", "G:10:5")
        )
    )

    suspend fun retrieveForGuidance(userQuery: String): SearchResultsBundle = withContext(Dispatchers.IO) {
        val normalized = userQuery.lowercase().trim()
        val matchedAnchors = topicAnchors.filter { anchor ->
            anchor.triggers.any { normalized.contains(it) }
        }

        val anchorQuranIds = matchedAnchors.flatMap { it.quranIds }.distinct()
        val anchorGitaIds = matchedAnchors.flatMap { it.gitaIds }.distinct()

        val surahMap = quranDao.getAllSurahs().associateBy { it.number }
        val chapterMap = gitaDao.getAllChapters().associateBy { it.number }

        val quranResults = linkedMapOf<String, VerifiedQuranVerse>()
        val gitaResults = linkedMapOf<String, VerifiedGitaVerse>()

        if (anchorQuranIds.isNotEmpty()) {
            quranDao.getVersesByIds(anchorQuranIds).forEach { verse ->
                quranResults[verse.id] = VerifiedQuranVerse(verse, surahMap[verse.surahNumber])
            }
        }
        if (anchorGitaIds.isNotEmpty()) {
            gitaDao.getVersesByIds(anchorGitaIds).forEach { verse ->
                gitaResults[verse.id] = VerifiedGitaVerse(verse, chapterMap[verse.chapterNumber])
            }
        }

        // Also run keyword search across Room for user query tokens + anchor search terms when needed
        val tokens = (normalized
            .split(Regex("[\\s,.;:!?\"'()]+"))
            .filter { it.length >= 3 && it !in stopWords } +
            matchedAnchors.flatMap { it.searchTerms })
            .distinct()
            .take(if (quranResults.size >= 4 && gitaResults.size >= 4) 2 else 4)

        for (token in tokens) {
            if (quranResults.size >= 8 && gitaResults.size >= 8) break
            if (quranResults.size < 8) {
                quranDao.searchVerses(token, limit = 5, offset = 0).forEach { verse ->
                    if (quranResults.size < 8 && !quranResults.containsKey(verse.id)) {
                        quranResults[verse.id] = VerifiedQuranVerse(verse, surahMap[verse.surahNumber])
                    }
                }
            }
            if (gitaResults.size < 8) {
                gitaDao.searchVerses(token, limit = 5, offset = 0).forEach { verse ->
                    if (gitaResults.size < 8 && !gitaResults.containsKey(verse.id)) {
                        gitaResults[verse.id] = VerifiedGitaVerse(verse, chapterMap[verse.chapterNumber])
                    }
                }
            }
        }

        SearchResultsBundle(
            quranResults = quranResults.values.toList(),
            gitaResults = gitaResults.values.toList(),
            expandedTerms = tokens
        )
    }

    suspend fun smartSearch(
        rawQuery: String,
        scriptureFilter: ScriptureFilter,
        languageFilter: SearchLanguageFilter,
        limitPerSource: Int = 40
    ): SearchResultsBundle = withContext(Dispatchers.IO) {
        val trimmed = rawQuery.trim()
        if (trimmed.isBlank()) {
            return@withContext SearchResultsBundle(emptyList(), emptyList(), emptyList())
        }

        val normalized = trimmed.lowercase()
        val matchedAnchors = topicAnchors.filter { anchor ->
            anchor.triggers.any { normalized.contains(it) }
        }
        val queryTokens = normalized
            .split(Regex("[\\s,.;:!?\"'()]+"))
            .filter { it.length >= 2 && it !in stopWords }
            .distinct()

        val searchTerms = (listOf(trimmed) + queryTokens + matchedAnchors.flatMap { it.searchTerms })
            .distinct()
            .take(8)

        val surahMap = quranDao.getAllSurahs().associateBy { it.number }
        val chapterMap = gitaDao.getAllChapters().associateBy { it.number }

        val quranOut = linkedMapOf<String, VerifiedQuranVerse>()
        val gitaOut = linkedMapOf<String, VerifiedGitaVerse>()

        if (scriptureFilter == ScriptureFilter.BOTH || scriptureFilter == ScriptureFilter.QURAN) {
            // Check exact reference like "2:286"
            val refMatch = Regex("^(\\d{1,3}):(\\d{1,3})$").find(trimmed)
            if (refMatch != null) {
                val s = refMatch.groupValues[1].toIntOrNull()
                val v = refMatch.groupValues[2].toIntOrNull()
                if (s != null && v != null) {
                    quranDao.getVerseById("Q:$s:$v")?.let {
                        quranOut[it.id] = VerifiedQuranVerse(it, surahMap[it.surahNumber])
                    }
                }
            }
            val anchorIds = matchedAnchors.flatMap { it.quranIds }.distinct()
            if (anchorIds.isNotEmpty()) {
                quranDao.getVersesByIds(anchorIds).forEach {
                    quranOut[it.id] = VerifiedQuranVerse(it, surahMap[it.surahNumber])
                }
            }
            for (term in searchTerms) {
                if (quranOut.size >= limitPerSource) break
                val candidates = quranDao.searchVerses(term, limit = limitPerSource, offset = 0)
                candidates.filter { verse ->
                    when (languageFilter) {
                        SearchLanguageFilter.ALL -> true
                        SearchLanguageFilter.ENGLISH -> verse.englishText.contains(term, ignoreCase = true) ||
                            matchedAnchors.any { term in it.searchTerms }
                        SearchLanguageFilter.HINDI -> verse.hindiText.contains(term, ignoreCase = true) ||
                            matchedAnchors.any { term in it.searchTerms }
                        SearchLanguageFilter.ORIGINAL -> verse.arabicText.contains(term, ignoreCase = true) ||
                            verse.transliteration.contains(term, ignoreCase = true)
                    }
                }.forEach {
                    if (quranOut.size < limitPerSource) {
                        quranOut[it.id] = VerifiedQuranVerse(it, surahMap[it.surahNumber])
                    }
                }
            }
        }

        if (scriptureFilter == ScriptureFilter.BOTH || scriptureFilter == ScriptureFilter.GITA) {
            val refMatch = Regex("^(\\d{1,2}):(\\d{1,2})$").find(trimmed)
            if (refMatch != null) {
                val c = refMatch.groupValues[1].toIntOrNull()
                val v = refMatch.groupValues[2].toIntOrNull()
                if (c != null && v != null) {
                    gitaDao.getVerseById("G:$c:$v")?.let {
                        gitaOut[it.id] = VerifiedGitaVerse(it, chapterMap[it.chapterNumber])
                    }
                }
            }
            val anchorIds = matchedAnchors.flatMap { it.gitaIds }.distinct()
            if (anchorIds.isNotEmpty()) {
                gitaDao.getVersesByIds(anchorIds).forEach {
                    gitaOut[it.id] = VerifiedGitaVerse(it, chapterMap[it.chapterNumber])
                }
            }
            for (term in searchTerms) {
                if (gitaOut.size >= limitPerSource) break
                val candidates = gitaDao.searchVerses(term, limit = limitPerSource, offset = 0)
                candidates.filter { verse ->
                    when (languageFilter) {
                        SearchLanguageFilter.ALL -> true
                        SearchLanguageFilter.ENGLISH -> verse.englishText.contains(term, ignoreCase = true) ||
                            matchedAnchors.any { term in it.searchTerms }
                        SearchLanguageFilter.HINDI -> verse.hindiText.contains(term, ignoreCase = true) ||
                            matchedAnchors.any { term in it.searchTerms }
                        SearchLanguageFilter.ORIGINAL -> verse.sanskritText.contains(term, ignoreCase = true) ||
                            verse.transliteration.contains(term, ignoreCase = true)
                    }
                }.forEach {
                    if (gitaOut.size < limitPerSource) {
                        gitaOut[it.id] = VerifiedGitaVerse(it, chapterMap[it.chapterNumber])
                    }
                }
            }
        }

        SearchResultsBundle(
            quranResults = quranOut.values.toList(),
            gitaResults = gitaOut.values.toList(),
            expandedTerms = searchTerms
        )
    }

    suspend fun hydrateQuranVerses(ids: List<String>): List<VerifiedQuranVerse> = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext emptyList()
        val surahMap = quranDao.getAllSurahs().associateBy { it.number }
        val verseMap = quranDao.getVersesByIds(ids).associateBy { it.id }
        ids.mapNotNull { id -> verseMap[id]?.let { VerifiedQuranVerse(it, surahMap[it.surahNumber]) } }
    }

    suspend fun hydrateGitaVerses(ids: List<String>): List<VerifiedGitaVerse> = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext emptyList()
        val chapterMap = gitaDao.getAllChapters().associateBy { it.number }
        val verseMap = gitaDao.getVersesByIds(ids).associateBy { it.id }
        ids.mapNotNull { id -> verseMap[id]?.let { VerifiedGitaVerse(it, chapterMap[it.chapterNumber]) } }
    }
}
