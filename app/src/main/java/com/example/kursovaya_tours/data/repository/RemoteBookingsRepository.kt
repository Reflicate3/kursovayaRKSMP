package com.example.kursovaya_tours.data.repository

import com.example.kursovaya_tours.data.datastore.AppPreferencesDataStore
import com.example.kursovaya_tours.data.remote.ApiService
import com.example.kursovaya_tours.data.remote.dto.CreateBookingRequestDto
import com.example.kursovaya_tours.data.remote.mapper.toDomain
import com.example.kursovaya_tours.domain.model.Booking
import com.example.kursovaya_tours.domain.model.Tour
import com.example.kursovaya_tours.domain.repository.BookingsRepository
import retrofit2.HttpException

class RemoteBookingsRepository(
    private val apiService: ApiService,
    private val preferencesDataStore: AppPreferencesDataStore
) : BookingsRepository {
    override suspend fun createBooking(tour: Tour, personsCount: Int, phone: String): Booking {
        return runCatching {
            apiService.createBooking(
                authorization = requireAuthorizationHeader(),
                request = CreateBookingRequestDto(
                    tourId = tour.id,
                    personsCount = personsCount,
                    phone = phone
                )
            ).toDomain()
        }.getOrElse { throwable ->
            throw mapRemoteError(throwable)
        }
    }

    override suspend fun getMyBookings(): List<Booking> {
        return runCatching {
            apiService.getMyBookings(
                authorization = requireAuthorizationHeader()
            ).map { dto -> dto.toDomain() }
        }.getOrElse { throwable ->
            throw mapRemoteError(throwable)
        }
    }

    override suspend fun cancelBooking(bookingId: String) {
        runCatching {
            apiService.cancelBooking(
                authorization = requireAuthorizationHeader(),
                bookingId = bookingId
            )
        }.getOrElse { throwable ->
            throw mapRemoteError(throwable)
        }
    }

    private suspend fun requireAuthorizationHeader(): String {
        val token = preferencesDataStore.getToken()
            ?: throw IllegalStateException("Требуется авторизация.")
        return "Bearer $token"
    }

    private suspend fun mapRemoteError(throwable: Throwable): Throwable {
        if (throwable is HttpException && throwable.code() == 401) {
            preferencesDataStore.clearAuthSession()
            return IllegalStateException("Сессия истекла. Войдите снова.")
        }
        return throwable
    }
}
