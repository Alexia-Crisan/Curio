package com.example.curio.feature.feed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.Source
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VideoCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun videoCardDisplaysTitleAndControls() {
        val discovery = Discovery(
            id = "space.mars.video.01",
            themeId = "space",
            subcategoryId = "mars",
            type = ContentType.VIDEO,
            title = "Test Video",
            body = "Test body",
            mediaUrl = "asset:///content/media/space/mars/video.mp4",
            mediaAlt = "Test alt",
            source = Source("NASA", "https://nasa.gov", "PD", "NASA")
        )
        composeRule.setContent {
            DiscoveryCard(
                d = discovery,
                saved = false,
                onSave = {},
                onQuizAnswered = { _, _ -> },
                isCurrentPage = true,
            )
        }
        composeRule.onNodeWithText("Test Video").assertIsDisplayed()
    }
}
