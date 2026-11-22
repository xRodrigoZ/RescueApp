package com.example.rescueomar.model

enum class SpeciesFilter(val label: String, val matchValue: String?) {
    ALL("Todos", null),
    DOGS("Perros", "Perro"),
    CATS("Gatos", "Gato"),
    OTHERS("Otros", "Otro")
}

enum class SizeFilter(val label: String, val matchValue: String?) {
    ALL("Todos", null),
    SMALL("Pequeño", "Pequeño"),
    MEDIUM("Mediano", "Mediano"),
    LARGE("Grande", "Grande")
}

data class FilterState(
    val query: String = "",
    val species: SpeciesFilter = SpeciesFilter.ALL,
    val size: SizeFilter = SizeFilter.ALL
) {
    val hasActiveFilters: Boolean
        get() = query.isNotBlank() || species != SpeciesFilter.ALL || size != SizeFilter.ALL
}