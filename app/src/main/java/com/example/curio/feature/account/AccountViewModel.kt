package com.example.curio.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.curio.R
import com.example.curio.domain.AccountException
import com.example.curio.domain.AccountRepository
import com.example.curio.domain.AccountRules
import com.example.curio.domain.Theme
import com.example.curio.domain.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val user: UserProfile) : SessionState
}

data class AccountUiState(
    val isLoading: Boolean = false,
    val emailErrorRes: Int? = null,
    val passwordErrorRes: Int? = null,
    val nameErrorRes: Int? = null,
    val themeErrorRes: Int? = null,
    val generalErrorRes: Int? = null,
    val infoRes: Int? = null,
    val resetSentTo: String? = null,
    val resendSecondsLeft: Int = 0,
)

class AccountViewModel(
    private val accounts: AccountRepository,
    val availableThemes: List<Theme>,
) : ViewModel() {

    val currentUser: StateFlow<UserProfile?> = accounts.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val session: StateFlow<SessionState> = accounts.currentUser
        .map { if (it == null) SessionState.SignedOut else SessionState.SignedIn(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionState.Loading)

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    private var resendJob: Job? = null

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        val problem = AccountRules.checkSignIn(email, password)
        if (problem != null) {
            setProblemError(problem)
            return
        }
        _uiState.value = AccountUiState(isLoading = true)
        viewModelScope.launch {
            val result = accounts.signIn(email, password)
            result.fold(
                onSuccess = {
                    _uiState.value = AccountUiState()
                    onSuccess()
                },
                onFailure = { e ->
                    val res = (e as? AccountException)?.messageRes ?: R.string.account_error_generic
                    _uiState.value = AccountUiState(generalErrorRes = res)
                },
            )
        }
    }

    fun register(name: String, email: String, password: String, themes: List<String>, onSuccess: () -> Unit) {
        val problem = AccountRules.checkRegister(name, email, password, themes)
        if (problem != null) {
            setProblemError(problem)
            return
        }
        _uiState.value = AccountUiState(isLoading = true)
        viewModelScope.launch {
            val result = accounts.register(name, email, password, themes)
            result.fold(
                onSuccess = {
                    _uiState.value = AccountUiState()
                    onSuccess()
                },
                onFailure = { e ->
                    val res = (e as? AccountException)?.messageRes ?: R.string.account_error_generic
                    _uiState.value = AccountUiState(generalErrorRes = res)
                },
            )
        }
    }

    fun saveProfile(name: String, themes: List<String>) {
        val problem = AccountRules.checkProfile(name, themes)
        if (problem != null) {
            _uiState.value = when (problem) {
                AccountRules.Problem.NAME_EMPTY -> AccountUiState(nameErrorRes = R.string.account_err_name_empty)
                AccountRules.Problem.NAME_LONG -> AccountUiState(nameErrorRes = R.string.account_err_name_long)
                AccountRules.Problem.NO_THEME -> AccountUiState(themeErrorRes = R.string.account_err_no_theme)
                else -> AccountUiState()
            }
            return
        }
        _uiState.value = AccountUiState(isLoading = true)
        viewModelScope.launch {
            val result = accounts.updateProfile(name, themes)
            result.fold(
                onSuccess = {
                    _uiState.value = AccountUiState(infoRes = R.string.account_profile_saved)
                },
                onFailure = { e ->
                    val res = (e as? AccountException)?.messageRes ?: R.string.account_error_generic
                    _uiState.value = AccountUiState(generalErrorRes = res)
                }
            )
        }
    }

    fun changePassword(current: String, new: String, confirm: String, onSuccess: () -> Unit = {}) {
        val problem = AccountRules.checkNewPassword(current, new, confirm)
        if (problem != null) {
            _uiState.value = when (problem) {
                AccountRules.Problem.PASSWORD_SHORT -> AccountUiState(passwordErrorRes = R.string.account_err_password_short)
                AccountRules.Problem.PASSWORD_MISMATCH -> AccountUiState(passwordErrorRes = R.string.account_err_password_mismatch)
                AccountRules.Problem.PASSWORD_SAME -> AccountUiState(passwordErrorRes = R.string.account_err_password_same)
                else -> AccountUiState()
            }
            return
        }
        _uiState.value = AccountUiState(isLoading = true)
        viewModelScope.launch {
            val result = accounts.changePassword(current, new)
            result.fold(
                onSuccess = {
                    _uiState.value = AccountUiState(infoRes = R.string.account_password_changed)
                    onSuccess()
                },
                onFailure = { e ->
                    val res = (e as? AccountException)?.messageRes ?: R.string.account_error_generic
                    _uiState.value = AccountUiState(passwordErrorRes = res, generalErrorRes = res)
                }
            )
        }
    }

    fun sendPasswordReset(email: String) {
        val problem = AccountRules.checkEmail(email)
        if (problem != null) {
            _uiState.value = AccountUiState(emailErrorRes = R.string.account_err_email)
            return
        }
        _uiState.value = AccountUiState(isLoading = true)
        viewModelScope.launch {
            val result = accounts.sendPasswordReset(email)
            result.fold(
                onSuccess = {
                    _uiState.value = AccountUiState(
                        resetSentTo = email.trim(),
                        resendSecondsLeft = 60,
                        infoRes = R.string.account_reset_sent
                    )
                    startCountdown()
                },
                onFailure = { e ->
                    val res = (e as? AccountException)?.messageRes ?: R.string.account_error_generic
                    _uiState.value = AccountUiState(generalErrorRes = res)
                }
            )
        }
    }

    private fun startCountdown() {
        resendJob?.cancel()
        resendJob = viewModelScope.launch {
            while (_uiState.value.resendSecondsLeft > 0) {
                delay(1000L)
                _uiState.value = _uiState.value.copy(resendSecondsLeft = _uiState.value.resendSecondsLeft - 1)
            }
        }
    }

    fun consumeInfo() {
        _uiState.value = _uiState.value.copy(infoRes = null)
    }

    fun signOut() {
        accounts.signOut()
    }

    fun sendEmailVerification() {
        viewModelScope.launch {
            accounts.sendEmailVerification()
        }
    }

    fun reloadUser() {
        viewModelScope.launch {
            accounts.reloadUser()
        }
    }

    fun deleteAccount(onSuccess: () -> Unit) {
        _uiState.value = AccountUiState(isLoading = true)
        viewModelScope.launch {
            val result = accounts.deleteAccount()
            result.fold(
                onSuccess = {
                    _uiState.value = AccountUiState()
                    onSuccess()
                },
                onFailure = { e ->
                    val res = (e as? AccountException)?.messageRes ?: R.string.account_error_generic
                    _uiState.value = AccountUiState(generalErrorRes = res)
                },
            )
        }
    }

    fun clearErrors() {
        _uiState.value = AccountUiState()
    }

    private fun setProblemError(problem: AccountRules.Problem) {
        _uiState.value = when (problem) {
            AccountRules.Problem.EMAIL -> AccountUiState(emailErrorRes = R.string.account_err_email)
            AccountRules.Problem.PASSWORD_SHORT -> AccountUiState(passwordErrorRes = R.string.account_err_password_short)
            AccountRules.Problem.NAME_EMPTY -> AccountUiState(nameErrorRes = R.string.account_err_name_empty)
            AccountRules.Problem.NAME_LONG -> AccountUiState(nameErrorRes = R.string.account_err_name_long)
            AccountRules.Problem.NO_THEME -> AccountUiState(themeErrorRes = R.string.account_err_no_theme)
            else -> AccountUiState()
        }
    }
}
