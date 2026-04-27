package com.parkwatch.app.ui.report

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import coil.load
import com.parkwatch.app.databinding.FragmentReportDetailBinding
import com.parkwatch.app.domain.model.Report
import com.parkwatch.app.domain.model.ReportStatus
import com.parkwatch.app.ui.base.BaseFragment
import com.parkwatch.app.utils.gone
import com.parkwatch.app.utils.showSnackbar
import com.parkwatch.app.utils.visible
import com.parkwatch.app.viewmodel.ReportViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReportDetailFragment : BaseFragment() {

    private var _binding: FragmentReportDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReportViewModel by viewModels()
    private val args: ReportDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: android.os.Bundle?
    ) = FragmentReportDetailBinding.inflate(inflater, container, false)
        .also { _binding = it }.root

    override fun setupObservers() {
        collectFlow(viewModel.selectedReport) { report ->
            report?.let { renderReport(it) }
        }

        collectFlow(viewModel.uiState) { state ->
            when (state) {
                is ReportViewModel.ReportUiState.Loading -> binding.progressBar.visible()
                is ReportViewModel.ReportUiState.Success -> {
                    binding.progressBar.gone()
                    findNavController().navigateUp()
                    viewModel.resetState()
                }
                is ReportViewModel.ReportUiState.Error -> {
                    binding.progressBar.gone()
                    binding.root.showSnackbar(state.message)
                    viewModel.resetState()
                }
                else -> binding.progressBar.gone()
            }
        }
    }

    override fun setupListeners() {
        viewModel.loadReport(args.reportId)

        binding.btnEdit.setOnClickListener {
            val action = ReportDetailFragmentDirections.actionDetailToCreateEdit(args.reportId)
            findNavController().navigate(action)
        }
        binding.btnDelete.setOnClickListener {
            viewModel.delete(args.reportId)
        }
    }

    private fun renderReport(report: Report) {
        binding.tvTitle.text       = report.title
        binding.tvDescription.text = report.description
        binding.tvCategory.text    = "Categoría: ${report.category}"
        binding.tvStatus.text      = "Estado: ${report.status.value}"
        binding.tvAuthor.text      = "Reportado por: ${report.userName ?: "Anónimo"}"
        binding.tvDate.text        = "Fecha: ${report.createdAt?.take(10) ?: "—"}"
        binding.tvCoords.text      = "📍 ${report.latitude}, ${report.longitude}"

        // Usa el enum de dominio, no strings mágicos
        val colorRes = when (report.status) {
            ReportStatus.RESOLVED    -> android.R.color.holo_green_dark
            ReportStatus.IN_PROGRESS -> android.R.color.holo_orange_dark
            ReportStatus.PENDING     -> android.R.color.holo_red_dark
        }
        binding.tvStatus.setTextColor(resources.getColor(colorRes, null))

        // Cargar imagen si existe
        if (!report.photoUri.isNullOrEmpty()) {
            binding.ivPhoto.visibility = android.view.View.VISIBLE
            binding.ivPhoto.load(report.photoUri) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_gallery)
                error(android.R.drawable.ic_menu_report_image)
            }
        } else {
            binding.ivPhoto.visibility = android.view.View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
