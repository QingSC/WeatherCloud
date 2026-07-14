package com.example.weathercloud.data.remote.model

import com.google.gson.annotations.SerializedName

data class CitySearchResponse(
    @SerializedName("code") val code: String,
    @SerializedName("location") val location: List<Location>?
)

data class Location(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("adm1") val adm1: String
)
