package com.example.weathercloud.util

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object WorkScheduler {

    private const val WEATHER_REFRESH_WORK = "weather_refresh_work"

    fun scheduleWeatherRefresh(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicWork = PeriodicWorkRequestBuilder<WeatherRefreshWorker>(1, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WEATHER_REFRESH_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicWork
        )
    }

    fun cancelWeatherRefresh(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WEATHER_REFRESH_WORK)
    }

    fun runImmediateRefresh(context: Context) {
        val request = OneTimeWorkRequestBuilder<WeatherRefreshWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }
}
