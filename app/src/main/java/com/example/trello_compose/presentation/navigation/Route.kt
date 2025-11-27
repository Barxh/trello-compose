package com.example.trello_compose.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {
    @Serializable
    data object IntroScreen: Route
    @Serializable
    data object LoginScreen: Route
    @Serializable
    data object RegisterScreen: Route
    @Serializable
    data class MainScreen(val token: String): Route
}