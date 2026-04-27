package com.parkwatch.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.parkwatch.app.domain.model.User
import com.parkwatch.app.domain.usecase.*
import com.parkwatch.app.websocket.WebSocketManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * AuthViewModel — MVVM con Clean Architecture.
 *
 * Solo depende de UseCases, no del Repository.
 * Expone StateFlows inmutables; la UI nunca modifica el estado directamente.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val checkLoginStatus: CheckLoginStatusUseCase,
    private val getUserInfo: GetUserInfoUseCase,
    private val webSocketManager: WebSocketManager
) : ViewModel() {

    // ── UiState ───────────────────────────────────────────────────────────

    sealed class AuthUiState {
        object Idle    : AuthUiState()
        object Loading : AuthUiState()
        data class Success(val message: String = "") : AuthUiState()
        data class Error(val message: String)        : AuthUiState()
    }

    // ── StateFlows ────────────────────────────────────────────────────────

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // ── Inicialización ────────────────────────────────────────────────────

    init {
        viewModelScope.launch {
            _isLoggedIn.value = checkLoginStatus()
        }
    }

    // ── Operaciones ───────────────────────────────────────────────────────

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            loginUseCase(email, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _isLoggedIn.value  = true
                    webSocketManager.connect()
                    _uiState.value = AuthUiState.Success("¡Bienvenido, ${user.name}!")
                }
                .onFailure {
                    _uiState.value = AuthUiState.Error(it.message ?: "Error al iniciar sesión")
                }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            registerUseCase(name, email, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _isLoggedIn.value  = true
                    webSocketManager.connect()
                    _uiState.value = AuthUiState.Success("¡Cuenta creada!")
                }
                .onFailure {
                    _uiState.value = AuthUiState.Error(it.message ?: "Error al registrar")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            webSocketManager.disconnect()
            logoutUseCase()
                .onSuccess {
                    _currentUser.value = null
                    _isLoggedIn.value  = false
                    _uiState.value = AuthUiState.Success("Sesión cerrada")
                }
                .onFailure {
                    _uiState.value = AuthUiState.Error(it.message ?: "Error al cerrar sesión")
                }
        }
    }

    fun loadUserInfo() {
        viewModelScope.launch {
            _currentUser.value = getUserInfo()
        }
    }

    fun resetState() { _uiState.value = AuthUiState.Idle }
}
