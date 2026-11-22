package com.example.rescueomar.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.rescueomar.data.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val identifier: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false
)

class LoginViewModel(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onIdentifierChange(value: String) {
        _uiState.update { it.copy(identifier = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun fillDemoCredentials() {
        _uiState.update {
            it.copy(
                identifier = SessionRepository.TEST_USER_1_NAME,
                password = SessionRepository.TEST_PASSWORD,
                errorMessage = null
            )
        }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.identifier.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa tu correo o nombre de usuario.") }
            return
        }
        if (current.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa tu contraseña.") }
            return
        }

        val result = sessionRepository.login(current.identifier, current.password)
        result.fold(
            onSuccess = {
                _uiState.update { it.copy(isLoggedIn = true, errorMessage = null) }
            },
            onFailure = { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Error al iniciar sesión.") }
            }
        )
    }

    class Factory(private val sessionRepository: SessionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LoginViewModel(sessionRepository) as T
        }
    }
}