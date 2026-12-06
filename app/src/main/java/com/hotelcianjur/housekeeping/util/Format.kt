package com.hotelcianjur.housekeeping.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val ID: Locale = Locale("id", "ID")
private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

fun rupiah(n: Double): String {
    val f = NumberFormat.getCurrencyInstance(ID)
    f.maximumFractionDigits = 0
    return f.format(n)
}

fun parseIso(s: String): Date? {
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSX",
        "yyyy-MM-dd'T'HH:mm:ssX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
    )
    for (p in patterns) {
        try {
            val f = SimpleDateFormat(p, Locale.US)
            f.timeZone = UTC
            return f.parse(s)
        } catch (_: Exception) {
        }
    }
    return null
}

fun formatJam(iso: String): String {
    val d = parseIso(iso) ?: return "--:--"
    return SimpleDateFormat("HH:mm", ID).format(d)
}

fun isoUtc(millis: Long): String {
    val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    f.timeZone = UTC
    return f.format(Date(millis))
}

fun startOfDay(ms: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = ms
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

fun todayStart(): Long = startOfDay(System.currentTimeMillis())

fun addDays(ms: Long, n: Int): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = ms
    c.add(Calendar.DAY_OF_MONTH, n)
    return startOfDay(c.timeInMillis)
}

fun fmtHari(ms: Long): String =
    SimpleDateFormat("EEEE, d MMMM yyyy", ID).format(Date(ms))

fun fmtHariPendek(ms: Long): String =
    SimpleDateFormat("EEE, d MMM", ID).format(Date(ms))

/** Date picker Material memakai tengah malam UTC; ubah dari/ke tengah malam lokal. */
fun toPickerMillis(local: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = local
    val u = Calendar.getInstance(UTC)
    u.clear()
    u.set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
    return u.timeInMillis
}

fun fromPickerMillis(utc: Long): Long {
    val u = Calendar.getInstance(UTC)
    u.timeInMillis = utc
    val c = Calendar.getInstance()
    c.clear()
    c.set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH))
    return c.timeInMillis
}
