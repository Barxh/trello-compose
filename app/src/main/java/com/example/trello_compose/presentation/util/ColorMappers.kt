package com.example.trello_compose.presentation.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

fun Color.toHexString(includeAlpha: Boolean = true): String {
    val argb = this.toArgb() // Android int ARGB
    return if (includeAlpha) {
        String.format("#%08X", argb)
    } else {
        String.format("#%06X", argb and 0xFFFFFF)
    }
}

fun String.hexToColorOrNull(): Color? = runCatching {
    val cleanHex = this.removePrefix("#")
    val colorLong = if (cleanHex.length == 6) {
        ("FF$cleanHex").toLong(16)
    } else {
        cleanHex.toLong(16)
    }
    Color(colorLong)
}.getOrNull()