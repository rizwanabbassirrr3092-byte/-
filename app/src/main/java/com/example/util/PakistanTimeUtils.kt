package com.example.util

import com.example.data.remote.HijriDateInfo
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

object PakistanTimeUtils {
    val PKT_TIMEZONE: TimeZone = TimeZone.getTimeZone("Asia/Karachi")

    val URDU_MONTHS = listOf(
        "جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون",
        "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"
    )

    val URDU_WEEKDAYS = mapOf(
        Calendar.SUNDAY to "اتوار",
        Calendar.MONDAY to "پیر",
        Calendar.TUESDAY to "منگل",
        Calendar.WEDNESDAY to "بدھ",
        Calendar.THURSDAY to "جمعرات",
        Calendar.FRIDAY to "جمعہ",
        Calendar.SATURDAY to "ہفتہ"
    )

    private val HIJRI_MONTHS_URDU = listOf(
        "محرم", "صفر", "ربیع الاول", "ربیع الثانی",
        "جمادی الاول", "جمادی الثانی", "رجب", "شعبان",
        "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ"
    )

    fun currentCalendar(): Calendar = Calendar.getInstance(PKT_TIMEZONE)

    fun currentTimeFormatted(): String {
        val sdf = SimpleDateFormat("hh:mm:ss a", Locale.US)
        sdf.timeZone = PKT_TIMEZONE
        return sdf.format(Date()).replace("AM", "صبح").replace("PM", "شام/رات")
    }

    fun currentShortTime(): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US)
        sdf.timeZone = PKT_TIMEZONE
        return sdf.format(Date())
    }

    fun currentDateUrdu(): String {
        val cal = currentCalendar()
        val weekday = URDU_WEEKDAYS[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = URDU_MONTHS[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$weekday، $day $month ${year}ء"
    }

    fun currentDateIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = PKT_TIMEZONE
        return sdf.format(Date())
    }

    fun formatTimestampUrdu(millis: Long): String {
        if (millis <= 0L) return "ابھی تک اپڈیٹ نہیں ہوا"
        val sdf = SimpleDateFormat("dd/MM/yyyy  hh:mm a", Locale.US)
        sdf.timeZone = PKT_TIMEZONE
        return sdf.format(Date(millis))
    }

    fun monthNameUrdu(month1to12: Int): String {
        val idx = (month1to12 - 1).coerceIn(0, 11)
        return URDU_MONTHS[idx]
    }

    fun formatPkr(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        return "Rs. ${nf.format(amount)}"
    }

    fun formatPkrUrdu(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        return "${nf.format(amount)} روپے"
    }

    fun addMonths(startMonth1to12: Int, startYear: Int, offset: Int): Pair<Int, Int> {
        val total = (startYear * 12 + (startMonth1to12 - 1)) + offset
        val year = total / 12
        val month = (total % 12) + 1
        return month to year
    }

    /**
     * Kuwaity/tabular Hijri fallback conversion when Aladhan API is offline.
     */
    fun fallbackHijriDate(): HijriDateInfo {
        val cal = currentCalendar()
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val m = cal.get(Calendar.MONTH) + 1
        val y = cal.get(Calendar.YEAR)

        var jd = if (y > 1582 || (y == 1582 && m > 10) || (y == 1582 && m == 10 && d > 14)) {
            ((1461 * (y + 4800 + (m - 14) / 12)) / 4 +
                (367 * (m - 2 - 12 * ((m - 14) / 12))) / 12 -
                (3 * ((y + 4900 + (m - 14) / 12) / 100)) / 4 + d - 32075)
        } else {
            367 * y - (7 * (y + 5001 + (m - 9) / 7)) / 4 + (275 * m) / 9 + d + 1729777
        }

        var l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = ((24 * l) / 709).coerceIn(1, 12)
        val hDay = (l - (709 * hMonth) / 24).coerceIn(1, 30)
        val hYear = 30 * n + j - 30
        val weekday = URDU_WEEKDAYS[cal.get(Calendar.DAY_OF_WEEK)] ?: ""

        return HijriDateInfo(
            day = hDay.toString(),
            monthUrdu = HIJRI_MONTHS_URDU[hMonth - 1],
            monthEn = "",
            year = hYear.toString(),
            weekdayUrdu = weekday
        )
    }

    fun hijriMonthToUrdu(monthNumber: Int, fallbackEn: String): String {
        return if (monthNumber in 1..12) HIJRI_MONTHS_URDU[monthNumber - 1] else fallbackEn
    }

    /**
     * Converts "05:40 (PKT)" or "17:42" to 12-hour readable string like "5:42".
     */
    fun to12HourClean(rawTime: String): String {
        val cleaned = rawTime.substringBefore(" ").trim()
        val parts = cleaned.split(":")
        if (parts.size < 2) return cleaned
        val h = parts[0].toIntOrNull() ?: return cleaned
        val m = parts[1].toIntOrNull() ?: return cleaned
        val hour12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return String.format(Locale.US, "%d:%02d", hour12, m)
    }

    /**
     * Computes absolute difference in minutes between two HH:mm strings.
     */
    fun minuteDiff(timeA: String, timeB: String): String {
        val a = parseMinutes(timeA) ?: return "—"
        val b = parseMinutes(timeB) ?: return "—"
        val diff = kotlin.math.abs(a - b)
        return if (diff == 0) "یکساں" else "$diff منٹ"
    }

    private fun parseMinutes(raw: String): Int? {
        val cleaned = raw.substringBefore(" ").trim()
        val parts = cleaned.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return h * 60 + m
    }

    fun formatTemperature(temp: Double): String {
        return "${floor(temp + 0.5).toInt()}°C"
    }
}
