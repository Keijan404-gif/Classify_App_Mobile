package com.example.data

import com.example.ui.theme.AppLanguage
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private val monthNamesId = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember",
    )

    private val monthNamesEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )

    private val shortMonthNamesId = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
    )

    private val shortMonthNamesEn = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )

    fun dayName(dayOfWeek: Int, lang: AppLanguage = AppLanguage.ID): String = when (lang) {
        AppLanguage.ID -> when (dayOfWeek) {
            1 -> "Senin"
            2 -> "Selasa"
            3 -> "Rabu"
            4 -> "Kamis"
            5 -> "Jumat"
            6 -> "Sabtu"
            else -> "Minggu"
        }
        AppLanguage.EN -> when (dayOfWeek) {
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            6 -> "Saturday"
            else -> "Sunday"
        }
    }

    fun shortDayName(dayOfWeek: Int, lang: AppLanguage = AppLanguage.ID): String = when (lang) {
        AppLanguage.ID -> when (dayOfWeek) {
            1 -> "Sen"
            2 -> "Sel"
            3 -> "Rab"
            4 -> "Kam"
            5 -> "Jum"
            6 -> "Sab"
            else -> "Min"
        }
        AppLanguage.EN -> when (dayOfWeek) {
            1 -> "Mon"
            2 -> "Tue"
            3 -> "Wed"
            4 -> "Thu"
            5 -> "Fri"
            6 -> "Sat"
            else -> "Sun"
        }
    }

    fun todayKey(): String = formatCalendarKey(Calendar.getInstance())

    fun tomorrowKey(): String = offsetDaysKey(todayKey(), 1)

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun dayOfWeekOneToSeven(dateKey: String = todayKey()): Int {
        val cal = parseKey(dateKey)
        return ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    }

    fun todaySchoolDay(): Int {
        val d = dayOfWeekOneToSeven(todayKey())
        return if (d == 7) 1 else d
    }

    fun tomorrowSchoolDay(includeSaturday: Boolean): Int {
        val t = dayOfWeekOneToSeven(tomorrowKey())
        return when {
            t == 7 -> 1
            t == 6 && !includeSaturday -> 1
            else -> t
        }
    }

    fun formatCalendarKey(cal: Calendar): String {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun parseKey(dateKey: String): Calendar {
        val parts = dateKey.split("-")
        val cal = Calendar.getInstance()
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR)
            val m = (parts[1].toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1
            val d = parts[2].toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)
            cal.set(y, m, d, 0, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
        }
        return cal
    }

    fun offsetDaysKey(baseKey: String, deltaDays: Int): String {
        val cal = parseKey(baseKey)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return formatCalendarKey(cal)
    }

    fun daysUntil(dateKey: String): Long {
        val todayCal = parseKey(todayKey())
        val targetCal = parseKey(dateKey)
        val diff = targetCal.timeInMillis - todayCal.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diff)
    }

    fun formatCountdown(dateKey: String, lang: AppLanguage = AppLanguage.ID): String {
        val days = daysUntil(dateKey)
        return when (lang) {
            AppLanguage.ID -> when {
                days < 0 -> "Terlewat ${-days}h"
                days == 0L -> "Hari Ini"
                days == 1L -> "Besok"
                else -> "H-$days"
            }
            AppLanguage.EN -> when {
                days < 0 -> "${-days}d overdue"
                days == 0L -> "Today"
                days == 1L -> "Tomorrow"
                else -> "D-$days"
            }
        }
    }

    fun formatDisplayDate(dateKey: String, lang: AppLanguage = AppLanguage.ID): String {
        val today = todayKey()
        val tomorrow = offsetDaysKey(today, 1)
        if (dateKey == today) return if (lang == AppLanguage.EN) "Today" else "Hari Ini"
        if (dateKey == tomorrow) return if (lang == AppLanguage.EN) "Tomorrow" else "Besok"
        return formatShortDate(dateKey, lang)
    }

    fun formatShortDate(dateKey: String, lang: AppLanguage = AppLanguage.ID): String {
        val cal = parseKey(dateKey)
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val months = if (lang == AppLanguage.EN) shortMonthNamesEn else shortMonthNamesId
        val m = months.getOrElse(cal.get(Calendar.MONTH)) { "" }
        return "$d $m"
    }

    fun formatFullDate(dateKey: String, lang: AppLanguage = AppLanguage.ID): String {
        val cal = parseKey(dateKey)
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val months = if (lang == AppLanguage.EN) monthNamesEn else monthNamesId
        val m = months.getOrElse(cal.get(Calendar.MONTH)) { "" }
        val y = cal.get(Calendar.YEAR)
        return "$d $m $y"
    }

    fun formatTimeForDisplay(hhMm: String, is24Hour: Boolean): String {
        if (is24Hour) return hhMm
        val parts = hhMm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return hhMm
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val suffix = if (h < 12) "AM" else "PM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, suffix)
    }

    fun formatRupiah(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
        return "Rp ${nf.format(amount)}"
    }
}
