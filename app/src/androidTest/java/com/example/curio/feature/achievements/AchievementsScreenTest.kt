package com.example.curio.feature.achievements

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.domain.AchievementId
import com.example.curio.testing.FakeAchievementSource
import com.example.curio.testing.badge
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AchievementsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun socialHeaderAndMesagerBadgeAreDisplayed() {
        val fakeSource = FakeAchievementSource()
        fakeSource.progress.value = listOf(
            badge(AchievementId.FIRST_DISCOVERY, 1, unlockedAt = 100L),
            badge(AchievementId.FIRST_SHARE, 0),
        )
        val viewModel = AchievementsViewModel(fakeSource)

        composeRule.setContent {
            CurioTheme {
                AchievementsScreen(
                    viewModel = viewModel,
                    onBack = {},
                    onGoToFeed = {},
                )
            }
        }

        composeRule.onNodeWithText("Social").assertExists().assertIsDisplayed()
        val mesagerTitle = ctx.getString(R.string.badge_first_share_title)
        composeRule.onNodeWithText(mesagerTitle).assertExists().assertIsDisplayed()
    }
}
