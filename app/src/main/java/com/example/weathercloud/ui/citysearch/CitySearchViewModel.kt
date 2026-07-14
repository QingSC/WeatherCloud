package com.example.weathercloud.ui.citysearch

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathercloud.data.local.entity.CityEntity
import com.example.weathercloud.data.remote.model.CitySearchResponse
import com.example.weathercloud.data.repository.WeatherRepository
import com.example.weathercloud.model.Resource
import com.example.weathercloud.util.CitySearchItem
import com.example.weathercloud.util.ChinaCitiesData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class AddCityResult {
    data object Success : AddCityResult()
    data object Duplicate : AddCityResult()
    data object LimitReached : AddCityResult()
}

class CitySearchViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _searchResult = MutableLiveData<Resource<CitySearchResponse>>()
    val searchResult: LiveData<Resource<CitySearchResponse>> = _searchResult

    private val _addCityResult = MutableLiveData<AddCityResult?>()
    val addCityResult: LiveData<AddCityResult?> = _addCityResult

    private val _groupedCities = MutableLiveData<List<CitySearchItem>>()
    val groupedCities: LiveData<List<CitySearchItem>> = _groupedCities

    fun searchCity(keyword: String) {
        viewModelScope.launch {
            _searchResult.value = Resource.Loading()
            _searchResult.value = repository.searchCity(keyword)
        }
    }

    fun loadHotCities() {
        _groupedCities.value = ChinaCitiesData.getGroupedCities()
    }

    fun addCity(location: com.example.weathercloud.data.remote.model.Location) {
        viewModelScope.launch {
            val currentCities = repository.allCities.first()
            if (currentCities.size >= 10) {
                _addCityResult.value = AddCityResult.LimitReached
                return@launch
            }

            if (currentCities.any { it.cityId == location.id || it.cityName == location.name }) {
                _addCityResult.value = AddCityResult.Duplicate
                return@launch
            }

            val city = CityEntity(
                cityId = location.id,
                cityName = location.name,
                province = location.adm1,
                isDefault = if (currentCities.isEmpty()) 1 else 0
            )
            repository.addCity(city)
            _addCityResult.value = AddCityResult.Success
        }
    }
}
