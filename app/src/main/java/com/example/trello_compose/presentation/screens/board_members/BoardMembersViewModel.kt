package com.example.trello_compose.presentation.screens.board_members

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.util.onFailure
import com.example.quizapp.domain.util.onSuccess
import com.example.trello_compose.data.util.Constants.BASE_URL
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.util.getErrorMessage
import com.example.trello_compose.domain.model.Board
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BoardMembersViewModel(
    private val boardId: String,
    private val apiRepository: TrelloApiRepository
) : ViewModel() {

    private var _state = MutableStateFlow(BoardMembersState())
    val state = _state.asStateFlow()

    private val _event = Channel<BoardMembersEvent>()
    val event = _event.receiveAsFlow()
    private var board = Board()
    private var connectedUser = User()
    private var removingMemberEmail: String? = null

    init {
        fetchScreenData()
    }

    fun onAction(action: BoardMembersAction) {
        when (action) {
            BoardMembersAction.AddButtonClick -> {
                _state.update { it.copy(isAddingMember = true) }
            }

            is BoardMembersAction.AddMemberConfirmClick -> {
                if (action.email.isBlank()) {
                    _event.trySend(BoardMembersEvent.ShowToast("Email can't be blank"))
                    return
                }
                if (board.members.any { it.email == action.email } || board.createdBy.email == action.email) {
                    _event.trySend(BoardMembersEvent.ShowToast("User is already added as member!"))
                    return
                }
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true) }
                    apiRepository.addMemberToBoard(boardId, action.email)
                        .onSuccess {
                            fetchScreenData()
                            _state.update { it.copy(isAddingMember = false) }
                        }.onFailure { error ->
                            _event.trySend(BoardMembersEvent.ShowToast(error.getErrorMessage()))
                        }

                    _state.update { it.copy(isLoading = false) }
                }
            }

            BoardMembersAction.BackButtonClick -> {
                _event.trySend(BoardMembersEvent.NavigateBack)
            }

            BoardMembersAction.CancelMemberAddition -> {
                _state.update { it.copy(isAddingMember = false) }
            }

            BoardMembersAction.CancelMemberRemovingClick -> {
                removingMemberEmail = null
                _state.update { it.copy(isDeletingMember = false) }
            }

            is BoardMembersAction.DeleteMemberClick -> {
                removingMemberEmail = action.email
                _state.update {
                    it.copy(
                        isDeletingMember = true,
                        userForDeletion = board.members.find { it.email == action.email }?.name ?: ""
                    )
                }
            }

            BoardMembersAction.MemberRemovingConfirmClick -> {
                if (removingMemberEmail == null) {
                    _event.trySend(BoardMembersEvent.ShowToast("Something went wrong!"))
                    return
                }
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true) }
                    apiRepository.removeMemberFromBoard(boardId, removingMemberEmail!!)
                        .onSuccess {
                            fetchScreenData()
                            _state.update { it.copy(isDeletingMember = false) }
                            removingMemberEmail = null
                        }.onFailure { error ->
                            _event.trySend(BoardMembersEvent.ShowToast(error.getErrorMessage()))
                        }
                    _state.update { it.copy(isLoading = false) }
                }
            }
        }
    }


    private fun fetchScreenData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val deferred1 = viewModelScope.async {
                apiRepository.getBoardById(boardId)
                    .onSuccess {
                        board = it
                    }.onFailure { error ->
                        _state.update { it.copy(errorMessage = error.getErrorMessage()) }
                    }
            }
            val deferred2 = viewModelScope.async {
                apiRepository.getUser().onSuccess {
                    connectedUser = it
                }.onFailure { error ->
                    _state.update { it.copy(errorMessage = error.getErrorMessage()) }
                }
            }
            deferred1.join()
            deferred2.join()
            var helpingMembersList = board.members.toMutableList()
            helpingMembersList.add(0, board.createdBy)
            val membersList =
                helpingMembersList.map { user -> user.copy(image = BASE_URL + user.image) }
            _state.update {
                it.copy(
                    isLoading = false,
                    isOwner = connectedUser.id == board.createdBy.id,
                    boardName = board.name,
                    membersList = membersList
                )
            }

        }
    }
}