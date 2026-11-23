package com.example.rescueomar.ui.screens.nearby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.location.LocationTracker
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.domain.model.Pet
import com.example.rescueomar.model.LocationPoint
import com.example.rescueomar.model.LocationUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class NearbyPetItem(
    val pet: Pet,
    val distanceMeters: Double
)

data class NearbyUiState(
    val locationState: LocationUiState = LocationUiState.Loading,
    val nearbyPets: List<NearbyPetItem> = emptyList(),
    val selectedPetItem: NearbyPetItem? = null
)

class NearbyPetsViewModel(
    private val locationTracker: LocationTracker,
    private val petRepository: PetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NearbyUiState())
    val uiState: StateFlow<NearbyUiState> = _uiState.asStateFlow()

    private var allPets: List<Pet> = emptyList()
    private var locationJob: Job? = null

    init {
        viewModelScope.launch {
            petRepository.observePets().collect { pets ->
                allPets = pets
                val activeLoc = (_uiState.value.locationState as? LocationUiState.Active)?.currentLocation
                if (activeLoc != null) {
                    recalculateNearby(activeLoc)
                }
            }
        }
    }

    fun onPermissionGranted() {
        startRealtimeTracking()
    }

    fun onPermissionDenied() {
        locationJob?.cancel()
        _uiState.update {
            it.copy(
                locationState = LocationUiState.PermissionDenied,
                selectedPetItem = null
            )
        }
    }

    fun startRealtimeTracking() {
        locationJob?.cancel()
        _uiState.update { it.copy(locationState = LocationUiState.Loading) }

        if (!locationTracker.isGpsEnabled()) {
            _uiState.update {
                it.copy(
                    locationState = LocationUiState.Error(
                        "El GPS está desactivado o no hay señal disponible. Activa la ubicación para ver mascotas cercanas."
                    )
                )
            }
            return
        }

        locationJob = viewModelScope.launch {
            locationTracker.observeRealtimeLocation(intervalMillis = 2500L)
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            locationState = LocationUiState.Error(
                                e.message ?: "Error al obtener la ubicación GPS."
                            )
                        )
                    }
                }
                .collect { point ->
                    recalculateNearby(point)
                }
        }
    }

    private fun recalculateNearby(point: LocationPoint) {
        val sorted = allPets
            .map { pet ->
                NearbyPetItem(
                    pet = pet,
                    distanceMeters = haversineMeters(
                        point.latitude,
                        point.longitude,
                        pet.latitude,
                        pet.longitude
                    )
                )
            }
            .sortedBy { it.distanceMeters }

        val currentSelectedId = _uiState.value.selectedPetItem?.pet?.id
        val updatedSelected = sorted.find { it.pet.id == currentSelectedId } ?: sorted.firstOrNull()

        _uiState.update {
            it.copy(
                locationState = LocationUiState.Active(
                    currentLocation = point,
                    statusText = "GPS activo • Actualizando en tiempo real"
                ),
                nearbyPets = sorted,
                selectedPetItem = updatedSelected
            )
        }
    }

    fun selectPetPin(item: NearbyPetItem) {
        _uiState.update { it.copy(selectedPetItem = item) }
    }

    private fun haversineMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }

    override fun onCleared() {
        locationJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val locationTracker: LocationTracker,
        private val petRepository: PetRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NearbyPetsViewModel(locationTracker, petRepository) as T
        }
    }
}