package com.example.trello_compose.presentation.screens.card_details

import com.example.trello_compose.domain.model.Card
import com.example.trello_compose.domain.model.User

data class CardDetailsState(
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val card: Card = Card(),
    val isEdited: Boolean = false,
    val isChoosingLabel: Boolean = false,
    val boardUsers: List<User> = emptyList(),
    val isChoosingMembers: Boolean = false,
    val isChoosingDueDate: Boolean = false,
    val isConfirmingDeletion: Boolean = false,


)
