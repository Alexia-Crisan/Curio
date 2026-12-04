package com.example.curio.feature.forum

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.curio.testing.FakeForumRepository
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComposeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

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

        composeTestRule.onNodeWithText("Titlu (3-120 caractere)").performTextInput("Ti")
        composeTestRule.onNodeWithText("Titlul este prea scurt (minim 3 caractere).").assertIsDisplayed()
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

        composeTestRule.onNodeWithText("Sursă https:// (opțional)").performTextInput("http://example.com")
        composeTestRule.onNodeWithText("Sursa trebuie să înceapă cu https://").assertIsDisplayed()
    }
}
