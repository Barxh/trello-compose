package com.example.trello_compose.presentation.screens.my_profile

sealed interface MyProfileEvent {
    data object NavigateToMainScreen: MyProfileEvent
    data object NavigateToLoginScreen: MyProfileEvent
    data class ShowToast(val message: String): MyProfileEvent
}