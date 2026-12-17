package com.example.curio.feature.feed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.FeedItemKind
import com.example.curio.domain.Source
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedShareButtonTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val dummySource = Source("NASA", "https://nasa.gov", "PD", "NASA")

    @Test
    fun shareButtonExistsWithContentDescriptionOnCard() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val shareDescription = context.getString(R.string.share_action)

        val disc = Discovery(
            id = "d1",
            themeId = "space",
            subcategoryId = "mars",
            type = ContentType.FACT,
            title = "Test Title",
            body = "Test body",
            source = dummySource,
        )

        composeRule.setContent {
            CurioTheme {
                DiscoveryCard(
                    d = disc,
                    saved = false,
                    onSave = {},
                    kind = FeedItemKind.REGULAR,
                )
            }
        }

        composeRule.onNodeWithContentDescription(shareDescription).assertExists().assertIsDisplayed()
    }
}
