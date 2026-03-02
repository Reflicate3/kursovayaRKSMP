package com.example.kursovaya_tours.data.repository

import com.example.kursovaya_tours.data.remote.ApiService
import com.example.kursovaya_tours.data.remote.mapper.toDomain
import com.example.kursovaya_tours.domain.model.Tour
import com.example.kursovaya_tours.domain.repository.ToursRepository

class RemoteToursRepository(
    private val apiService: ApiService
) : ToursRepository {
    override suspend fun getTours(query: String): List<Tour> {
        return apiService.getTours(query = query.ifBlank { null })
            .map { dto -> dto.toDomain() }
    }

    override suspend fun getTour(id: String): Tour {
        return apiService.getTour(id = id).toDomain()
    }
}
