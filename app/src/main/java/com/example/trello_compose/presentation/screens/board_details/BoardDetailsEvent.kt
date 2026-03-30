package com.example.trello_compose.presentation.screens.board_details

sealed interface BoardDetailsEvent {
    data class ShowToast(val message: String) : BoardDetailsEvent
    data class NavigateToBoardInfo(val boardId: String) : BoardDetailsEvent
    data class NavigateToMembersList(val boardId: String) : BoardDetailsEvent
    data object NavigateBack : BoardDetailsEvent
    data class NavigateToCardScreen(val cardId: String) : BoardDetailsEvent
}