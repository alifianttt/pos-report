package com.example.baseapp.presentation.utils

import android.view.View
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun getCurrentDateTime(): Pair<String, String> {
    val now = LocalDateTime.now()

    val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID"))
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale("id", "ID"))

    val date = now.format(dateFormatter)
    val time = now.format(timeFormatter)

    return Pair(date, time)
}

fun View.show(isVisible: Boolean) =
    if (isVisible){
        this.visibility = View.VISIBLE
    } else {
        this.visibility = View.GONE
    }

fun String.toRupiah(): String {
    return try {
        val number = BigDecimal(this)
        val symbols = DecimalFormatSymbols(Locale.forLanguageTag("id-ID")).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        val decimalFormat = DecimalFormat("#,###", symbols)
        "Rp ${decimalFormat.format(number)}"
    } catch (e: Exception) {
        "Rp 0"
    }
}