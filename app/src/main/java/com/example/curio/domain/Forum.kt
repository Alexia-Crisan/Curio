package com.example.curio.domain

import android.content.Context
import androidx.annotation.StringRes
import com.example.curio.R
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
    val moderationCode: String? = null,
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
    val moderationCode: String? = null,
)

class ForumException(@StringRes val messageRes: Int, cause: Throwable? = null) : Exception(cause)

object ModerationCodeText {
    fun resolve(code: String?, fallbackReason: String?, themeTitle: String, context: Context): String? {
        if (code.isNullOrBlank()) return fallbackReason
        val resId = when (code) {
            "ok" -> R.string.mod_code_ok
            "offensive" -> R.string.mod_code_offensive
            "spam" -> R.string.mod_code_spam
            "off_topic" -> R.string.mod_code_off_topic
            "partly_off_topic" -> R.string.mod_code_partly_off_topic
            "risky_advice" -> R.string.mod_code_risky_advice
            "no_source" -> R.string.mod_code_no_source
            "source_unreadable" -> R.string.mod_code_source_unreadable
            "source_contradicts" -> R.string.mod_code_source_contradicts
            "source_partial" -> R.string.mod_code_source_partial
            "invalid" -> R.string.mod_code_invalid
            "unknown_theme" -> R.string.mod_code_unknown_theme
            "rate_limit" -> R.string.mod_code_rate_limit
            "personal_data" -> R.string.mod_code_personal_data
            "auto_failed" -> R.string.mod_code_auto_failed
            "reported" -> R.string.mod_code_reported
            "manual" -> R.string.mod_code_manual
            else -> return fallbackReason
        }
        return when (code) {
            "off_topic", "partly_off_topic" -> context.getString(resId, themeTitle)
            else -> context.getString(resId)
        }
    }
}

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
    /** Held replies from every discussion, oldest first. Moderators only. */
    fun heldReplies(): Flow<List<Reply>>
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
