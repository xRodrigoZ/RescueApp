package com.example.rescueomar.data.remote.entity

import com.google.firebase.firestore.DocumentId

data class AdoptionRemoteEntity(
    @DocumentId
    val id: String = "",
    val petId: String = "",
    val petName: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val notes: String = "",
    val createdAtMillis: Long = 0L,
    val status: String = "Solicitada"
)