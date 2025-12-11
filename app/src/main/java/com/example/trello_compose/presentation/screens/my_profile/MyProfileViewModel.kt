package com.example.trello_compose.presentation.screens.my_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.onFailure
import com.example.quizapp.domain.util.onSuccess
import com.example.trello_compose.data.util.Constants.BASE_URL
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.util.ErrorScreenType
import com.example.trello_compose.presentation.util.getErrorMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyProfileViewModel(
    private val apiRepository: TrelloApiRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MyProfileState())
    val state = _state.asStateFlow()

    private val _event = Channel<MyProfileEvent>()
    val event = _event.receiveAsFlow()

    private var originalUserData = User()

    init {
        fetchUserData()
    }

    fun onAction(action: MyProfileAction) {
        when (action) {
            MyProfileAction.BackButtonClick -> {
                _event.trySend(MyProfileEvent.NavigateToMainScreen)
            }

            is MyProfileAction.ImagePicked -> {
                if (action.uri == null) return
                _state.update { it.copy(imageUri = action.uri, updateButtonEnabled = true) }
            }

            is MyProfileAction.NameTextFieldChanged -> {
                _state.update {
                    it.copy(
                        user = it.user.copy(name = action.change)
                    )
                }
                _state.update {
                    it.copy(updateButtonEnabled = isUserDataChanged())
                }
            }

            is MyProfileAction.PhoneTextFieldChanged -> {
                _state.update {
                    it.copy(
                        user = it.user.copy(phone = action.change)
                    )
                }
                _state.update {
                    it.copy(updateButtonEnabled = isUserDataChanged())
                }
            }

            MyProfileAction.ReLoginButtonClick -> {
                _event.trySend(MyProfileEvent.NavigateToLoginScreen)
            }

            MyProfileAction.ReloadButtonClick -> {
                fetchUserData()
            }

            MyProfileAction.RemoveImageClick -> {
                _state.update { it.copy(user = it.user.copy(image = ""), imageUri = null) }
                _state.update {
                    it.copy(updateButtonEnabled = isUserDataChanged())
                }
            }

            MyProfileAction.UpdateButtonClick -> {
                updateUser()
            }
        }
    }

    private fun fetchUserData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            apiRepository.getUser().onSuccess { user ->
                    _state.update { it.copy(user = user.copy(image = if (user.image.isNotBlank()) BASE_URL + user.image else user.image)) }
                    originalUserData = user.copy(image = if (user.image.isNotBlank()) BASE_URL + user.image else user.image)
                }.onFailure { error ->
                    _state.update {
                        it.copy(
                            errorType = if (error is DataError.Unauthorized) ErrorScreenType.ReLoginErrorScreen(
                                error.getErrorMessage()
                            ) else ErrorScreenType.ReloadErrorScreen(error.getErrorMessage())
                        )
                    }
                }
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun updateUser() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            with(_state.value) {
                apiRepository.updateUser(
                    id = user.id,
                    name = user.name,
                    phone = user.phone,
                    imageFile = imageUri,
                    oldImage = user.image.substringAfter(BASE_URL)
                ).onSuccess { updatedUser ->
                    _state.update {
                        it.copy(
                            user = updatedUser.copy(image = if (updatedUser.image.isNotBlank()) BASE_URL + updatedUser.image else updatedUser.image),
                            imageUri = null
                        )
                    }
                    originalUserData = updatedUser.copy(image = if (updatedUser.image.isNotBlank()) BASE_URL + updatedUser.image else updatedUser.image)
                    _state.update { it.copy(updateButtonEnabled = isUserDataChanged()) }
                    _event.trySend(MyProfileEvent.ShowToast("User data successfully updated."))
                }.onFailure { error ->
                    if (error is DataError.Unauthorized) _state.update {
                        it.copy(
                            errorType = ErrorScreenType.ReLoginErrorScreen(
                                error.getErrorMessage()
                            )
                        )
                    }
                    else _event.trySend(MyProfileEvent.ShowToast(error.getErrorMessage()))
                }
            }
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun isUserDataChanged(): Boolean = with(_state.value) {
        ((user.name.isNotBlank() && user.phone.isNotBlank()) && (imageUri != null || user != originalUserData))
    }
}