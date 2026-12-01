package com.example.curio.testing

import com.example.curio.domain.AccountRepository
import com.example.curio.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAccountRepository : AccountRepository {
    val userFlow = MutableStateFlow<UserProfile?>(null)
    var signInError: Throwable? = null
    var registerError: Throwable? = null

    override val currentUser: Flow<UserProfile?> = userFlow

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        val err = signInError
        return if (err != null) Result.failure(err)
        else {
            userFlow.value = UserProfile("uid1", "Test User", listOf("space"))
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
        return if (err != null) Result.failure(err)
        else {
            userFlow.value = UserProfile("uid1", displayName, themes)
            Result.success(Unit)
        }
    }

    override suspend fun updateThemes(themes: List<String>): Result<Unit> {
        userFlow.value = userFlow.value?.copy(themes = themes)
        return Result.success(Unit)
    }

    override fun signOut() {
        userFlow.value = null
    }

    override suspend fun deleteAccount(): Result<Unit> {
        userFlow.value = null
        return Result.success(Unit)
    }
}
