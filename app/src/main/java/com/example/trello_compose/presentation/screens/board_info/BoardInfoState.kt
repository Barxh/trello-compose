package com.example.trello_compose.presentation.screens.board_info

import com.example.trello_compose.domain.model.Board

data class BoardInfoState(
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val isEditing: Boolean = false,
    val isOwner: Boolean = false,
    val board: Board = Board(),
    val isConfirmingDeletion: Boolean = false
)
