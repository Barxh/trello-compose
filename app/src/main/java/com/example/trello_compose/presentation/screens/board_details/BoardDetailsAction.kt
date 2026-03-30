package com.example.trello_compose.presentation.screens.board_details

import com.example.trello_compose.domain.model.Card
import com.example.trello_compose.domain.model.Task

sealed interface BoardDetailsAction {
    data class ToggleTaskMenu(val taskPosition: Int): BoardDetailsAction
    data object DismissTaskDropdownMenu: BoardDetailsAction
    data object DeleteTask: BoardDetailsAction
    data class NewCardNameChange(val change: String): BoardDetailsAction
    data class AddCardClicked(val taskPosition: Int): BoardDetailsAction
    data object AsyncClicked: BoardDetailsAction
    data object MenuClicked: BoardDetailsAction
    data object DismissMenuClicked: BoardDetailsAction
    data object BoardInfoClicked: BoardDetailsAction
    data object MembersClicked: BoardDetailsAction
    data object CancelCardAddition: BoardDetailsAction
    data object ConfirmCardAddition: BoardDetailsAction
    data object CancelListAddition: BoardDetailsAction
    data object ConfirmListAddition: BoardDetailsAction
    data object CancelListRenaming: BoardDetailsAction
    data class NewTaskNameChange(val change: String): BoardDetailsAction
    data class RenameListClicked(val position: Int): BoardDetailsAction
    data object ConfirmListRenaming: BoardDetailsAction
    data object AddListClicked: BoardDetailsAction
    data class ReorderTask(val task: Task, val position: Int ): BoardDetailsAction
    data class ReorderCards(val draggedCard: Card, val hoveredCard: Card): BoardDetailsAction
    data class CardClicked(val cardId: String): BoardDetailsAction
}