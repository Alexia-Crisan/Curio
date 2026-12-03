package com.example.curio.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.curio.R
import com.example.curio.domain.AccountRepository
import com.example.curio.domain.AccountRules
import com.example.curio.domain.Theme
import com.example.curio.domain.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountUiState(
    val isLoading: Boolean = false,
    val emailErrorRes: Int? = null,
    val passwordErrorRes: Int? = null,
    val nameErrorRes: Int? = null,
    val themeErrorRes: Int? = null,
    val generalErrorMessage: String? = null,
)

class AccountViewModel(
    private val accounts: AccountRepository,
    val availableThemes: List<Theme>,
) : ViewModel() {

    val currentUser: StateFlow<UserProfile?> = accounts.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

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
                    _uiState.value = AccountUiState(generalErrorMessage = e.message)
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
                    _uiState.value = AccountUiState(generalErrorMessage = e.message)
                },
            )
        }
    }

    fun updateThemes(themes: List<String>) {
        if (themes.isEmpty()) {
            _uiState.value = _uiState.value.copy(themeErrorRes = R.string.account_err_no_theme)
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, themeErrorRes = null, generalErrorMessage = null)
        viewModelScope.launch {
            val result = accounts.updateThemes(themes)
            _uiState.value = _uiState.value.copy(isLoading = false, generalErrorMessage = result.exceptionOrNull()?.message)
        }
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
        _uiState.value = _uiState.value.copy(isLoading = true, generalErrorMessage = null)
        viewModelScope.launch {
            val result = accounts.deleteAccount()
            result.fold(
                onSuccess = {
                    _uiState.value = AccountUiState()
                    onSuccess()
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, generalErrorMessage = e.message)
                },
            )
        }
    }

    fun clearErrors() {
        _uiState.value = AccountUiState()
    }

    private fun setProblemError(problem: AccountRules.Problem) {
        when (problem) {
            AccountRules.Problem.EMAIL -> _uiState.value = AccountUiState(emailErrorRes = R.string.account_err_email)
            AccountRules.Problem.PASSWORD_SHORT -> _uiState.value = AccountUiState(passwordErrorRes = R.string.account_err_password_short)
            AccountRules.Problem.NAME_EMPTY -> _uiState.value = AccountUiState(nameErrorRes = R.string.account_err_name_empty)
            AccountRules.Problem.NAME_LONG -> _uiState.value = AccountUiState(nameErrorRes = R.string.account_err_name_long)
            AccountRules.Problem.NO_THEME -> _uiState.value = AccountUiState(themeErrorRes = R.string.account_err_no_theme)
        }
    }
}
