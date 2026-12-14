package com.example.curio.feature.feed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.curio.R
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.Source
import com.example.curio.ui.theme.CurioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedCardScrollTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val dummySource = Source("NASA Science", "https://nasa.gov", "PD", "NASA")

    @Test
    fun longCardScrollsAndDisplaysActionsWithoutOverlap() {
        val longBody = "A".repeat(2000) + " END_MARKER"
        val disc = Discovery(
            id = "d_long",
            themeId = "space",
            subcategoryId = "mars",
            type = ContentType.FACT,
            title = "Long Title Test",
            body = longBody,
            source = dummySource
        )

        composeRule.setContent {
            CurioTheme {
                DiscoveryCard(
                    d = disc,
                    saved = false,
                    onSave = {},
                    onOpenDetail = {},
                )
            }
        }

        val detailsText = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            .getString(R.string.feed_open_detail)

        val detailsNode = composeRule.onNodeWithText(detailsText)
        detailsNode.assertIsDisplayed()

        val sourceNode = composeRule.onNodeWithText("NASA Science")
        sourceNode.assertIsDisplayed()

        val titleNode = composeRule.onNodeWithText("Long Title Test")
        titleNode.assertIsDisplayed()

        val titleBounds = titleNode.getBoundsInRoot()
        val detailsBounds = detailsNode.getBoundsInRoot()
        assertTrue(titleBounds.bottom <= detailsBounds.top)

        // Swipe up to scroll
        composeRule.onNodeWithText("Long Title Test").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
    }

    @Test
    fun shortCardDisplaysEverythingWithoutScrolling() {
        val disc = Discovery(
            id = "d_short",
            themeId = "space",
            subcategoryId = "mars",
            type = ContentType.FACT,
            title = "Short Title",
            body = "Short body text.",
            source = dummySource
        )

        composeRule.setContent {
            CurioTheme {
                DiscoveryCard(
                    d = disc,
                    saved = false,
                    onSave = {},
                    onOpenDetail = {},
                )
            }
        }

        composeRule.onNodeWithText("Short Title").assertIsDisplayed()
        composeRule.onNodeWithText("Short body text.").assertIsDisplayed()
        composeRule.onNodeWithText("NASA Science").assertIsDisplayed()
    }
}
