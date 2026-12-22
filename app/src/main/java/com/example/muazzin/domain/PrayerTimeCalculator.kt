package com.example.muazzin.domain

import com.example.muazzin.data.CityPreset
import com.example.muazzin.data.PrayerScheduleItem
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {
    val cityPresets = listOf(
        CityPreset("Mamuju", "WITA", 8.0, -2.6770, 118.8886),
        CityPreset("Polewali Mandar", "WITA", 8.0, -3.4139, 119.3435),
        CityPreset("Makassar", "WITA", 8.0, -5.1477, 119.4327),
        CityPreset("Palu", "WITA", 8.0, -0.9003, 119.8780),
        CityPreset("Jakarta", "WIB", 7.0, -6.2088, 106.8456)
    )

    private const val KAABA_LAT = 21.4225
    private const val KAABA_LON = 39.8262

    fun calculateToday(city: CityPreset): List<PrayerScheduleItem> {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (decl, eqTime) = sunPosition(jd)

        val fajrAngle = -20.0
        val ishaAngle = -18.0
        val sunriseAngle = -0.833

        val dhuhr = 12.0 + city.utcOffsetHours - city.longitude / 15.0 - eqTime
        val sunrise = dhuhr - hourAngle(sunriseAngle, city.latitude, decl) / 15.0
        val sunset = dhuhr + hourAngle(sunriseAngle, city.latitude, decl) / 15.0
        val fajr = dhuhr - hourAngle(fajrAngle, city.latitude, decl) / 15.0
        val isha = dhuhr + hourAngle(ishaAngle, city.latitude, decl) / 15.0
        val asr = dhuhr + asrHourAngle(1.0, city.latitude, decl) / 15.0

        val ihtiyat = 2.0 / 60.0

        return listOf(
            PrayerScheduleItem("Subuh", formatHour(fajr + ihtiyat), "Fajar shadiq"),
            PrayerScheduleItem("Terbit", formatHour(sunrise), "Waktu syuruq"),
            PrayerScheduleItem("Dzuhur", formatHour(dhuhr + ihtiyat), "Tengah hari"),
            PrayerScheduleItem("Ashar", formatHour(asr + ihtiyat), "Mazhab Syafi'i"),
            PrayerScheduleItem("Maghrib", formatHour(sunset + ihtiyat), "Matahari terbenam"),
            PrayerScheduleItem("Isya", formatHour(isha + ihtiyat), "Malam")
        )
    }

    fun calculateQiblaDegrees(city: CityPreset): Double {
        val lat1 = city.latitude.toRad()
        val lon1 = city.longitude.toRad()
        val lat2 = KAABA_LAT.toRad()
        val lon2 = KAABA_LON.toRad()
        val dLon = lon2 - lon1

        val y = sin(dLon)
        val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(dLon)
        val bearing = atan2(y, x).toDeg()
        return (bearing + 360.0) % 360.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d).toRad()
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(g) + 0.020 * sin(2 * g)).toRad()
        val e = (23.439 - 0.00000036 * d).toRad()

        val ra = atan2(cos(e) * sin(l), cos(l)).toDeg() / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = asin(sin(e) * sin(l)).toDeg()
        return decl to eqTime
    }

    private fun hourAngle(angleDeg: Double, latDeg: Double, declDeg: Double): Double {
        val num = sin(angleDeg.toRad()) - sin(latDeg.toRad()) * sin(declDeg.toRad())
        val den = cos(latDeg.toRad()) * cos(declDeg.toRad())
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        return acos(ratio).toDeg()
    }

    private fun asrHourAngle(factor: Double, latDeg: Double, declDeg: Double): Double {
        val angle = -atan(1.0 / (factor + tan(abs(latDeg - declDeg).toRad()))).toDeg()
        return hourAngle(angle, latDeg, declDeg)
    }

    private fun formatHour(hourValue: Double): String {
        val normalized = fixHour(hourValue + 0.5 / 60.0)
        val h = floor(normalized).toInt()
        val m = floor((normalized - h) * 60.0).toInt()
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(h: Double): Double = (h % 24.0 + 24.0) % 24.0
    private fun Double.toRad(): Double = this * PI / 180.0
    private fun Double.toDeg(): Double = this * 180.0 / PI
}