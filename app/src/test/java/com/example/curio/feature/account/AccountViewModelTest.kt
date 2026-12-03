package com.example.curio.feature.account

import com.example.curio.testing.FakeAccountRepository
import com.example.curio.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun failedRegisterShowsGenericMessageNotExceptionText() = runTest {
        val fakeRepo = FakeAccountRepository()
        fakeRepo.registerError = RuntimeException("An internal error has occurred from firebase internal services")
        val vm = AccountViewModel(fakeRepo, emptyList())

        vm.register("Ana", "ana@upt.ro", "parola123", listOf("space")) {}

        val errorMessage = vm.uiState.value.generalErrorMessage
        assertEquals("Nu s-a putut finaliza. Încearcă din nou.", errorMessage)
    }
}
