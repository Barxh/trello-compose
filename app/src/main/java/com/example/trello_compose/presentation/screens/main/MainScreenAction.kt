package com.example.trello_compose.presentation.screens.main

sealed interface MainScreenAction{
    data object CreateBoardButtonClick: MainScreenAction
    data class BoardClick(val boardId: String): MainScreenAction
    data class SearchTextFieldTextChange(val change: String): MainScreenAction
    data object SearchButtonClick: MainScreenAction
    data object ClearButtonClick: MainScreenAction
    data object MyProfileButtonClick: MainScreenAction
    data object LogoutButtonClick: MainScreenAction
    data object RefreshTriggered: MainScreenAction
    data object ReLoginButtonClicked: MainScreenAction
}