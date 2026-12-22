package com.example.muazzin.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.muazzin.data.AlarmMode
import com.example.muazzin.data.CityPreset
import com.example.muazzin.data.GuideStep
import com.example.muazzin.data.ZikirItem
import com.example.muazzin.domain.PrayerTimeCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val zikirByCategory = mapOf(
    "Pagi" to listOf(
        ZikirItem(
            title = "Ayat Kursi",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
            latin = "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm",
            translation = "Allah, tidak ada sesembahan yang berhak disembah selain Dia Yang Hidup kekal.",
            countLabel = "1x",
            source = "HR. Al-Hakim (Sahih)"
        ),
        ZikirItem(
            title = "Sayyidul Istighfar",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ",
            latin = "Allāhumma anta rabbī lā ilāha illā anta",
            translation = "Ya Allah, Engkau adalah Rabbku, tidak ada sesembahan yang berhak disembah selain Engkau.",
            countLabel = "1x",
            source = "HR. Bukhari no. 6306"
        ),
        ZikirItem(
            title = "Zikir Memasuki Pagi",
            arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ",
            latin = "Aṣbaḥnā wa aṣbaḥal-mulku lillāh",
            translation = "Kami telah memasuki waktu pagi dan kerajaan hanya milik Allah.",
            countLabel = "1x",
            source = "HR. Muslim no. 2723"
        )
    ),
    "Petang" to listOf(
        ZikirItem(
            title = "Zikir Memasuki Petang",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ",
            latin = "Amsainā wa amsal-mulku lillāh",
            translation = "Kami telah memasuki waktu petang dan kerajaan hanya milik Allah.",
            countLabel = "1x",
            source = "HR. Muslim no. 2723"
        ),
        ZikirItem(
            title = "Perlindungan Petang",
            arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ",
            latin = "A'ūżu bikalimātillāhit-tāmmāti min syarri mā khalaq",
            translation = "Aku berlindung dengan kalimat Allah yang sempurna dari kejahatan makhluk-Nya.",
            countLabel = "3x",
            source = "HR. Muslim no. 2709"
        )
    ),
    "Setelah Salat" to listOf(
        ZikirItem(
            title = "Istighfar & Salam",
            arabic = "أَسْتَغْفِرُ اللَّهَ • اللَّهُمَّ أَنْتَ السَّلَامُ",
            latin = "Astaghfirullāh (3x). Allāhumma antas-salām.",
            translation = "Aku memohon ampun kepada Allah. Ya Allah, Engkau Maha Sejahtera.",
            countLabel = "3x",
            source = "HR. Muslim no. 591"
        ),
        ZikirItem(
            title = "Tasbih, Tahmid, Takbir",
            arabic = "سُبْحَانَ اللَّهِ • الْحَمْدُ لِلَّهِ • اللَّهُ أَكْبَرُ",
            latin = "Subḥānallāh • Alḥamdulillāh • Allāhu Akbar",
            translation = "Mahasuci Allah, segala puji bagi Allah, Allah Mahabesar.",
            countLabel = "33x",
            source = "HR. Muslim no. 597"
        )
    )
)

private val guideSalat = listOf(
    GuideStep(1, "Takbiratul Ihram", "Menghadap kiblat, mengangkat kedua tangan sejajar bahu atau daun telinga, lalu membaca Allahu Akbar.", "HR. Bukhari & Muslim"),
    GuideStep(2, "Doa Istiftah & Al-Fatihah", "Meletakkan tangan kanan di atas punggung tangan kiri di dada, membaca doa istiftah lalu Al-Fatihah.", "HR. Muslim & Bukhari"),
    GuideStep(3, "Rukuk dengan Tuma'ninah", "Membungkuk hingga punggung lurus sejajar kepala, kedua tangan di lutut, membaca tasbih rukuk.", "HR. Abu Daud"),
    GuideStep(4, "I'tidal & Sujud", "Bangkit membaca Sami'allahu liman hamidah, lalu sujud dengan tujuh anggota badan.", "HR. Bukhari & Muslim")
)

private val guideWudu = listOf(
    GuideStep(1, "Niat & Basmalah", "Berniat dalam hati lalu membaca Bismillah sebelum membasuh kedua telapak tangan 3x.", "HR. Bukhari"),
    GuideStep(2, "Berkumur & Istinsyaq", "Berkumur dan menghirup air ke hidung lalu mengeluarkannya 3x.", "HR. Bukhari & Muslim"),
    GuideStep(3, "Membasuh Wajah & Tangan", "Membasuh seluruh wajah 3x, lalu kedua tangan hingga siku 3x dimulai dari kanan.", "QS. Al-Ma'idah: 6"),
    GuideStep(4, "Mengusap Kepala & Kaki", "Mengusap kepala termasuk telinga 1x, lalu membasuh kedua kaki hingga mata kaki 3x.", "HR. Bukhari & Muslim")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuazzinMainScaffold(
    darkTheme: Boolean,
    onToggleDarkTheme: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCity by remember { mutableStateOf(PrayerTimeCalculator.cityPresets.first()) }
    var method by remember { mutableStateOf("Kemenag RI") }
    var ihtiyatMinutes by remember { mutableIntStateOf(0) }
    var lockLocation by remember { mutableStateOf(false) }
    var preAzanReminder by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }

    val alarmModes = remember {
        mutableStateListOf(
            AlarmMode.AZAN,
            AlarmMode.SILENT,
            AlarmMode.AZAN,
            AlarmMode.AZAN,
            AlarmMode.AZAN,
            AlarmMode.AZAN
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val schedules = remember(selectedCity, ihtiyatMinutes, method) {
        PrayerTimeCalculator.calculateToday(selectedCity, ihtiyatMinutes, method)
    }

    var nowSeconds by remember { mutableIntStateOf(currentSecondsOfDay()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowSeconds = currentSecondsOfDay()
        }
    }

    val nextIndex = remember(schedules, nowSeconds) {
        val nowMin = nowSeconds / 60
        val idx = schedules.indexOfFirst { it.minutesFromMidnight > nowMin }
        if (idx == -1) 0 else idx
    }

    val countdownText = remember(schedules, nextIndex, nowSeconds) {
        val target = schedules[nextIndex]
        var diffSec = target.minutesFromMidnight * 60 - nowSeconds
        if (diffSec < 0) diffSec += 86400
        val h = diffSec / 3600
        val m = (diffSec % 3600) / 60
        val s = diffSec % 60
        String.format(Locale.US, "Dalam %02d:%02d:%02d", h, m, s)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Muazzin",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(onClick = onToggleDarkTheme) {
                        Icon(
                            imageVector = Icons.Rounded.Contrast,
                            contentDescription = "Mode Gelap/Terang",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Pengaturan",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                val navItems = listOf(
                    Triple("Beranda", Icons.Rounded.Home, 0),
                    Triple("Kiblat", Icons.Rounded.Explore, 1),
                    Triple("Zikir", Icons.Outlined.MenuBook, 2),
                    Triple("Panduan", Icons.Rounded.Description, 3)
                )
                navItems.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> BerandaScreen(
                    city = selectedCity,
                    method = method,
                    schedules = schedules,
                    alarmModes = alarmModes,
                    nextIndex = nextIndex,
                    countdownText = countdownText,
                    onSyncClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (lockLocation) "Lokasi dikunci manual"
                                else "Lokasi & jadwal salat diperbarui"
                            )
                        }
                    },
                    onCycleAlarm = { idx ->
                        val nextMode = AlarmMode.entries[(alarmModes[idx].ordinal + 1) % AlarmMode.entries.size]
                        alarmModes[idx] = nextMode
                        val label = when (nextMode) {
                            AlarmMode.AZAN -> "Azan"
                            AlarmMode.VIBRATE -> "Getar"
                            AlarmMode.SILENT -> "Senyap"
                        }
                        scope.launch {
                            snackbarHostState.showSnackbar("${schedules[idx].name}: $label")
                        }
                    }
                )
                1 -> KiblatScreen(city = selectedCity)
                2 -> ZikirScreen(onToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } })
                3 -> PanduanScreen()
            }
        }

        if (showSettings) {
            ModalBottomSheet(
                onDismissRequest = { showSettings = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Pengaturan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text("Zona Waktu / Kota Fallback", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrayerTimeCalculator.cityPresets.take(3).forEach { preset ->
                            FilterChip(
                                selected = preset.name == selectedCity.name,
                                onClick = { selectedCity = preset },
                                label = { Text(preset.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kunci Lokasi Manual")
                        Switch(checked = lockLocation, onCheckedChange = { lockLocation = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pengingat Pra-Azan (10 menit)")
                        Switch(checked = preAzanReminder, onCheckedChange = { preAzanReminder = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Metode Hisab")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Kemenag RI", "Umm al-Qura").forEach { m ->
                                FilterChip(
                                    selected = method == m,
                                    onClick = { method = m },
                                    label = { Text(m, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ihtiyat: ${if (ihtiyatMinutes >= 0) "+$ihtiyatMinutes" else "$ihtiyatMinutes"} mnt")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { ihtiyatMinutes = (ihtiyatMinutes - 1).coerceIn(-3, 3) }) {
                                Text("-")
                            }
                            OutlinedButton(onClick = { ihtiyatMinutes = (ihtiyatMinutes + 1).coerceIn(-3, 3) }) {
                                Text("+")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun BerandaScreen(
    city: CityPreset,
    method: String,
    schedules: List<PrayerScheduleItem>,
    alarmModes: List<AlarmMode>,
    nextIndex: Int,
    countdownText: String,
    onSyncClick: () -> Unit,
    onCycleAlarm: (Int) -> Unit
) {
    val dateLabel = remember {
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date())
    }
    val nextPrayer = schedules[nextIndex]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MuazzinPrimary, MuazzinPrimaryDark)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(160.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        val dome = Path().apply {
                            moveTo(size.width * 0.15f, size.height)
                            lineTo(size.width * 0.15f, size.height * 0.58f)
                            quadraticTo(size.width * 0.5f, size.height * 0.12f, size.width * 0.85f, size.height * 0.58f)
                            lineTo(size.width * 0.85f, size.height)
                        }
                        drawPath(
                            path = dome,
                            color = Color.White.copy(alpha = 0.14f),
                            style = Stroke(width = 3f)
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${city.name} • ${city.zoneLabel}",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    text = dateLabel,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier.clickable(onClick = onSyncClick)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Sinkronkan Lokasi",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MuazzinAccent
                            ) {
                                Text(
                                    text = "Zikir Pagi",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Menuju waktu salat berikutnya",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = nextPrayer.name,
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = countdownText,
                            color = MuazzinCountdownGold,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jadwal Salat Hari Ini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = method,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    schedules.forEachIndexed { idx, item ->
                        val isNext = idx == nextIndex
                        val mode = alarmModes.getOrElse(idx) { AlarmMode.AZAN }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isNext) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isNext) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.time,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = when (mode) {
                                        AlarmMode.AZAN -> Icons.Outlined.NotificationsActive
                                        AlarmMode.VIBRATE -> Icons.Outlined.Vibration
                                        AlarmMode.SILENT -> Icons.Outlined.NotificationsOff
                                    },
                                    contentDescription = "Mode Notifikasi",
                                    tint = if (isNext || mode == AlarmMode.AZAN) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { onCycleAlarm(idx) }
                                )
                            }
                        }
                        if (idx < schedules.lastIndex && !isNext) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        }
                    }

                    Text(
                        text = "Ketuk ikon lonceng untuk beralih mode: Azan → Getar → Senyap",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KiblatScreen(city: CityPreset) {
    val bearing = remember(city) { PrayerTimeCalculator.calculateQiblaDegrees(city) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Arah Kiblat",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f - 10f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(color = MuazzinAccent.copy(alpha = 0.25f), radius = radius * 0.52f, center = center)
                        drawCircle(color = MuazzinPrimary.copy(alpha = 0.14f), radius = radius * 0.35f, center = center)
                        drawCircle(color = Color(0xFFCBD3CE), radius = radius, center = center, style = Stroke(width = 3f))

                        val rad = (bearing - 90.0) * PI / 180.0
                        drawLine(
                            color = MuazzinAccent,
                            start = center,
                            end = Offset(
                                center.x + (radius * 0.85f) * cos(rad).toFloat(),
                                center.y + (radius * 0.85f) * sin(rad).toFloat()
                            ),
                            strokeWidth = 9f
                        )
                        drawCircle(color = MuazzinPrimary, radius = 10f, center = center)
                    }
                    Text("U", fontWeight = FontWeight.Bold, color = MuazzinPrimary, modifier = Modifier.align(Alignment.TopCenter))
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = String.format(Locale.US, "%.0f°", bearing),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Barat Laut • ${city.name} ke Makkah (~${city.distanceKmToKaaba} km)",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Sensor Akurat",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ZikirScreen(onToast: (String) -> Unit) {
    val categories = listOf("Pagi", "Petang", "Setelah Salat")
    var selectedCategory by remember { mutableStateOf("Pagi") }
    var showLatin by remember { mutableStateOf(true) }
    val doneIds = remember { mutableStateListOf<String>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Zikir Sesuai Sunnah",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tampilkan teks Latin", fontSize = 13.sp)
                Switch(checked = showLatin, onCheckedChange = { showLatin = it })
            }
        }

        items(zikirByCategory[selectedCategory].orEmpty()) { item ->
            val key = "$selectedCategory-${item.title}"
            val isDone = doneIds.contains(key)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.title, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MuazzinGoldBadgeBg
                        ) {
                            Text(
                                text = item.countLabel,
                                color = MuazzinGoldBadgeText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.arabic,
                        fontSize = 22.sp,
                        lineHeight = 34.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (showLatin) {
                        Text(
                            text = item.latin,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            color = MuazzinGoldBadgeText
                        )
                    }
                    Text(
                        text = item.translation,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.source, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onToast("Memutar audio ${item.title}") }) {
                                Text("Audio", fontSize = 11.sp)
                            }
                            if (isDone) {
                                Button(
                                    onClick = { doneIds.remove(key) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Selesai", fontSize = 11.sp)
                                }
                            } else {
                                OutlinedButton(onClick = { doneIds.add(key) }) {
                                    Text("Tandai", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanduanScreen() {
    var isSalat by remember { mutableStateOf(true) }
    val steps = if (isSalat) guideSalat else guideWudu

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Panduan Ibadah",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isSalat,
                    onClick = { isSalat = true },
                    label = { Text("Sifat Salat Nabi ﷺ") }
                )
                FilterChip(
                    selected = !isSalat,
                    onClick = { isSalat = false },
                    label = { Text("Tata Cara Wudu") }
                )
            }
        }

        items(steps) { step ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${step.stepNumber}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(step.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(step.detail, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = step.reference,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun currentSecondsOfDay(): Int {
    val cal = Calendar.getInstance()
    return cal.get(Calendar.HOUR_OF_DAY) * 3600 +
        cal.get(Calendar.MINUTE) * 60 +
        cal.get(Calendar.SECOND)
}
