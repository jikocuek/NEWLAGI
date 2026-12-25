package com.gitpush.app

import android.icu.util.ChineseCalendar
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

enum class Hat { Santa, Party, Peci, Band, None }

/** Data tiap tema musiman. Hijriah memakai kalender Umm al-Qura, bisa beda 1 hari dengan sidang isbat. */
enum class Season(
    val label: String, val greet: String, val hat: Hat,
    val accentLight: Color, val accentDark: Color, val second: Color, val gold: Color,
    val bgLight: Color, val bgDark: Color, val falling: Boolean
) {
    NewYear("Tahun Baru", "Selamat Tahun Baru", Hat.Party, Color(0xFF5B3FD1), Color(0xFF8C74FF), Color(0xFF1F4E9E), Color(0xFFE5A91B), Color(0xFFF4F3FB), Color(0xFF0B0A1F), true),
    Imlek("Imlek", "Gong Xi Fa Cai", Hat.None, Color(0xFFC1121F), Color(0xFFE63946), Color(0xFF8E0E14), Color(0xFFE8A917), Color(0xFFFFF6F0), Color(0xFF1C0809), true),
    Ramadan("Ramadan", "Selamat berpuasa", Hat.Peci, Color(0xFF0F766E), Color(0xFF14998E), Color(0xFF3B3A8C), Color(0xFFD9A521), Color(0xFFF1F7F6), Color(0xFF08131F), false),
    Lebaran("Lebaran", "Selamat Idul Fitri", Hat.Peci, Color(0xFF15803D), Color(0xFF22A455), Color(0xFF0E6B5C), Color(0xFFE0AC2B), Color(0xFFF3F8EF), Color(0xFF081A10), false),
    Adha("Idul Adha", "Selamat Idul Adha", Hat.Peci, Color(0xFF8A5A14), Color(0xFFB98532), Color(0xFF2F6B45), Color(0xFFD9A521), Color(0xFFF8F5EE), Color(0xFF17130A), false),
    Merdeka("17 Agustus", "Dirgahayu Indonesia", Hat.Band, Color(0xFFD00F1E), Color(0xFFEB3B47), Color(0xFF9B0A14), Color(0xFFD99A14), Color(0xFFFFF7F7), Color(0xFF180A0B), false),
    Natal("Natal", "Selamat Natal", Hat.Santa, Color(0xFFC4202B), Color(0xFFE5484D), Color(0xFF145C39), Color(0xFFD99A14), Color(0xFFF2F6F3), Color(0xFF07170F), true)
}

fun today(): LocalDate = LocalDate.now()

/** null = tidak ada musim, pakai tema biasa. Hari raya Hijriah didahulukan. */
fun seasonOf(d: LocalDate): Season? {
    val h = HijrahDate.from(d)
    val hm = h.get(ChronoField.MONTH_OF_YEAR)
    val hd = h.get(ChronoField.DAY_OF_MONTH)
    val cn = ChineseCalendar().apply { timeInMillis = d.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() }
    val m = d.monthValue
    val day = d.dayOfMonth
    return when {
        hm == 10 && hd <= 7 -> Season.Lebaran
        hm == 9 -> Season.Ramadan
        hm == 12 && hd in 9..13 -> Season.Adha
        (m == 12 && day >= 29) || (m == 1 && day <= 5) -> Season.NewYear
        m == 12 -> Season.Natal
        cn.get(ChineseCalendar.MONTH) == 0 && cn.get(ChineseCalendar.DAY_OF_MONTH) <= 15 -> Season.Imlek
        m == 8 && day in 10..20 -> Season.Merdeka
        else -> null
    }
}
