package com.example.kursovaya_tours.data.remote.mapper

import com.example.kursovaya_tours.data.remote.dto.BookingDto
import com.example.kursovaya_tours.data.remote.dto.TourDto
import com.example.kursovaya_tours.data.remote.dto.UserDto
import com.example.kursovaya_tours.domain.model.Booking
import com.example.kursovaya_tours.domain.model.BookingStatus
import com.example.kursovaya_tours.domain.model.Tour
import com.example.kursovaya_tours.domain.model.User

fun TourDto.toDomain(): Tour = Tour(
    id = id,
    title = title,
    country = country,
    city = city,
    startDate = startDate,
    endDate = endDate,
    price = price,
    description = description,
    hotel = hotel,
    imageUrl = imageUrl
)

fun BookingDto.toDomain(): Booking = Booking(
    id = id,
    tourId = tourId,
    tourTitle = tourTitle,
    dates = dates,
    personsCount = personsCount,
    totalPrice = totalPrice,
    status = when (status.uppercase()) {
        "CONFIRMED" -> BookingStatus.CONFIRMED
        "CANCELED" -> BookingStatus.CANCELED
        else -> BookingStatus.CREATED
    },
    createdAt = createdAt
)

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    phone = phone
)
