package com.example.curio.feature.forum

import com.example.curio.domain.Reply
import com.example.curio.testing.FakeForumRepository
import com.example.curio.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ModeratorViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = FakeForumRepository()

    private fun reply(id: String) = Reply(
        id = id, threadId = "t1", authorUid = "u1", authorName = "Ana", body = "Text", sourceUrl = null,
        status = "needs_review", moderationReason = null, createdAt = 1L, moderationCode = "personal_data",
    )

    @Test
    fun heldRepliesAreListed() = runTest {
        repo.heldRepliesFlow.value = listOf(reply("r1"), reply("r2"))
        val vm = ModeratorViewModel(repo)
        assertEquals(listOf("r1", "r2"), vm.heldReplies.first { it.isNotEmpty() }.map { it.id })
    }

    @Test
    fun aDecisionUsesTheFullPathOfTheReply() = runTest {
        var result: Result<Unit>? = null
        ModeratorViewModel(repo).setStatus("threads/t1/replies/r1", "rejected", "Date personale") { result = it }
        assertTrue(result!!.isSuccess)
        assertEquals(listOf(Triple("threads/t1/replies/r1", "rejected", "Date personale")), repo.statusCalls)
    }
}
