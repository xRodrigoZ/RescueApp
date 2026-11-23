package com.example.rescueomar.ui.screens.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rescueomar.domain.model.Pet
import com.example.rescueomar.ui.components.EmptyOrErrorState
import com.example.rescueomar.ui.components.FilterChipsBar
import com.example.rescueomar.ui.components.PetCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onBack: () -> Unit,
    onPetClick: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo de mascotas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            FilterChipsBar(
                filterState = state.filterState,
                onQueryChange = viewModel::onQueryChange,
                onSpeciesSelected = viewModel::onSpeciesSelected,
                onSizeSelected = viewModel::onSizeSelected
            )

            if (state.pets.isEmpty()) {
                EmptyOrErrorState(
                    icon = if (state.filterState.hasActiveFilters) {
                        Icons.Rounded.SearchOff
                    } else {
                        Icons.Rounded.Pets
                    },
                    title = if (state.filterState.hasActiveFilters) {
                        "Sin resultados con estos filtros"
                    } else {
                        "Catálogo vacío"
                    },
                    description = if (state.filterState.hasActiveFilters) {
                        "Intenta limpiar los filtros o buscar otro nombre o raza."
                    } else {
                        "Por el momento no hay mascotas registradas en el catálogo."
                    },
                    actionLabel = if (state.filterState.hasActiveFilters) "Limpiar filtros" else null,
                    onActionClick = if (state.filterState.hasActiveFilters) viewModel::clearFilters else null,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = state.pets,
                        key = { pet: Pet -> pet.id.ifBlank { pet.name } }
                    ) { pet: Pet ->
                        PetCard(
                            pet = pet,
                            onClick = { onPetClick(pet.id) },
                            onToggleFavorite = { viewModel.onToggleFavorite(pet) }
                        )
                    }
                }
            }
        }
    }
}