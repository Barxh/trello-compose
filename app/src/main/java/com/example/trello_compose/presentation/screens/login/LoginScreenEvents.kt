package com.example.trello_compose.presentation.screens.login

sealed interface LoginScreenEvents {
    data class ShowToast(val message: String): LoginScreenEvents
    data object NavigateToIntroScreen: LoginScreenEvents
    data object NavigateToRegisterScreen: LoginScreenEvents
    data class NavigateToMainScreen(val token: String): LoginScreenEvents
}