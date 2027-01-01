package com.example.ecommerce.ui.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.FormatStyle
import java.util.Locale

/** 1250 -> $1,250, with the digits of the language of the phone. */
fun Int.toPrice(): String = "$" + NumberFormat.getIntegerInstance().format(this)

/** 50 -> -$50. The mark at the start keeps the minus on the left in Persian too. */
fun Int.toDiscount(): String = "\u200E-" + toPrice()

/** 4.25 -> 4.3 */
fun Float.toScore(): String = String.format(Locale.getDefault(), "%.1f", this)

/** Shows the day of an ISO date or date time of the server in the language of the phone. */
fun String.toDisplayDate(style: FormatStyle = FormatStyle.MEDIUM): String {
    val day = if ('T' in this) {
        OffsetDateTime.parse(this).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
    } else {
        LocalDate.parse(this)
    }
    val digits = DecimalStyle.of(Locale.getDefault())
    return day.format(DateTimeFormatter.ofLocalizedDate(style).withDecimalStyle(digits))
}
