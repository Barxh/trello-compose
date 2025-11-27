package com.example.trello_compose.presentation.screens.register

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.util.onFailure
import com.example.quizapp.domain.util.onSuccess
import com.example.trello_compose.domain.repository.TrelloApiRepository
import com.example.trello_compose.presentation.util.getErrorMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val trelloApi: TrelloApiRepository,
    private val prefs: SharedPreferences
): ViewModel() {

    private val _state = MutableStateFlow(RegisterScreenState())
    val state = _state.asStateFlow()

    private val _event = Channel<RegisterScreenEvent>()
    val event = _event.receiveAsFlow()

    fun onAction(action: RegisterScreenAction){
        when(action){
            RegisterScreenAction.AlreadyHaveAccLinkClick -> {
                _event.trySend(RegisterScreenEvent.NavigateToLoginScreen)
            }
            RegisterScreenAction.BackButtonClick -> {
                _event.trySend(RegisterScreenEvent.NavigateToIntroScreen)
            }
            RegisterScreenAction.EmailFieldUnFocused -> {
                validateEmail()
            }
            is RegisterScreenAction.EmailFieldValueChange -> {
                _state.update {
                    it.copy(email = action.change)
                }
            }
            RegisterScreenAction.NameFieldUnFocus -> {
                validateName()
            }
            is RegisterScreenAction.NameFieldValueChange -> {
                _state.update {
                    it.copy(name = action.change)
                }
            }
            RegisterScreenAction.PasswordFieldUnFocused -> {
                validatePassword()
            }
            is RegisterScreenAction.PasswordFieldValueChange -> {
                _state.update {
                    it.copy(password = action.change)
                }
            }
            RegisterScreenAction.PhoneFieldUnFocused -> validatePhone()
            is RegisterScreenAction.PhoneFieldValueChange -> {
                _state.update {
                    it.copy(phone = action.change)
                }
            }
            RegisterScreenAction.RegisterButtonClick -> {
                if (!validateForm()) return


                viewModelScope.launch {
                    val name = _state.value.name
                    val phone = _state.value.phone
                    val email = _state.value.email
                    val password = _state.value.password

                    trelloApi.register(
                        name = name,
                        phone = phone,
                        email = email,
                        password = password
                    ).onSuccess { result ->
                        if (_state.value.stayLoggedIn)
                            prefs.edit { putString("token", result.token) }
                        _event.trySend(RegisterScreenEvent.NavigateToMainScreen(result.token))
                    }.onFailure { error ->
                        _event.trySend(RegisterScreenEvent.ShowToast(error.getErrorMessage()))
                    }
                }

            }
            RegisterScreenAction.StayLoggedInChange -> {
                _state.update {
                    it.copy(stayLoggedIn = !it.stayLoggedIn)
                }
            }
        }
    }

    private fun validateForm(): Boolean{
        return validateName() && validatePhone() && validateEmail() && validatePassword()
    }

    private fun validateName(): Boolean{
        return if(_state.value.name.isBlank()){
            _state.update {
                it.copy(nameSupportText = "Name is required!")
            }
            false
        } else {
            _state.update {
                it.copy(nameSupportText = "")
            }
            true
        }
    }
    private fun validatePhone(): Boolean{
        return if(_state.value.phone.isBlank()){
            _state.update {
                it.copy(phoneSupportText = "Phone is required!")
            }
            false
        } else {
            _state.update {
                it.copy(phoneSupportText = "")
            }
            true
        }
    }
    private fun validateEmail(): Boolean{
        val email = _state.value.email
        val emailRegex = Regex(pattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}\$")
        return when{
            !email.matches(emailRegex) -> {
                _state.update {
                    it.copy(emailSupportText = "Email is invalid!")
                }
                false
            }
            else-> {
                _state.update {
                    it.copy(emailSupportText = "")
                }
                true
            }
        }
    }
    private fun validatePassword(): Boolean{
        val password = _state.value.password
        return when{
            password.length < 8 -> {
                _state.update {
                    it.copy(passwordSupportText = "Password must be at least 8 characters long")
                }
                false
            }
            else -> {
                _state.update {
                    it.copy(passwordSupportText = "")
                }
                true
            }
        }
    }
}