package com.parkwatch.app.domain.usecase

import com.parkwatch.app.domain.model.User
import com.parkwatch.app.domain.repository.IAuthRepository
import javax.inject.Inject

/**
 * Use Cases de Autenticación.
 * Cada clase tiene una única responsabilidad.
 */

class LoginUseCase @Inject constructor(
    private val repository: IAuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        if (email.isBlank()) return Result.failure(IllegalArgumentException("El correo es obligatorio"))
        if (password.isBlank()) return Result.failure(IllegalArgumentException("La contraseña es obligatoria"))
        if (!email.contains("@") || !email.contains(".")) {
            return Result.failure(IllegalArgumentException("El correo no es válido"))
        }
        return repository.login(email.trim(), password)
    }
}

class RegisterUseCase @Inject constructor(
    private val repository: IAuthRepository
) {
    suspend operator fun invoke(name: String, email: String, password: String): Result<User> {
        if (name.isBlank()) return Result.failure(IllegalArgumentException("El nombre es obligatorio"))
        if (email.isBlank()) return Result.failure(IllegalArgumentException("El correo es obligatorio"))
        if (password.length < 6) return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres"))
        return repository.register(name.trim(), email.trim(), password)
    }
}

class LogoutUseCase @Inject constructor(
    private val repository: IAuthRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.logout()
}

class CheckLoginStatusUseCase @Inject constructor(
    private val repository: IAuthRepository
) {
    suspend operator fun invoke(): Boolean = repository.isLoggedIn()
}

class GetUserInfoUseCase @Inject constructor(
    private val repository: IAuthRepository
) {
    suspend operator fun invoke(): User? = repository.getUserInfo()
}
