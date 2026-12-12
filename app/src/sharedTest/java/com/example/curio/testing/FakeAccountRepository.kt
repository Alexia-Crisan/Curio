package com.example.curio.testing

import com.example.curio.domain.AccountRepository
import com.example.curio.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

class FakeAccountRepository : AccountRepository {
    val userFlow = MutableSharedFlow<UserProfile?>(replay = 1)
    var signInError: Throwable? = null
    var registerError: Throwable? = null
    var updateProfileError: Throwable? = null
    var changePasswordError: Throwable? = null
    var sendPasswordResetError: Throwable? = null
    var isEmailVerified: Boolean = false

    var lastUpdatedName: String? = null
    var lastUpdatedThemes: List<String>? = null
    var lastPasswordChangeCurrent: String? = null
    var lastPasswordChangeNew: String? = null
    var lastPasswordResetEmail: String? = null

    override val currentUser: Flow<UserProfile?> = userFlow

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        val err = signInError
        return if (err != null) Result.failure(err) else {
            userFlow.tryEmit(UserProfile("uid1", "Test User", listOf("space"), isEmailVerified = isEmailVerified, email = email))
            Result.success(Unit)
        }
    }

    override suspend fun register(
        displayName: String,
        email: String,
        password: String,
        themes: List<String>,
    ): Result<Unit> {
        val err = registerError
        return if (err != null) Result.failure(err) else {
            userFlow.tryEmit(UserProfile("uid1", displayName, themes, isEmailVerified = isEmailVerified, email = email))
            Result.success(Unit)
        }
    }

    override suspend fun updateProfile(displayName: String, themes: List<String>): Result<Unit> {
        lastUpdatedName = displayName.trim()
        lastUpdatedThemes = themes
        val err = updateProfileError
        return if (err != null) Result.failure(err) else {
            userFlow.tryEmit(userFlow.replayCache.lastOrNull()?.copy(displayName = displayName.trim(), themes = themes))
            Result.success(Unit)
        }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        lastPasswordChangeCurrent = currentPassword
        lastPasswordChangeNew = newPassword
        val err = changePasswordError
        return if (err != null) Result.failure(err) else Result.success(Unit)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        lastPasswordResetEmail = email
        val err = sendPasswordResetError
        return if (err != null) Result.failure(err) else Result.success(Unit)
    }

    override suspend fun sendEmailVerification(): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun reloadUser(): Result<Unit> {
        isEmailVerified = true
        userFlow.tryEmit(userFlow.replayCache.lastOrNull()?.copy(isEmailVerified = true))
        return Result.success(Unit)
    }

    override fun signOut() {
        userFlow.tryEmit(null)
    }

    override suspend fun deleteAccount(): Result<Unit> {
        userFlow.tryEmit(null)
        return Result.success(Unit)
    }
}
