package com.example.rescueomar.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.AuthRepository
import com.example.rescueomar.data.repository.ReportRepository
import com.example.rescueomar.domain.model.PetReport
import com.example.rescueomar.domain.model.ReportAnimalType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportUiState(
    val selectedAnimalType: ReportAnimalType = ReportAnimalType.DOG,
    val description: String = "",
    val photoUri: Uri? = null,
    val isPhotoAccepted: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModel(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    val userReports: StateFlow<List<PetReport>> = authRepository.observeAuthState()
        .flatMapLatest { session ->
            if (session == null) flowOf(emptyList())
            else reportRepository.observeMyReports()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onAnimalTypeSelected(type: ReportAnimalType) {
        _uiState.update { it.copy(selectedAnimalType = type, errorMessage = null) }
    }

    fun onDescriptionChange(text: String) {
        _uiState.update { it.copy(description = text, errorMessage = null) }
    }

    fun onPhotoCaptured(uri: Uri?) {
        _uiState.update {
            it.copy(
                photoUri = uri,
                isPhotoAccepted = uri != null,
                errorMessage = null
            )
        }
    }

    fun onLocationUpdated(latitude: Double, longitude: Double) {
        _uiState.update {
            it.copy(
                latitude = latitude,
                longitude = longitude,
                errorMessage = null
            )
        }
    }

    fun submitReport() {
        val current = _uiState.value
        val session = authRepository.currentUser
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Debes iniciar sesión para levantar un reporte.") }
            return
        }

        if (current.description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Escribe una descripción del animal encontrado.") }
            return
        }

        val photo = current.photoUri
        if (photo == null || !current.isPhotoAccepted) {
            _uiState.update { it.copy(errorMessage = "Captura y acepta una fotografía antes de enviar.") }
            return
        }

        val lat = current.latitude
        val lng = current.longitude
        if (lat == null || lng == null) {
            _uiState.update { it.copy(errorMessage = "Espera a obtener la ubicación GPS.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = reportRepository.submitReport(
                species = current.selectedAnimalType.label,
                description = current.description,
                latitude = lat,
                longitude = lng,
                imageUri = photo
            )

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isSaved = true,
                            description = "",
                            photoUri = null,
                            isPhotoAccepted = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Error al guardar el reporte en Firebase."
                        )
                    }
                }
            )
        }
    }

    fun resetSavedFlag() {
        _uiState.update { it.copy(isSaved = false) }
    }

    class Factory(
        private val reportRepository: ReportRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportViewModel(reportRepository, authRepository) as T
        }
    }
}