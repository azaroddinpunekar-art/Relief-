package com.example.ai

import android.util.Log
import com.example.data.preferences.AppLanguage
import com.example.data.repository.ScriptureRetriever
import com.example.data.repository.VerifiedGitaVerse
import com.example.data.repository.VerifiedQuranVerse
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class GuidanceResponse(
    val id: String = UUID.randomUUID().toString(),
    val question: String,
    val understanding: String,
    val quranSummary: String,
    val quranVerses: List<VerifiedQuranVerse>,
    val gitaSummary: String,
    val gitaVerses: List<VerifiedGitaVerse>,
    val commonWisdom: String,
    val philosophicalDifferences: String,
    val practicalActions: List<String>,
    val reflectionQuestion: String,
    val safetyNotice: String?,
    val createdAtMillis: Long = System.currentTimeMillis()
)

class AskReliefAiRepository(
    private val retriever: ScriptureRetriever
) {
    private val guidanceSchema = Schema.obj(
        properties = mapOf(
            "understanding" to Schema.string(
                description = "A brief, empathetic identification of the user's real-life situation (2-3 sentences)."
            ),
            "quranSummary" to Schema.string(
                description = "Concise explanation of the Quranic perspective based strictly on selected verified verse IDs, or an honest note if none match."
            ),
            "quranVerseIds" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 exact verse IDs (e.g., Q:2:286) selected ONLY from the provided verified Quran candidate list."
            ),
            "gitaSummary" to Schema.string(
                description = "Concise explanation of the Bhagavad Gita perspective based strictly on selected verified verse IDs, or an honest note if none match."
            ),
            "gitaVerseIds" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 exact verse IDs (e.g., G:2:47) selected ONLY from the provided verified Gita candidate list."
            ),
            "commonWisdom" to Schema.string(
                description = "Genuine shared ethical or spiritual guidance supported by the selected verses without forcing false equivalence."
            ),
            "philosophicalDifferences" to Schema.string(
                description = "Brief respectful note on any meaningful difference in theological or philosophical framing where relevant."
            ),
            "practicalActions" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 concrete, realistic actions for everyday life."
            ),
            "reflectionQuestion" to Schema.string(
                description = "One meaningful open-ended question encouraging independent reflection."
            ),
            "safetyNotice" to Schema.string(
                description = "Practical safety or professional help notice ONLY for medical, self-harm, abuse, legal, or acute financial emergency; otherwise null.",
                nullable = true
            )
        ),
        optionalProperties = listOf("safetyNotice", "philosophicalDifferences")
    )

    private val systemPrompt = content {
        text(
            """
            You are RELIEF, a calm, scholarly, neutral spiritual wisdom guide grounded exclusively in The Holy Quran and The Bhagavad Gita.
            STRICT RULES:
            1. NEVER invent, paraphrase as scripture, or fabricate any verse text, Surah name, chapter number, or verse number.
            2. You may ONLY cite verse IDs from the VERIFIED CANDIDATE VERSES provided in the prompt (e.g. "Q:2:286", "G:2:47"). If none apply directly, return an empty array for that scripture and say so honestly.
            3. Treat both scriptures with equal dignity and respect. Never promote superiority, hostility, or discrimination.
            4. Clearly distinguish AI reflection from original scripture. Never issue formal religious rulings or claim to replace scholars.
            5. Never force similarity where traditions differ; explain genuine ethical parallels alongside respectful differences.
            6. If the user mentions medical symptoms, severe distress/self-harm, abuse, legal trouble, or acute financial emergency, populate "safetyNotice" with compassionate guidance to seek qualified professional or emergency help alongside spiritual reflection.
            7. Respond concisely in the requested UI_LANGUAGE (English or Hindi) using warm, clear, accessible wording.
            """.trimIndent()
        )
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                maxOutputTokens = 1400
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
                responseMimeType = "application/json"
                responseSchema = guidanceSchema
            },
            systemInstruction = systemPrompt
        )
    }

    private val fastFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                maxOutputTokens = 1400
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
                responseMimeType = "application/json"
                responseSchema = guidanceSchema
            },
            systemInstruction = systemPrompt
        )
    }

    suspend fun askGuidance(
        question: String,
        language: AppLanguage,
        conversationContext: List<Pair<String, String>> = emptyList()
    ): GuidanceResponse = withContext(Dispatchers.IO) {
        val retrieved = retriever.retrieveForGuidance(question)
        val quranCandidates = retrieved.quranResults.take(6)
        val gitaCandidates = retrieved.gitaResults.take(6)

        val quranCandidateMap = quranCandidates.associateBy { it.verse.id }
        val gitaCandidateMap = gitaCandidates.associateBy { it.verse.id }

        val candidatesPrompt = buildString {
            appendLine("UI_LANGUAGE: ${if (language == AppLanguage.HINDI) "Hindi (हिन्दी)" else "English"}")
            if (conversationContext.isNotEmpty()) {
                appendLine("\nRECENT CONTEXT:")
                conversationContext.takeLast(2).forEach { (q, u) ->
                    appendLine("- Q: ${q.take(160)}")
                    appendLine("  Summary: ${u.take(200)}")
                }
            }
            appendLine("\nUSER SITUATION:")
            appendLine(question)
            appendLine("\nVERIFIED QURAN CANDIDATES (Select ONLY from these IDs):")
            if (quranCandidates.isEmpty()) {
                appendLine("(None matched)")
            } else {
                quranCandidates.forEach { item ->
                    val excerpt = when (language) {
                        AppLanguage.HINDI -> item.verse.hindiText
                        AppLanguage.ENGLISH -> item.verse.englishText
                    }.take(320)
                    appendLine("- ${item.verse.id} | ${item.referenceEn}: $excerpt")
                }
            }
            appendLine("\nVERIFIED BHAGAVAD GITA CANDIDATES (Select ONLY from these IDs):")
            if (gitaCandidates.isEmpty()) {
                appendLine("(None matched)")
            } else {
                gitaCandidates.forEach { item ->
                    val excerpt = when (language) {
                        AppLanguage.HINDI -> item.verse.hindiText
                        AppLanguage.ENGLISH -> item.verse.englishText
                    }.take(320)
                    appendLine("- ${item.verse.id} | ${item.referenceEn}: $excerpt")
                }
            }
        }

        val rawJson = try {
            streamJsonResponse(primaryModel, candidatesPrompt, PRIMARY_TIMEOUT_MS)
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Primary model gemini-3.8-flash timed out after ${PRIMARY_TIMEOUT_MS}ms; retrying with gemini-3.5-flash-lite", e)
            try {
                streamJsonResponse(fastFallbackModel, candidatesPrompt, FALLBACK_TIMEOUT_MS)
            } catch (fallbackTimeout: TimeoutCancellationException) {
                Log.e(TAG, "Guidance generation timed out on both primary and fallback models", fallbackTimeout)
                throw IllegalStateException(
                    if (language == AppLanguage.HINDI) "अनुरोध का समय समाप्त हो गया। कृपया इंटरनेट जांचें और पुनः प्रयास करें।"
                    else "Guidance request timed out. Please check your connection and try again."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI guidance generation failed", e)
            throw e
        }

        val json = JSONObject(rawJson)
        val understanding = json.optString("understanding").trim()
        val quranSummary = json.optString("quranSummary").trim()
        val gitaSummary = json.optString("gitaSummary").trim()
        val commonWisdom = json.optString("commonWisdom").trim()
        val philosophicalDifferences = json.optString("philosophicalDifferences").trim()
        val reflectionQuestion = json.optString("reflectionQuestion").trim()
        val safetyNotice = json.optString("safetyNotice").takeIf {
            it.isNotBlank() && !it.equals("null", ignoreCase = true)
        }

        val selectedQuranIds = jsonArrayToList(json.optJSONArray("quranVerseIds"))
            .filter { quranCandidateMap.containsKey(it) }
            .distinct()
            .take(3)

        val selectedGitaIds = jsonArrayToList(json.optJSONArray("gitaVerseIds"))
            .filter { gitaCandidateMap.containsKey(it) }
            .distinct()
            .take(3)

        // Hydrate strictly from verified Room database objects
        val verifiedQuranVerses = selectedQuranIds.mapNotNull { quranCandidateMap[it] }
        val verifiedGitaVerses = selectedGitaIds.mapNotNull { gitaCandidateMap[it] }

        val actions = jsonArrayToList(json.optJSONArray("practicalActions"))
            .filter { it.isNotBlank() }
            .take(5)

        GuidanceResponse(
            question = question,
            understanding = understanding,
            quranSummary = quranSummary,
            quranVerses = verifiedQuranVerses,
            gitaSummary = gitaSummary,
            gitaVerses = verifiedGitaVerses,
            commonWisdom = commonWisdom,
            philosophicalDifferences = philosophicalDifferences,
            practicalActions = actions,
            reflectionQuestion = reflectionQuestion,
            safetyNotice = safetyNotice
        )
    }

    private suspend fun streamJsonResponse(
        model: GenerativeModel,
        prompt: String,
        timeoutMs: Long
    ): String {
        val accumulated = StringBuilder()
        withTimeout(timeoutMs) {
            model.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { accumulated.append(it) }
            }
        }
        val text = accumulated.toString().trim()
        if (text.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }
        return text
    }

    private fun jsonArrayToList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { idx ->
            array.optString(idx)?.takeIf { it.isNotBlank() }
        }
    }

    private companion object {
        const val TAG = "AskReliefAiRepo"
        const val PRIMARY_TIMEOUT_MS = 35_000L
        const val FALLBACK_TIMEOUT_MS = 25_000L
    }
}
