package com.example.curio.data.account

import com.example.curio.domain.AccountRepository
import com.example.curio.domain.UserProfile
import com.google.firebase.FirebaseNetworkException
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
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAccountRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : AccountRepository {

    override val currentUser: Flow<UserProfile?> = callbackFlow {
        var docListener: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            docListener?.remove()
            docListener = null

            if (user == null) {
                trySend(null)
            } else {
                docListener = firestore.collection("users").document(user.uid)
                    .addSnapshotListener { snapshot, _ ->
                        if (snapshot != null && snapshot.exists()) {
                            val name = snapshot.getString("displayName") ?: user.displayName.orEmpty()
                            @Suppress("UNCHECKED_CAST")
                            val themes = snapshot.get("themes") as? List<String> ?: emptyList()
                            val role = snapshot.getString("role") ?: "user"
                            trySend(UserProfile(user.uid, name, themes, role))
                        } else {
                            trySend(UserProfile(user.uid, user.displayName.orEmpty(), emptyList(), "user"))
                        }
                    }
            }
        }

        auth.addAuthStateListener(authListener)

        awaitClose {
            auth.removeAuthStateListener(authListener)
            docListener?.remove()
        }
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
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

        val docData = mapOf(
            "displayName" to displayName.trim(),
            "email" to email.trim(),
            "themes" to themes,
            "role" to "user",
            "createdAt" to FieldValue.serverTimestamp(),
        )
        firestore.collection("users").document(user.uid).set(docData).await()
        Unit
    }.mapError()

    override suspend fun updateThemes(themes: List<String>): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw Exception("Not authenticated")
        firestore.collection("users").document(uid).update("themes", themes).await()
        Unit
    }.mapError()

    override fun signOut() {
        auth.signOut()
    }

    override suspend fun deleteAccount(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw Exception("Not authenticated")
        val uid = user.uid
        runCatching { firestore.collection("users").document(uid).delete().await() }
        user.delete().await()
        Unit
    }.mapError()

    private fun <T> Result<T>.mapError(): Result<T> = onFailure { e ->
        val mappedMessage = when (e) {
            is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException ->
                "Email sau parolă greșită."
            is FirebaseAuthUserCollisionException ->
                "Adresa de email este deja folosită."
            is FirebaseAuthWeakPasswordException ->
                "Parolă prea slabă."
            is FirebaseNetworkException ->
                "Nu există conexiune la rețea."
            is FirebaseAuthRecentLoginRequiredException ->
                "Deconectează-te și conectează-te din nou pentru a putea șterge contul."
            else -> e.localizedMessage ?: "A apărut o eroare."
        }
        return Result.failure(Exception(mappedMessage, e))
    }
}
