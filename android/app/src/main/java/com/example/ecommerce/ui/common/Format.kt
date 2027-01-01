package com.example.ecommerce.ui.common

import android.icu.text.DateFormat
import android.icu.text.SimpleDateFormat
import android.icu.util.ULocale
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.map

private val isPersian: Boolean get() = Locale.getDefault().language == "fa"

/** 1250 -> 1,250, with the digits of the language of the app. */
fun Int.grouped(): String = NumberFormat.getIntegerInstance().format(this)

/** 4.25 -> 4.3 */
fun Float.toScore(): String = String.format(Locale.getDefault(), "%.1f", this)

/** Phone numbers and messages of the server have English digits. */
fun String.withLocalDigits(): String =
    if (isPersian) map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("") else this

/** A Persian keyboard writes ۱۲۳, but the server wants 123. */
fun String.withLatinDigits(): String = map { if (it.isDigit()) it.digitToInt().digitToChar() else it }.joinToString("")

/** Dec 1, 2026 or ۱۰ آذر ۱۴۰۵ */
fun String.toDisplayDate(): String = toDay().format(persian = "d MMMM y", skeleton = "yMMMd")

/** Dec 1 or ۱۰ آذر */
fun String.toShortDate(): String = toDay().format(persian = "d MMMM", skeleton = "MMMd")

/** December or آذر */
fun String.toMonthName(): String = toDay().format(persian = "LLLL", skeleton = "LLLL")

/** Dec or آذر */
fun String.toShortMonthName(): String = toDay().format(persian = "LLLL", skeleton = "LLL")

/** The server sends a date, or a date with a time and a time zone. */
private fun String.toDay(): LocalDate =
    if ('T' in this) {
        OffsetDateTime.parse(this).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
    } else {
        LocalDate.parse(this)
    }

/** Persian always uses the Solar Hijri calendar. */
private fun LocalDate.format(persian: String, skeleton: String): String {
    val format = if (isPersian) {
        SimpleDateFormat(persian, ULocale("fa_IR@calendar=persian"))
    } else {
        DateFormat.getPatternInstance(skeleton, ULocale.forLocale(Locale.getDefault()))
    }
    return format.format(Date.from(atTime(LocalTime.NOON).atZone(ZoneId.systemDefault()).toInstant()))
}
