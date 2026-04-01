package com.example.trello_compose.presentation.screens.board_info

sealed interface BoardInfoEvent {
    data class ShowToast(val message: String): BoardInfoEvent
    data object NavigateBack: BoardInfoEvent
    data object NavigateToMainScreen: BoardInfoEvent
}