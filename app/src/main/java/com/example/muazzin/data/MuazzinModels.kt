package com.example.muazzin.data

data class PrayerScheduleItem(
    val name: String,
    val time: String,
    val description: String = ""
)

data class CityPreset(
    val name: String,
    val zoneLabel: String,
    val utcOffsetHours: Double,
    val latitude: Double,
    val longitude: Double
)

data class ZikirItem(
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val countLabel: String
)

data class GuideStep(
    val stepNumber: Int,
    val title: String,
    val detail: String
)