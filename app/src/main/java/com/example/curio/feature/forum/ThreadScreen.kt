package com.example.curio.feature.forum

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.curio.R
import com.example.curio.domain.ModerationCodeText
import com.example.curio.domain.PostRules
import com.example.curio.domain.Reply
import com.example.curio.domain.Thread
import com.example.curio.ui.current
import com.example.curio.ui.theme.Spacing
import com.example.curio.ui.theme.curioCardBorder
import com.example.curio.ui.theme.curioCardColors
import com.example.curio.ui.theme.curioCardElevation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadScreen(
    uiState: ThreadUiState,
    onBack: () -> Unit,
    onEditThread: () -> Unit,
    onDeleteThread: () -> Unit,
    onCreateReply: (String, String?) -> Unit,
    onUpdateReply: (String, String, String?) -> Unit,
    onDeleteReply: (String) -> Unit,
    onReport: (String, String) -> Unit,
    onTranslate: (String, String) -> Unit = { _, _ -> },
    onToggleOriginal: (String) -> Unit = {},
) {
    val thread = uiState.thread
    val currentUser = uiState.currentUser
    val context = LocalContext.current
    val appLang = current().tag

    var replyBody by remember { mutableStateOf("") }
    var replySource by remember { mutableStateOf("") }
    var reportingPath by remember { mutableStateOf<String?>(null) }
    var reportReason by remember { mutableStateOf("") }

    var editingReplyId by remember { mutableStateOf<String?>(null) }
    var editReplyBody by remember { mutableStateOf("") }
    var editReplySource by remember { mutableStateOf("") }

    val replyProblem = PostRules.checkReply(replyBody, replySource)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(thread?.title ?: stringResource(R.string.forum_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (thread != null && currentUser != null && (thread.authorUid == currentUser.uid || currentUser.role == "moderator")) {
                        if (thread.authorUid == currentUser.uid) {
                            IconButton(onClick = onEditThread, modifier = Modifier.heightIn(min = 48.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.forum_edit))
                            }
                        }
                        IconButton(onClick = onDeleteThread, modifier = Modifier.heightIn(min = 48.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.forum_delete))
                        }
                    } else if (thread != null && currentUser != null) {
                        IconButton(onClick = { reportingPath = "threads/${thread.id}" }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Icon(Icons.Default.Warning, contentDescription = stringResource(R.string.forum_report))
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (thread == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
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
            item {
                Card(
                    colors = curioCardColors(),
                    elevation = curioCardElevation(),
                    border = curioCardBorder(false),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(thread.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            if (thread.isMine && thread.status != "approved") {
                                StatusBadge(status = thread.status)
                            }
                        }

                        val threadDetectedLang = uiState.detectedLanguages[thread.id]
                        val threadTranslation = uiState.translations[thread.id]
                        val showThreadTranslate = (threadDetectedLang == "ro" || threadDetectedLang == "en") && threadDetectedLang != appLang

                        if (showThreadTranslate && (threadTranslation == null || threadTranslation.status == TranslateStatus.Idle)) {
                            Text(thread.body, style = MaterialTheme.typography.bodyLarge)
                            TextButton(
                                onClick = { onTranslate(thread.id, thread.body) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.forum_translation_button))
                            }
                        } else if (threadTranslation?.status == TranslateStatus.Downloading || threadTranslation?.status == TranslateStatus.Translating) {
                            Text(thread.body, style = MaterialTheme.typography.bodyLarge)
                            Text(stringResource(R.string.forum_translation_downloading), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        } else if (threadTranslation?.status == TranslateStatus.Translated) {
                            if (threadTranslation.showOriginal) {
                                Text(thread.body, style = MaterialTheme.typography.bodyLarge)
                                TextButton(
                                    onClick = { onToggleOriginal(thread.id) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.forum_translation_button))
                                }
                            } else {
                                Text(threadTranslation.translatedText.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    Text(stringResource(R.string.forum_translation_original), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    TextButton(
                                        onClick = { onToggleOriginal(thread.id) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(stringResource(R.string.forum_translation_original))
                                    }
                                }
                            }
                        } else if (threadTranslation?.status == TranslateStatus.Error) {
                            Text(thread.body, style = MaterialTheme.typography.bodyLarge)
                            threadTranslation.errorMessageRes?.let { resId ->
                                Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            Text(thread.body, style = MaterialTheme.typography.bodyLarge)
                        }

                        if (thread.isMine && thread.status == "rejected") {
                            val modText = ModerationCodeText.resolve(thread.moderationCode, thread.moderationReason, uiState.themeTitle, context)
                            if (!modText.isNullOrBlank()) {
                                Text(
                                    text = "${stringResource(R.string.forum_status_rejected)}: $modText",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        if (!thread.sourceUrl.isNullOrBlank()) {
                            Text(
                                stringResource(R.string.forum_source, thread.sourceUrl),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(thread.sourceUrl))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            // ignore
                                        }
                                    }
                                    .heightIn(min = 48.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(thread.authorName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                Text(stringResource(R.string.forum_reply), style = MaterialTheme.typography.titleMedium)
            }

            items(uiState.replies, key = { it.id }) { reply ->
                Card(
                    colors = curioCardColors(),
                    elevation = curioCardElevation(),
                    border = curioCardBorder(false),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        if (editingReplyId == reply.id) {
                            OutlinedTextField(
                                value = editReplyBody,
                                onValueChange = { editReplyBody = it },
                                label = { Text(stringResource(R.string.forum_reply)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editReplySource,
                                onValueChange = { editReplySource = it },
                                label = { Text(stringResource(R.string.forum_source, "")) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Button(
                                    onClick = {
                                        onUpdateReply(reply.id, editReplyBody, editReplySource)
                                        editingReplyId = null
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.forum_submit))
                                }
                                TextButton(
                                    onClick = { editingReplyId = null },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.settings_reset_cancel))
                                }
                            }
                        } else {
                            val replyDetectedLang = uiState.detectedLanguages[reply.id]
                            val replyTranslation = uiState.translations[reply.id]
                            val showReplyTranslate = (replyDetectedLang == "ro" || replyDetectedLang == "en") && replyDetectedLang != appLang

                            if (showReplyTranslate && (replyTranslation == null || replyTranslation.status == TranslateStatus.Idle)) {
                                Text(reply.body, style = MaterialTheme.typography.bodyMedium)
                                TextButton(
                                    onClick = { onTranslate(reply.id, reply.body) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.forum_translation_button))
                                }
                            } else if (replyTranslation?.status == TranslateStatus.Downloading || replyTranslation?.status == TranslateStatus.Translating) {
                                Text(reply.body, style = MaterialTheme.typography.bodyMedium)
                                Text(stringResource(R.string.forum_translation_downloading), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            } else if (replyTranslation?.status == TranslateStatus.Translated) {
                                if (replyTranslation.showOriginal) {
                                    Text(reply.body, style = MaterialTheme.typography.bodyMedium)
                                    TextButton(
                                        onClick = { onToggleOriginal(reply.id) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(stringResource(R.string.forum_translation_button))
                                    }
                                } else {
                                    Text(replyTranslation.translatedText.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                        Text(stringResource(R.string.forum_translation_original), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        TextButton(
                                            onClick = { onToggleOriginal(reply.id) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(stringResource(R.string.forum_translation_original))
                                        }
                                    }
                                }
                            } else if (replyTranslation?.status == TranslateStatus.Error) {
                                Text(reply.body, style = MaterialTheme.typography.bodyMedium)
                                replyTranslation.errorMessageRes?.let { resId ->
                                    Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                Text(reply.body, style = MaterialTheme.typography.bodyMedium)
                            }

                            if (!reply.sourceUrl.isNullOrBlank()) {
                                Text(
                                    stringResource(R.string.forum_source, reply.sourceUrl),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable {
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(reply.sourceUrl))
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                // ignore
                                            }
                                        }
                                        .heightIn(min = 48.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(reply.authorName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (currentUser != null && (reply.authorUid == currentUser.uid || currentUser.role == "moderator")) {
                                        if (reply.authorUid == currentUser.uid) {
                                            IconButton(
                                                onClick = {
                                                    editingReplyId = reply.id
                                                    editReplyBody = reply.body
                                                    editReplySource = reply.sourceUrl.orEmpty()
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.forum_edit))
                                            }
                                        }
                                        IconButton(
                                            onClick = { onDeleteReply(reply.id) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.forum_delete))
                                        }
                                    } else if (currentUser != null) {
                                        IconButton(
                                            onClick = { reportingPath = "threads/${thread.id}/replies/${reply.id}" },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = stringResource(R.string.forum_report))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    OutlinedTextField(
                        value = replyBody,
                        onValueChange = { replyBody = it },
                        label = { Text(stringResource(R.string.forum_reply)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = replySource,
                        onValueChange = { replySource = it },
                        label = { Text(stringResource(R.string.forum_source, "")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onCreateReply(replyBody, replySource)
                            replyBody = ""
                            replySource = ""
                        },
                        enabled = replyProblem == null,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.forum_reply))
                    }
                    uiState.errorMessageRes?.let { errRes ->
                        Text(
                            text = stringResource(errRes),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    if (reportingPath != null) {
        AlertDialog(
            onDismissRequest = { reportingPath = null },
            title = { Text(stringResource(R.string.forum_report)) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text(stringResource(R.string.forum_reason_hint)) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        reportingPath?.let { path ->
                            onReport(path, reportReason)
                        }
                        reportingPath = null
                        reportReason = ""
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.forum_report))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { reportingPath = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.settings_reset_cancel))
                }
            }
        )
    }
}
