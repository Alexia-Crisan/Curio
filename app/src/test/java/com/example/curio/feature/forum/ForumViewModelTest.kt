package com.example.curio.feature.forum

import com.example.curio.domain.Theme
import com.example.curio.domain.UserProfile
import com.example.curio.domain.Thread
import com.example.curio.testing.FakeAccountRepository
import com.example.curio.testing.FakeForumRepository
import com.example.curio.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForumViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun ownPendingPostsListedWithStatus() = runTest {
        val forumRepo = FakeForumRepository()
        val accountRepo = FakeAccountRepository()
        accountRepo.userFlow.tryEmit(UserProfile("uid1", "Alice", listOf("space")))

        val pendingThread = Thread(
            id = "t1",
            themeId = "space",
            authorUid = "uid1",
            authorName = "Alice",
            title = "Test Thread",
            body = "Body content",
            sourceUrl = null,
            status = "pending",
            moderationReason = null,
            replyCount = 0,
            createdAt = 100L
        )
        forumRepo.threadsFlow.value = listOf(pendingThread)

        val vm = ForumViewModel(forumRepo, accountRepo, listOf(Theme("space", "Space", emptyList(), true)))

        val myThreads = vm.uiState.value.myThreads
        assertEquals(1, myThreads.size)
        assertEquals("pending", myThreads.first().status)
    }

    @Test
    fun deletingCallsRepository() = runTest {
        val forumRepo = FakeForumRepository()
        val accountRepo = FakeAccountRepository()
        accountRepo.userFlow.tryEmit(UserProfile("uid1", "Alice", listOf("space")))

        val thread = Thread(
            id = "t1",
            themeId = "space",
            authorUid = "uid1",
            authorName = "Alice",
            title = "Test Thread",
            body = "Body content",
            sourceUrl = null,
            status = "approved",
            moderationReason = null,
            replyCount = 0,
            createdAt = 100L
        )
        forumRepo.threadsFlow.value = listOf(thread)

        val vm = ForumViewModel(forumRepo, accountRepo, listOf(Theme("space", "Space", emptyList(), true)))

        vm.deleteThread("t1")

        assertTrue(forumRepo.deletedThreadIds.contains("t1"))
        assertEquals(0, forumRepo.threadsFlow.value.size)
    }
}
