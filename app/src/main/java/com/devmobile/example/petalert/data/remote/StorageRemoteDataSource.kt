package com.devmobile.example.petalert.data.remote

import android.content.Context
import android.net.Uri
import com.devmobile.example.petalert.domain.repository.PhotoStorageRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

class StorageRemoteDataSource(
    private val context: Context,
    private val api: StorageApi,
    private val apiKey: String,
    private val supabaseUrl: String
) : PhotoStorageRepository {

    override suspend fun uploadPhoto(photoUri: String): String {

        val uri = Uri.parse(photoUri)

        val inputStream = context.contentResolver
            .openInputStream(uri)
            ?: throw IllegalStateException(
                "Impossible de lire la photo sélectionnée."
            )

        val imageBytes = inputStream.use {
            it.readBytes()
        }

        if (imageBytes.isEmpty()) {
            throw IllegalStateException("La photo est vide.")
        }

        val fileName = "${UUID.randomUUID()}.jpg"

        val requestBody = imageBytes.toRequestBody(
            "image/jpeg".toMediaType()
        )

        api.uploadPhoto(
            bucket = "report-photos",
            fileName = fileName,
            apiKey = apiKey,
            contentType = "image/jpeg",
            image = requestBody
        )

        return "${supabaseUrl.trimEnd('/')}/storage/v1/object/public/report-photos/$fileName"
    }
}