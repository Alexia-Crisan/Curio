package com.example.curio.feature.feed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.Source
import com.example.curio.ui.theme.CurioTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedCardLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val dummySource = Source("NASA Science", "https://nasa.gov", "PD", "NASA")

    @Test
    fun saveButtonDoesNotOverlapSourceChipAndShakeButtonDoesNotExist() {
        val disc = Discovery(
            id = "d1",
            themeId = "space",
            subcategoryId = "mars",
            type = ContentType.FACT,
            title = "Test Title",
            body = "Test Body",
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

        val saveNode = composeRule.onNodeWithContentDescription("Save")
        saveNode.assertIsDisplayed()

        val sourceNode = composeRule.onNodeWithText("NASA Science")
        sourceNode.assertIsDisplayed()

        val saveBounds = saveNode.getBoundsInRoot()
        val sourceBounds = sourceNode.getBoundsInRoot()

        val overlap = saveBounds.left < sourceBounds.right &&
                saveBounds.right > sourceBounds.left &&
                saveBounds.top < sourceBounds.bottom &&
                saveBounds.bottom > sourceBounds.top
        assertFalse(overlap)

        composeRule.onNodeWithText("Scutură").assertDoesNotExist()
        composeRule.onNodeWithText("Shake").assertDoesNotExist()
    }
}
