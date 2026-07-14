package com.example.weathercloud.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object WeatherShareHelper {

    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1920

    fun shareWeatherCard(
        context: Context,
        city: String,
        temp: String,
        weatherText: String,
        aqi: String? = null
    ) {
        val bitmap = generateWeatherCard(context, city, temp, weatherText, aqi)
        val file = saveBitmapToCache(context, bitmap)
        if (file != null) {
            val uri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } else {
                Uri.fromFile(file)
            }

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "$city $temp $weatherText — 来自云知天气")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "分享天气")
            context.startActivity(chooser)
        }
    }

    private fun generateWeatherCard(
        context: Context,
        city: String,
        temp: String,
        weatherText: String,
        aqi: String?
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw gradient background
        val bgColors = when {
            weatherText.contains("晴") || weatherText.contains("云") || weatherText.contains("多云") -> {
                intArrayOf(0xFF4FC3F7.toInt(), 0xFF0288D1.toInt())
            }
            weatherText.contains("雨") || weatherText.contains("雪") || weatherText.contains("阴") -> {
                intArrayOf(0xFF78909C.toInt(), 0xFF37474F.toInt())
            }
            else -> intArrayOf(0xFF4FC3F7.toInt(), 0xFF0288D1.toInt())
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val gradient = LinearGradient(
            0f, 0f, 0f, CARD_HEIGHT.toFloat(),
            bgColors[0], bgColors[1], Shader.TileMode.CLAMP
        )
        paint.shader = gradient
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), paint)
        paint.shader = null

        // Draw decorative circles
        paint.color = 0x15FFFFFF
        canvas.drawCircle(CARD_WIDTH * 0.8f, CARD_HEIGHT * 0.15f, 300f, paint)
        canvas.drawCircle(CARD_WIDTH * 0.2f, CARD_HEIGHT * 0.5f, 200f, paint)

        // Draw date
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 40f
        paint.alpha = 180
        val dateStr = SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINA).format(Date())
        canvas.drawText(dateStr, CARD_WIDTH / 2f, 200f, paint)
        paint.alpha = 255

        // Draw city name
        paint.textSize = 72f
        paint.isFakeBoldText = true
        canvas.drawText(city, CARD_WIDTH / 2f, 420f, paint)
        paint.isFakeBoldText = false

        // Draw temperature
        paint.textSize = 240f
        paint.isFakeBoldText = true
        val tempWithUnit = if (temp.endsWith("°") || temp.endsWith("℃") || temp.endsWith("℉")) temp else "$temp°"
        canvas.drawText(tempWithUnit, CARD_WIDTH / 2f, 780f, paint)
        paint.isFakeBoldText = false

        // Draw weather text
        paint.textSize = 80f
        canvas.drawText(weatherText, CARD_WIDTH / 2f, 950f, paint)

        // Draw divider line
        paint.color = 0x40FFFFFF
        paint.strokeWidth = 3f
        val lineY = 1100f
        canvas.drawLine(200f, lineY, CARD_WIDTH - 200f, lineY, paint)

        // Draw AQI if available
        var bottomY = lineY + 180f
        if (!aqi.isNullOrEmpty()) {
            paint.color = Color.WHITE
            paint.textSize = 56f
            canvas.drawText("空气质量  $aqi", CARD_WIDTH / 2f, bottomY, paint)
            bottomY += 200f
        } else {
            bottomY = lineY + 200f
        }

        // Draw app branding
        paint.color = 0xB0FFFFFF.toInt()
        paint.textSize = 44f
        canvas.drawText("云知天气", CARD_WIDTH / 2f, CARD_HEIGHT - 300f, paint)
        paint.textSize = 32f
        paint.alpha = 150
        canvas.drawText("关注天气变化，呵护健康生活", CARD_WIDTH / 2f, CARD_HEIGHT - 230f, paint)
        paint.alpha = 255

        return bitmap
    }

    private fun saveBitmapToCache(context: Context, bitmap: Bitmap): File? {
        return try {
            val cacheDir = File(context.externalCacheDir, "share")
            cacheDir.mkdirs()
            val file = File(cacheDir, "weather_share_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
