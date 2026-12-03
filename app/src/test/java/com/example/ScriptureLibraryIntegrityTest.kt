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

    private inline fun forEachFlatJsonObject(
        json: String,
        arrayKey: String,
        onObject: (Map<String, String>) -> Unit
    ) {
        val marker = "\"$arrayKey\":["
        val idx = json.indexOf(marker)
        require(idx >= 0) { "Section $arrayKey not found" }

        var i = idx + marker.length
        val n = json.length
        val reusableMap = HashMap<String, String>(12)

        while (i < n) {
            val ch = json[i]
            if (ch == ']') break
            if (ch == '{') {
                reusableMap.clear()
                i++
                while (i < n && json[i] != '}') {
                    while (i < n && (json[i].isWhitespace() || json[i] == ',')) i++
                    if (i < n && json[i] == '}') break
                    if (json[i] == '"') {
                        val (key, afterKey) = readJsonString(json, i)
                        i = afterKey
                        while (i < n && (json[i].isWhitespace() || json[i] == ':')) i++
                        val (value, afterVal) = if (i < n && json[i] == '"') {
                            readJsonString(json, i)
                        } else {
                            val start = i
                            while (i < n && json[i] != ',' && json[i] != '}') i++
                            json.substring(start, i).trim() to i
                        }
                        reusableMap[key] = value
                        i = afterVal
                    } else {
                        i++
                    }
                }
                if (reusableMap.isNotEmpty()) onObject(reusableMap)
            }
            i++
        }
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

    @Test
    fun `quran asset contains all 114 surahs and 6236 complete verses and valid wisdom refs`() {
        val text = resolveAssetFile("quran_complete.json").readText(Charsets.UTF_8)

        val surahNums = HashSet<Int>(128)
        forEachFlatJsonObject(text, "surahs") { s ->
            s["number"]?.toIntOrNull()?.let { surahNums.add(it) }
        }
        assertEquals(114, surahNums.size)
        assertTrue((1..114).all { it in surahNums })

        val distinctIds = HashSet<String>(8192)
        var verseCount = 0
        forEachFlatJsonObject(text, "verses") { v ->
            verseCount++
            distinctIds.add("Q:${v["s"]}:${v["v"]}")
            assertTrue("Empty ar in Q:${v["s"]}:${v["v"]}", !v["ar"].isNullOrBlank())
            assertTrue("Empty tr in Q:${v["s"]}:${v["v"]}", !v["tr"].isNullOrBlank())
            assertTrue("Empty en in Q:${v["s"]}:${v["v"]}", !v["en"].isNullOrBlank())
            assertTrue("Empty hi in Q:${v["s"]}:${v["v"]}", !v["hi"].isNullOrBlank())
        }
        assertEquals(6236, verseCount)
        assertEquals(6236, distinctIds.size)

        assertEquals(15, CommonWisdomCatalog.topics.size)
        for (topic in CommonWisdomCatalog.topics) {
            assertTrue(topic.quranIds.isNotEmpty())
            assertTrue("Missing Quran ID in topic ${topic.id}", topic.quranIds.all { it in distinctIds })
        }
        for (day in 1..20) {
            val spec = DailyWisdomCatalog.specForDate(LocalDate.of(2026, 3, day))
            assertTrue("Missing Daily Quran ID: ${spec.quranId}", spec.quranId in distinctIds)
        }
    }

    @Test
    fun `gita asset contains all 18 chapters and 700 complete verses and valid wisdom refs`() {
        val text = resolveAssetFile("gita_complete.json").readText(Charsets.UTF_8)

        val chapterCounts = HashMap<Int, Int>(24)
        forEachFlatJsonObject(text, "chapters") { c ->
            val num = c["number"]?.toIntOrNull() ?: 0
            val count = c["versesCount"]?.toIntOrNull() ?: 0
            chapterCounts[num] = count
        }
        assertEquals(18, chapterCounts.size)
        assertTrue((1..18).all { it in chapterCounts.keys })
        assertEquals(34, chapterCounts[13])
        assertEquals(700, chapterCounts.values.sum())

        val distinctIds = HashSet<String>(1024)
        var verseCount = 0
        forEachFlatJsonObject(text, "verses") { v ->
            verseCount++
            distinctIds.add("G:${v["c"]}:${v["v"]}")
            assertTrue("Empty sa in G:${v["c"]}:${v["v"]}", !v["sa"].isNullOrBlank())
            assertTrue("Empty tr in G:${v["c"]}:${v["v"]}", !v["tr"].isNullOrBlank())
            assertTrue("Empty en in G:${v["c"]}:${v["v"]}", !v["en"].isNullOrBlank())
            assertTrue("Empty hi in G:${v["c"]}:${v["v"]}", !v["hi"].isNullOrBlank())
        }
        assertEquals(700, verseCount)
        assertEquals(700, distinctIds.size)

        for (topic in CommonWisdomCatalog.topics) {
            assertTrue(topic.titleEn.isNotBlank() && topic.titleHi.isNotBlank())
            assertTrue(topic.principleEn.isNotBlank() && topic.principleHi.isNotBlank())
            assertTrue(topic.differencesEn.isNotBlank() && topic.differencesHi.isNotBlank())
            assertTrue(topic.modernRelevanceEn.isNotBlank() && topic.modernRelevanceHi.isNotBlank())
            assertTrue(topic.gitaIds.isNotEmpty())
            assertTrue("Missing Gita ID in topic ${topic.id}", topic.gitaIds.all { it in distinctIds })
        }
        for (day in 1..20) {
            val spec = DailyWisdomCatalog.specForDate(LocalDate.of(2026, 3, day))
            assertTrue("Missing Daily Gita ID: ${spec.gitaId}", spec.gitaId in distinctIds)
            assertTrue(spec.reflectionEn.isNotBlank() && spec.reflectionHi.isNotBlank())
            assertTrue(spec.lessonEn.isNotBlank() && spec.lessonHi.isNotBlank())
        }
    }
}
