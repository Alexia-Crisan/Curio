package com.example.curio.domain

import kotlinx.coroutines.flow.Flow

data class Thread(
    val id: String,
    val themeId: String,
    val authorUid: String,
    val authorName: String,
    val title: String,
    val body: String,
    val sourceUrl: String?,
    val status: String, // "pending", "approved", "rejected", "needs_review"
    val moderationReason: String?,
    val replyCount: Int,
    val createdAt: Long?,
    val isMine: Boolean = false,
)

data class Reply(
    val id: String,
    val threadId: String,
    val authorUid: String,
    val authorName: String,
    val body: String,
    val sourceUrl: String?,
    val status: String, // "pending", "approved", "rejected", "needs_review"
    val moderationReason: String?,
    val createdAt: Long?,
)

interface ForumRepository {
    fun approvedThreads(themeId: String): Flow<List<Thread>>
    fun myThreads(uid: String): Flow<List<Thread>>
    fun thread(id: String): Flow<Thread?>
    fun replies(threadId: String, uid: String): Flow<List<Reply>>
    suspend fun createThread(themeId: String, title: String, body: String, sourceUrl: String?): Result<Unit>
    suspend fun updateThread(id: String, title: String, body: String, sourceUrl: String?): Result<Unit>
    suspend fun deleteThread(id: String): Result<Unit>
    suspend fun createReply(threadId: String, body: String, sourceUrl: String?): Result<Unit>
    suspend fun updateReply(threadId: String, replyId: String, body: String, sourceUrl: String?): Result<Unit>
    suspend fun deleteReply(threadId: String, replyId: String): Result<Unit>
    suspend fun report(path: String, reason: String): Result<Unit>
    fun moderationQueue(): Flow<List<Thread>>
    suspend fun setStatus(path: String, status: String, reason: String?): Result<Unit>
}

fun mergeThreads(approved: List<Thread>, mine: List<Thread>, themeId: String, signedIn: Boolean): List<Thread> {
    if (!signedIn) {
        return approved.filter { it.themeId == themeId }
    }
    val filteredMine = mine.filter { it.themeId == themeId }
    return (approved + filteredMine)
        .distinctBy { it.id }
        .sortedWith(compareByDescending { it.createdAt ?: Long.MAX_VALUE })
}
