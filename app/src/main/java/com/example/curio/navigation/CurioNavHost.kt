package com.example.curio.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.curio.R
import com.example.curio.di.AppContainer
import com.example.curio.domain.AchievementSource
import com.example.curio.domain.SourcesBuilder
import com.example.curio.feature.account.AccountViewModel
import com.example.curio.feature.account.ForgotPasswordScreen
import com.example.curio.feature.account.LoginScreen
import com.example.curio.feature.account.ProfileScreen
import com.example.curio.feature.account.RegisterScreen
import com.example.curio.feature.account.SessionState
import androidx.compose.material3.CircularProgressIndicator
import com.example.curio.feature.achievements.AchievementsScreen
import com.example.curio.feature.achievements.AchievementsViewModel
import com.example.curio.feature.achievements.BadgeSummary
import com.example.curio.feature.achievements.UnlockBannerHost
import com.example.curio.feature.achievements.observeSummary
import com.example.curio.feature.detail.DetailScreen
import com.example.curio.feature.feed.FeedScreen
import com.example.curio.feature.feed.FeedViewModel
import com.example.curio.feature.library.LibraryScreen
import com.example.curio.feature.library.LibraryViewModel
import com.example.curio.feature.onboarding.OnboardingScreen
import com.example.curio.feature.onboarding.OnboardingViewModel
import com.example.curio.feature.progress.ProgressScreen
import com.example.curio.feature.progress.ProgressViewModel
import com.example.curio.feature.progress.TreeViewModel
import com.example.curio.feature.settings.SettingsScreen
import com.example.curio.feature.settings.SettingsViewModel
import com.example.curio.feature.settings.SourcesScreen
import com.example.curio.feature.tree.TreeScreen
import com.example.curio.feature.tree.TreeScreenEvent
import com.example.curio.feature.tree.TreeScreenViewModel
import com.example.curio.feature.forum.ComposeScreen
import com.example.curio.feature.forum.ComposeViewModel
import com.example.curio.feature.forum.ForumHomeScreen
import com.example.curio.feature.forum.ForumViewModel
import com.example.curio.feature.forum.ModeratorScreen
import com.example.curio.feature.forum.ModeratorViewModel
import com.example.curio.feature.forum.ThreadScreen
import com.example.curio.feature.forum.ThreadViewModel
import com.example.curio.hardware.VibrationPattern
import com.example.curio.ui.displayTitle
import java.time.LocalDate
import kotlinx.coroutines.launch

data class NavTab(val route: Route, @param:StringRes val labelRes: Int, val icon: ImageVector)

val navTabs = listOf(
    NavTab(Route.Feed, R.string.tab_feed, Icons.Default.Home),
    NavTab(Route.Library, R.string.tab_library, Icons.Default.Favorite),
    NavTab(Route.Progress, R.string.tab_progress, Icons.Default.List),
    NavTab(Route.Forum, R.string.tab_forum, Icons.Default.Chat),
    NavTab(Route.Settings, R.string.tab_settings, Icons.Default.Settings),
)

@Composable
fun CurioNavHost(
    container: AppContainer,
    feedViewModel: FeedViewModel,
    treeViewModel: TreeViewModel,
    achievementSource: AchievementSource,
    onboardingDone: Boolean,
    onFinishOnboarding: () -> Unit,
    shakeEnabled: Boolean,
    onShakeToggle: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsToggle: (Boolean) -> Unit,
    tiltEnabled: Boolean = true,
    onTiltToggle: (Boolean) -> Unit = {},
    autoLightEnabled: Boolean = false,
    onAutoLightToggle: (Boolean) -> Unit = {},
    darkMode: String = "SYSTEM",
    onDarkModeChange: (String) -> Unit = {},
) {
    val haptics = LocalHapticFeedback.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val startDestination: Route = if (onboardingDone) Route.Feed else Route.Onboarding
    val onAchievements = navBackStackEntry?.destination?.hasRoute<Route.Achievements>() == true
    val onFeedDay = navBackStackEntry?.destination?.hasRoute<Route.FeedDay>() == true

    var celebrating by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val submitSuccessText = stringResource(R.string.forum_submit_success)
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (currentRoute != null && !currentRoute.contains("Onboarding") && !currentRoute.contains("Sources") && !currentRoute.contains("Tree") && !onAchievements && !onFeedDay) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                        navTabs.forEach { tab ->
                            val selected = currentDestination.hierarchy.any { it.hasRoute(tab.route::class) }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(Route.Feed) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable<Route.Onboarding> {
                    val onboardingVm: OnboardingViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { OnboardingViewModel(container.availableThemes, container.settingsStore) }
                        }
                    )
                    OnboardingScreen(
                        viewModel = onboardingVm,
                        onFinished = {
                            onFinishOnboarding()
                            navController.navigate(Route.Feed) {
                                popUpTo(Route.Onboarding) { inclusive = true }
                            }
                        }
                    )
                }

                composable<Route.Feed> {
                    val shakes = remember { container.shakeSensor.shakes() }
                    val tilt = remember { container.tiltSensor.tilt() }
                    FeedScreen(
                        viewModel = feedViewModel,
                        shakes = shakes,
                        shakeEnabled = shakeEnabled,
                        onShakeDetected = {
                            if (hapticsEnabled) container.vibrationMotor.play(VibrationPattern.SHAKE_BONUS)
                        },
                        tilt = tilt,
                        useGyroscope = tiltEnabled && container.tiltSensor.isAvailable,
                        onOpenDetail = { id -> navController.navigate(Route.Detail(id)) },
                        onDayCompleted = {
                            if (hapticsEnabled) container.vibrationMotor.play(VibrationPattern.DAY_COMPLETE)
                        },
                        onCelebrationVisible = { celebrating = it },
                        onOpenProgress = {
                            navController.navigate(Route.Progress) {
                                popUpTo(Route.Feed) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }

                composable<Route.Library> {
                    val vm: LibraryViewModel = viewModel(factory = viewModelFactory {
                        initializer { LibraryViewModel(container.userActivity, container.contentIndex) }
                    })
                    val saved by vm.saved.collectAsStateWithLifecycle()
                    val history by vm.history.collectAsStateWithLifecycle()
                    val notes by vm.notes.collectAsStateWithLifecycle()
                    LibraryScreen(
                        savedCards = saved,
                        history = history,
                        notes = notes,
                        onCardClick = { id -> navController.navigate(Route.Detail(id)) },
                    )
                }

                composable<Route.Progress> {
                    val progressVm: ProgressViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { ProgressViewModel(container.progress, container.userActivity, container.javaClock) }
                        }
                    )
                    val monthProgress by progressVm.monthProgress.collectAsStateWithLifecycle()
                    val savedCount by progressVm.savedCount.collectAsStateWithLifecycle()

                    val treeUiState by treeViewModel.uiState.collectAsStateWithLifecycle()
                    val badgeSummaryFlow = remember(achievementSource) { achievementSource.observeSummary() }
                    val badgeSummary by badgeSummaryFlow.collectAsStateWithLifecycle(initialValue = BadgeSummary(0, 7, false))
                    val scope = rememberCoroutineScope()

                    ProgressScreen(
                        treeUiState = treeUiState,
                        badgeSummary = badgeSummary,
                        onOpenAchievements = {
                            navController.navigate(Route.Achievements) { launchSingleTop = true }
                        },
                        onSelectTheme = treeViewModel::selectTheme,
                        onToggleTopicExpanded = treeViewModel::toggleTopicExpanded,
                        onLeafClick = { id ->
                            navController.navigate(Route.Detail(id))
                        },
                        onOpenTree = {
                            navController.navigate(Route.Tree(treeUiState.selectedThemeId)) { launchSingleTop = true }
                        },
                        month = monthProgress,
                        savedCount = savedCount,
                        today = progressVm.today(),
                        onPreviousMonth = progressVm::previousMonth,
                        onNextMonth = progressVm::nextMonth,
                        onDayClick = { date ->
                            scope.launch {
                                val today = LocalDate.now(container.javaClock)
                                if (date.isBefore(today)) {
                                    navController.navigate(Route.FeedDay(date.toString())) { launchSingleTop = true }
                                } else if (date == today) {
                                    navController.navigate(Route.Feed) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        },
                    )
                }

                composable<Route.FeedDay> { entry ->
                    val route = entry.toRoute<Route.FeedDay>()
                    val date = remember(route.date) { runCatching { LocalDate.parse(route.date) }.getOrNull() }
                    if (date == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        val vm: FeedViewModel = viewModel(factory = FeedViewModel.factory(container, date))
                        val shakes = remember { container.shakeSensor.shakes() }
                        val tilt = remember { container.tiltSensor.tilt() }
                        FeedScreen(
                            viewModel = vm,
                            shakes = shakes,
                            shakeEnabled = shakeEnabled,
                            onShakeDetected = {
                                if (hapticsEnabled) container.vibrationMotor.play(VibrationPattern.SHAKE_BONUS)
                            },
                            tilt = tilt,
                            useGyroscope = tiltEnabled && container.tiltSensor.isAvailable,
                            onOpenDetail = { id -> navController.navigate(Route.Detail(id)) },
                            onDayCompleted = {
                                if (hapticsEnabled) container.vibrationMotor.play(VibrationPattern.DAY_COMPLETE)
                            },
                        )
                    }
                }

                composable<Route.Achievements> {
                    val achVm: AchievementsViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { AchievementsViewModel(achievementSource) }
                        }
                    )
                    AchievementsScreen(
                        viewModel = achVm,
                        onBack = { navController.popBackStack() },
                        onGoToFeed = {
                            navController.navigate(Route.Feed) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable<Route.Settings> {
                    val settingsVm: SettingsViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { SettingsViewModel(container.availableThemes, container.settingsStore, container.progressResetter) }
                        }
                    )
                    SettingsScreen(
                        viewModel = settingsVm,
                        onOpenSources = { navController.navigate(Route.Sources) { launchSingleTop = true } },
                        shakeEnabled = shakeEnabled,
                        onShakeToggle = onShakeToggle,
                        hapticsEnabled = hapticsEnabled,
                        onHapticsToggle = onHapticsToggle,
                        tiltEnabled = tiltEnabled,
                        onTiltToggle = onTiltToggle,
                        autoLightEnabled = autoLightEnabled,
                        onAutoLightToggle = onAutoLightToggle,
                        darkMode = darkMode,
                        onDarkModeChange = onDarkModeChange,
                    )
                }

                composable<Route.Forum> {
                    val forumVm: ForumViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { ForumViewModel(container.forumRepository, container.accounts, container.availableThemes) }
                        }
                    )
                    val uiState by forumVm.uiState.collectAsStateWithLifecycle()
                    ForumHomeScreen(
                        uiState = uiState,
                        availableThemes = container.availableThemes,
                        onSelectTheme = forumVm::selectTheme,
                        onOpenThread = { id -> navController.navigate(Route.Thread(id)) },
                        onOpenCompose = { themeId -> navController.navigate(Route.Compose(themeId = themeId)) },
                        onOpenProfile = { navController.navigate(Route.Profile) { launchSingleTop = true } },
                        onOpenLogin = { navController.navigate(Route.Login) { launchSingleTop = true } },
                        onOpenModeration = { navController.navigate(Route.Moderation) { launchSingleTop = true } },
                    )
                }

                composable<Route.Thread> { backStackEntry ->
                    val route = backStackEntry.toRoute<Route.Thread>()
                    val threadVm: ThreadViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer {
                                ThreadViewModel(
                                    container.forumRepository,
                                    container.accounts,
                                    container.languageDetector,
                                    container.textTranslator,
                                    container.contentIndex,
                                    route.id
                                )
                            }
                        }
                    )
                    val uiState by threadVm.uiState.collectAsStateWithLifecycle()
                    ThreadScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onEditThread = { navController.navigate(Route.Compose(threadId = route.id)) },
                        onDeleteThread = {
                            threadVm.deleteThread {
                                navController.popBackStack()
                            }
                        },
                        onCreateReply = { body, source ->
                            threadVm.createReply(body, source) { _ -> }
                        },
                        onUpdateReply = { replyId, body, source ->
                            threadVm.updateReply(replyId, body, source) { _ -> }
                        },
                        onDeleteReply = { replyId ->
                            threadVm.deleteReply(replyId) { _ -> }
                        },
                        onReport = { path, reason ->
                            threadVm.report(path, reason) { _ -> }
                        },
                        onTranslate = threadVm::translatePost,
                        onToggleOriginal = threadVm::toggleOriginal,
                    )
                }

                composable<Route.Compose> { backStackEntry ->
                    val route = backStackEntry.toRoute<Route.Compose>()
                    val selectedThemeId = route.themeId
                        ?: container.availableThemes.firstOrNull { it.available }?.id ?: "space"
                    val themeTitle = container.availableThemes.firstOrNull { it.id == selectedThemeId }?.displayTitle()
                    val composeVm: ComposeViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { ComposeViewModel(container.forumRepository, selectedThemeId, route.threadId) }
                        }
                    )
                    ComposeScreen(
                        viewModel = composeVm,
                        themeTitle = themeTitle.takeIf { route.threadId == null },
                        onBack = { navController.popBackStack() },
                        onSuccess = {
                            scope.launch {
                                navController.popBackStack()
                                snackbarHostState.showSnackbar(submitSuccessText)
                            }
                        }
                    )
                }

                composable<Route.Moderation> {
                    val moderatorVm: ModeratorViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { ModeratorViewModel(container.forumRepository) }
                        }
                    )
                    val queue by moderatorVm.queue.collectAsStateWithLifecycle()
                    val heldReplies by moderatorVm.heldReplies.collectAsStateWithLifecycle()
                    val themeTitles = container.availableThemes.associate { it.id to it.displayTitle() }
                    ModeratorScreen(
                        viewModel = moderatorVm,
                        queue = queue,
                        heldReplies = heldReplies,
                        themeTitleOf = { id -> themeTitles[id] ?: id },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<Route.Login> {
                    val vm: AccountViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { AccountViewModel(container.accounts, container.availableThemes) }
                        }
                    )
                    val uiState by vm.uiState.collectAsStateWithLifecycle()
                    LoginScreen(
                        uiState = uiState,
                        onSignIn = { email, password ->
                            vm.signIn(email, password) {
                                navController.navigate(Route.Profile) {
                                    popUpTo(Route.Feed)
                                }
                            }
                        },
                        onGoToRegister = {
                            navController.navigate(Route.Register)
                        },
                        onForgotPassword = { email ->
                            navController.navigate(Route.ForgotPassword(email)) { launchSingleTop = true }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<Route.Register> {
                    val vm: AccountViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { AccountViewModel(container.accounts, container.availableThemes) }
                        }
                    )
                    val uiState by vm.uiState.collectAsStateWithLifecycle()
                    RegisterScreen(
                        availableThemes = container.availableThemes,
                        uiState = uiState,
                        onRegister = { name, email, password, themes ->
                            vm.register(name, email, password, themes) {
                                navController.navigate(Route.Profile) {
                                    popUpTo(Route.Feed)
                                }
                            }
                        },
                        onGoToLogin = {
                            navController.navigate(Route.Login) {
                                popUpTo(Route.Register) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<Route.ForgotPassword> { backStackEntry ->
                    val route = backStackEntry.toRoute<Route.ForgotPassword>()
                    val vm: AccountViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { AccountViewModel(container.accounts, container.availableThemes) }
                        }
                    )
                    val uiState by vm.uiState.collectAsStateWithLifecycle()
                    ForgotPasswordScreen(
                        initialEmail = route.email,
                        uiState = uiState,
                        onSendReset = vm::sendPasswordReset,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<Route.Profile> {
                    val vm: AccountViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { AccountViewModel(container.accounts, container.availableThemes) }
                        }
                    )
                    val sessionState by vm.session.collectAsStateWithLifecycle()
                    val uiState by vm.uiState.collectAsStateWithLifecycle()

                    when (val state = sessionState) {
                        SessionState.Loading -> {
                            Box(Modifier.fillMaxSize(), Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        SessionState.SignedOut -> {
                            LaunchedEffect(Unit) {
                                navController.navigate(Route.Login) {
                                    popUpTo(Route.Profile) { inclusive = true }
                                }
                            }
                        }
                        is SessionState.SignedIn -> {
                            ProfileScreen(
                                user = state.user,
                                availableThemes = container.availableThemes,
                                uiState = uiState,
                                onSaveProfile = vm::saveProfile,
                                onChangePassword = vm::changePassword,
                                onConsumeInfo = vm::consumeInfo,
                                onSignOut = {
                                    vm.signOut()
                                    navController.popBackStack()
                                },
                                onDeleteAccount = {
                                    vm.deleteAccount {
                                        navController.popBackStack()
                                    }
                                },
                                onSendEmailVerification = vm::sendEmailVerification,
                                onReloadUser = vm::reloadUser,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }

                composable<Route.Sources> {
                    val entries = remember { SourcesBuilder.build(container.contentIndex.discoveries) }
                    SourcesScreen(
                        entries = entries,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<Route.Tree> { entry ->
                    val route = entry.toRoute<Route.Tree>()
                    val vm: TreeScreenViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer {
                                TreeScreenViewModel(
                                    container.userActivity,
                                    container.currentTheme,
                                    container.contentIndex,
                                    route.themeId,
                                    container.treeVisits,
                                    container.clock,
                                    badgeProgress = achievementSource.observeProgress(),
                                )
                            }
                        }
                    )
                    DisposableEffect(vm) { onDispose { vm.onLeave() } }
                    val ui by vm.state.collectAsStateWithLifecycle()
                    LaunchedEffect(vm) {
                        vm.events.collect { event ->
                            when (event) {
                                is TreeScreenEvent.OpenDetail -> navController.navigate(Route.Detail(event.discoveryId))
                            }
                        }
                    }
                    TreeScreen(
                        state = ui,
                        onBack = { navController.popBackStack() },
                        onThemeSelected = vm::onThemeSelected,
                        onTopicTap = vm::onTopicTap,
                        onLeafTap = { topicId, leaf -> vm.onLeafTap(topicId, leaf.discoveryId) },
                        onSheetDismiss = vm::onSheetDismiss,
                        onOpenDetail = vm::onOpenDetail,
                    )
                }

                composable<Route.Detail> { entry ->
                    val id = entry.toRoute<Route.Detail>().discoveryId
                    DetailScreen(
                        container = container,
                        id = id,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }

        UnlockBannerHost(
            source = achievementSource,
            suppress = onAchievements,
            onOpenAchievements = { navController.navigate(Route.Achievements) { launchSingleTop = true } },
            onShown = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            paused = celebrating,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding(),
        )
    }
}
