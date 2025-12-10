package com.example.trello_compose.presentation.screens.add_board

import android.net.Uri

sealed interface AddBoardAction {
    data class NameChange(val change: String): AddBoardAction
    data class DescriptionChange(val change: String): AddBoardAction
    data class PickImage(val uri: Uri?): AddBoardAction
    data object RemoveImage: AddBoardAction
    data object AddBoardClick: AddBoardAction
    data object BackButtonClick: AddBoardAction
}