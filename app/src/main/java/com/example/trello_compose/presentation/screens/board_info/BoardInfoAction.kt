package com.example.trello_compose.presentation.screens.board_info

import android.net.Uri

sealed interface BoardInfoAction {
    data object ConfirmBoardEditClick: BoardInfoAction
    data object CancelBoardEditClick: BoardInfoAction
    data object BackButtonClick: BoardInfoAction
    data object EditButtonClick: BoardInfoAction
    data object DeleteBoardClick: BoardInfoAction
    data class BoardNameChange(val change: String): BoardInfoAction
    data class BoardDescriptionChange(val change: String): BoardInfoAction
    data class ImagePickClick(val uri: Uri?): BoardInfoAction
    data object RemoveImageClick: BoardInfoAction
    data object DismissDeletionDialog: BoardInfoAction
    data object ConfirmBoardDeletionClick: BoardInfoAction

}