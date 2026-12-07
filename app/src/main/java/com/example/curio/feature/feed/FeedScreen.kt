package com.example.curio.feature.feed

import android.app.Activity
import android.content.pm.ApplicationInfo
import androidx.core.view.WindowCompat
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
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
    onShakeDetected: () -> Unit = {},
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
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(shakes, shakeEnabled) {
        if (!shakeEnabled) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            shakes.collect {
                onShakeDetected()
                viewModel.onShake()
            }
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
                                        text = topic.title,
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
                            val pagerState = rememberPagerState(pageCount = { s.items.size })
                            val bonusCapText = stringResource(R.string.feed_bonus_cap)
                            val bonusNothingText = stringResource(R.string.feed_bonus_nothing)
                            LaunchedEffect(pagerState.settledPage, s.items) {
                                viewModel.onPageSettled(pagerState.settledPage)
                            }
                            LaunchedEffect(Unit) {
                                viewModel.events.collect { e ->
                                    when (e) {
                                        is FeedEvent.ScrollTo -> pagerState.animateScrollToPage(e.index)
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
                                pagerState = pagerState,
                                tilt = tilt,
                                useGyroscope = useGyroscope,
                                onOpenDetail = { id ->
                                    viewModel.onDetailOpened(id)
                                    onOpenDetail(id)
                                },
                            )
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                val debuggable = remember {
                    (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
                }
                if (debuggable && shakeEnabled) {
                    SmallFloatingActionButton(
                        onClick = { onShakeDetected(); viewModel.onShake() },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                    ) { Text(stringResource(R.string.feed_shake_button)) }
                }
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

@Composable
private fun FeedPager(
    items: List<FeedItem>,
    savedIds: Set<String>,
    complete: Boolean,
    onSave: (String, Boolean) -> Unit,
    pagerState: PagerState,
    tilt: Flow<TiltState>,
    useGyroscope: Boolean,
    onOpenDetail: (String) -> Unit = {},
) {
    Box(Modifier.fillMaxSize()) {
        VerticalPager(state = pagerState, key = { items[it].discovery.id }) { page ->
            val item = items[page]
            val d = item.discovery
            val isSaved = d.id in savedIds
            val card: @Composable (Discovery) -> Unit = { shown ->
                DiscoveryCard(
                    d = shown,
                    saved = isSaved,
                    onSave = { onSave(d.id, !isSaved) },
                    onQuizAnswered = {},
                    onOpenDetail = { onOpenDetail(d.id) },
                    isCurrentPage = (page == pagerState.currentPage),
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
                if (item.isRevisit) {
                    Text(
                        text = stringResource(R.string.feed_bonus_revisit),
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(top = 20.dp, end = 16.dp)
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF4F46E5))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
        SegmentedProgress(
            count = items.size,
            current = pagerState.currentPage,
            complete = complete,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp),
        )
    }
}

@Composable
private fun SegmentedProgress(count: Int, current: Int, complete: Boolean, modifier: Modifier = Modifier) {
    val segColor by animateColorAsState(if (complete) Color(0xFF22C55E) else Color.White, label = "segColor")
    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(count) { i ->
                val fill by animateFloatAsState(if (complete || i <= current) 1f else 0f, label = "segment")
                Box(
                    Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(segColor.copy(alpha = 0.3f))
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fill)
                            .background(segColor)
                    )
                }
            }
        }
        AnimatedVisibility(visible = complete) {
            val chipText = stringResource(R.string.day_complete_chip)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF22C55E).copy(alpha = 0.9f),
                modifier = Modifier
                    .padding(top = 6.dp)
                    .semantics { contentDescription = chipText },
            ) {
                Text(
                    text = chipText,
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
