package com.example.curio.feature.forum

import com.example.curio.R
import com.example.curio.domain.ForumException
import com.example.curio.domain.Thread
import com.example.curio.testing.FakeForumRepository
import com.example.curio.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ComposeViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = FakeForumRepository()

    private fun newThread(themeId: String = "space") = ComposeViewModel(repo, themeId, null).apply {
        onTitleChanged("De ce are Saturn inele?")
        onBodyChanged("Am văzut inelele la telescop.")
    }

    private fun thread(title: String) = Thread(
        id = "t1", themeId = "space", authorUid = "u1", authorName = "Ana", title = title, body = "Text",
        sourceUrl = null, status = "approved", moderationReason = null, replyCount = 0, createdAt = 1L,
    )

    @Test
    fun newThreadUsesTheGivenTheme() {
        listOf("space", "art").forEach { theme ->
            var done = false
            newThread(theme).submit { done = true }
            assertTrue(done)
            assertEquals(theme, repo.threadsFlow.value.last().themeId)
        }
    }

    @Test
    fun unverifiedEmailShowsItsOwnMessage() {
        repo.createThreadResult = Result.failure(ForumException(R.string.forum_err_verify_email))
        val vm = newThread()
        vm.submit { error("must not succeed") }
        assertEquals(R.string.forum_err_verify_email, vm.errorMessageRes.value)
        assertFalse(vm.isLoading.value)
    }

    @Test
    fun unknownErrorNeverShowsTheExceptionText() {
        repo.createThreadResult = Result.failure(IllegalStateException("PERMISSION_DENIED"))
        val vm = newThread()
        vm.submit { error("must not succeed") }
        assertEquals(R.string.forum_error_generic, vm.errorMessageRes.value)
    }

    @Test
    fun aNewTryClearsTheError() {
        repo.createThreadResult = Result.failure(IllegalStateException("x"))
        val vm = newThread()
        vm.submit {}
        repo.createThreadResult = Result.success(Unit)
        vm.submit {}
        assertNull(vm.errorMessageRes.value)
    }

    @Test
    fun laterServerChangesDoNotOverwriteTyping() {
        repo.threadsFlow.value = listOf(thread("Titlu vechi"))
        val vm = ComposeViewModel(repo, "space", "t1")
        assertEquals("Titlu vechi", vm.title.value)
        vm.onTitleChanged("Titlul meu nou")
        repo.threadsFlow.value = listOf(thread("Schimbat pe server"))
        assertEquals("Titlul meu nou", vm.title.value)
    }
}
