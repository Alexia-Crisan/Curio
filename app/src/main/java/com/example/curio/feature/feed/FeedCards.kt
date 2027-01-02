package com.example.curio.feature.feed

import android.net.Uri
import com.example.curio.domain.AccentContrast
import com.example.curio.ui.bodyFor
import com.example.curio.ui.current
import com.example.curio.ui.displayBody
import com.example.curio.ui.displayMediaAlt
import com.example.curio.ui.displayQuiz
import com.example.curio.ui.displayTitle
import com.example.curio.ui.topicDisplayName
import com.example.curio.ui.titleFor
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.example.curio.R
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.FeedItemKind
import com.example.curio.domain.PickReason
import com.example.curio.domain.ReviewReason

@Composable
fun DiscoveryCard(
    d: Discovery,
    saved: Boolean,
    onSave: () -> Unit,
    onQuizAnswered: (String, Boolean) -> Unit = { _, _ -> },
    onOpenDetail: (() -> Unit)? = null,
    isCurrentPage: Boolean = true,
    pickReason: PickReason? = null,
    reviewReason: ReviewReason? = null,
    kind: FeedItemKind = FeedItemKind.REGULAR,
) {
    val reasonText = formatReason(pickReason, reviewReason)
    val labelText = if (kind == FeedItemKind.REVIEW) {
        stringResource(R.string.card_label_review)
    } else {
        when (d.type) {
            ContentType.FACT -> stringResource(R.string.card_label_did_you_know)
            ContentType.ARTICLE -> stringResource(R.string.card_label_mini_article)
            ContentType.QUIZ -> stringResource(R.string.card_label_test_yourself)
            ContentType.IMAGE -> stringResource(R.string.card_label_image_discovery)
            ContentType.VIDEO -> stringResource(R.string.card_label_video_discovery)
            else -> stringResource(R.string.card_label_did_you_know)
        }
    }

    CardScaffold(d, saved, onSave, onOpenDetail, reasonText = reasonText) {
        when (d.type) {
            ContentType.FACT -> FactContent(d, labelText, reasonText)
            ContentType.ARTICLE -> ArticleContent(d, labelText, reasonText)
            ContentType.QUIZ -> QuizContent(d, labelText, reasonText) { correct -> onQuizAnswered(d.id, correct) }
            ContentType.IMAGE -> ImageContent(d, labelText, reasonText)
            ContentType.VIDEO -> VideoContent(d, labelText, reasonText, isCurrentPage)
            else -> FactContent(d, labelText, reasonText)
        }
    }
}

@Composable
private fun formatReason(pickReason: PickReason?, reviewReason: ReviewReason?): String? {
    return when {
        reviewReason is ReviewReason.WrongQuiz -> {
            val count = reviewReason.daysAgo.coerceAtLeast(1)
            pluralStringResource(R.plurals.reason_review_quiz, count, count)
        }
        reviewReason is ReviewReason.DetailRead -> {
            val count = reviewReason.daysAgo.coerceAtLeast(1)
            pluralStringResource(R.plurals.reason_review_read, count, count)
        }
        pickReason is PickReason.Continue -> {
            stringResource(R.string.reason_continue, topicDisplayName(pickReason.topicId, pickReason.topicName))
        }
        pickReason is PickReason.Interest -> {
            if (pickReason.saved > 0) {
                pluralStringResource(R.plurals.reason_interest_saved, pickReason.saved, pickReason.saved, topicDisplayName(pickReason.topicId, pickReason.topicName))
            } else if (pickReason.noted > 0) {
                stringResource(R.string.reason_interest_noted, topicDisplayName(pickReason.topicId, pickReason.topicName))
            } else if (pickReason.read > 0) {
                stringResource(R.string.reason_interest_read, topicDisplayName(pickReason.topicId, pickReason.topicName))
            } else {
                null
            }
        }
        pickReason is PickReason.NewTopic -> {
            stringResource(R.string.reason_new_topic)
        }
        else -> null
    }
}

@Composable
private fun CardScaffold(
    d: Discovery,
    saved: Boolean,
    onSave: () -> Unit,
    onOpenDetail: (() -> Unit)? = null,
    reasonText: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val accent = Color(AccentContrast.readable(d.accentColor))
    val cd = buildString {
        append(d.displayTitle())
        if (!reasonText.isNullOrBlank()) {
            append(", ")
            append(reasonText)
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(accent, lerp(accent, Color.Black, 0.55f))))
            .semantics { contentDescription = cd }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Spacer(Modifier.height(56.dp))
            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val scroll = remember(d.id) { ScrollState(0) }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(scroll)
                        .heightIn(min = maxHeight)
                        .padding(start = 28.dp, end = 32.dp, top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.Center,
                    content = content,
                )
                if (scroll.canScrollForward) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(32.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onOpenDetail != null) {
                        val detailText = stringResource(R.string.feed_open_detail)
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable(onClickLabel = detailText, onClick = onOpenDetail)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = detailText,
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                    val shareText = stringResource(R.string.share_action)
                    val context = LocalContext.current
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .widthIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable(onClickLabel = shareText) {
                                com.example.curio.data.user.ShareHelper.shareDiscovery(context, d.id, d.titleFor(current()), d.bodyFor(current()), d.source.url)
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = shareText,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { uriHandler.openUri(d.source.url) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = d.source.name,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 8.dp, end = 12.dp)
        ) { SaveButton(saved, onSave) }
    }
}

@Composable
private fun Label(text: String, reason: String? = null) {
    Column {
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.sp,
        )
        if (!reason.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = reason,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun ColumnScope.FactContent(d: Discovery, labelText: String, reasonText: String?) {
    Label(labelText, reasonText)
    Text(d.displayTitle(), color = Color.White, fontSize = 38.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold)
    d.displayBody()?.let {
        Spacer(Modifier.height(20.dp))
        Text(it, color = Color.White.copy(alpha = 0.9f), fontSize = 18.sp, lineHeight = 26.sp)
    }
}

@Composable
private fun ColumnScope.ArticleContent(d: Discovery, labelText: String, reasonText: String?) {
    Label(labelText, reasonText)
    Text(d.displayTitle(), color = Color.White, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(16.dp))
    Box(
        Modifier
            .width(48.dp)
            .height(3.dp)
            .background(Color.White.copy(alpha = 0.6f))
    )
    d.displayBody()?.let {
        Spacer(Modifier.height(16.dp))
        Text(it, color = Color.White.copy(alpha = 0.92f), fontSize = 17.sp, lineHeight = 26.sp)
    }
}

@Composable
private fun ColumnScope.QuizContent(d: Discovery, labelText: String, reasonText: String?, onAnswered: (Boolean) -> Unit) {
    val quiz = d.displayQuiz() ?: return
    var selected by rememberSaveable(d.id) { mutableStateOf<Int?>(null) }

    Label(labelText, reasonText)
    Text(quiz.question, color = Color.White, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(24.dp))

    quiz.options.forEachIndexed { i, option ->
        val answered = selected != null
        val target = when {
            !answered -> Color.Black.copy(alpha = 0.28f)
            i == quiz.correctIndex -> Color(0xFF15803D)
            i == selected -> Color(0xFFB91C1C)
            else -> Color.Black.copy(alpha = 0.18f)
        }
        val bg by animateColorAsState(target, label = "option")
        Box(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .clickable(enabled = !answered) {
                    selected = i
                    onAnswered(i == quiz.correctIndex)
                }
                .padding(16.dp)
        ) { Text(option, color = Color.White, fontSize = 17.sp) }
    }

    AnimatedVisibility(visible = selected != null) {
        Text(
            quiz.explanation,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

/** Shown in place of a picture or video that cannot be loaded, so the card still says what it was about. */
@Composable
private fun MediaFallback(alt: String?, height: Dp) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = alt ?: stringResource(R.string.media_unavailable),
            color = Color.White,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ColumnScope.ImageContent(d: Discovery, labelText: String, reasonText: String?) {
    Label(labelText, reasonText)
    d.mediaUrl?.let { url ->
        var failed by remember(url) { mutableStateOf(false) }
        if (failed) {
            MediaFallback(d.displayMediaAlt(), 240.dp)
        } else {
            AsyncImage(
                model = url,
                contentDescription = d.displayMediaAlt() ?: d.displayTitle(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop,
                onError = { failed = true },
            )
        }
        Spacer(Modifier.height(16.dp))
    }
    Text(d.displayTitle(), color = Color.White, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
    d.displayBody()?.let {
        Spacer(Modifier.height(12.dp))
        Text(it, color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp, lineHeight = 22.sp)
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun ColumnScope.VideoContent(d: Discovery, labelText: String, reasonText: String?, isCurrentPage: Boolean) {
    val context = LocalContext.current
    var isMuted by remember { mutableStateOf(true) }
    val animatorsEnabled = android.provider.Settings.Global.getFloat(
        context.contentResolver,
        android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    ) > 0f
    // With animations off on the phone, a video waits for a tap.
    var isPlayingByUser by remember { mutableStateOf(animatorsEnabled) }
    var failed by remember(d.mediaUrl) { mutableStateOf(d.mediaUrl == null) }

    val exoPlayer = remember(d.mediaUrl) {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    failed = true
                }
            })
            d.mediaUrl?.let { url ->
                setMediaItem(MediaItem.fromUri(Uri.parse(url)))
                prepare()
                repeatMode = Player.REPEAT_MODE_ONE
            }
        }
    }

    LaunchedEffect(isCurrentPage, isPlayingByUser) {
        exoPlayer.playWhenReady = isCurrentPage && isPlayingByUser
    }

    // Directly on the event: after Home there may be no new frame that would run an effect.
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { exoPlayer.playWhenReady = false }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { exoPlayer.playWhenReady = isCurrentPage && isPlayingByUser }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    Label(labelText, reasonText)
    if (failed) {
        MediaFallback(d.displayMediaAlt(), 220.dp)
    } else {
        Box(
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            val playPauseText = stringResource(if (isPlayingByUser) R.string.video_pause else R.string.video_play)
            val videoText = d.displayMediaAlt() ?: d.displayTitle()
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(onClickLabel = playPauseText) { isPlayingByUser = !isPlayingByUser }
                    .semantics { contentDescription = videoText },
                contentAlignment = Alignment.Center,
            ) {
                if (!isPlayingByUser) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(64.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { isMuted = !isMuted },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = if (isMuted) stringResource(R.string.video_sound_off) else stringResource(R.string.video_sound_on),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Text(d.displayTitle(), color = Color.White, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
    d.displayBody()?.let {
        Spacer(Modifier.height(8.dp))
        Text(it, color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp, lineHeight = 22.sp)
    }
}

@Composable
private fun SaveButton(saved: Boolean, onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val scale = remember { Animatable(1f) }
    LaunchedEffect(saved) {
        if (saved) {
            scale.animateTo(1.4f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            scale.animateTo(1f)
        }
    }
    val contentDesc = if (saved) stringResource(R.string.card_unsave) else stringResource(R.string.card_save)
    Box(
        modifier = Modifier
            .scale(scale.value)
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable(onClickLabel = contentDesc) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = contentDesc,
            tint = if (saved) Color(0xFFFFA3B5) else Color.White,
            modifier = Modifier.size(24.dp),
        )
    }
}
