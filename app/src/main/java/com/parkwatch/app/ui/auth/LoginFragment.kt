package com.parkwatch.app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.parkwatch.app.R
import com.parkwatch.app.databinding.FragmentLoginBinding
import com.parkwatch.app.ui.base.BaseFragment
import com.parkwatch.app.utils.gone
import com.parkwatch.app.utils.showSnackbar
import com.parkwatch.app.utils.visible
import com.parkwatch.app.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * LoginFragment — Refactorizado con Clean Architecture + MVVM.
 *
 * Cambios clave:
 * 1. Hereda de BaseFragment → usa collectFlow() que respeta el ciclo de vida
 *    correctamente (repeatOnLifecycle). La versión original usaba
 *    lifecycleScope.launch sin repeatOnLifecycle, causando posibles leaks.
 *
 * 2. El Fragment SOLO reacciona a AuthUiState; no tiene lógica de negocio.
 *    La validación de email vacío/inválido está en LoginUseCase, no aquí.
 *
 * 3. setupObservers() y setupListeners() están separados para mayor claridad.
 */
@AndroidEntryPoint
class LoginFragment : BaseFragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    // viewModels() crea el ViewModel con scope del Fragment
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    // ── BaseFragment: observadores ─────────────────────────────────────

    override fun setupObservers() {
        // collectFlow usa repeatOnLifecycle(STARTED) — patrón correcto
        collectFlow(viewModel.uiState) { state ->
            when (state) {
                is AuthViewModel.AuthUiState.Loading -> {
                    binding.progressBar.visible()
                    binding.btnLogin.isEnabled = false
                }
                is AuthViewModel.AuthUiState.Success -> {
                    binding.progressBar.gone()
                    findNavController().navigate(R.id.action_login_to_map)
                    viewModel.resetState()
                }
                is AuthViewModel.AuthUiState.Error -> {
                    binding.progressBar.gone()
                    binding.btnLogin.isEnabled = true
                    binding.root.showSnackbar(state.message)
                    viewModel.resetState()
                }
                else -> {
                    binding.progressBar.gone()
                    binding.btnLogin.isEnabled = true
                }
            }
        }
    }

    // ── BaseFragment: listeners ────────────────────────────────────────

    override fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email    = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            // La validación de formato ocurre en LoginUseCase
            viewModel.login(email, password)
        }

        binding.tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
