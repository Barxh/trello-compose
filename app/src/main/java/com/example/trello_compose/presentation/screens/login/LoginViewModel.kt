package com.example.trello_compose.presentation.screens.login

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

class LoginViewModel(
    private val apiRepository: TrelloApiRepository,
    private val pref: SharedPreferences
) : ViewModel() {
    private val _state = MutableStateFlow(LoginScreenState())
    val state = _state.asStateFlow()

    private val _event = Channel<LoginScreenEvents>()
    val event = _event.receiveAsFlow()

    fun onAction(action: LoginScreenActions) {
        when (action) {
            is LoginScreenActions.EmailTextFieldValueChange -> {
                _state.update {
                    it.copy(email = action.change)
                }
            }

            LoginScreenActions.LogInButtonPressed -> {
                if (!validateForm()) return
                viewModelScope.launch {
                    apiRepository.login(_state.value.email, _state.value.password)
                        .onSuccess { token ->
                            if (_state.value.stayLoggedIn)
                                pref.edit { putString("token", token.token) }

                            _event.trySend(LoginScreenEvents.NavigateToMainScreen(token.token))

                        }.onFailure { error ->
                        _event.trySend(LoginScreenEvents.ShowToast(error.getErrorMessage()))
                    }
                }
            }

            is LoginScreenActions.PasswordTextFieldValueChange -> {
                _state.update { it.copy(password = action.change) }
            }

            LoginScreenActions.StayLoggedInPressed -> {
                _state.update {
                    it.copy(stayLoggedIn = !it.stayLoggedIn)
                }
            }

            LoginScreenActions.BackButtonClicked -> {
                _event.trySend(LoginScreenEvents.NavigateToIntroScreen)
            }

            LoginScreenActions.RegisterTextClicked -> {
                _event.trySend(LoginScreenEvents.NavigateToRegisterScreen)
            }

            LoginScreenActions.EmailFieldUnFocused -> {
                validateEmailField()
            }

            LoginScreenActions.PasswordFieldUnFocused -> validatePasswordField()
        }
    }

    private fun validateForm(): Boolean {
        return validateEmailField() && validatePasswordField()
    }

    private fun validateEmailField(): Boolean {
        val email = _state.value.email
        val emailRegex = Regex(pattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}\$")
        return when {
            !email.matches(emailRegex) -> {
                _state.update {
                    it.copy(emailSupportText = "Email is invalid!")
                }
                false
            }

            else -> {
                _state.update {
                    it.copy(emailSupportText = "")
                }
                true
            }
        }
    }

    private fun validatePasswordField(): Boolean {
        val password = _state.value.password
        return when {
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