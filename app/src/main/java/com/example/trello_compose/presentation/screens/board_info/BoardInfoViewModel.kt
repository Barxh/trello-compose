package com.example.trello_compose.presentation.screens.board_info

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.util.onFailure
import com.example.quizapp.domain.util.onSuccess
import com.example.trello_compose.data.util.Constants.BASE_URL
import com.example.trello_compose.domain.model.Board
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.util.getErrorMessage
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BoardInfoViewModel(
    private val boardId: String,
    private val apiRepository: TrelloApiRepository
) : ViewModel() {

    private var _state = MutableStateFlow(BoardInfoState())
    val state = _state.asStateFlow()

    private val _event = Channel<BoardInfoEvent>()
    val event = _event.receiveAsFlow()

    private var connectedUser = User()
    private var board = Board()
    private var uri: Uri? = null

    init {
        fetchScreenData()
    }

    fun onAction(action: BoardInfoAction) {
        when (action) {
            BoardInfoAction.BackButtonClick -> {
                _event.trySend(BoardInfoEvent.NavigateBack)
            }

            is BoardInfoAction.BoardDescriptionChange -> {
                _state.update {
                    it.copy(board = _state.value.board.copy(description = action.change))
                }
            }

            is BoardInfoAction.BoardNameChange -> {
                _state.update {
                    it.copy(board = _state.value.board.copy(name = action.change))
                }
            }

            BoardInfoAction.CancelBoardEditClick -> {
                _state.update { it.copy(isEditing = false, board = board) }
            }

            BoardInfoAction.ConfirmBoardDeletionClick -> {
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true, isConfirmingDeletion = false) }
                    apiRepository.deleteBoard(boardId)
                        .onSuccess {
                            _event.trySend(BoardInfoEvent.NavigateToMainScreen)
                            _event.trySend(BoardInfoEvent.ShowToast("Board successfully deleted!"))
                        }.onFailure { error ->
                            _event.trySend(BoardInfoEvent.ShowToast(error.getErrorMessage()))
                        }
                    _state.update { it.copy(isLoading = false) }
                }
            }

            BoardInfoAction.ConfirmBoardEditClick -> {
                if (board == _state.value.board){
                    _state.update { it.copy(isEditing = false) }
                    return
                }
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true) }
                    apiRepository.editBoard(
                        boardId = boardId,
                        name = _state.value.board.name,
                        description = _state.value.board.description,
                        image = uri,
                        imageURL = if(_state.value.board.image.isNotBlank())board.image.removePrefix(BASE_URL) else _state.value.board.image
                    ).onSuccess {
                        board = it.copy(
                            image = if (it.image.isNotBlank()) BASE_URL + it.image else it.image,
                            createdBy = if (it.createdBy.image.isNotBlank()) it.createdBy.copy(image = BASE_URL + it.createdBy.image)
                            else it.createdBy.copy(image = it.createdBy.image)
                        )
                        _state.update { it.copy(isEditing = false, board = board) }
                    }.onFailure { error ->
                        _event.trySend(BoardInfoEvent.ShowToast(error.getErrorMessage()))
                    }
                    _state.update { it.copy(isLoading = false) }
                }
            }

            BoardInfoAction.DeleteBoardClick -> {
                _state.update { it.copy(isConfirmingDeletion = true) }
            }

            BoardInfoAction.DismissDeletionDialog -> {
                _state.update { it.copy(isConfirmingDeletion = false) }
            }

            BoardInfoAction.EditButtonClick -> {
                _state.update { it.copy(isEditing = true) }
            }

            is BoardInfoAction.ImagePickClick -> {
                if (action.uri == null) return
                uri = action.uri
                _state.update { it.copy(board = it.board.copy(image = uri.toString())) }
            }

            BoardInfoAction.RemoveImageClick -> {
                uri = null
                _state.update { it.copy(board = it.board.copy(image = "")) }
            }
        }
    }

    private fun fetchScreenData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val deferred1 = viewModelScope.async {
                apiRepository.getBoardById(boardId)
                    .onSuccess {
                        board = it.copy(
                            image = if (it.image.isNotBlank()) BASE_URL + it.image else it.image,
                            createdBy = if (it.createdBy.image.isNotBlank()) it.createdBy.copy(image = BASE_URL + it.createdBy.image)
                            else it.createdBy.copy(image = it.createdBy.image)
                        )
                    }
                    .onFailure { error ->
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

            _state.update {
                it.copy(
                    isLoading = false,
                    isOwner = connectedUser.id == board.createdBy.id,
                    board = board
                )
            }

        }
    }

}