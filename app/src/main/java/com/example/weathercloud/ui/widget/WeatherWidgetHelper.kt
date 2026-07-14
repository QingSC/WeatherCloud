package com.example.weathercloud.ui.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences

class WeatherWidgetHelper(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveWeather(city: String, temp: String, weather: String) {
        prefs.edit().apply {
            putString(KEY_CITY, city)
            putString(KEY_TEMP, temp)
            putString(KEY_WEATHER, weather)
            putLong(KEY_TIME, System.currentTimeMillis())
            apply()
        }
    }

    fun getCity(): String = prefs.getString(KEY_CITY, "北京") ?: "北京"
    fun getTemp(): String = prefs.getString(KEY_TEMP, "--°") ?: "--°"
    fun getWeather(): String = prefs.getString(KEY_WEATHER, "晴") ?: "晴"

    companion object {
        private const val PREFS_NAME = "weather_widget"
        private const val KEY_CITY = "widget_city"
        private const val KEY_TEMP = "widget_temp"
        private const val KEY_WEATHER = "widget_weather"
        private const val KEY_TIME = "widget_update_time"

        fun updateWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, WeatherWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            val intent = android.content.Intent(context, WeatherWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
            }
            context.sendBroadcast(intent)
        }
    }
}
