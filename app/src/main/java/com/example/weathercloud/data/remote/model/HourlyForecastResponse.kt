package com.example.weathercloud.data.remote.model

import com.google.gson.annotations.SerializedName

data class HourlyForecastResponse(
    @SerializedName("code") val code: String,
    @SerializedName("hourly") val hourly: List<Hourly>?
)

data class Hourly(
    @SerializedName("fxTime") val fxTime: String,
    @SerializedName("temp") val temp: String,
    @SerializedName("text") val text: String
)
