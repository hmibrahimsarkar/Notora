package com.example.utils

import android.graphics.Color

data class ColorOption(val hex: String, val name: String)

object ColorUtils {

    val noteCardColors = listOf(
        ColorOption("#FFFDF5", "ক্রিম (Cream)"),
        ColorOption("#FDF0ED", "গোলাপী (Rose)"),
        ColorOption("#EBF6EE", "পুদিনা (Mint)"),
        ColorOption("#F3E8FF", "বেগুনি (Lavender)"),
        ColorOption("#FEF9C3", "সোনালী (Gold)"),
        ColorOption("#E0F2FE", "আকাশী (Sky Blue)"),
        ColorOption("#1E1E24", "ডার্ক (Dark Canvas)")
    )

    val titleColors = listOf(
        ColorOption("#8B1E3F", "মেরুন (Maroon)"),
        ColorOption("#1F1A1C", "গাঢ় কাল (Deep Black)"),
        ColorOption("#D4AF37", "সোনালী হলুদ (Gold)"),
        ColorOption("#1E3A8A", "গাঢ় নীল (Navy Blue)"),
        ColorOption("#065F46", "গাঢ় সবুজ (Forest Green)"),
        ColorOption("#7C2D12", "বাদামী (Amber Brown)"),
        ColorOption("#F3F0F2", "উজ্জ্বল সাদা (Bright White)")
    )

    fun parseColorSafely(hexColor: String, fallbackHex: String = "#FFFDF5"): Int {
        return try {
            Color.parseColor(hexColor)
        } catch (_: Exception) {
            Color.parseColor(fallbackHex)
        }
    }
}
