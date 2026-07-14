package com.example.weathercloud.ui.settings

import android.os.Bundle
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import com.example.weathercloud.R
import com.example.weathercloud.util.SettingsHelper
import com.example.weathercloud.util.ThemeHelper
import com.example.weathercloud.util.WeatherNotificationHelper
import com.example.weathercloud.util.WorkScheduler

class SettingsActivity : AppCompatActivity() {

    private lateinit var switchAutoLocation: Switch
    private lateinit var switchNotification: Switch
    private lateinit var switchTempUnit: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        supportActionBar?.hide()

        switchAutoLocation = findViewById(R.id.switchAutoLocation)
        switchNotification = findViewById(R.id.switchNotification)
        switchTempUnit = findViewById(R.id.switchTempUnit)

        switchAutoLocation.isChecked = SettingsHelper.isAutoLocationEnabled(this)
        switchNotification.isChecked = SettingsHelper.isNotificationEnabled(this)
        switchTempUnit.isChecked = !SettingsHelper.isCelsius(this)

        switchAutoLocation.setOnCheckedChangeListener { _, isChecked ->
            SettingsHelper.setAutoLocation(this, isChecked)
        }

        switchNotification.setOnCheckedChangeListener { _, isChecked ->
            SettingsHelper.setNotification(this, isChecked)
            if (isChecked) {
                WorkScheduler.scheduleWeatherRefresh(this)
                WorkScheduler.runImmediateRefresh(this)
            } else {
                WorkScheduler.cancelWeatherRefresh(this)
                WeatherNotificationHelper.cancelNotification(this)
            }
        }

        switchTempUnit.setOnCheckedChangeListener { _, isChecked ->
            SettingsHelper.setTempUnit(this, !isChecked)
        }

        setBackground()
    }

    private fun setBackground() {
        val weatherText = ThemeHelper.getWeatherText(this)
        ThemeHelper.applyWeatherBackground(findViewById(android.R.id.content), weatherText)
    }
}
