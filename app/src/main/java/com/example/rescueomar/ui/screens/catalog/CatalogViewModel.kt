package com.example.rescueomar.ui.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.PetRepository
import com.example.rescueomar.domain.model.Pet
import com.example.rescueomar.model.FilterState
import com.example.rescueomar.model.SizeFilter
import com.example.rescueomar.model.SpeciesFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val pets: List<Pet> = emptyList(),
    val filterState: FilterState = FilterState(),
    val isDatabaseEmpty: Boolean = false
)

class CatalogViewModel(
    private val petRepository: PetRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(FilterState())

    val uiState: StateFlow<CatalogUiState> = combine(
        petRepository.observePets(),
        _filterState
    ) { allPets: List<Pet>, filters: FilterState ->
        val filtered = allPets.filter { pet ->
            val matchesQuery = filters.query.isBlank() ||
                    pet.name.contains(filters.query.trim(), ignoreCase = true) ||
                    pet.breed.contains(filters.query.trim(), ignoreCase = true)

            val matchesSpecies = filters.species.matchValue == null ||
                    pet.species.equals(filters.species.matchValue, ignoreCase = true)

            val matchesSize = filters.size.matchValue == null ||
                    pet.size.equals(filters.size.matchValue, ignoreCase = true)

            matchesQuery && matchesSpecies && matchesSize
        }

        CatalogUiState(
            pets = filtered,
            filterState = filters,
            isDatabaseEmpty = allPets.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogUiState()
    )

    fun onQueryChange(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun onSpeciesSelected(species: SpeciesFilter) {
        _filterState.update { it.copy(species = species) }
    }

    fun onSizeSelected(size: SizeFilter) {
        _filterState.update { it.copy(size = size) }
    }

    fun clearFilters() {
        _filterState.value = FilterState()
    }

    fun onToggleFavorite(pet: Pet) {
        viewModelScope.launch {
            petRepository.toggleFavorite(pet.id, pet.isFavorite)
        }
    }

    class Factory(private val petRepository: PetRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CatalogViewModel(petRepository) as T
        }
    }
}