package com.parkwatch.app.domain.usecase

import com.parkwatch.app.domain.model.Report
import com.parkwatch.app.domain.repository.IReportRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Cases de Reportes.
 *
 * Clean Architecture: cada UseCase encapsula una única regla de negocio.
 * El ViewModel invoca UseCases, nunca el Repository directamente.
 *
 * Ventajas:
 *  - Testeables de forma aislada (no necesitan Android)
 *  - El ViewModel no sabe cómo se obtienen los datos
 *  - Reglas de negocio centralizadas (validaciones, transformaciones)
 */

/** Observa el stream reactivo de reportes desde Room */
class ObserveReportsUseCase @Inject constructor(
    private val repository: IReportRepository
) {
    operator fun invoke(): Flow<List<Report>> = repository.observeReports()
}

/** Refresca reportes desde la API */
class RefreshReportsUseCase @Inject constructor(
    private val repository: IReportRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.refreshReports()
}

/** Carga un único reporte por ID */
class GetReportByIdUseCase @Inject constructor(
    private val repository: IReportRepository
) {
    suspend operator fun invoke(id: String): Result<Report> = repository.getReportById(id)
}

/** Crea un nuevo reporte con validación de campos obligatorios */
class CreateReportUseCase @Inject constructor(
    private val repository: IReportRepository
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        category: String,
        latitude: Double,
        longitude: Double,
        photoUri: String? = null
    ): Result<Report> {
        // Regla de negocio: validación antes de llamar al repositorio
        if (title.isBlank()) return Result.failure(IllegalArgumentException("El título es obligatorio"))
        if (description.isBlank()) return Result.failure(IllegalArgumentException("La descripción es obligatoria"))
        if (category.isBlank()) return Result.failure(IllegalArgumentException("La categoría es obligatoria"))
        if (latitude == 0.0 && longitude == 0.0) return Result.failure(IllegalArgumentException("Las coordenadas no son válidas"))

        return repository.createReport(title.trim(), description.trim(), category, latitude, longitude, photoUri)
    }
}

/** Actualiza un reporte existente */
class UpdateReportUseCase @Inject constructor(
    private val repository: IReportRepository
) {
    suspend operator fun invoke(
        id: String,
        title: String,
        description: String,
        category: String,
        status: String,
        latitude: Double,
        longitude: Double,
        photoUri: String? = null
    ): Result<Report> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("El título es obligatorio"))
        return repository.updateReport(id, title.trim(), description.trim(), category, status, latitude, longitude, photoUri)
    }
}

/** Elimina un reporte */
class DeleteReportUseCase @Inject constructor(
    private val repository: IReportRepository
) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.deleteReport(id)
}
