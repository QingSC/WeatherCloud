package com.example.weathercloud.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.weathercloud.data.repository.WeatherRepository
import com.example.weathercloud.ui.citymanage.CityManageViewModel
import com.example.weathercloud.ui.citysearch.CitySearchViewModel
import com.example.weathercloud.ui.home.HomeViewModel

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(repository) as T
            modelClass.isAssignableFrom(CityManageViewModel::class.java) ->
                CityManageViewModel(repository) as T
            modelClass.isAssignableFrom(CitySearchViewModel::class.java) ->
                CitySearchViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
