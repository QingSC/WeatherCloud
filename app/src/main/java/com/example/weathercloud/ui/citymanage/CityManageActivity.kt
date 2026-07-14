package com.example.weathercloud.ui.citymanage

import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weathercloud.R
import com.example.weathercloud.WeatherApp
import com.example.weathercloud.data.local.entity.CityEntity
import com.example.weathercloud.ui.citysearch.CitySearchActivity
import com.example.weathercloud.util.ThemeHelper
import com.example.weathercloud.util.WeatherViewModelFactory
import com.google.android.material.floatingactionbutton.FloatingActionButton

class CityManageActivity : AppCompatActivity() {

    private lateinit var viewModel: CityManageViewModel
    private lateinit var adapter: CityManageAdapter
    private lateinit var rvCities: RecyclerView
    private lateinit var fabAddCity: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_city_manage)

        supportActionBar?.hide()

        initViewModel()
        initViews()
        observeViewModel()
        setBackground()
    }

    private fun setBackground() {
        val weatherText = ThemeHelper.getWeatherText(this)
        ThemeHelper.applyWeatherBackground(findViewById(android.R.id.content), weatherText)
    }

    private fun initViewModel() {
        val repository = (application as WeatherApp).repository
        val factory = WeatherViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[CityManageViewModel::class.java]
    }

    private fun initViews() {
        rvCities = findViewById(R.id.rvCities)
        fabAddCity = findViewById(R.id.fabAddCity)

        adapter = CityManageAdapter(
            onCityClick = { city ->
                viewModel.setDefaultCity(city.cityId)
                finish()
            },
            onDeleteClick = { city ->
                deleteCityWithUndo(city)
            }
        )

        rvCities.layoutManager = LinearLayoutManager(this)
        rvCities.adapter = adapter

        // 左滑删除
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                val city = adapter.getItemAt(position)
                if (city != null) {
                    deleteCityWithUndo(city)
                }
            }
        })
        itemTouchHelper.attachToRecyclerView(rvCities)

        fabAddCity.setOnClickListener {
            startActivity(Intent(this, CitySearchActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.allCities.observe(this) { cities ->
            adapter.submitList(cities ?: emptyList())
        }
    }

    private fun deleteCityWithUndo(city: CityEntity) {
        viewModel.deleteCity(city.cityId)
        Snackbar.make(
            rvCities,
            "已删除 ${city.cityName}",
            Snackbar.LENGTH_LONG
        ).setAction("撤销") {
            viewModel.addCity(city)
        }.show()
    }
}
