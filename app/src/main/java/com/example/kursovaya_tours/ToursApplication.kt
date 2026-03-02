package com.example.kursovaya_tours

import android.app.Application
import com.example.kursovaya_tours.di.AppContainer
import com.example.kursovaya_tours.di.DefaultAppContainer

class ToursApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
