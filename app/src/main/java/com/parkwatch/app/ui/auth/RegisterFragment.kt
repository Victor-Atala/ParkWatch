package com.parkwatch.app.ui.auth

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.parkwatch.app.R
import com.parkwatch.app.databinding.FragmentRegisterBinding
import com.parkwatch.app.ui.base.BaseFragment
import com.parkwatch.app.utils.gone
import com.parkwatch.app.utils.showSnackbar
import com.parkwatch.app.utils.visible
import com.parkwatch.app.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisterFragment : BaseFragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: android.os.Bundle?
    ) = FragmentRegisterBinding.inflate(inflater, container, false)
        .also { _binding = it }.root

    override fun setupObservers() {
        collectFlow(viewModel.uiState) { state ->
            when (state) {
                is AuthViewModel.AuthUiState.Loading -> {
                    binding.progressBar.visible()
                    binding.btnRegister.isEnabled = false
                }
                is AuthViewModel.AuthUiState.Success -> {
                    binding.progressBar.gone()
                    findNavController().navigate(R.id.action_register_to_map)
                    viewModel.resetState()
                }
                is AuthViewModel.AuthUiState.Error -> {
                    binding.progressBar.gone()
                    binding.btnRegister.isEnabled = true
                    binding.root.showSnackbar(state.message)
                    viewModel.resetState()
                }
                else -> {
                    binding.progressBar.gone()
                    binding.btnRegister.isEnabled = true
                }
            }
        }
    }

    override fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val name     = binding.etName.text.toString()
            val email    = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            val confirm  = binding.etConfirmPassword.text.toString()
            if (password != confirm) {
                binding.root.showSnackbar("Las contraseñas no coinciden")
                return@setOnClickListener
            }
            // Resto de validaciones en RegisterUseCase
            viewModel.register(name, email, password)
        }
        binding.tvLogin.setOnClickListener { findNavController().navigateUp() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
