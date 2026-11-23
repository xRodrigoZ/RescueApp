package com.example.rescueomar.data.remote

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StorageRemoteDataSource(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    suspend fun uploadReportImage(userId: String, localUri: Uri): String {
        val safeUserId = userId.ifBlank { "anonymous" }
        val storageRef = storage.reference
            .child("pet_reports")
            .child(safeUserId)
            .child("${UUID.randomUUID()}.jpg")

        storageRef.putFile(localUri).await()
        return storageRef.downloadUrl.await().toString()
    }
}