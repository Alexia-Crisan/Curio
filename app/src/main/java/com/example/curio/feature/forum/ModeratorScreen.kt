package com.example.curio.feature.forum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.curio.R
import com.example.curio.domain.Thread
import com.example.curio.ui.theme.Spacing
import com.example.curio.ui.theme.curioCardBorder
import com.example.curio.ui.theme.curioCardColors
import com.example.curio.ui.theme.curioCardElevation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeratorScreen(
    viewModel: ModeratorViewModel,
    queue: List<Thread>,
    onBack: () -> Unit,
) {
    var rejectingThreadId by remember { mutableStateOf<String?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.forum_moderation)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        if (queue.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.xl),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(R.string.forum_empty_threads))
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            items(queue, key = { it.id }) { thread ->
                Card(
                    colors = curioCardColors(),
                    elevation = curioCardElevation(),
                    border = curioCardBorder(false),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Text(thread.title, style = MaterialTheme.typography.titleMedium)
                        Text(thread.body, style = MaterialTheme.typography.bodyMedium)
                        if (!thread.sourceUrl.isNullOrBlank()) {
                            Text(stringResource(R.string.forum_source, thread.sourceUrl), style = MaterialTheme.typography.bodySmall)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Button(
                                onClick = { viewModel.setStatus("threads/${thread.id}", "approved", null) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.forum_approve))
                            }
                            Button(
                                onClick = { rejectingThreadId = thread.id },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.forum_reject))
                            }
                        }
                    }
                }
            }
        }
    }

    if (rejectingThreadId != null) {
        AlertDialog(
            onDismissRequest = { rejectingThreadId = null },
            title = { Text(stringResource(R.string.forum_reject)) },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text(stringResource(R.string.forum_reason_hint)) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        rejectingThreadId?.let { id ->
                            viewModel.setStatus("threads/$id", "rejected", rejectReason)
                        }
                        rejectingThreadId = null
                        rejectReason = ""
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.forum_reject))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { rejectingThreadId = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.settings_reset_cancel))
                }
            }
        )
    }
}
