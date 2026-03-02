package com.example.kursovaya_tours.data.remote.dto

data class LoginRequestDto(
    val login: String,
    val password: String
)

data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val phone: String?
)

data class AuthResponseDto(
    val token: String,
    val user: UserDto
)
