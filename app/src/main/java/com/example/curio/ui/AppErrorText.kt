package com.example.curio.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.curio.R
import com.example.curio.domain.AppError

@StringRes
fun AppError.stringRes(): Int = when (this) {
    AppError.WrongCredentials -> R.string.account_err_wrong_password
    AppError.EmailInUse -> R.string.account_err_email_used
    AppError.WeakPassword -> R.string.account_err_weak_password
    AppError.InvalidEmail -> R.string.account_err_email
    AppError.NotSignedIn -> R.string.account_err_not_signed_in
    AppError.NoNetwork -> R.string.forum_error_network
    AppError.PermissionDenied -> R.string.account_error_generic
    AppError.OperationNotAllowed -> R.string.account_error_generic
    AppError.RecentLoginRequired -> R.string.account_err_recent_login
    AppError.Timeout -> R.string.forum_error_timeout
    AppError.Unknown -> R.string.account_error_generic
}

@Composable
fun AppError.text(): String = stringResource(stringRes())
