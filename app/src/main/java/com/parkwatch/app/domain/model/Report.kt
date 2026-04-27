package com.parkwatch.app.domain.model

/**
 * Report — Entidad de dominio pura.
 *
 * Clean Architecture: la capa de dominio NO depende de ninguna otra capa.
 * No tiene anotaciones de Room, Retrofit ni Android.
 * Es la fuente de verdad del negocio.
 */
data class Report(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: ReportStatus,
    val latitude: Double,
    val longitude: Double,
    val userName: String?,
    val photoUri: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val isPendingSync: Boolean = false
)

enum class ReportStatus(val value: String) {
    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    RESOLVED("resolved");

    companion object {
        fun fromValue(value: String) = entries.firstOrNull { it.value == value } ?: PENDING
    }
}
