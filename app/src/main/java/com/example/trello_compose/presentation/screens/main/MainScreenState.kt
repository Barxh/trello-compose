package com.example.trello_compose.presentation.screens.main

import com.example.trello_compose.domain.model.Board
import com.example.trello_compose.domain.model.User

data class MainScreenState(
    val boards: List<Board> = emptyList(),
    val search : String = "",
    val user: User = User(),
    val toolbarType: ToolbarType = ToolbarType.REGULAR_TOOLBAR,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val unauthorizedError : Boolean = false
)
