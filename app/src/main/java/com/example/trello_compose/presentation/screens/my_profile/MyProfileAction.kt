package com.example.trello_compose.presentation.screens.my_profile

import android.net.Uri


sealed interface MyProfileAction {
    data object BackButtonClick: MyProfileAction
    data class ImagePicked(val uri: Uri?): MyProfileAction
    data object RemoveImageClick: MyProfileAction
    data class NameTextFieldChanged(val change: String): MyProfileAction
    data class PhoneTextFieldChanged(val change: String): MyProfileAction
    data object UpdateButtonClick: MyProfileAction
    data object ReLoginButtonClick: MyProfileAction
    data object ReloadButtonClick: MyProfileAction
}