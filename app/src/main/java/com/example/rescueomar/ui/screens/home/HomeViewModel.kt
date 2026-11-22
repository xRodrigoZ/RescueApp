package com.example.rescueomar.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.data.repository.SessionRepository
import com.example.rescueomar.model.Pet
import com.example.rescueomar.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val user: User?,
    val featuredPets: List<Pet> = emptyList(),
    val availableCount: Int = 0
)

class HomeViewModel(
    private val sessionRepository: SessionRepository,
    private val petRepository: PetRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        sessionRepository.currentUser,
        petRepository.observeAllPets()
    ) { user, pets ->
        val available = pets.filter { it.available }
        HomeUiState(
            user = user,
            featuredPets = available.take(3),
            availableCount = available.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(user = sessionRepository.currentUser.value)
    )

    fun onToggleFavorite(pet: Pet) {
        viewModelScope.launch {
            petRepository.toggleFavorite(pet.id, pet.isFavorite)
        }
    }

    fun logout() {
        sessionRepository.logout()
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