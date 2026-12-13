package com.example.curio.feature.feed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.FeedItem
import com.example.curio.domain.FeedItemKind
import com.example.curio.domain.PickReason
import com.example.curio.domain.ReviewReason
import com.example.curio.domain.Source
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedReasonLineTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val dummySource = Source("NASA", "https://nasa.gov", "PD", "NASA")

    @Test
    fun reasonLineShownAndIncludedInContentDescription() {
        val disc = Discovery(
            id = "d1",
            themeId = "space",
            subcategoryId = "mars",
            type = ContentType.FACT,
            title = "Mars Title",
            body = "Mars body",
            source = dummySource
        )
        val pickReason = PickReason.Continue("Mars")

        composeRule.setContent {
            CurioTheme {
                DiscoveryCard(
                    d = disc,
                    saved = false,
                    onSave = {},
                    pickReason = pickReason,
                    kind = FeedItemKind.REGULAR,
                )
            }
        }

        composeRule.onNodeWithText("Continui Mars").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Mars Title, Continui Mars").assertExists()
    }

    @Test
    fun reviewCardShowsRecapitulareLabel() {
        val disc = Discovery(
            id = "d2",
            themeId = "space",
            subcategoryId = "mars",
            type = ContentType.FACT,
            title = "Review Title",
            body = "Review body",
            source = dummySource
        )
        val reviewReason = ReviewReason.WrongQuiz(1)

        composeRule.setContent {
            CurioTheme {
                DiscoveryCard(
                    d = disc,
                    saved = false,
                    onSave = {},
                    reviewReason = reviewReason,
                    kind = FeedItemKind.REVIEW,
                )
            }
        }

        composeRule.onNodeWithText("RECAPITULARE").assertIsDisplayed()
    }

    @Test
    fun progressBarIsDisplayedWithContentDescription() {
        val items = listOf(
            FeedItem(Discovery("d1", "t1", "theme", ContentType.FACT, "T1", null, null, null, dummySource), FeedItemKind.REGULAR),
            FeedItem(Discovery("rev1", "t1", "theme", ContentType.FACT, "Rev", null, null, null, dummySource), FeedItemKind.REVIEW, reviewReason = ReviewReason.WrongQuiz(1)),
        )

        composeRule.setContent {
            CurioTheme {
                SegmentedProgress(items = items, currentIndex = 1, complete = false)
            }
        }

        composeRule.onNodeWithContentDescription("Recapitulare").assertExists()
    }
}
