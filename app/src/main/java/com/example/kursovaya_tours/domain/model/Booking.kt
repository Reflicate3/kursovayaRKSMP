package com.example.kursovaya_tours.domain.model

enum class BookingStatus {
    CREATED,
    CONFIRMED,
    CANCELED
}

data class Booking(
    val id: String,
    val tourId: String,
    val tourTitle: String,
    val dates: String,
    val personsCount: Int,
    val totalPrice: Int,
    val status: BookingStatus,
    val createdAt: String
)
