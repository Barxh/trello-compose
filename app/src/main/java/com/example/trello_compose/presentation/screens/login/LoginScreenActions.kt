package com.example.trello_compose.presentation.screens.login

sealed interface LoginScreenActions {
    data class EmailTextFieldValueChange(val change: String): LoginScreenActions
    data class PasswordTextFieldValueChange(val change: String): LoginScreenActions
    data object StayLoggedInPressed: LoginScreenActions
    data object LogInButtonPressed: LoginScreenActions
    data object BackButtonClicked: LoginScreenActions
    data object RegisterTextClicked: LoginScreenActions
    data object EmailFieldUnFocused: LoginScreenActions
    data object PasswordFieldUnFocused: LoginScreenActions
}