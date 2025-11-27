package com.example.trello_compose.presentation.screens.register

sealed interface RegisterScreenAction {
    data class NameFieldValueChange(val change: String): RegisterScreenAction
    data object NameFieldUnFocus: RegisterScreenAction
    data class PhoneFieldValueChange(val change: String): RegisterScreenAction
    data object PhoneFieldUnFocused: RegisterScreenAction
    data class EmailFieldValueChange(val change: String): RegisterScreenAction
    data object EmailFieldUnFocused: RegisterScreenAction
    data class PasswordFieldValueChange(val change: String): RegisterScreenAction
    data object PasswordFieldUnFocused: RegisterScreenAction
    data object StayLoggedInChange: RegisterScreenAction
    data object BackButtonClick: RegisterScreenAction
    data object AlreadyHaveAccLinkClick: RegisterScreenAction
    data object RegisterButtonClick: RegisterScreenAction
}