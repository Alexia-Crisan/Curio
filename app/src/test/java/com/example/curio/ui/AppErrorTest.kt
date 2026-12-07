package com.example.curio.ui

import com.example.curio.domain.AppError
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AppErrorTest {
    @Test
    fun allErrorsMapToStringResource() {
        val errors = listOf(
            AppError.WrongCredentials,
            AppError.EmailInUse,
            AppError.WeakPassword,
            AppError.InvalidEmail,
            AppError.NotSignedIn,
            AppError.NoNetwork,
            AppError.PermissionDenied,
            AppError.OperationNotAllowed,
            AppError.RecentLoginRequired,
            AppError.Timeout,
            AppError.Unknown
        )
        for (error in errors) {
            val res = error.stringRes()
            assertNotEquals(0, res)
        }
    }
}
