package com.example.kursovaya_tours.data.remote.dto

data class CreateBookingRequestDto(
    val tourId: String,
    val personsCount: Int,
    val phone: String
)

data class BookingDto(
    val id: String,
    val tourId: String,
    val tourTitle: String,
    val dates: String,
    val personsCount: Int,
    val totalPrice: Int,
    val status: String,
    val createdAt: String
)
