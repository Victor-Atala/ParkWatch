package com.parkwatch.app.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.parkwatch.app.domain.model.Report
import com.parkwatch.app.viewmodel.ReportViewModel

/**
 * ReportListScreen — Compose con dominio limpio.
 *
 * Cambios vs. versión original:
 * - `reports` es StateFlow<List<Report>> (dominio), no LiveData de Room
 *   → collectAsState() en lugar de observeAsState()
 * - ReportCard recibe un objeto `Report` del dominio (no strings sueltos)
 * - Separación clara: la pantalla solo renderiza, el ViewModel gestiona estado
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportListScreen(
    viewModel: ReportViewModel,
    onReportClick: (String) -> Unit,
    onAddReportClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val reports by viewModel.reports.collectAsState()   // ← StateFlow directo

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reportes",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refrescar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor      = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor   = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick          = onAddReportClick,
                containerColor   = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo reporte")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (uiState) {
                is ReportViewModel.ReportUiState.Loading -> {
                    ParkWatchLoadingIndicator()
                }
                is ReportViewModel.ReportUiState.Error -> {
                    val msg = (uiState as ReportViewModel.ReportUiState.Error).message
                    Column(
                        modifier              = Modifier.align(Alignment.Center),
                        horizontalAlignment   = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text  = "⚠️ $msg",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(16.dp))
                        ParkWatchButton(text = "Reintentar", modifier = Modifier.width(160.dp)) {
                            viewModel.refresh()
                        }
                    }
                }
                else -> {
                    if (reports.isEmpty()) {
                        Column(
                            modifier              = Modifier.align(Alignment.Center),
                            horizontalAlignment   = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text  = "No hay reportes aún",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text  = "Toca + para crear el primero",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier        = Modifier.fillMaxSize(),
                            contentPadding  = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(items = reports, key = { it.id }) { report ->
                                ReportCard(
                                    report  = report,
                                    onClick = { onReportClick(report.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
