package com.example.trello_compose.presentation.screens.login

data class LoginScreenState(
    val email: String = "",
    val emailSupportText: String = "",
    val password: String = "",
    val passwordSupportText: String = "",
    val stayLoggedIn: Boolean = false
)
