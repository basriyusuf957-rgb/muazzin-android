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
        CityPreset("Mamuju", "WITA (UTC+8)", 8.0, -2.6770, 118.8886, 8980),
        CityPreset("Jakarta", "WIB (UTC+7)", 7.0, -6.2088, 106.8456, 7920),
        CityPreset("Makassar", "WITA (UTC+8)", 8.0, -5.1477, 119.4327, 9120),
        CityPreset("Jayapura", "WIT (UTC+9)", 9.0, -2.5337, 140.7181, 10500)
    )

    private const val KAABA_LAT = 21.4225
    private const val KAABA_LON = 39.8262

    fun calculateToday(
        city: CityPreset,
        ihtiyatMinutes: Int = 0,
        method: String = "Kemenag RI"
    ): List<PrayerScheduleItem> {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (decl, eqTime) = sunPosition(jd)

        val fajrAngle = if (method == "Umm al-Qura") -18.5 else -20.0
        val ishaAngle = -18.0
        val sunriseAngle = -0.833

        val dhuhr = 12.0 + city.utcOffsetHours - city.longitude / 15.0 - eqTime
        val sunrise = dhuhr - hourAngle(sunriseAngle, city.latitude, decl) / 15.0
        val sunset = dhuhr + hourAngle(sunriseAngle, city.latitude, decl) / 15.0
        val fajr = dhuhr - hourAngle(fajrAngle, city.latitude, decl) / 15.0
        val isha = if (method == "Umm al-Qura") {
            sunset + 1.5
        } else {
            dhuhr + hourAngle(ishaAngle, city.latitude, decl) / 15.0
        }
        val asr = dhuhr + asrHourAngle(1.0, city.latitude, decl) / 15.0

        return listOf(
            buildItem("Subuh", fajr, ihtiyatMinutes),
            buildItem("Syuruq", sunrise, 0),
            buildItem("Dzuhur", dhuhr, ihtiyatMinutes),
            buildItem("Ashar", asr, ihtiyatMinutes),
            buildItem("Maghrib", sunset, ihtiyatMinutes),
            buildItem("Isya", isha, ihtiyatMinutes)
        )
    }

    private fun buildItem(name: String, rawHour: Double, offsetMin: Int): PrayerScheduleItem {
        val normalized = fixHour(rawHour + 0.5 / 60.0)
        val baseMin = floor(normalized * 60.0).toInt()
        val totalMin = ((baseMin + offsetMin) % 1440 + 1440) % 1440
        val h = totalMin / 60
        val m = totalMin % 60
        return PrayerScheduleItem(
            name = name,
            time = String.format(Locale.US, "%02d:%02d", h, m),
            minutesFromMidnight = totalMin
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
        return (atan2(y, x).toDeg() + 360.0) % 360.0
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
        // Sudut matahari saat panjang bayangan = factor + bayangan saat zawal
        val cotLatDecl = tan(abs(latDeg - declDeg).toRad())
        val sunAltDeg = atan(1.0 / (factor + cotLatDecl)).toDeg()
        return hourAngle(sunAltDeg, latDeg, declDeg)
    }

    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(h: Double): Double = (h % 24.0 + 24.0) % 24.0
    private fun Double.toRad(): Double = this * PI / 180.0
    private fun Double.toDeg(): Double = this * 180.0 / PI
}
