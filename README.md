# Quranku

Aplikasi Al-Qur'an Android dengan identitas Sage Green, perpaduan Liquid Glass dan Neumorphism.

## Teknologi
- Kotlin
- Jetpack Compose
- Material 3
- Minimum Android 7.0 (API 24)

## Menu utama
- Home
- Quran
- Audio
- Kiblat
- Lainnya

## Sumber konten Al-Qur'an
Sumber utama integrasi konten saat ini adalah **Quran Foundation (Quran.com) Content APIs** untuk teks Al-Qur'an, struktur surah/ayat, terjemahan, tafsir, dan audio sesuai izin API yang tersedia.

Integrasi Content API harus dilakukan melalui backend/server. Client secret Quran Foundation hanya disimpan di server dan tidak boleh dimasukkan ke aplikasi Android/APK. Aplikasi Android akan berkomunikasi dengan backend Quranku.

Kemenag RI tetap menjadi sumber alternatif untuk edisi terjemahan Indonesia resmi apabila akses dan lisensi datanya tersedia.

**Penting:** teks Al-Qur'an tidak dibuat oleh AI atau diketik ulang secara manual. Sampai data resmi berhasil diambil dan diverifikasi, aplikasi hanya menampilkan placeholder dan tidak mengarang ayat.

Dokumentasi:
- https://api-docs.quran.com/docs/quickstart/
- https://api-docs.quran.com/docs/api-reference/

## Build
Buka project ini di Android Studio (JDK 17), tunggu Gradle Sync, lalu jalankan konfigurasi app pada emulator/perangkat Android.

## Status
Fondasi awal UI dan database cache lokal sudah dibuat. Integrasi backend Quran Foundation, reader Mushaf, audio qari, kompas/AR kiblat, streak, dan pengaturan akan dikembangkan bertahap.
