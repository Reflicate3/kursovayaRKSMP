package com.example.kursovaya_tours.di

import android.content.Context
import com.example.kursovaya_tours.data.datastore.AppPreferencesDataStore
import com.example.kursovaya_tours.data.remote.RemoteConfig
import com.example.kursovaya_tours.data.remote.RetrofitClient
import com.example.kursovaya_tours.data.repository.RemoteAuthRepository
import com.example.kursovaya_tours.data.repository.RemoteBookingsRepository
import com.example.kursovaya_tours.data.repository.RemoteToursRepository
import com.example.kursovaya_tours.domain.repository.AuthRepository
import com.example.kursovaya_tours.domain.repository.BookingsRepository
import com.example.kursovaya_tours.domain.repository.ToursRepository

interface AppContainer {
    val authRepository: AuthRepository
    val toursRepository: ToursRepository
    val bookingsRepository: BookingsRepository
    val preferencesDataStore: AppPreferencesDataStore
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val preferencesDataStore: AppPreferencesDataStore = AppPreferencesDataStore(context)

    private val apiService by lazy {
        RetrofitClient.create(baseUrl = RemoteConfig.BASE_URL)
    }

    override val authRepository: AuthRepository = RemoteAuthRepository(apiService = apiService)

    override val toursRepository: ToursRepository = RemoteToursRepository(apiService = apiService)

    override val bookingsRepository: BookingsRepository = RemoteBookingsRepository(
        apiService = apiService,
        preferencesDataStore = preferencesDataStore
    )
}
