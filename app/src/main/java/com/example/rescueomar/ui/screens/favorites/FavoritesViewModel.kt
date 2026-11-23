package com.example.rescueomar.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.domain.model.Pet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val petRepository: PetRepository
) : ViewModel() {

    val favoritePets: StateFlow<List<Pet>> = petRepository.observeFavoritePets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleFavorite(pet: Pet) {
        viewModelScope.launch {
            petRepository.toggleFavorite(pet.id, pet.isFavorite)
        }
    }

    class Factory(private val petRepository: PetRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FavoritesViewModel(petRepository) as T
        }
    }
}