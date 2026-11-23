package com.example.rescueomar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.AdoptionRepository
import com.example.rescueomar.data.repository.AuthRepository
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.domain.model.Pet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PetsUiState(
    val pets: List<Pet> = emptyList(),
    val selectedSpecies: String = "Todos",
    val onlyFavorites: Boolean = false,
    val isLoading: Boolean = true,
    val adoptionMessage: String? = null,
    val errorMessage: String? = null
)

class PetsViewModel(
    private val petRepository: PetRepository,
    private val adoptionRepository: AdoptionRepository? = null,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val selectedSpecies = MutableStateFlow("Todos")
    private val onlyFavorites = MutableStateFlow(false)
    private val adoptionMessage = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PetsUiState> = combine(
        petRepository.observePets(),
        selectedSpecies,
        onlyFavorites,
        adoptionMessage,
        errorMessage
    ) { allPets, species, favoritesOnly, message, error ->
        val filtered = allPets.filter { pet ->
            val matchesSpecies = species == "Todos" || pet.species.equals(species, ignoreCase = true)
            val matchesFavorite = !favoritesOnly || pet.isFavorite
            matchesSpecies && matchesFavorite
        }
        PetsUiState(
            pets = filtered,
            selectedSpecies = species,
            onlyFavorites = favoritesOnly,
            isLoading = false,
            adoptionMessage = message,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PetsUiState()
    )

    fun selectSpecies(species: String) {
        selectedSpecies.value = species
    }

    fun toggleOnlyFavorites() {
        onlyFavorites.value = !onlyFavorites.value
    }

    fun toggleFavorite(petId: String) {
        val currentFavorite = uiState.value.pets.firstOrNull { it.id == petId }?.isFavorite ?: false
        viewModelScope.launch {
            petRepository.toggleFavorite(petId = petId, currentFavorite = currentFavorite)
                .onFailure { error ->
                    errorMessage.value = error.message ?: "No se pudo actualizar favorito."
                }
        }
    }

    fun requestAdoption(pet: Pet, notes: String = "Interesado en adoptar a ${pet.name}") {
        val user = authRepository.currentUser
        if (user == null) {
            errorMessage.value = "Inicia sesión para solicitar adopción."
            return
        }

        viewModelScope.launch {
            errorMessage.value = null
            val result = petRepository.requestAdoption(pet = pet, notes = notes)
            result.fold(
                onSuccess = {
                    adoptionMessage.value = "Solicitud enviada para ${pet.name}."
                },
                onFailure = { error ->
                    errorMessage.value = error.message ?: "No se pudo enviar la solicitud."
                }
            )
        }
    }

    fun clearMessages() {
        adoptionMessage.value = null
        errorMessage.value = null
    }

    class Factory(
        private val petRepository: PetRepository,
        private val adoptionRepository: AdoptionRepository? = null,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PetsViewModel(petRepository, adoptionRepository, authRepository) as T
        }
    }
}