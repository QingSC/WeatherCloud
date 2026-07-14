package com.example.weathercloud.data.remote.model.openmeteo

import com.google.gson.annotations.SerializedName

data class OpenMeteoAirQualityResponse(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("current") val current: AirQualityCurrent?
)

data class AirQualityCurrent(
    @SerializedName("european_aqi") val europeanAqi: Int?,
    @SerializedName("us_aqi") val usAqi: Int?,
    @SerializedName("pm10") val pm10: Double?,
    @SerializedName("pm2_5") val pm25: Double?
)
