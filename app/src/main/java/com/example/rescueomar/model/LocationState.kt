package com.example.rescueomar.model

data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val timestampMillis: Long = System.currentTimeMillis()
)

sealed interface LocationUiState {
    data object Loading : LocationUiState
    data object PermissionDenied : LocationUiState
    data class Error(val message: String) : LocationUiState
    data class Active(
        val currentLocation: LocationPoint,
        val statusText: String = "GPS activo en tiempo real"
    ) : LocationUiState
}