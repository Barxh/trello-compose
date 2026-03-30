package com.example.trello_compose.presentation.screens.board_members

sealed interface BoardMembersAction {
    data object BackButtonClick: BoardMembersAction
    data object AddButtonClick: BoardMembersAction
    data class DeleteMemberClick(val memberId: String): BoardMembersAction
    data object CancelMemberAddition: BoardMembersAction
    data class AddMemberConfirmClick(val email: String): BoardMembersAction
    data object CancelMemberRemovingClick: BoardMembersAction
    data object MemberRemovingConfirmClick: BoardMembersAction
}