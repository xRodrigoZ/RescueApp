package com.example.rescueomar.data.remote

import com.example.rescueomar.domain.model.UserSession
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRemoteDataSource(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    fun observeCurrentUser(): Flow<UserSession?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            trySend(
                user?.let {
                    val displayName = it.displayName
                        ?.takeIf { name -> name.isNotBlank() }
                        ?: it.email?.substringBefore("@").orEmpty()
                    UserSession(
                        uid = it.uid,
                        displayName = displayName,
                        email = it.email.orEmpty()
                    )
                }
            )
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    val currentUser: UserSession?
        get() = auth.currentUser?.let {
            val displayName = it.displayName
                ?.takeIf { name -> name.isNotBlank() }
                ?: it.email?.substringBefore("@").orEmpty()
            UserSession(
                uid = it.uid,
                displayName = displayName,
                email = it.email.orEmpty()
            )
        }

    suspend fun signIn(email: String, password: String): Result<UserSession> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val firebaseUser = result.user ?: error("No se pudo obtener el usuario autenticado.")
        UserSession(
            uid = firebaseUser.uid,
            displayName = firebaseUser.displayName
                ?.takeIf { it.isNotBlank() }
                ?: firebaseUser.email?.substringBefore("@").orEmpty(),
            email = firebaseUser.email.orEmpty()
        )
    }

    suspend fun signUp(email: String, password: String): Result<UserSession> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val firebaseUser = result.user ?: error("No se pudo registrar el usuario.")
        UserSession(
            uid = firebaseUser.uid,
            displayName = firebaseUser.email?.substringBefore("@").orEmpty(),
            email = firebaseUser.email.orEmpty()
        )
    }

    fun signOut() {
        auth.signOut()
    }
}