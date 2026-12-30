package com.example.data.remote

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class WeatherIconKind {
    SUNNY,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    STORM,
}

@Immutable
data class CircuitCoord(
    val circuitId: String,
    val roundNumber: Int,
    val shortName: String,
    val fullName: String,
    val lat: Double,
    val lon: Double,
)

@Immutable
data class CircuitWeatherInfo(
    val circuitId: String,
    val roundNumber: Int,
    val shortName: String,
    val fullName: String,
    val temperatureC: Double,
    val humidityPct: Int,
    val windSpeedKmh: Double,
    val windDirectionLabel: String,
    val precipitationMm: Double,
    val conditionLabel: String,
    val iconKind: WeatherIconKind,
    val isRaining: Boolean,
    val observedTime: String,
) {
    val tempDisplay: String
        get() = String.format(Locale.US, "%.0f°C", temperatureC)

    val tempDecimalDisplay: String
        get() = String.format(Locale.US, "%.1f°C", temperatureC)

    val windDisplay: String
        get() = String.format(Locale.US, "%.1f km/h", windSpeedKmh)

    val rainDisplay: String
        get() = String.format(Locale.US, "%.1f mm", precipitationMm)
}

object CircuitWeatherRepository {
    val circuits: List<CircuitCoord> = listOf(
        CircuitCoord("shanghai", 5, "上海", "上海国际赛车场", 31.3389, 121.2200),
        CircuitCoord("bahrain", 1, "巴林", "巴林国际赛道", 26.0325, 50.5106),
        CircuitCoord("jeddah", 2, "吉达", "吉达滨海赛道", 21.6319, 39.1044),
        CircuitCoord("melbourne", 3, "墨尔本", "阿尔伯特公园赛道", -37.8497, 144.9680),
        CircuitCoord("suzuka", 4, "铃鹿", "铃鹿国际赛车场", 34.8431, 136.5410),
        CircuitCoord("miami", 6, "迈阿密", "迈阿密国际赛车场", 25.9581, -80.2389),
        CircuitCoord("montreal", 7, "蒙特利尔", "吉尔·维伦纽夫赛道", 45.5000, -73.5228),
        CircuitCoord("monaco", 8, "摩纳哥", "蒙特卡洛街道赛道", 43.7347, 7.4206),
        CircuitCoord("portimao", 9, "波尔蒂芒", "阿尔加维国际赛道", 37.2270, -8.6267),
        CircuitCoord("silverstone", 10, "银石", "银石赛道", 52.0786, -1.0169),
        CircuitCoord("spielberg", 11, "红牛环", "红牛环赛道", 47.2197, 14.7647),
        CircuitCoord("spa", 12, "斯帕", "斯帕-弗朗科尔尚赛道", 50.4372, 5.9714),
        CircuitCoord("budapest", 13, "亨格罗林", "亨格罗林赛道", 47.5789, 19.2486),
        CircuitCoord("monza", 14, "蒙扎", "蒙扎国家赛车场", 45.6156, 9.2811),
        CircuitCoord("madrid", 15, "马德里", "马德里街道赛道", 40.4648, -3.6166),
        CircuitCoord("baku", 16, "巴库", "巴库城市赛道", 40.3725, 49.8533),
        CircuitCoord("istanbul", 17, "伊斯坦布尔", "伊斯坦布尔公园赛道", 40.9517, 29.4050),
        CircuitCoord("singapore", 18, "新加坡", "滨海湾街道赛道", 1.2914, 103.8644),
        CircuitCoord("austin", 19, "奥斯汀", "美洲赛道", 30.1328, -97.6411),
        CircuitCoord("mexico", 20, "墨西哥城", "罗德里格斯兄弟赛道", 19.4042, -99.0907),
        CircuitCoord("interlagos", 21, "英特拉格斯", "若泽·卡洛斯·帕塞赛道", -23.7036, -46.6997),
        CircuitCoord("las_vegas", 22, "拉斯维加斯", "拉斯维加斯大道赛道", 36.1147, -115.1728),
        CircuitCoord("lusail", 23, "卢赛尔", "卢赛尔国际赛道", 25.4900, 51.4542),
        CircuitCoord("yas_marina", 24, "亚斯码头", "亚斯码头赛道", 24.4672, 54.6031),
    )

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Fetches real-time weather across all 24 F1 circuits in one batched Open-Meteo HTTPS request.
     * No API key or location permissions required.
     */
    suspend fun fetchAllCircuitWeather(): List<CircuitWeatherInfo> = withContext(Dispatchers.IO) {
        val lats = circuits.joinToString(",") { String.format(Locale.US, "%.4f", it.lat) }
        val lons = circuits.joinToString(",") { String.format(Locale.US, "%.4f", it.lon) }
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lats" +
            "&longitude=$lons" +
            "&current=temperature_2m,relative_humidity_2m,precipitation,rain,weather_code,wind_speed_10m,wind_direction_10m" +
            "&wind_speed_unit=kmh" +
            "&timezone=auto"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "F1ZoneAndroid/1.0")
            .build()

        val body = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("天气服务返回 HTTP ${response.code}")
            }
            response.body?.string().orEmpty()
        }
        if (body.isBlank()) {
            throw IllegalStateException("天气数据为空")
        }

        val trimmed = body.trim()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            JSONArray().put(JSONObject(trimmed))
        }

        buildList {
            val count = minOf(array.length(), circuits.size)
            for (i in 0 until count) {
                val circuit = circuits[i]
                val item = array.optJSONObject(i) ?: continue
                val current = item.optJSONObject("current") ?: continue

                val temp = current.optDouble("temperature_2m", Double.NaN)
                if (temp.isNaN()) continue
                val humidity = current.optInt("relative_humidity_2m", 0)
                val precipitation = current.optDouble("precipitation", 0.0).coerceAtLeast(0.0)
                val rain = current.optDouble("rain", 0.0).coerceAtLeast(0.0)
                val windSpeed = current.optDouble("wind_speed_10m", 0.0).coerceAtLeast(0.0)
                val windDeg = current.optDouble("wind_direction_10m", 0.0)
                val weatherCode = current.optInt("weather_code", 0)
                val timeRaw = current.optString("time", "")
                val observed = timeRaw.substringAfter('T', timeRaw).take(5)

                val (label, icon) = decodeWmoCode(weatherCode, precipitation + rain)
                val totalRain = maxOf(precipitation, rain)

                add(
                    CircuitWeatherInfo(
                        circuitId = circuit.circuitId,
                        roundNumber = circuit.roundNumber,
                        shortName = circuit.shortName,
                        fullName = circuit.fullName,
                        temperatureC = temp,
                        humidityPct = humidity,
                        windSpeedKmh = windSpeed,
                        windDirectionLabel = degreesToCompassChinese(windDeg),
                        precipitationMm = totalRain,
                        conditionLabel = label,
                        iconKind = icon,
                        isRaining = totalRain > 0.0 || icon == WeatherIconKind.RAIN || icon == WeatherIconKind.STORM,
                        observedTime = observed.ifBlank { "--:--" },
                    ),
                )
            }
        }
    }

    private fun decodeWmoCode(code: Int, totalRain: Double): Pair<String, WeatherIconKind> = when {
        code in listOf(95, 96, 99) -> "雷阵雨" to WeatherIconKind.STORM
        code in listOf(65, 82) -> "大雨" to WeatherIconKind.RAIN
        code in listOf(63, 81) -> "中雨" to WeatherIconKind.RAIN
        code in listOf(51, 53, 55, 56, 57, 61, 66, 67, 80) -> "小雨" to WeatherIconKind.RAIN
        code in listOf(71, 73, 75, 77, 85, 86) -> "降雪" to WeatherIconKind.CLOUDY
        code in listOf(45, 48) -> "有雾" to WeatherIconKind.FOG
        totalRain > 0.1 -> "降雨" to WeatherIconKind.RAIN
        code == 3 -> "阴天" to WeatherIconKind.CLOUDY
        code == 2 -> "多云" to WeatherIconKind.PARTLY_CLOUDY
        code == 1 -> "少云" to WeatherIconKind.PARTLY_CLOUDY
        else -> "晴朗" to WeatherIconKind.SUNNY
    }

    private fun degreesToCompassChinese(degrees: Double): String {
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        return when {
            normalized < 22.5 || normalized >= 337.5 -> "北风"
            normalized < 67.5 -> "东北风"
            normalized < 112.5 -> "东风"
            normalized < 157.5 -> "东南风"
            normalized < 202.5 -> "南风"
            normalized < 247.5 -> "西南风"
            normalized < 292.5 -> "西风"
            else -> "西北风"
        }
    }
}
