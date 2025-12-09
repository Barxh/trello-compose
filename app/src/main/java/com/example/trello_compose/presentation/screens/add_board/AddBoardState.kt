package com.example.trello_compose.presentation.screens.add_board

import java.io.File

data class AddBoardState(
    val name: String = "",
    val description: String = "",
    val image: File? = null,
    val isLoading: Boolean = false
)
