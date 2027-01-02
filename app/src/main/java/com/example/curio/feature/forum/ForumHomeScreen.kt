package com.example.curio.feature.forum

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.curio.R
import com.example.curio.domain.Theme
import com.example.curio.domain.Thread
import com.example.curio.ui.displayTitle
import com.example.curio.ui.theme.Spacing
import com.example.curio.ui.theme.curioCardBorder
import com.example.curio.ui.theme.curioCardColors
import com.example.curio.ui.theme.curioCardElevation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumHomeScreen(
    uiState: ForumUiState,
    availableThemes: List<Theme>,
    onSelectTheme: (String) -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenCompose: (themeId: String?) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenModeration: () -> Unit,
) {
    val currentUser = uiState.currentUser
    if (currentUser == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.forum_title)) },
                    actions = {
                        IconButton(
                            onClick = onOpenLogin,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = stringResource(R.string.account_title))
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(Spacing.xl),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.forum_signed_out_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onOpenLogin,
                    modifier = Modifier.padding(top = Spacing.lg).heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.forum_sign_in))
                }
            }
        }
        return
    }

    val followedThemeIds = currentUser.themes.toSet()
    val sortedThemes = availableThemes.sortedByDescending { it.id in followedThemeIds }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.forum_title)) },
                actions = {
                    if (currentUser.role == "moderator") {
                        IconButton(
                            onClick = onOpenModeration,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = stringResource(R.string.forum_moderation))
                        }
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AccountCircle, contentDescription = stringResource(R.string.account_title))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onOpenCompose(uiState.selectedThemeId.takeIf { it.isNotBlank() }) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.forum_new_thread))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    items(sortedThemes, key = { it.id }) { theme ->
                        FilterChip(
                            selected = theme.id == uiState.selectedThemeId,
                            onClick = { onSelectTheme(theme.id) },
                            label = { Text(theme.displayTitle()) },
                            enabled = theme.available,
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            if (currentUser != null && uiState.myThreads.isNotEmpty()) {
                item {
                    Text(stringResource(R.string.forum_my_posts), style = MaterialTheme.typography.titleMedium)
                }
                items(uiState.myThreads, key = { "my_${it.id}" }) { thread ->
                    ThreadItem(thread = thread, showStatusBadge = true, onClick = { onOpenThread(thread.id) })
                }
            }

            item {
                Text(stringResource(R.string.forum_title), style = MaterialTheme.typography.titleMedium)
            }

            if (uiState.approvedThreads.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.forum_empty_threads),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(uiState.approvedThreads, key = { it.id }) { thread ->
                    ThreadItem(thread = thread, showStatusBadge = false, onClick = { onOpenThread(thread.id) })
                }
            }
        }
    }
}

@Composable
fun ThreadItem(thread: Thread, showStatusBadge: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp),
        colors = curioCardColors(),
        elevation = curioCardElevation(),
        border = curioCardBorder(false),
    ) {
        Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(thread.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (showStatusBadge) {
                    StatusBadge(status = thread.status)
                }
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

@Composable
fun StatusBadge(status: String) {
    val (text, containerColor, contentColor) = when (status) {
        "pending", "needs_review" -> Triple(
            stringResource(R.string.forum_status_under_review),
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        "approved" -> Triple(
            stringResource(R.string.forum_status_published),
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        "rejected" -> Triple(
            stringResource(R.string.forum_status_rejected),
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
        else -> return
    }
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.semantics { contentDescription = text }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
        )
    }
}
