package com.example.rescueomar.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.data.repository.SessionRepository
import com.example.rescueomar.domain.model.Pet
import com.example.rescueomar.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val user: UserSession? = null,
    val featuredPets: List<Pet> = emptyList(),
    val availableCount: Int = 0
)

class HomeViewModel(
    private val sessionRepository: SessionRepository,
    private val petRepository: PetRepository
) : ViewModel() {

    private val currentSessionFlow: Flow<UserSession?> = flowOf(sessionRepository.currentUser)
    private val petsFlow: Flow<List<Pet>> = petRepository.observePets()

    val uiState: StateFlow<HomeUiState> = combine(
        currentSessionFlow,
        petsFlow
    ) { session: UserSession?, pets: List<Pet> ->
        val available = pets.filter { !it.isAdopted }
        HomeUiState(
            user = session,
            featuredPets = available.take(3),
            availableCount = available.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(user = sessionRepository.currentUser)
    )

    fun onToggleFavorite(pet: Pet) {
        viewModelScope.launch {
            petRepository.toggleFavorite(pet.id, pet.isFavorite)
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionRepository.signOut()
        }
    }

    class Factory(
        private val sessionRepository: SessionRepository,
        private val petRepository: PetRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(sessionRepository, petRepository) as T
        }
    }
}