package com.example.curio.domain

sealed interface AppError {
    object WrongCredentials : AppError
    object EmailInUse : AppError
    object WeakPassword : AppError
    object InvalidEmail : AppError
    object NotSignedIn : AppError
    object NoNetwork : AppError
    object PermissionDenied : AppError
    object OperationNotAllowed : AppError
    object RecentLoginRequired : AppError
    object Timeout : AppError
    object Unknown : AppError
}

class AppErrorException(val error: AppError, cause: Throwable? = null) : Exception(error.toString(), cause)
