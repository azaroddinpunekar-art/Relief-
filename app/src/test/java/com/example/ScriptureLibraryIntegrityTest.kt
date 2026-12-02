package com.example

import com.example.data.wisdom.CommonWisdomCatalog
import com.example.data.wisdom.DailyWisdomCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class ScriptureLibraryIntegrityTest {

    private fun resolveAssetFile(name: String): File {
        val candidates = listOf(
            File("src/main/assets/$name"),
            File("app/src/main/assets/$name")
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Asset file not found: $name from cwd=${File(".").absolutePath}")
    }

    private fun parseFlatJsonObjects(sectionSlice: String): List<Map<String, String>> {
        val out = mutableListOf<Map<String, String>>()
        var i = 0
        val n = sectionSlice.length
        while (i < n) {
            if (sectionSlice[i] == '{') {
                val map = linkedMapOf<String, String>()
                i++
                while (i < n && sectionSlice[i] != '}') {
                    while (i < n && (sectionSlice[i].isWhitespace() || sectionSlice[i] == ',')) i++
                    if (i < n && sectionSlice[i] == '}') break
                    if (sectionSlice[i] == '"') {
                        val (key, afterKey) = readJsonString(sectionSlice, i)
                        i = afterKey
                        while (i < n && (sectionSlice[i].isWhitespace() || sectionSlice[i] == ':')) i++
                        val (value, afterVal) = if (i < n && sectionSlice[i] == '"') {
                            readJsonString(sectionSlice, i)
                        } else {
                            val start = i
                            while (i < n && sectionSlice[i] != ',' && sectionSlice[i] != '}') i++
                            sectionSlice.substring(start, i).trim() to i
                        }
                        map[key] = value
                        i = afterVal
                    } else {
                        i++
                    }
                }
                if (map.isNotEmpty()) out.add(map)
            }
            i++
        }
        return out
    }

    private fun readJsonString(src: String, startQuote: Int): Pair<String, Int> {
        val sb = StringBuilder()
        var i = startQuote + 1
        while (i < src.length) {
            val c = src[i]
            if (c == '\\' && i + 1 < src.length) {
                sb.append(src[i + 1])
                i += 2
            } else if (c == '"') {
                return sb.toString() to (i + 1)
            } else {
                sb.append(c)
                i++
            }
        }
        return sb.toString() to i
    }

    private fun extractArraySection(json: String, key: String): String {
        val marker = "\"$key\":["
        val idx = json.indexOf(marker)
        require(idx >= 0) { "Section $key not found" }
        var depth = 0
        var inString = false
        var i = idx + marker.length - 1
        while (i < json.length) {
            val c = json[i]
            if (c == '\\' && inString) {
                i += 2
                continue
            }
            if (c == '"') inString = !inString
            else if (!inString) {
                if (c == '[') depth++
                else if (c == ']') {
                    depth--
                    if (depth == 0) return json.substring(idx + marker.length - 1, i + 1)
                }
            }
            i++
        }
        error("Unterminated array section $key")
    }

    @Test
    fun `quran asset contains all 114 surahs and 6236 complete verses`() {
        val text = resolveAssetFile("quran_complete.json").readText(Charsets.UTF_8)
        val surahs = parseFlatJsonObjects(extractArraySection(text, "surahs"))
        val verses = parseFlatJsonObjects(extractArraySection(text, "verses"))

        assertEquals(114, surahs.size)
        val surahNums = surahs.mapNotNull { it["number"]?.toIntOrNull() }.toSet()
        assertEquals(114, surahNums.size)
        assertTrue((1..114).all { it in surahNums })

        assertEquals(6236, verses.size)
        val distinctIds = verses.map { "Q:${it["s"]}:${it["v"]}" }.toSet()
        assertEquals(6236, distinctIds.size)
        assertTrue(verses.all { v ->
            !v["ar"].isNullOrBlank() &&
                !v["tr"].isNullOrBlank() &&
                !v["en"].isNullOrBlank() &&
                !v["hi"].isNullOrBlank()
        })
    }

    @Test
    fun `gita asset contains all 18 chapters and 700 complete verses`() {
        val text = resolveAssetFile("gita_complete.json").readText(Charsets.UTF_8)
        val chapters = parseFlatJsonObjects(extractArraySection(text, "chapters"))
        val verses = parseFlatJsonObjects(extractArraySection(text, "verses"))

        assertEquals(18, chapters.size)
        val chapterCounts = chapters.associate {
            (it["number"]?.toIntOrNull() ?: 0) to (it["versesCount"]?.toIntOrNull() ?: 0)
        }
        assertTrue((1..18).all { it in chapterCounts.keys })
        assertEquals(34, chapterCounts[13])
        assertEquals(700, chapterCounts.values.sum())

        assertEquals(700, verses.size)
        val distinctIds = verses.map { "G:${it["c"]}:${it["v"]}" }.toSet()
        assertEquals(700, distinctIds.size)
        assertTrue(verses.all { v ->
            !v["sa"].isNullOrBlank() &&
                !v["tr"].isNullOrBlank() &&
                !v["en"].isNullOrBlank() &&
                !v["hi"].isNullOrBlank()
        })
    }

    @Test
    fun `all 15 common wisdom topics and daily wisdom reference valid verses`() {
        val qText = resolveAssetFile("quran_complete.json").readText(Charsets.UTF_8)
        val gText = resolveAssetFile("gita_complete.json").readText(Charsets.UTF_8)

        val qIds = parseFlatJsonObjects(extractArraySection(qText, "verses"))
            .map { "Q:${it["s"]}:${it["v"]}" }
            .toSet()
        val gIds = parseFlatJsonObjects(extractArraySection(gText, "verses"))
            .map { "G:${it["c"]}:${it["v"]}" }
            .toSet()

        assertEquals(15, CommonWisdomCatalog.topics.size)
        for (topic in CommonWisdomCatalog.topics) {
            assertTrue(topic.titleEn.isNotBlank() && topic.titleHi.isNotBlank())
            assertTrue(topic.principleEn.isNotBlank() && topic.principleHi.isNotBlank())
            assertTrue(topic.differencesEn.isNotBlank() && topic.differencesHi.isNotBlank())
            assertTrue(topic.modernRelevanceEn.isNotBlank() && topic.modernRelevanceHi.isNotBlank())
            assertTrue(topic.quranIds.isNotEmpty())
            assertTrue(topic.gitaIds.isNotEmpty())
            assertTrue("Missing Quran ID in topic ${topic.id}", topic.quranIds.all { it in qIds })
            assertTrue("Missing Gita ID in topic ${topic.id}", topic.gitaIds.all { it in gIds })
        }

        for (day in 1..20) {
            val spec = DailyWisdomCatalog.specForDate(LocalDate.of(2026, 3, day))
            assertTrue("Missing Daily Quran ID: ${spec.quranId}", spec.quranId in qIds)
            assertTrue("Missing Daily Gita ID: ${spec.gitaId}", spec.gitaId in gIds)
            assertTrue(spec.reflectionEn.isNotBlank() && spec.reflectionHi.isNotBlank())
            assertTrue(spec.lessonEn.isNotBlank() && spec.lessonHi.isNotBlank())
        }
    }
}
