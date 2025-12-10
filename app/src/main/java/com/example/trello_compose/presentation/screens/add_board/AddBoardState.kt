package com.example.trello_compose.presentation.screens.add_board

import android.net.Uri

data class AddBoardState(
    val name: String = "",
    val description: String = "",
    val image: Uri? = null,
    val isLoading: Boolean = false
)
