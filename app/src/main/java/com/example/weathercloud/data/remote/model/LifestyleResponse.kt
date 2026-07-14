package com.example.weathercloud.data.remote.model

import com.google.gson.annotations.SerializedName

data class LifestyleResponse(
    @SerializedName("code") val code: String,
    @SerializedName("daily") val daily: List<LifestyleDaily>?
)

data class LifestyleDaily(
    @SerializedName("type") val type: String,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String,
    @SerializedName("text") val text: String
)
