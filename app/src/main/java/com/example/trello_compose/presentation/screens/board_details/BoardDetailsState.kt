package com.example.trello_compose.presentation.screens.board_details

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.example.trello_compose.domain.model.Card
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.domain.model.Board

data class BoardDetailsState(
    val user: User = User(),
    val board: Board = Board(),
    val taskMenuOpen: Int = -1,
    val isAddingTask: Boolean = false,
    val newCardName: String = "",
    val positionOfTaskCardAddition: Int = -1,
    val toolbarType: BoardDetailsToolbarType = BoardDetailsToolbarType.REGULAR_TOOLBAR,
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val isMenuExpanded: Boolean = false,
    val newTaskName: String = "",
    val positionOfRenamingTask: Int = -1
)


data class DraggedCardState(
    val card: Card,
    val size: IntSize
)

data class MeasuredCard(
    val card: Card,
    val positionCenter: Offset,
    val cardDimensions: IntSize
)