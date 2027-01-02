package com.example.curio.feature.feed

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.FeedItem
import com.example.curio.domain.FeedItemKind
import com.example.curio.domain.Source
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SegmentedProgressTest {
    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    private val dummySource = Source("NASA", "https://nasa.gov", "Public Domain", "NASA")

    @Test
    fun dailyCardContentDescription() {
        val expectedCd = ctx.getString(R.string.feed_progress_accessibility, 3, 6)
        val items = (0..5).map {
            FeedItem(Discovery("d$it", "t1", "theme", ContentType.FACT, "Title $it", null, null, null, dummySource), FeedItemKind.REGULAR)
        }

        rule.setContent {
            CurioTheme {
                SegmentedProgress(items = items, currentIndex = 2, complete = false)
            }
        }

        rule.onNodeWithContentDescription(expectedCd).assertExists()
    }

    @Test
    fun bonusCardContentDescription() {
        val expectedCd = ctx.getString(R.string.feed_bonus_progress_accessibility, 1, 3)
        val regularItems = (0..5).map {
            FeedItem(Discovery("d$it", "t1", "theme", ContentType.FACT, "Title $it", null, null, null, dummySource), FeedItemKind.REGULAR)
        }
        val bonusItems = listOf(
            FeedItem(Discovery("b1", "t1", "theme", ContentType.FACT, "Bonus 1", null, null, null, dummySource, bonus = true), FeedItemKind.BONUS, isRevisit = true)
        )
        val items = regularItems + bonusItems

        rule.setContent {
            CurioTheme {
                SegmentedProgress(items = items, currentIndex = 6, complete = false)
            }
        }

        rule.onNodeWithContentDescription(expectedCd).assertExists()
    }

    private fun item(id: String, kind: FeedItemKind) =
        FeedItem(Discovery(id, "t1", "theme", ContentType.FACT, id, null, null, null, dummySource), kind)

    @Test
    fun aBonusAfterAReviewCardIsStillTheFirstBonus() {
        val items = (0..5).map { item("d$it", FeedItemKind.REGULAR) } + item("r", FeedItemKind.REVIEW) + item("b", FeedItemKind.BONUS)
        rule.setContent {
            CurioTheme { SegmentedProgress(items = items, currentIndex = 7, complete = false) }
        }
        rule.onNodeWithContentDescription(ctx.getString(R.string.feed_bonus_progress_accessibility, 1, 3)).assertExists()
    }

    @Test
    fun theReviewCardIsAnnouncedAsReview() {
        val items = (0..5).map { item("d$it", FeedItemKind.REGULAR) } + item("r", FeedItemKind.REVIEW)
        rule.setContent {
            CurioTheme { SegmentedProgress(items = items, currentIndex = 6, complete = false) }
        }
        rule.onNodeWithContentDescription(ctx.getString(R.string.feed_review_progress_accessibility)).assertExists()
    }
}
