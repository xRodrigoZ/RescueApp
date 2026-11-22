package com.example.rescueomar.data.media

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ImageStorageManager(private val context: Context) {

    private val reportsDir: File
        get() = File(context.filesDir, "pet_reports").apply {
            if (!exists()) mkdirs()
        }

    /**
     * Crea un archivo temporal en cache para que la cámara escriba la captura inicial.
     */
    fun createTempCameraImageUri(): Pair<Uri, File> {
        val cacheDir = File(context.cacheDir, "camera_temp").apply {
            if (!exists()) mkdirs()
        }
        val tempFile = File.createTempFile("temp_capture_", ".jpg", cacheDir)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return uri to tempFile
    }

    /**
     * Copia una foto aceptada al almacenamiento interno permanente (filesDir)
     * y devuelve la ruta local persistente (file://...) para guardarla en Room.
     */
    fun saveImagePermanently(sourceUri: Uri): String? {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val destinationFile = File(reportsDir, "report_$timestamp.jpg")

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destinationFile).use { output ->
                    input.copyTo(output)
                }
            }

            if (destinationFile.exists() && destinationFile.length() > 0L) {
                Uri.fromFile(destinationFile).toString()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteTempFile(file: File?) {
        try {
            if (file != null && file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }
}