package com.parkwatch.app.ui.report

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import coil.load
import com.parkwatch.app.R
import com.parkwatch.app.databinding.FragmentCreateEditReportBinding
import com.parkwatch.app.ui.base.BaseFragment
import com.parkwatch.app.ui.camera.CameraFragment
import com.parkwatch.app.utils.gone
import com.parkwatch.app.utils.showSnackbar
import com.parkwatch.app.utils.visible
import com.parkwatch.app.viewmodel.ReportViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CreateEditReportFragment : BaseFragment() {

    private var _binding: FragmentCreateEditReportBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReportViewModel by viewModels()
    private val args: CreateEditReportFragmentArgs by navArgs()

    private val isEditMode get() = args.reportId.isNotEmpty()
    private var latitude  = 19.4326
    private var longitude = -99.1332
    private var photoUri: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: android.os.Bundle?
    ) = FragmentCreateEditReportBinding.inflate(inflater, container, false)
        .also { _binding = it }.root

    override fun setupObservers() {
        collectFlow(viewModel.uiState) { state ->
            when (state) {
                is ReportViewModel.ReportUiState.Loading -> {
                    binding.progressBar.visible()
                    binding.btnSave.isEnabled = false
                }
                is ReportViewModel.ReportUiState.Success -> {
                    binding.progressBar.gone()
                    findNavController().navigateUp()
                    viewModel.resetState()
                }
                is ReportViewModel.ReportUiState.Error -> {
                    binding.progressBar.gone()
                    binding.btnSave.isEnabled = true
                    binding.root.showSnackbar(state.message)
                    viewModel.resetState()
                }
                else -> {
                    binding.progressBar.gone()
                    binding.btnSave.isEnabled = true
                }
            }
        }

        if (isEditMode) {
            collectFlow(viewModel.selectedReport) { report ->
                report ?: return@collectFlow
                binding.etTitle.setText(report.title)
                binding.etDescription.setText(report.description)
                binding.actvCategory.setText(report.category, false)
                binding.actvStatus.setText(report.status.value, false)
                binding.etLatitude.setText(report.latitude.toString())
                binding.etLongitude.setText(report.longitude.toString())
                latitude  = report.latitude
                longitude = report.longitude
            }
        }
    }

    override fun setupListeners() {
        setupDropdowns()
        observeCameraResult()

        if (isEditMode) {
            binding.tvTitle.text = "Editar Reporte"
            binding.tilStatus.visible()
            viewModel.loadReport(args.reportId)
        } else {
            binding.tvTitle.text = "Nuevo Reporte"
            binding.tilStatus.gone()
        }

        binding.btnSave.setOnClickListener { saveReport() }
        binding.btnCancel.setOnClickListener { findNavController().navigateUp() }
        binding.btnCamera?.setOnClickListener {
            findNavController().navigate(R.id.action_create_edit_to_camera)
        }
    }

    private fun observeCameraResult() {
        findNavController()
            .currentBackStackEntry
            ?.savedStateHandle
            ?.getLiveData<String>(CameraFragment.KEY_PHOTO_URI)
            ?.observe(viewLifecycleOwner) { uriString ->
                photoUri = uriString
                binding.ivPhotoPreview?.let { imageView ->
                    imageView.visible()
                    imageView.load(Uri.parse(uriString)) {
                        crossfade(true)
                        placeholder(R.mipmap.ic_launcher)
                    }
                }
            }
    }


    private fun saveReport() {
        val title       = binding.etTitle.text.toString()
        val description = binding.etDescription.text.toString()
        val category    = binding.actvCategory.text.toString()
        val lat         = binding.etLatitude.text.toString().toDoubleOrNull() ?: latitude
        val lng         = binding.etLongitude.text.toString().toDoubleOrNull() ?: longitude
        
        if (isEditMode) {
            val status = binding.actvStatus.text.toString().ifEmpty { "pending" }
            viewModel.update(args.reportId, title, description, category, status, lat, lng, photoUri)
        } else {
            viewModel.create(title, description, category, lat, lng, photoUri)
        }
        // Las validaciones de campos vacíos están en CreateReportUseCase / UpdateReportUseCase
    }

    private fun setupDropdowns() {
        val categories = listOf("Bache", "Alumbrado", "Basura", "Accidente", "Vandalismo", "Otro")
        binding.actvCategory.setAdapter(
            ArrayAdapter(requireContext(), R.layout.list_item_dropdown, categories)
        )
        val statuses = listOf("pending", "in_progress", "resolved")
        binding.actvStatus.setAdapter(
            ArrayAdapter(requireContext(), R.layout.list_item_dropdown, statuses)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
