package com.example.weathercloud.ui.citymanage

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathercloud.data.local.entity.CityEntity
import com.example.weathercloud.data.repository.WeatherRepository
import kotlinx.coroutines.launch

class CityManageViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _allCities = MutableLiveData<List<CityEntity>>()
    val allCities: LiveData<List<CityEntity>> = _allCities

    init {
        viewModelScope.launch {
            repository.allCities.collect { cities ->
                _allCities.postValue(cities)
            }
        }
    }

    fun deleteCity(cityId: String) {
        viewModelScope.launch {
            repository.removeCity(cityId)
        }
    }

    fun setDefaultCity(cityId: String) {
        viewModelScope.launch {
            repository.setDefaultCity(cityId)
        }
    }

    fun addCity(city: CityEntity) {
        viewModelScope.launch {
            repository.addCity(city)
        }
    }
}
