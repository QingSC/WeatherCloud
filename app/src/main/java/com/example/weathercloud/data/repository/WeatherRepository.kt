package com.example.weathercloud.data.repository

import com.example.weathercloud.data.local.dao.CityDao
import com.example.weathercloud.data.local.entity.CityEntity
import com.example.weathercloud.data.remote.AirQualityService
import com.example.weathercloud.data.remote.GeocodingService
import com.example.weathercloud.data.remote.WeatherApiService
import com.example.weathercloud.data.remote.model.*
import com.example.weathercloud.model.Resource
import com.example.weathercloud.util.WeatherCodeMapper
import kotlinx.coroutines.flow.Flow

class WeatherRepository(
    private val weatherApi: WeatherApiService,
    private val geocodingService: GeocodingService,
    private val airQualityService: AirQualityService,
    private val cityDao: CityDao
) {

    val allCities: Flow<List<CityEntity>> = cityDao.getAllCities()

    suspend fun addCity(city: CityEntity) = cityDao.insertCity(city)

    suspend fun removeCity(cityId: String) = cityDao.deleteCity(cityId)

    suspend fun getDefaultCity(): CityEntity? = cityDao.getDefaultCity()

    suspend fun setDefaultCity(cityId: String) = cityDao.setDefaultCity(cityId)

    private val locationCache = mutableMapOf<String, Pair<Double, Double>>()
    private var lastForecastCity: String? = null
    private var lastForecast: com.example.weathercloud.data.remote.model.openmeteo.OpenMeteoForecastResponse? = null

    private suspend fun resolveLocation(city: String): Pair<Double, Double>? {
        locationCache[city]?.let { return it }

        val response = geocodingService.searchCity(city)
        if (response.isSuccessful) {
            val result = response.body()?.results?.firstOrNull()
            if (result != null) {
                val pair = Pair(result.latitude, result.longitude)
                locationCache[city] = pair
                return pair
            }
        }
        return null
    }

    private suspend fun fetchForecast(city: String): com.example.weathercloud.data.remote.model.openmeteo.OpenMeteoForecastResponse? {
        if (lastForecastCity == city && lastForecast != null) {
            return lastForecast
        }
        val location = resolveLocation(city) ?: return null
        val response = weatherApi.getForecast(location.first, location.second)
        if (response.isSuccessful) {
            response.body()?.let {
                lastForecastCity = city
                lastForecast = it
                return it
            }
        }
        return null
    }

    suspend fun getCurrentWeather(city: String): Resource<CurrentWeatherResponse> {
        return try {
            val forecast = fetchForecast(city)
            val current = forecast?.current
            if (current != null) {
                Resource.Success(
                    CurrentWeatherResponse(
                        code = "200",
                        now = Now(
                            temp = current.temperature.toInt().toString(),
                            text = WeatherCodeMapper.toChinese(current.weatherCode),
                            humidity = current.humidity.toString(),
                            windDir = WeatherCodeMapper.toWindDirection(current.windDirection),
                            windScale = WeatherCodeMapper.toWindScale(current.windSpeed)
                        )
                    )
                )
            } else {
                Resource.Error("无法获取天气数据")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }

    suspend fun getHourlyForecast(city: String): Resource<HourlyForecastResponse> {
        return try {
            val forecast = fetchForecast(city)
            val hourly = forecast?.hourly
            if (hourly != null) {
                val now = java.time.LocalDateTime.now()
                val currentDateStr = now.toLocalDate().toString()
                val currentHour = now.hour

                val startIndex = hourly.time.indexOfFirst { timeStr ->
                    val timeDate = timeStr.substring(0, 10)
                    val timeHour = timeStr.substring(11, 13).toInt()
                    timeDate > currentDateStr || (timeDate == currentDateStr && timeHour >= currentHour)
                }

                val effectiveStart = if (startIndex == -1) 0 else startIndex
                val endIndex = minOf(effectiveStart + 24, hourly.time.size)

                val items = (effectiveStart until endIndex).map { index ->
                    Hourly(
                        fxTime = hourly.time[index],
                        temp = hourly.temperature.getOrNull(index)?.toInt()?.toString() ?: "",
                        text = WeatherCodeMapper.toChinese(hourly.weatherCode.getOrNull(index) ?: 0)
                    )
                }
                Resource.Success(HourlyForecastResponse(code = "200", hourly = items))
            } else {
                Resource.Error("无法获取逐小时预报")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }

    suspend fun getDailyForecast(city: String): Resource<DailyForecastResponse> {
        return try {
            val forecast = fetchForecast(city)
            val daily = forecast?.daily
            if (daily != null) {
                val items = daily.time.mapIndexed { index, date ->
                    Daily(
                        fxDate = date,
                        tempMax = daily.tempMax.getOrNull(index)?.toInt()?.toString() ?: "",
                        tempMin = daily.tempMin.getOrNull(index)?.toInt()?.toString() ?: "",
                        textDay = WeatherCodeMapper.toChinese(daily.weatherCode.getOrNull(index) ?: 0),
                        windDirDay = ""
                    )
                }
                Resource.Success(DailyForecastResponse(code = "200", daily = items))
            } else {
                Resource.Error("无法获取7天预报")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }

    suspend fun getLifestyleIndex(city: String): Resource<LifestyleResponse> {
        // Open-Meteo 没有生活指数 API，返回固定建议
        val forecast = lastForecast
        val weatherText = forecast?.current?.let { WeatherCodeMapper.toChinese(it.weatherCode) } ?: "晴"
        val items = listOf(
            LifestyleDaily(type = "1", name = "运动", category = if (weatherText.contains("雨")) "不宜" else "适宜", text = if (weatherText.contains("雨")) "雨天路滑，室内运动吧" else "天气不错，适合户外运动"),
            LifestyleDaily(type = "2", name = "洗车", category = if (weatherText.contains("雨")) "不宜" else "适宜", text = if (weatherText.contains("雨")) "雨天不建议洗车" else "适合洗车"),
            LifestyleDaily(type = "3", name = "穿衣", category = "舒适", text = "根据温度适当增减衣物"),
            LifestyleDaily(type = "4", name = "防晒", category = if (weatherText == "晴") "强" else "弱", text = if (weatherText == "晴") "涂抹防晒霜" else "无需特别防晒"),
            LifestyleDaily(type = "5", name = "旅游", category = if (weatherText.contains("雨") || weatherText.contains("雪")) "一般" else "适宜", text = if (weatherText.contains("雨") || weatherText.contains("雪")) "出行请注意安全" else "适合出游"),
            LifestyleDaily(type = "6", name = "紫外线", category = if (weatherText == "晴") "强" else "弱", text = if (weatherText == "晴") "注意防晒" else "紫外线较弱")
        )
        return Resource.Success(LifestyleResponse(code = "200", daily = items))
    }

    suspend fun getAirQuality(city: String): Resource<AirQualityResponse> {
        return try {
            val location = resolveLocation(city)
            if (location == null) {
                return Resource.Error("无法定位城市")
            }
            val response = airQualityService.getAirQuality(location.first, location.second)
            if (response.isSuccessful) {
                val current = response.body()?.current
                if (current != null) {
                    val aqi = current.europeanAqi ?: current.usAqi ?: 0
                    Resource.Success(
                        AirQualityResponse(
                            aqi = aqi,
                            pm25 = current.pm25 ?: 0.0,
                            pm10 = current.pm10 ?: 0.0,
                            level = aqiToLevel(aqi)
                        )
                    )
                } else {
                    Resource.Error("无法获取空气质量数据")
                }
            } else {
                Resource.Error("AQI 请求失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }

    private fun aqiToLevel(aqi: Int): String {
        return when (aqi) {
            in 0..50 -> "优"
            in 51..100 -> "良"
            in 101..150 -> "轻度污染"
            in 151..200 -> "中度污染"
            in 201..300 -> "重度污染"
            else -> "严重污染"
        }
    }

    suspend fun searchCity(keyword: String): Resource<CitySearchResponse> {
        return try {
            val response = geocodingService.searchCity(keyword)
            if (response.isSuccessful) {
                val results = response.body()?.results
                if (results != null) {
                    val locations = results.map {
                        Location(
                            id = it.id.toString(),
                            name = it.name,
                            adm1 = it.admin1 ?: it.country
                        )
                    }
                    Resource.Success(CitySearchResponse(code = "200", location = locations))
                } else {
                    Resource.Success(CitySearchResponse(code = "200", location = emptyList()))
                }
            } else {
                Resource.Error("Error: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }
}
