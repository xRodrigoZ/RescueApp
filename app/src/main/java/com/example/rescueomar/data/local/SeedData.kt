package com.example.rescueomar.data.local

object SeedData {
    fun getInitialPets(): List<PetEntity> = listOf(
        PetEntity(
            name = "Max",
            species = "Perro",
            breed = "Labrador Retriever",
            age = 2,
            size = "Grande",
            description = "Muy juguetón, sociable con niños y otros perros. Vacunado y desparasitado.",
            imageUri = "https://images.unsplash.com/photo-1552053831-71594a27632d?w=800",
            latitude = 19.2826,
            longitude = -99.6557,
            available = true,
            isFavorite = false
        ),
        PetEntity(
            name = "Luna",
            species = "Gato",
            breed = "Siamés Mestizo",
            age = 1,
            size = "Pequeño",
            description = "Tranquila, cariñosa y acostumbrada a vivir en departamento. Usa arenero.",
            imageUri = "https://images.unsplash.com/photo-1513360371669-4adf3dd7dff8?w=800",
            latitude = 19.2860,
            longitude = -99.6512,
            available = true,
            isFavorite = true
        ),
        PetEntity(
            name = "Rocky",
            species = "Perro",
            breed = "Beagle",
            age = 3,
            size = "Mediano",
            description = "Curioso, lleno de energía e ideal para familias activas que disfrutan caminar.",
            imageUri = "https://images.unsplash.com/photo-1505628346881-b72b27e84530?w=800",
            latitude = 19.2795,
            longitude = -99.6601,
            available = true,
            isFavorite = false
        ),
        PetEntity(
            name = "Milo",
            species = "Gato",
            breed = "Atigrado Naranja",
            age = 0,
            size = "Pequeño",
            description = "Cachorro rescatado, muy tierno y juguetón. Busca un hogar lleno de amor.",
            imageUri = "https://images.unsplash.com/photo-1574158622682-e40e69881006?w=800",
            latitude = 19.2842,
            longitude = -99.6480,
            available = true,
            isFavorite = false
        ),
        PetEntity(
            name = "Canela",
            species = "Perro",
            breed = "Mestizo",
            age = 4,
            size = "Mediano",
            description = "Noble, obediente y excelente compañera. Ya está esterilizada.",
            imageUri = "https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=800",
            latitude = 19.2901,
            longitude = -99.6540,
            available = true,
            isFavorite = false
        ),
        PetEntity(
            name = "Copo",
            species = "Otro",
            breed = "Conejo Cabeza de León",
            age = 1,
            size = "Pequeño",
            description = "Dócil y acostumbrado al contacto humano. Incluye jaula de transporte.",
            imageUri = "https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?w=800",
            latitude = 19.2810,
            longitude = -99.6530,
            available = true,
            isFavorite = false
        )
    )
}