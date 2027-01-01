package com.example.curio.feature.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.curio.ui.displayTitle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.curio.R
import com.example.curio.domain.Theme
import com.example.curio.domain.UserProfile
import com.example.curio.ui.theme.Spacing
import com.example.curio.ui.theme.curioCardBorder
import com.example.curio.ui.theme.curioCardColors
import com.example.curio.ui.theme.curioCardElevation

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    user: UserProfile,
    availableThemes: List<Theme>,
    uiState: AccountUiState,
    onSaveProfile: (String, List<String>) -> Unit,
    onChangePassword: (String, String, String, () -> Unit) -> Unit,
    onConsumeInfo: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onSendEmailVerification: () -> Unit,
    onReloadUser: () -> Unit,
    onBack: () -> Unit,
) {
    var name by rememberSaveable(user.displayName) { mutableStateOf(user.displayName) }
    val selectedThemes = remember(user.themes) { mutableStateListOf(*user.themes.toTypedArray()) }
    val themesList = selectedThemes.toList()

    val isChanged = name.trim() != user.displayName || themesList != user.themes
    val isValidName = name.isNotBlank() && name.trim().length <= 30
    val canSave = isChanged && isValidName && themesList.isNotEmpty()

    var confirmDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showChangePasswordDialog by rememberSaveable { mutableStateOf(false) }
    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var currentVisible by rememberSaveable { mutableStateOf(false) }
    var newVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val infoText = uiState.infoRes?.let { stringResource(it) }
    LaunchedEffect(infoText) {
        if (infoText != null) {
            snackbarHostState.showSnackbar(infoText)
            onConsumeInfo()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.account_profile_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header card
            Card(
                colors = curioCardColors(),
                elevation = curioCardElevation(),
                border = curioCardBorder(false),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    Modifier.padding(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    Text(user.displayName, style = MaterialTheme.typography.titleLarge)
                    Text(user.email.ifEmpty { user.uid }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(Spacing.xs))
                    if (user.isEmailVerified) {
                        Text(
                            text = stringResource(R.string.account_email_verified),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            if (!user.isEmailVerified) {
                Card(
                    colors = curioCardColors(),
                    elevation = curioCardElevation(),
                    border = curioCardBorder(false),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        Modifier.padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Text(stringResource(R.string.account_verify_email_prompt), style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End),
                        ) {
                            TextButton(onClick = onSendEmailVerification) {
                                Text(stringResource(R.string.account_resend_email))
                            }
                            TextButton(onClick = onReloadUser) {
                                Text(stringResource(R.string.account_check_verified))
                            }
                        }
                    }
                }
            }

            // Profil section
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(stringResource(R.string.account_profile_section), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 30) name = it },
                    label = { Text(stringResource(R.string.account_display_name)) },
                    isError = uiState.nameErrorRes != null,
                    supportingText = {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            uiState.nameErrorRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) } ?: Spacer(Modifier)
                            Text("${name.length}/30")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_field"),
                )

                Text(stringResource(R.string.account_select_themes), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    availableThemes.forEach { theme ->
                        val selected = theme.id in selectedThemes
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) {
                                    if (selectedThemes.size > 1) selectedThemes.remove(theme.id)
                                } else {
                                    selectedThemes.add(theme.id)
                                }
                            },
                            label = { Text(theme.displayTitle()) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                uiState.themeErrorRes?.let { res ->
                    Text(stringResource(res), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = { onSaveProfile(name, themesList) },
                    enabled = canSave && !uiState.isLoading,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("profile_save_button"),
                ) {
                    Text(stringResource(R.string.account_save_profile), style = MaterialTheme.typography.labelLarge)
                }
            }

            uiState.generalErrorRes?.let { res ->
                Text(stringResource(res), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(Spacing.md))

            OutlinedButton(
                onClick = { showChangePasswordDialog = true },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("change_password_button"),
            ) {
                Text(stringResource(R.string.account_change_password), style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = onSignOut,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.account_sign_out), style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = { confirmDeleteDialog = true },
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.account_delete), style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showChangePasswordDialog) {
        AlertDialog(
            onDismissRequest = { showChangePasswordDialog = false },
            title = { Text(stringResource(R.string.account_change_password)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        label = { Text(stringResource(R.string.account_current_password)) },
                        visualTransformation = if (currentVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { currentVisible = !currentVisible }) {
                                Icon(if (currentVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("current_password_field"),
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text(stringResource(R.string.account_new_password)) },
                        visualTransformation = if (newVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { newVisible = !newVisible }) {
                                Icon(if (newVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("new_password_field"),
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text(stringResource(R.string.account_confirm_password)) },
                        visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { confirmVisible = !confirmVisible }) {
                                Icon(if (confirmVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("confirm_password_field"),
                    )
                    uiState.passwordErrorRes?.let { res ->
                        Text(stringResource(res), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onChangePassword(currentPassword, newPassword, confirmPassword) {
                            showChangePasswordDialog = false
                            currentPassword = ""
                            newPassword = ""
                            confirmPassword = ""
                        }
                    },
                ) {
                    Text(stringResource(R.string.note_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordDialog = false }) {
                    Text(stringResource(R.string.settings_reset_cancel))
                }
            },
        )
    }

    if (confirmDeleteDialog) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            title = { Text(stringResource(R.string.account_delete_confirm_title)) },
            text = { Text(stringResource(R.string.account_delete_confirm_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDeleteDialog = false
                        onDeleteAccount()
                    },
                ) {
                    Text(stringResource(R.string.account_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteDialog = false }) {
                    Text(stringResource(R.string.settings_reset_cancel))
                }
            },
        )
    }
}
