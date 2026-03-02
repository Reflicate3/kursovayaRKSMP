package com.example.kursovaya_tours.domain.model

data class AuthSession(
    val token: String,
    val user: User
)
