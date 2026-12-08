package com.awalulbieber.quranku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

private val Sage = Color(0xFF819987)
private val DeepSage = Color(0xFF344C3D)
private val Cream = Color(0xFFF3F5EF)
private val Ink = Color(0xFF26352B)
private val PaleSage = Color(0xFFE5ECE4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QurankuApp() }
    }
}

private enum class Destination(val label: String) {
    Home("Home"), Quran("Quran"), Audio("Audio"), Kiblat("Kiblat"), Lainnya("Lainnya")
}

@Composable
private fun QurankuApp() {
    var selected by remember { mutableStateOf(Destination.Home) }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = DeepSage,
        secondary = Sage,
        background = Cream,
        surface = Color.White,
        onPrimary = Color.White,
        onBackground = Ink
    )) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                Box(
                    Modifier.fillMaxWidth().background(Cream).navigationBarsPadding()
                        .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingGlassNavigation(selected = selected, onSelect = { selected = it })
                }
            }
        ) { padding ->
            when (selected) {
                Destination.Home -> HomeScreen(Modifier.padding(padding))
                Destination.Quran -> QuranScreen()
                Destination.Audio -> PlaceholderScreen("Audio", "Pilih qari dan dengarkan murottal.")
                Destination.Kiblat -> PlaceholderScreen("Kiblat", "Kompas dan panduan arah kiblat.")
                Destination.Lainnya -> PlaceholderScreen("Lainnya", "Bookmark • Riwayat • Doa • Jadwal salat • Pengaturan")
            }
        }
    }
}

@Composable
private fun FloatingGlassNavigation(
    selected: Destination,
    onSelect: (Destination) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(30.dp)),
        shape = RoundedCornerShape(30.dp),
        color = Color.White.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, Color.White),
        tonalElevation = 5.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Destination.values().forEach { destination ->
                val active = selected == destination
                val icon = when (destination) {
                    Destination.Home -> Icons.Rounded.Home
                    Destination.Quran -> Icons.Rounded.MenuBook
                    Destination.Audio -> Icons.Rounded.Headphones
                    Destination.Kiblat -> Icons.Rounded.Explore
                    Destination.Lainnya -> Icons.Rounded.GridView
                }
                val tint by animateColorAsState(
                    if (active) DeepSage else Sage.copy(alpha = 0.78f),
                    label = "navigationTint"
                )
                val itemWidth by animateDpAsState(
                    if (active) 88.dp else 53.dp,
                    label = "navigationWidth"
                )
                Surface(
                    onClick = { onSelect(destination) },
                    modifier = Modifier.width(itemWidth).height(48.dp).animateContentSize(),
                    shape = CircleShape,
                    color = if (active) PaleSage else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = destination.label, tint = tint, modifier = Modifier.size(21.dp))
                        if (active) {
                            Spacer(Modifier.width(5.dp))
                            Text(destination.label, color = DeepSage, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 4..10 -> "Selamat pagi"
        in 11..14 -> "Selamat siang"
        in 15..17 -> "Selamat sore"
        else -> "Selamat malam"
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(greeting, color = Sage, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("Assalamu’alaikum 👋", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(44.dp), shadowElevation = 3.dp) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Person, contentDescription = "Profil", tint = DeepSage)
                }
            }
        }

        Surface(
            color = DeepSage,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 5.dp
        ) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Color(0xFFDDE8DA), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("QURANKU", color = Color(0xFFDDE8DA), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                Text("Temukan ketenangan\nbersama Al-Qur’an.", color = Color.White, fontSize = 25.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold)
                Text("Satu halaman hari ini, langkah kecil menuju kebaikan.", color = Color.White.copy(alpha = .78f), fontSize = 12.sp)
            }
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(23.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, PaleSage)
        ) {
            Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFFFFF0D9), shape = CircleShape, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFE49A45), modifier = Modifier.size(27.dp))
                    }
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Fire Streak", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Mulai perjalanan membaca 1 halaman per hari", color = Sage, fontSize = 11.sp)
                }
                Text("0 hari", color = DeepSage, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        SectionHeading("Lanjutkan membaca", "Terakhir dibaca")
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(23.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, PaleSage)
        ) {
            Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = PaleSage, shape = RoundedCornerShape(16.dp), modifier = Modifier.size(52.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = DeepSage, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Belum ada bacaan terakhir", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Mulai dari surah pilihanmu", color = Sage, fontSize = 11.sp)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Sage)
            }
        }

        SectionHeading("Ayat pilihan hari ini", "Inspirasi harian")
        Surface(
            color = Color(0xFFE8EEE6),
            shape = RoundedCornerShape(23.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = Sage, modifier = Modifier.size(24.dp))
                Text("Satu langkah kecil untuk lebih dekat dengan Al-Qur’an.", color = DeepSage, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Ayat resmi dari Kemenag akan ditampilkan setelah integrasi API.", color = Sage, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Sage, fontSize = 11.sp)
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String) {
    Column(
        Modifier.fillMaxSize().background(Cream).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = PaleSage, shape = CircleShape, modifier = Modifier.size(72.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = DeepSage, modifier = Modifier.size(32.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(title, color = DeepSage, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(description, color = Sage, fontSize = 14.sp)
    }
}


@Composable
private fun QuranScreen() {
    var spreadMode by remember { mutableStateOf(2) }
    var selectedTab by remember { mutableStateOf("Surah") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Al-Qur’an", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Mushaf Standar Indonesia", color = Sage, fontSize = 12.sp)
            }
            Surface(color = Color.White, shape = CircleShape, modifier = Modifier.size(44.dp), shadowElevation = 2.dp) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Search, contentDescription = "Cari surah", tint = DeepSage) }
            }
        }
        Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(5.dp)) {
            listOf("Surah", "Juz").forEach { tab ->
                val active = selectedTab == tab
                Surface(onClick = { selectedTab = tab }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), color = if (active) DeepSage else Color.Transparent) {
                    Text(tab, modifier = Modifier.padding(vertical = 11.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = if (active) Color.White else Sage, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        Text("Tampilan Mushaf", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().background(PaleSage, RoundedCornerShape(16.dp)).padding(5.dp)) {
            listOf(1, 2).forEach { mode ->
                val active = spreadMode == mode
                Surface(onClick = { spreadMode = mode }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = if (active) Color.White else Color.Transparent, shadowElevation = if (active) 2.dp else 0.dp) {
                    Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (mode == 1) Icons.Rounded.Description else Icons.Rounded.MenuBook, null, tint = DeepSage, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("$mode halaman", color = DeepSage, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        if (selectedTab == "Surah") {
            Text("Daftar surah", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            DataNotice("Data surah resmi sedang disiapkan", "Daftar 114 surah akan dimuat dari layanan Qur’an Kemenag setelah akses API resmi tersedia.")
        } else {
            DataNotice("Indeks 30 juz", "Informasi juz akan disinkronkan bersama data resmi Kemenag.")
        }
        Text("Pratinjau pembaca", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(spreadMode) {
                Surface(modifier = Modifier.weight(1f).height(220.dp), color = Color(0xFFFFFEFA), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFFD9DFD4)), shadowElevation = 2.dp) {
                    Column(Modifier.padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("QURANKU", color = Sage, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(12.dp))
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = PaleSage, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Halaman Mushaf", color = DeepSage, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text("Teks Arab, latin, dan terjemahan resmi Kemenag akan tampil di sini.", color = Sage, fontSize = 8.sp, lineHeight = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        }
        Text("Mode $spreadMode halaman dipilih. Pengaturan ini nantinya juga tersedia di menu Pengaturan.", color = Sage, fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun DataNotice(title: String, description: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, PaleSage)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = Sage, modifier = Modifier.size(28.dp))
            Text(title, color = DeepSage, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(description, color = Sage, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}
