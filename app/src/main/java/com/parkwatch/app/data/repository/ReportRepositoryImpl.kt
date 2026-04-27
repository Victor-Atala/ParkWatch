package com.parkwatch.app.data.repository

import com.parkwatch.app.data.local.ReportDao
import com.parkwatch.app.data.local.ReportEntity
import com.parkwatch.app.data.local.toEntity // Asegúrate que esta función exista en ReportEntity.kt
import com.parkwatch.app.data.network.ReportApiService
import com.parkwatch.app.data.network.toDomain
import com.parkwatch.app.data.network.toEntity // Importante: extensión para ReportDto
import com.parkwatch.app.domain.model.Report
import com.parkwatch.app.domain.repository.IReportRepository
import com.google.gson.Gson
import com.parkwatch.app.data.network.ReportDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.parkwatch.app.utils.NotificationHelper
import com.parkwatch.app.workers.SyncWorker
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import android.net.Uri
import android.util.Base64

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val dao: ReportDao,
    private val api: ReportApiService,
    private val gson: Gson,
    private val notificationHelper: NotificationHelper,
    @ApplicationContext private val context: Context
) : IReportRepository {

    override fun observeReports(): Flow<List<Report>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun refreshReports(): Result<Unit> = runCatching {
        android.util.Log.d("Sync", "Iniciando proceso de sincronización...")

        // 1. Intentar subir reportes pendientes (Offline -> Server)
        val pending = dao.getPendingSync()
        android.util.Log.d("Sync", "Reportes pendientes encontrados: ${pending.size}")
        
        pending.forEach { report ->
            try {
                android.util.Log.d("Sync", "Subiendo reporte pendiente: ${report.id}")
                val base64Photo = convertUriToBase64(report.photoUri)
                
                val created = api.createReport(
                    mapOf(
                        "title" to report.title,
                        "description" to report.description,
                        "category" to report.category,
                        "latitude" to report.latitude,
                        "longitude" to report.longitude,
                        "photoUri" to base64Photo
                    )
                )

                // VALIDACIÓN: Solo borrar si el servidor devolvió un ID válido
                // Esto evita perder el reporte si el servidor devuelve basura (como en tus logs)
                if (created.id.isNotEmpty()) {
                    android.util.Log.d("Sync", "Reporte subido con éxito, ID servidor: ${created.id}")
                    dao.deleteById(report.id)
                    dao.insert(created.toEntity().copy(isPendingSync = false))
                } else {
                    android.util.Log.w("Sync", "El servidor devolvió un reporte sin ID válido. No se borrará el local.")
                }
            } catch (e: Exception) {
                android.util.Log.e("Sync", "Error al subir reporte ${report.id}: ${e.message}")
            }
        }

        // 2. Descargar reportes del servidor (Server -> Local)
        try {
            android.util.Log.d("Sync", "Descargando reportes del servidor...")
            val response = api.getReports()
            android.util.Log.d("Sync", "Recibidos ${response.size} reportes del servidor")
            
            response.forEach { dto ->
                if (!dao.existsById(dto.id)) {
                    android.util.Log.d("Sync", "Nuevo reporte detectado: ${dto.title}")
                    notificationHelper.showNewReportNotification(dto.title, dto.category)
                }
                dao.insert(dto.toEntity())
            }
        } catch (e: Exception) {
            android.util.Log.e("Sync", "Error al descargar reportes: ${e.message}")
            // No propagamos el error para permitir que la parte de subida se considere "exitosa" si funcionó
        }
    }

    override suspend fun getReportById(id: String): Result<Report> = runCatching {
        val local = dao.getById(id)
        if (local != null) {
            local.toDomain()
        } else {
            val remote = api.getReport(id)
            val domain = remote.toDomain()
            dao.insert(remote.toEntity()) // Guardamos el DTO convertido a entidad
            domain
        }
    }

    override suspend fun createReport(
        title: String, description: String, category: String,
        latitude: Double, longitude: Double, photoUri: String?
    ): Result<Report> = runCatching {
        try {
            // 1. Intentar subir al servidor (convertimos a Base64 al vuelo)
            val base64Photo = convertUriToBase64(photoUri)
            
            val createdDto = api.createReport(
                mapOf<String, Any?>(
                    "title"       to title,
                    "description" to description,
                    "category"    to category,
                    "latitude"    to latitude,
                    "longitude"   to longitude,
                    "photoUri"    to base64Photo
                )
            )
            val domain = createdDto.toDomain()
            dao.insert(createdDto.toEntity())
            domain
        } catch (e: Exception) {
            // 2. Si falla la red, guardamos LOCALMENTE con la URI original (no Base64)
            val tempId = UUID.randomUUID().toString()
            val offlineReport = ReportEntity(
                id = tempId,
                title = title,
                description = description,
                category = category,
                status = "pending",
                latitude = latitude,
                longitude = longitude,
                userName = "Tu (Offline)",
                photoUri = photoUri, // URI local, ligera
                createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date()),
                updatedAt = null,
                isPendingSync = true
            )
            dao.insert(offlineReport)
            
            // Programar sincronización inmediata
            SyncWorker.startImmediateSync(context)
            
            offlineReport.toDomain()
        }
    }

    override suspend fun updateReport(
        id: String, title: String, description: String,
        category: String, status: String, latitude: Double, longitude: Double, photoUri: String?
    ): Result<Report> = runCatching {
        val base64Photo = convertUriToBase64(photoUri)
        
        val updatedDto = api.updateReport(
            id,
            mapOf<String, Any?>(
                "title"       to title,
                "description" to description,
                "category"    to category,
                "status"      to status,
                "latitude"    to latitude,
                "longitude"   to longitude,
                "photoUri"    to base64Photo
            )
        )
        val domain = updatedDto.toDomain()
        dao.insert(updatedDto.toEntity())
        domain
    }

    /**
     * Helper para convertir URI a Base64 en un hilo de fondo.
     * Si la URI ya es una URL o Base64, la devuelve tal cual.
     */
    private suspend fun convertUriToBase64(uriString: String?): String? = withContext(Dispatchers.IO) {
        if (uriString.isNullOrEmpty() || uriString.startsWith("http") || uriString.startsWith("data:")) {
            return@withContext uriString
        }
        try {
            val uri = Uri.parse(uriString)
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.use { it.readBytes() }
            if (bytes != null) {
                "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
            } else {
                uriString
            }
        } catch (e: Exception) {
            e.printStackTrace()
            uriString
        }
    }

    override suspend fun deleteReport(id: String): Result<Unit> = runCatching {
        api.deleteReport(id)
        dao.deleteById(id)
    }

    override suspend fun handleWebSocketNewReport(reportJson: String) {
        runCatching {
            val dto = gson.fromJson(reportJson, ReportDto::class.java)
            dao.insert(dto.toEntity())
        }
    }

    override suspend fun handleWebSocketUpdateReport(reportJson: String) {
        runCatching {
            val dto = gson.fromJson(reportJson, ReportDto::class.java)
            dao.insert(dto.toEntity())
        }
    }

    override suspend fun handleWebSocketDeleteReport(reportId: String) {
        runCatching { dao.deleteById(reportId) }
    }
}