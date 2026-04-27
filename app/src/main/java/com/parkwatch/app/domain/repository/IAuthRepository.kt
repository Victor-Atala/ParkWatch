package com.parkwatch.app.domain.repository

import com.parkwatch.app.domain.model.User

/**
 * IAuthRepository — Contrato de autenticación en la capa de dominio.
 */
interface IAuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(name: String, email: String, password: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun isLoggedIn(): Boolean
    suspend fun getUserInfo(): User?
    suspend fun updateFcmToken(token: String): Result<Unit>
}
