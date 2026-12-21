package com.devmobile.example.petalert.domain.usecase

import com.devmobile.example.petalert.domain.repository.PhotoStorageRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class UploadPhotoUseCaseTest {

    private lateinit var repository: PhotoStorageRepository
    private lateinit var useCase: UploadPhotoUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = UploadPhotoUseCase(repository)
    }

    @Test
    fun `invoke should return uploaded photo url`() = runTest {
        val photoUri = "content://photo"
        val expectedUrl = "https://example.com/photo.jpg"

        coEvery {
            repository.uploadPhoto(photoUri)
        } returns expectedUrl

        val result = useCase(photoUri)

        assertEquals(expectedUrl, result)
        coVerify(exactly = 1) {
            repository.uploadPhoto(photoUri)
        }
    }

    @Test
    fun `invoke should propagate upload exception`() = runTest {
        val photoUri = "content://photo"

        coEvery {
            repository.uploadPhoto(photoUri)
        } throws RuntimeException("Erreur upload")

        try {
            useCase(photoUri)
            throw AssertionError("Une exception était attendue")
        } catch (e: RuntimeException) {
            assertEquals("Erreur upload", e.message)
        }
    }
}