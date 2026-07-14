package com.example.weathercloud.ui.loading

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.weathercloud.MainActivity
import com.example.weathercloud.R
import com.example.weathercloud.WeatherApp
import com.example.weathercloud.model.Resource
import com.example.weathercloud.ui.home.HomeViewModel
import com.example.weathercloud.util.WeatherViewModelFactory
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class LoadingActivity : AppCompatActivity() {

    private lateinit var viewModel: HomeViewModel
    private var isNavigated = false
    private val loadComplete = CompletableDeferred<Unit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loading)

        supportActionBar?.hide()

        initViewModel()
        observeViewModel()
        loadData()
    }

    private fun initViewModel() {
        val repository = (application as WeatherApp).repository
        val factory = WeatherViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
    }

    private fun observeViewModel() {
        viewModel.currentWeather.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    loadComplete.complete(Unit)
                    navigateToMain()
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                    loadComplete.complete(Unit)
                    navigateToMain()
                }
                else -> {}
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val defaultCity = viewModel.getDefaultCity()
            if (defaultCity != null) {
                viewModel.loadWeather(defaultCity.cityName)
            } else {
                viewModel.loadWeather("北京")
            }
            // 兜底：最长等待 8 秒
            withTimeoutOrNull(8000) {
                loadComplete.await()
            }
            navigateToMain()
        }
    }

    private fun navigateToMain() {
        if (isNavigated) return
        isNavigated = true
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
