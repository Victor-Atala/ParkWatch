package com.parkwatch.app.domain.repository

import com.parkwatch.app.domain.model.Report
import kotlinx.coroutines.flow.Flow

/**
 * IReportRepository — Contrato de la capa de dominio.
 *
 * Clean Architecture: el dominio define la interfaz; la capa de datos la implementa.
 * Los UseCases solo dependen de esta interfaz, nunca de la implementación concreta.
 *
 * Retorna Flow<List<Report>> para que Room actualice la UI automáticamente
 * y Result<T> para operaciones puntuales, con manejo de errores explícito.
 */
interface IReportRepository {
    /** Stream reactivo de reportes desde Room (se actualiza automáticamente) */
    fun observeReports(): Flow<List<Report>>

    /** Refresca los reportes desde la API y los guarda en Room */
    suspend fun refreshReports(): Result<Unit>

    /** Obtiene un reporte por ID (primero Room, luego API si no existe) */
    suspend fun getReportById(id: String): Result<Report>

    /** Crea un reporte en el servidor y lo sincroniza en Room */
    suspend fun createReport(
        title: String,
        description: String,
        category: String,
        latitude: Double,
        longitude: Double,
        photoUri: String? = null
    ): Result<Report>

    /** Actualiza un reporte en el servidor y en Room */
    suspend fun updateReport(
        id: String,
        title: String,
        description: String,
        category: String,
        status: String,
        latitude: Double,
        longitude: Double,
        photoUri: String? = null
    ): Result<Report>

    /** Elimina un reporte del servidor y de Room */
    suspend fun deleteReport(id: String): Result<Unit>

    /** Maneja eventos WebSocket — actualiza Room sin llamadas REST */
    suspend fun handleWebSocketNewReport(reportJson: String)
    suspend fun handleWebSocketUpdateReport(reportJson: String)
    suspend fun handleWebSocketDeleteReport(reportId: String)
}
