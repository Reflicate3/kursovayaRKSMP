package com.example.kursovaya_tours.domain.repository

import com.example.kursovaya_tours.domain.model.AuthSession

interface AuthRepository {
    suspend fun login(emailOrPhone: String, password: String): AuthSession
    suspend fun register(name: String, email: String, password: String)
    suspend fun logout()
}
