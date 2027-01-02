package com.example.curio.testing

import com.example.curio.domain.ForumRepository
import com.example.curio.domain.Reply
import com.example.curio.domain.Thread
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeForumRepository : ForumRepository {
    val threadsFlow = MutableStateFlow<List<Thread>>(emptyList())
    val repliesMap = MutableStateFlow<Map<String, List<Reply>>>(emptyMap())
    val moderationQueueFlow = MutableStateFlow<List<Thread>>(emptyList())
    val heldRepliesFlow = MutableStateFlow<List<Reply>>(emptyList())
    val statusCalls = mutableListOf<Triple<String, String, String?>>()

    var createThreadResult: Result<Unit> = Result.success(Unit)
    var updateThreadResult: Result<Unit> = Result.success(Unit)
    var deleteThreadResult: Result<Unit> = Result.success(Unit)
    var createReplyResult: Result<Unit> = Result.success(Unit)
    var updateReplyResult: Result<Unit> = Result.success(Unit)
    var deleteReplyResult: Result<Unit> = Result.success(Unit)
    var reportResult: Result<Unit> = Result.success(Unit)
    var setStatusResult: Result<Unit> = Result.success(Unit)

    var deletedThreadIds = mutableListOf<String>()
    var deletedReplyIds = mutableListOf<Pair<String, String>>()

    override fun approvedThreads(themeId: String): Flow<List<Thread>> {
        return threadsFlow.map { list -> list.filter { it.themeId == themeId && it.status == "approved" } }
    }

    override fun myThreads(uid: String): Flow<List<Thread>> {
        return threadsFlow.map { list -> list.filter { it.authorUid == uid } }
    }

    override fun thread(id: String): Flow<Thread?> {
        return threadsFlow.map { list -> list.find { it.id == id } }
    }

    override fun replies(threadId: String, uid: String): Flow<List<Reply>> {
        return repliesMap.map { map ->
            val list = map[threadId] ?: emptyList()
            list.filter { it.status == "approved" || it.authorUid == uid }
        }
    }

    override suspend fun createThread(themeId: String, title: String, body: String, sourceUrl: String?): Result<Unit> {
        if (createThreadResult.isSuccess) {
            val newThread = Thread(
                id = "thread_${System.currentTimeMillis()}",
                themeId = themeId,
                authorUid = "uid1",
                authorName = "Test User",
                title = title,
                body = body,
                sourceUrl = sourceUrl,
                status = "pending",
                moderationReason = null,
                replyCount = 0,
                createdAt = System.currentTimeMillis()
            )
            threadsFlow.value = threadsFlow.value + newThread
        }
        return createThreadResult
    }

    override suspend fun updateThread(id: String, title: String, body: String, sourceUrl: String?): Result<Unit> {
        if (updateThreadResult.isSuccess) {
            threadsFlow.value = threadsFlow.value.map {
                if (it.id == id) it.copy(title = title, body = body, sourceUrl = sourceUrl, status = "pending") else it
            }
        }
        return updateThreadResult
    }

    override suspend fun deleteThread(id: String): Result<Unit> {
        if (deleteThreadResult.isSuccess) {
            deletedThreadIds.add(id)
            threadsFlow.value = threadsFlow.value.filter { it.id != id }
        }
        return deleteThreadResult
    }

    override suspend fun createReply(threadId: String, body: String, sourceUrl: String?): Result<Unit> {
        if (createReplyResult.isSuccess) {
            val newReply = Reply(
                id = "reply_${System.currentTimeMillis()}",
                threadId = threadId,
                authorUid = "uid1",
                authorName = "Test User",
                body = body,
                sourceUrl = sourceUrl,
                status = "pending",
                moderationReason = null,
                createdAt = System.currentTimeMillis()
            )
            val currentMap = repliesMap.value.toMutableMap()
            val list = currentMap[threadId] ?: emptyList()
            currentMap[threadId] = list + newReply
            repliesMap.value = currentMap
        }
        return createReplyResult
    }

    override suspend fun updateReply(threadId: String, replyId: String, body: String, sourceUrl: String?): Result<Unit> {
        if (updateReplyResult.isSuccess) {
            val currentMap = repliesMap.value.toMutableMap()
            val list = currentMap[threadId] ?: emptyList()
            currentMap[threadId] = list.map {
                if (it.id == replyId) it.copy(body = body, sourceUrl = sourceUrl, status = "pending") else it
            }
            repliesMap.value = currentMap
        }
        return updateReplyResult
    }

    override suspend fun deleteReply(threadId: String, replyId: String): Result<Unit> {
        if (deleteReplyResult.isSuccess) {
            deletedReplyIds.add(threadId to replyId)
            val currentMap = repliesMap.value.toMutableMap()
            val list = currentMap[threadId] ?: emptyList()
            currentMap[threadId] = list.filter { it.id != replyId }
            repliesMap.value = currentMap
        }
        return deleteReplyResult
    }

    override suspend fun report(path: String, reason: String): Result<Unit> {
        return reportResult
    }

    override fun moderationQueue(): Flow<List<Thread>> {
        return moderationQueueFlow
    }

    override fun heldReplies(): Flow<List<Reply>> = heldRepliesFlow

    override suspend fun setStatus(path: String, status: String, reason: String?): Result<Unit> {
        statusCalls += Triple(path, status, reason)
        if (setStatusResult.isSuccess) {
            val id = path.substringAfterLast("/")
            threadsFlow.value = threadsFlow.value.map {
                if (it.id == id) it.copy(status = status, moderationReason = reason) else it
            }
        }
        return setStatusResult
    }
}
