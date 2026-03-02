package com.example.kursovaya_tours.server.model

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val message: String
)

@Serializable
data class LoginRequest(
    val login: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

@Serializable
data class UserResponse(
    val id: String,
    val name: String,
    val email: String,
    val phone: String?
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserResponse
)

@Serializable
data class TourResponse(
    val id: String,
    val title: String,
    val country: String,
    val city: String,
    val startDate: String,
    val endDate: String,
    val price: Int,
    val description: String,
    val hotel: String?,
    val imageUrl: String?
)

@Serializable
data class CreateBookingRequest(
    val tourId: String,
    val personsCount: Int,
    val phone: String
)

@Serializable
data class BookingResponse(
    val id: String,
    val tourId: String,
    val tourTitle: String,
    val dates: String,
    val personsCount: Int,
    val totalPrice: Int,
    val status: String,
    val createdAt: String
)
