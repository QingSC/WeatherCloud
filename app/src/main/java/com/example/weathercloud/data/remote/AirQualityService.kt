package com.example.weathercloud.data.remote

import com.example.weathercloud.data.remote.model.openmeteo.OpenMeteoAirQualityResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AirQualityService {

    @GET("air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "european_aqi,us_aqi,pm10,pm2_5",
        @Query("timezone") timezone: String = "auto"
    ): Response<OpenMeteoAirQualityResponse>
}
