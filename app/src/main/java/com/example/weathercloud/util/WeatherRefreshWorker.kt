package com.example.weathercloud.util

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.weathercloud.WeatherApp
import com.example.weathercloud.model.Resource
import com.example.weathercloud.ui.widget.WeatherWidgetHelper

class WeatherRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as WeatherApp
        val repository = app.repository

        return try {
            val defaultCity = repository.getDefaultCity()
            val city = defaultCity?.cityName ?: "北京"

            val current = repository.getCurrentWeather(city)
            val hourly = repository.getHourlyForecast(city)
            val daily = repository.getDailyForecast(city)
            val lifestyle = repository.getLifestyleIndex(city)
            val airQuality = repository.getAirQuality(city)

            // 保存缓存
            if (current is Resource.Success) {
                current.data?.let {
                    WeatherCacheHelper.saveCurrentWeather(applicationContext, city, it)
                    val now = it.now
                    if (now != null) {
                        val temp = TempFormatter.format(applicationContext, now.temp)
                        // 更新通知
                        WeatherNotificationHelper.updateWeatherNotification(
                            applicationContext, city, temp, now.text
                        )
                        // 更新Widget
                        WeatherWidgetHelper(applicationContext).saveWeather(city, temp, now.text)
                        WeatherWidgetHelper.updateWidgets(applicationContext)
                    }
                }
            }
            if (hourly is Resource.Success) {
                hourly.data?.let { WeatherCacheHelper.saveHourlyForecast(applicationContext, city, it) }
            }
            if (daily is Resource.Success) {
                daily.data?.let { WeatherCacheHelper.saveDailyForecast(applicationContext, city, it) }
            }
            if (lifestyle is Resource.Success) {
                lifestyle.data?.let { WeatherCacheHelper.saveLifestyle(applicationContext, city, it) }
            }
            if (airQuality is Resource.Success) {
                airQuality.data?.let { WeatherCacheHelper.saveAirQuality(applicationContext, city, it) }
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
