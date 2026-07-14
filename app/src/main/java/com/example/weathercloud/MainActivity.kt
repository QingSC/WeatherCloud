package com.example.weathercloud

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.weathercloud.data.local.entity.CityEntity
import com.example.weathercloud.model.Resource
import com.example.weathercloud.ui.citymanage.CityManageActivity
import com.example.weathercloud.ui.settings.SettingsActivity
import com.example.weathercloud.ui.home.DailyForecastAdapter
import com.example.weathercloud.ui.home.HomeViewModel
import com.example.weathercloud.ui.home.HourlyForecastAdapter
import com.example.weathercloud.ui.home.LifestyleAdapter
import com.example.weathercloud.ui.widget.WeatherWidgetHelper
import com.example.weathercloud.util.LocationHelper
import com.example.weathercloud.util.SettingsHelper
import com.example.weathercloud.util.TempFormatter
import com.example.weathercloud.util.ThemeHelper
import com.example.weathercloud.util.WeatherCacheHelper
import com.example.weathercloud.util.WeatherNotificationHelper
import com.example.weathercloud.util.WeatherShareHelper
import com.example.weathercloud.util.WeatherViewModelFactory
import com.example.weathercloud.util.WorkScheduler
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: HomeViewModel
    private lateinit var locationHelper: LocationHelper

    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var weatherContainer: android.view.View
    private lateinit var tvCityName: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvWeatherText: TextView
    private lateinit var tvHumidity: TextView
    private lateinit var tvWind: TextView
    private lateinit var tvAqiValue: TextView
    private lateinit var tvAqiLevel: TextView
    private lateinit var tvPm25: TextView
    private lateinit var tvPm10: TextView
    private lateinit var cardAirQuality: android.view.View
    private lateinit var tempChart: com.example.weathercloud.ui.home.TemperatureChartView
    private lateinit var rvHourly: RecyclerView
    private lateinit var rvDaily: RecyclerView
    private lateinit var rvLifestyle: RecyclerView

    private val hourlyAdapter = HourlyForecastAdapter()
    private val dailyAdapter = DailyForecastAdapter()
    private val lifestyleAdapter = LifestyleAdapter()

    private var currentCity: String = "北京"

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                loadLocationWeather()
            }
            else -> {
                Toast.makeText(this, "未获取定位权限，默认显示北京天气", Toast.LENGTH_SHORT).show()
                loadWeather("北京")
            }
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            WorkScheduler.scheduleWeatherRefresh(this)
            WorkScheduler.runImmediateRefresh(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportActionBar?.hide()

        initViewModel()
        initViews()
        initRecyclerViews()
        observeViewModel()

        locationHelper = LocationHelper(this)

        checkNotificationPermission()
        checkAndLoadWeather()
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val default = viewModel.getDefaultCity()
            if (default != null && default.cityName != currentCity) {
                currentCity = default.cityName
            }
            // 从任意页面返回时自动刷新（设置页改温度单位、城市管理页切城市等）
            loadWeather(currentCity)
        }
    }

    private fun initViewModel() {
        val repository = (application as WeatherApp).repository
        val factory = WeatherViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
    }

    private fun initViews() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        weatherContainer = findViewById(R.id.weatherContainer)
        tvCityName = findViewById(R.id.tvCityName)
        tvTemperature = findViewById(R.id.tvTemperature)
        tvWeatherText = findViewById(R.id.tvWeatherText)
        tvHumidity = findViewById(R.id.tvHumidity)
        tvWind = findViewById(R.id.tvWind)
        tvAqiValue = findViewById(R.id.tvAqiValue)
        tvAqiLevel = findViewById(R.id.tvAqiLevel)
        tvPm25 = findViewById(R.id.tvPm25)
        tvPm10 = findViewById(R.id.tvPm10)
        cardAirQuality = findViewById(R.id.cardAirQuality)
        tempChart = findViewById(R.id.tempChart)
        rvHourly = findViewById(R.id.rvHourly)
        rvDaily = findViewById(R.id.rvDaily)
        rvLifestyle = findViewById(R.id.rvLifestyle)

        tempChart.setOnDayClickListener { dayTemp ->
            Toast.makeText(this, "${dayTemp.date} ${dayTemp.weatherText} ${dayTemp.minTemp}°~${dayTemp.maxTemp}°", Toast.LENGTH_SHORT).show()
        }

        swipeRefreshLayout.setOnRefreshListener {
            loadWeather(currentCity)
        }

        tvCityName.setOnClickListener {
            startActivity(Intent(this, CityManageActivity::class.java))
        }

        val btnMenu: android.view.View = findViewById(R.id.btnMenu)
        btnMenu.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.menu_main, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menuShare -> {
                        val temp = tvTemperature.text.toString()
                        val weather = tvWeatherText.text.toString()
                        val aqi = tvAqiLevel.text.toString()
                        WeatherShareHelper.shareWeatherCard(
                            this,
                            currentCity,
                            temp,
                            weather,
                            if (aqi.isEmpty()) null else aqi
                        )
                        true
                    }
                    R.id.menuManageCities -> {
                        startActivity(Intent(this, CityManageActivity::class.java))
                        true
                    }
                    R.id.menuSettings -> {
                        startActivity(Intent(this, SettingsActivity::class.java))
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        // 设置默认背景，避免网络异常时出现白屏
        setDefaultBackground()
    }

    private fun setDefaultBackground() {
        val drawable = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0xFF4FC3F7.toInt(), 0xFF0288D1.toInt())
        )
        weatherContainer.background = drawable
    }

    private fun initRecyclerViews() {
        rvHourly.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvHourly.adapter = hourlyAdapter

        rvDaily.layoutManager = LinearLayoutManager(this)
        rvDaily.adapter = dailyAdapter

        rvLifestyle.layoutManager = GridLayoutManager(this, 2)
        rvLifestyle.adapter = lifestyleAdapter
    }

    private fun observeViewModel() {
        viewModel.currentWeather.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    resource.data?.let { data ->
                        data.now?.let { now ->
                            tvTemperature.text = TempFormatter.format(this@MainActivity, now.temp)
                            tvWeatherText.text = now.text
                            tvHumidity.text = "湿度 ${now.humidity}%"
                            tvWind.text = "${now.windDir} ${now.windScale}级"
                            updateTheme(now.text)

                            // 保存离线缓存
                            WeatherCacheHelper.saveCurrentWeather(this@MainActivity, currentCity, data)

                            // 同步到桌面 Widget
                            val tempFormatted = TempFormatter.format(this@MainActivity, now.temp)
                            WeatherWidgetHelper(this@MainActivity).saveWeather(
                                currentCity, tempFormatted, now.text
                            )
                            WeatherWidgetHelper.updateWidgets(this@MainActivity)

                            // 更新通知栏天气
                            WeatherNotificationHelper.updateWeatherNotification(
                                this@MainActivity, currentCity, tempFormatted, now.text
                            )
                        }
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                }
                is Resource.Loading -> {
                    // 不显示加载占位，保持上次数据或静默加载
                }
            }
        }

        viewModel.hourlyForecast.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    resource.data?.hourly?.let {
                        hourlyAdapter.submitList(it)
                        WeatherCacheHelper.saveHourlyForecast(this@MainActivity, currentCity, resource.data)
                    }
                }
                else -> {}
            }
        }

        viewModel.dailyForecast.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    resource.data?.daily?.let { list ->
                        dailyAdapter.submitList(list)
                        WeatherCacheHelper.saveDailyForecast(this@MainActivity, currentCity, resource.data)
                        val chartData = list.map { daily ->
                            com.example.weathercloud.ui.home.TemperatureChartView.DayTemp(
                                date = daily.fxDate,
                                maxTemp = daily.tempMax.toIntOrNull() ?: 0,
                                minTemp = daily.tempMin.toIntOrNull() ?: 0,
                                weatherText = daily.textDay
                            )
                        }
                        tempChart.setData(chartData)
                    }
                }
                else -> {}
            }
        }

        viewModel.lifestyleIndex.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    resource.data?.daily?.let {
                        lifestyleAdapter.submitList(it)
                        WeatherCacheHelper.saveLifestyle(this@MainActivity, currentCity, resource.data)
                    }
                }
                else -> {}
            }
        }

        viewModel.airQuality.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    resource.data?.let { aqi ->
                        tvAqiValue.text = aqi.aqi.toString()
                        tvAqiLevel.text = aqi.level
                        tvPm25.text = aqi.pm25.toInt().toString()
                        tvPm10.text = aqi.pm10.toInt().toString()
                        updateAqiColor(aqi.level)
                        WeatherCacheHelper.saveAirQuality(this@MainActivity, currentCity, aqi)
                    }
                }
                is Resource.Error -> {
                    // AQI 不是核心功能，失败时不弹 Toast，静默处理
                }
                is Resource.Loading -> {}
            }
        }

        viewModel.isRefreshing.observe(this) { refreshing ->
            swipeRefreshLayout.isRefreshing = refreshing == true
        }
    }

    private fun updateAqiColor(level: String) {
        val color = when (level) {
            "优" -> 0xFF00E400.toInt()
            "良" -> 0xFFFFFF00.toInt()
            "轻度污染" -> 0xFFFF7E00.toInt()
            "中度污染" -> 0xFFFF0000.toInt()
            "重度污染" -> 0xFF8F3F97.toInt()
            "严重污染" -> 0xFF7E0023.toInt()
            else -> 0xFFFFFFFF.toInt()
        }
        tvAqiValue.setTextColor(color)
        tvAqiLevel.setTextColor(color)
    }

    private fun checkAndLoadWeather() {
        lifecycleScope.launch {
            val defaultCity = viewModel.getDefaultCity()
            if (defaultCity != null) {
                currentCity = defaultCity.cityName
                loadWeather(currentCity)
            } else {
                // 没有默认城市，先加载北京避免空白
                loadWeather("北京")
                if (SettingsHelper.isAutoLocationEnabled(this@MainActivity)) {
                    requestLocationPermission()
                }
            }
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED -> {
                    WorkScheduler.scheduleWeatherRefresh(this)
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // 用户之前拒绝过，可选提示
                }
                else -> {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            WorkScheduler.scheduleWeatherRefresh(this)
        }
    }

    private fun requestLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
                loadLocationWeather()
            }
            else -> {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    private fun loadLocationWeather() {
        lifecycleScope.launch {
            val location = locationHelper.getCurrentLocation()
            if (location != null) {
                val cityName = locationHelper.getCityNameFromLocation(location.first, location.second)
                if (cityName != null) {
                    currentCity = cityName
                    // 保存定位城市到数据库
                    val city = CityEntity(cityId = cityName, cityName = cityName, isDefault = 1)
                    viewModel.addCity(city)
                    loadWeather(currentCity)
                } else {
                    Toast.makeText(this@MainActivity, "无法获取城市名称", Toast.LENGTH_SHORT).show()
                    loadWeather("北京")
                }
            } else {
                Toast.makeText(this@MainActivity, "定位失败，默认显示北京", Toast.LENGTH_SHORT).show()
                loadWeather("北京")
            }
        }
    }

    private fun loadWeather(city: String) {
        tvCityName.text = "$city ▼"
        loadFromCache(city)
        viewModel.loadWeather(city)
    }

    private fun loadFromCache(city: String) {
        val current = WeatherCacheHelper.loadCurrentWeather(this, city)
        current?.now?.let { now ->
            tvTemperature.text = TempFormatter.format(this, now.temp)
            tvWeatherText.text = now.text
            tvHumidity.text = "湿度 ${now.humidity}%"
            tvWind.text = "${now.windDir} ${now.windScale}级"
            updateTheme(now.text)
        }

        val hourly = WeatherCacheHelper.loadHourlyForecast(this, city)
        hourly?.hourly?.let { hourlyAdapter.submitList(it) }

        val daily = WeatherCacheHelper.loadDailyForecast(this, city)
        daily?.daily?.let { list ->
            dailyAdapter.submitList(list)
            val chartData = list.map { daily ->
                com.example.weathercloud.ui.home.TemperatureChartView.DayTemp(
                    date = daily.fxDate,
                    maxTemp = daily.tempMax.toIntOrNull() ?: 0,
                    minTemp = daily.tempMin.toIntOrNull() ?: 0,
                    weatherText = daily.textDay
                )
            }
            tempChart.setData(chartData)
        }

        val lifestyle = WeatherCacheHelper.loadLifestyle(this, city)
        lifestyle?.daily?.let { lifestyleAdapter.submitList(it) }

        val aqi = WeatherCacheHelper.loadAirQuality(this, city)
        aqi?.let {
            tvAqiValue.text = it.aqi.toString()
            tvAqiLevel.text = it.level
            tvPm25.text = it.pm25.toInt().toString()
            tvPm10.text = it.pm10.toInt().toString()
            updateAqiColor(it.level)
        }
    }

    private fun updateTheme(weatherText: String) {
        ThemeHelper.saveWeatherText(this, weatherText)
        ThemeHelper.applyWeatherBackground(weatherContainer, weatherText)
        ThemeHelper.applyWeatherBackground(cardAirQuality, weatherText)
    }
}
