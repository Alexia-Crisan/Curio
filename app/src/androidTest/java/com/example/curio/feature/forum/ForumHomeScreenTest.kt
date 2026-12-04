package com.example.curio.feature.forum

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.domain.Theme
import com.example.curio.domain.Thread
import com.example.curio.domain.UserProfile
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ForumHomeScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun pendingOwnThreadShowsUnderReviewBadge() {
        val thread = Thread(
            id = "t1",
            themeId = "space",
            authorUid = "uid1",
            authorName = "Me",
            title = "My Pending Thread",
            body = "Body",
            sourceUrl = null,
            status = "pending",
            moderationReason = null,
            replyCount = 0,
            createdAt = null,
            isMine = true
        )
        val uiState = ForumUiState(
            selectedThemeId = "space",
            approvedThreads = emptyList(),
            myThreads = listOf(thread),
            currentUser = UserProfile("uid1", "Me", listOf("space"))
        )
        val themes = listOf(Theme("space", "Spațiu", emptyList(), true))

        rule.setContent {
            CurioTheme {
                ForumHomeScreen(
                    uiState = uiState,
                    availableThemes = themes,
                    onSelectTheme = {},
                    onOpenThread = {},
                    onOpenCompose = {},
                    onOpenProfile = {},
                    onOpenLogin = {},
                    onOpenModeration = {},
                )
            }
        }

        val underReviewText = ctx.getString(R.string.forum_status_under_review)
        rule.onNodeWithText(underReviewText).assertExists()
    }
}
