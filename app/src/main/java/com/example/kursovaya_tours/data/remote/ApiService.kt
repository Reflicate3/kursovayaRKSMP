package com.example.kursovaya_tours.data.remote

import com.example.kursovaya_tours.data.remote.dto.AuthResponseDto
import com.example.kursovaya_tours.data.remote.dto.BookingDto
import com.example.kursovaya_tours.data.remote.dto.CreateBookingRequestDto
import com.example.kursovaya_tours.data.remote.dto.LoginRequestDto
import com.example.kursovaya_tours.data.remote.dto.RegisterRequestDto
import com.example.kursovaya_tours.data.remote.dto.TourDto
import retrofit2.http.DELETE
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @GET("tours")
    suspend fun getTours(@Query("query") query: String?): List<TourDto>

    @GET("tours/{id}")
    suspend fun getTour(@Path("id") id: String): TourDto

    @POST("bookings")
    suspend fun createBooking(
        @Header("Authorization") authorization: String,
        @Body request: CreateBookingRequestDto
    ): BookingDto

    @GET("bookings/my")
    suspend fun getMyBookings(
        @Header("Authorization") authorization: String
    ): List<BookingDto>

    @DELETE("bookings/{id}")
    suspend fun cancelBooking(
        @Header("Authorization") authorization: String,
        @Path("id") bookingId: String
    )
}
