package com.example.trello_compose.presentation.screens.card_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.util.onFailure
import com.example.quizapp.domain.util.onSuccess
import com.example.trello_compose.data.util.Constants.BASE_URL
import com.example.trello_compose.domain.model.Board
import com.example.trello_compose.domain.model.Card
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.util.getErrorMessage
import com.example.trello_compose.presentation.util.toHexString
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CardDetailsViewModel(
    private val cardId: String,
    private val boardId: String,
    private val apiRepository: TrelloApiRepository
) : ViewModel() {

    private var _state = MutableStateFlow(CardDetailsState())
    val state = _state.asStateFlow()

    private val _event = Channel<CardDetailsEvent>()
    val event = _event.receiveAsFlow()

    private var originalCard = Card()
    private var cardsBoard = Board()

    init {
        fetchData()
    }

    fun onAction(action: CardDetailsAction) {

        when (action) {
            CardDetailsAction.BackButtonClick -> {
                _event.trySend(CardDetailsEvent.NavigateBack)
            }

            CardDetailsAction.CancelEditClick -> {
                _state.update { it.copy(card = originalCard, isEdited = false) }
            }

            is CardDetailsAction.CardDescriptionChange -> {
                _state.update {
                    it.copy(
                        card = it.card.copy(description = action.change)
                    )
                }
                _state.update { it.copy(isEdited = originalCard != _state.value.card) }
            }

            is CardDetailsAction.CardTitleChange -> {
                _state.update {
                    it.copy(
                        card = it.card.copy(name = action.change)
                    )
                }
                _state.update { it.copy(isEdited = originalCard != _state.value.card) }
            }

            is CardDetailsAction.ColorClick -> {
                val hexColor = action.color.toHexString()
                if (hexColor == _state.value.card.labelColor) {
                    _state.update {
                        it.copy(
                            card = it.card.copy(labelColor = "")
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            card = it.card.copy(labelColor = hexColor)
                        )
                    }
                }
                _state.update { it.copy(isEdited = originalCard != _state.value.card) }

            }

            is CardDetailsAction.ConfirmDatePickClick -> {
                if (_state.value.card.dueDate == action.dateMillis) return
                _state.update {
                    it.copy(
                        card = _state.value.card.copy(dueDate = action.dateMillis ?: 0L),
                        isChoosingDueDate = false
                    )
                }
                _state.update { it.copy(isEdited = originalCard != _state.value.card) }

            }

            CardDetailsAction.ConfirmDeleteClick -> {
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true) }
                    apiRepository.deleteCard(cardId)
                        .onSuccess {
                            _state.update { it.copy(isConfirmingDeletion = false) }
                            _event.trySend(CardDetailsEvent.NavigateBack)
                            _event.trySend(CardDetailsEvent.ShowToast("Card successfully deleted!"))
                        }.onFailure { error ->
                            _event.trySend(CardDetailsEvent.ShowToast(error.getErrorMessage()))
                        }
                    _state.update { it.copy(isLoading = false) }
                }
            }

            CardDetailsAction.ConfirmEditClick -> {
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true) }
                    apiRepository.updateCard(boardId, _state.value.card)
                        .onSuccess {
                            originalCard = _state.value.card
                            _state.update { it.copy(isEdited = false) }
                        }.onFailure { error ->
                            _event.trySend(CardDetailsEvent.ShowToast(error.getErrorMessage()))
                        }
                    _state.update { it.copy(isLoading = false) }
                }
            }

            CardDetailsAction.DeleteButtonClick -> {
                _state.update { it.copy(isConfirmingDeletion = true) }
            }

            CardDetailsAction.DismissDatePickerClick -> {
                _state.update { it.copy(isChoosingDueDate = false) }
            }

            CardDetailsAction.DismissDeletionDialog -> {
                _state.update { it.copy(isConfirmingDeletion = false) }
            }

            CardDetailsAction.DismissLabelDialogClick -> {
                _state.update { it.copy(isChoosingLabel = false) }
            }

            CardDetailsAction.DismissMembersDialogClick -> {
                _state.update { it.copy(isChoosingMembers = false) }
            }

            CardDetailsAction.DueDateSectionCLick -> {
                _state.update { it.copy(isChoosingDueDate = true) }
            }

            CardDetailsAction.LabelSectionClick -> {
                _state.update { it.copy(isChoosingLabel = true) }
            }

            CardDetailsAction.MembersSectionClick -> {
                _state.update { it.copy(isChoosingMembers = true) }
            }

            is CardDetailsAction.MemberPickClick -> {
                if (_state.value.card.assignedTo.contains(action.member)) {
                    val listWithRemovedMember = _state.value.card.assignedTo.toMutableList()
                    listWithRemovedMember.remove(action.member)
                    _state.update {
                        it.copy(
                            card = it.card.copy(assignedTo = listWithRemovedMember)
                        )
                    }
                } else {
                    val listWithAddedMember = _state.value.card.assignedTo.toMutableList()
                    listWithAddedMember.add(action.member)
                    _state.update {
                        it.copy(
                            card = it.card.copy(assignedTo = listWithAddedMember)
                        )
                    }
                }
                _state.update { it.copy(isEdited = originalCard != _state.value.card) }
            }
        }
    }


    private fun fetchData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val deferred1 = viewModelScope.async {
                apiRepository.getBoardById(boardId)
                    .onSuccess {
                        cardsBoard = it
                    }.onFailure { error ->
                        _state.update { it.copy(errorMessage = error.getErrorMessage()) }
                    }
            }
            val deferred2 = viewModelScope.async {
                apiRepository.getCardById(cardId)
                    .onSuccess {
                        originalCard = it
                    }.onFailure { error ->
                        _state.update { it.copy(errorMessage = error.getErrorMessage()) }
                    }
            }
            deferred2.join()
            deferred1.join()
            var boardMembers = cardsBoard.members.toMutableList()
            boardMembers.add(0, cardsBoard.createdBy)
            val boardMembersWithImages =
                boardMembers.map { it.copy(image = if (it.image.isNotBlank()) BASE_URL + it.image else it.image) }
            val cardMembersWithImages =
                originalCard.assignedTo.map { it.copy(image = if (it.image.isNotBlank()) BASE_URL + it.image else it.image) }
            originalCard = originalCard.copy(assignedTo = cardMembersWithImages)
            _state.update {
                it.copy(
                    isLoading = false,
                    card = originalCard,
                    boardUsers = boardMembersWithImages
                )
            }
        }
    }
}