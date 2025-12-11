package com.example.trello_compose.presentation.util

sealed interface ErrorScreenType {
    data class ReloadErrorScreen(val message: String): ErrorScreenType
    data class ReLoginErrorScreen(val message: String): ErrorScreenType
}