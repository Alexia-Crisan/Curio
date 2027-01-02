package com.example.curio.feature.forum

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.testing.FakeForumRepository
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComposeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun titleOfTwoCharsShowsTitleError() {
        val repo = FakeForumRepository()
        val viewModel = ComposeViewModel(repo, "space", null)

        composeTestRule.setContent {
            ComposeScreen(
                viewModel = viewModel,
                onBack = {},
                onSuccess = {}
            )
        }

        composeTestRule.onNodeWithText(ctx.getString(R.string.forum_field_title)).performTextInput("Ti")
        composeTestRule.onNodeWithText(ctx.getString(R.string.forum_error_title_short)).assertIsDisplayed()
    }

    @Test
    fun sourceWithoutHttpsShowsSourceError() {
        val repo = FakeForumRepository()
        val viewModel = ComposeViewModel(repo, "space", null)

        composeTestRule.setContent {
            ComposeScreen(
                viewModel = viewModel,
                onBack = {},
                onSuccess = {}
            )
        }

        composeTestRule.onNodeWithText(ctx.getString(R.string.forum_field_source)).performTextInput("http://example.com")
        composeTestRule.onNodeWithText(ctx.getString(R.string.forum_error_source_not_https)).assertIsDisplayed()
    }
}
