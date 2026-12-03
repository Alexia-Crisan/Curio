package com.example.curio.domain

import kotlinx.coroutines.flow.Flow

data class UserProfile(
    val uid: String,
    val displayName: String,
    val themes: List<String>,
    val role: String = "user",
    val isEmailVerified: Boolean = false,
)

interface AccountRepository {
    val currentUser: Flow<UserProfile?>
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun register(displayName: String, email: String, password: String, themes: List<String>): Result<Unit>
    suspend fun updateThemes(themes: List<String>): Result<Unit>
    suspend fun sendEmailVerification(): Result<Unit>
    suspend fun reloadUser(): Result<Unit>
    fun signOut()
    suspend fun deleteAccount(): Result<Unit>
}
