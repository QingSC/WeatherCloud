package com.example.weathercloud.util

object WeatherCodeMapper {

    fun toChinese(code: Int): String {
        return when (code) {
            0 -> "晴"
            1 -> "晴间多云"
            2 -> "多云"
            3 -> "阴"
            45, 48 -> "雾"
            51, 53, 55 -> "小雨"
            56, 57 -> "冻雨"
            61, 63, 65 -> "雨"
            66, 67 -> "冻雨"
            71, 73, 75 -> "雪"
            77 -> "小雪"
            80, 81, 82 -> "阵雨"
            85, 86 -> "阵雪"
            95 -> "雷阵雨"
            96, 99 -> "雷暴冰雹"
            else -> "晴"
        }
    }

    fun toWindDirection(degrees: Int): String {
        return when (degrees) {
            in 0..22, in 338..360 -> "北风"
            in 23..67 -> "东北风"
            in 68..112 -> "东风"
            in 113..157 -> "东南风"
            in 158..202 -> "南风"
            in 203..247 -> "西南风"
            in 248..292 -> "西风"
            in 293..337 -> "西北风"
            else -> "微风"
        }
    }

    fun toWindScale(speedKmh: Double): String {
        return when (speedKmh) {
            in 0.0..1.0 -> "0"
            in 1.0..5.0 -> "1"
            in 5.0..11.0 -> "2"
            in 11.0..19.0 -> "3"
            in 19.0..28.0 -> "4"
            in 28.0..38.0 -> "5"
            in 38.0..49.0 -> "6"
            in 49.0..61.0 -> "7"
            in 61.0..74.0 -> "8"
            in 74.0..88.0 -> "9"
            in 88.0..102.0 -> "10"
            in 102.0..117.0 -> "11"
            else -> "12"
        }
    }
}
