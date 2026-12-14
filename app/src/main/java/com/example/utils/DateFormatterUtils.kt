package com.example.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatterUtils {

    fun formatBanglaDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMMM, yyyy  hh:mm a", Locale("bn", "BD"))
        val formatted = sdf.format(Date(timestamp))
        return convertEnglishToBanglaDigits(formatted)
    }

    fun formatFullBanglaDateTime(timestamp: Long): String {
        val dateSdf = SimpleDateFormat("EEEE, dd MMMM, yyyy 'এ' hh:mm a", Locale.forLanguageTag("bn-BD"))
        val formatted = dateSdf.format(Date(timestamp))
        return convertEnglishToBanglaDigits(formatted)
    }

    fun getTodayBanglaDate(): String {
        val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("bn", "BD"))
        val formatted = sdf.format(Date())
        return convertEnglishToBanglaDigits(formatted)
    }

    fun convertEnglishToBanglaDigits(input: String): String {
        val enDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
        val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        var result = input
        for (i in enDigits.indices) {
            result = result.replace(enDigits[i], bnDigits[i])
        }
        return result
    }
}
