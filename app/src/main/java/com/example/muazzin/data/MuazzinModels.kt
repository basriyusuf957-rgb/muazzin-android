package com.example.muazzin.data

enum class AlarmMode {
    AZAN, VIBRATE, SILENT
}

data class PrayerScheduleItem(
    val name: String,
    val time: String,
    val minutesFromMidnight: Int,
    val alarmMode: AlarmMode = AlarmMode.AZAN
)

data class CityPreset(
    val name: String,
    val zoneLabel: String,
    val utcOffsetHours: Double,
    val latitude: Double,
    val longitude: Double,
    val distanceKmToKaaba: Int
)

data class ZikirItem(
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val countLabel: String,
    val source: String
)

data class GuideStep(
    val stepNumber: Int,
    val title: String,
    val detail: String,
    val reference: String
)
