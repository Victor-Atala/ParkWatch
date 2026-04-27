package com.parkwatch.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.parkwatch.app.domain.model.Report
import com.parkwatch.app.domain.model.ReportStatus

/**
 * ReportEntity — Entidad de Room (capa de datos).
 *
 * Clean Architecture: esta clase SOLO existe en la capa de datos.
 * Tiene un método toDomain() para convertirse a la entidad de dominio.
 * El dominio nunca importa esta clase.
 */
@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val userName: String?,
    val photoUri: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val syncedAt: Long = System.currentTimeMillis(),
    val isPendingSync: Boolean = false
) {
    /** Convierte entidad de Room → modelo de dominio */
    fun toDomain() = Report(
        id          = id,
        title       = title,
        description = description,
        category    = category,
        status      = ReportStatus.fromValue(status),
        latitude    = latitude,
        longitude   = longitude,
        userName    = userName,
        photoUri    = photoUri,
        createdAt   = createdAt,
        updatedAt   = updatedAt,
        isPendingSync = isPendingSync
    )
}

/** Convierte modelo de dominio → entidad de Room */
fun Report.toEntity() = ReportEntity(
    id          = id,
    title       = title,
    description = description,
    category    = category,
    status      = status.value,
    latitude    = latitude,
    longitude   = longitude,
    userName    = userName,
    photoUri    = photoUri,
    createdAt   = createdAt,
    updatedAt   = updatedAt,
    isPendingSync = isPendingSync
)
