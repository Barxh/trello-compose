package com.example.trello_compose.presentation.screens.board_members

sealed interface BoardMembersEvent {
    data class ShowToast(val message: String): BoardMembersEvent
    data object NavigateBack: BoardMembersEvent
}