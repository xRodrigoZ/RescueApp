package com.example.rescueomar.data.repository

import com.example.rescueomar.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionRepository {

    companion object {
        const val TEST_USER_1_NAME = "omar"
        const val TEST_USER_1_EMAIL = "omar@rescue.com"

        const val TEST_USER_2_NAME = "rodrigo"
        const val TEST_USER_2_EMAIL = "rodrigo@rescue.com"

        const val TEST_PASSWORD = "123456"
    }

    private val demoUsers = listOf(
        User(id = 1, name = "Omar", email = TEST_USER_1_EMAIL),
        User(id = 2, name = "Rodrigo", email = TEST_USER_2_EMAIL)
    )

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun login(identifier: String, password: String): Result<User> {
        val cleanId = identifier.trim()
        if (password != TEST_PASSWORD) {
            return Result.failure(
                IllegalArgumentException(
                    "Credenciales incorrectas. Usuarios de prueba: omar / 123456 o rodrigo / 123456"
                )
            )
        }

        val matchedUser = when {
            cleanId.equals(TEST_USER_1_NAME, ignoreCase = true) ||
                    cleanId.equals(TEST_USER_1_EMAIL, ignoreCase = true) -> demoUsers[0]

            cleanId.equals(TEST_USER_2_NAME, ignoreCase = true) ||
                    cleanId.equals(TEST_USER_2_EMAIL, ignoreCase = true) -> demoUsers[1]

            else -> null
        }

        return if (matchedUser != null) {
            _currentUser.value = matchedUser
            Result.success(matchedUser)
        } else {
            Result.failure(
                IllegalArgumentException(
                    "Usuario no encontrado. Prueba con: omar o rodrigo (contraseña: 123456)"
                )
            )
        }
    }

    fun logout() {
        _currentUser.value = null
    }
}