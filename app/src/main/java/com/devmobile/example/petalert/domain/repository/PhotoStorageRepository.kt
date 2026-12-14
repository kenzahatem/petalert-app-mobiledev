package com.devmobile.example.petalert.domain.repository

interface PhotoStorageRepository {
    suspend fun uploadPhoto(photoUri: String): String
}