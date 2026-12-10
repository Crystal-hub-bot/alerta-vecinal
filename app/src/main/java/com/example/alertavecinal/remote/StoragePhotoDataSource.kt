package com.example.alertavecinal.data.remote

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.File

class StoragePhotoDataSource(
    private val storage: FirebaseStorage
) {
    suspend fun uploadIncidentPhoto(incidentId: String, localPath: String): Result<String> =
        runCatching {
            val file = File(localPath)
            require(file.exists()) { "El archivo local no existe: $localPath" }

            val ref = storage.reference.child("incidents/$incidentId/${file.name}")
            ref.putFile(Uri.fromFile(file)).await()
            ref.downloadUrl.await().toString()
        }
}