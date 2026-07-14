package com.example.weathercloud.data.remote.model

import com.google.gson.annotations.SerializedName

data class CurrentWeatherResponse(
    @SerializedName("code") val code: String,
    @SerializedName("now") val now: Now?
)

data class Now(
    @SerializedName("temp") val temp: String,
    @SerializedName("text") val text: String,
    @SerializedName("humidity") val humidity: String,
    @SerializedName("windDir") val windDir: String,
    @SerializedName("windScale") val windScale: String
)
