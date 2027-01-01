package com.example.curio.feature.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.example.curio.ui.displayTitle
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.curio.R
import com.example.curio.domain.Theme
import com.example.curio.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegisterScreen(
    availableThemes: List<Theme>,
    uiState: AccountUiState,
    onRegister: (String, String, String, List<String>) -> Unit,
    onGoToLogin: () -> Unit,
    onBack: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val selectedThemes = remember { mutableStateListOf<String>() }

    val nameErrorText = uiState.nameErrorRes?.let { stringResource(it) }
    val emailErrorText = uiState.emailErrorRes?.let { stringResource(it) }
    val passwordErrorText = uiState.passwordErrorRes?.let { stringResource(it) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.account_register_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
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
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.account_display_name)) },
                isError = uiState.nameErrorRes != null,
                supportingText = uiState.nameErrorRes?.let { res -> { Text(stringResource(res)) } },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(if (nameErrorText != null) Modifier.semantics { error(nameErrorText) } else Modifier)
                    .testTag("name_field"),
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.account_email)) },
                isError = uiState.emailErrorRes != null,
                supportingText = uiState.emailErrorRes?.let { res -> { Text(stringResource(res)) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(if (emailErrorText != null) Modifier.semantics { error(emailErrorText) } else Modifier)
                    .testTag("register_email_field"),
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.account_password)) },
                isError = uiState.passwordErrorRes != null,
                supportingText = uiState.passwordErrorRes?.let { res -> { Text(stringResource(res)) } },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = stringResource(if (passwordVisible) R.string.account_hide_password else R.string.account_show_password)
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(if (passwordErrorText != null) Modifier.semantics { error(passwordErrorText) } else Modifier)
                    .testTag("register_password_field"),
            )

            Column(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.account_select_themes), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(Spacing.xs))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    availableThemes.forEach { theme ->
                        val selected = theme.id in selectedThemes
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) selectedThemes.remove(theme.id) else selectedThemes.add(theme.id)
                            },
                            label = { Text(theme.displayTitle()) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                uiState.themeErrorRes?.let { res ->
                    Text(stringResource(res), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            uiState.generalErrorRes?.let { res ->
                Text(stringResource(res), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(Spacing.sm))

            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { onRegister(name, email, password, selectedThemes.toList()) },
                    enabled = !uiState.isLoading,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("register_button"),
                ) {
                    Text(stringResource(R.string.account_register_button), style = MaterialTheme.typography.labelLarge)
                }
            }

            TextButton(
                onClick = onGoToLogin,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.account_have_account))
            }
        }
    }
}
