package com.example.rescueomar.ui.screens.report

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.location.LocationTracker
import com.example.rescueomar.data.media.ImageStorageManager
import com.example.rescueomar.data.repository.ReportRepository
import com.example.rescueomar.data.repository.SessionRepository
import com.example.rescueomar.model.LocationPoint
import com.example.rescueomar.model.ReportAnimalType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ReportFormUiState(
    val selectedAnimalType: ReportAnimalType = ReportAnimalType.DOG,
    val description: String = "",
    val tempPhotoUri: Uri? = null,
    val previewPhotoUri: Uri? = null,
    val isPhotoAccepted: Boolean = false,
    val cameraPermissionDenied: Boolean = false,
    val location: LocationPoint? = null,
    val locationStatus: String = "Obteniendo ubicación...",
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val reportSaved: Boolean = false
)

class ReportViewModel(
    private val reportRepository: ReportRepository,
    private val sessionRepository: SessionRepository,
    private val locationTracker: LocationTracker,
    private val imageStorageManager: ImageStorageManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportFormUiState())
    val uiState: StateFlow<ReportFormUiState> = _uiState.asStateFlow()

    private var currentTempFile: File? = null

    init {
        refreshLocation()
    }

    fun refreshLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(locationStatus = "Actualizando GPS...") }
            val lastKnown = locationTracker.getLastKnownLocation()
            if (lastKnown != null) {
                _uiState.update {
                    it.copy(
                        location = lastKnown,
                        locationStatus = "Ubicación GPS obtenida (±${lastKnown.accuracyMeters.toInt()} m)"
                    )
                }
            }

            if (!locationTracker.isGpsEnabled()) {
                _uiState.update {
                    it.copy(locationStatus = "GPS desactivado (activa ubicación para precisión real)")
                }
                return@launch
            }

            locationTracker.observeRealtimeLocation(intervalMillis = 4000L)
                .catch {
                    _uiState.update { state ->
                        if (state.location == null) {
                            state.copy(locationStatus = "No se pudo obtener GPS; verifica permisos/señal")
                        } else {
                            state
                        }
                    }
                }
                .collect { point ->
                    _uiState.update {
                        it.copy(
                            location = point,
                            locationStatus = "GPS listo (±${point.accuracyMeters.toInt()} m)"
                        )
                    }
                }
        }
    }

    fun onAnimalTypeSelected(type: ReportAnimalType) {
        _uiState.update { it.copy(selectedAnimalType = type, errorMessage = null) }
    }

    fun onDescriptionChange(text: String) {
        _uiState.update { it.copy(description = text, errorMessage = null) }
    }

    fun onCameraPermissionGranted(): Uri? {
        _uiState.update { it.copy(cameraPermissionDenied = false, errorMessage = null) }
        imageStorageManager.deleteTempFile(currentTempFile)
        val (uri, file) = imageStorageManager.createTempCameraImageUri()
        currentTempFile = file
        _uiState.update { it.copy(tempPhotoUri = uri) }
        return uri
    }

    fun onCameraPermissionDenied() {
        _uiState.update {
            it.copy(
                cameraPermissionDenied = true,
                errorMessage = "Permiso de cámara rechazado. Habilítalo para tomar la fotografía."
            )
        }
    }

    fun onPhotoCaptured(success: Boolean) {
        if (success && _uiState.value.tempPhotoUri != null) {
            _uiState.update {
                it.copy(
                    previewPhotoUri = it.tempPhotoUri,
                    isPhotoAccepted = false,
                    errorMessage = null
                )
            }
        } else {
            imageStorageManager.deleteTempFile(currentTempFile)
            currentTempFile = null
            _uiState.update {
                it.copy(
                    tempPhotoUri = null,
                    previewPhotoUri = null,
                    isPhotoAccepted = false
                )
            }
        }
    }

    fun acceptPhoto() {
        _uiState.update {
            it.copy(
                isPhotoAccepted = true,
                errorMessage = null
            )
        }
    }

    fun retakePhoto(): Uri? {
        _uiState.update {
            it.copy(
                previewPhotoUri = null,
                isPhotoAccepted = false
            )
        }
        return onCameraPermissionGranted()
    }

    fun submitReport() {
        val current = _uiState.value

        if (current.description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Escribe una descripción del animal encontrado.") }
            return
        }

        if (current.previewPhotoUri == null || !current.isPhotoAccepted) {
            _uiState.update {
                it.copy(errorMessage = "Debes tomar una fotografía y aceptarla antes de generar el reporte.")
            }
            return
        }

        val loc = current.location
        if (loc == null) {
            _uiState.update {
                it.copy(errorMessage = "No hay ubicación GPS disponible. Intenta actualizar el GPS.")
            }
            return
        }

        val activeUserEmail = sessionRepository.currentUser.value?.email ?: SessionRepository.TEST_USER_1_EMAIL

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val savedPathUri = imageStorageManager.saveImagePermanently(current.previewPhotoUri)
            imageStorageManager.deleteTempFile(currentTempFile)
            currentTempFile = null

            if (savedPathUri == null) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "No se pudo guardar la fotografía localmente."
                    )
                }
                return@launch
            }

            reportRepository.createReport(
                userEmail = activeUserEmail,
                species = current.selectedAnimalType.label,
                description = current.description,
                latitude = loc.latitude,
                longitude = loc.longitude,
                imageUri = savedPathUri
            )

            _uiState.update {
                it.copy(
                    isSaving = false,
                    reportSaved = true
                )
            }
        }
    }

    override fun onCleared() {
        imageStorageManager.deleteTempFile(currentTempFile)
        super.onCleared()
    }

    class Factory(
        private val reportRepository: ReportRepository,
        private val sessionRepository: SessionRepository,
        private val locationTracker: LocationTracker,
        private val imageStorageManager: ImageStorageManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportViewModel(
                reportRepository,
                sessionRepository,
                locationTracker,
                imageStorageManager
            ) as T
        }
    }
}