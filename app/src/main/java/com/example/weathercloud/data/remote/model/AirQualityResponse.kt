package com.example.weathercloud.data.remote.model

import com.google.gson.annotations.SerializedName

data class AirQualityResponse(
    @SerializedName("aqi") val aqi: Int,
    @SerializedName("pm25") val pm25: Double,
    @SerializedName("pm10") val pm10: Double,
    @SerializedName("level") val level: String
)
