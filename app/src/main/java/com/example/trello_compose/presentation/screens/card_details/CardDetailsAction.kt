package com.example.trello_compose.presentation.screens.card_details

import androidx.compose.ui.graphics.Color
import com.example.trello_compose.domain.model.User

sealed interface CardDetailsAction {
    data class CardTitleChange(val change: String): CardDetailsAction
    data class CardDescriptionChange(val change: String): CardDetailsAction
    data object LabelSectionClick: CardDetailsAction
    data object MembersSectionClick: CardDetailsAction
    data object DueDateSectionCLick: CardDetailsAction
    data object ConfirmEditClick: CardDetailsAction
    data object CancelEditClick: CardDetailsAction
    data object DeleteButtonClick: CardDetailsAction
    data object BackButtonClick: CardDetailsAction
    data class ColorClick(val color: Color): CardDetailsAction
    data object DismissLabelDialogClick: CardDetailsAction
    data object DismissMembersDialogClick: CardDetailsAction
    data object DismissDatePickerClick: CardDetailsAction
    data class ConfirmDatePickClick(val dateMillis: Long?): CardDetailsAction
    data object ConfirmDeleteClick: CardDetailsAction
    data object DismissDeletionDialog: CardDetailsAction
    data class MemberPickClick(val member: User): CardDetailsAction
}