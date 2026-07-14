package com.example.weathercloud.util

import android.content.Context

object SettingsHelper {

    private const val PREFS_NAME = "app_settings"
    private const val KEY_AUTO_LOCATION = "auto_location"
    private const val KEY_TEMP_UNIT = "temp_unit"
    private const val KEY_NOTIFICATION = "notification_enabled"

    fun isAutoLocationEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_LOCATION, true)
    }

    fun setAutoLocation(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUTO_LOCATION, enabled).apply()
    }

    fun isCelsius(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TEMP_UNIT, "C") == "C"
    }

    fun setTempUnit(context: Context, celsius: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_TEMP_UNIT, if (celsius) "C" else "F").apply()
    }

    fun isNotificationEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NOTIFICATION, true)
    }

    fun setNotification(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_NOTIFICATION, enabled).apply()
    }
}
