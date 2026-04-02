package com.example.trello_compose.presentation.screens.card_details

sealed interface CardDetailsEvent {
    data class ShowToast(val message: String): CardDetailsEvent
    data object NavigateBack: CardDetailsEvent
}