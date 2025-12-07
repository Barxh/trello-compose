package com.example.trello_compose.data.remote.requests.board

import kotlinx.serialization.Serializable

@Serializable
data class AddUserToBoardRequest(
    val email: String
)
