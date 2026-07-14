package com.example.weathercloud.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathercloud.data.local.entity.CityEntity
import com.example.weathercloud.data.remote.model.AirQualityResponse
import com.example.weathercloud.data.remote.model.CurrentWeatherResponse
import com.example.weathercloud.data.remote.model.DailyForecastResponse
import com.example.weathercloud.data.remote.model.HourlyForecastResponse
import com.example.weathercloud.data.remote.model.LifestyleResponse
import com.example.weathercloud.data.repository.WeatherRepository
import com.example.weathercloud.model.Resource
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _currentWeather = MutableLiveData<Resource<CurrentWeatherResponse>>()
    val currentWeather: LiveData<Resource<CurrentWeatherResponse>> = _currentWeather

    private val _hourlyForecast = MutableLiveData<Resource<HourlyForecastResponse>>()
    val hourlyForecast: LiveData<Resource<HourlyForecastResponse>> = _hourlyForecast

    private val _dailyForecast = MutableLiveData<Resource<DailyForecastResponse>>()
    val dailyForecast: LiveData<Resource<DailyForecastResponse>> = _dailyForecast

    private val _lifestyleIndex = MutableLiveData<Resource<LifestyleResponse>>()
    val lifestyleIndex: LiveData<Resource<LifestyleResponse>> = _lifestyleIndex

    private val _airQuality = MutableLiveData<Resource<AirQualityResponse>>()
    val airQuality: LiveData<Resource<AirQualityResponse>> = _airQuality

    private val _isRefreshing = MutableLiveData<Boolean>()
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    val allCities = repository.allCities

    fun loadWeather(city: String) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _currentWeather.value = Resource.Loading()
            _hourlyForecast.value = Resource.Loading()
            _dailyForecast.value = Resource.Loading()
            _lifestyleIndex.value = Resource.Loading()
            _airQuality.value = Resource.Loading()

            val currentDeferred = async { repository.getCurrentWeather(city) }
            val hourlyDeferred = async { repository.getHourlyForecast(city) }
            val dailyDeferred = async { repository.getDailyForecast(city) }
            val airQualityDeferred = async { repository.getAirQuality(city) }

            _currentWeather.value = currentDeferred.await()
            _hourlyForecast.value = hourlyDeferred.await()
            _dailyForecast.value = dailyDeferred.await()
            _lifestyleIndex.value = repository.getLifestyleIndex(city)
            _airQuality.value = airQualityDeferred.await()

            _isRefreshing.value = false
        }
    }

    fun refresh(city: String) {
        loadWeather(city)
    }

    suspend fun getDefaultCity(): CityEntity? = repository.getDefaultCity()

    suspend fun addCity(city: CityEntity) = repository.addCity(city)
}
