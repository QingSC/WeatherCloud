package com.example.weathercloud.util

import android.content.Context
import com.example.weathercloud.data.remote.model.AirQualityResponse
import com.example.weathercloud.data.remote.model.CurrentWeatherResponse
import com.example.weathercloud.data.remote.model.DailyForecastResponse
import com.example.weathercloud.data.remote.model.HourlyForecastResponse
import com.example.weathercloud.data.remote.model.LifestyleResponse
import com.google.gson.Gson

object WeatherCacheHelper {

    private const val PREFS_NAME = "weather_cache"
    private val gson = Gson()

    fun saveCurrentWeather(context: Context, city: String, data: CurrentWeatherResponse) {
        putJson(context, city, "current", data)
    }

    fun loadCurrentWeather(context: Context, city: String): CurrentWeatherResponse? {
        return getJson(context, city, "current", CurrentWeatherResponse::class.java)
    }

    fun saveHourlyForecast(context: Context, city: String, data: HourlyForecastResponse) {
        putJson(context, city, "hourly", data)
    }

    fun loadHourlyForecast(context: Context, city: String): HourlyForecastResponse? {
        return getJson(context, city, "hourly", HourlyForecastResponse::class.java)
    }

    fun saveDailyForecast(context: Context, city: String, data: DailyForecastResponse) {
        putJson(context, city, "daily", data)
    }

    fun loadDailyForecast(context: Context, city: String): DailyForecastResponse? {
        return getJson(context, city, "daily", DailyForecastResponse::class.java)
    }

    fun saveLifestyle(context: Context, city: String, data: LifestyleResponse) {
        putJson(context, city, "lifestyle", data)
    }

    fun loadLifestyle(context: Context, city: String): LifestyleResponse? {
        return getJson(context, city, "lifestyle", LifestyleResponse::class.java)
    }

    fun saveAirQuality(context: Context, city: String, data: AirQualityResponse) {
        putJson(context, city, "aqi", data)
    }

    fun loadAirQuality(context: Context, city: String): AirQualityResponse? {
        return getJson(context, city, "aqi", AirQualityResponse::class.java)
    }

    private fun putJson(context: Context, city: String, suffix: String, data: Any) {
        val json = gson.toJson(data)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("${city}_$suffix", json)
            .apply()
    }

    private fun <T> getJson(context: Context, city: String, suffix: String, clazz: Class<T>): T? {
        val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("${city}_$suffix", null) ?: return null
        return try {
            gson.fromJson(json, clazz)
        } catch (e: Exception) {
            null
        }
    }
}
