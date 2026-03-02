package com.example.kursovaya_tours.data.repository

import com.example.kursovaya_tours.data.remote.ApiService
import com.example.kursovaya_tours.data.remote.dto.LoginRequestDto
import com.example.kursovaya_tours.data.remote.dto.RegisterRequestDto
import com.example.kursovaya_tours.data.remote.mapper.toDomain
import com.example.kursovaya_tours.domain.model.AuthSession
import com.example.kursovaya_tours.domain.repository.AuthRepository

class RemoteAuthRepository(
    private val apiService: ApiService
) : AuthRepository {
    override suspend fun login(emailOrPhone: String, password: String): AuthSession {
        val response = apiService.login(
            request = LoginRequestDto(
                login = emailOrPhone,
                password = password
            )
        )
        return AuthSession(
            token = response.token,
            user = response.user.toDomain()
        )
    }

    override suspend fun register(name: String, email: String, password: String) {
        apiService.register(
            request = RegisterRequestDto(
                name = name,
                email = email,
                password = password
            )
        )
    }

    override suspend fun logout() = Unit
}
