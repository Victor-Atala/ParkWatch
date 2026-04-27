package com.parkwatch.app.data.network

import com.google.gson.annotations.SerializedName
import com.parkwatch.app.data.local.ReportEntity
import com.parkwatch.app.domain.model.Report
import com.parkwatch.app.domain.model.ReportStatus

/**
 * ReportDto — Data Transfer Object para la capa de red (Retrofit/Gson).
 *
 * Clean Architecture: los DTOs solo existen en la capa de datos.
 * Tienen métodos de mapeo hacia/desde entidades de dominio y Room.
 */
data class ReportDto(
    @SerializedName("_id")         val id: String,
    @SerializedName("title")       val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("category")    val category: String,
    @SerializedName("status")      val status: String,
    @SerializedName("latitude")    val latitude: Double,
    @SerializedName("longitude")   val longitude: Double,
    @SerializedName("userName")    val userName: String?,
    @SerializedName("photoUri")    val photoUri: String?,
    @SerializedName("createdAt")   val createdAt: String?,
    @SerializedName("updatedAt")   val updatedAt: String?
)

/** ReportDto → modelo de dominio */
fun ReportDto.toDomain() = Report(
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
    isPendingSync = false
)

/** ReportDto → entidad de Room (atajo para sincronización) */
fun ReportDto.toEntity() = ReportEntity(
    id          = id,
    title       = title,
    description = description,
    category    = category,
    status      = status,
    latitude    = latitude,
    longitude   = longitude,
    userName    = userName,
    photoUri    = photoUri,
    createdAt   = createdAt,
    updatedAt   = updatedAt
)
