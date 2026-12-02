package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeDocId(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9_:\\-]"), "_").take(128).ifBlank { "doc" }
    }

    fun observeBookmarks(userId: String): Flow<List<CloudBookmarkDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Mismatched authenticated UID" }
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudBookmarkDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAiConversations(userId: String): Flow<List<CloudAiConversationDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Mismatched authenticated UID" }
        val path = "users/$uid/ai_conversations"
        emitAll(
            db.collection("users").document(uid).collection("ai_conversations")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudAiConversationDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeReadingHistory(userId: String): Flow<List<CloudReadingHistoryDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Mismatched authenticated UID" }
        val path = "users/$uid/reading_history"
        emitAll(
            db.collection("users").document(uid).collection("reading_history")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudReadingHistoryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertUserProfile(
        displayName: String?,
        email: String?,
        preferredLanguage: String,
        fontScale: Float,
        themeMode: String,
        lastQuranSurah: Int,
        lastQuranVerse: Int,
        lastGitaChapter: Int,
        lastGitaVerse: Int
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            val lang = if (preferredLanguage in listOf("en", "hi")) preferredLanguage else "en"
            val theme = if (themeMode in listOf("system", "light", "dark")) themeMode else "system"
            val safeScale = fontScale.toDouble().coerceIn(0.85, 1.45)

            if (!existing.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    displayName?.take(120)?.let { put("displayName", it) }
                    email?.take(254)?.let { put("email", it) }
                    put("preferredLanguage", lang)
                    put("fontScale", safeScale)
                    put("themeMode", theme)
                    put("lastQuranSurah", lastQuranSurah.coerceIn(1, 114).toLong())
                    put("lastQuranVerse", lastQuranVerse.coerceIn(1, 286).toLong())
                    put("lastGitaChapter", lastGitaChapter.coerceIn(1, 18).toLong())
                    put("lastGitaVerse", lastGitaVerse.coerceIn(1, 78).toLong())
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val updates = buildMap<String, Any> {
                    displayName?.take(120)?.let { put("displayName", it) }
                    email?.take(254)?.let { put("email", it) }
                    put("preferredLanguage", lang)
                    put("fontScale", safeScale)
                    put("themeMode", theme)
                    put("lastQuranSurah", lastQuranSurah.coerceIn(1, 114).toLong())
                    put("lastQuranVerse", lastQuranVerse.coerceIn(1, 286).toLong())
                    put("lastGitaChapter", lastGitaChapter.coerceIn(1, 18).toLong())
                    put("lastGitaVerse", lastGitaVerse.coerceIn(1, 78).toLong())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveBookmark(
        verseKey: String,
        scriptureType: String,
        referenceTitle: String,
        originalText: String,
        transliteration: String,
        englishText: String,
        hindiText: String,
        note: String = ""
    ): Result<Unit> {
        var docPath = "users/unknown/bookmarks"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(verseKey)
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "verseKey" to verseKey.take(32),
                    "scriptureType" to if (scriptureType == "GITA") "GITA" else "QURAN",
                    "referenceTitle" to referenceTitle.take(160),
                    "originalText" to originalText.take(6000),
                    "transliteration" to transliteration.take(6000),
                    "englishText" to englishText.take(6000),
                    "hindiText" to hindiText.take(6000),
                    "note" to note.take(1000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "note" to note.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBookmark(verseKey: String): Result<Unit> {
        var docPath = "users/unknown/bookmarks"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(verseKey)
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordReadingHistory(
        scriptureType: String,
        chapterOrSurah: Int,
        verseNumber: Int,
        title: String
    ): Result<Unit> {
        var docPath = "users/unknown/reading_history"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId("${scriptureType}_${chapterOrSurah}_$verseNumber")
            val docRef = db.collection("users").document(uid).collection("reading_history").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "scriptureType" to if (scriptureType == "GITA") "GITA" else "QURAN",
                    "chapterOrSurah" to chapterOrSurah.coerceIn(1, 114).toLong(),
                    "verseNumber" to verseNumber.coerceIn(1, 286).toLong(),
                    "title" to title.take(180),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "chapterOrSurah" to chapterOrSurah.coerceIn(1, 114).toLong(),
                        "verseNumber" to verseNumber.coerceIn(1, 286).toLong(),
                        "title" to title.take(180),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAiConversation(
        conversationId: String,
        question: String,
        understanding: String,
        quranPerspectiveSummary: String,
        quranVerseIdsCsv: String,
        gitaPerspectiveSummary: String,
        gitaVerseIdsCsv: String,
        commonWisdom: String,
        practicalActionsJson: String,
        reflectionQuestion: String,
        safetyNotice: String
    ): Result<Unit> {
        var docPath = "users/unknown/ai_conversations"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(conversationId)
            val docRef = db.collection("users").document(uid).collection("ai_conversations").document(docId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "question" to question.take(2000).ifBlank { "Spiritual guidance inquiry" },
                "understanding" to understanding.take(4000).ifBlank { "Analyzing user situation" },
                "quranPerspectiveSummary" to quranPerspectiveSummary.take(4000),
                "quranVerseIdsCsv" to quranVerseIdsCsv.take(300),
                "gitaPerspectiveSummary" to gitaPerspectiveSummary.take(4000),
                "gitaVerseIdsCsv" to gitaVerseIdsCsv.take(300),
                "commonWisdom" to commonWisdom.take(4000).ifBlank { "Shared ethical reflection" },
                "practicalActionsJson" to practicalActionsJson.take(4000),
                "reflectionQuestion" to reflectionQuestion.take(1000).ifBlank { "What small step feels wisest today?" },
                "safetyNotice" to safetyNotice.take(2000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
