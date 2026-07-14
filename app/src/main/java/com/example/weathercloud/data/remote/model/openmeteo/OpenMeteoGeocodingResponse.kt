package com.example.weathercloud.data.remote.model.openmeteo

import com.google.gson.annotations.SerializedName

data class OpenMeteoGeocodingResponse(
    @SerializedName("results") val results: List<GeocodingResult>?
)

data class GeocodingResult(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("country") val country: String,
    @SerializedName("admin1") val admin1: String?
)
