package com.example.data.remote

data class PrayerTimings(
    val fajr: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val sunrise: String = ""
)

data class HijriDateInfo(
    val day: String,
    val monthUrdu: String,
    val monthEn: String,
    val year: String,
    val weekdayUrdu: String = ""
) {
    fun formattedUrdu(): String = "$day $monthUrdu $year ہجری"
}

data class PrayerBundle(
    val hanafi: PrayerTimings,
    val jafari: PrayerTimings,
    val hijri: HijriDateInfo,
    val source: String,
    val isFallback: Boolean,
    val updatedAt: Long
)

data class CityCoord(
    val id: String,
    val nameUrdu: String,
    val latitude: Double,
    val longitude: Double
) {
    companion object {
        val KARACHI = CityCoord("karachi", "کراچی", 24.8607, 67.0011)
        val HYDERABAD = CityCoord("hyderabad", "حیدرآباد", 25.3960, 68.3578)
        val KOTRI = CityCoord("kotri", "کوٹری", 25.3650, 68.3120)
        val ALL = listOf(HYDERABAD, KOTRI, KARACHI)
    }
}

data class DailyForecast(
    val date: String,
    val maxTemp: Double,
    val minTemp: Double,
    val rainProbability: Int,
    val weatherCode: Int,
    val conditionUrdu: String
)

data class CityWeather(
    val cityId: String,
    val cityNameUrdu: String,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val weatherCode: Int,
    val conditionUrdu: String,
    val daily: List<DailyForecast>,
    val source: String = "Open-Meteo (مفت)",
    val updatedAt: Long = System.currentTimeMillis()
)

data class CurrencyRate(
    val code: String,
    val nameUrdu: String,
    val rateInPkr: Double
)

data class PublicHoliday(
    val date: String,
    val name: String,
    val localName: String
)

data class GoldSilverRates(
    val gold24kTola: String = "",
    val gold22kTola: String = "",
    val gold21kTola: String = "",
    val gold24k10g: String = "",
    val gold22k10g: String = "",
    val gold21k10g: String = "",
    val silverTola: String = "",
    val silver10g: String = "",
    val source: String = "hamariweb.com",
    val note: String = "",
    val updatedAt: Long = 0L
)

data class FuelRates(
    val petrolPerLitre: String = "",
    val dieselPerLitre: String = "",
    val kerosenePerLitre: String = "",
    val source: String = "hamariweb.com",
    val note: String = "",
    val updatedAt: Long = 0L
)

data class StockIndexInfo(
    val indexName: String = "KSE-100",
    val value: String = "",
    val change: String = "",
    val source: String = "psx.com.pk",
    val note: String = "",
    val updatedAt: Long = 0L
)

data class BusinessInfoBundle(
    val currencyRates: List<CurrencyRate> = emptyList(),
    val currencySource: String = "open.er-api.com",
    val currencyUpdatedAt: Long = 0L,
    val holidays: List<PublicHoliday> = emptyList(),
    val holidaysSource: String = "Nager.Date API",
    val goldSilver: GoldSilverRates = GoldSilverRates(),
    val fuel: FuelRates = FuelRates(),
    val stock: StockIndexInfo = StockIndexInfo(),
    val lastSyncError: String = ""
)
