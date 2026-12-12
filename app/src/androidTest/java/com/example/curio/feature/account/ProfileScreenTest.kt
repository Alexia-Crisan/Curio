package com.example.curio.feature.account

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.curio.domain.UserProfile
import com.example.curio.testing.FakeAccountRepository
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileScreenTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun saveButtonDisabledUntilNameChanges() {
        val fakeRepo = FakeAccountRepository()
        val viewModel = AccountViewModel(fakeRepo, emptyList())
        val user = UserProfile("uid1", "Initial Name", listOf("space"), email = "test@example.com")

        rule.setContent {
            CurioTheme {
                val uiState by viewModel.uiState.collectAsState()
                ProfileScreen(
                    user = user,
                    availableThemes = emptyList(),
                    uiState = uiState,
                    onSaveProfile = { _, _ -> },
                    onChangePassword = { _, _, _, _ -> },
                    onConsumeInfo = {},
                    onSignOut = {},
                    onDeleteAccount = {},
                    onSendEmailVerification = {},
                    onReloadUser = {},
                    onBack = {},
                )
            }
        }

        rule.onNodeWithTag("profile_save_button").assertIsNotEnabled()
        rule.onNodeWithTag("profile_name_field").performTextInput(" Updated")
        rule.onNodeWithTag("profile_save_button").assertIsEnabled()
    }
}
