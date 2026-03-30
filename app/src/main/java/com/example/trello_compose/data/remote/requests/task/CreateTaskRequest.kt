package com.example.trello_compose.data.remote.requests.task

import kotlinx.serialization.Serializable

@Serializable
data class CreateTaskRequest(
    val title: String,
    val position: Int
)
