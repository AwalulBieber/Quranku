package com.awalulbieber.quranku

import android.os.Bundle
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.DisposableEffect
import com.awalulbieber.quranku.data.ChapterDto
import com.awalulbieber.quranku.data.QuranApi
import com.awalulbieber.quranku.data.VerseDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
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
                Destination.Lainnya -> MoreScreen()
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
private fun MoreScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("quranku_reading", android.content.Context.MODE_PRIVATE) }
    var count by remember { mutableIntStateOf(prefs.getStringSet("bookmarked_verses", emptySet())?.size ?: 0) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Lainnya", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Bookmark ayat", color = DeepSage, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(count.toString() + " ayat tersimpan", color = Sage)
        DataNotice("Koleksi Quranku", "Bookmark ayat yang kamu simpan akan tersedia di bagian ini.")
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
    var surahs by remember { mutableStateOf<List<ChapterDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var reloadKey by remember { mutableIntStateOf(0) }
    var selectedChapter by remember { mutableStateOf<ChapterDto?>(null) }

    LaunchedEffect(reloadKey) {
        try {
            loading = true
            error = null
            val response = withContext(Dispatchers.IO) { QuranApi.service.getChapters() }
            surahs = response.chapters.sortedBy { it.id }
            if (surahs.size != 114) error = "Data surah belum lengkap. Coba muat ulang."
        } catch (exception: Exception) {
            error = "Belum bisa memuat daftar surah. Periksa koneksi internet lalu coba lagi."
        } finally {
            loading = false
        }
    }

    val filteredSurahs = surahs.filter {
        it.nameSimple.contains(searchQuery, ignoreCase = true) ||
            it.translatedName.name.contains(searchQuery, ignoreCase = true) ||
            it.id.toString() == searchQuery.trim()
    }

    if (selectedChapter != null) {
        SurahReaderScreen(
            chapter = selectedChapter!!,
            spreadMode = spreadMode,
            onSpreadModeChange = { spreadMode = it },
            onBack = { selectedChapter = null }
        )
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Al-Qur’an", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("114 surah • Quran Foundation", color = Sage, fontSize = 12.sp)
            }
            Surface(color = Color.White, shape = CircleShape, modifier = Modifier.size(44.dp), shadowElevation = 2.dp) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = "Al-Qur’an", tint = DeepSage)
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Cari nama atau nomor surah…", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Sage) },
            shape = RoundedCornerShape(17.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Sage,
                unfocusedBorderColor = PaleSage,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(5.dp)) {
            listOf("Surah", "Juz").forEach { tab ->
                val active = selectedTab == tab
                Surface(
                    onClick = { selectedTab = tab },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) DeepSage else Color.Transparent
                ) {
                    Text(tab, modifier = Modifier.padding(vertical = 11.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = if (active) Color.White else Sage,
                        fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        if (selectedTab == "Surah") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Daftar surah", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(if (loading) "Memuat…" else "${filteredSurahs.size} surah", color = Sage, fontSize = 11.sp)
            }
            when {
                loading -> DataNotice("Mengambil data Al-Qur’an", "Daftar surah sedang dimuat dari server Quranku.")
                error != null -> {
                    DataNotice("Gagal memuat data", error!!)
                    Surface(onClick = { reloadKey++ }, color = DeepSage, shape = RoundedCornerShape(14.dp)) {
                        Text("Coba muat ulang", color = Color.White, modifier = Modifier.padding(14.dp), fontSize = 12.sp)
                    }
                }
                filteredSurahs.isEmpty() -> DataNotice("Surah tidak ditemukan", "Coba kata kunci atau nomor surah yang berbeda.")
                else -> filteredSurahs.forEach { surah ->
                    Surface(
                        onClick = { selectedChapter = surah },
                        color = Color.White,
                        shape = RoundedCornerShape(19.dp),
                        border = BorderStroke(1.dp, PaleSage),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = PaleSage, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(surah.id.toString(), color = DeepSage, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(surah.nameSimple, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("${surah.translatedName.name} • ${surah.versesCount} ayat", color = Sage, fontSize = 11.sp)
                                Text(if (surah.revelationPlace == "makkah") "Makkiyah" else "Madaniyah", color = Sage.copy(alpha = .85f), fontSize = 10.sp)
                            }
                            Text(surah.nameArabic, color = DeepSage, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.width(5.dp))
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Baca surah", tint = Sage)
                        }
                    }
                }
            }
        } else {
            DataNotice("Indeks 30 juz", "Daftar juz akan disambungkan setelah halaman baca selesai.")
        }

        Text("Tampilan Mushaf", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().background(PaleSage, RoundedCornerShape(16.dp)).padding(5.dp)) {
            listOf(1, 2).forEach { mode ->
                val active = spreadMode == mode
                Surface(onClick = { spreadMode = mode }, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp), color = if (active) Color.White else Color.Transparent,
                    shadowElevation = if (active) 2.dp else 0.dp) {
                    Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (mode == 1) Icons.Rounded.Description else Icons.Rounded.MenuBook, null, tint = DeepSage, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("$mode halaman", color = DeepSage, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Text("Pilih surah untuk mulai membaca.", color = Sage, fontSize = 11.sp)
    }
}

@Composable
private fun SurahReaderScreen(
    chapter: ChapterDto,
    spreadMode: Int,
    onSpreadModeChange: (Int) -> Unit,
    onBack: () -> Unit
) {
    var verses by remember(chapter.id) { mutableStateOf<List<VerseDto>>(emptyList()) }
    var loading by remember(chapter.id) { mutableStateOf(true) }
    var error by remember(chapter.id) { mutableStateOf<String?>(null) }
    var reloadKey by remember(chapter.id) { mutableIntStateOf(0) }
    var showLatin by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("quranku_reading", android.content.Context.MODE_PRIVATE) }
    var pageAnimationEnabled by remember { mutableStateOf(prefs.getBoolean("page_animation", true)) }
    var pageSoundEnabled by remember { mutableStateOf(prefs.getBoolean("page_sound", false)) }
    val pageTone = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 28) }
    DisposableEffect(pageTone) {
        onDispose { pageTone.release() }
    }
    var currentPage by remember(chapter.id) { mutableIntStateOf(prefs.getInt("page_${chapter.id}", 0)) }
    var pageDirection by remember { mutableIntStateOf(1) }

    LaunchedEffect(chapter.id, reloadKey) {
        try {
            loading = true
            error = null
            val response = withContext(Dispatchers.IO) { QuranApi.service.getVerses(chapter.id) }
            verses = response.verses.sortedBy { it.verseNumber }
            if (verses.size != chapter.versesCount) error = "Sebagian ayat belum berhasil dimuat. Coba muat ulang."
        } catch (exception: Exception) {
            error = "Ayat belum bisa dimuat. Periksa koneksi internet."
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Kembali", tint = DeepSage) }
            Column(Modifier.weight(1f)) {
                Text(chapter.nameSimple, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("${chapter.translatedName.name} • ${chapter.versesCount} ayat", color = Sage, fontSize = 11.sp)
            }
            IconButton(onClick = { reloadKey++ }) { Icon(Icons.Rounded.Refresh, contentDescription = "Muat ulang", tint = DeepSage) }
        }

        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = showLatin, onClick = { showLatin = !showLatin }, label = { Text("Latin") })
            FilterChip(selected = showTranslation, onClick = { showTranslation = !showTranslation }, label = { Text("Terjemahan") })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                selected = pageAnimationEnabled,
                onClick = {
                    pageAnimationEnabled = !pageAnimationEnabled
                    prefs.edit().putBoolean("page_animation", pageAnimationEnabled).apply()
                },
                label = { Text("Animasi") },
                leadingIcon = { Icon(Icons.Rounded.AutoAwesomeMotion, null, modifier = Modifier.size(16.dp)) }
            )
            FilterChip(
                selected = pageSoundEnabled,
                onClick = {
                    pageSoundEnabled = !pageSoundEnabled
                    prefs.edit().putBoolean("page_sound", pageSoundEnabled).apply()
                },
                label = { Text("Suara") },
                leadingIcon = { Icon(if (pageSoundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff, null, modifier = Modifier.size(16.dp)) }
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { onSpreadModeChange(if (spreadMode == 1) 2 else 1) }) {
                Text("${spreadMode} halaman", color = DeepSage, fontSize = 11.sp)
            }
        }

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Sage)
            }
            error != null && verses.isEmpty() -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                DataNotice("Gagal memuat ayat", error!!)
                Button(onClick = { reloadKey++ }) { Text("Coba lagi") }
            }
            else -> {
                val pages = remember(verses) { verses.groupBy { it.pageNumber }.toSortedMap().toList() }
                val pagesPerSpread = if (spreadMode == 2) 2 else 1
                val spreadStart = (currentPage / pagesPerSpread) * pagesPerSpread
                val spreadCount = (pages.size + pagesPerSpread - 1) / pagesPerSpread
                LaunchedEffect(pages.size) {
                    if (pages.isNotEmpty() && currentPage >= pages.size) {
                        currentPage = pages.lastIndex
                        prefs.edit().putInt("page_${chapter.id}", currentPage).apply()
                    }
                }
                fun movePage(direction: Int) {
                    val next = (spreadStart + direction * pagesPerSpread).coerceIn(0, (pages.size - 1).coerceAtLeast(0))
                    if (next != currentPage) {
                        pageDirection = direction
                        if (pageSoundEnabled) {
                            pageTone.startTone(ToneGenerator.TONE_PROP_BEEP2, 65)
                        }
                        currentPage = next
                        prefs.edit().putInt("page_${chapter.id}", next).apply()
                    }
                }
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val firstPageNumber = pages.getOrNull(spreadStart)?.first
                    val secondPageNumber = if (pagesPerSpread == 2) pages.getOrNull(spreadStart + 1)?.first else null
                    Text(
                        if (secondPageNumber != null) "Halaman Mushaf $firstPageNumber–$secondPageNumber"
                        else "Halaman Mushaf ${firstPageNumber ?: "—"}",
                        color = Sage, fontSize = 11.sp
                    )
                    AnimatedContent(
                        targetState = spreadStart,
                        transitionSpec = {
                            if (pageAnimationEnabled) {
                                fadeIn(animationSpec = tween(520)) togetherWith
                                    fadeOut(animationSpec = tween(360))
                            } else {
                                fadeIn(animationSpec = tween(1)) togetherWith fadeOut(animationSpec = tween(1))
                            }
                        },
                        label = "mushafSpreadTurn",
                        modifier = Modifier.weight(1f).pointerInput(spreadStart, spreadCount, pagesPerSpread) {
                            var dragTotal = 0f
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { _, amount -> dragTotal += amount },
                                onDragEnd = {
                                    if (dragTotal < -65f) movePage(1)
                                    else if (dragTotal > 65f) movePage(-1)
                                    dragTotal = 0f
                                },
                                onDragCancel = { dragTotal = 0f }
                            )
                        }
                    ) { spreadIndex ->
                        val pageRotation by transition.animateFloat(
                            transitionSpec = { tween(durationMillis = if (pageAnimationEnabled) 520 else 1) },
                            label = "mushaf3dPageRotation"
                        ) { state ->
                            if (!pageAnimationEnabled || state == EnterExitState.Visible) 0f
                            else if (pageDirection > 0) -82f else 82f
                        }
                        val pageFlipModifier = Modifier.fillMaxSize().graphicsLayer {
                            rotationY = pageRotation
                            cameraDistance = 18 * density
                            transformOrigin = TransformOrigin(if (pageDirection > 0) 0f else 1f, 0.5f)
                            shadowElevation = (kotlin.math.abs(pageRotation) / 82f) * 18f
                        }
                        if (pagesPerSpread == 1) {
                            val page = pages.getOrNull(spreadIndex)
                            MushafPageCard(
                                chapter = chapter,
                                pageNumber = page?.first,
                                pageVerses = page?.second.orEmpty(),
                                isFirstPage = spreadIndex == 0,
                                showLatin = showLatin,
                                showTranslation = showTranslation,
                                compact = false,
                                modifier = pageFlipModifier
                            )
                        } else {
                            Row(
                                pageFlipModifier,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                repeat(2) { offset ->
                                    val index = spreadIndex + offset
                                    val page = pages.getOrNull(index)
                                    MushafPageCard(
                                        chapter = chapter,
                                        pageNumber = page?.first,
                                        pageVerses = page?.second.orEmpty(),
                                        isFirstPage = index == 0,
                                        showLatin = showLatin,
                                        showTranslation = showTranslation,
                                        compact = true,
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(enabled = spreadStart > 0, onClick = { movePage(-1) }) {
                            Icon(Icons.Rounded.ChevronLeft, null)
                            Text("Sebelumnya")
                        }
                        Text("${(spreadStart / pagesPerSpread) + 1}/$spreadCount", color = DeepSage, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Button(enabled = spreadStart + pagesPerSpread < pages.size, onClick = { movePage(1) }) {
                            Text("Berikutnya")
                            Icon(Icons.Rounded.ChevronRight, null)
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun MushafPageCard(
    chapter: ChapterDto,
    pageNumber: Int?,
    pageVerses: List<VerseDto>,
    isFirstPage: Boolean,
    showLatin: Boolean,
    showTranslation: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.background(Color(0xFFFFFEF8), RoundedCornerShape(if (compact) 12.dp else 18.dp))
            .padding(horizontal = if (compact) 7.dp else 15.dp, vertical = if (compact) 8.dp else 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 12.dp)
    ) {
        if (isFirstPage) {
            Column(Modifier.fillMaxWidth().padding(bottom = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(chapter.nameArabic, color = DeepSage, fontSize = if (compact) 17.sp else 27.sp, fontWeight = FontWeight.Medium)
                Text("${chapter.nameSimple} • ${chapter.versesCount} AYAT", color = Sage, fontSize = if (compact) 7.sp else 10.sp)
            }
            if (chapter.id != 1 && chapter.id != 9) {
                Text(
                    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = DeepSage,
                    fontSize = if (compact) 14.sp else 23.sp
                )
            }
        }
        pageVerses.forEach { verse ->
            Column(
                Modifier.fillMaxWidth().padding(vertical = if (compact) 2.dp else 5.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("۞ ${verse.verseNumber}", color = Sage, fontSize = if (compact) 8.sp else 11.sp, fontWeight = FontWeight.Bold)
                    Text("Juz ${verse.juzNumber}", color = Sage, fontSize = if (compact) 7.sp else 10.sp)
                }
                Text(
                    verse.arabic.orEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    color = Ink,
                    fontSize = if (compact) 17.sp else 29.sp,
                    lineHeight = if (compact) 29.sp else 48.sp
                )
                if (showLatin && verse.transliteration().isNotBlank()) {
                    Text(
                        verse.transliteration(),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = Sage,
                        fontSize = if (compact) 8.sp else 13.sp,
                        lineHeight = if (compact) 12.sp else 21.sp
                    )
                }
                if (showTranslation && verse.indonesian().isNotBlank()) {
                    Text(
                        verse.indonesian().replace(Regex("<[^>]*>"), "").replace("&quot;", "\"").replace("&amp;", "&"),
                        color = Ink,
                        fontSize = if (compact) 8.sp else 13.sp,
                        lineHeight = if (compact) 12.sp else 21.sp
                    )
                }
                HorizontalDivider(color = PaleSage)
            }
        }
        Text(
            "Quran Foundation • ${pageNumber ?: ""}",
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = Sage,
            fontSize = if (compact) 7.sp else 9.sp
        )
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
