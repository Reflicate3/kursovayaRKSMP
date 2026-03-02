package com.example.kursovaya_tours.data.remote.dto

data class TourDto(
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
