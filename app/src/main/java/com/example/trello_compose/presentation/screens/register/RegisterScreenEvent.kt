package com.example.trello_compose.presentation.screens.register

sealed interface RegisterScreenEvent {
    data object NavigateToIntroScreen: RegisterScreenEvent
    data object NavigateToLoginScreen: RegisterScreenEvent
    data class NavigateToMainScreen(val token: String): RegisterScreenEvent
    data class ShowToast(val message: String): RegisterScreenEvent
}