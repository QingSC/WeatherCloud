package com.example.weathercloud.ui.citysearch

import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.weathercloud.R
import com.example.weathercloud.WeatherApp
import com.example.weathercloud.model.Resource
import com.example.weathercloud.util.CitySearchItem
import com.example.weathercloud.util.ThemeHelper
import com.example.weathercloud.util.WeatherViewModelFactory

class CitySearchActivity : AppCompatActivity() {

    private lateinit var viewModel: CitySearchViewModel
    private lateinit var adapter: CitySearchAdapter
    private lateinit var etSearch: EditText
    private lateinit var rvSearchResults: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_city_search)

        supportActionBar?.hide()

        initViewModel()
        initViews()
        observeViewModel()

        setBackground()
        viewModel.loadHotCities()
    }

    private fun initViewModel() {
        val repository = (application as WeatherApp).repository
        val factory = WeatherViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[CitySearchViewModel::class.java]
    }

    private fun initViews() {
        etSearch = findViewById(R.id.etSearch)
        rvSearchResults = findViewById(R.id.rvSearchResults)

        // 设置白色搜索图标
        val searchIcon = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_search)
        searchIcon?.setTint(Color.WHITE)
        etSearch.setCompoundDrawablesWithIntrinsicBounds(searchIcon, null, null, null)

        adapter = CitySearchAdapter(onCityClick = { location ->
            viewModel.addCity(location)
        })

        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = adapter

        var searchJob: Job? = null

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val text = s?.toString()
                searchJob?.cancel()
                if (text.isNullOrBlank()) {
                    viewModel.loadHotCities()
                    return
                }
                searchJob = lifecycleScope.launch {
                    delay(600)
                    viewModel.searchCity(text.trim())
                }
            }
        })

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = etSearch.text.toString()
                searchJob?.cancel()
                if (query.isNotBlank()) {
                    viewModel.searchCity(query.trim())
                }
                true
            } else {
                false
            }
        }
    }

    private fun setBackground() {
        val weatherText = ThemeHelper.getWeatherText(this)
        ThemeHelper.applyWeatherBackground(findViewById(android.R.id.content), weatherText)
    }

    private fun observeViewModel() {
        viewModel.searchResult.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    val locations = resource.data?.location ?: emptyList()
                    val items = locations.map { CitySearchItem.CityItem(it) }
                    adapter.submitList(items)
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                    adapter.submitList(emptyList())
                }
                is Resource.Loading -> {
                    // 可显示加载中
                }
            }
        }

        viewModel.groupedCities.observe(this) { items ->
            adapter.submitList(items)
        }

        viewModel.addCityResult.observe(this) { result ->
            when (result) {
                is AddCityResult.Success,
                is AddCityResult.Duplicate -> finish()
                is AddCityResult.LimitReached -> Toast.makeText(this, "关注城市已达上限（10个）", Toast.LENGTH_SHORT).show()
                else -> {}
            }
        }
    }
}
