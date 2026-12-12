package com.example.curio.feature.account

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.testing.FakeAccountRepository
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ForgotPasswordScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun sentStateShowsAddressAndDisabledResendWhenSecondsLeft() {
        val fakeRepo = FakeAccountRepository()
        val viewModel = AccountViewModel(fakeRepo, emptyList())

        rule.setContent {
            CurioTheme {
                val uiState by viewModel.uiState.collectAsState()
                val state = uiState.copy(resetSentTo = "test@example.com", resendSecondsLeft = 45)
                ForgotPasswordScreen(
                    initialEmail = "test@example.com",
                    uiState = state,
                    onSendReset = {},
                    onBack = {},
                )
            }
        }

        val expectedSentText = ctx.getString(R.string.account_reset_sent, "test@example.com")
        rule.onNodeWithText(expectedSentText).assertExists()

        val resendText = ctx.getString(R.string.account_reset_resend, 45)
        rule.onNodeWithText(resendText).assertIsNotEnabled()
    }
}
