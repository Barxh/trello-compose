package com.example.trello_compose.data.remote.requests.task

import kotlinx.serialization.Serializable

@Serializable
data class ReorderTaskRequest(
    val position: Int
)
