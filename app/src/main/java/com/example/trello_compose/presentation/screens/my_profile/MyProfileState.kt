package com.example.trello_compose.presentation.screens.my_profile

import android.net.Uri
import com.example.trello_compose.domain.model.User
import com.example.trello_compose.presentation.util.ErrorScreenType

data class MyProfileState(
    val isLoading: Boolean = false,
    val errorType: ErrorScreenType? = null,
    val user: User = User(),
    val updateButtonEnabled: Boolean = false,
    val imageUri: Uri? = null
)
