package com.example.muazzin.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.muazzin.data.CityPreset
import com.example.muazzin.data.GuideStep
import com.example.muazzin.data.ZikirItem
import com.example.muazzin.domain.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val defaultZikirList = listOf(
    ZikirItem(
        title = "Istighfar",
        arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
        latin = "Astaghfirullahal 'azhim",
        translation = "Aku memohon ampun kepada Allah Yang Maha Agung.",
        countLabel = "3x"
    ),
    ZikirItem(
        title = "Tasbih",
        arabic = "سُبْحَانَ اللَّهِ",
        latin = "Subhanallah",
        translation = "Maha Suci Allah.",
        countLabel = "33x"
    ),
    ZikirItem(
        title = "Tahmid",
        arabic = "الْحَمْدُ لِلَّهِ",
        latin = "Alhamdulillah",
        translation = "Segala puji bagi Allah.",
        countLabel = "33x"
    ),
    ZikirItem(
        title = "Takbir",
        arabic = "اللَّهُ أَكْبَرُ",
        latin = "Allahu Akbar",
        translation = "Allah Maha Besar.",
        countLabel = "33x"
    ),
    ZikirItem(
        title = "Tahlil",
        arabic = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
        latin = "Laa ilaaha illallaahu wahdahu laa syariika lah",
        translation = "Tidak ada sesembahan yang berhak disembah selain Allah semata, tiada sekutu bagi-Nya.",
        countLabel = "1x"
    )
)

private val defaultGuideWudu = listOf(
    GuideStep(1, "Niat & Basmalah", "Niat wudu dalam hati dan membaca Bismillah."),
    GuideStep(2, "Mencuci Telapak Tangan", "Basuh kedua telapak tangan hingga pergelangan sebanyak 3 kali."),
    GuideStep(3, "Berkumur & Istinsyaq", "Berkumur dan menghirup air ke hidung lalu mengeluarkannya 3 kali."),
    GuideStep(4, "Membasuh Wajah", "Basuh seluruh wajah dari batas rambut hingga dagu 3 kali."),
    GuideStep(5, "Membasuh Kedua Tangan", "Basuh tangan kanan lalu kiri hingga siku 3 kali."),
    GuideStep(6, "Mengusap Kepala & Telinga", "Usap sebagian/seluruh kepala dilanjutkan kedua telinga 1 kali."),
    GuideStep(7, "Membasuh Kedua Kaki", "Basuh kaki kanan lalu kiri hingga mata kaki 3 kali secara tertib.")
)

private val defaultGuideSalat = listOf(
    GuideStep(1, "Niat & Takbiratul Ihram", "Berdiri menghadap kiblat, niat, lalu mengangkat tangan seraya mengucap Allahu Akbar."),
    GuideStep(2, "Iftitah & Al-Fatihah", "Membaca doa iftitah, surat Al-Fatihah, dan surat pendek."),
    GuideStep(3, "Rukuk", "Membungkuk dengan punggung lurus, kedua tangan di lutut, membaca tasbih rukuk."),
    GuideStep(4, "I'tidal", "Bangkit berdiri tegak seraya membaca Sami'allahu liman hamidah."),
    GuideStep(5, "Sujud & Duduk di Antara Dua Sujud", "Melakukan sujud dengan tujuh anggota badan, duduk sejenak, lalu sujud kedua."),
    GuideStep(6, "Tasyahud & Salam", "Membaca tasyahud akhir, shalawat, lalu menutup salat dengan salam ke kanan dan kiri.")
)

@Composable
fun MuazzinMainScaffold() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCity by remember { mutableStateOf(PrayerTimeCalculator.cityPresets.first()) }
    val tabs = listOf("Jadwal", "Kiblat", "Zikir", "Panduan")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(
                                        color = if (selectedTab == index) EmeraldPrimary else Color.LightGray,
                                        shape = CircleShape
                                    )
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> JadwalScreen(
                    selectedCity = selectedCity,
                    onCitySelected = { selectedCity = it }
                )
                1 -> KiblatScreen(city = selectedCity)
                2 -> ZikirScreen()
                3 -> PanduanScreen()
            }
        }
    }
}

@Composable
private fun JadwalScreen(
    selectedCity: CityPreset,
    onCitySelected: (CityPreset) -> Unit
) {
    val schedules = remember(selectedCity) { PrayerTimeCalculator.calculateToday(selectedCity) }
    val todayLabel = remember {
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Muazzin",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${selectedCity.name} (${selectedCity.zoneLabel}) • $todayLabel",
                        color = EmeraldSoft,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PrayerTimeCalculator.cityPresets) { city ->
                    FilterChip(
                        selected = city == selectedCity,
                        onClick = { onCitySelected(city) },
                        label = { Text(city.name) }
                    )
                }
            }
        }

        items(schedules) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (item.description.isNotEmpty()) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Text(
                        text = item.time,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun KiblatScreen(city: CityPreset) {
    val qiblaDegrees = remember(city) { PrayerTimeCalculator.calculateQiblaDegrees(city) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Arah Kiblat — ${city.name}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = String.format(Locale.US, "%.1f° dari Utara searah jarum jam", qiblaDegrees),
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier.size(240.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f - 12f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(color = EmeraldSoft, radius = radius, center = center)
                drawCircle(
                    color = EmeraldPrimary,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 8f)
                )

                val angleRad = (qiblaDegrees - 90.0) * PI / 180.0
                val endX = center.x + (radius * 0.8f) * cos(angleRad).toFloat()
                val endY = center.y + (radius * 0.8f) * sin(angleRad).toFloat()

                drawLine(
                    color = GoldAccent,
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 10f
                )
                drawCircle(color = EmeraldDark, radius = 12f, center = center)
            }
            Text(
                text = "U",
                fontWeight = FontWeight.Bold,
                color = EmeraldDark,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Arahkan bagian atas ponsel ke Utara untuk mengikuti garis emas menuju Ka'bah.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun ZikirScreen() {
    var counter by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { counter++ },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldSoft)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tasbih Digital",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark
                        )
                        Text(
                            text = "Ketuk kartu ini untuk menghitung",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldDark
                        )
                    }
                    Surface(
                        color = EmeraldPrimary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "$counter",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        items(defaultZikirList) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                        Text(
                            text = item.countLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.arabic,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontSize = 22.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.latin,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = item.translation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun PanduanScreen() {
    var modeWudu by remember { mutableStateOf(true) }
    val list = if (modeWudu) defaultGuideWudu else defaultGuideSalat

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = modeWudu,
                    onClick = { modeWudu = true },
                    label = { Text("Panduan Wudu") }
                )
                FilterChip(
                    selected = !modeWudu,
                    onClick = { modeWudu = false },
                    label = { Text("Panduan Salat") }
                )
            }
        }

        items(list) { step ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(EmeraldPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${step.stepNumber}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = step.detail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}