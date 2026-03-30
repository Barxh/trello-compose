package com.example.trello_compose.data.remote.requests.card

import kotlinx.serialization.Serializable

@Serializable
data class CreateCardRequest(
    val name: String,
    val position: Int
)
