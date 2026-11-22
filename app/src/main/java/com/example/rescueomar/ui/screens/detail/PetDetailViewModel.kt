package com.example.rescueomar.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.model.Pet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PetDetailViewModel(
    petId: Int,
    private val petRepository: PetRepository
) : ViewModel() {

    val pet: StateFlow<Pet?> = petRepository.observePetById(petId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun toggleFavorite() {
        val current = pet.value ?: return
        viewModelScope.launch {
            petRepository.toggleFavorite(current.id, current.isFavorite)
        }
    }

    class Factory(
        private val petId: Int,
        private val petRepository: PetRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PetDetailViewModel(petId, petRepository) as T
        }
    }
}