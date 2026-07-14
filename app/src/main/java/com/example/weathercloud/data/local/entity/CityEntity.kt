package com.example.weathercloud.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "city_id") val cityId: String,
    @ColumnInfo(name = "city_name") val cityName: String,
    @ColumnInfo(name = "province") val province: String = "",
    @ColumnInfo(name = "is_default") val isDefault: Int = 0
)
