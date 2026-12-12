package com.example.curio.feature.account

import com.example.curio.R
import com.example.curio.domain.UserProfile
import com.example.curio.testing.FakeAccountRepository
import com.example.curio.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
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

        val errorRes = vm.uiState.value.generalErrorRes
        assertEquals(R.string.account_error_generic, errorRes)
    }

    @Test
    fun sessionStateTransitions() = runTest {
        val fakeRepo = FakeAccountRepository()
        val vm = AccountViewModel(fakeRepo, emptyList())
        val job = backgroundScope.launch { vm.session.collect {} }
        testScheduler.advanceUntilIdle()

        assertEquals(SessionState.Loading, vm.session.value)

        fakeRepo.userFlow.tryEmit(UserProfile("uid1", "Ana", listOf("space"), email = "ana@upt.ro"))
        testScheduler.advanceUntilIdle()
        assertEquals(true, vm.session.value is SessionState.SignedIn)

        fakeRepo.userFlow.tryEmit(null)
        testScheduler.advanceUntilIdle()
        assertEquals(SessionState.SignedOut, vm.session.value)
        job.cancel()
    }

    @Test
    fun saveProfileValidationAndSuccess() = runTest {
        val fakeRepo = FakeAccountRepository()
        val vm = AccountViewModel(fakeRepo, emptyList())

        vm.saveProfile("   ", listOf("space"))
        assertEquals(R.string.account_err_name_empty, vm.uiState.value.nameErrorRes)
        assertEquals(null, fakeRepo.lastUpdatedName)

        vm.saveProfile("Valid Name", emptyList())
        assertEquals(R.string.account_err_no_theme, vm.uiState.value.themeErrorRes)

        vm.saveProfile("Valid Name", listOf("space"))
        assertEquals(R.string.account_profile_saved, vm.uiState.value.infoRes)
        assertEquals("Valid Name", fakeRepo.lastUpdatedName)
    }

    @Test
    fun changePasswordValidationAndSuccess() = runTest {
        val fakeRepo = FakeAccountRepository()
        val vm = AccountViewModel(fakeRepo, emptyList())

        var successCalled = false
        vm.changePassword("oldpassword1", "short", "short")
        assertEquals(R.string.account_err_password_short, vm.uiState.value.passwordErrorRes)

        vm.changePassword("oldpassword1", "newpass123", "different")
        assertEquals(R.string.account_err_password_mismatch, vm.uiState.value.passwordErrorRes)

        vm.changePassword("oldpassword1", "oldpassword1", "oldpassword1")
        assertEquals(R.string.account_err_password_same, vm.uiState.value.passwordErrorRes)

        vm.changePassword("oldpassword1", "newpass123", "newpass123") {
            successCalled = true
        }
        assertEquals(R.string.account_password_changed, vm.uiState.value.infoRes)
        assertEquals(true, successCalled)
    }

    @Test
    fun sendPasswordResetFlow() = runTest {
        val fakeRepo = FakeAccountRepository()
        val vm = AccountViewModel(fakeRepo, emptyList())

        vm.sendPasswordReset("bad-email")
        assertEquals(R.string.account_err_email, vm.uiState.value.emailErrorRes)

        vm.sendPasswordReset("ana@upt.ro")
        assertEquals("ana@upt.ro", vm.uiState.value.resetSentTo)
        assertEquals(60, vm.uiState.value.resendSecondsLeft)
        assertEquals(R.string.account_reset_sent, vm.uiState.value.infoRes)

        advanceTimeBy(61_000)
        assertEquals(0, vm.uiState.value.resendSecondsLeft)
    }

    @Test
    fun unknownExceptionShowsGenericRes() = runTest {
        val fakeRepo = FakeAccountRepository()
        fakeRepo.signInError = RuntimeException("some internal db err")
        val vm = AccountViewModel(fakeRepo, emptyList())

        vm.signIn("ana@upt.ro", "parola123") {}
        assertEquals(R.string.account_error_generic, vm.uiState.value.generalErrorRes)
    }
}
