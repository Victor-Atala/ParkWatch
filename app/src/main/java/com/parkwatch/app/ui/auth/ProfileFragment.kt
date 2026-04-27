package com.parkwatch.app.ui.auth

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.parkwatch.app.R
import com.parkwatch.app.databinding.FragmentProfileBinding
import com.parkwatch.app.ui.base.BaseFragment
import com.parkwatch.app.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : BaseFragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: android.os.Bundle?
    ) = FragmentProfileBinding.inflate(inflater, container, false)
        .also { _binding = it }.root

    override fun setupObservers() {
        // Muestra info del usuario
        collectFlow(viewModel.currentUser) { user ->
            binding.tvUserName.text  = user?.name  ?: "—"
            binding.tvUserEmail.text = user?.email ?: "—"
        }

        // Detecta logout
        collectFlow(viewModel.uiState) { state ->
            if (state is AuthViewModel.AuthUiState.Success && state.message == "Sesión cerrada") {
                findNavController().navigate(R.id.action_profile_to_welcome)
                viewModel.resetState()
            }
        }
    }

    override fun setupListeners() {
        // Carga info al entrar a la pantalla
        viewModel.loadUserInfo()

        binding.btnLogout.setOnClickListener { viewModel.logout() }
        binding.btnBack.setOnClickListener   { findNavController().navigateUp() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
