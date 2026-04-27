package com.parkwatch.app.data.repository

import android.content.Context
import com.parkwatch.app.domain.model.User
import com.parkwatch.app.domain.repository.IAuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AuthRepositoryImpl — Implementación de IAuthRepository.
 *
 * Usa SharedPreferences para persistir el token de sesión.
 * Reemplazar las llamadas de API con tu cliente Retrofit cuando
 * tengas el endpoint de autenticación listo.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : IAuthRepository {

    private val prefs by lazy {
        context.getSharedPreferences("parkwatch_prefs", Context.MODE_PRIVATE)
    }

    // ── Persistencia de sesión ────────────────────────────────────────────

    private fun saveSession(user: User) {
        prefs.edit()
            .putString("user_id",    user.id)
            .putString("user_name",  user.name)
            .putString("user_email", user.email)
            .putString("auth_token", user.token)
            .apply()
    }

    private fun clearSession() {
        prefs.edit().clear().apply()
    }

    private fun loadUser(): User? {
        val id    = prefs.getString("user_id",    null) ?: return null
        val name  = prefs.getString("user_name",  "") ?: ""
        val email = prefs.getString("user_email", "") ?: ""
        val token = prefs.getString("auth_token", null)
        return User(id = id, name = name, email = email, token = token)
    }

    // ── IAuthRepository ───────────────────────────────────────────────────

    override suspend fun login(email: String, password: String): Result<User> = runCatching {
        // TODO: reemplazar con llamada real a tu API de autenticación
        // val response = authApiService.login(LoginRequest(email, password))
        // val user = User(id = response.userId, name = response.name, email = email, token = response.token)
        val user = User(
            id    = "demo_user_id",
            name  = email.substringBefore("@"),
            email = email,
            token = "demo_token_${System.currentTimeMillis()}"
        )
        saveSession(user)
        user
    }

    override suspend fun register(name: String, email: String, password: String): Result<User> = runCatching {
        // TODO: reemplazar con llamada real a tu API de registro
        val user = User(
            id    = "new_user_${System.currentTimeMillis()}",
            name  = name,
            email = email,
            token = "demo_token_${System.currentTimeMillis()}"
        )
        saveSession(user)
        user
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        clearSession()
    }

    override suspend fun isLoggedIn(): Boolean =
        prefs.getString("auth_token", null) != null

    override suspend fun getUserInfo(): User? = loadUser()

    override suspend fun updateFcmToken(token: String): Result<Unit> = runCatching {
        prefs.edit().putString("fcm_token", token).apply()
    }
}
