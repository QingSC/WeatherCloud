package com.example.weathercloud

import android.app.Application
import com.example.weathercloud.data.local.AppDatabase
import com.example.weathercloud.data.remote.AirQualityService
import com.example.weathercloud.data.remote.GeocodingService
import com.example.weathercloud.data.remote.NetworkManager
import com.example.weathercloud.data.remote.WeatherApiService
import com.example.weathercloud.data.repository.WeatherRepository
import com.example.weathercloud.util.SettingsHelper
import com.example.weathercloud.util.WeatherNotificationHelper
import com.example.weathercloud.util.WorkScheduler

class WeatherApp : Application() {

    lateinit var database: AppDatabase
        private set

    val repository: WeatherRepository by lazy {
        val api = NetworkManager.retrofit.create(WeatherApiService::class.java)
        val geo = NetworkManager.geocodingRetrofit.create(GeocodingService::class.java)
        val air = NetworkManager.airQualityRetrofit.create(AirQualityService::class.java)
        WeatherRepository(api, geo, air, database.cityDao())
    }

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
        WeatherNotificationHelper.createChannel(this)
        if (SettingsHelper.isNotificationEnabled(this)) {
            WorkScheduler.scheduleWeatherRefresh(this)
        }
    }
}
