package com.example.curio.data.forum

import android.util.Log
import com.example.curio.R
import com.example.curio.domain.ForumException
import com.example.curio.domain.ForumRepository
import com.example.curio.domain.Reply
import com.example.curio.domain.Thread
import com.example.curio.domain.mergeThreads
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class FirestoreForumRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : ForumRepository {

    init {
        try {
            @Suppress("DEPRECATION")
            val settings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()
            firestore.firestoreSettings = settings
        } catch (e: Exception) {
            Log.d("FirestoreForumRepository", "Persistence already configured or error: ${e.message}")
        }
    }

    private fun parseThread(doc: com.google.firebase.firestore.DocumentSnapshot, currentUid: String? = auth.currentUser?.uid): Thread {
        val moderationMap = doc.get("moderation") as? Map<*, *>
        val moderationReason = doc.getString("moderationReason") ?: moderationMap?.get("reason") as? String
        val moderationCode = moderationMap?.get("code") as? String ?: doc.getString("moderationCode")
        val createdAtTimestamp = doc.getTimestamp("createdAt")
        val createdAt = createdAtTimestamp?.toDate()?.time ?: doc.getLong("createdAt")
        val authorUid = doc.getString("authorUid").orEmpty()
        val isMine = currentUid != null && authorUid == currentUid

        return Thread(
            id = doc.id,
            themeId = doc.getString("themeId").orEmpty(),
            authorUid = authorUid,
            authorName = doc.getString("authorName").orEmpty(),
            title = doc.getString("title").orEmpty(),
            body = doc.getString("body").orEmpty(),
            sourceUrl = doc.getString("sourceUrl"),
            status = doc.getString("status") ?: "pending",
            moderationReason = moderationReason,
            moderationCode = moderationCode,
            replyCount = (doc.getLong("replyCount") ?: 0L).toInt(),
            createdAt = createdAt,
            isMine = isMine,
        )
    }

    private fun parseReply(threadId: String, doc: com.google.firebase.firestore.DocumentSnapshot): Reply {
        val moderationMap = doc.get("moderation") as? Map<*, *>
        val moderationReason = doc.getString("moderationReason") ?: moderationMap?.get("reason") as? String
        val moderationCode = moderationMap?.get("code") as? String ?: doc.getString("moderationCode")
        val createdAtTimestamp = doc.getTimestamp("createdAt")
        val createdAt = createdAtTimestamp?.toDate()?.time ?: doc.getLong("createdAt")

        return Reply(
            id = doc.id,
            threadId = threadId,
            authorUid = doc.getString("authorUid").orEmpty(),
            authorName = doc.getString("authorName").orEmpty(),
            body = doc.getString("body").orEmpty(),
            sourceUrl = doc.getString("sourceUrl"),
            status = doc.getString("status") ?: "pending",
            moderationReason = moderationReason,
            moderationCode = moderationCode,
            createdAt = createdAt,
        )
    }

    override fun approvedThreads(themeId: String): Flow<List<Thread>> {
        val currentUid = auth.currentUser?.uid
        val approvedFlow = callbackFlow {
            val listener = firestore.collection("threads")
                .whereEqualTo("themeId", themeId)
                .whereEqualTo("status", "approved")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("FirestoreForumRepository", "Error listening to approved threads", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.map { parseThread(it, currentUid) } ?: emptyList()
                    trySend(list)
                }
            awaitClose { listener.remove() }
        }

        if (currentUid.isNullOrBlank()) {
            return approvedFlow
        }

        val myThreadsFlow = callbackFlow {
            val listener = firestore.collection("threads")
                .whereEqualTo("authorUid", currentUid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("FirestoreForumRepository", "Error listening to my threads", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.map { parseThread(it, currentUid) } ?: emptyList()
                    trySend(list)
                }
            awaitClose { listener.remove() }
        }

        return combine(approvedFlow, myThreadsFlow) { approved, mine ->
            mergeThreads(approved, mine, themeId, signedIn = true)
        }
    }

    override fun myThreads(uid: String): Flow<List<Thread>> = callbackFlow {
        val listener = firestore.collection("threads")
            .whereEqualTo("authorUid", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("FirestoreForumRepository", "Error listening to my threads", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.map { parseThread(it) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override fun thread(id: String): Flow<Thread?> = callbackFlow {
        val listener = firestore.collection("threads").document(id)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(parseThread(snapshot))
            }
        awaitClose { listener.remove() }
    }

    override fun replies(threadId: String, uid: String): Flow<List<Reply>> {
        val approvedFlow = callbackFlow<List<Reply>> {
            val listener = firestore.collection("threads").document(threadId).collection("replies")
                .whereEqualTo("status", "approved")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.documents?.map { parseReply(threadId, it) } ?: emptyList())
                }
            awaitClose { listener.remove() }
        }

        val myRepliesFlow = callbackFlow<List<Reply>> {
            if (uid.isBlank()) {
                trySend(emptyList())
                close()
                return@callbackFlow
            }
            val listener = firestore.collection("threads").document(threadId).collection("replies")
                .whereEqualTo("authorUid", uid)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.documents?.map { parseReply(threadId, it) } ?: emptyList())
                }
            awaitClose { listener.remove() }
        }

        return combine(approvedFlow, myRepliesFlow) { approved, mine ->
            (approved + mine).distinctBy { it.id }.sortedBy { it.createdAt ?: 0L }
        }
    }

    override suspend fun createThread(
        themeId: String,
        title: String,
        body: String,
        sourceUrl: String?,
    ): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw ForumException(R.string.account_err_not_signed_in)
        if (!user.isEmailVerified) throw ForumException(R.string.forum_err_verify_email)
        val sUrl = sourceUrl?.takeIf { it.isNotBlank() }?.trim()
        val data = mutableMapOf<String, Any>(
            "themeId" to themeId,
            "authorUid" to user.uid,
            "authorName" to (user.displayName.takeIf { !it.isNullOrBlank() } ?: "Utilizator"),
            "title" to title.trim(),
            "body" to body.trim(),
            "status" to "pending",
            "reportCount" to 0,
            "replyCount" to 0,
            "createdAt" to FieldValue.serverTimestamp(),
        )
        if (sUrl != null) {
            data["sourceUrl"] = sUrl
        }
        withTimeout(15_000) {
            firestore.collection("threads").add(data).await()
        }
        Unit
    }.mapNetworkError()

    override suspend fun updateThread(
        id: String,
        title: String,
        body: String,
        sourceUrl: String?,
    ): Result<Unit> = runCatching {
        val sUrl = sourceUrl?.takeIf { it.isNotBlank() }?.trim()
        val data = mutableMapOf<String, Any?>(
            "title" to title.trim(),
            "body" to body.trim(),
            "status" to "pending",
            "editedAt" to FieldValue.serverTimestamp(),
        )
        if (sUrl != null) {
            data["sourceUrl"] = sUrl
        } else {
            data["sourceUrl"] = FieldValue.delete()
        }
        withTimeout(15_000) {
            firestore.collection("threads").document(id).update(data).await()
        }
        Unit
    }.mapNetworkError()

    override suspend fun deleteThread(id: String): Result<Unit> = runCatching {
        withTimeout(15_000) {
            firestore.collection("threads").document(id).delete().await()
        }
        Unit
    }.mapNetworkError()

    override suspend fun createReply(
        threadId: String,
        body: String,
        sourceUrl: String?,
    ): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw ForumException(R.string.account_err_not_signed_in)
        if (!user.isEmailVerified) throw ForumException(R.string.forum_err_verify_email)
        val sUrl = sourceUrl?.takeIf { it.isNotBlank() }?.trim()
        val data = mutableMapOf<String, Any>(
            "authorUid" to user.uid,
            "authorName" to (user.displayName.takeIf { !it.isNullOrBlank() } ?: "Utilizator"),
            "body" to body.trim(),
            "status" to "pending",
            "reportCount" to 0,
            "createdAt" to FieldValue.serverTimestamp(),
        )
        if (sUrl != null) {
            data["sourceUrl"] = sUrl
        }
        withTimeout(15_000) {
            firestore.collection("threads").document(threadId).collection("replies").add(data).await()
        }
        Unit
    }.mapNetworkError()

    override suspend fun updateReply(
        threadId: String,
        replyId: String,
        body: String,
        sourceUrl: String?,
    ): Result<Unit> = runCatching {
        val sUrl = sourceUrl?.takeIf { it.isNotBlank() }?.trim()
        val data = mutableMapOf<String, Any?>(
            "body" to body.trim(),
            "status" to "pending",
            "editedAt" to FieldValue.serverTimestamp(),
        )
        if (sUrl != null) {
            data["sourceUrl"] = sUrl
        } else {
            data["sourceUrl"] = FieldValue.delete()
        }
        withTimeout(15_000) {
            firestore.collection("threads").document(threadId).collection("replies").document(replyId).update(data).await()
        }
        Unit
    }.mapNetworkError()

    override suspend fun deleteReply(threadId: String, replyId: String): Result<Unit> = runCatching {
        withTimeout(15_000) {
            firestore.collection("threads").document(threadId).collection("replies").document(replyId).delete().await()
        }
        Unit
    }.mapNetworkError()

    override suspend fun report(path: String, reason: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw ForumException(R.string.account_err_not_signed_in)
        val data = mapOf(
            "reporterUid" to user.uid,
            "path" to path,
            "reason" to reason.trim(),
            "createdAt" to FieldValue.serverTimestamp(),
        )
        withTimeout(15_000) {
            firestore.collection("reports").add(data).await()
        }
        Unit
    }.mapNetworkError()

    override fun moderationQueue(): Flow<List<Thread>> = callbackFlow {
        val listener = firestore.collection("threads")
            .whereEqualTo("status", "needs_review")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.map { parseThread(it) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override fun heldReplies(): Flow<List<Reply>> = callbackFlow {
        val listener = firestore.collectionGroup("replies")
            .whereEqualTo("status", "needs_review")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("FirestoreForumRepository", "Error listening to held replies", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.reference.parent.parent?.id?.let { threadId -> parseReply(threadId, doc) }
                }
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun setStatus(
        path: String,
        status: String,
        reason: String?,
    ): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw ForumException(R.string.account_err_not_signed_in)
        val moderationMap = mapOf(
            "reason" to reason,
            "code" to "manual",
            "sourceSupports" to null,
            "by" to user.uid,
            "at" to FieldValue.serverTimestamp(),
        )
        val data = mapOf(
            "status" to status,
            "moderation" to moderationMap,
        )
        withTimeout(15_000) {
            firestore.document(path).update(data).await()
        }
        Unit
    }.mapNetworkError()

    private fun <T> Result<T>.mapNetworkError(): Result<T> = onFailure { e ->
        Log.w("FirestoreForumRepository", e.localizedMessage ?: "Operation failed", e)
        if (e is ForumException) return this
        val res = when {
            e is TimeoutCancellationException -> R.string.forum_error_timeout
            e is CancellationException -> throw e
            e is com.google.firebase.FirebaseNetworkException || e.message?.contains("network", ignoreCase = true) == true ->
                R.string.forum_error_network
            else -> R.string.forum_error_generic
        }
        return Result.failure(ForumException(res, e))
    }
}
