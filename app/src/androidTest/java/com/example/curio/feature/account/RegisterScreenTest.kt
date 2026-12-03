package com.example.curio.feature.account

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.domain.TestContent
import com.example.curio.testing.FakeAccountRepository
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun emptyNameShowsNameError() {
        val fakeRepo = FakeAccountRepository()
        val themes = TestContent.index.themes
        val viewModel = AccountViewModel(fakeRepo, themes)

        rule.setContent {
            CurioTheme {
                val uiState by viewModel.uiState.collectAsState()
                RegisterScreen(
                    availableThemes = themes,
                    uiState = uiState,
                    onRegister = { name, email, password, selectedThemes ->
                        viewModel.register(name, email, password, selectedThemes) {}
                    },
                    onGoToLogin = {},
                    onBack = {},
                )
            }
        }

        rule.onNodeWithTag("register_email_field").performTextInput("ana@upt.ro")
        rule.onNodeWithTag("register_password_field").performTextInput("parola123")
        rule.onNodeWithTag("register_button").performClick()

        val expectedNameError = ctx.getString(R.string.account_err_name_empty)
        rule.onNodeWithText(expectedNameError).assertExists()
    }

    @Test
    fun noThemeSelectedShowsThemeError() {
        val fakeRepo = FakeAccountRepository()
        val themes = TestContent.index.themes
        val viewModel = AccountViewModel(fakeRepo, themes)

        rule.setContent {
            CurioTheme {
                val uiState by viewModel.uiState.collectAsState()
                RegisterScreen(
                    availableThemes = themes,
                    uiState = uiState,
                    onRegister = { name, email, password, selectedThemes ->
                        viewModel.register(name, email, password, selectedThemes) {}
                    },
                    onGoToLogin = {},
                    onBack = {},
                )
            }
        }

        rule.onNodeWithTag("name_field").performTextInput("Ana")
        rule.onNodeWithTag("register_email_field").performTextInput("ana@upt.ro")
        rule.onNodeWithTag("register_password_field").performTextInput("parola123")
        rule.onNodeWithTag("register_button").performClick()

        val expectedThemeError = ctx.getString(R.string.account_err_no_theme)
        rule.onNodeWithText(expectedThemeError).assertExists()
    }
}
