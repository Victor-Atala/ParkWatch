package com.parkwatch.app.data.network

import retrofit2.http.*

/**
 * ReportApiService — Interfaz de Retrofit para la API de reportes.
 * Solo la capa de datos la conoce.
 */
interface ReportApiService {
    @GET("reports")
    suspend fun getReports(): List<ReportDto>

    @GET("reports/{id}")
    suspend fun getReport(@Path("id") id: String): ReportDto

    @POST("reports")
    suspend fun createReport(@Body body: Map<String, @JvmSuppressWildcards Any?>): ReportDto

    @PUT("reports/{id}")
    suspend fun updateReport(
        @Path("id") id: String,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): ReportDto

    @DELETE("reports/{id}")
    suspend fun deleteReport(@Path("id") id: String)
}
