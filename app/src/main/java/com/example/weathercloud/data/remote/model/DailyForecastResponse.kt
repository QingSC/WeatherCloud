package com.example.weathercloud.data.remote.model

import com.google.gson.annotations.SerializedName

data class DailyForecastResponse(
    @SerializedName("code") val code: String,
    @SerializedName("daily") val daily: List<Daily>?
)

data class Daily(
    @SerializedName("fxDate") val fxDate: String,
    @SerializedName("tempMax") val tempMax: String,
    @SerializedName("tempMin") val tempMin: String,
    @SerializedName("textDay") val textDay: String,
    @SerializedName("windDirDay") val windDirDay: String
)
