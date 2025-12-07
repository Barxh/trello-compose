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
    data object MainScreen: Route
    @Serializable
    data object MyProfileScreen: Route
    @Serializable
    data object AddBoardScreen: Route
    @Serializable
    data class BoardsDetailsScreen(val boardId: String): Route
}