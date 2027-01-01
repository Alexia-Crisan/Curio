package com.example.curio.data.account

import android.util.Log
import com.example.curio.R
import com.example.curio.domain.AccountException
import com.example.curio.domain.AccountRepository
import com.example.curio.domain.ForumStats
import com.example.curio.domain.UserProfile
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirebaseAccountRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : AccountRepository {

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1, extraBufferCapacity = 1).apply { tryEmit(Unit) }

    override val currentUser: Flow<UserProfile?> = callbackFlow {
        var docListener: ListenerRegistration? = null
        var job: Job? = null

        val update = {
            val user = auth.currentUser
            docListener?.remove()
            docListener = null

            if (user == null) {
                trySend(null)
            } else {
                val email = user.email.orEmpty()
                docListener = firestore.collection("users").document(user.uid)
                    .addSnapshotListener { snapshot, _ ->
                        val isVerified = auth.currentUser?.isEmailVerified ?: user.isEmailVerified
                        if (snapshot != null && snapshot.exists()) {
                            val name = snapshot.getString("displayName") ?: user.displayName.orEmpty()
                            @Suppress("UNCHECKED_CAST")
                            val themes = snapshot.get("themes") as? List<String> ?: emptyList()
                            val role = snapshot.getString("role") ?: "user"
                            val statsMap = snapshot.get("stats") as? Map<*, *>
                            val threadsApproved = (snapshot.getLong("stats.threadsApproved") ?: (statsMap?.get("threadsApproved") as? Number)?.toLong() ?: 0L).toInt()
                            val repliesApproved = (snapshot.getLong("stats.repliesApproved") ?: (statsMap?.get("repliesApproved") as? Number)?.toLong() ?: 0L).toInt()
                            val stats = ForumStats(threadsApproved, repliesApproved)
                            trySend(UserProfile(user.uid, name, themes, role, isVerified, email, stats))
                        } else {
                            trySend(UserProfile(user.uid, user.displayName.orEmpty(), emptyList(), "user", isVerified, email, ForumStats()))
                        }
                    }
            }
        }

        val authListener = FirebaseAuth.AuthStateListener { _ ->
            update()
        }

        auth.addAuthStateListener(authListener)

        job = launch {
            refreshTrigger.collect {
                update()
            }
        }

        awaitClose {
            auth.removeAuthStateListener(authListener)
            docListener?.remove()
            job?.cancel()
        }
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        refreshTrigger.emit(Unit)
        Unit
    }.mapError()

    override suspend fun register(
        displayName: String,
        email: String,
        password: String,
        themes: List<String>,
    ): Result<Unit> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: throw Exception("User creation failed")

        runCatching {
            user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(displayName.trim()).build()).await()
        }

        runCatching {
            auth.useAppLanguage()
            user.sendEmailVerification().await()
        }

        val docData = mapOf(
            "displayName" to displayName.trim(),
            "themes" to themes,
            "role" to "user",
            "createdAt" to FieldValue.serverTimestamp(),
        )
        try {
            firestore.collection("users").document(user.uid).set(docData).await()
        } catch (e: Exception) {
            runCatching { user.delete().await() }
            throw e
        }
        refreshTrigger.emit(Unit)
        Unit
    }.mapError()

    override suspend fun updateProfile(displayName: String, themes: List<String>): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw AccountException(R.string.account_err_not_signed_in)
        user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(displayName.trim()).build()).await()
        firestore.collection("users").document(user.uid).update(mapOf("displayName" to displayName.trim(), "themes" to themes)).await()
        refreshTrigger.emit(Unit)
        Unit
    }.mapError()

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw AccountException(R.string.account_err_not_signed_in)
        val email = user.email ?: throw AccountException(R.string.account_err_not_signed_in)
        runCatching {
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()
        }.onFailure { e ->
            if (e is FirebaseAuthInvalidCredentialsException) {
                throw AccountException(R.string.account_err_current_password, e)
            } else {
                throw e
            }
        }.getOrThrow()
        user.updatePassword(newPassword).await()
        Unit
    }.mapError()

    override suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.useAppLanguage()
        runCatching {
            auth.sendPasswordResetEmail(email.trim()).await()
        }.onFailure { e ->
            if (e !is FirebaseAuthInvalidUserException) {
                throw e
            }
        }
        Unit
    }.mapError()

    override suspend fun sendEmailVerification(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw AccountException(R.string.account_err_not_signed_in)
        auth.useAppLanguage()
        user.sendEmailVerification().await()
        Unit
    }.mapError()

    override suspend fun reloadUser(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw AccountException(R.string.account_err_not_signed_in)
        user.reload().await()
        refreshTrigger.emit(Unit)
        Unit
    }.mapError()

    override fun signOut() {
        auth.signOut()
        refreshTrigger.tryEmit(Unit)
    }

    override suspend fun deleteAccount(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw AccountException(R.string.account_err_not_signed_in)
        user.delete().await()
        refreshTrigger.emit(Unit)
        Unit
    }.mapError()

    private fun <T> Result<T>.mapError(): Result<T> = onFailure { e ->
        Log.w("FirebaseAccountRepository", e.localizedMessage ?: "Operation failed", e)
        if (e is AccountException) return@onFailure
        val res = when (e) {
            is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException ->
                R.string.account_err_wrong_password
            is FirebaseAuthUserCollisionException ->
                R.string.account_err_email_used
            is FirebaseAuthWeakPasswordException ->
                R.string.account_err_weak_password
            is FirebaseNetworkException ->
                R.string.account_err_network
            is FirebaseAuthRecentLoginRequiredException ->
                R.string.account_err_recent_login
            is FirebaseTooManyRequestsException ->
                R.string.account_err_too_many
            else -> R.string.account_error_generic
        }
        return Result.failure(AccountException(res, e))
    }
}
