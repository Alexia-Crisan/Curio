package com.example.curio.feature.forum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.curio.R
import com.example.curio.domain.PostRules
import com.example.curio.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeScreen(
    viewModel: ComposeViewModel,
    themeTitle: String? = null,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
) {
    val title by viewModel.title.collectAsStateWithLifecycle()
    val body by viewModel.body.collectAsStateWithLifecycle()
    val sourceUrl by viewModel.sourceUrl.collectAsStateWithLifecycle()

    val titleProblem by viewModel.titleProblem.collectAsStateWithLifecycle()
    val bodyProblem by viewModel.bodyProblem.collectAsStateWithLifecycle()
    val sourceProblem by viewModel.sourceProblem.collectAsStateWithLifecycle()

    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessageRes by viewModel.errorMessageRes.collectAsStateWithLifecycle()

    val titleErrorText = when (titleProblem) {
        PostRules.Problem.TITLE_SHORT -> stringResource(R.string.forum_error_title_short)
        PostRules.Problem.TITLE_LONG -> stringResource(R.string.forum_error_title_long)
        else -> null
    }

    val bodyErrorText = when (bodyProblem) {
        PostRules.Problem.BODY_EMPTY -> stringResource(R.string.forum_error_body_empty)
        PostRules.Problem.BODY_LONG -> stringResource(R.string.forum_error_body_long)
        else -> null
    }

    val sourceErrorText = when (sourceProblem) {
        PostRules.Problem.SOURCE_NOT_HTTPS -> stringResource(R.string.forum_error_source_not_https)
        PostRules.Problem.SOURCE_LONG -> stringResource(R.string.forum_error_source_long)
        else -> null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.forum_new_thread)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!themeTitle.isNullOrBlank()) {
                Text(
                    stringResource(R.string.forum_field_theme, themeTitle),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = viewModel::onTitleChanged,
                label = { Text(stringResource(R.string.forum_field_title)) },
                isError = titleErrorText != null,
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        if (titleErrorText != null) {
                            Text(titleErrorText, color = MaterialTheme.colorScheme.error)
                        }
                        Text("${title.length}/${PostRules.TITLE_MAX}")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        if (titleErrorText != null) error(titleErrorText)
                    }
            )

            OutlinedTextField(
                value = body,
                onValueChange = viewModel::onBodyChanged,
                label = { Text(stringResource(R.string.forum_field_body)) },
                isError = bodyErrorText != null,
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        if (bodyErrorText != null) {
                            Text(bodyErrorText, color = MaterialTheme.colorScheme.error)
                        }
                        Text("${body.length}/${PostRules.BODY_MAX}")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        if (bodyErrorText != null) error(bodyErrorText)
                    }
            )

            OutlinedTextField(
                value = sourceUrl,
                onValueChange = viewModel::onSourceChanged,
                label = { Text(stringResource(R.string.forum_field_source)) },
                isError = sourceErrorText != null,
                supportingText = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        if (sourceErrorText != null) {
                            Text(sourceErrorText, color = MaterialTheme.colorScheme.error)
                        }
                        Text("${sourceUrl.length}/${PostRules.SOURCE_MAX}")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        if (sourceErrorText != null) error(sourceErrorText)
                    }
            )

            errorMessageRes?.let { res ->
                Text(stringResource(res), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { viewModel.submit(onSuccess) },
                    enabled = !isLoading && titleProblem == null && bodyProblem == null && sourceProblem == null,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.forum_submit))
                }
            }
        }
    }
}
