package com.example.trello_compose.presentation.screens.add_board

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.util.onFailure
import com.example.quizapp.domain.util.onSuccess
import com.example.trello_compose.data.repository.TrelloApiRepositoryImpl
import com.example.trello_compose.presentation.util.getErrorMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddBoardViewModel(
    private val apiRepository: TrelloApiRepositoryImpl
) : ViewModel() {

    private var _state = MutableStateFlow(AddBoardState())
    val state = _state.asStateFlow()

    private var _event = Channel<AddBoardEvent>(capacity = 2)
    val event = _event.receiveAsFlow()

    fun onAction(action: AddBoardAction) {
        when (action) {
            AddBoardAction.AddBoardClick -> {
                if (!validateForm()){
                    _event.trySend(AddBoardEvent.ShowToast("Name is mandatory!"))
                    return
                }
                val name = _state.value.name
                val description = _state.value.description
                val image = _state.value.image

                viewModelScope.launch{
                    apiRepository.addBoard(name, description, image).onSuccess {
                        with(_event){

                            trySend(AddBoardEvent.NavigateBack)
                            trySend(AddBoardEvent.ShowToast("Board has been successfully created."))
                        }
                    }.onFailure { error ->
                        _event.trySend(AddBoardEvent.ShowToast(error.getErrorMessage()))
                    }
                }
            }

            AddBoardAction.BackButtonClick -> {
                _event.trySend(AddBoardEvent.NavigateBack)
            }

            is AddBoardAction.DescriptionChange -> {
                _state.update { it.copy(description = action.change) }
            }

            is AddBoardAction.NameChange -> {
                _state.update { it.copy(name = action.change) }
            }

            is AddBoardAction.PickImage -> {
                _state.update { it.copy(image = action.uri) }
            }

            AddBoardAction.RemoveImage -> {
                _state.update { it.copy(image = null) }
            }
        }

    }


    private fun validateForm(): Boolean = _state.value.name.isNotBlank()


}

