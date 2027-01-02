package com.example.curio.feature.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.curio.R
import com.example.curio.di.AppContainer
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.feature.feed.DiscoveryCard
import com.example.curio.ui.theme.Spacing
import com.example.curio.ui.bodyFor
import com.example.curio.ui.current
import com.example.curio.ui.displayBody
import com.example.curio.ui.displayTitle
import com.example.curio.ui.titleFor

import androidx.compose.material.icons.filled.Share

/** The card fills its parent, so it needs a fixed height inside a page that scrolls. */
private val CARD_HEIGHT = 560.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    container: AppContainer,
    id: String,
    onBack: () -> Unit,
) {
    val vm: DetailViewModel = viewModel(factory = DetailViewModel.factory(container, id))
    val discovery by vm.discovery.collectAsStateWithLifecycle()
    val isSaved by vm.isSaved.collectAsStateWithLifecycle()
    val note by vm.note.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> vm.onVisible()
                Lifecycle.Event.ON_PAUSE -> vm.onHidden()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            vm.onHidden()
        }
    }

    val d = discovery ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(d.displayTitle(), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
                actions = {
                    val shareText = stringResource(R.string.share_action)
                    val context = androidx.compose.ui.platform.LocalContext.current
                    IconButton(onClick = {
                        com.example.curio.data.user.ShareHelper.shareDiscovery(context, d.id, d.titleFor(current()), d.bodyFor(current()), d.source.url)
                    }) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = shareText,
                        )
                    }
                    IconButton(onClick = vm::toggleSave) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = if (isSaved) stringResource(R.string.card_unsave) else stringResource(R.string.card_save),
                            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                },
            )
        },
    ) { padding ->
        DetailContent(
            d = d,
            isSaved = isSaved,
            note = note,
            onToggleSave = vm::toggleSave,
            onQuizAnswered = vm::onQuizAnswered,
            onSaveNote = vm::saveNote,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
internal fun DetailContent(
    d: Discovery,
    isSaved: Boolean,
    note: String?,
    onToggleSave: () -> Unit,
    onQuizAnswered: (String, Boolean) -> Unit,
    onSaveNote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasMedia = d.type == ContentType.IMAGE || d.type == ContentType.VIDEO
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.xl),
    ) {
        if (hasMedia || d.type == ContentType.QUIZ) {
            Box(Modifier.fillMaxWidth().height(CARD_HEIGHT)) {
                DiscoveryCard(
                    d = d,
                    saved = isSaved,
                    onSave = onToggleSave,
                    onQuizAnswered = onQuizAnswered,
                    isCurrentPage = true,
                )
            }
            Spacer(Modifier.height(Spacing.lg))
        }
        if (!hasMedia) {
            Text(d.displayTitle(), style = MaterialTheme.typography.headlineMedium)
            d.displayBody()?.let { body ->
                Spacer(Modifier.height(Spacing.md))
                Text(body, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (isSaved) {
            Spacer(Modifier.height(Spacing.lg))
            NoteSection(note = note, onSave = onSaveNote)
        }
        Spacer(Modifier.height(Spacing.lg))
        Text(
            text = "${d.source.name} (${d.source.license})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
