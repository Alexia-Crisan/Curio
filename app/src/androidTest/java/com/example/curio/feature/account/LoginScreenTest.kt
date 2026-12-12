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
import com.example.curio.testing.FakeAccountRepository
import com.example.curio.ui.theme.CurioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun invalidEmailShowsEmailError() {
        val fakeRepo = FakeAccountRepository()
        val viewModel = AccountViewModel(fakeRepo, emptyList())

        rule.setContent {
            CurioTheme {
                val uiState by viewModel.uiState.collectAsState()
                LoginScreen(
                    uiState = uiState,
                    onSignIn = { email, password ->
                        viewModel.signIn(email, password) {}
                    },
                    onGoToRegister = {},
                    onForgotPassword = {},
                    onBack = {},
                )
            }
        }

        rule.onNodeWithTag("email_field").performTextInput("invalid-email")
        rule.onNodeWithTag("password_field").performTextInput("password123")
        rule.onNodeWithTag("login_button").performClick()

        val expectedEmailError = ctx.getString(R.string.account_err_email)
        rule.onNodeWithText(expectedEmailError).assertExists()
    }

    @Test
    fun shortPasswordShowsPasswordError() {
        val fakeRepo = FakeAccountRepository()
        val viewModel = AccountViewModel(fakeRepo, emptyList())

        rule.setContent {
            CurioTheme {
                val uiState by viewModel.uiState.collectAsState()
                LoginScreen(
                    uiState = uiState,
                    onSignIn = { email, password ->
                        viewModel.signIn(email, password) {}
                    },
                    onGoToRegister = {},
                    onForgotPassword = {},
                    onBack = {},
                )
            }
        }

        rule.onNodeWithTag("email_field").performTextInput("test@example.com")
        rule.onNodeWithTag("password_field").performTextInput("123")
        rule.onNodeWithTag("login_button").performClick()

        val expectedPasswordError = ctx.getString(R.string.account_err_password_short)
        rule.onNodeWithText(expectedPasswordError).assertExists()
    }

    @Test
    fun forgotPasswordButtonExistsAndPassesEmail() {
        val fakeRepo = FakeAccountRepository()
        val viewModel = AccountViewModel(fakeRepo, emptyList())
        var capturedEmail: String? = null

        rule.setContent {
            CurioTheme {
                val uiState by viewModel.uiState.collectAsState()
                LoginScreen(
                    uiState = uiState,
                    onSignIn = { _, _ -> },
                    onGoToRegister = {},
                    onForgotPassword = { capturedEmail = it },
                    onBack = {},
                )
            }
        }

        rule.onNodeWithTag("email_field").performTextInput("test@example.com")
        rule.onNodeWithTag("forgot_password_button").assertExists().performClick()
        assertEquals("test@example.com", capturedEmail)
    }
}
