package com.example.rescueomar.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rescueomar.model.FilterState
import com.example.rescueomar.model.SizeFilter
import com.example.rescueomar.model.SpeciesFilter

@Composable
fun FilterChipsBar(
    filterState: FilterState,
    onQueryChange: (String) -> Unit,
    onSpeciesSelected: (SpeciesFilter) -> Unit,
    onSizeSelected: (SizeFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = filterState.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Buscar por nombre o raza...") },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null)
            },
            trailingIcon = {
                if (filterState.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            shape = MaterialTheme.shapes.large
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Especie",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SpeciesFilter.entries) { species ->
                FilterChip(
                    selected = filterState.species == species,
                    onClick = { onSpeciesSelected(species) },
                    label = { Text(species.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tamaño",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SizeFilter.entries) { size ->
                FilterChip(
                    selected = filterState.size == size,
                    onClick = { onSizeSelected(size) },
                    label = { Text(size.label) }
                )
            }
        }
    }
}