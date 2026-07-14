package com.example.weathercloud.data.remote

import com.example.weathercloud.data.remote.model.openmeteo.OpenMeteoForecastResponse
import com.example.weathercloud.data.remote.model.openmeteo.OpenMeteoGeocodingResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,wind_direction_10m",
        @Query("hourly") hourly: String = "temperature_2m,weather_code",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7
    ): Response<OpenMeteoForecastResponse>
}

interface GeocodingService {

    @GET("search")
    suspend fun searchCity(
        @Query("name") keyword: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "zh"
    ): Response<OpenMeteoGeocodingResponse>
}
