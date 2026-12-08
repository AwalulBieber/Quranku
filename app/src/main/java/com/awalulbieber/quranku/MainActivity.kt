package com.awalulbieber.quranku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Sage = Color(0xFF78917D)
private val DeepSage = Color(0xFF344C3D)
private val Cream = Color(0xFFF4F5EF)
private val Ink = Color(0xFF26352B)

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
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = DeepSage,
            secondary = Sage,
            background = Cream,
            surface = Color.White,
            onPrimary = Color.White,
            onBackground = Ink
        )
    ) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                    Destination.values().forEach { destination ->
                        val icon = when (destination) {
                            Destination.Home -> Icons.Rounded.Home
                            Destination.Quran -> Icons.Rounded.MenuBook
                            Destination.Audio -> Icons.Rounded.Headphones
                            Destination.Kiblat -> Icons.Rounded.Explore
                            Destination.Lainnya -> Icons.Rounded.GridView
                        }
                        NavigationBarItem(
                            selected = selected == destination,
                            onClick = { selected = destination },
                            icon = { Icon(icon, contentDescription = destination.label) },
                            label = { Text(destination.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DeepSage,
                                indicatorColor = Color(0xFFE2EAE1)
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                Destination.Home -> HomeScreen(Modifier.padding(padding))
                Destination.Quran -> PlaceholderScreen("Al-Qur'an", "Daftar surah akan terhubung ke data resmi Kemenag.")
                Destination.Audio -> PlaceholderScreen("Audio", "Pilih qari dan dengarkan murottal.")
                Destination.Kiblat -> PlaceholderScreen("Kiblat", "Kompas dan panduan arah kiblat.")
                Destination.Lainnya -> PlaceholderScreen("Lainnya", "Bookmark • Riwayat • Doa • Jadwal salat • Pengaturan")
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 4..10 -> "Selamat pagi"
        in 11..14 -> "Selamat siang"
        in 15..17 -> "Selamat sore"
        else -> "Selamat malam"
    }
    Column(
        modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(greeting, color = Sage, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text("Assalamu’alaikum 👋", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Surface(color = DeepSage, shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Quranku", color = Color.White.copy(alpha = .8f), fontSize = 14.sp)
                Text("Temukan ketenangan
bersama Al-Qur’an.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                Text("Mulai membaca hari ini", color = Color(0xFFDDE8DA), fontSize = 13.sp)
            }
        }
        Text("Lanjutkan membaca", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.MenuBook, null, tint = Sage, modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Belum ada bacaan terakhir", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text("Mulai dari surah pilihanmu", color = Sage, fontSize = 12.sp)
                }
            }
        }
        Text("Ayat pilihan hari ini", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Surface(color = Color(0xFFE8EDE5), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Satu langkah kecil untuk lebih dekat dengan Al-Qur’an.", color = DeepSage, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Text("Konten ayat resmi akan dimuat setelah integrasi sumber Kemenag.", color = Sage, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String) {
    Column(
        Modifier.fillMaxSize().background(Cream).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = DeepSage, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(description, color = Sage, fontSize = 14.sp)
    }
}
