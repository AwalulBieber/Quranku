package com.awalulbieber.quranku.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Local cache for verified Quran data received from the official Kemenag service.
 * This database intentionally starts empty; Quran text must never be fabricated.
 */
class QuranDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_SURAH (
                number INTEGER PRIMARY KEY NOT NULL,
                name_arabic TEXT NOT NULL,
                name_latin TEXT NOT NULL,
                translation TEXT NOT NULL,
                revelation TEXT,
                ayah_count INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_VERSE (
                surah_number INTEGER NOT NULL,
                ayah_number INTEGER NOT NULL,
                arabic TEXT NOT NULL,
                transliteration TEXT,
                translation TEXT,
                juz_number INTEGER,
                mushaf_page INTEGER,
                PRIMARY KEY (surah_number, ayah_number),
                FOREIGN KEY (surah_number) REFERENCES $TABLE_SURAH(number)
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_verse_page ON $TABLE_VERSE(mushaf_page)")
        db.execSQL("CREATE INDEX idx_verse_juz ON $TABLE_VERSE(juz_number)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Keep this migration path explicit when the official API schema is finalized.
        if (oldVersion < 2) {
            // Version 1 schema is the initial cache schema.
        }
    }

    fun saveSurahs(surahs: List<SurahRecord>) {
        writableDatabase.beginTransaction()
        try {
            surahs.forEach { surah ->
                val values = ContentValues().apply {
                    put("number", surah.number)
                    put("name_arabic", surah.nameArabic)
                    put("name_latin", surah.nameLatin)
                    put("translation", surah.translation)
                    put("revelation", surah.revelation)
                    put("ayah_count", surah.ayahCount)
                }
                writableDatabase.insertWithOnConflict(
                    TABLE_SURAH, null, values, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            writableDatabase.setTransactionSuccessful()
        } finally {
            writableDatabase.endTransaction()
        }
    }

    fun saveVerses(verses: List<VerseRecord>) {
        writableDatabase.beginTransaction()
        try {
            verses.forEach { verse ->
                val values = ContentValues().apply {
                    put("surah_number", verse.surahNumber)
                    put("ayah_number", verse.ayahNumber)
                    put("arabic", verse.arabic)
                    put("transliteration", verse.transliteration)
                    put("translation", verse.translation)
                    put("juz_number", verse.juzNumber)
                    put("mushaf_page", verse.mushafPage)
                }
                writableDatabase.insertWithOnConflict(
                    TABLE_VERSE, null, values, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            writableDatabase.setTransactionSuccessful()
        } finally {
            writableDatabase.endTransaction()
        }
    }

    fun getAllSurahs(): List<SurahRecord> {
        val result = mutableListOf<SurahRecord>()
        readableDatabase.query(
            TABLE_SURAH,
            arrayOf("number", "name_arabic", "name_latin", "translation", "revelation", "ayah_count"),
            null, null, null, null, "number ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += SurahRecord(
                    number = cursor.getInt(0),
                    nameArabic = cursor.getString(1),
                    nameLatin = cursor.getString(2),
                    translation = cursor.getString(3),
                    revelation = cursor.getString(4),
                    ayahCount = cursor.getInt(5)
                )
            }
        }
        return result
    }

    fun getVerses(surahNumber: Int): List<VerseRecord> {
        val result = mutableListOf<VerseRecord>()
        readableDatabase.query(
            TABLE_VERSE,
            arrayOf(
                "surah_number", "ayah_number", "arabic", "transliteration",
                "translation", "juz_number", "mushaf_page"
            ),
            "surah_number = ?", arrayOf(surahNumber.toString()),
            null, null, "ayah_number ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += VerseRecord(
                    surahNumber = cursor.getInt(0),
                    ayahNumber = cursor.getInt(1),
                    arabic = cursor.getString(2),
                    transliteration = cursor.getString(3),
                    translation = cursor.getString(4),
                    juzNumber = cursor.getInt(5).takeUnless { cursor.isNull(5) },
                    mushafPage = cursor.getInt(6).takeUnless { cursor.isNull(6) }
                )
            }
        }
        return result
    }

    fun getVerseCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_VERSE", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    companion object {
        private const val DATABASE_NAME = "quranku_offline.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_SURAH = "surahs"
        private const val TABLE_VERSE = "verses"
    }
}

data class SurahRecord(
    val number: Int,
    val nameArabic: String,
    val nameLatin: String,
    val translation: String,
    val revelation: String? = null,
    val ayahCount: Int
)

data class VerseRecord(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabic: String,
    val transliteration: String? = null,
    val translation: String? = null,
    val juzNumber: Int? = null,
    val mushafPage: Int? = null
)
