package com.example.curio.feature.feed

import com.example.curio.domain.FeedItemKind
import com.example.curio.ui.displayTitle
import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.curio.R
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.FeedItem
import com.example.curio.hardware.TiltState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun FeedScreen(
    viewModel: FeedViewModel,
    shakes: Flow<Unit> = emptyFlow(),
    shakeEnabled: Boolean = false,
    onBonusRevealed: () -> Unit = {},
    tilt: Flow<TiltState> = emptyFlow(),
    useGyroscope: Boolean = false,
    onOpenDetail: (String) -> Unit = {},
    onDayCompleted: () -> Unit = {},
    onCelebrationVisible: (Boolean) -> Unit = {},
    onOpenProgress: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val savedIds by viewModel.savedIds.collectAsStateWithLifecycle()
    val todayComplete by viewModel.todayComplete.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(shakes, shakeEnabled) {
        if (!shakeEnabled) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            shakes.collect { viewModel.onShake() }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.onScreenPaused() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onScreenResumed() }
    DisposableEffect(Unit) { onDispose { viewModel.onScreenPaused() } }

    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val pastDate = when (val s = state) {
        is FeedUiState.Ready -> if (s.readOnly) s.date else null
        is FeedUiState.PastDayMissing -> s.date
        else -> null
    }

    val fullBleed = (state as? FeedUiState.Ready)?.readOnly == false
    val view = LocalView.current
    DisposableEffect(view, fullBleed) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars
        if (fullBleed) controller?.isAppearanceLightStatusBars = false
        onDispose {
            if (controller != null && previous != null) controller.isAppearanceLightStatusBars = previous
        }
    }

    var celebratingTopicId by rememberSaveable { mutableStateOf<String?>(null) }
    var celebratingStreak by rememberSaveable { mutableStateOf(0) }
    val celebration = celebratingTopicId?.let { FeedEvent.DayCompleted(it, celebratingStreak) }
    LaunchedEffect(celebration != null) { onCelebrationVisible(celebration != null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (pastDate != null) {
                PastDayHeader(date = pastDate, onBack = { backDispatcher?.onBackPressed() })
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (val s = state) {
                    FeedUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                    FeedUiState.NoTheme -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(stringResource(R.string.feed_no_theme), color = MaterialTheme.colorScheme.onBackground)
                    }
                    FeedUiState.NoContent -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(stringResource(R.string.feed_no_content), color = MaterialTheme.colorScheme.onBackground)
                    }
                    is FeedUiState.NeedsChoice -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.feed_choose_topic), color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(16.dp))
                            LazyColumn {
                                items(s.topics) { topic ->
                                    Text(
                                        text = topic.displayTitle(),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.onTopicChosen(topic.id) }
                                            .padding(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    is FeedUiState.PastDayMissing -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(stringResource(R.string.feed_past_day_missing), color = MaterialTheme.colorScheme.onBackground)
                    }
                    is FeedUiState.Ready -> {
                        key(s.date, s.topicId) {
                            val hasEndCard = !s.readOnly
                            val pagerState = rememberPagerState(pageCount = { s.items.size + if (hasEndCard) 1 else 0 })
                            val teaser by viewModel.teaser.collectAsStateWithLifecycle()
                            val bonusCapText = stringResource(R.string.feed_bonus_cap)
                            val bonusNothingText = stringResource(R.string.feed_bonus_nothing)
                            LaunchedEffect(pagerState.settledPage, s.items) {
                                viewModel.onPageSettled(pagerState.settledPage)
                            }
                            LaunchedEffect(Unit) {
                                viewModel.events.collect { e ->
                                    when (e) {
                                        is FeedEvent.ScrollTo -> {
                                            onBonusRevealed()
                                            pagerState.animateScrollToPage(e.index)
                                        }
                                        FeedEvent.BonusCapReached -> snackbarHostState.showSnackbar(bonusCapText)
                                        FeedEvent.BonusNothingLeft -> snackbarHostState.showSnackbar(bonusNothingText)
                                        is FeedEvent.DayCompleted -> {
                                            celebratingTopicId = e.topicId
                                            celebratingStreak = e.streak
                                            onDayCompleted()
                                        }
                                    }
                                }
                            }
                            FeedPager(
                                items = s.items,
                                savedIds = savedIds,
                                complete = todayComplete,
                                onSave = { id, saved -> viewModel.onSave(id, saved) },
                                onQuizAnswered = viewModel::onQuizAnswered,
                                pagerState = pagerState,
                                tilt = tilt,
                                useGyroscope = useGyroscope,
                                onOpenDetail = { id ->
                                    viewModel.onDetailOpened(id)
                                    onOpenDetail(id)
                                },
                                endCard = {
                                    EndCard(teaser = teaser, topicTitleOf = viewModel::topicTitle, onOpenProgress = onOpenProgress)
                                },
                            )
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        AnimatedVisibility(
            visible = celebration != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            val c = celebration
            if (c != null) {
                val topicTitle = viewModel.topicTitle(c.topicId)
                DayCompleteCelebration(
                    topicTitle = topicTitle,
                    streak = c.streak,
                    onOpenProgress = { celebratingTopicId = null; celebratingStreak = 0; onOpenProgress() },
                    onDismiss = { celebratingTopicId = null; celebratingStreak = 0 },
                )
            }
        }
    }
}

private const val END_CARD_KEY = "end-card"

@Composable
private fun FeedPager(
    items: List<FeedItem>,
    savedIds: Set<String>,
    complete: Boolean,
    onSave: (String, Boolean) -> Unit,
    onQuizAnswered: (String, Boolean) -> Unit,
    pagerState: PagerState,
    tilt: Flow<TiltState>,
    useGyroscope: Boolean,
    onOpenDetail: (String) -> Unit = {},
    endCard: @Composable () -> Unit = {},
) {
    Box(Modifier.fillMaxSize()) {
        VerticalPager(state = pagerState, key = { items.getOrNull(it)?.discovery?.id ?: END_CARD_KEY }) { page ->
            val item = items.getOrNull(page)
            if (item == null) {
                endCard()
                return@VerticalPager
            }
            val d = item.discovery
            val isSaved = d.id in savedIds
            val card: @Composable (Discovery) -> Unit = { shown ->
                DiscoveryCard(
                    d = shown,
                    saved = isSaved,
                    onSave = { onSave(d.id, !isSaved) },
                    onQuizAnswered = onQuizAnswered,
                    onOpenDetail = { onOpenDetail(d.id) },
                    isCurrentPage = (page == pagerState.currentPage),
                    pickReason = item.pickReason,
                    reviewReason = item.reviewReason,
                    kind = item.kind,
                )
            }
            Box(Modifier.fillMaxSize()) {
                if (d.type == ContentType.KNOWLEDGE) {
                    TiltCard(
                        d = d,
                        isCurrent = page == pagerState.currentPage,
                        useGyroscope = useGyroscope,
                        tilt = tilt,
                        content = card,
                    )
                } else {
                    card(d)
                }
            }
        }

        val currentItem = items.getOrNull(pagerState.currentPage)
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, top = 8.dp)
                .align(Alignment.TopStart),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AnimatedVisibility(visible = complete) {
                val chipText = stringResource(R.string.day_complete_chip)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF22C55E).copy(alpha = 0.9f),
                    modifier = Modifier.semantics { contentDescription = chipText },
                ) {
                    Text(
                        text = chipText,
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            if (currentItem?.isRevisit == true) {
                Text(
                    text = stringResource(R.string.feed_bonus_revisit),
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF4F46E5))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        SegmentedProgress(
            items = items,
            currentIndex = pagerState.currentPage,
            complete = complete,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp),
        )
    }
}

@Composable
internal fun SegmentedProgress(
    items: List<FeedItem>,
    currentIndex: Int,
    complete: Boolean,
    modifier: Modifier = Modifier,
) {
    val count = items.size
    val current = currentIndex.coerceIn(0, (count - 1).coerceAtLeast(0))
    val currentItem = items.getOrNull(current)
    val cd = when (currentItem?.kind) {
        FeedItemKind.REVIEW -> stringResource(R.string.feed_review_progress_accessibility)
        FeedItemKind.BONUS -> {
            val number = items.take(current + 1).count { it.kind == FeedItemKind.BONUS }
            stringResource(R.string.feed_bonus_progress_accessibility, number, 3)
        }
        else -> stringResource(R.string.feed_progress_accessibility, current + 1, 6)
    }

    Column(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = cd
                progressBarRangeInfo = ProgressBarRangeInfo((current + 1).toFloat(), 1f..count.toFloat())
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        repeat(count) { i ->
            val isCurrent = (i == current)
            val isSeen = (complete && i < 6) || i <= current
            val itemKind = items.getOrNull(i)?.kind

            val dotSize = 6.dp
            val pillHeight = 14.dp
            val cornerRadius = 3.dp

            val height by animateDpAsState(
                targetValue = if (isCurrent) pillHeight else dotSize,
                label = "dotHeight"
            )
            val baseColor = when {
                complete && i < 6 -> Color(0xFF22C55E)
                itemKind == FeedItemKind.BONUS -> Color(0xFF6366F1) // Distinct indigo/purple color for bonus dots
                else -> Color.White
            }
            val alpha by animateFloatAsState(
                targetValue = when {
                    complete && i < 6 -> 1f
                    isSeen -> 1f
                    else -> 0.35f
                },
                label = "dotAlpha"
            )
            val color by animateColorAsState(baseColor.copy(alpha = alpha), label = "dotColor")

            Box(
                modifier = Modifier
                    .width(dotSize)
                    .height(height)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(color)
            )
        }
    }
}
