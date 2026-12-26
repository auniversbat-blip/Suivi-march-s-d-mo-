package com.example.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Date civile immuable (sans fuseau horaire) compatible API 24+ sans désugaring.
 */
data class DemoDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<DemoDate> {

    override fun compareTo(other: DemoDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun toIso(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun toFr(): String = String.format(Locale.FRANCE, "%02d/%02d/%04d", day, month, year)

    fun toEpochDay(): Long = DateUtils.daysFromCivil(year, month, day)

    fun toUtcMillis(): Long = toEpochDay() * DateUtils.MILLIS_PER_DAY

    fun plusMonths(monthsToAdd: Int): DemoDate {
        if (monthsToAdd == 0) return this
        val totalMonths = year * 12 + (month - 1) + monthsToAdd
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        val maxDay = DateUtils.daysInMonth(newYear, newMonth)
        return DemoDate(newYear, newMonth, day.coerceAtMost(maxDay))
    }

    companion object {
        val DEFAULT_DEMO_REF = DemoDate(2099, 6, 15)
    }
}

object DateUtils {
    const val MILLIS_PER_DAY = 86_400_000L

    fun isLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun daysInMonth(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }
    }

    /**
     * Algorithme de Howard Hinnant : nombre de jours exact depuis 1970-01-01.
     */
    fun daysFromCivil(year: Int, month: Int, day: Int): Long {
        val y = if (month <= 2) year - 1L else year.toLong()
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val m = month.toLong()
        val doy = (153 * (if (m > 2) m - 3 else m + 9) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun civilFromDays(z: Long): DemoDate {
        val zz = z + 719468
        val era = (if (zz >= 0) zz else zz - 146096) / 146097
        val doe = zz - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        var y = yoe + era * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = (doy - (153 * mp + 2) / 5 + 1).toInt()
        val m = (if (mp < 10) mp + 3 else mp - 9).toInt()
        if (m <= 2) y += 1
        return DemoDate(y.toInt(), m, d)
    }

    fun daysBetween(start: DemoDate, end: DemoDate): Long {
        return end.toEpochDay() - start.toEpochDay()
    }

    fun parseIso(value: String): DemoDate? {
        val trimmed = value.trim()
        val parts = trimmed.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return validate(y, m, d)
    }

    fun parseFr(value: String): DemoDate? {
        val trimmed = value.trim()
        val parts = trimmed.split("/")
        if (parts.size != 3) return null
        val d = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val y = parts[2].toIntOrNull() ?: return null
        return validate(y, m, d)
    }

    fun validate(year: Int, month: Int, day: Int): DemoDate? {
        if (year !in 1900..2200) return null
        if (month !in 1..12) return null
        if (day !in 1..daysInMonth(year, month)) return null
        return DemoDate(year, month, day)
    }

    fun fromUtcMillis(millis: Long): DemoDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        return DemoDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun computeExpirationIso(dateOsIso: String, delaiMois: Int): String {
        val os = parseIso(dateOsIso) ?: return ""
        return os.plusMonths(delaiMois.coerceAtLeast(0)).toIso()
    }

    fun computeExpirationFr(dateOsIso: String, delaiMois: Int): String {
        val os = parseIso(dateOsIso) ?: return "—"
        return os.plusMonths(delaiMois.coerceAtLeast(0)).toFr()
    }

    fun computeRetardJours(
        dateOsIso: String,
        delaiMois: Int,
        avancementPct: Int,
        referenceDate: DemoDate
    ): Int {
        if (avancementPct >= 100) return 0
        val os = parseIso(dateOsIso) ?: return 0
        val expiration = os.plusMonths(delaiMois.coerceAtLeast(0))
        val diff = daysBetween(expiration, referenceDate)
        return if (diff > 0L) diff.toInt() else 0
    }
}
