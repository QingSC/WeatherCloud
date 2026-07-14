package com.example.weathercloud.util

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.View

object ThemeHelper {

    private const val PREFS_NAME = "weather_theme"
    private const val KEY_WEATHER_TEXT = "current_weather_text"

    fun saveWeatherText(context: Context, text: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WEATHER_TEXT, text)
            .apply()
    }

    fun getWeatherText(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WEATHER_TEXT, "晴") ?: "晴"
    }

    fun applyWeatherBackground(view: View, weatherText: String) {
        val colors = when {
            weatherText.contains("晴") || weatherText.contains("云") || weatherText.contains("多云") -> {
                intArrayOf(0xFF4FC3F7.toInt(), 0xFF0288D1.toInt())
            }
            weatherText.contains("雨") || weatherText.contains("雪") || weatherText.contains("阴") -> {
                intArrayOf(0xFF78909C.toInt(), 0xFF37474F.toInt())
            }
            else -> {
                intArrayOf(0xFF4FC3F7.toInt(), 0xFF0288D1.toInt())
            }
        }
        val drawable = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            colors
        )
        view.background = drawable
    }
}
