package com.parkwatch.app.ui.base

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * BaseFragment — Fragment base con utilidades para recolectar StateFlows de forma segura.
 *
 * MVVM: los Fragments son "observadores tontos" (dumb observers).
 * Solo reaccionan al estado; no tienen lógica de negocio.
 *
 * Uso:
 *   collectFlow(viewModel.uiState) { state -> render(state) }
 *
 * Por qué repeatOnLifecycle en lugar de lifecycleScope.launch directamente:
 *   - lifecycleScope.launch: el Flow sigue activo en background (memoria leak)
 *   - repeatOnLifecycle(STARTED): cancela el Flow cuando la vista no es visible
 *     y lo reanuda cuando vuelve. Es el patrón correcto para UI.
 */
abstract class BaseFragment : Fragment() {

    /**
     * Recolecta un Flow de forma segura respetando el ciclo de vida.
     * Se cancela en onStop y se reanuda en onStart automáticamente.
     */
    protected fun <T> collectFlow(flow: Flow<T>, action: suspend (T) -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                flow.collect { action(it) }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupListeners()
    }

    /** Sobrescribir para configurar observadores de StateFlow */
    open fun setupObservers() {}

    /** Sobrescribir para configurar listeners de UI */
    open fun setupListeners() {}
}
