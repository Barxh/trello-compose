package com.example.trello_compose.presentation.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Suppress("DEPRECATION")
fun Long.toUiDate(): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy", Locale("sr", "RS"))
    return "Due ${formatter.format(Date(this))}"
}