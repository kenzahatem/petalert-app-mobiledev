    package com.devmobile.example.petalert.ui


    import android.content.Context
    import com.devmobile.example.petalert.BuildConfig
    import com.devmobile.example.petalert.data.remote.ReportRemoteDataSource
    import com.devmobile.example.petalert.data.remote.StorageApi
    import com.devmobile.example.petalert.data.remote.StorageRemoteDataSource
    import com.devmobile.example.petalert.data.remote.SupabaseApi
    import com.devmobile.example.petalert.data.repository.ReportRepositoryImpl
    import com.devmobile.example.petalert.domain.repository.PhotoStorageRepository
    import com.devmobile.example.petalert.domain.repository.ReportRepository
    import com.devmobile.example.petalert.domain.usecase.CreateReportUseCase
    import com.devmobile.example.petalert.domain.usecase.GetReportByIdUseCase
    import com.devmobile.example.petalert.domain.usecase.GetReportsUseCase
    import com.devmobile.example.petalert.domain.usecase.UploadPhotoUseCase
    import com.devmobile.example.petalert.presentation.addreport.AddReportViewModel
    import com.devmobile.example.petalert.presentation.details.DetailViewModel
    import com.devmobile.example.petalert.presentation.home.HomeViewModel

    import kotlinx.serialization.json.Json
    import okhttp3.MediaType.Companion.toMediaType
    import retrofit2.Retrofit
    import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory

    class AppContainer(context: Context)     {

        // 1. Configuration JSON
        private val json = Json {
            ignoreUnknownKeys = true
        }

        // 2. Création du client Retrofit
        private val retrofit = Retrofit.Builder()
            .baseUrl(BuildConfig.SUPABASE_URL)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()

        // 3. Création de l'interface API
        private val supabaseApi =
            retrofit.create(SupabaseApi::class.java)

        private val storageApi = retrofit.create(StorageApi::class.java)

        private val storageRemoteDataSource = StorageRemoteDataSource(
            context = context.applicationContext,
            api = storageApi,
            apiKey = BuildConfig.SUPABASE_ANON_KEY,
            supabaseUrl = BuildConfig.SUPABASE_URL
        )

        private val photoStorageRepository: PhotoStorageRepository =
            storageRemoteDataSource
        val uploadPhotoUseCase = UploadPhotoUseCase(
            photoStorageRepository
        )
        // 4. Création de la source de données
        private val remoteDataSource = ReportRemoteDataSource(
            api = supabaseApi,
            apiKey = BuildConfig.SUPABASE_ANON_KEY
        )

        // 5. Création du Repository
        private val reportRepository: ReportRepository =
            ReportRepositoryImpl(remoteDataSource)

        // 6. Création des UseCases
        val getReportsUseCase =
            GetReportsUseCase(reportRepository)

        val getReportByIdUseCase =
            GetReportByIdUseCase(reportRepository)

        val createReportUseCase =
            CreateReportUseCase(reportRepository)

        // 7. Création des ViewModels
        fun createHomeViewModel(): HomeViewModel {
            return HomeViewModel(getReportsUseCase)
        }

        fun createDetailViewModel(): DetailViewModel {
            return DetailViewModel(getReportByIdUseCase)
        }


        fun createAddReportViewModel() = AddReportViewModel(
            createReportUseCase = createReportUseCase,
            uploadPhotoUseCase = uploadPhotoUseCase
        )

    }