package com.example.curio.domain

import androidx.annotation.StringRes
import kotlinx.coroutines.flow.Flow

data class ForumStats(
    val threadsApproved: Int = 0,
    val repliesApproved: Int = 0,
)

data class UserProfile(
    val uid: String,
    val displayName: String,
    val themes: List<String>,
    val role: String = "user",
    val isEmailVerified: Boolean = false,
    val email: String = "",
    val stats: ForumStats = ForumStats(),
)

class AccountException(@StringRes val messageRes: Int, cause: Throwable? = null) : Exception(null, cause)

interface AccountRepository {
    val currentUser: Flow<UserProfile?>
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun register(displayName: String, email: String, password: String, themes: List<String>): Result<Unit>
    suspend fun updateProfile(displayName: String, themes: List<String>): Result<Unit>
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    suspend fun sendEmailVerification(): Result<Unit>
    suspend fun reloadUser(): Result<Unit>
    fun signOut()
    suspend fun deleteAccount(): Result<Unit>
}
