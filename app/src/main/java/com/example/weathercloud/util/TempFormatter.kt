package com.example.weathercloud.util

import android.content.Context

object TempFormatter {

    fun format(context: Context, tempCelsius: String): String {
        val celsius = tempCelsius.toIntOrNull() ?: return tempCelsius
        return if (SettingsHelper.isCelsius(context)) {
            "$celsius°"
        } else {
            val fahrenheit = (celsius * 9 / 5.0 + 32).toInt()
            "$fahrenheit°"
        }
    }
}
