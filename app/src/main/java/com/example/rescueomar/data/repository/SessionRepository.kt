package com.example.rescueomar.data.repository

import com.example.rescueomar.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

class SessionRepository(
    private val authRepository: AuthRepository = AuthRepository()
) {
    val currentUser: UserSession?
        get() = authRepository.currentUser

    fun observeAuthState(): Flow<UserSession?> = authRepository.observeAuthState()

    suspend fun signIn(email: String, password: String): Result<UserSession> =
        authRepository.signIn(email, password)

    suspend fun register(name: String, email: String, password: String): Result<UserSession> =
        authRepository.register(name, email, password)

    fun signOut() {
        authRepository.signOut()
    }
}