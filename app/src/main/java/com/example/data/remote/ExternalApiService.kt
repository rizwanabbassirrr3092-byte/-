package com.example.data.remote

import com.example.util.PakistanTimeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

class ExternalApiService {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    companion object {
        const val HYD_LAT = 25.3960
        const val HYD_LON = 68.3578

        fun fallbackPrayerBundle(): PrayerBundle = PrayerBundle(
            hanafi = PrayerTimings(
                fajr = "5:40",
                dhuhr = "12:25",
                asr = "4:05",
                maghrib = "5:42",
                isha = "7:00",
                sunrise = "7:08"
            ),
            jafari = PrayerTimings(
                fajr = "5:52",
                dhuhr = "12:22",
                asr = "3:19",
                maghrib = "5:54",
                isha = "6:42",
                sunrise = "7:08"
            ),
            hijri = PakistanTimeUtils.fallbackHijriDate(),
            source = "مقامی بیک اپ (حیدرآباد/کوٹری)",
            isFallback = true,
            updatedAt = System.currentTimeMillis()
        )

        fun weatherCodeToUrdu(code: Int): String = when (code) {
            0 -> "صاف آسمان / دھوپ"
            1 -> "زیادہ تر دھوپ"
            2 -> "جزوی ابر آلود"
            3 -> "ابر آلود"
            45, 48 -> "دھند"
            51, 53, 55 -> "ہلکی بوندا باندی"
            56, 57 -> "یخ بوندا باندی"
            61 -> "ہلکی بارش"
            63 -> "درمیانی بارش"
            65 -> "تیز بارش"
            71, 73, 75, 77 -> "برفباری"
            80, 81, 82 -> "بارش کی بوچھاڑ"
            95, 96, 99 -> "آندھی اور گرج چمک کے ساتھ بارش"
            else -> "معتدل موسم"
        }
    }

    private fun getString(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "LakhonKiCommitteeApp/1.0 (Android)")
                .header("Accept", "application/json,text/html,*/*")
                .build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) res.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchPrayerTimes(): Pair<PrayerBundle, String?> = withContext(Dispatchers.IO) {
        val hanafiUrl =
            "https://api.aladhan.com/v1/timings?latitude=$HYD_LAT&longitude=$HYD_LON&method=1&school=1"
        val jafariUrl =
            "https://api.aladhan.com/v1/timings?latitude=$HYD_LAT&longitude=$HYD_LON&method=0&school=0"

        val hanafiJson = getString(hanafiUrl)
        val jafariJson = getString(jafariUrl)

        if (hanafiJson != null && jafariJson != null) {
            try {
                val hRoot = JSONObject(hanafiJson).getJSONObject("data")
                val jRoot = JSONObject(jafariJson).getJSONObject("data")
                val hTimings = hRoot.getJSONObject("timings")
                val jTimings = jRoot.getJSONObject("timings")

                val hijriObj = hRoot.getJSONObject("date").getJSONObject("hijri")
                val hMonthObj = hijriObj.getJSONObject("month")
                val hMonthNum = hMonthObj.optInt("number", 1)
                val hijriInfo = HijriDateInfo(
                    day = hijriObj.optString("day", ""),
                    monthUrdu = PakistanTimeUtils.hijriMonthToUrdu(
                        hMonthNum,
                        hMonthObj.optString("en", "")
                    ),
                    monthEn = hMonthObj.optString("en", ""),
                    year = hijriObj.optString("year", ""),
                    weekdayUrdu = PakistanTimeUtils.fallbackHijriDate().weekdayUrdu
                )

                val bundle = PrayerBundle(
                    hanafi = PrayerTimings(
                        fajr = PakistanTimeUtils.to12HourClean(hTimings.getString("Fajr")),
                        dhuhr = PakistanTimeUtils.to12HourClean(hTimings.getString("Dhuhr")),
                        asr = PakistanTimeUtils.to12HourClean(hTimings.getString("Asr")),
                        maghrib = PakistanTimeUtils.to12HourClean(hTimings.getString("Maghrib")),
                        isha = PakistanTimeUtils.to12HourClean(hTimings.getString("Isha")),
                        sunrise = PakistanTimeUtils.to12HourClean(hTimings.optString("Sunrise", ""))
                    ),
                    jafari = PrayerTimings(
                        fajr = PakistanTimeUtils.to12HourClean(jTimings.getString("Fajr")),
                        dhuhr = PakistanTimeUtils.to12HourClean(jTimings.getString("Dhuhr")),
                        asr = PakistanTimeUtils.to12HourClean(jTimings.getString("Asr")),
                        maghrib = PakistanTimeUtils.to12HourClean(jTimings.getString("Maghrib")),
                        isha = PakistanTimeUtils.to12HourClean(jTimings.getString("Isha")),
                        sunrise = PakistanTimeUtils.to12HourClean(jTimings.optString("Sunrise", ""))
                    ),
                    hijri = hijriInfo,
                    source = "Aladhan API (مفت)",
                    isFallback = false,
                    updatedAt = System.currentTimeMillis()
                )
                return@withContext bundle to encodePrayerBundle(bundle)
            } catch (_: Exception) {
                // Fall through to backup
            }
        }
        return@withContext fallbackPrayerBundle() to null
    }

    fun encodePrayerBundle(bundle: PrayerBundle): String {
        val obj = JSONObject()
        obj.put("hanafi", JSONObject().apply {
            put("fajr", bundle.hanafi.fajr)
            put("dhuhr", bundle.hanafi.dhuhr)
            put("asr", bundle.hanafi.asr)
            put("maghrib", bundle.hanafi.maghrib)
            put("isha", bundle.hanafi.isha)
            put("sunrise", bundle.hanafi.sunrise)
        })
        obj.put("jafari", JSONObject().apply {
            put("fajr", bundle.jafari.fajr)
            put("dhuhr", bundle.jafari.dhuhr)
            put("asr", bundle.jafari.asr)
            put("maghrib", bundle.jafari.maghrib)
            put("isha", bundle.jafari.isha)
            put("sunrise", bundle.jafari.sunrise)
        })
        obj.put("hijri", JSONObject().apply {
            put("day", bundle.hijri.day)
            put("monthUrdu", bundle.hijri.monthUrdu)
            put("monthEn", bundle.hijri.monthEn)
            put("year", bundle.hijri.year)
            put("weekdayUrdu", bundle.hijri.weekdayUrdu)
        })
        obj.put("source", bundle.source)
        obj.put("isFallback", bundle.isFallback)
        obj.put("updatedAt", bundle.updatedAt)
        return obj.toString()
    }

    fun decodePrayerBundle(json: String): PrayerBundle? {
        return try {
            val obj = JSONObject(json)
            val h = obj.getJSONObject("hanafi")
            val j = obj.getJSONObject("jafari")
            val hi = obj.getJSONObject("hijri")
            PrayerBundle(
                hanafi = PrayerTimings(
                    h.getString("fajr"),
                    h.getString("dhuhr"),
                    h.getString("asr"),
                    h.getString("maghrib"),
                    h.getString("isha"),
                    h.optString("sunrise", "")
                ),
                jafari = PrayerTimings(
                    j.getString("fajr"),
                    j.getString("dhuhr"),
                    j.getString("asr"),
                    j.getString("maghrib"),
                    j.getString("isha"),
                    j.optString("sunrise", "")
                ),
                hijri = HijriDateInfo(
                    hi.optString("day", ""),
                    hi.optString("monthUrdu", ""),
                    hi.optString("monthEn", ""),
                    hi.optString("year", ""),
                    hi.optString("weekdayUrdu", "")
                ),
                source = obj.optString("source", "Aladhan API (کیش)"),
                isFallback = obj.optBoolean("isFallback", false),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchCityWeather(city: CityCoord): Pair<CityWeather?, String?> =
        withContext(Dispatchers.IO) {
            val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=${city.latitude}&longitude=${city.longitude}" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
                "&timezone=Asia%2FKarachi&forecast_days=5"
            val body = getString(url) ?: return@withContext null to null
            try {
                val root = JSONObject(body)
                val current = root.getJSONObject("current")
                val code = current.optInt("weather_code", 0)
                val dailyObj = root.getJSONObject("daily")
                val times = dailyObj.getJSONArray("time")
                val maxTemps = dailyObj.getJSONArray("temperature_2m_max")
                val minTemps = dailyObj.getJSONArray("temperature_2m_min")
                val rainProbs = dailyObj.getJSONArray("precipitation_probability_max")
                val dCodes = dailyObj.getJSONArray("weather_code")

                val forecasts = mutableListOf<DailyForecast>()
                for (i in 0 until times.length()) {
                    val dc = dCodes.optInt(i, 0)
                    forecasts.add(
                        DailyForecast(
                            date = times.getString(i),
                            maxTemp = maxTemps.optDouble(i, 0.0),
                            minTemp = minTemps.optDouble(i, 0.0),
                            rainProbability = rainProbs.optInt(i, 0),
                            weatherCode = dc,
                            conditionUrdu = weatherCodeToUrdu(dc)
                        )
                    )
                }

                val weather = CityWeather(
                    cityId = city.id,
                    cityNameUrdu = city.nameUrdu,
                    temperature = current.optDouble("temperature_2m", 0.0),
                    feelsLike = current.optDouble("apparent_temperature", 0.0),
                    humidity = current.optInt("relative_humidity_2m", 0),
                    windSpeed = current.optDouble("wind_speed_10m", 0.0),
                    weatherCode = code,
                    conditionUrdu = weatherCodeToUrdu(code),
                    daily = forecasts,
                    source = "Open-Meteo (مفت)",
                    updatedAt = System.currentTimeMillis()
                )
                return@withContext weather to encodeWeather(weather)
            } catch (_: Exception) {
                return@withContext null to null
            }
        }

    fun encodeWeather(weather: CityWeather): String {
        val obj = JSONObject()
        obj.put("cityId", weather.cityId)
        obj.put("cityNameUrdu", weather.cityNameUrdu)
        obj.put("temperature", weather.temperature)
        obj.put("feelsLike", weather.feelsLike)
        obj.put("humidity", weather.humidity)
        obj.put("windSpeed", weather.windSpeed)
        obj.put("weatherCode", weather.weatherCode)
        obj.put("conditionUrdu", weather.conditionUrdu)
        obj.put("source", weather.source)
        obj.put("updatedAt", weather.updatedAt)
        val arr = JSONArray()
        weather.daily.forEach { d ->
            arr.put(JSONObject().apply {
                put("date", d.date)
                put("maxTemp", d.maxTemp)
                put("minTemp", d.minTemp)
                put("rainProbability", d.rainProbability)
                put("weatherCode", d.weatherCode)
                put("conditionUrdu", d.conditionUrdu)
            })
        }
        obj.put("daily", arr)
        return obj.toString()
    }

    fun decodeWeather(json: String): CityWeather? {
        return try {
            val obj = JSONObject(json)
            val arr = obj.optJSONArray("daily") ?: JSONArray()
            val daily = mutableListOf<DailyForecast>()
            for (i in 0 until arr.length()) {
                val d = arr.getJSONObject(i)
                daily.add(
                    DailyForecast(
                        date = d.getString("date"),
                        maxTemp = d.optDouble("maxTemp", 0.0),
                        minTemp = d.optDouble("minTemp", 0.0),
                        rainProbability = d.optInt("rainProbability", 0),
                        weatherCode = d.optInt("weatherCode", 0),
                        conditionUrdu = d.optString("conditionUrdu", "")
                    )
                )
            }
            CityWeather(
                cityId = obj.getString("cityId"),
                cityNameUrdu = obj.getString("cityNameUrdu"),
                temperature = obj.optDouble("temperature", 0.0),
                feelsLike = obj.optDouble("feelsLike", 0.0),
                humidity = obj.optInt("humidity", 0),
                windSpeed = obj.optDouble("windSpeed", 0.0),
                weatherCode = obj.optInt("weatherCode", 0),
                conditionUrdu = obj.optString("conditionUrdu", ""),
                daily = daily,
                source = obj.optString("source", "Open-Meteo (مفت)"),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchCurrencyRates(): Pair<List<CurrencyRate>?, String?> =
        withContext(Dispatchers.IO) {
            val body = getString("https://open.er-api.com/v6/latest/USD")
                ?: return@withContext null to null
            try {
                val root = JSONObject(body)
                if (root.optString("result") != "success") return@withContext null to null
                val rates = root.getJSONObject("rates")
                val pkrPerUsd = rates.optDouble("PKR", 0.0)
                if (pkrPerUsd <= 0.0) return@withContext null to null

                val list = listOf(
                    CurrencyRate("USD", "امریکی ڈالر", pkrPerUsd),
                    CurrencyRate("SAR", "سعودی ریال", pkrPerUsd / rates.optDouble("SAR", 3.75)),
                    CurrencyRate("AED", "اماراتی درہم", pkrPerUsd / rates.optDouble("AED", 3.67)),
                    CurrencyRate("GBP", "برطانوی پاؤنڈ", pkrPerUsd / rates.optDouble("GBP", 0.79)),
                    CurrencyRate("EUR", "یورو", pkrPerUsd / rates.optDouble("EUR", 0.92))
                )
                val arr = JSONArray()
                list.forEach { r ->
                    arr.put(JSONObject().apply {
                        put("code", r.code)
                        put("nameUrdu", r.nameUrdu)
                        put("rateInPkr", r.rateInPkr)
                    })
                }
                return@withContext list to JSONObject().apply {
                    put("rates", arr)
                    put("updatedAt", System.currentTimeMillis())
                }.toString()
            } catch (_: Exception) {
                return@withContext null to null
            }
        }

    fun decodeCurrencyRates(json: String): Pair<List<CurrencyRate>, Long> {
        return try {
            val root = JSONObject(json)
            val arr = root.getJSONArray("rates")
            val list = mutableListOf<CurrencyRate>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    CurrencyRate(
                        o.getString("code"),
                        o.getString("nameUrdu"),
                        o.getDouble("rateInPkr")
                    )
                )
            }
            list to root.optLong("updatedAt", 0L)
        } catch (_: Exception) {
            emptyList<CurrencyRate>() to 0L
        }
    }

    suspend fun fetchPakistanHolidays(year: Int): Pair<List<PublicHoliday>?, String?> =
        withContext(Dispatchers.IO) {
            val body = getString("https://date.nager.at/api/v3/PublicHolidays/$year/PK")
                ?: return@withContext null to null
            try {
                val arr = JSONArray(body)
                val list = mutableListOf<PublicHoliday>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        PublicHoliday(
                            date = o.optString("date", ""),
                            name = o.optString("name", ""),
                            localName = o.optString("localName", o.optString("name", ""))
                        )
                    )
                }
                return@withContext list to body
            } catch (_: Exception) {
                return@withContext null to null
            }
        }

    fun decodeHolidays(json: String): List<PublicHoliday> {
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<PublicHoliday>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    PublicHoliday(
                        date = o.optString("date", ""),
                        name = o.optString("name", ""),
                        localName = o.optString("localName", "")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchGoldSilverFromHamariweb(): GoldSilverRates? = withContext(Dispatchers.IO) {
        val html = getString("https://hamariweb.com/finance/gold_rate/") ?: return@withContext null
        try {
            val clean = html.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ")
            fun findRate(pattern: String): String {
                val m = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE).matcher(clean)
                return if (m.find()) m.group(1)?.trim() ?: "" else ""
            }
            val g24Tola = findRate("24K\\s+Per\\s+Tola\\s+Rs\\.?\\s*([\\d,]+)")
            val g2410g = findRate("24K\\s+Per\\s+10\\s+Gram\\s+Rs\\.?\\s*([\\d,]+)")
            val g22Tola = findRate("22K\\s+Per\\s+Tola\\s+Rs\\.?\\s*([\\d,]+)")
            val g2210g = findRate("22K\\s+Per\\s+10\\s+Gram\\s+Rs\\.?\\s*([\\d,]+)")
            val g21Tola = findRate("21K\\s+Per\\s+Tola\\s+Rs\\.?\\s*([\\d,]+)")
            val g2110g = findRate("21K\\s+Per\\s+10\\s+Gram\\s+Rs\\.?\\s*([\\d,]+)")
            val silverTola = findRate("Silver\\s+(?:Rate\\s+)?(?:Per\\s+)?Tola\\s+Rs\\.?\\s*([\\d,]+)")

            if (g24Tola.isNotEmpty() || g22Tola.isNotEmpty() || g2410g.isNotEmpty()) {
                GoldSilverRates(
                    gold24kTola = if (g24Tola.isNotEmpty()) "Rs. $g24Tola" else "",
                    gold22kTola = if (g22Tola.isNotEmpty()) "Rs. $g22Tola" else "",
                    gold21kTola = if (g21Tola.isNotEmpty()) "Rs. $g21Tola" else "",
                    gold24k10g = if (g2410g.isNotEmpty()) "Rs. $g2410g" else "",
                    gold22k10g = if (g2210g.isNotEmpty()) "Rs. $g2210g" else "",
                    gold21k10g = if (g2110g.isNotEmpty()) "Rs. $g2110g" else "",
                    silverTola = if (silverTola.isNotEmpty()) "Rs. $silverTola" else "",
                    source = "hamariweb.com",
                    note = "تازہ ترین حوالہ جاتی ریٹس",
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchFuelFromHamariweb(): FuelRates? = withContext(Dispatchers.IO) {
        val html = getString("https://hamariweb.com/finance/petrol_price/") ?: return@withContext null
        try {
            val clean = html.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ")
            fun findRate(pattern: String): String {
                val m = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE).matcher(clean)
                return if (m.find()) m.group(1)?.trim() ?: "" else ""
            }
            val petrol = findRate("Petrol\\s+(?:Price\\s+)?Rs\\.?\\s*([\\d]+\\.?\\d*)")
            val diesel = findRate("High\\s+Speed\\s+Diesel\\s+(?:Price\\s+)?Rs\\.?\\s*([\\d]+\\.?\\d*)")
            val kerosene = findRate("Kerosene\\s+Oil\\s+(?:Price\\s+)?Rs\\.?\\s*([\\d]+\\.?\\d*)")
            if (petrol.isNotEmpty() || diesel.isNotEmpty()) {
                FuelRates(
                    petrolPerLitre = if (petrol.isNotEmpty()) "Rs. $petrol" else "",
                    dieselPerLitre = if (diesel.isNotEmpty()) "Rs. $diesel" else "",
                    kerosenePerLitre = if (kerosene.isNotEmpty()) "Rs. $kerosene" else "",
                    source = "hamariweb.com",
                    note = "فی لیٹر قیمت (پاکستان)",
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchPsxIndex(): StockIndexInfo? = withContext(Dispatchers.IO) {
        val html = getString("https://dps.psx.com.pk/") ?: getString("https://www.psx.com.pk/")
            ?: return@withContext null
        try {
            val clean = html.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ")
            val m = Pattern.compile("KSE100\\s+([\\d,]+\\.\\d{2})\\s*([+-]?[\\d,]+\\.\\d{2})?", Pattern.CASE_INSENSITIVE)
                .matcher(clean)
            if (m.find()) {
                StockIndexInfo(
                    indexName = "KSE-100",
                    value = m.group(1) ?: "",
                    change = m.group(2) ?: "",
                    source = "psx.com.pk",
                    note = "پاکستان اسٹاک ایکسچینج",
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
