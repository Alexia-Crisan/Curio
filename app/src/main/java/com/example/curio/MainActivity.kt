package com.example.curio

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.curio.data.settings.SettingsRepository
import com.example.curio.feature.feed.FeedViewModel
import com.example.curio.feature.progress.TreeViewModel
import com.example.curio.hardware.AutoDarkDecider
import com.example.curio.navigation.CurioNavHost
import com.example.curio.ui.LocalContentIndex
import com.example.curio.ui.LocalContentLanguage
import com.example.curio.ui.current
import com.example.curio.ui.ensureDefault
import com.example.curio.ui.theme.CurioTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StartupSettings(val onboardingDone: Boolean, val darkMode: String)

class StartupViewModel(settingsRepository: SettingsRepository) : ViewModel() {
    val settings: StateFlow<StartupSettings?> = combine(
        settingsRepository.onboardingDone,
        settingsRepository.darkMode
    ) { done, mode ->
        StartupSettings(done, mode)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

private object NoHaptics : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

class MainActivity : androidx.appcompat.app.AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        ensureDefault()
        enableEdgeToEdge()
        val container = (application as CurioApp).container
        val startupVm = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StartupViewModel(container.settingsRepository) as T
            }
        })[StartupViewModel::class.java]

        splashScreen.setKeepOnScreenCondition { startupVm.settings.value == null }

        setContent {
            val startupSettings by startupVm.settings.collectAsStateWithLifecycle()
            if (startupSettings == null) {
                return@setContent
            }

            val darkMode = startupSettings!!.darkMode
            val onboardingDone = startupSettings!!.onboardingDone

            val autoLightEnabled by container.settingsRepository.autoLightEnabled.collectAsStateWithLifecycle(initialValue = false)
            val systemDark = isSystemInDarkTheme()
            val manualDark = when (darkMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> systemDark
            }
            val useLight = autoLightEnabled && container.lightSensor.isAvailable
            val lightDark by produceState(initialValue = manualDark, useLight, manualDark) {
                if (!useLight) { value = manualDark; return@produceState }
                val decider = AutoDarkDecider(initialDark = manualDark)
                lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    container.lightSensor.lux().collect { value = decider.update(it, SystemClock.elapsedRealtime()) }
                }
            }
            val dark = if (useLight) lightDark else manualDark

            CurioTheme(darkTheme = dark) {
                val scope = rememberCoroutineScope()
                val feedVm: FeedViewModel = viewModel(
                    factory = FeedViewModel.factory(container)
                )

                val treeVm: TreeViewModel = viewModel(
                    factory = TreeViewModel.Factory(
                        userActivityRepository = container.userActivity,
                        contentIndex = container.contentIndex,
                    )
                )

                val shakeEnabled by container.settingsRepository.shakeEnabled.collectAsStateWithLifecycle(initialValue = true)
                val hapticsEnabled by container.settingsRepository.hapticsEnabled.collectAsStateWithLifecycle(initialValue = true)
                val tiltEnabled by container.settingsRepository.tiltEnabled.collectAsStateWithLifecycle(initialValue = true)

                val systemHaptics = LocalHapticFeedback.current
                CompositionLocalProvider(
                    LocalContentLanguage provides current(),
                    LocalContentIndex provides container.contentIndex,
                    LocalHapticFeedback provides if (hapticsEnabled) systemHaptics else NoHaptics
                ) {
                    CurioNavHost(
                        container = container,
                        feedViewModel = feedVm,
                        treeViewModel = treeVm,
                        achievementSource = container.achievementSource,
                        onboardingDone = onboardingDone,
                        onFinishOnboarding = {
                            scope.launch { container.settingsRepository.setOnboardingDone(true) }
                        },
                        shakeEnabled = shakeEnabled,
                        onShakeToggle = { enabled ->
                            scope.launch { container.settingsRepository.setShakeEnabled(enabled) }
                        },
                        hapticsEnabled = hapticsEnabled,
                        onHapticsToggle = { enabled ->
                            scope.launch { container.settingsRepository.setHapticsEnabled(enabled) }
                        },
                        tiltEnabled = tiltEnabled,
                        onTiltToggle = { enabled ->
                            scope.launch { container.settingsRepository.setTiltEnabled(enabled) }
                        },
                        autoLightEnabled = autoLightEnabled,
                        onAutoLightToggle = { enabled ->
                            scope.launch { container.settingsRepository.setAutoLightEnabled(enabled) }
                        },
                        darkMode = darkMode,
                        onDarkModeChange = { mode ->
                            scope.launch { container.settingsRepository.setDarkMode(mode) }
                        },
                    )
                }
            }
        }
    }
}
