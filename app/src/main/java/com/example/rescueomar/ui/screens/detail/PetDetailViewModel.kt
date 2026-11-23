package com.example.rescueomar.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.domain.model.Pet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PetDetailViewModel(
    private val petId: String,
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
        val idToToggle = current.id.ifBlank { petId }
        viewModelScope.launch {
            petRepository.toggleFavorite(idToToggle, current.isFavorite)
        }
    }

    class Factory(
        private val petId: String,
        private val petRepository: PetRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PetDetailViewModel(petId, petRepository) as T
        }
    }
}