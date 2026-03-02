package com.example.kursovaya_tours.domain.repository

import com.example.kursovaya_tours.domain.model.Tour

interface ToursRepository {
    suspend fun getTours(query: String): List<Tour>
    suspend fun getTour(id: String): Tour
}
