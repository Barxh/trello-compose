package com.example.trello_compose.presentation.screens.board_details

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.util.onFailure
import com.example.quizapp.domain.util.onSuccess
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.screens.board_details.BoardDetailsEvent.NavigateToBoardInfo
import com.example.trello_compose.presentation.screens.board_details.BoardDetailsEvent.NavigateToMembersList
import com.example.trello_compose.presentation.screens.board_details.BoardDetailsEvent.ShowToast
import com.example.trello_compose.presentation.util.getErrorMessage
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BoardDetailsViewModel(
    private val boardId: String,
    private val apiRepository: TrelloApiRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BoardDetailsState())
    val state = _state.asStateFlow()

    private val _event = Channel<BoardDetailsEvent>()
    val event = _event.receiveAsFlow()

    init {
        fetchScreenData()
    }

    fun onAction(action: BoardDetailsAction) {
        when (action) {
            is BoardDetailsAction.ToggleTaskMenu -> {
                _state.update {
                    if (it.taskMenuOpen != action.taskPosition)
                        it.copy(taskMenuOpen = action.taskPosition)
                    else
                        it.copy(taskMenuOpen = -1)
                }
            }

            BoardDetailsAction.DismissTaskDropdownMenu -> {
                _state.update {
                    it.copy(taskMenuOpen = -1)
                }
            }

            BoardDetailsAction.DeleteTask -> {
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true) }
                    val selectedTaskId =
                        _state.value.board.tasks.firstOrNull { it.position == _state.value.taskMenuOpen }?.id
                    if (selectedTaskId == null) return@launch
                    apiRepository.deleteTask(_state.value.board.id, selectedTaskId)
                        .onSuccess { board ->
                            _state.update { it.copy(board = board) }
                            _event.trySend(ShowToast("Task successfully deleted!"))
                        }.onFailure { error ->
                            _event.trySend(ShowToast(error.getErrorMessage()))
                        }
                    _state.update { it.copy(isLoading = false) }
                }
            }

            is BoardDetailsAction.NewCardNameChange -> {
                _state.update { it.copy(newCardName = action.change) }
            }

            is BoardDetailsAction.AddCardClicked -> {
                _state.update {
                    it.copy(
                        positionOfTaskCardAddition = action.taskPosition,
                        toolbarType = BoardDetailsToolbarType.ADD_CARD_TOOLBAR
                    )
                }
            }

            BoardDetailsAction.AsyncClicked -> {
                fetchScreenData()
                _event.trySend(ShowToast("Async finished!"))
            }

            BoardDetailsAction.DismissMenuClicked -> {
                _state.update {
                    it.copy(isMenuExpanded = false)
                }
            }

            BoardDetailsAction.MenuClicked -> {
                _state.update { it.copy(isMenuExpanded = !_state.value.isMenuExpanded) }
            }

            BoardDetailsAction.BoardInfoClicked -> {
                _event.trySend(NavigateToBoardInfo(boardId))
            }

            BoardDetailsAction.MembersClicked -> {
                _event.trySend(NavigateToMembersList(boardId))
            }

            BoardDetailsAction.CancelCardAddition -> {
                _state.update {
                    it.copy(
                        toolbarType = BoardDetailsToolbarType.REGULAR_TOOLBAR,
                        newCardName = "",
                        positionOfTaskCardAddition = -1
                    )
                }
            }

            BoardDetailsAction.ConfirmCardAddition -> {
                when {
                    _state.value.positionOfTaskCardAddition == -1 -> {
                        _event.trySend(ShowToast("Something went wrong!"))
                    }

                    _state.value.newCardName.isBlank() -> {
                        _event.trySend(ShowToast("Card name can't be blank!"))
                    }

                    else -> {
                        viewModelScope.launch {
                            _state.update { it.copy(isLoading = true) }
                            val task =
                                _state.value.board.tasks.find { it.position == _state.value.positionOfTaskCardAddition }
                            if (task == null) {
                                _event.trySend(ShowToast("Something went wrong!"))
                                return@launch
                            }
                            val taskId = task.id
                            val cardPosition = task.cards.size
                            apiRepository.createCard(
                                boardId,
                                taskId,
                                _state.value.newCardName,
                                cardPosition
                            )
                                .onSuccess { board ->
                                    _state.update {
                                        it.copy(
                                            board = board,
                                            positionOfTaskCardAddition = -1,
                                            toolbarType = BoardDetailsToolbarType.REGULAR_TOOLBAR,
                                            newCardName = "",
                                            isLoading = false
                                        )
                                    }
                                }.onFailure { error ->
                                    _state.update { it.copy(isLoading = false) }
                                    _event.trySend(ShowToast(error.getErrorMessage()))
                                }
                        }
                    }
                }
            }

            BoardDetailsAction.CancelListAddition -> {
                _state.update {
                    it.copy(
                        isAddingTask = false,
                        newTaskName = "",
                        toolbarType = BoardDetailsToolbarType.REGULAR_TOOLBAR
                    )
                }
            }

            BoardDetailsAction.ConfirmListAddition -> {
                when {
                    _state.value.newTaskName.isBlank() -> {
                        _event.trySend(ShowToast("List name can't be blank!"))
                    }

                    else -> {
                        viewModelScope.launch {
                            _state.update { it.copy(isLoading = true) }
                            apiRepository.createTask(
                                boardId,
                                _state.value.newTaskName,
                                _state.value.board.tasks.size
                            ).onSuccess { board ->
                                _state.update {
                                    it.copy(
                                        board = board,
                                        toolbarType = BoardDetailsToolbarType.REGULAR_TOOLBAR,
                                        newTaskName = "",
                                        isAddingTask = false
                                    )
                                }
                            }.onFailure { error ->
                                _event.trySend(ShowToast(error.getErrorMessage()))
                                Log.e("ERROR", error.getErrorMessage())
                            }
                            _state.update { it.copy(isLoading = false) }
                        }
                    }
                }

            }

            BoardDetailsAction.CancelListRenaming -> {
                _state.update {
                    it.copy(
                        positionOfRenamingTask = -1,
                        newTaskName = "",
                        toolbarType = BoardDetailsToolbarType.REGULAR_TOOLBAR
                    )
                }
            }

            is BoardDetailsAction.NewTaskNameChange -> {
                _state.update { it.copy(newTaskName = action.change) }
            }

            is BoardDetailsAction.RenameListClicked -> {
                val task = _state.value.board.tasks.find { it.position == action.position }
                if (task == null) return
                _state.update {
                    it.copy(
                        newTaskName = task.title,
                        toolbarType = BoardDetailsToolbarType.RENAME_TASK_TOOLBAR,
                        positionOfRenamingTask = task.position
                    )
                }
            }

            BoardDetailsAction.ConfirmListRenaming -> {
                when {
                    _state.value.newTaskName.isBlank() -> {
                        _event.trySend(ShowToast("List name can't be blank!"))
                    }

                    else -> {
                        val task = _state.value.board.tasks[_state.value.positionOfRenamingTask]
                        val newTaskName = _state.value.newTaskName
                        if (task.title == newTaskName) return
                        viewModelScope.launch {
                            _state.update { it.copy(isLoading = true) }

                            apiRepository.updateTask(boardId, task.id, newTaskName)
                                .onSuccess {
                                    val tasksList = _state.value.board.tasks.toMutableList()
                                    tasksList.removeAt(_state.value.positionOfRenamingTask)
                                    tasksList.add(
                                        _state.value.positionOfRenamingTask,
                                        task.copy(title = _state.value.newTaskName)
                                    )
                                    _state.update {
                                        it.copy(
                                            board = _state.value.board.copy(tasks = tasksList.toList()),
                                            newTaskName = "",
                                            positionOfRenamingTask = -1,
                                            toolbarType = BoardDetailsToolbarType.REGULAR_TOOLBAR
                                        )
                                    }
                                }.onFailure { error ->
                                    _event.trySend(ShowToast(error.getErrorMessage()))
                                }
                            _state.update { it.copy(isLoading = false) }
                        }
                    }
                }
            }

            BoardDetailsAction.AddListClicked -> {
                _state.update {
                    it.copy(
                        toolbarType = BoardDetailsToolbarType.ADD_TASK_TOOLBAR,
                        isAddingTask = true,
                        newTaskName = ""
                    )
                }
            }

            is BoardDetailsAction.ReorderTask -> {
                viewModelScope.launch {
//                    _state.update { it.copy(isLoading = true) }
                    val boardBeforeReorder = _state.value.board
                    val tasks = boardBeforeReorder.tasks.toMutableList()
                    tasks.remove(action.task)
                    tasks.add(action.position, action.task)
                    _state.update { it.copy(board = boardBeforeReorder.copy(tasks = tasks.toList())) }
                    apiRepository.reorderTasks(boardId, action.task.id, action.position)
                        .onSuccess { board ->
                            _state.update { it.copy(board = board) }
                        }.onFailure { error ->
                            _state.update { it.copy(board = boardBeforeReorder) }
                            _event.trySend(ShowToast(error.getErrorMessage()))
                        }
//                    _state.update { it.copy(isLoading = false) }
                }
            }

            is BoardDetailsAction.ReorderCards -> {
                viewModelScope.launch {
//                _state.update { it.copy(isLoading = true) }
                    val cardForReorder = action.draggedCard.copy(
                        position = action.hoveredCard.position,
                        taskId = action.hoveredCard.taskId
                    )
                    val boardBeforeReorder = _state.value.board
                    val tasks = _state.value.board.tasks.map { task ->
                        var taskToChange = task
                        if (task.id == action.draggedCard.taskId) {
                            taskToChange =
                                taskToChange.copy(cards = task.cards.filter { it.id != action.draggedCard.id })
                        }
                        if (task.id == action.hoveredCard.taskId) {
                            val newCards = taskToChange.cards.toMutableList()
                            newCards.add(action.hoveredCard.position, action.draggedCard)
                            taskToChange = taskToChange.copy(
                                cards = newCards.toList()
                            )
                        }
                        taskToChange
                    }
                    _state.update { it.copy(board = _state.value.board.copy(tasks = tasks)) }

                    apiRepository.reorderCards(boardId, cardForReorder)
                        .onSuccess { board ->
                            _state.update { it.copy(board = board) }
                        }.onFailure { error ->
                            _state.update { it.copy(board = boardBeforeReorder) }
                            _event.trySend(ShowToast(error.getErrorMessage()))
                        }
//                _state.update { it.copy(isLoading = false) }
                }

            }

            is BoardDetailsAction.CardClicked -> {
                _event.trySend(BoardDetailsEvent.NavigateToCardScreen(cardId = action.cardId))
            }
        }
    }


    private fun fetchScreenData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val deferredUser = viewModelScope.async {
                apiRepository.getUser().onSuccess { user ->
                    _state.update { it.copy(user = user) }
                }.onFailure { error ->
                    _state.update {
                        it.copy(errorMessage = error.getErrorMessage(), isLoading = false)
                    }
                }
            }

            val deferredBoard = viewModelScope.launch {
                apiRepository.getBoardById(boardId).onSuccess { board ->
                    _state.update { it.copy(board = board) }
                }.onFailure { error ->
                    _state.update {
                        it.copy(
                            errorMessage = error.getErrorMessage(),
                            isLoading = false
                        )
                    }
                }
            }
            deferredUser.join()
            deferredBoard.join()
            _state.update { it.copy(isLoading = false) }
        }


    }

}