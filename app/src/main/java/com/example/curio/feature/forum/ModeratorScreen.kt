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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.curio.R
import com.example.curio.domain.ModerationCodeText
import com.example.curio.domain.Reply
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
    heldReplies: List<Reply> = emptyList(),
    themeTitleOf: (String) -> String = { it },
    onBack: () -> Unit,
) {
    var rejectingPath by remember { mutableStateOf<String?>(null) }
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
        if (queue.isEmpty() && heldReplies.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.xl),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(R.string.forum_moderation_empty))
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
            if (queue.isNotEmpty()) {
                item(key = "h-threads") { SectionTitle(stringResource(R.string.forum_moderation_threads)) }
                items(queue, key = { "t-${it.id}" }) { thread ->
                    val path = "threads/${thread.id}"
                    HeldPostCard(
                        title = thread.title,
                        author = thread.authorName,
                        body = thread.body,
                        sourceUrl = thread.sourceUrl,
                        reason = heldReason(thread.moderationCode, thread.moderationReason, themeTitleOf(thread.themeId)),
                        onApprove = { viewModel.setStatus(path, "approved", null) },
                        onReject = { rejectingPath = path },
                    )
                }
            }
            if (heldReplies.isNotEmpty()) {
                item(key = "h-replies") { SectionTitle(stringResource(R.string.forum_moderation_replies)) }
                items(heldReplies, key = { "r-${it.threadId}-${it.id}" }) { reply ->
                    val path = "threads/${reply.threadId}/replies/${reply.id}"
                    HeldPostCard(
                        title = null,
                        author = reply.authorName,
                        body = reply.body,
                        sourceUrl = reply.sourceUrl,
                        reason = heldReason(reply.moderationCode, reply.moderationReason, ""),
                        onApprove = { viewModel.setStatus(path, "approved", null) },
                        onReject = { rejectingPath = path },
                    )
                }
            }
        }
    }

    if (rejectingPath != null) {
        AlertDialog(
            onDismissRequest = { rejectingPath = null },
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
                        rejectingPath?.let { path ->
                            viewModel.setStatus(path, "rejected", rejectReason)
                        }
                        rejectingPath = null
                        rejectReason = ""
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.forum_reject))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { rejectingPath = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.settings_reset_cancel))
                }
            }
        )
    }
}

/** Codes about the theme need its name; a reply does not know it, so it shows the text written by the server. */
@Composable
private fun heldReason(code: String?, serverText: String?, themeTitle: String): String? {
    val context = LocalContext.current
    val needsTheme = code == "off_topic" || code == "partly_off_topic"
    if (needsTheme && themeTitle.isBlank()) return serverText
    return ModerationCodeText.resolve(code, serverText, themeTitle, context)
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Spacing.sm))
}

@Composable
private fun HeldPostCard(
    title: String?,
    author: String,
    body: String,
    sourceUrl: String?,
    reason: String?,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    Card(
        colors = curioCardColors(),
        elevation = curioCardElevation(),
        border = curioCardBorder(false),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleMedium)
            Text(author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(body, style = MaterialTheme.typography.bodyMedium)
            if (!sourceUrl.isNullOrBlank()) {
                Text(stringResource(R.string.forum_source, sourceUrl), style = MaterialTheme.typography.bodySmall)
            }
            if (!reason.isNullOrBlank()) {
                Text(
                    stringResource(R.string.forum_moderation_reason, reason),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = onApprove, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.forum_approve))
                }
                Button(onClick = onReject, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.forum_reject))
                }
            }
        }
    }
}
