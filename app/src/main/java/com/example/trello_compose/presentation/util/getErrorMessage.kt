package com.example.trello_compose.presentation.util

import com.example.quizapp.domain.util.DataError

fun DataError.getErrorMessage(): String {
    return when(this) {
        DataError.NoInternet -> "No internet connection. Check your network."
        DataError.RequestTimeout -> "Request timed out. Please try again later."
        DataError.Serialization -> "Failed to process data. Try again."
        DataError.Server -> "Server error occurred. Please try again later."
        DataError.TooManyRequests -> "Too many request. Please slow down."
        is DataError.Unknown -> "An unknown error occurred. ${this.errorMessage}"
        DataError.Unauthorized -> "Your session has expired, please login again to continue managing your tasks."
    }
}