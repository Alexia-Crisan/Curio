package com.example.curio.feature.forum

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.domain.Reply
import com.example.curio.testing.FakeForumRepository
import com.example.curio.ui.theme.CurioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ModeratorScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    private val reply = Reply(
        id = "r1", threadId = "t1", authorUid = "u1", authorName = "Ana", body = "Call me at 0700 000 000",
        sourceUrl = null, status = "needs_review", moderationReason = null, createdAt = 1L, moderationCode = "personal_data",
    )

    @Test
    fun aHeldReplyShowsItsReasonAndCanBeApproved() {
        val repo = FakeForumRepository()
        val viewModel = ModeratorViewModel(repo)
        rule.setContent {
            CurioTheme { ModeratorScreen(viewModel, queue = emptyList(), heldReplies = listOf(reply), onBack = {}) }
        }
        rule.onNodeWithText("Call me at 0700 000 000").assertIsDisplayed()
        val reason = ctx.getString(R.string.mod_code_personal_data)
        rule.onNodeWithText(ctx.getString(R.string.forum_moderation_reason, reason)).assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(R.string.forum_approve)).performClick()
        rule.waitForIdle()
        assertEquals(listOf(Triple("threads/t1/replies/r1", "approved", null)), repo.statusCalls)
    }

    @Test
    fun nothingHeldShowsTheEmptyText() {
        val viewModel = ModeratorViewModel(FakeForumRepository())
        rule.setContent {
            CurioTheme { ModeratorScreen(viewModel, queue = emptyList(), onBack = {}) }
        }
        rule.onNodeWithText(ctx.getString(R.string.forum_moderation_empty)).assertIsDisplayed()
    }
}
