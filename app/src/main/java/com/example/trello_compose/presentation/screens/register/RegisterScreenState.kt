package com.example.trello_compose.presentation.screens.register

data class RegisterScreenState(
    val name: String = "",
    val nameSupportText: String = "",
    val phone: String = "",
    val phoneSupportText: String = "",
    val email: String = "",
    val emailSupportText: String = "",
    val password: String = "",
    val passwordSupportText: String = "",
    val stayLoggedIn: Boolean = false
)
