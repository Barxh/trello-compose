package com.example.trello_compose.presentation.screens.board_members

import com.example.trello_compose.domain.model.User

data class BoardMembersState(
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val membersList: List<User> = emptyList(),
    val isOwner: Boolean = false,
    val isAddingMember: Boolean = false,
    val isDeletingMember: Boolean = false,
    val userForDeletion: String = "",
    val boardName: String = ""
)
