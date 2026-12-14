package com.devmobile.example.petalert.data.remote

import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface StorageApi {

    @POST("storage/v1/object/{bucket}/{fileName}")
    suspend fun uploadPhoto(
        @Path("bucket") bucket: String,
        @Path("fileName") fileName: String,
        @Header("apikey") apiKey: String,
        @Header("Content-Type") contentType: String,
        @Body image: RequestBody
    )
}