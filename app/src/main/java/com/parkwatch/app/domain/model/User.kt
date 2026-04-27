package com.parkwatch.app.domain.model

/**
 * User — Entidad de dominio para autenticación.
 * Sin dependencias de Android o frameworks externos.
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val token: String?
)
