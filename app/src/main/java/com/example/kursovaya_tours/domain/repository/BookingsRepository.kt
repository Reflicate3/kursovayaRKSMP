package com.example.kursovaya_tours.domain.repository

import com.example.kursovaya_tours.domain.model.Booking
import com.example.kursovaya_tours.domain.model.Tour

interface BookingsRepository {
    suspend fun createBooking(tour: Tour, personsCount: Int, phone: String): Booking
    suspend fun getMyBookings(): List<Booking>
    suspend fun cancelBooking(bookingId: String)
}
