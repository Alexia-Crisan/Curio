package com.example.curio

import com.example.curio.data.settings.SettingsRepository
import com.example.curio.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FakeSettingsRepository : SettingsRepository() {
    val doneFlow = MutableSharedFlow<Boolean>(replay = 1)
    val darkFlow = MutableSharedFlow<String>(replay = 1)
    override val onboardingDone: Flow<Boolean> get() = doneFlow
    override val darkMode: Flow<String> get() = darkFlow
}

@OptIn(ExperimentalCoroutinesApi::class)
class StartupViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun settingsAreNullBeforeEmitAndLoadedAfter() = runTest {
        val repo = FakeSettingsRepository()
        val vm = StartupViewModel(repo)
        assertEquals(null, vm.settings.value)

        repo.doneFlow.tryEmit(true)
        repo.darkFlow.tryEmit("DARK")

        assertEquals(StartupSettings(true, "DARK"), vm.settings.value)
    }
}
