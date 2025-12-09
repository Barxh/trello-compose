package com.example.trello_compose.presentation.screens.add_board

sealed interface AddBoardEvent {
    data object NavigateBack: AddBoardEvent
    data class ShowToast(val message: String): AddBoardEvent
}