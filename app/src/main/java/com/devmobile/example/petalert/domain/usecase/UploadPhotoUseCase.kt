package com.devmobile.example.petalert.domain.usecase

import com.devmobile.example.petalert.data.remote.StorageRemoteDataSource
import com.devmobile.example.petalert.domain.repository.PhotoStorageRepository


class UploadPhotoUseCase(
    private val repository: PhotoStorageRepository
) {
    suspend operator fun invoke(photoUri: String): String {
        return repository.uploadPhoto(photoUri)
    }
}