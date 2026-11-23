package com.example.rescueomar.data.repository

import com.example.rescueomar.domain.model.UserSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val currentUser: UserSession?
        get() = auth.currentUser?.toSession()

    fun observeAuthState(): Flow<UserSession?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toSession())
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser?.toSession())
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(email: String, password: String): Result<UserSession> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("No se pudo iniciar sesión")
        user.toSession()
    }

    suspend fun register(name: String, email: String, password: String): Result<UserSession> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("No se pudo registrar el usuario")
        if (name.isNotBlank()) {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name.trim())
                .build()
            user.updateProfile(profileUpdates).await()
        }
        user.toSession()
    }

    fun signOut() {
        auth.signOut()
    }

    private fun com.google.firebase.auth.FirebaseUser.toSession(): UserSession = UserSession(
        uid = uid,
        displayName = displayName.orEmpty(),
        email = email.orEmpty()
    )
}