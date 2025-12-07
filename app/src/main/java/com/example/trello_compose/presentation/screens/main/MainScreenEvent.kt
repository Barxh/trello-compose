package com.example.trello_compose.presentation.screens.main

sealed interface MainScreenEvent {
    data object NavigateToMyProfileScreen: MainScreenEvent
    data class NavigateToBoardDetailsScreen(val id: String): MainScreenEvent
    data object NavigateToAddBoardScreen: MainScreenEvent
    data object NavigateToLoginScreen: MainScreenEvent
    data object NavigateToIntroScreen: MainScreenEvent
}