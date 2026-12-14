package com.devmobile.example.petalert.data.remote

//
import com.devmobile.example.petalert.data.dto.CreateReportRequest
import com.devmobile.example.petalert.data.dto.ReportDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query


//définit les requetes HTTP envoyées à Supabase
// Query => aouter un paramètre dans la requete
// list meme quand ya un seul element => puis on récupère le premier élément
interface SupabaseApi {

    @GET("rest/v1/reports")
    suspend fun getReports(
        @Header("apikey") apiKey: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<ReportDto>

    @GET("rest/v1/reports")
    suspend fun getReportById(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Query("select") select: String = "*"
    ): List<ReportDto>

    @POST("rest/v1/reports")
    @Headers("Prefer: return=representation")
    suspend fun createReport(
        @Header("apikey") apiKey: String,
        @Body request: CreateReportRequest
    ): List<ReportDto>
}