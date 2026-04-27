package com.parkwatch.app.ui.report

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.parkwatch.app.R
import com.parkwatch.app.ui.base.BaseFragment
import com.parkwatch.app.ui.compose.ReportListScreen
import com.parkwatch.app.viewmodel.ReportViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * ReportListFragment — aloja la pantalla Compose de lista de reportes.
 *
 * Patrón híbrido Fragment + Compose:
 * La pantalla Compose recibe el ViewModel directamente; StateFlows se
 * colectan con collectAsState() dentro de los Composables.
 *
 * El Fragment no necesita setupObservers() propio porque Compose
 * maneja la reactividad internamente.
 */
@AndroidEntryPoint
class ReportListFragment : BaseFragment() {

    private val viewModel: ReportViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: android.os.Bundle?
    ) = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            MaterialTheme {
                ReportListScreen(
                    viewModel     = viewModel,
                    onReportClick = { reportId ->
                        val action = ReportListFragmentDirections.actionReportListToDetail(reportId)
                        findNavController().navigate(action)
                    },
                    onAddReportClick = {
                        findNavController().navigate(R.id.action_report_list_to_create_edit)
                    }
                )
            }
        }
    }
}
