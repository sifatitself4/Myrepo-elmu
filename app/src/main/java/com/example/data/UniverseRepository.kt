package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UniverseRepository(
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

    private fun <T> safeSnapshotFlow(
        path: String,
        operationType: OperationType,
        expectedUid: String? = null,
        upstream: Flow<T>
    ): Flow<T> = flow {
        val activeUid = expectedUid ?: requireUserId()
        emitAll(
            upstream.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == activeUid) {
                    handleFirestoreError(exceptionToLog, operationType, path)
                }
                throw error
            }
        )
    }

    fun observeUniverseConfig(): Flow<UniverseConfig> {
        val path = "universe_config/main"
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.GET,
            upstream = db.collection("universe_config").document("main")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UniverseConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: UniverseConfig()
                    } else {
                        UniverseConfig()
                    }
                }
        )
    }

    fun observeMemories(isAdmin: Boolean): Flow<List<MemoryItem>> {
        val path = "universe_memories"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("published", true)
        }
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.LIST,
            upstream = query.snapshots().map { snap ->
                snap.toObjects(MemoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeSurprises(isAdmin: Boolean): Flow<List<SurpriseItem>> {
        val path = "universe_surprises"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("published", true)
        }
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.LIST,
            upstream = query.snapshots().map { snap ->
                snap.toObjects(SurpriseItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeVoices(isAdmin: Boolean): Flow<List<VoiceMessageItem>> {
        val path = "universe_voices"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("published", true)
        }
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.LIST,
            upstream = query.snapshots().map { snap ->
                snap.toObjects(VoiceMessageItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeAiMemories(isAdmin: Boolean): Flow<List<AiMemoryItem>> {
        val path = "ai_memories"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("approvedForAi", true)
        }
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.LIST,
            upstream = query.snapshots().map { snap ->
                snap.toObjects(AiMemoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeUserProgress(userId: String): Flow<UserProgress?> {
        val path = "users/$userId/universe_state/progress"
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.GET,
            expectedUid = userId,
            upstream = db.collection("users").document(userId)
                .collection("universe_state").document("progress")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
        )
    }

    fun observeDatePlan(userId: String): Flow<DatePlan?> {
        val path = "users/$userId/date_plans/primary"
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.GET,
            expectedUid = userId,
            upstream = db.collection("users").document(userId)
                .collection("date_plans").document("primary")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(DatePlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
        )
    }

    fun observeChatMessages(userId: String): Flow<List<ChatMessageItem>> {
        val path = "users/$userId/chat_messages"
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.LIST,
            expectedUid = userId,
            upstream = db.collection("users").document(userId)
                .collection("chat_messages")
                .orderBy("clientTimestampMs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessageItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }

    fun observeUserAiNotes(userId: String): Flow<List<UserAiNote>> {
        val path = "users/$userId/user_ai_notes"
        return safeSnapshotFlow(
            path = path,
            operationType = OperationType.LIST,
            expectedUid = userId,
            upstream = db.collection("users").document(userId)
                .collection("user_ai_notes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserAiNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
        )
    }

    suspend fun ensureAndBumpUserVisit(userId: String): Result<UserProgress> {
        val docPath = "users/$userId/universe_state/progress"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val ref = db.collection("users").document(uid)
                .collection("universe_state").document("progress")
            val existing = ref.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "currentChapter" to 1L,
                    "kissesCount" to 0L,
                    "dateProposalAccepted" to false,
                    "proposalChoice" to ProposalChoice.NONE.name,
                    "quizBestScore" to 0L,
                    "visitCount" to 1L,
                    "reducedMotion" to false,
                    "aiMemoryEnabled" to true,
                    "aiVoiceOutputEnabled" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
                Result.success(UserProgress(id = "progress", userId = uid))
            } else {
                val currentVisits = (existing.getLong("visitCount") ?: 1L).coerceIn(1L, 99999L)
                ref.update(
                    mapOf(
                        "visitCount" to currentVisits + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                val updated = existing.toObject(UserProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProgress(id = "progress", userId = uid)
                Result.success(updated.copy(visitCount = currentVisits + 1L))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProgressFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val docPath = "users/$userId/universe_state/progress"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val ref = db.collection("users").document(uid)
                .collection("universe_state").document("progress")
            val payload = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resetUserProgress(userId: String): Result<Unit> {
        val docPath = "users/$userId/universe_state/progress"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val ref = db.collection("users").document(uid)
                .collection("universe_state").document("progress")
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "currentChapter" to 1L,
                        "kissesCount" to 0L,
                        "dateProposalAccepted" to false,
                        "proposalChoice" to ProposalChoice.NONE.name,
                        "quizBestScore" to 0L,
                        "visitCount" to 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveDatePlan(
        userId: String,
        dateLabel: String,
        timeLabel: String,
        location: String,
        activity: String,
        notes: String,
        confirmed: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId/date_plans/primary"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            require(dateLabel.trim().length in 1..60) { "Please select a valid date." }
            require(timeLabel.trim().length in 1..40) { "Please select a valid time." }
            require(location.trim().length in 1..160) { "Location must be between 1 and 160 characters." }
            require(activity.trim().length in 1..80) { "Please choose an activity." }
            require(notes.trim().length <= 500) { "Notes must be 500 characters or fewer." }

            val ref = db.collection("users").document(uid)
                .collection("date_plans").document("primary")
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "dateLabel" to dateLabel.trim(),
                        "timeLabel" to timeLabel.trim(),
                        "location" to location.trim(),
                        "activity" to activity.trim(),
                        "notes" to notes.trim(),
                        "confirmed" to confirmed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "dateLabel" to dateLabel.trim(),
                        "timeLabel" to timeLabel.trim(),
                        "location" to location.trim(),
                        "activity" to activity.trim(),
                        "notes" to notes.trim(),
                        "confirmed" to confirmed,
                        "createdAt" to FieldValue.serverTimestamp(),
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

    suspend fun saveChatMessage(
        userId: String,
        role: String,
        text: String,
        personalityMode: SifatPersonalityMode,
        clientTimestampMs: Long
    ): Result<Unit> {
        var docPath = "users/$userId/chat_messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val boundedText = text.trim().take(6000)
            require(boundedText.isNotEmpty()) { "Message cannot be empty." }
            require(role == "user" || role == "model") { "Invalid message role." }

            val ref = db.collection("users").document(uid)
                .collection("chat_messages").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "role" to role,
                    "text" to boundedText,
                    "personalityMode" to personalityMode.name,
                    "clientTimestampMs" to clientTimestampMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(userId: String): Result<Unit> {
        val colPath = "users/$userId/chat_messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val snap = db.collection("users").document(uid).collection("chat_messages").get().await()
            val batch = db.batch()
            snap.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, colPath)
            Result.failure(e)
        }
    }

    suspend fun addUserAiNote(userId: String, summary: String): Result<Unit> {
        var docPath = "users/$userId/user_ai_notes"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val clean = summary.trim().take(500)
            require(clean.isNotEmpty()) { "Memory note cannot be empty." }
            val ref = db.collection("users").document(uid)
                .collection("user_ai_notes").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "summary" to clean,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteUserAiNote(userId: String, noteId: String): Result<Unit> {
        val docPath = "users/$userId/user_ai_notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            require(noteId.isNotBlank())
            db.collection("users").document(uid)
                .collection("user_ai_notes").document(noteId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN MUTATIONS (Protected by firestore.rules isAdmin()) ---

    suspend fun saveUniverseConfig(config: UniverseConfig): Result<Unit> {
        val docPath = "universe_config/main"
        return try {
            val uid = requireUserId()
            require(config.welcomeSubtitle.trim().length in 1..300) { "Welcome subtitle must be 1..300 characters." }
            require(config.anniversaryDateIso.trim().length <= 32) { "Anniversary date is too long." }
            require(config.anniversaryTitle.trim().length <= 120) { "Anniversary title is too long." }
            require(config.proposalLetter.trim().length <= 4000) { "Proposal letter exceeds 4000 characters." }
            require(config.finalLetter.trim().length <= 4000) { "Final letter exceeds 4000 characters." }
            require(config.musicTrackTitle.trim().length <= 120) { "Music title exceeds 120 characters." }
            require(config.aiPersonaNotes.trim().length <= 1500) { "AI persona notes exceed 1500 characters." }

            val ref = db.collection("universe_config").document("main")
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "published" to true,
                        "welcomeSubtitle" to config.welcomeSubtitle.trim(),
                        "anniversaryDateIso" to config.anniversaryDateIso.trim(),
                        "anniversaryTitle" to config.anniversaryTitle.trim(),
                        "proposalLetter" to config.proposalLetter.trim(),
                        "finalLetter" to config.finalLetter.trim(),
                        "musicTrackTitle" to config.musicTrackTitle.trim(),
                        "aiPersonaNotes" to config.aiPersonaNotes.trim(),
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "published" to true,
                        "welcomeSubtitle" to config.welcomeSubtitle.trim(),
                        "anniversaryDateIso" to config.anniversaryDateIso.trim(),
                        "anniversaryTitle" to config.anniversaryTitle.trim(),
                        "proposalLetter" to config.proposalLetter.trim(),
                        "finalLetter" to config.finalLetter.trim(),
                        "musicTrackTitle" to config.musicTrackTitle.trim(),
                        "aiPersonaNotes" to config.aiPersonaNotes.trim(),
                        "updatedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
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

    suspend fun upsertMemory(item: MemoryItem): Result<Unit> {
        var docPath = "universe_memories"
        return try {
            val uid = requireUserId()
            val title = item.title.trim()
            val message = item.personalMessage.trim()
            require(title.length in 1..120) { "Memory title must be 1..120 characters." }
            require(message.length in 1..3000) { "Personal message must be 1..3000 characters." }
            require(item.caption.trim().length <= 300) { "Caption must be 300 characters or fewer." }
            require(item.dateLabel.trim().length <= 60) { "Date label must be 60 characters or fewer." }
            require(item.imageData == null || item.imageData.length <= 200_000) { "Compressed photo exceeds limit." }
            require(item.audioData == null || item.audioData.length <= 250_000) { "Audio exceeds limit." }

            if (item.id.isBlank()) {
                val ref = db.collection("universe_memories").document()
                docPath = ref.path
                val payload = mapOf(
                    "section" to MemorySection.fromRaw(item.section).name,
                    "title" to title,
                    "caption" to item.caption.trim(),
                    "dateLabel" to item.dateLabel.trim(),
                    "personalMessage" to message,
                    "imageData" to item.imageData,
                    "audioData" to item.audioData,
                    "audioDurationSec" to item.audioDurationSec.coerceIn(0L, 300L),
                    "published" to item.published,
                    "ownerId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val ref = db.collection("universe_memories").document(item.id)
                docPath = ref.path
                val payload = mapOf(
                    "section" to MemorySection.fromRaw(item.section).name,
                    "title" to title,
                    "caption" to item.caption.trim(),
                    "dateLabel" to item.dateLabel.trim(),
                    "personalMessage" to message,
                    "imageData" to item.imageData,
                    "audioData" to item.audioData,
                    "audioDurationSec" to item.audioDurationSec.coerceIn(0L, 300L),
                    "published" to item.published,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMemory(memoryId: String): Result<Unit> {
        val docPath = "universe_memories/$memoryId"
        return try {
            requireUserId()
            require(memoryId.isNotBlank())
            db.collection("universe_memories").document(memoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertSurprise(item: SurpriseItem): Result<Unit> {
        var docPath = "universe_surprises"
        return try {
            val uid = requireUserId()
            val title = item.title.trim()
            val message = item.message.trim()
            require(title.length in 1..120) { "Title must be 1..120 characters." }
            require(message.length in 1..2500) { "Message must be 1..2500 characters." }

            if (item.id.isBlank()) {
                val ref = db.collection("universe_surprises").document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "kind" to SurpriseKind.fromRaw(item.kind).name,
                        "title" to title,
                        "message" to message,
                        "doorNumber" to item.doorNumber.coerceIn(0L, 7L),
                        "published" to item.published,
                        "ownerId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = db.collection("universe_surprises").document(item.id)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "kind" to SurpriseKind.fromRaw(item.kind).name,
                        "title" to title,
                        "message" to message,
                        "doorNumber" to item.doorNumber.coerceIn(0L, 7L),
                        "published" to item.published,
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

    suspend fun deleteSurprise(surpriseId: String): Result<Unit> {
        val docPath = "universe_surprises/$surpriseId"
        return try {
            requireUserId()
            require(surpriseId.isNotBlank())
            db.collection("universe_surprises").document(surpriseId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertVoiceMessage(item: VoiceMessageItem): Result<Unit> {
        var docPath = "universe_voices"
        return try {
            val uid = requireUserId()
            val title = item.title.trim()
            require(title.length in 1..120) { "Voice title must be 1..120 characters." }
            require(item.caption.trim().length <= 400) { "Caption must be 400 characters or fewer." }
            require(item.audioData == null || item.audioData.length <= 250_000) { "Audio exceeds limit." }

            if (item.id.isBlank()) {
                val ref = db.collection("universe_voices").document()
                docPath = ref.path
                val payload = mapOf(
                    "category" to VoiceCategory.fromRaw(item.category).name,
                    "title" to title,
                    "caption" to item.caption.trim(),
                    "durationSec" to item.durationSec.coerceIn(0L, 300L),
                    "audioData" to item.audioData,
                    "sourceKind" to VoiceSourceKind.fromRaw(item.sourceKind).name,
                    "published" to item.published,
                    "ownerId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val ref = db.collection("universe_voices").document(item.id)
                docPath = ref.path
                val payload = mapOf(
                    "category" to VoiceCategory.fromRaw(item.category).name,
                    "title" to title,
                    "caption" to item.caption.trim(),
                    "durationSec" to item.durationSec.coerceIn(0L, 300L),
                    "audioData" to item.audioData,
                    "sourceKind" to VoiceSourceKind.fromRaw(item.sourceKind).name,
                    "published" to item.published,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVoiceMessage(voiceId: String): Result<Unit> {
        val docPath = "universe_voices/$voiceId"
        return try {
            requireUserId()
            require(voiceId.isNotBlank())
            db.collection("universe_voices").document(voiceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertAiMemory(item: AiMemoryItem): Result<Unit> {
        var docPath = "ai_memories"
        return try {
            val uid = requireUserId()
            val category = item.category.trim().ifBlank { "Relationship" }.take(60)
            val title = item.title.trim()
            val content = item.content.trim()
            require(title.length in 1..120) { "Memory title must be 1..120 characters." }
            require(content.length in 1..1000) { "Memory content must be 1..1000 characters." }

            if (item.id.isBlank()) {
                val ref = db.collection("ai_memories").document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "category" to category,
                        "title" to title,
                        "content" to content,
                        "approvedForAi" to item.approvedForAi,
                        "ownerId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = db.collection("ai_memories").document(item.id)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "category" to category,
                        "title" to title,
                        "content" to content,
                        "approvedForAi" to item.approvedForAi,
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

    suspend fun deleteAiMemory(aiMemoryId: String): Result<Unit> {
        val docPath = "ai_memories/$aiMemoryId"
        return try {
            requireUserId()
            require(aiMemoryId.isNotBlank())
            db.collection("ai_memories").document(aiMemoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
