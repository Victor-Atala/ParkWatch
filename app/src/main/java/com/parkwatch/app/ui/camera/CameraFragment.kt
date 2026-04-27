package com.parkwatch.app.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.parkwatch.app.databinding.FragmentCameraBinding
import com.parkwatch.app.utils.showSnackbar
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * CameraFragment — HARDWARE 2: CameraX.
 * Movido al paquete ui.camera para seguir la estructura de paquetes por feature.
 * Sin cambios de lógica respecto al original.
 */
@AndroidEntryPoint
class CameraFragment : Fragment() {

    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!

    private var imageCapture: ImageCapture? = null
    private var flashEnabled = false

    companion object {
        const val KEY_PHOTO_URI   = "photo_uri"
        private const val TAG     = "CameraFragment"
        private const val FMT     = "yyyy-MM-dd-HH-mm-ss-SSS"
    }

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCamera()
            else {
                binding.root.showSnackbar("Permiso de cámara denegado")
                findNavController().navigateUp()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnCapture.setOnClickListener { takePhoto() }
        binding.btnFlash.setOnClickListener   { toggleFlash() }
        binding.btnBack.setOnClickListener    { findNavController().navigateUp() }

        if (hasCameraPermission()) startCamera()
        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(requireContext())
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            try {
                provider.unbindAll()
                provider.bindToLifecycle(
                    viewLifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA,
                    preview, imageCapture
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error iniciando cámara: ${e.message}")
                binding.root.showSnackbar("Error al iniciar cámara")
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun takePhoto() {
        val capture = imageCapture ?: return
        val file = File(
            requireContext().filesDir,
            SimpleDateFormat(FMT, Locale.US).format(System.currentTimeMillis()) + ".jpg"
        )
        binding.btnCapture.isEnabled = false

        capture.takePicture(
            ImageCapture.OutputFileOptions.Builder(file).build(),
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val uri = output.savedUri ?: Uri.fromFile(file)
                    findNavController()
                        .previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KEY_PHOTO_URI, uri.toString())
                    findNavController().navigateUp()
                }
                override fun onError(e: ImageCaptureException) {
                    Log.e(TAG, "Error: ${e.message}")
                    binding.root.showSnackbar("Error al capturar foto")
                    binding.btnCapture.isEnabled = true
                }
            }
        )
    }

    private fun toggleFlash() {
        flashEnabled = !flashEnabled
        imageCapture?.flashMode = if (flashEnabled) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
        binding.btnFlash.alpha = if (flashEnabled) 1.0f else 0.5f
    }

    private fun hasCameraPermission() =
        ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
