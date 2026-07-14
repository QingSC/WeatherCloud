package com.example.weathercloud.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.weathercloud.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {

    @Query("SELECT * FROM cities")
    fun getAllCities(): Flow<List<CityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: CityEntity)

    @Query("DELETE FROM cities WHERE city_id = :cityId")
    suspend fun deleteCity(cityId: String)

    @Query("UPDATE cities SET is_default = 0")
    suspend fun clearDefault()

    @Query("UPDATE cities SET is_default = 1 WHERE city_id = :cityId")
    suspend fun setDefault(cityId: String)

    @Transaction
    suspend fun setDefaultCity(cityId: String) {
        clearDefault()
        setDefault(cityId)
    }

    @Query("SELECT * FROM cities WHERE is_default = 1 LIMIT 1")
    suspend fun getDefaultCity(): CityEntity?
}
