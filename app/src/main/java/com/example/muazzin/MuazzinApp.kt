package com.example.muazzin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class PrayerScheduleItem(
    val name: String,
    val time: String
)

private val MuazzinLightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    secondary = Color(0xFFB45309),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF)
)

private val MuazzinDarkColors = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    secondary = Color(0xFFFBBF24)
)

object PrayerTimeCalculator {
    fun defaultSchedule(): List<PrayerScheduleItem> = listOf(
        PrayerScheduleItem("Subuh", "04:40"),
        PrayerScheduleItem("Dzuhur", "12:15"),
        PrayerScheduleItem("Ashar", "15:35"),
        PrayerScheduleItem("Maghrib", "18:25"),
        PrayerScheduleItem("Isya", "19:38")
    )
}

@Composable
fun MuazzinTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) MuazzinDarkColors else MuazzinLightColors,
        content = content
    )
}

@Composable
fun MuazzinHomeScreen(
    schedules: List<PrayerScheduleItem> = PrayerTimeCalculator.defaultSchedule()
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Muazzin",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Jadwal salat offline, kiblat, zikir, dan panduan ibadah.",
                style = MaterialTheme.typography.bodyMedium
            )
            schedules.forEach { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                        Text(text = item.time, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}