package com.example.trello_compose.presentation.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.Result
import com.example.quizapp.domain.util.onFailure
import com.example.quizapp.domain.util.onSuccess
import com.example.trello_compose.data.util.Constants.BASE_URL
import com.example.trello_compose.domain.repository.TokenRepository
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.screens.main.MainScreenEvent.NavigateToAddBoardScreen
import com.example.trello_compose.presentation.screens.main.MainScreenEvent.NavigateToBoardDetailsScreen
import com.example.trello_compose.presentation.screens.main.MainScreenEvent.NavigateToIntroScreen
import com.example.trello_compose.presentation.screens.main.MainScreenEvent.NavigateToLoginScreen
import com.example.trello_compose.presentation.screens.main.MainScreenEvent.NavigateToMyProfileScreen
import com.example.trello_compose.presentation.util.getErrorMessage
import com.example.trello_compose.domain.model.Board
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainScreenViewModel(
    private val api: TrelloApiRepository,
    private val tokenRepository: TokenRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MainScreenState())
    val state = _state.asStateFlow()

    private var originalBoards: List<Board> = emptyList()

    private val _event = Channel<MainScreenEvent>()
    val event = _event.receiveAsFlow()


    init {
        loadData()
    }

    fun onAction(action: MainScreenAction) {
        when (action) {
            is MainScreenAction.BoardClick -> {
                _event.trySend(
                    NavigateToBoardDetailsScreen(
                        action.boardId
                    )
                )
            }

            MainScreenAction.ClearButtonClick -> {
                _state.update {
                    it.copy(boards = originalBoards, toolbarType = ToolbarType.REGULAR_TOOLBAR)
                }
            }

            MainScreenAction.CreateBoardButtonClick -> {
                _event.trySend(NavigateToAddBoardScreen)
            }

            MainScreenAction.LogoutButtonClick -> {
                tokenRepository.storeToken("")
                _event.trySend(NavigateToIntroScreen)
            }

            MainScreenAction.MyProfileButtonClick -> {
                _event.trySend(NavigateToMyProfileScreen)
            }

            MainScreenAction.SearchButtonClick -> {
                _state.update {
                    it.copy(toolbarType = ToolbarType.SEARCH_TOOLBAR)
                }
            }

            is MainScreenAction.SearchTextFieldTextChange -> {
                if (_state.value.search.isNotBlank()) {
                    _state.update {
                        it.copy(boards = originalBoards.filter { board ->
                            board.name.contains(_state.value.search)
                        })
                    }
                } else {
                    _state.update {
                        it.copy(boards = originalBoards)
                    }
                }
                _state.update {
                    it.copy(search = action.change)
                }

            }

            MainScreenAction.ReLoginButtonClicked -> {
                tokenRepository.storeToken("")
                _event.trySend(NavigateToLoginScreen)
            }

            MainScreenAction.RefreshTriggered -> {
                loadData()
            }
        }
    }

    private suspend fun fetchBoards(): Boolean {
        val deferred = viewModelScope.async {
            with(_state) {

                api.getBoards().onSuccess { boards ->
                        update { it.copy(boards = boards.map { it.copy(
                            image = BASE_URL+it.image
                        ) }) }
                        originalBoards = boards
                    }.onFailure { error ->
                        if (error is DataError.Unauthorized) {
                            update { it.copy(unauthorizedError = true) }
                        }
                        update { it.copy(errorMessage = error.getErrorMessage()) }
                    }

            }
        }.await()

        return deferred is Result.Success


    }

    private suspend fun fetchUserData(): Boolean {
        val deferred = viewModelScope.async {
            with(_state) {
                api.getUser().onSuccess { user ->

                        update { it.copy(user = user.copy(image = if (user.image.isNotBlank()) BASE_URL + user.image else user.image)) }
                    }.onFailure { error ->
                        if (error is DataError.Unauthorized) {
                            update { it.copy(unauthorizedError = true) }
                        }
                        update { it.copy(errorMessage = error.getErrorMessage()) }
                    }
            }
        }.await()

        return deferred is Result.Success
    }

    private fun loadData() {

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            if (fetchUserData() && fetchBoards()) _state.update { it.copy(errorMessage = null) }
            _state.update { it.copy(isLoading = false) }
        }

    }


}