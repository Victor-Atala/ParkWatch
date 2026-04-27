package com.parkwatch.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.parkwatch.app.domain.model.Report
import com.parkwatch.app.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ReportViewModel — MVVM correcto con Clean Architecture.
 *
 * Cambios clave respecto a la versión original:
 *
 * 1. NO depende de ReportRepository directamente.
 *    Solo depende de UseCases → el ViewModel no sabe cómo se obtienen los datos.
 *
 * 2. `reports` ya no es LiveData de Room.
 *    Es un StateFlow derivado del UseCase (que internamente usa Flow de Room).
 *    Ventaja: los Composables pueden usar collectAsState() de forma nativa.
 *
 * 3. `uiState` modela el estado completo de la pantalla con un sealed class.
 *    Incluye el estado de la operación en curso (idle/loading/success/error)
 *    separado de los datos (reportes), siguiendo el patrón UiState.
 *
 * 4. Manejo de WebSocket delegado al UseCase — el ViewModel no procesa JSON.
 */
@HiltViewModel
class ReportViewModel @Inject constructor(
    private val observeReports: ObserveReportsUseCase,
    private val refreshReports: RefreshReportsUseCase,
    private val getReportById: GetReportByIdUseCase,
    private val createReport: CreateReportUseCase,
    private val updateReport: UpdateReportUseCase,
    private val deleteReport: DeleteReportUseCase
) : ViewModel() {

    // ── UiState ───────────────────────────────────────────────────────────

    sealed class ReportUiState {
        object Idle    : ReportUiState()
        object Loading : ReportUiState()
        data class Success(val message: String = "") : ReportUiState()
        data class Error(val message: String)        : ReportUiState()
    }

    // ── StateFlows públicos (la UI observa solo estos) ────────────────────

    /** Stream reactivo de reportes — Room actualiza automáticamente */
    val reports: StateFlow<List<Report>> = observeReports()
        .stateIn(
            scope         = viewModelScope,
            started       = SharingStarted.WhileSubscribed(5_000),
            initialValue  = emptyList()
        )

    /** Estado de la operación en curso */
    private val _uiState = MutableStateFlow<ReportUiState>(ReportUiState.Idle)
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    /** Reporte seleccionado para detail/edit */
    private val _selectedReport = MutableStateFlow<Report?>(null)
    val selectedReport: StateFlow<Report?> = _selectedReport.asStateFlow()

    // ── Inicialización ────────────────────────────────────────────────────

    init {
        refresh()
    }

    // ── Operaciones ───────────────────────────────────────────────────────

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = ReportUiState.Loading
            refreshReports()
                .onSuccess { _uiState.value = ReportUiState.Idle }
                .onFailure { _uiState.value = ReportUiState.Error(it.message ?: "Error al cargar") }
        }
    }

    fun loadReport(id: String) {
        viewModelScope.launch {
            getReportById(id)
                .onSuccess { _selectedReport.value = it }
                .onFailure { _uiState.value = ReportUiState.Error(it.message ?: "Error al cargar reporte") }
        }
    }

    fun create(
        title: String, description: String, category: String,
        latitude: Double, longitude: Double, photoUri: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = ReportUiState.Loading
            createReport(title, description, category, latitude, longitude, photoUri)
                .onSuccess { _uiState.value = ReportUiState.Success("Reporte creado") }
                .onFailure { _uiState.value = ReportUiState.Error(it.message ?: "Error al crear") }
        }
    }

    fun update(
        id: String, title: String, description: String,
        category: String, status: String, latitude: Double, longitude: Double, photoUri: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = ReportUiState.Loading
            updateReport(id, title, description, category, status, latitude, longitude, photoUri)
                .onSuccess { _uiState.value = ReportUiState.Success("Reporte actualizado") }
                .onFailure { _uiState.value = ReportUiState.Error(it.message ?: "Error al actualizar") }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            _uiState.value = ReportUiState.Loading
            deleteReport(id)
                .onSuccess { _uiState.value = ReportUiState.Success("Reporte eliminado") }
                .onFailure { _uiState.value = ReportUiState.Error(it.message ?: "Error al eliminar") }
        }
    }

    fun selectReport(report: Report) { _selectedReport.value = report }
    fun resetState()                  { _uiState.value = ReportUiState.Idle }
}
